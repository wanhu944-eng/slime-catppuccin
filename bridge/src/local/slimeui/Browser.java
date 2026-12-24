package local.slimeui;

import me.pindour.catppuccin.gui.themes.catppuccin.icons.CatppuccinBuiltinIcons;
import static me.pindour.catppuccin.gui.themes.catppuccin.icons.CatppuccinBuiltinIcons.*;
import me.matl114.hooks.BaritoneHooks;
import me.matl114.accessors.gui.ScreenAccess;
import me.matl114.gui.presets.single.CenterScreen;
import meteordevelopment.meteorclient.gui.WidgetScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.*;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import net.minecraft.class_11908;
import java.util.*;
import static local.slimeui.SlimeUI.*;
import static meteordevelopment.meteorclient.utils.Utils.*;

final class Browser extends WidgetScreen {
    enum Page {
        MODULES("模块"),CONFIG("配置"),GUI("界面"),KEYS("快捷键"),FRIENDS("好友"),
        MACROS("命令宏"),RESOURCES("资源"),PATH("Baritone"),STARS("收藏"),FIND("搜索");
        final String title;
        Page(String title){this.title=title;}
    }
    static final double[] OFFSETS={10,330,650,970,1290,1600,1910,2210};
    static CatppuccinBuiltinIcons icon(String g){
        return switch(g){
            case "Combat"->SWORDS; case "Inv"->USER; case "Move"->MOVEMENT; case "Render"->EYE;
            case "Survival","Slimefun"->CUBE; case "Interaction"->EXPLOIT;
            case "Tasks"->SETTING; case "Chat"->EDIT; case "Mine"->SEARCH;
            case "Resource","Model"->BOOKMARK_YES; default->QUESTION_MARK;
        };
    }
    final SlimeTheme cat;
    final HoverWheel wheel=new HoverWheel();
    PalettePanel palette;
    AudioPanel audio;
    AudioPanel.Tab soundTab,themeTab;
    boolean audioPage;
    void settingsPage(boolean sound){audioPage=sound;taskAfterRender=this::reload;}
    final Map<String,List<Item>> groups=registry();
    final List<Item> all=groups.values().stream().flatMap(List::stream).toList();
    final List<Panel> panels=new ArrayList<>();
    Page page=Page.MODULES;
    String query="";
    WTextBox field;
    WVerticalList results;
    Toolbar bar;
    int prevWidth,prevHeight;
    Browser(SlimeTheme cat){super(cat,"SlimefunHelper");this.cat=cat;}
    @Override public void method_25393(){
        super.method_25393();
        if(palette!=null)palette.tick();
        if(audio!=null)audio.tick();
    }
    @Override protected void onClosed(){cat.saveChanges();UiAudio.flush();super.onClosed();}
    @Override protected void method_25426(){
        wheel.reset();
        boolean returning=!firstInit;
        super.method_25426();
        if(returning && (prevWidth!=getWindowWidth() || prevHeight!=getWindowHeight() || page!=Page.MODULES))reload();
    }
    @Override public void method_25410(int w,int h){
        super.method_25410(w,h);
        if(prevWidth!=getWindowWidth() || prevHeight!=getWindowHeight())reload();
    }
    @Override public void initWidgets(){
        wheel.reset();
        prevWidth=getWindowWidth();prevHeight=getWindowHeight();
        cat.saveChanges();UiAudio.flush();audio=null;palette=null;field=null;results=null;panels.clear();
        add(bar=new Toolbar(this)).top().centerX().marginTop(10);
        if(page==Page.MODULES)buildPanels();
        else if(page==Page.FIND)add(new Search(this)).marginTop(getWindowHeight()/8.0).top().centerX();
        else buildPage();
        var help=add(theme.verticalList()).pad(4).bottom().widget();
        help.add(theme.label("Ctrl + F - 搜索模块"));
        help.add(theme.label("左键 - 切换模块"));
        help.add(theme.label("右键 - 打开模块设置"));
        add(theme.label("Catppuccin Theme by Pindour")).bottom().right();
    }
    void buildPanels(){
        double f=cat.layoutFactor(),row=Math.max(1,Math.round(cat.pad()*2+cat.textHeight()));
        double y=Math.round(100*f),width=theme.scale(200);
        double chrome=Math.ceil(theme.scale(56))+2,gap=Math.round(34*f);
        double room=Math.max(2*row+2*chrome+gap,getWindowHeight()-y-Math.max(92*f,theme.scale(84)));
        int full=(int)Math.max(1,Math.floor(Math.min(room-chrome,getWindowHeight()-theme.scale(200)-120)/row));
        var layout=columns(groups);
        for(int col=0;col<layout.size();col++){
            var stacks=layout.get(col);
            double top=y;
            int remaining=Math.max(stacks.size(),(int)Math.floor((Math.min(room,full*row+chrome)-stacks.size()*chrome-(stacks.size()-1)*gap)/row));
            int total=stacks.stream().mapToInt(k->groups.get(k).size()).sum();
            for(int i=0;i<stacks.size();i++){
                String name=stacks.get(i);
                var rows=groups.get(name);
                int later=stacks.size()-1-i;
                int keep=later==1&&groups.get(stacks.getLast()).size()<=4?
                    Math.min(remaining-1,groups.get(stacks.getLast()).size()):later;
                int show=Math.min(rows.size(),Math.clamp(Math.round((double)remaining*rows.size()/total),1,remaining-keep));
                remaining-=show;
                total-=rows.size();
                double x=OFFSETS[col]*f;
                if(width>300*f)x=theme.scale(4)+col*(getWindowWidth()-width-theme.scale(8))/7;
                var win=new Panel(name,tr("widget.click-gui.module-group-name."+name,name),x,top);
                win.padding=cat.pad();
                win.spacing=0;
                if(cat.categoryIcons())win.beforeHeaderInit=c->c.add(cat.texture(icon(name).texture(),theme.scale(16))).centerY().pad(4).padHorizontal(10);
                add(win);
                win.view.maxHeight=show*row;
                win.view.hasScrollBar=false;
                win.view.scrollOnlyWhenMouseOver=true;
                win.view.spacing=0;
                for(int n=0;n<rows.size();n++)win.add(new Row(rows,n,width-6*cat.pad())).expandX();
                panels.add(win);
                top+=chrome+show*row+gap;
            }
        }
    }
    void select(Page choice){
        if(page==choice){if(field!=null)field.setFocused(true);return;}
        page=choice;
        taskAfterRender=this::reload;
    }
    @Override public void method_16014(double x,double y){
        super.method_16014(x,y);
        wheel.moved(this,x,y);
    }
    @Override public boolean method_25402(net.minecraft.class_11909 e,boolean twice){
        wheel.button(true);
        ClientView.point(this,e);
        return super.method_25402(e,twice);
    }
    @Override public boolean method_25406(net.minecraft.class_11909 e){
        wheel.button(false);
        return super.method_25406(e);
    }
    @Override public boolean method_25404(class_11908 key){
        if(palette!=null && palette.input.isFocused()){
            if(key.comp_4795()==257 || key.comp_4795()==335){palette.submit();return true;}
            if(key.comp_4795()==256){
                palette.input.setFocused(false);palette.invalid=false;palette.sync();return true;
            }
        }
        if((key.comp_4797()&2)!=0 && key.comp_4795()==70){select(Page.FIND);return true;}
        if(key.comp_4795()==256 && page!=Page.MODULES){select(Page.MODULES);return true;}
        return super.method_25404(key);
    }

