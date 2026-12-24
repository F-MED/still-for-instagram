package local.still.focus;
import java.util.*;
import java.util.regex.*;

/** Interpret accessibility labels. Never retain free-form screen text. */
final class ReelScreen {
    boolean viewer,selected,conversation,notifications,paused,actions,video;
    String author="";
    static String lower(String s){return s==null?"":s.toLowerCase(Locale.ROOT);}
    static boolean has(String s,String... keys){for(String k:keys)if(s.contains(k))return true;return false;}
    static boolean pager(String id){return has(id,"clips_pager","clips_viewer","clips_video","reels_pager","reels_viewer","clips_swipe","clips_view_pager","clips_recycler");}
    void visit(String id,String description,boolean isSelected){
        String d=lower(description).trim();
        if(pager(id) && !has(id,"tab_bar","preview","thumbnail")) viewer=true;
        if(isSelected&&(id.endsWith("clips_tab")||id.endsWith("reels_tab")||d.equals("reels")||d.equals("aba reels")||d.equals("reels tab")))selected=true;
        if(has(id,"clips_like","clips_action","clips_comment","clips_share","clips_author","clips_bottom","clips_title","reels_like"))actions=true;
        if(has(id,"video_view","video_container","clips_video","video_player","clips_media")||has(d,"reel by ","reel de "))video=true;
        if(has(id,"direct_thread","direct_message_","row_message_","message_composer","thread_composer","message_list_view"))conversation=true;
        if(has(id,"newsfeed_row","row_newsfeed","notification_row","activity_feed","notification_list","newsfeed_recycler")||d.matches("notifications|notificações|notificaciones"))notifications=true;
        if(has(d,"video paused","reel paused","vídeo pausado","reproduzir vídeo","resume video"))paused=true;
    }
    boolean isReel(){return viewer || selected || (actions && video && !conversation);}
    static boolean share(String id,String d){
        return has(id,"reel_share","clips_share","clip_share","direct_message_clip","direct_message_reel","direct_media_share","direct_message_media_share","row_message_media_share")
            || Pattern.compile("\\breels?\\b",Pattern.CASE_INSENSITIVE).matcher(d).find();
    }
    static boolean inbound(String hints,int left,int right,int width,boolean rtl){
        String text=lower(hints);
        if(has(text,"outgoing","_self","sent by you","you sent","você enviou","enviaste","from_me","is_sender"))return false;
        if(has(text,"incoming","received from","sent you a reel","te enviou um reel","te envió un reel","_received"))return true;
        if(width<=0 || right<=left || right-left>width*.87 || left<0 || right>width)return false;
        return rtl ? left-(width-right)>width*.10 : width-right-left>width*.10;
    }
    static final Pattern EVENT=Pattern.compile("(?i)^\\s*@?([a-z0-9._]{1,30})\\s+(liked your|curtiu (?:sua|seu|a sua|o seu)|commented(?: on your|:)|comentou(?: em|:| na| no)|comentó(?: en|:)|started following you|followed you|começou a seguir você|empezó a seguirte|mentioned you|mencionou você|te mencionó|tagged you|marcou você|te etiquetó|replied to your|respondeu (?:a|ao|à)|respondió a tu)");
    static String event(String raw){
        if(raw.length()>512)return null;
        Matcher m=EVENT.matcher(raw);
        if(!m.find())return null;
        String v=lower(m.group(2));
        String kind=has(v,"liked","curtiu")?"Like":has(v,"comment","coment")?"Comment":has(v,"follow","seguir")?"Follow":has(v,"mention","mencion")?"Mention":has(v,"tagged","marcou","etiquet")?"Tag":"Reply";
        return lower(m.group(1))+"|"+kind;
    }
    // One received click permits only the first recognized Reel in that viewer.
    static final class Session {
        long permitUntil=-1,lastChange=-10000;
        int serial=0,index=-1;
        boolean received,inside;
        String author="";
        void click(boolean fromOther,long now){ permitUntil=fromOther?now+5500:-1; }
        void leave(){inside=received=false;index=-1;author="";}
        void end(){leave();permitUntil=-1;}
        String read(boolean reel,String who,int position,boolean swipe,long now){
            if(!reel){leave();return "";}
            if(!inside){
                inside=true;received=permitUntil>=now;permitUntil=-1;
                serial++;lastChange=now;
            } else {
                boolean changed=position>=0 && index>=0 && position!=index;
                boolean newAuthor=!who.isEmpty() && !author.isEmpty() && !who.equals(author);
                if((changed||newAuthor||swipe) && now-lastChange>550){
                    serial++;lastChange=now;received=false;
                }
            }
            if(position>=0)index=position;
            if(!who.isEmpty())author=who;
            return "reel-"+serial;
        }
    }
}
