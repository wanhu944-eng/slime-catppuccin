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
    final Map<String,Boolean> folded=new HashMap<>();
    final List<Tone> choices=tones();
    private final Set<Integer> held=new LinkedHashSet<>();
    private long last=-100;
    private int states;
    private boolean down;
    Page page=Page.MODULES;
    Ref<?> listen;
    Item detail,hover;
    String query="",message="";
    boolean audio;
    Browser(class_437 parent){
        super(class_2561.method_43470("Slime • Catppuccin"));
        this.parent=parent;
    }
    void inspect(Item item){detail=item;offsets.remove("detail");message="";clearHover();}
    void select(Page p){inspect(null);page=p;offsets.remove("list");}
    private void clearHover(){hover=null;ui.dirty=true;}
    private double norm(double x){return x*W/Math.max(1,field_22789);}
    @Override public boolean method_25421(){return false;}
    @Override public void method_25419(){field_22787.method_1507(parent);}
    @Override public void method_25432(){flush();ui.close();clearHover();down=false;super.method_25432();}
    @Override public void method_25394(class_332 ctx,int x,int y,float delta){
        if(field_22789>0&&field_22790>0)ui.draw(ctx,field_22789,field_22790,this::paint);
    }
    @Override public void method_25393(){
        int check=0;
        for(var item:all)check=check*31+(item.active()?1:0);
        if(check!=states){states=check;ui.dirty=true;}
    }
    @Override public void method_16014(double x,double y){
        double px=norm(x),py=norm(y);
        if(px==ui.mx&&py==ui.my)return;
        var before=ui.at(ui.mx,ui.my);
        var after=ui.at(px,py);
        ui.mx=px;ui.my=py;
        if(before!=after)ui.dirty=true;
        if(down||field_22787.field_1755!=this||field_22787.method_18506()!=null)return;
        Item item=after==null?null:after.item();
        if(item==hover)return;
        hover=item;
        long now=class_156.method_658();
        if(hover!=null&&now-last>=28&&UiAudio.wheel())last=now;
    }
    @Override public boolean method_25402(double x,double y,int button){
        down=true;
        if(listen!=null){held.add(KeyCode.getKeyCodeFromMouseAction(button));finish(false);return true;}
        ui.mx=norm(x);ui.my=norm(y);
        var hit=ui.at(ui.mx,ui.my);
        if(hit!=null){ui.dirty=true;hit.action().accept(button);}
        return true;
    }
    @Override public boolean method_25406(double x,double y,int button){down=false;return true;}
    @Override public boolean method_25401(double x,double y,double dx,double dy){
        if(dy!=0)for(var area:ui.scroll)if(area.at(norm(x),norm(y))){
            area.action().accept(dy<0?3:-3);clearHover();break;
        }
        return true;
    }
    @Override public boolean method_25404(int key,int scan,int mods){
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
        if(detail==null&&page==Page.FIND){
            if(key==259&&!query.isEmpty())query=query.substring(0,query.offsetByCodePoints(query.length(),-1));
            if((mods&2)!=0&&key==86){
                var clip=field_22787.field_1774.method_1460().strip();
                query+=clip.substring(0,Math.min(clip.length(),Math.max(0,100-query.length())));
            }
            offsets.remove("list");clearHover();return true;
        }
        return super.method_25404(key,scan,mods);
    }
    @Override public boolean method_25400(char c,int mods){
        if(listen==null&&detail==null&&page==Page.FIND&&!Character.isISOControl(c)&&query.length()<100){
            query+=c;offsets.remove("list");clearHover();return true;
        }
        return listen!=null||super.method_25400(c,mods);
    }
    @Override public boolean method_16803(int key,int scan,int mods){
        if(listen==null)return super.method_16803(key,scan,mods);
        if(held.contains(key))finish(false);
        return true;
    }
    private void paint(){
        if(detail!=null){editor();return;}
        int widthBar=Arrays.stream(Page.values()).mapToInt(p->tabWidth(p)+3).sum()-3;
        int x=(W-widthBar)/2;
        ui.card(x-6,10,widthBar+12,51);
        for(var tab:Page.values()){
            int w=tabWidth(tab);
            ui.button(tab.label,x,16,w,39,tab==page,()->select(tab));
            x+=w+3;
        }
        switch(page){
            case MODULES -> modules();
            case THEME -> appearance();
            default -> list();
        }
        String note="Ctrl + F  搜索      左键  切换      右键  设置      中键  收藏      Esc  返回";
        var a=ui.at(ui.mx,ui.my);
        if(a!=null&&a.item()!=null)note=fit(a.item().tip().replace('\n',' '),1760);
        int width=(int)measure(note)+32;
        ui.rect((W-width)/2,ui.h-44,width,36,8,ui.head,219);
        ui.text(note,W/2,ui.h-26,SOFT,true);
    }
    private static int tabWidth(Page tab){return tab==Page.PATH?104:tab.label.length()==3?91:76;}
    private void modules(){
        var cols=columns(groups);
        int x=10;
        for(var names:cols){
            int y=78;
            int available=Math.max(names.size(),(ui.h-120-70*names.size())/32);
            int total=names.stream().filter(n->!collapsed(n)).mapToInt(n->groups.get(n).size()).sum();
            for(String name:names){
                var items=groups.get(name);
                int count=collapsed(name)?0:Math.min(items.size(),Math.max(1,(int)Math.round((double)available*items.size()/Math.max(1,total))));
                if(count>0){available-=count;total-=items.size();}
                int height=44+(count==0?0:count*32+12);
                ui.card(x,y,220,height);
                ui.rect(x,y,220,44,8,ui.head,235);
                ui.rect(x+14,y+17,10,10,5,ui.accent,255);
                ui.text(fit(tr("widget.click-gui.module-group-name."+name,name),152),x+35,y+22,TEXT,false);
                ui.text(count==0?"+":"−",x+198,y+22,SOFT,true);
                ui.add(x,y,220,44,null,k->{
                    boolean fold=!collapsed(name);
                    folded.put(name,fold);prefs.setProperty("portable.fold."+name,Boolean.toString(fold));save();UiAudio.click();
                });
                if(count>0){
                    int start=scroll(name,x,y,220,height,count,items.size());
                    for(int i=0;i<count;i++)row(items.get(start+i),x+7,y+50+i*32,206,false);
                }
                y+=height+14;
            }
            x+=240;
        }
    }
    private boolean collapsed(String key){
        return folded.computeIfAbsent(key,k->Boolean.parseBoolean(prefs.getProperty("portable.fold."+k,"false")));
    }
    private int scroll(String id,int x,int y,int w,int h,int shown,int size){
        int limit=Math.max(0,size-shown);
        int start=Math.clamp(offsets.getOrDefault(id,0),0,limit);
        if(limit>0){
            ui.scroll.add(new Scroll(x,y,w,h,n->offsets.put(id,Math.clamp(start+n,0,limit))));
            int track=h-14,thumb=Math.max(15,track*shown/size);
            ui.rect(x+w-5,y+7+(track-thumb)*start/limit,3,thumb,1,ui.accent,166);
        }
        return start;
    }
    private void row(Item item,int x,int y,int w,boolean wide){
        boolean on=item.active(),hot=ui.over(x,y,w,32);
        if(hot||on)ui.rect(x,y,w,32,4,on?ui.accent:TEXT,on?(hot?101:64):30);
        if(on)ui.rect(x+5,y+4,4,24,2,ui.accent,255);
        if(item.favorite())ui.text("★",x+w-14,y+16,ui.highlight,true);
        if(wide){
            ui.text(fit(item.name(),w/2-18),x+20,y+16,on?ui.highlight:TEXT,false);
            ui.text(fit(item.module().getName(),w/2-32),x+w/2,y+16,SOFT,false);
        }else ui.text(fit(item.name(),w-42),x+w/2,y+16,on?ui.highlight:TEXT,true);
        ui.add(x,y,w,32,item,k->{
            if(k==2){item.favorite(!item.favorite());UiAudio.click();}
            else if(k==0&&page!=Page.MODULES&&page!=Page.STARS&&page!=Page.FIND)item.press(1);
            else item.press(k);
        });
    }
    private void list(){
        String needle=compact(query);
        var rows=all.stream().filter(it->{
            String name=it.module().getName();
            return switch(page){
                case FIND -> it.index().contains(needle);
                case STARS -> it.favorite();
                case CONFIG -> name.equals("Modules")||name.equals("Config");
                case FRIENDS -> name.equals("TargetSelector");
                case MACROS -> name.equals("BindCommand")||name.equals("EventCommand");
                case RESOURCES -> name.equals("Resources")||it.group().equals("Resource")||it.group().equals("Model");
                case PATH -> name.equals("BaritoneFix");
                case KEYS -> name.equals("Hotkey")||SlimeCompat.entries(it.module()).stream().anyMatch(e->e.ref().getValue() instanceof MultiKeyBind k&&!k.isEmpty());
                default -> false;
            };
        }).toList();
        int n=Math.min(rows.size(),Math.max(1,(ui.h-285)/32)),h=155+32*n,y=Math.max(85,(ui.h-h)/2);
        ui.card(596,y,728,h);
        ui.text(page.label+"  ·  "+rows.size(),620,y+28,ui.highlight,false);
        ui.button("原版 Slime",1158,y+10,146,36,false,SlimeUI::original);
        String line=page==Page.FIND?(query.isEmpty()?"输入模块或设置名…":query+"  |"):page==Page.STARS?"中键收藏或取消收藏":"选择模块以打开设置";
        ui.text(fit(line,662),620,y+76,TEXT,false);
        int start=scroll("list",605,y+96,708,n*32,n,rows.size());
        for(int i=0;i<n;i++)row(rows.get(start+i),613,y+101+i*32,692,true);
        if(n==0)ui.text("暂无结果",W/2,y+118,SOFT,true);
    }
    private void appearance(){
        int y=Math.max(80,(ui.h-646)/2);
        ui.card(608,y,704,646);
        ui.button("界面配色",626,y+16,328,40,!audio,()->audio=false);
        ui.button("操作音效",966,y+16,328,40,audio,()->audio=true);
        if(audio){
            int row=y+74;
            for(Switch s:Switch.values()){
                ui.text(s.label,644,row+18,TEXT,false);
                ui.rect(1194,row,84,36,6,s.on()?ui.accent:SOFT,s.on()?76:22);
                ui.text(s.on()?"开":"关",1236,row+18,s.on()?ui.highlight:SOFT,true);
                ui.add(1194,row,84,36,null,k->{
                    if(k!=0)return;
                    s.set(!s.on());
                    if(s.on()){if(s==Switch.WHEEL)UiAudio.wheel();else UiAudio.click();}
                });
                row+=42;
            }
            slider("总音量",row,volume(),100,v->{volume(v);flush();UiAudio.click();});
            slider("滑过拨轮",row+46,wheelVolume(),100,v->{wheelVolume(v);flush();UiAudio.wheel();});
            row+=105;
            for(Cue cue:Cue.values()){
                ui.text(cue.label,644,row+19,TEXT,false);
                var current=choices.stream().filter(t->t.id().equals(selected(cue))).findFirst().orElse(choices.getFirst());
                ui.rect(816,row,330,38,6,SOFT,25);
                ui.text("‹",839,row+19,TEXT,true);ui.text("›",1123,row+19,TEXT,true);
                ui.text(fit(current.name(),242),981,row+19,ui.highlight,true);
                ui.add(816,row,330,38,null,k->{
                    int i=Math.floorMod(choices.indexOf(current)+(ui.mx<981?-1:1),choices.size());
                    selectTone(cue,choices.get(i));
                });
                ui.rect(1164,row,114,38,6,SOFT,25);
                ui.text("试听",1221,row+19,TEXT,true);
                ui.add(1164,row,114,38,null,k->UiAudio.play(cue));
                row+=46;
            }
            ui.button("恢复默认音效",643,y+583,634,41,false,UiAudio::reset);
        }else{
            ui.text("主题颜色",644,y+112,TEXT,false);
            ui.text(String.format("#%06X",ui.accent),1140,y+112,ui.highlight,false);
            int[] colors={0xcba6f7,0xf5c2e7,0xf38ba8,0xfab387,0xf9e2af,0xa6e3a1,0x5eead4,0x89dceb,0x89b4fa,0xb4befe};
            int x=646;
            for(int color:colors){
                if(color==ui.accent)ui.rect(x-4,y+145,56,56,16,TEXT,220);
                ui.rect(x,y+149,48,48,13,color,255);
                ui.add(x,y+149,48,48,null,k->setColor(color));x+=65;
            }
            for(int i=0;i<3;i++){
                int shift=(2-i)*8;
                slider(List.of("红色","绿色","蓝色").get(i),y+233+i*57,(ui.accent>>shift)&255,255,
                    v->setColor((ui.accent&~(255<<shift))|(v<<shift)));
            }
            boolean tint=Boolean.parseBoolean(prefs.getProperty("theme.tintPanels","true"));
            ui.button("面板跟随主题色",644,y+430,300,44,tint,()->{prefs.setProperty("theme.tintPanels",String.valueOf(!tint));save();});
            ui.button("恢复默认紫色",962,y+430,314,44,false,()->setColor(StartupColor.MAUVE));
            ui.button("界面快捷键与选项",644,y+497,632,44,false,()->all.stream().filter(i->i.module().getName().equals("ClickGui")).findFirst().ifPresent(this::inspect));
            ui.button("打开原版 Slime 界面",644,y+563,632,44,false,SlimeUI::original);
        }
    }
    void setColor(int rgb){
        prefs.setProperty("theme.rgb",String.format("#%06X",rgb));prefs.setProperty("theme.enabled","true");
        save();ui.dirty=true;UiAudio.click();
    }
    void selectTone(Cue cue,Tone tone){UiAudio.select(cue,tone);UiAudio.play(cue);}
    void slider(String label,int y,int val,int max,java.util.function.IntConsumer apply){
        ui.text(label,644,y+17,TEXT,false);
        int n=366*val/max;
        ui.rect(816,y+14,366,7,3,TEXT,35);ui.rect(816,y+14,n,7,3,ui.accent,243);
        ui.rect(808+n,y+9,17,17,9,ui.highlight,255);
        ui.text(""+val+(max==100?"%":""),1241,y+17,SOFT,true);
        ui.add(808,y,382,35,null,k->apply.accept(Math.clamp(Math.round((ui.mx-816)*max/366),0,max)));
    }
    void editor(){
        var rows=SlimeCompat.entries(detail.module()).stream().filter(e->e.shouldShow()&&e.ref()!=detail.module().getBindFlag()).toList();
        int n=Math.min(rows.size(),Math.max(1,(ui.h-287)/44));
        int h=Math.max(285,n*44+237),y=(ui.h-h)/2;
        ui.card(545,y,830,h);
        ui.text(fit(detail.name(),482),580,y+36,ui.highlight,false);
        ui.button(detail.favorite()?"已收藏":"收藏",1095,y+16,119,40,detail.favorite(),()->detail.favorite(!detail.favorite()));
        ui.button("返回",1228,y+16,114,40,false,()->inspect(null));
        ui.text(fit(detail.tip().replace('\n',' '),761),580,y+89,SOFT,false);
        int start=scroll("detail",558,y+119,806,n*44,n,rows.size());
        for(int i=0;i<n;i++)control(rows.get(i+start),y+119+i*44);
        if(n==0)ui.text("此模块使用 Slime 的专用编辑器",W/2,y+142,SOFT,true);
        if(detail.module().hasBindFlag()){
            ui.rect(580,y+h-68,136,42,6,detail.active()?ui.accent:TEXT,55);
            ui.text(detail.active()?"已启用":"已关闭",648,y+h-47,TEXT,true);
            ui.add(580,y+h-68,136,42,null,k->detail.toggle());
        }
        ui.text(fit(message,386),945,y+h-47,SOFT,true);
        ui.button("高级编辑",1155,y+h-68,186,42,false,this::advanced);
    }
    void advanced(){gui().openConfigurateScreen(detail.module());}
    void control(SlimeCompat.Entry e,int y){
        var r=e.ref();
        var v=r.getValue();
        ui.text(v instanceof MultiKeyBind&&e.keyName().endsWith("hotkey")?"快捷键":fit(label(e),365),580,y+19,TEXT,false);
        String title="高级编辑  ›";
        if(v instanceof MultiKeyBind key)title=listen==r?"请按键…":key.isEmpty()?"未绑定":key.getKeyStr();
        else if(v instanceof Boolean flag)title=flag?"开":"关";
        else if(v instanceof Enum<?> option)title="‹   "+option.name()+"   ›";
        else if(v instanceof Number||v instanceof String)title=fit(v.toString(),280)+"  ›";
        ui.button(title,966,y,308,38,v==Boolean.TRUE||r==listen,()->{
            message="";
            if(v instanceof MultiKeyBind){held.clear();listen=r;message="Esc 取消    Del 清除";}
            else if(v instanceof Boolean b)write(r,!b);
            else if(v instanceof Enum<?> choice){
                Object[] values=choice.getDeclaringClass().getEnumConstants();
                write(r,values[Math.floorMod(choice.ordinal()+(ui.mx<1120?-1:1),values.length)]);
            }else advanced();
        });
        if(r.hasDefaultValue())ui.button("重置",1284,y,63,38,false,r::resetValue);
    }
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
