package local.slimeui;

import net.minecraft.*;
import java.util.*;
import me.matl114.managers.input.MultiKeyBind;
import me.matl114.managers.input.KeyCode;
import me.matl114.managers.config.Ref;
import static local.slimeui.SlimeUI.*;
import static local.slimeui.Canvas.*;
import static local.slimeui.UiAudio.*;

final class Browser extends class_437 {
    enum Page{
        MODULES("模块"), CONFIG("配置"), THEME("界面"), KEYS("快捷键"), FRIENDS("好友"),
        MACROS("命令宏"), RESOURCES("资源"), PATH("Baritone"), STARS("收藏"), FIND("搜索");
        final String label;
        Page(String label){this.label=label;}
    }
    final Map<String,List<Item>> groups=registry();
    final List<Item> all=groups.values().stream().flatMap(List::stream).toList();
    final Canvas ui=new Canvas();
    final class_437 parent;
    final Map<String,Integer> offsets=new HashMap<>();
    final PanelLayout layout=new PanelLayout(groups);
    TextEntry entry;
    private java.util.function.IntConsumer sliding;
    private Runnable sliderEnd;
    private int sliderMax,sliderValue,sliderLeft,sliderWidth;
    List<Tone> choices=tones();
    final Appearance style=new Appearance(this);
    final SettingsView settings=new SettingsView(this);
    private final Set<Integer> held=new LinkedHashSet<>();
    private long last=-100;
    private int states;
    private final Map<String,Integer> expandedRows=new HashMap<>();
    private boolean ignoreRowInput;
    private boolean down;
    Page page=Page.MODULES;
    Ref<?> listen;
    Item detail,hover;
    String query="",filter="",message="";
    boolean audio;
    private long tipDue,closing;
    private boolean showTip;
    Browser(class_437 parent){
        super(class_2561.method_43470("Slime • Catppuccin"));
        this.parent=parent;
    }
    void inspect(Item item){detail=item;settings.reset();offsets.remove("detail");message="";clearHover();}
    void select(Page p){inspect(null);page=p;offsets.remove("list");if(p!=Page.KEYS)filter="";}
    private void clearHover(){hover=null;showTip=false;ui.dirty=true;}
    private double norm(double y){return y/Canvas.scale(field_22789,field_22790);}
    private double normX(double x){return norm(x-Canvas.left(field_22789,field_22790));}
    @Override public boolean method_25421(){return false;}
    @Override public void method_25419(){
        if(parent!=null){field_22787.method_1507(parent);return;}
        if(closing==0)closing=System.nanoTime();
    }
    @Override public void method_25432(){layout.cancel();endSlide();flush();ui.close();clearHover();down=false;super.method_25432();}
    @Override public void method_25420(class_332 ctx,int x,int y,float delta){
        if(field_22787.field_1687==null)method_57728(ctx,delta);
    }
    @Override public void method_25394(class_332 ctx,int x,int y,float delta){
        if(field_22789>0&&field_22790>0)ui.draw(ctx,field_22789,field_22790,this::paint,closing);
    }
    @Override public void method_25393(){
        if(closing!=0&&System.nanoTime()-closing>=UiTexture.FADE_NS){if(field_22787.field_1755==this)field_22787.method_1507(parent);return;}
        if(hover!=null&&!showTip&&class_156.method_658()>=tipDue){showTip=true;ui.dirty=true;}
        int check=0;
        for(var item:all)check=check*31+(item.active()?1:0);
        if(check!=states){states=check;ui.dirty=true;}
    }
    @Override public void method_16014(double x,double y){
        if(closing!=0)return;
        double px=normX(x),py=norm(y);
        if(down&&(layout.started()||sliding!=null)){drag(px,py);return;}
        if(px==ui.mx&&py==ui.my)return;
        var before=ui.at(ui.mx,ui.my);
        var after=ui.at(px,py);
        ui.mx=px;ui.my=py;
        if(before!=after||showTip)ui.dirty=true;
        if(down||field_22787.field_1755!=this||field_22787.method_18506()!=null)return;
        Item item=after==null?null:after.item();
        if(item==hover)return;
        hover=item;showTip=false;
        long now=class_156.method_658();tipDue=now+500;
        if(hover!=null&&now-last>=28&&UiAudio.wheel())last=now;
    }
    @Override public boolean method_25402(class_11909 e,boolean twice){
        double x=e.comp_4798(),y=e.comp_4799();int button=e.method_74245();
        if(closing!=0)return true;
        down=true;
        if(listen!=null){held.add(KeyCode.getKeyCodeFromMouseAction(button));finish(false);return true;}
        ui.mx=normX(x);ui.my=norm(y);
        if(style.focused()&&!ui.over(1006,(ui.h-486+1)/2+193,166,32)){entry=null;ui.dirty=true;}
        var hit=ui.at(ui.mx,ui.my);
        if(hit!=null){ui.dirty=true;hit.action().accept(button);}
        return true;
    }
    private void drag(double x,double y){
        ui.mx=x;ui.my=y;
        if(layout.started())layout.move(x,y,ui.h);
        if(sliding!=null){
            int value=Math.clamp(Math.round((x-sliderLeft)*sliderMax/sliderWidth),0,sliderMax);
            if(value!=sliderValue){sliding.accept(value);sliderValue=value;}
        }
        ui.dirty=true;
    }
    private void endSlide(){
        if(sliding!=null){
            sliding=null;
            var done=sliderEnd;sliderEnd=null;done.run();
        }
    }
    @Override public boolean method_25403(class_11909 e,double dx,double dy){
        double x=e.comp_4798(),y=e.comp_4799();int button=e.method_74245();
        if(button==0&&down&&(layout.started()||sliding!=null))drag(normX(x),norm(y));
        return true;
    }
    @Override public boolean method_25406(class_11909 e){
        double x=e.comp_4798(),y=e.comp_4799();int button=e.method_74245();
        if(button==0&&(layout.started()||sliding!=null)){
            drag(normX(x),norm(y));
            layout.release(ui.mx,ui.my,ui.h);endSlide();clearHover();
        }
        down=false;return true;
    }
    @Override public boolean method_25401(double x,double y,double dx,double dy){
        if(closing!=0||down||entry!=null||listen!=null)return true;
        if(dy!=0)for(int i=ui.scroll.size()-1;i>=0;i--){
            var area=ui.scroll.get(i);
            if(area.at(normX(x),norm(y))){area.action().accept(dy<0?3:-3);clearHover();break;}
        }
        return true;
    }
    @Override public boolean method_25404(class_11908 e){
        if(closing!=0)return true;
        int key=e.comp_4795(),mods=e.comp_4797();
        if(entry!=null){entry.key(this,key,mods);return true;}
        if(layout.started()||sliding!=null){
            if(key==256){layout.cancel();endSlide();down=false;clearHover();}
            return true;
        }
        if(listen!=null){
            if(key==256)finish(true);
            else if(key==259||key==261){held.clear();finish(false);}
            else if(key>0)held.add(key);
            return true;
        }
        if((mods&2)!=0&&key==70){select(Page.FIND);return true;}
        if(key==256){
            if(detail!=null)inspect(null);
            else if(page!=Page.MODULES)select(Page.MODULES);
            else method_25419();
            return true;
        }
        if(detail==null&&(page==Page.FIND||page==Page.KEYS)){
            String input=page==Page.KEYS?filter:query;
            if(key==259&&!input.isEmpty())input=input.substring(0,input.offsetByCodePoints(input.length(),-1));
            if((mods&2)!=0&&key==86){
                var clip=field_22787.field_1774.method_1460().strip();
                input+=clip.substring(0,Math.min(clip.length(),Math.max(0,100-input.length())));
            }
            if(page==Page.KEYS)filter=input;else query=input;
            offsets.remove("list");clearHover();return true;
        }
        return super.method_25404(e);
    }
    @Override public boolean method_25400(class_11905 e){
        int code=e.comp_4793();
        if(entry!=null){
            if(e.method_74227()&&(e.comp_4794()&2)==0)entry.append(e.method_74226());
            ui.dirty=true;return true;
        }
        if(listen==null&&detail==null&&(page==Page.FIND||page==Page.KEYS)&&Character.isValidCodePoint(code)&&e.method_74227()&&(e.comp_4794()&2)==0){
            if(page==Page.KEYS){if(filter.length()<100)filter+=e.method_74226();}
            else if(query.length()<100)query+=e.method_74226();offsets.remove("list");clearHover();return true;
        }
        return listen!=null||super.method_25400(e);
    }
    @Override public boolean method_16803(class_11908 e){
        if(listen==null)return super.method_16803(e);
        if(held.contains(e.comp_4795()))finish(false);
        return true;
    }
    private void paint(){
        paintPage();
        if(entry!=null&&!style.focused())entry.draw(this);
    }
    private void paintPage(){
        if(detail!=null){settings.draw();return;}
        toolbar();
        switch(page){
            case MODULES -> modules();
            case THEME -> style.draw();
            default -> list();
        }
        ui.text("Ctrl + F - 搜索模块",0,ui.h-54,TEXT,false);
        ui.text("左键 - 切换模块",0,ui.h-32,TEXT,false);
        ui.text("右键 - 打开模块设置",0,ui.h-10,TEXT,false);
        String credit="Catppuccin Theme by Pindour";
        ui.text(credit,W-(int)measure(credit),ui.h-10,TEXT,false);
        if(showTip&&hover!=null&&!down&&ui.at(ui.mx,ui.my)!=null&&ui.at(ui.mx,ui.my).item()==hover){
            var lines=hover.tip().lines().limit(5).map(s->fit(s,580)).toList();
            int width=20+lines.stream().mapToInt(s->(int)measure(s)).max().orElse(0);
            int height=14+lines.size()*23;
            int lx=Math.clamp((int)ui.mx+14,4,W-width-4),ly=Math.clamp((int)ui.my+12,4,ui.h-height-4);
            ui.rect(lx,ly,width,height,6,ui.head,245);
            for(int i=0;i<lines.size();i++)ui.text(lines.get(i),lx+10,ly+18+i*23,i==0?TEXT:SOFT,false);
        }
    }
    // The reference skin rounds glyphs and spacing at the display's native resolution.
    private static final int[] COMPACT={669,728,785,850,914,980,1046,1119,1190,1248};
    private static final int[] NORMAL={651,712,774,844,914,984,1054,1132,1208,1269};
    private static final int[] LARGE={637,702,766,840,912,986,1059,1139,1219,1284};
    private int tabMetric(int low,int normal,int high){
        double delta=ui.density-1;
        return normal+(int)Math.round(delta<0?(low-normal)*Math.min(1,-delta/.289):(high-normal)*Math.min(1,delta*3));
    }
    private int center(Page tab){int i=tab.ordinal();return tabMetric(COMPACT[i],NORMAL[i],LARGE[i]);}
    private int tabWidth(Page tab){return tabMetric(47,50,54)+(tab==Page.PATH?30:tab.label.length()==3?17:0);}
    private void toolbar(){
        int width=tabMetric(636,680,712),height=tabMetric(45,47,52),cy=11+(height+1)/2;
        ui.rect((W-width)/2,11,width,height,7,ui.base,255);
        int tx=ui.motion.follow("tabs.x",center(page)-tabWidth(page)/2,Motion.TAB);
        int tw=ui.motion.follow("tabs.w",tabWidth(page),Motion.TAB);
        ui.rect(tx-2,14,tw+4,height-6,5,ui.accent,30);
        ui.rect(tx,16,tw,height-10,3,ui.accent,60);
        for(var tab:Page.values()){
            int w=tabWidth(tab),x=center(tab)-w/2;
            if(ui.over(x,16,w,height-10)&&page!=tab)ui.rect(x,16,w,height-10,3,ui.surface,255);
            ui.text(tab.label,center(tab),cy,page==tab?ui.highlight:TEXT,true);
            ui.add(x,16,w,height-10,null,k->{if(k==0&&page!=tab){UiAudio.click();select(tab);}});
        }
    }
    private void modules(){
        layout.density(ui.density);
        for(var pane:layout.visible(ui.h)){
            String key=pane.key();
            int x=pane.x(),count=pane.count();
            int height=ui.motion.follow("size."+key,pane.height(),Motion.FOLD);
            int y=ui.motion.follow("top."+key,pane.y(),layout.started()?0:Motion.FOLD);
            if(count>0)expandedRows.put(key,count);
            var items=groups.get(key);
            int width=PanelLayout.WIDTH,head=layout.header(),margin=layout.inset();
            ui.window(x,y,width,height,head,false);
            ui.add(x,y,width,height,null,k->{});
            ui.scroll.add(new Scroll(x,y,width,height,n->{}));
            ui.icon(key,x+11,y+(head-17)/2,17,TEXT);
            ui.text(fit(tr("widget.click-gui.module-group-name."+key,key),148),x+38,y+(head+1)/2,TEXT,false);
            ui.indicator(x+194,y+(head+1)/2,ui.motion.to("fold."+key,count==0?1:0,count==0?1:0,Motion.FOLD,true));
            ui.add(x,y,width,head,null,k->{
                if(k==0)layout.start(pane,ui.mx,ui.my);
                if(k==1)layout.toggle(key);
            });
            if(height>head){
                int shown=count==0?expandedRows.getOrDefault(key,0):count;
                int start=count==0?Math.clamp(offsets.getOrDefault(key,0),0,items.size()-shown)
                        :scroll(key,x,y,width,height,count,items.size());
                ui.clip(x,y+head,width,height-head);
                for(int i=0;i<shown;i++){
                    int pos=layout.start()+layout.rows(i),rh=layout.rows(i+1)-layout.rows(i);
                    if(pos>=height)break;
                    ignoreRowInput=count==0||pos+rh>height;
                    int index=start+i;
                    row(items.get(index),x+margin,y+pos,width-2*margin,rh,
                        index>0&&items.get(index-1).active(),index+1<items.size()&&items.get(index+1).active());
                }
                ignoreRowInput=false;
                ui.unclip();
            }
        }
    }
    int scroll(String id,int x,int y,int w,int h,int shown,int size){
        int limit=Math.max(0,size-shown);
        int start=Math.clamp(offsets.getOrDefault(id,0),0,limit);
        if(limit>0){
            ui.scroll.add(new Scroll(x,y,w,h,n->offsets.put(id,Math.clamp(start+n,0,limit))));
            // The original module views scroll without a permanent scrollbar.
        }
        return start;
    }
    private void row(Item item,int x,int y,int w,int rh,boolean prev,boolean next){
        boolean on=item.active(),hot=!ignoreRowInput&&!layout.started()&&ui.over(x,y,w,rh);
        double active=ui.motion.selected(item.id(),on);
        double focus=ui.motion.hover("row."+item.id(),hot);
        int alpha=(int)(60*Math.min(1,active+focus)*(hot&&on?1.3:1));
        int edge=(int)Math.round(1.5*(1-active));
        ui.band(x+edge,y+edge,w-2*edge,rh-2*edge,3,ui.accent,alpha,!prev||hot&&!on,!next||hot&&!on);
        int top=prev?0:3,bottom=next?0:3,full=rh-top-bottom;
        int bar=(int)Math.round(full*active);
        ui.band(x+6,y+top+(full-bar)/2,4,bar,2,ui.accent,(int)(255*active),!prev,!next);
        ui.text(fit(item.name(),w-26),x+w/2,y+rh/2,mix(TEXT,ui.highlight,(int)(active*100)),true);
        if(ignoreRowInput)return;
        ui.add(x,y,w,rh,item,k->{
            if(k==2){item.favorite(!item.favorite());UiAudio.click();}
            else if(k==0&&page!=Page.MODULES&&page!=Page.STARS&&page!=Page.FIND)item.press(1);
            else item.press(k);
        });
    }
    private static String category(Item item){return tr("widget.click-gui.module-group-name."+item.group(),item.group());}
    private void search(){
        String needle=compact(query);
        var rows=needle.isEmpty()?List.<Item>of():all.stream().filter(i->i.index().contains(needle))
            .sorted(Comparator.comparingInt(i->compact(i.name()).startsWith(needle)||compact(i.module().getName()).startsWith(needle)?0:1)).toList();
        int y=ui.h/8+10,n=Math.min(rows.size(),Math.max(1,(ui.h-y-189)/60));
        int h=115+60*n+(n==0&&!needle.isEmpty()?38:0);
        ui.window(672,y,576,h,60,true);
        ui.icon("Mine",686,y+21,20,TEXT);
        ui.text(fit(query.isEmpty()?"搜索模块或设置…":query+"│",431),720,y+31,query.isEmpty()?SOFT:TEXT,false);
        ui.text("Esc 关闭",1172,y+31,TEXT,false);
        ui.add(1160,y,88,60,null,k->{if(k==0){UiAudio.click();select(Page.MODULES);}});
        int start=scroll("list",672,y+60,576,h-60,n,rows.size());
        for(int i=0;i<n;i++){
            Item item=rows.get(i+start);
            int cy=y+100+i*60;
            String id=item.module().getName(),category=category(item);
            boolean setting=!compact(item.name()+" "+id+" "+item.group()+" "+category).contains(needle);
            String desc=setting?SlimeCompat.entries(item.module()).stream()
                .filter(e->e.shouldShow()&&compact(label(e)+" "+e.keyName()).contains(needle)).map(SlimeUI::label)
                .findFirst().orElse(id):item.description();
            int color=setting?0x89b4fa:0xa6e3a1;
            if(ui.over(686,cy-29,548,58))ui.rect(686,cy-29,548,58,4,ui.surface1,169);
            ui.rect(704,cy-17,33,33,3,color,60);ui.icon(setting?"Tasks":"Survival",712,cy-9,17,color);
            ui.text(fit(item.name(),466),747,cy-9,TEXT,false);
            String trail=category+" / "+id+(desc.isBlank()?"":"   ·   "+desc.replace('\n',' '));
            ui.small(fit(trail,521),747,cy+11,SOFT,false);
            ui.add(686,cy-29,548,58,item,k->{if(k==2){item.favorite(!item.favorite());UiAudio.click();}else item.press(k);});
        }
        if(n==0&&!needle.isEmpty())ui.text("没有匹配的模块",960,y+89,SOFT,true);
        ui.text("左键切换模块，右键打开设置",960,y+h-16,SOFT,true);
    }
    private record Shortcut(Item item,String title,String value){}
    private void keys(){
        String needle=compact(filter);
        var rows=new ArrayList<Shortcut>();
        for(var i:all)for(var e:SlimeCompat.entries(i.module())){
            if(!e.shouldShow()||!(e.ref().getValue() instanceof MultiKeyBind key))continue;
            String name=i.name()+"  ·  "+label(e);
            String value=key.isEmpty()?"未绑定":key.getKeyStr();
            if(compact(name+value+i.module().getName()).contains(needle))rows.add(new Shortcut(i,name,value));
        }
        int n=Math.min(rows.size(),Math.max(1,(ui.h-310)/38)),h=154+Math.max(1,n)*38,y=(ui.h-h)/2;
        ui.window(735,y,450,h,45,false);ui.text("快捷键",748,y+23,TEXT,false);
        ui.button("快捷键管理",744,y+54,432,32,false,()->all.stream().filter(i->i.module().getName().equals("Hotkey")).findFirst().ifPresent(this::inspect));
        ui.rect(744,y+94,432,32,3,ui.base,245);
        ui.text(filter.isEmpty()?"按模块或快捷键筛选":fit(filter+"│",415),752,y+110,SOFT,false);
        int start=scroll("list",735,y+135,450,n*38,n,rows.size());
        if(n==0)ui.text("没有匹配的快捷键",960,y+151,TEXT,true);
        for(int i=0;i<n;i++){
            var shortcut=rows.get(start+i);
            ui.text(fit(shortcut.title,273),746,y+151+i*38,TEXT,false);
            ui.button(shortcut.value,1027,y+135+i*38,149,32,false,()->inspect(shortcut.item));
        }
    }
    private void list(){
        if(page==Page.FIND){search();return;}
        if(page==Page.KEYS){keys();return;}
        var rows=all.stream().filter(it->{
            String name=it.module().getName();
            return switch(page){
                case STARS -> it.favorite();
                case CONFIG -> name.equals("Modules")||name.equals("Config");
                case FRIENDS -> name.equals("TargetSelector");
                case MACROS -> name.equals("BindCommand")||name.equals("EventCommand");
                case RESOURCES -> name.equals("Resources")||it.group().equals("Resource")||it.group().equals("Model");
                case PATH -> name.equals("BaritoneFix");
                default -> false;
            };
        }).toList();
        boolean stars=page==Page.STARS,extra=page==Page.CONFIG||page==Page.PATH;
        int step=stars?32:39,n=Math.min(rows.size(),Math.max(1,(ui.h-260)/step));
        int h=60+step*Math.max(1,n)+(extra?39:0),y=(ui.h-h)/2;
        ui.window(765,y,390,h,45,false);
        ui.text(page.label,778,y+23,TEXT,false);
        ui.indicator(1135,y+23,0);
        ui.add(1114,y,41,45,null,k->{if(k==0){UiAudio.click();select(Page.MODULES);}});
        int start=scroll("list",765,y+45,390,h-45,n,rows.size());
        for(int i=0;i<n;i++){
            Item item=rows.get(start+i);
            if(stars)row(item,772,y+53+i*32,376,32,i>0&&rows.get(start+i-1).active(),i+1<n&&rows.get(start+i+1).active());
            else {
                String name=switch(item.module().getName()){
                    case "Modules"->"基础设置";case "Config"->"配置管理";case "TargetSelector"->"好友列表和目标筛选";
                    case "BindCommand"->"按键命令";case "EventCommand"->"事件命令";case "Resources"->"自定义资源";
                    case "BaritoneFix"->"Baritone 兼容设置";default->item.name();
                };
                ui.button(name,773,y+54+i*39,374,32,false,()->inspect(item));
            }
        }
        if(n==0)ui.text(stars?"在模块设置标题旁点收藏图标即可收藏":"暂无结果",960,y+69,SOFT,true);
        if(extra)ui.button("打开原版 Slime 界面",773,y+h-40,374,32,false,SlimeUI::original);
    }
    void setColor(int rgb){previewColor(rgb);save();UiAudio.click();}
    void previewColor(int rgb){
        prefs.setProperty("theme.rgb",String.format("#%06X",rgb));prefs.setProperty("theme.enabled","true");
        ui.dirty=true;
    }
    void selectTone(Cue cue,Tone tone){UiAudio.select(cue,tone);UiAudio.play(cue);}
    void slider(int x,int cy,int length,int val,int max,java.util.function.IntConsumer apply,Runnable end){
        int cx=x+(int)Math.round((double)length*val/max);
        boolean hot=ui.over(x-9,cy-11,length+18,23);
        ui.rect(x-3,cy-3,length+6,7,3,ui.surface,255);
        ui.rect(x-3,cy-3,cx-x+4,7,3,ui.surface2,255);
        ui.rect(cx-10,cy-10,20,20,10,ui.panel,130);
        ui.rect(cx-9,cy-9,18,18,9,hot?ui.accent:ui.surface2,255);
        ui.add(x-9,cy-11,length+18,23,null,k->{
            if(k!=0)return;
            sliding=apply;sliderEnd=end;sliderMax=max;sliderValue=-1;sliderLeft=x;sliderWidth=length;
            drag(ui.mx,ui.my);
        });
    }
    void advanced(){gui().openConfigurateScreen(detail.module());}
    void capture(Ref<?> r){held.clear();listen=r;message="Esc 取消    Del 清除";}
    @SuppressWarnings("unchecked") boolean write(Ref<?> ref,Object value){
        try{
            ((Ref<Object>)ref).setValue(value);
            if(Objects.equals(ref.getValue(),value))return true;
        }catch(IllegalArgumentException ignored){}
        message="设置未生效，请使用高级编辑";return false;
    }
    void finish(boolean cancel){
        message="";
        if(!cancel){
            var old=(MultiKeyBind)listen.getValue();
            try{
                var next=new MultiKeyBind(held.stream().mapToInt(Integer::intValue).toArray())
                    .withToggleOnRelease(old.isToggleOnRelease()).withAllowVanilla(old.isAllowVanilla());
                if(write(listen,next)&&!Objects.equals(old,listen.getValue()))UiAudio.bound();
            }catch(IllegalArgumentException ex){message="无法绑定该按键";}
        }
        listen=null;held.clear();clearHover();
    }
}
