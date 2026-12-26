package local.slimeui;

import java.util.HashMap;
import java.util.Map;

/** Frame-rate independent transitions. Reversals continue from the visible value. */
final class Motion {
    static final int HOVER=200, ACTIVE=300, TAB=300, FOLD=300;
    private final Map<String,Track> tracks=new HashMap<>();
    private long now;
    private boolean active;
    private static final class Track {
        double from,target;
        long start;
        int duration;
        boolean quartic;
        Track(double v){from=target=v;}
        double value(long frame){
            if(duration==0)return target;
            double t=Math.clamp((frame-start)/(duration*1_000_000.0),0,1);
            if(t>=1){duration=0;return target;}
            if(quartic){double a=1-t;t=1-a*a*a*a;}
            return from+(target-from)*t;
        }
    }
    void begin(long now){this.now=now;active=false;}
    boolean needsFrame(long time){return active&&time-now>=8_000_000L;}
    void reset(){tracks.clear();active=false;}
    double to(String id,double initial,double target,int duration,boolean quartic){
        Track x=tracks.get(id);
        if(x==null){x=new Track(initial);tracks.put(id,x);}
        if(x.target!=target||duration==0){
            x.from=x.value(now);x.target=target;x.start=now;
            x.duration=x.from==target?0:duration;x.quartic=quartic;
        }
        double value=x.value(now);
        if(x.duration>0)active=true;
        return value;
    }
    int follow(String id,int target,int duration){
        return (int)Math.round(to(id,target,target,duration,true));
    }
    double hover(String id,boolean over){
        return to("hover."+id,0,over?1:0,over?HOVER:0,false);
    }
    double selected(String id,boolean on){
        return to("active."+id,on?1:0,on?1:0,ACTIVE,true);
    }
}
