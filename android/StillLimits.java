package local.still.focus;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.Instant;

/** Pure-Java daily limits. Supply monotonic time for foreground intervals. */
public final class StillLimits {
    public enum Decision { ALLOW, SHARED_ONLY, TIME, COUNT, REMINDER }
    public boolean timeEnabled=true,countEnabled=true,sharedOnly=false,reminders=true;
    public int minutes=15,count=10,interval=30;
    public long day=-1,activeMs=0,reelMs=0,plays=0,acknowledged=0;
    private boolean admitted=false,watching=false;
    private long last=-1;
    private String current="";
    public static long localDay(long wallTime) {
        return LocalDate.from(Instant.ofEpochMilli(wallTime).atZone(ZoneId.systemDefault())).toEpochDay();
    }
    public void pause() { last=-1; watching=false; }
    public void resetIfNeeded(long today) {
        if (today!=day) {
            day=today; activeMs=reelMs=plays=acknowledged=0;
            admitted=false;current="";pause();
        }
    }
    public void acknowledge() { acknowledged=activeMs/(Math.max(1,interval)*60000L); }
    public Decision tick(long today,long elapsed,boolean foreground,String reel,boolean playing,boolean received) {
        resetIfNeeded(today);
        if(!foreground){pause();return Decision.ALLOW;}
        long delta=last<0 ? 0 : Math.max(0,Math.min(2000,elapsed-last));
        last=elapsed;
        activeMs+=delta;
        if(watching)reelMs+=delta;
        watching=false;
        String key=reel==null?"":reel;
        if(!key.equals(current)) { current=key;admitted=false; }
        if(!key.isEmpty()){
            if(sharedOnly&&!received)return Decision.SHARED_ONLY;
            if(timeEnabled&&reelMs>=minutes*60000L)return Decision.TIME;
            if(countEnabled&&(plays>count||(!admitted&&plays>=count)))return Decision.COUNT;
        }
        if(reminders&&activeMs/(Math.max(1,interval)*60000L)>acknowledged)return Decision.REMINDER;
        watching=playing&&!key.isEmpty();
        if(watching&&!admitted){admitted=true;plays++;}
        return Decision.ALLOW;
    }
}
