package local.still.focus;

import android.app.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.provider.Settings;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public final class MainActivity extends Activity {
    static final int INK=0xff153f3d, GREEN=0xff11695c, SOFT=0xffe1efe9, BG=0xfff7f7f1, MUTED=0xff536b66, WHITE=Color.WHITE;
    SharedPreferences p;
    LinearLayout page;
    boolean people=false,started;
    String filter="All";
    final Handler handler=new Handler(Looper.getMainLooper());
    final Runnable status=()->{if(started)render();};
    @Override public void onCreate(Bundle state){
        super.onCreate(state);p=Storage.prefs(this);getWindow().setStatusBarColor(INK);getWindow().setNavigationBarColor(INK);
        if(state!=null)people=state.getBoolean("people");
        ScrollView scroll=new ScrollView(this);scroll.setBackgroundColor(BG);scroll.setFillViewport(true);
        page=column();page.setPadding(dp(17),dp(16),dp(17),dp(25));scroll.addView(page);
        setContentView(scroll);
    }
    @Override protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);b.putBoolean("people",people);}
    @Override public void onResume(){super.onResume();started=true;render();handler.postDelayed(status,700);}
    @Override public void onPause(){started=false;handler.removeCallbacks(status);super.onPause();}
    int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    LinearLayout column(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);return c;}
    LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);return r;}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    TextView text(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setIncludeFontPadding(false);
        if(bold)t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        return t;
    }
    TextView button(String s,int color,int fill,Runnable action){
        TextView t=text(s,14,color,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(13),dp(10),dp(13),dp(10));
        t.setBackground(bg(fill,22));t.setMinHeight(dp(42));t.setFocusable(true);t.setOnClickListener(v->action.run());return t;
    }
    void append(View v,int gap){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(gap);page.addView(v,lp);
    }
    void flex(LinearLayout r,View child){r.addView(child,new LinearLayout.LayoutParams(0,-2,1));}
    LinearLayout card(){
        LinearLayout l=column();l.setBackground(bg(WHITE,17));l.setPadding(dp(13),dp(3),dp(12),dp(3));append(l,9);return l;
    }
    void line(LinearLayout c){View v=new View(this);v.setBackgroundColor(0xffe6eee9);c.addView(v,new LinearLayout.LayoutParams(-1,dp(1)));}
    void note(String s){TextView t=text(s,13,MUTED,false);t.setLineSpacing(dp(2),1f);append(t,12);}
    void render(){
        page.removeAllViews();
        LinearLayout head=row();ImageView logo=new ImageView(this);logo.setImageResource(getApplicationInfo().icon);head.addView(logo,dp(36),dp(36));
        TextView name=text("Still",26,INK,true);name.setPadding(dp(8),0,0,0);flex(head,name);
        head.addView(button("Open Instagram  ↗",WHITE,INK,this::launch));append(head,0);
        LinearLayout tabs=row();tabs.setBackground(bg(0xffecf0ea,24));
        flex(tabs,button("Today",people?MUTED:WHITE,people?0:GREEN,()->{people=false;render();}));
        flex(tabs,button("Interactions",!people?MUTED:WHITE,!people?0:GREEN,()->{people=true;render();}));append(tabs,15);
        if(people)showHistory();else today();
    }
    void launch(){
        Intent open=getPackageManager().getLaunchIntentForPackage(Storage.INSTAGRAM);
        if(open==null){alert("Instagram isn’t installed","Install the official Instagram app from Google Play, then return to Still. Instagram Lite and browsers aren’t supported.");return;}
        try{startActivity(open);}catch(ActivityNotFoundException e){alert("Couldn’t launch Instagram","Check that the official Instagram app is enabled.");}
    }
    void alert(String title,String message){new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK",null).show();}
    String duration(long ms){long sec=ms/1000;return sec<60?sec+"s":sec<3600?sec/60+"m "+sec%60+"s":sec/3600+"h "+sec/60%60+"m";}
    void today(){
        StillLimits s=Storage.load(p);
        FrameLayout scene=new FrameLayout(this);scene.setBackground(bg(INK,20));scene.setClipToOutline(true);
        scene.addView(new Horizon(),new FrameLayout.LayoutParams(-1,-1));
        LinearLayout totals=column();totals.setPadding(dp(17),dp(17),dp(12),dp(15));
        TextView over=text("TIME ON INSTAGRAM",10,0xffd2e9de,true);over.setLetterSpacing(.12f);totals.addView(over);
        TextView clock=text(duration(s.activeMs),39,WHITE,true);clock.setPadding(0,dp(3),0,dp(15));totals.addView(clock);
        totals.addView(text(duration(s.reelMs)+"  Reels time     ·     "+s.plays+"  Reels viewed",13,WHITE,true));
        scene.addView(totals);append(scene,14);
        boolean active=FocusService.connected&&p.getBoolean("enabled",false);
        LinearLayout state=row();state.setBackground(bg(active?SOFT:0xffffedd6,15));state.setPadding(dp(12),dp(9),dp(9),dp(9));
        LinearLayout copy=column();copy.addView(text(active?"Focus is on":"Focus is off",15,INK,true));
        copy.addView(text(active?"Official Instagram app":"Set up to apply limits",12,MUTED,false));flex(state,copy);
        state.addView(button(active?"Manage":"Set up",WHITE,INK,this::setup));append(state,12);
        LinearLayout heading=row();flex(heading,text("Daily controls",18,INK,true));heading.addView(text("Reset at midnight",12,MUTED,false));append(heading,17);
        LinearLayout controls=card();
        option(controls,"Reels time","Daily viewer time","timeEnabled",true,"minutes",15,1440,"min");
        option(controls,"Reel count","Daily maximum","countEnabled",true,"count",10,9999,"Reels");
        option(controls,"Only Reels sent to me","Recognized incoming shares","sharedOnly",false,null,0,0,"");
        option(controls,"Break reminder","Time on Instagram","reminders",true,"interval",30,1440,"min");
        note("Tap a number to edit. Viewer time and incoming shares are estimated from Instagram’s screen labels.");
        append(button("How Still works",GREEN,SOFT,()->alert("What Still can see","Still opens the official Instagram app. When enabled, it checks Instagram screen labels and taps locally. It estimates time in the Reels viewer and covers it when a limit is reached. Audio may continue until you leave the viewer.\n\nIncoming shares are inferred from the message layout. Unknown shares may be blocked, and layouts can change. Other video surfaces may be missed. Still works across Instagram accounts on this phone.")),12);
    }
    void setup(){
        boolean active=FocusService.connected&&p.getBoolean("enabled",false);
        String explanation="Still uses Android Accessibility to inspect Instagram screen labels, layout and taps. Android can grant broad screen access. Still filters for the official Instagram app and skips editable and password fields.\n\nIt estimates usage, recognizes incoming Reels and shows an overlay for limits and breaks. It goes Back or Home only when you tap that control. Optional interaction history reads visible Notifications rows.\n\nData stays on this phone. Still has no internet permission. You can stop monitoring here or turn the service off in Android Accessibility settings.";
        AlertDialog.Builder b=new AlertDialog.Builder(this).setTitle(active?"Manage Instagram focus":"Enable Instagram focus?").setMessage(explanation).setNegativeButton("Cancel",null);
        if(active)b.setNeutralButton("Pause",(d,w)->{p.edit().putBoolean("enabled",false).apply();render();});
        b.setPositiveButton(active?"Settings":"I agree",(d,w)->{
            p.edit().putBoolean("enabled",true).apply();
            if(!FocusService.connected||active){
                try{startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));}
                catch(ActivityNotFoundException e){alert("Open Accessibility settings","Find Still • Instagram focus in your Android Accessibility settings.");}
            }
            render();
        }).show();
    }
    void option(LinearLayout c,String title,String caption,String toggle,boolean initial,String setting,int value,int max,String unit){
        if(c.getChildCount()>0)line(c);
        LinearLayout r=row();r.setMinimumHeight(dp(65));r.setPadding(0,dp(8),0,dp(8));LinearLayout copy=column();
        copy.addView(text(title,15,INK,true));TextView desc=text(caption,12,MUTED,false);desc.setPadding(0,dp(3),0,0);copy.addView(desc);flex(r,copy);
        boolean on=p.getBoolean(toggle,initial);
        if(setting!=null){
            TextView field=button(p.getInt(setting,value)+" "+unit,INK,SOFT,()->number(title,setting,value,max,unit));
            field.setPadding(dp(9),dp(6),dp(9),dp(6));field.setContentDescription(title+" "+field.getText()+", edit");field.setMinimumHeight(dp(38));r.addView(field);
        }
        Switch sw=new Switch(this);sw.setChecked(on);sw.setContentDescription(title);sw.setMinimumHeight(dp(46));sw.setPadding(dp(5),0,0,0);
        int[][] states={{android.R.attr.state_checked},{}};
        sw.setTrackTintList(new ColorStateList(states,new int[]{0xff78c8b1,0xffcad3d0}));
        sw.setThumbTintList(new ColorStateList(states,new int[]{GREEN,0xff728681}));
        sw.setOnCheckedChangeListener((v,b)->{
            p.edit().putBoolean(toggle,b).apply();
            if(toggle.equals("history"))render();
        });r.addView(sw);copy.setOnClickListener(v->sw.toggle());c.addView(r);
    }
    void number(String title,String key,int value,int max,String unit){
        EditText ed=new EditText(this);ed.setInputType(InputType.TYPE_CLASS_NUMBER);ed.setText(String.valueOf(p.getInt(key,value)));ed.selectAll();
        ed.setGravity(Gravity.CENTER);ed.setTextSize(24);
        AlertDialog d=new AlertDialog.Builder(this).setTitle(title).setMessage("Choose 1–"+max+" "+unit).setView(ed)
            .setPositiveButton("Save",null).setNegativeButton("Cancel",null).create();
        d.setOnShowListener(x->{ed.requestFocus();d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            int n=0;try{n=Integer.parseInt(ed.getText().toString());}catch(NumberFormatException ignored){}
            if(n<1||n>max){ed.setError("Enter 1–"+max);return;}
            SharedPreferences.Editor write=p.edit().putInt(key,n);if(key.equals("interval"))write.putLong("ack",0);
            write.apply();d.dismiss();render();
        });});d.show();
    }
    void showHistory(){
        LinearLayout c=card();option(c,"Interaction history","Keep records for","history",false,"retention",7,30,"days");
        note("When focus and history are on, open Notifications inside Instagram. Still groups recognizable names and actions as you scroll. It can’t identify silent profile visitors.");
        if(!FocusService.connected||!p.getBoolean("enabled",false))append(button("Set up Instagram focus",WHITE,GREEN,this::setup),12);
        LinearLayout title=row();flex(title,text("People",19,INK,true));title.addView(button(filter+"  ▾",GREEN,SOFT,()->{
            String[] options={"All","Like","Comment","Follow","Reply","Mention","Tag"};
            new AlertDialog.Builder(this).setTitle("Filter activity").setItems(options,(d,i)->{filter=options[i];render();}).show();
        }));append(title,18);
        Map<String,Map<String,Integer>> groups=new TreeMap<>();JSONArray items=Storage.history(p,null);
        for(int i=0;i<items.length();i++){
            String[] pair=items.optJSONArray(i).optString(2).split("\\|");
            if(pair.length!=2||(!filter.equals("All")&&!filter.equals(pair[1])))continue;
            Map<String,Integer> group=groups.computeIfAbsent(pair[0],k->new TreeMap<>());
            group.put(pair[1],group.getOrDefault(pair[1],0)+1);
        }
        LinearLayout list=card();
        if(groups.isEmpty()){TextView empty=text("No interactions recorded here yet.",14,MUTED,false);empty.setPadding(0,dp(22),0,dp(22));list.addView(empty);}
        for(String user:groups.keySet()){
            if(list.getChildCount()>0)line(list);
            StringJoiner summary=new StringJoiner("  ·  ");
            for(Map.Entry<String,Integer> e:groups.get(user).entrySet())summary.add(e.getKey()+" × "+e.getValue());
            TextView label=text("@"+user,16,INK,true);label.setPadding(0,dp(12),0,dp(4));list.addView(label);
            TextView desc=text(summary.toString(),13,MUTED,false);desc.setPadding(0,0,0,dp(12));list.addView(desc);
        }
        append(button("Clear history",0xff9e4727,0xffffeada,()->new AlertDialog.Builder(this).setTitle("Delete recorded interactions?")
            .setMessage("This clears Still’s interaction history and turns off collection. Instagram itself is unchanged.")
            .setPositiveButton("Delete & turn off",(d,w)->{p.edit().remove("entries").putBoolean("history",false).apply();render();})
            .setNegativeButton("Cancel",null).show()),15);
    }
    final class Horizon extends View {
        final Paint pen=new Paint(Paint.ANTI_ALIAS_FLAG);
        Horizon(){super(MainActivity.this);}
        void hill(Canvas c,int color,float... points){
            Path path=new Path();path.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);
            path.close();pen.setColor(color);c.drawPath(path,pen);
        }
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight();if(h<1)return;
            c.scale(w/360,h/140);
            pen.setShader(new LinearGradient(0,0,0,100,0xff8fc6b8,0xffffd596,Shader.TileMode.CLAMP));c.drawRect(0,0,360,140,pen);pen.setShader(null);
            pen.setColor(0xffffedb4);c.drawCircle(275,49,28,pen);pen.setColor(0xffffab5e);c.drawCircle(275,49,23,pen);
            hill(c,0xff729c88,130,30,230,55,268,78,325,64,360,39,360,104,130,104);
            pen.setColor(0xff74aca8);c.drawRect(0,80,360,140,pen);
            pen.setColor(0xffffdf99);for(int i=0;i<6;i++)c.drawRect(251+i*4,82+i*4,293-i*3,83+i*4,pen);
            hill(c,0xff326e64,360,49,325,76,296,83,360,90);hill(c,0xff22534c,0,0,160,0,205,45,254,81,211,84,246,94,0,115);
            hill(c,0xff123f3e,360,74,335,91,287,105,270,116,0,102,0,140,360,140);
            pen.setShader(new LinearGradient(120,0,260,0,0xff113d3d,0x00113d3d,Shader.TileMode.CLAMP));c.drawRect(0,0,360,140,pen);pen.setShader(null);
            pen.setShader(new LinearGradient(0,85,0,138,0x00113d3d,0xff113d3d,Shader.TileMode.CLAMP));c.drawRect(0,85,360,140,pen);pen.setShader(null);
        }
    }
}
