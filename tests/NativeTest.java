package local.still.focus;

import static local.still.focus.StillLimits.Decision.*;

public class NativeTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        StillLimits s=new StillLimits();
        s.count=1;s.interval=1;
        check(s.tick(1,1000,true,"a",true,true)==ALLOW);
        check(s.tick(1,2000,true,"a",false,true)==ALLOW);
        check(s.plays==1 && s.reelMs==1000);
        check(s.tick(1,3000,true,"a",true,true)==ALLOW);
        check(s.reelMs==1000 && s.plays==1);
        check(s.tick(1,4000,true,"b",true,false)==COUNT);
        s.sharedOnly=true;
        check(s.tick(1,5000,true,"b",true,false)==SHARED_ONLY);
        s.countEnabled=false;
        check(s.tick(1,6000,true,"b",true,true)==ALLOW);
        check(s.plays==2);
        s.minutes=1;s.reelMs=59500;
        check(s.tick(1,7000,true,"b",true,true)==TIME);
        check(s.tick(1,8000,true,"",false,false)==ALLOW);
        s.activeMs=59999;
        check(s.tick(1,9000,true,"",false,false)==REMINDER);s.acknowledge();
        check(s.tick(1,10000,true,"",false,false)==ALLOW);
        long before=s.activeMs;
        s.tick(1,11000,false,"",false,false);s.tick(1,55000,true,"",false,false);
        check(s.activeMs==before);
        s.tick(2,56000,true,"",false,false);check(s.activeMs==0 && s.reelMs==0 && s.plays==0);
        ReelScreen ui=new ReelScreen();
        ui.visit("com.instagram.android:id/clips_tab","Reels",false);check(!ui.isReel());
        ui.visit("com.instagram.android:id/clips_tab","Reels",true);check(ui.isReel());
        ui=new ReelScreen();
        ui.visit("com.instagram.android:id/clips_viewer_view_pager","",false);check(ui.isReel());
        check(ReelScreen.inbound("incoming",20,220,360,false));
        check(!ReelScreen.inbound("you sent a reel",20,220,360,false));
        check(!ReelScreen.inbound("",125,340,360,false));
        check(ReelScreen.inbound("",20,220,360,false));
        check(!ReelScreen.inbound("",0,360,360,false));
        check(ReelScreen.share("direct_message_clip",""));
        ReelScreen.Session r=new ReelScreen.Session();
        r.click(true,100);
        String a=r.read(true,"a",1,false,1000);check(r.received);
        check(r.read(true,"a",1,false,2200).equals(a)&&r.received);
        check(!r.read(true,"b",2,false,3500).equals(a)&&!r.received);
        r.end();r.click(true,5000);r.read(true,"a",1,false,18000);check(!r.received);
        check("alex|Like".equals(ReelScreen.event("alex liked your photo.")));
        check("lu|Comment".equals(ReelScreen.event("lu comentou: legal")));
        check(ReelScreen.event("alex sent a message")==null);
        System.out.println("PASS: native limits, pause, counter, reminders, rollover, share recognition, next Reel and interaction labels.");
    }
}
