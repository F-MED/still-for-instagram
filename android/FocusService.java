package local.still.focus;

import android.accessibilityservice.AccessibilityService;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.app.KeyguardManager;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.*;
import static local.still.focus.ReelScreen.*;

public final class FocusService extends AccessibilityService {
    static volatile boolean connected;
    private SharedPreferences prefs;
    private StillLimits limits;
    private final ReelScreen.Session session=new ReelScreen.Session();
    private final Handler main=new Handler(Looper.getMainLooper());
    private final Runnable refresh=this::sample;
    private long lastSave,lastHistory,lastRead,lastReel;
    private boolean inInstagram,inThread,swipe,scheduled;
    private int position=-1,visited;
    private View overlay;
    private StillLimits.Decision displayed;
    private static String str(CharSequence s){return s==null?"":s.toString();}
    private static String id(AccessibilityNodeInfo n){return lower(n.getViewIdResourceName());}
    private static boolean ig(AccessibilityNodeInfo n){return n!=null && Storage.INSTAGRAM.contentEquals(str(n.getPackageName()));}
    private boolean enabled(){return prefs!=null && prefs.getBoolean("enabled",false);}
    @Override protected void onServiceConnected(){
        super.onServiceConnected();prefs=Storage.prefs(this);limits=Storage.load(prefs);connected=true;
        if(enabled())queue(120);
    }
    private void queue(long delay){if(!scheduled){scheduled=true;main.postDelayed(refresh,delay);}}
    @Override public void onAccessibilityEvent(AccessibilityEvent event){
        if(!enabled() || !Storage.INSTAGRAM.contentEquals(str(event.getPackageName())))return;
        int type=event.getEventType();
        long now=SystemClock.elapsedRealtime();
        if(type==AccessibilityEvent.TYPE_VIEW_CLICKED && !session.inside && prefs.getBoolean("sharedOnly",false)){
            AccessibilityNodeInfo n=event.getSource();
            if(ig(n) && !n.isPassword() && !n.isEditable())session.click(isIncoming(n),now);
            else session.click(false,now);
        }
        if(type==AccessibilityEvent.TYPE_VIEW_SCROLLED || type==AccessibilityEvent.TYPE_VIEW_SELECTED){
            AccessibilityNodeInfo n=event.getSource();
            if(ig(n) && (pager(id(n)) || (session.inside && str(n.getClassName()).contains("ViewPager")))){
                int item=type==AccessibilityEvent.TYPE_VIEW_SELECTED?event.getCurrentItemIndex():event.getFromIndex();
                if(session.inside && item>=0 && item!=position && (position>=0 || item>0))swipe=true;
                if(item>=0)position=item;
                if(session.inside && (type==AccessibilityEvent.TYPE_VIEW_SELECTED || (item<0 && Build.VERSION.SDK_INT>=28 && Math.abs(event.getScrollDeltaY())>getResources().getDisplayMetrics().heightPixels/6)))swipe=true;
            }
        }
        if(!scheduled || now-lastRead>300 || swipe){main.removeCallbacks(refresh);scheduled=false;queue(50);}
    }
    private boolean isIncoming(AccessibilityNodeInfo n){
        boolean thread=inThread,card=false;
        StringBuilder hints=new StringBuilder();
        Rect bounds=new Rect();
        for(int i=0;i<7 && ig(n);i++,n=n.getParent()){
            if(n.isPassword()||n.isEditable())return false;
            String name=id(n),d=lower(str(n.getContentDescription()));
            if(has(name,"composer","direct_inbox","tab_bar","navigation","search_bar","send_button"))return false;
            if(has(name,"direct_thread","direct_message","row_message","message_list_view"))thread=true;
            if(share(name,d)){if(!card)n.getBoundsInScreen(bounds);card=true;}
            hints.append(' ').append(name).append(' ').append(d);
        }
        return thread && card && inbound(hints.toString(),bounds.left,bounds.right,
            getResources().getDisplayMetrics().widthPixels,getResources().getConfiguration().getLayoutDirection()==View.LAYOUT_DIRECTION_RTL);
    }
    private void scan(AccessibilityNodeInfo n,ReelScreen screen,int depth,Map<String,String> history){
        if(depth>32 || visited++>340 || !ig(n) || n.isPassword() || n.isEditable() || !n.isVisibleToUser())return;
        String name=id(n);
        String description=str(n.getContentDescription());
        if(history==null){
            screen.visit(name,description,n.isSelected());
            if(has(name,"action_bar_title","toolbar_title"))screen.visit(name,str(n.getText()),n.isSelected());
            if(has(name,"clips_author","clips_user","clips_creator","reels_user","clips_header_username")){
                String author=str(n.getText());
                if(!author.isEmpty())screen.author=Integer.toHexString(author.hashCode());
            }
        } else {
            record(history,description);record(history,str(n.getText()));
        }
        for(int i=0;i<n.getChildCount() && visited<=340;i++)scan(n.getChild(i),screen,depth+1,history);
    }
    private void record(Map<String,String> history,String s){
        String action=event(s);
        if(action!=null){
            String clean=s.replaceAll("(?i)\\s+\\d+\\s*(s|m|h|d|w|sem|min|wk|mo|dias?|horas?|days?|hours?)\\b.*$","");
            history.put(Integer.toHexString(clean.hashCode()),action);
        }
    }
    private void sample(){
        scheduled=false;
        if(!enabled() || !getSystemService(PowerManager.class).isInteractive() ||
            getSystemService(KeyguardManager.class).isKeyguardLocked()){stopWatching();return;}
        AccessibilityNodeInfo root=getRootInActiveWindow();
        if(!ig(root)){stopWatching();return;}
        long now=SystemClock.elapsedRealtime();lastRead=now;inInstagram=true;
        ReelScreen screen=new ReelScreen();visited=0;scan(root,screen,0,null);
        inThread=screen.conversation;
        boolean detected=screen.isReel();
        if(detected)lastReel=now;
        else if(session.inside && !inThread && now-lastReel<700)detected=true;
        if(!detected)position=-1;
        String key=session.read(detected,screen.author,position,swipe,now);
        swipe=false;
        if(screen.notifications && !screen.conversation && !detected && prefs.getBoolean("history",false) && now-lastHistory>1800){
            lastHistory=now;visited=0;
            Map<String,String> history=new LinkedHashMap<>();scan(root,screen,0,history);
            Storage.history(prefs,history);
        }
        if(limits.interval!=prefs.getInt("interval",30))limits.acknowledged=0;
        Storage.read(prefs,limits);
        StillLimits.Decision decision=limits.tick(StillLimits.localDay(System.currentTimeMillis()),now,true,key,detected&&!screen.paused,session.received);
        if(now-lastSave>=2000 || (decision!=StillLimits.Decision.ALLOW && displayed!=decision)){Storage.save(prefs,limits);lastSave=now;}
        show(decision);
        queue(500);
    }
    private void stopWatching(){
        main.removeCallbacks(refresh);scheduled=false;hide();
        if(inInstagram && limits!=null){limits.pause();Storage.save(prefs,limits);}
        inInstagram=inThread=swipe=false;position=-1;session.end();
    }
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView label(String value,int size,int color){
        TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
        t.setPadding(dp(12),dp(10),dp(12),dp(10));return t;
    }
    private void show(StillLimits.Decision reason){
        if(reason==StillLimits.Decision.ALLOW){hide();return;}
        if(overlay!=null && displayed==reason)return;
        hide();
        boolean reminder=reason==StillLimits.Decision.REMINDER;
        String title=reminder?"Time for a break?":reason==StillLimits.Decision.SHARED_ONLY?"Shared Reels only":
            reason==StillLimits.Decision.COUNT?"Daily Reel count reached":"Reels time is up";
        String subtitle=reminder?"You’ve spent "+limits.activeMs/60000+" minutes on Instagram today.":
            reason==StillLimits.Decision.SHARED_ONLY?"Open a Reel directly from an incoming message. Still couldn’t confirm this share.":"Your allowance resets at local midnight.";
        LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setGravity(Gravity.CENTER);
        panel.setPadding(dp(24),dp(18),dp(24),dp(18));panel.setBackgroundColor(0xff113e3d);
        panel.addView(label("STILL",14,0xffffbc79));
        TextView heading=label(title,25,Color.WHITE);heading.setTypeface(Typeface.DEFAULT_BOLD);panel.addView(heading);
        panel.addView(label(subtitle,16,0xffd3e9df));
        Button exit=new Button(this);exit.setText(reminder?"Continue for now":"Go back");exit.setAllCaps(false);
        exit.setOnClickListener(v->{
            if(reminder){limits.acknowledge();Storage.save(prefs,limits);hide();}
            else if(ig(getRootInActiveWindow())){performGlobalAction(GLOBAL_ACTION_BACK);}
            else hide();
        });
        panel.addView(exit,new LinearLayout.LayoutParams(-1,dp(56)));
        Button close=new Button(this);close.setText(reminder?"Take a break":"Leave Instagram");close.setAllCaps(false);
        close.setOnClickListener(v->{if(ig(getRootInActiveWindow()))performGlobalAction(GLOBAL_ACTION_HOME);stopWatching();});
        panel.addView(close,new LinearLayout.LayoutParams(-1,dp(56)));
        TextView manage=label("Adjust controls",16,Color.WHITE);
        manage.setOnClickListener(v->{stopWatching();startActivity(new Intent(this,MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TOP));});
        panel.addView(manage,new LinearLayout.LayoutParams(-1,dp(52)));
        WindowManager.LayoutParams params=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.OPAQUE);
        try{getSystemService(WindowManager.class).addView(panel,params);overlay=panel;displayed=reason;}
        catch(WindowManager.BadTokenException|SecurityException ignored){hide();}
    }
    private void hide(){
        if(overlay!=null){try{getSystemService(WindowManager.class).removeViewImmediate(overlay);}catch(IllegalArgumentException ignored){}overlay=null;}
        displayed=null;
    }
    @Override public void onInterrupt(){stopWatching();}
    @Override public boolean onUnbind(Intent intent){connected=false;stopWatching();return super.onUnbind(intent);}
    @Override public void onDestroy(){connected=false;stopWatching();super.onDestroy();}
}