    private void button(WContainer c,String label,Runnable action){
        c.add(theme.button(label)).expandX().widget().action=action;
    }
    private void module(WContainer c,String id,String label){
        all.stream().filter(i->i.module().getName().equals(id)).findFirst().ifPresent(i->button(c,label,()->settings(i)));
    }
    @SuppressWarnings("unchecked")
    private void nativeTab(String id){
        var meta=gui().getClickGuiMetadata();
        var factory=(java.util.function.BiFunction<Integer,Integer,me.matl114.gui.basic.DrawableWidget>)SlimeCompat.extra(meta,id);
        if(factory==null){SlimeUI.original();return;}
        var screen=new CenterScreen(factory.apply(field_22789,field_22790));
        var access=ScreenAccess.of(screen);
        access.addCloseFuture(()->gui().setClickGuiMeta(meta));
        access.openFromCurrent();
    }
    void buildPage(){
        WWindow win=add(theme.window(page.title)).center().minWidth(364).widget();
        win.view.maxHeight=getWindowHeight()-theme.scale(216);
        win.view.spacing=theme.pad();
        switch(page){
            case STARS -> {
                results=win.add(theme.verticalList()).expandX().widget();
                results.spacing=0;
                refresh();
            }
            case CONFIG -> {
                module(win,"Modules","基础设置");module(win,"Config","配置管理");
                button(win,"全部配置项",()->nativeTab("Config"));
            }
            case GUI -> {
                win.minWidth=422;
                var tabs=win.add(theme.horizontalList()).expandX().padHorizontal(theme.pad()).padVertical(theme.pad()/2).widget();
                themeTab=tabs.add(new AudioPanel.Tab(this,false)).expandX().widget();
                soundTab=tabs.add(new AudioPanel.Tab(this,true)).expandX().widget();
                if(audioPage){
                    audio=win.add(new AudioPanel(this)).expandX().padHorizontal(theme.pad()).padVertical(theme.pad()/2).widget();
                    break;
                }
                palette=win.add(new PalettePanel(cat)).expandX().padHorizontal(theme.pad()).padVertical(theme.pad()/2).widget();
                win.add(theme.horizontalSeparator()).expandX().padVertical(theme.scale(3));
                module(win,"ClickGui","界面快捷键与原版选项");
                module(win,"Font","游戏内字体");
                button(win,"重置面板位置和展开状态",()->{
                    prefs.stringPropertyNames().stream().filter(k->k.startsWith("window.")).toList().forEach(prefs::remove);
                    save();select(Page.MODULES);
                });
                button(win,"打开原版 Slime 界面",SlimeUI::original);
            }
            case KEYS -> {
                module(win,"Hotkey","快捷键管理");
                field=win.add(theme.textBox("","按模块或快捷键筛选")).expandX().widget();
                results=win.add(theme.verticalList()).expandX().widget();
                field.action=this::keys;
                keys();
            }
            case FRIENDS -> module(win,"TargetSelector","好友列表和目标筛选");
            case MACROS -> {module(win,"BindCommand","按键命令");module(win,"EventCommand","事件命令");}
            case RESOURCES -> {
                module(win,"Resources","自定义资源");
                for(String group:List.of("Resource","Model"))
                    for(var item:groups.getOrDefault(group,List.of()))button(win,item.name(),()->settings(item));
            }
            case PATH -> {
                module(win,"BaritoneFix","Baritone 兼容设置");
                if(BaritoneHooks.getInstance().isBaritoneAPISupported())button(win,"Baritone 全部配置",()->nativeTab("Baritone"));
                else win.add(theme.label("Baritone 未加载"));
            }
            default -> {}
        }
    }
    void keys(){
        results.clear();
        String needle=compact(field.get());
        for(var i:all)for(var e:SlimeCompat.entries(i.module())){
            if(!e.shouldShow() || !(e.ref().getValue() instanceof me.matl114.managers.input.MultiKeyBind k))continue;
            String name=i.name()+"  ·  "+label(e);
            String bind=k.isEmpty()?"未绑定":k.getKeyStr();
            if(!compact(name+bind+i.module().getName()).contains(needle))continue;
            var row=results.add(theme.horizontalList()).expandX().widget();
            row.add(theme.label(fit(name,theme.scale(246)))).expandCellX().widget().tooltip=name;
            row.add(theme.button(fit(bind,theme.scale(124)))).right().widget().action=()->settings(i);
        }
        if(results.cells.isEmpty())results.add(theme.label("没有匹配的快捷键")).centerX();
    }
    void refresh(){
        results.clear();
        String q=compact(query);
        if(page==Page.FIND && q.isEmpty())return;
        var list=all.stream().filter(i->page==Page.STARS?i.favorite():i.index().contains(q))
            .sorted(Comparator.comparingInt(i->page==Page.STARS?0:compact(i.name()).startsWith(q)||compact(i.module().getName()).startsWith(q)?0:1)).toList();
        if(list.isEmpty())results.add(theme.label(page==Page.STARS?"在模块设置标题旁点星标即可收藏":"没有匹配的模块")).centerX();
        else if(page==Page.FIND)for(var item:list)results.add(new Search.Hit(item,q)).expandX();
        else for(int i=0;i<list.size();i++)results.add(new Row(list,i,theme.scale(325))).expandX();
    }
}
