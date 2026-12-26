package local.slimeui;

import java.util.*;
import me.matl114.managers.config.Ref;
import me.matl114.managers.input.MultiKeyBind;
import me.matl114.hacks.utils.config.WrapColor;
import me.matl114.hacks.utils.config.WidgetPos;
import me.matl114.hacks.utils.config.Vec2;
import me.matl114.hacks.utils.config.TracingOption;
import static local.slimeui.Canvas.*;
import static local.slimeui.SlimeUI.*;
import local.slimeui.SlimeCompat.Entry;

/** The header, first key binding, grouped settings and bottom controls keep their own hit areas. */
final class SettingsView {
    private final Browser b;
    private final Canvas ui;
    private final Set<String> closed=new HashSet<>();
    private final Map<String,Double> ranges=new HashMap<>();
    final Map<String,Canvas.Hit> inputs=new HashMap<>();
    private record Line(String group,Entry entry){}
    SettingsView(Browser b){this.b=b;ui=b.ui;}
    void reset(){closed.clear();ranges.clear();inputs.clear();}
    void draw(){
        Item item=b.detail;
        inputs.clear();
        var refs=new ArrayList<>(SlimeCompat.entries(item.module()).stream()
            .filter(e->e.shouldShow()&&e.ref()!=item.module().getBindFlag()).toList());
        var rows=new ArrayList<Line>();
        Entry key=!refs.isEmpty()&&refs.getFirst().ref().getValue() instanceof MultiKeyBind?refs.removeFirst():null;
        if(!refs.isEmpty())for(var section:SlimeCompat.groups(refs).entrySet()){
            var group=section.getKey();
            rows.add(new Line(group,null));
            if(!closed.contains(group))for(var e:section.getValue())rows.add(new Line(group,e));
        }
        int top=114+(key==null?0:42)-(item.description().isBlank()?24:0);
        int max=Math.max(1,(ui.h-244-top-64)/38);
        int n=Math.min(max,rows.size()),h=top+Math.max(1,n)*38+64,y=(ui.h-h)/2;
        ui.window(716,y,489,h,41,false);
        ui.icon(item.favorite()?"Resource":"bookmark_no",726,y+11,19,item.favorite()?ui.accent:TEXT);
        ui.add(717,y+2,38,38,null,k->{if(k==0){item.favorite(!item.favorite());UiAudio.click();}});
        ui.text(fit(item.name(),388),757,y+21,TEXT,false);
        ui.indicator(1185,y+21,0);
        ui.add(1165,y,40,41,null,k->{if(k==0||k==1){b.inspect(null);UiAudio.click();}});
        int line=y+63;
        if(!item.description().isBlank()){
            ui.text(fit(item.description().replace('\n',' '),455),732,line,TEXT,false);line+=26;
        }
        String cat=tr("widget.click-gui.module-group-name."+item.group(),item.group());
        ui.text("SlimefunHelper",732,line,ui.highlight,false);
        ui.text(fit("/ "+cat+" / "+item.module().getName(),321),737+(int)measure("SlimefunHelper"),line,SOFT,false);
        if(key!=null)control(key,line+33,true);
        int pos=y+top;
        ui.rect(732,pos-8,456,2,0,ui.surface,255);
        int start=b.scroll("detail",716,y+41,489,h-105,n,rows.size());
        if(n==0)ui.text("此模块使用 Slime 的专用控件",960,pos+19,SOFT,true);
        for(int i=0;i<n;i++){
            var r=rows.get(start+i);
            int cy=pos+i*38+15;
            if(r.entry==null){
                var group=r.group;
                String title=SlimeCompat.title(group);
                if(title.startsWith("config.index."))title=title.substring(title.lastIndexOf('.')+1).replace('-',' ');
                boolean folded=closed.contains(group);
                ui.band(725,cy-15,471,31,5,ui.over(725,cy-15,471,31)?ui.surface1:ui.surface,215,true,folded);
                ui.text(fit(title,405),960,cy,ui.highlight,true);
                ui.chevron(1182,cy,folded);
                ui.add(725,cy-15,471,31,null,k->{
                    if(k!=0&&k!=1)return;
                    if(!closed.add(group))closed.remove(group);
                    UiAudio.click();
                });
            }else{
                boolean end=i==n-1||rows.get(start+i+1).entry==null;
                ui.band(725,cy-22,471,38,4,ui.base,204,false,end);
                control(r.entry,cy-4,false);
            }
        }
        ui.rect(732,y+h-52,456,2,0,ui.surface,255);
        if(item.module().hasBindFlag())ui.check("启用",733,y+h-25,item.active(),item::toggle);
        ui.text(fit(b.message,268),958,y+h-25,ui.highlight,true);
        ui.button("高级编辑",1109,y+h-41,79,32,false,b::advanced);
    }
    private void control(Entry e,int cy,boolean primary){
        var r=e.ref();var value=r.getValue();var opt=SlimeCompat.choice(value);
        boolean reset=r.hasDefaultValue();
        int right=primary?1187:1193,edge=right-(reset?35:0),lx=primary?735:729;
        String name=primary?"快捷键":label(e);
        int count=ui.hits.size(),from=edge;
        if(value instanceof MultiKeyBind key){
            from=edge-250;
            ui.button(b.listen==r?"请按键…":key.isEmpty()?"未绑定":key.getKeyStr(),from,cy-16,86,32,r==b.listen,()->b.capture(r));
            selector(key.isToggleOnRelease()?"松开":"按下",from+89,cy,90,()->b.write(r,key.withToggleOnRelease(!key.isToggleOnRelease())));
            ui.check("原版",from+183,cy,key.isAllowVanilla(),()->{UiAudio.click();b.write(r,key.withAllowVanilla(!key.isAllowVanilla()));});
        }else if(value instanceof Boolean flag){
            from=edge-29;ui.check("",from,cy,flag,()->{UiAudio.click();b.write(r,!flag);});
        }else if(value instanceof WrapColor col){
            int rgb=col.asRGB()&0xffffff;
            String hex=String.format("#%06X",rgb);
            from=edge-115;
            Runnable edit=()->b.entry=new TextEntry(name,hex,s->b.write(r,new WrapColor(new java.awt.Color(Appearance.hex(s)))));
            ui.rect(from,cy-17,34,34,0,rgb,255);ui.add(from,cy-17,34,34,null,k->{if(k==0){UiAudio.click();edit.run();}});
            ui.button(hex,edge-78,cy-16,78,32,false,edit);
        }else if(value instanceof TracingOption t){
            from=edge-161;
            ui.check("边框",from,cy,t.box(),()->{UiAudio.click();b.write(r,new TracingOption(!t.box(),t.line()));});
            ui.check("追踪线",from+71,cy,t.line(),()->{UiAudio.click();b.write(r,new TracingOption(t.box(),!t.line()));});
        }else if(value instanceof WidgetPos pos&&(pos.type==0||pos.type==1)){
            from=edge-349;
            selector(pos.type==0?"比例":"像素",from,cy,91,()->b.write(r,pos.withType(pos.type==0?1:0)));
            var point=pos.type==0?pos.toPercentage():pos.toLength();
            for(int i=0;i<2;i++){
                boolean x=i==0;
                double v=x?point.x():point.y();
                int left=from+94+i*129;
                String title=String.format(Locale.ROOT,pos.type==0?"%.5f":"%.0f",v);
                java.util.function.DoublePredicate set=n->{
                    if(!Double.isFinite(n)||Math.abs(n)>1e9)return false;
                    Vec2 vec=new Vec2(x?n:point.x(),x?point.y():n);
                    return b.write(r,pos.type==0?pos.withPercentage(vec):pos.withLength(vec));
                };
                input(title,left,cy,80,()->b.entry=new TextEntry(name+(x?" X":" Y"),title,s->set.test(Double.parseDouble(s))));
                double step=pos.type==0?.01:1;
                ui.button("+",left+83,cy-16,21,32,false,()->set.test(v+step));
                ui.button("−",left+107,cy-16,20,32,false,()->set.test(v-step));
            }
        }else if(value instanceof Enum<?> choice){
            from=edge-202;int middle=from+101;
            selector(choice.name(),from,cy,202,()->{
                Object[] values=choice.getDeclaringClass().getEnumConstants();
                b.write(r,values[Math.floorMod(choice.ordinal()+(ui.mx<middle?-1:1),values.length)]);
            });
        }else if(opt!=null){
            from=edge-202;int middle=from+101;
            selector(opt.value(),from,cy,202,()->{
                int index=Math.floorMod(opt.values().indexOf(opt.value())+(ui.mx<middle?-1:1),opt.values().size());
                Object next=opt.with(opt.values().get(index));
                if(next!=null)b.write(r,next);else b.advanced();
            });
        }else if(TextEntry.numeric(value)||value instanceof String s&&!s.contains("\n")&&s.length()<=2048){
            boolean slider=value instanceof Integer||value instanceof Double;
            from=edge-(slider?297:198);
            input(String.valueOf(value),from,cy,slider?80:198,()->b.entry=new TextEntry(name,value.toString(),s->b.write(r,TextEntry.parse(value,s))));
            if(slider){
                double current=((Number)value).doubleValue();
                double high=ranges.computeIfAbsent(e.keyName(),k->Math.max(value instanceof Integer?10.:1.,Math.abs(current)*2));
                double low=current<0?-high:0;
                if(current<0)ranges.put(e.keyName()+".negative",1.);
                if(ranges.containsKey(e.keyName()+".negative"))low=-high;
                double floor=low,span=high-low;
                int initial=Math.clamp(Math.round((current-floor)*1000/span),0,1000);
                b.slider(from+90,cy,198,initial,1000,z->{
                    double n=floor+z*span/1000;
                    if(value instanceof Integer)b.write(r,Math.clamp(Math.round(n),Integer.MIN_VALUE,Integer.MAX_VALUE));
                    else b.write(r,Math.round(n*100000.)/100000.);
                },()->{});
            }
        }else{
            from=edge-145;ui.button("高级编辑…",from,cy-16,145,32,false,b::advanced);
        }
        if(ui.hits.size()>count)inputs.put(e.keyName(),ui.hits.get(count));
        ui.text(fit(name,from-lx-7),lx,cy,TEXT,false);
        if(reset){
            ui.rect(right-32,cy-16,32,32,3,ui.over(right-32,cy-16,32,32)?ui.surface1:ui.surface,255);
            ui.icon("reset",right-25,cy-9,18,TEXT);
            ui.add(right-32,cy-16,32,32,null,k->{if(k==0){r.resetValue();ranges.remove(e.keyName());UiAudio.click();}});
        }
    }
    private void selector(String value,int x,int cy,int width,Runnable action){
        ui.rect(x,cy-16,width,32,3,ui.surface1,214);
        ui.rect(x+2,cy-14,width-4,28,2,ui.surface,185);
        ui.rect(x+10,cy-3,6,6,3,ui.accent,255);
        ui.text(fit(value,width-41),x+21,cy,ui.highlight,false);
        ui.chevron(x+width-13,cy,false);
        ui.add(x,cy-16,width,32,null,k->{if(k==0){UiAudio.click();action.run();}});
    }
    private void input(String text,int x,int cy,int width,Runnable edit){
        ui.rect(x,cy-16,width,32,3,ui.surface,255);
        ui.rect(x+2,cy-14,width-4,28,2,ui.base,255);
        ui.text(fit(text,width-8),x+5,cy,ui.overlay,false);
        ui.add(x,cy-16,width,32,null,k->{if(k==0){UiAudio.click();edit.run();}});
    }
}
