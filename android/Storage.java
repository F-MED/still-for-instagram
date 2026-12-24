package local.still.focus;
import android.content.*;
import org.json.*;
import java.util.*;

final class Storage {
    static final String INSTAGRAM="com.instagram.android";
    static SharedPreferences prefs(Context c){return c.getSharedPreferences("native_still",Context.MODE_PRIVATE);}
    static void read(SharedPreferences p,StillLimits s){
        s.timeEnabled=p.getBoolean("timeEnabled",true);s.countEnabled=p.getBoolean("countEnabled",true);
        s.reminders=p.getBoolean("reminders",true);s.sharedOnly=p.getBoolean("sharedOnly",false);
        s.minutes=p.getInt("minutes",15);s.count=p.getInt("count",10);s.interval=p.getInt("interval",30);
    }
    static StillLimits load(SharedPreferences p){
        StillLimits s=new StillLimits();read(p,s);
        s.day=p.getLong("day",-1);s.activeMs=p.getLong("app",0);s.reelMs=p.getLong("watch",0);
        s.plays=p.getLong("plays",0);s.acknowledged=p.getLong("ack",0);
        s.resetIfNeeded(StillLimits.localDay(System.currentTimeMillis()));return s;
    }
    static void save(SharedPreferences p,StillLimits s){
        p.edit().putLong("app",s.activeMs).putLong("watch",s.reelMs).putLong("day",s.day)
         .putLong("plays",s.plays).putLong("ack",s.acknowledged).apply();
    }
    static JSONArray history(SharedPreferences p,Map<String,String> visible){
        long now=System.currentTimeMillis(),cutoff=now-p.getInt("retention",7)*86400000L;
        JSONArray a=new JSONArray(),kept=new JSONArray();
        try{a=new JSONArray(p.getString("entries","[]"));}catch(JSONException ignored){}
        Set<String> seen=new HashSet<>();
        for(int i=0;i<a.length();i++){
            JSONArray e=a.optJSONArray(i);
            if(e!=null && e.optLong(0)>cutoff && seen.add(e.optString(1)))kept.put(e);
        }
        if(visible!=null && p.getBoolean("history",false)){
            for(Map.Entry<String,String> item:visible.entrySet()){
                if(!seen.add(item.getKey()))continue;
                kept.put(new JSONArray().put(now).put(item.getKey()).put(item.getValue()));
            }
        }
        while(kept.length()>500)kept.remove(0);
        String raw=kept.toString();
        if(!raw.equals(p.getString("entries","[]")))p.edit().putString("entries",raw).apply();
        return kept;
    }
}
