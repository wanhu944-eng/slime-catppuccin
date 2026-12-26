package local.slimeui;

import java.util.*;
import static local.slimeui.SlimeUI.*;
import static local.slimeui.Canvas.W;

/** Slime 1.5.0 reference columns. Folding leaves other windows where the user put them. */
final class PanelLayout {
    static final int TOP=75,WIDTH=214,BOTTOM=74;
    private static final int[] OFFSETS={8,248,488,728,968,1200,1433,1658};
    private double density=1;
    void density(double d){density=Math.max(.25,d);}
    int rows(int count){return (int)Math.round(count*Math.round(32.17*density)/density);}
    int inset(){return (int)Math.round(Math.max(2,Math.round(6.8*density*density))/density);}
    int header(){return 41;}
    int start(){return header()+inset();}
    static final String PIN="portable.position.",FOLD="portable.fold.",ORDER="portable.order";
    record Panel(String key,int x,int y,int count,int height){}
    private final Map<String,List<Item>> groups;
    private final List<List<String>> columns;
    private final List<String> raised=new ArrayList<>();
    private Panel drag;
    private double startX,startY;
    private boolean moved;
    private int targetX,targetY;

    PanelLayout(Map<String,List<Item>> groups){
        this.groups=groups;
        columns=columns(groups);
        for(String name:prefs.getProperty(ORDER,"").split(","))
            if(groups.containsKey(name)&&!raised.contains(name))raised.add(name);
    }
    private boolean legacy(){return !Boolean.parseBoolean(prefs.getProperty("standalone.layoutReset","false"));}
    private boolean folded(String name){
        String state=prefs.getProperty(FOLD+name);
        if(state!=null)return Boolean.parseBoolean(state);
        return legacy()&&"false".equals(prefs.getProperty("window."+name+".open"));
    }
    private int oldPosition(String key,String axis,int scale,int fallback){
        String s=prefs.getProperty("window."+key+"."+axis);
        if(s!=null)try{
            double fraction=Double.parseDouble(s);
            if(Double.isFinite(fraction))return (int)Math.round(Math.clamp(fraction,0,1)*scale);
        }catch(NumberFormatException ignored){}
        return fallback;
    }
    private int bottom(int h,int height){return Math.max(TOP,h-BOTTOM-height);}
    private Panel place(String key,int x,int y,int count,int h){
        int height=header()+(count==0?0:rows(count)+inset()*2);
        String saved=prefs.getProperty(PIN+key);
        if(drag!=null&&moved&&drag.key.equals(key)){
            x=targetX;y=targetY;
        }else if(saved!=null){
            String[] p=saved.split(",");
            if(p.length==2)try{
                int sx=Integer.parseInt(p[0]),sy=Integer.parseInt(p[1]);
                x=sx;y=TOP+(int)Math.round(Math.clamp(sy,0,10000)*(bottom(h,height)-TOP)/10000.0);
            }catch(NumberFormatException ignored){}
        }else if(legacy()){
            x=oldPosition(key,"x",W,x);
            y=oldPosition(key,"y",h,y);
        }
        return new Panel(key,Math.clamp(x,4,W-WIDTH-4),Math.clamp(y,TOP,bottom(h,height)),count,height);
    }
    List<Panel> visible(int h){
        var result=new ArrayList<Panel>();
        int col=0;
        double unit=1.07235*density;
        int chrome=(int)Math.ceil(unit*56)+2;
        int gap=(int)Math.round(25.5*density);
        int row=Math.max(1,(int)Math.round(density*32.17));
        int room=Math.max(2*row+2*chrome+gap,(int)Math.round((h-TOP)*density-84*unit));
        int full=Math.max(1,(int)Math.floor(Math.min(room-chrome,h*density-unit*200-120)/row));
        for(var names:columns){
            int y=TOP,x=OFFSETS[col++];
            int total=names.stream().mapToInt(k->groups.get(k).size()).sum();
            int left=Math.max(names.size(),(Math.min(room,full*row+chrome)-names.size()*chrome-(names.size()-1)*gap)/row);
            for(int i=0;i<names.size();i++){
                String key=names.get(i);
                int size=groups.get(key).size(),later=names.size()-1-i;
                int keep=later==1&&groups.get(names.getLast()).size()<=4?Math.min(left-1,groups.get(names.getLast()).size()):later;
                int count=Math.min(size,Math.clamp(Math.round((double)left*size/Math.max(1,total)),1,Math.max(1,left-keep)));
                left-=count;total-=size;
                result.add(place(key,x,y,folded(key)?0:count,h));
                y+=(int)Math.round((chrome+gap+count*row)/density);
            }
        }
        result.sort(Comparator.comparingInt(p->raised.indexOf(p.key)));
        return result;
    }
    boolean started(){return drag!=null;}
    boolean dragging(String id){return moved&&drag!=null&&drag.key.equals(id);}
    void start(Panel p,double mx,double my){
        drag=p;startX=mx;startY=my;moved=false;
    }
    void move(double x,double y,int h){
        if(drag==null)return;
        if(!moved&&Math.hypot(x-startX,y-startY)<5)return;
        if(!moved){raised.remove(drag.key);raised.add(drag.key);moved=true;}
        targetX=Math.clamp(Math.round(drag.x+x-startX),4,W-WIDTH-4);
        targetY=Math.clamp(Math.round(drag.y+y-startY),TOP,bottom(h,drag.height));
    }
    void release(double x,double y,int h){
        if(drag==null)return;
        move(x,y,h);
        if(moved){
            long position=Math.round((targetY-TOP)*10000.0/Math.max(1,bottom(h,drag.height)-TOP));
            prefs.setProperty(PIN+drag.key,targetX+","+position);
            prefs.setProperty(ORDER,String.join(",",raised));save();
        }else toggle(drag.key);
        cancel();
    }
    void cancel(){drag=null;moved=false;}
    void toggle(String name){
        prefs.setProperty(FOLD+name,String.valueOf(!folded(name)));save();UiAudio.click();
    }
    void reset(){
        cancel();raised.clear();
        prefs.stringPropertyNames().stream().filter(k->k.startsWith(PIN)||k.startsWith(FOLD)||k.equals(ORDER))
            .toList().forEach(prefs::remove);
        prefs.setProperty("standalone.layoutReset","true");save();
    }
}
