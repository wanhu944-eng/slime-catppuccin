package local.slimeui;

import local.slimeui.SlimeCompat.Entry;
import me.matl114.managers.config.Ref;
import me.matl114.managers.input.*;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinGuiTheme;
import me.pindour.catppuccin.gui.themes.catppuccin.widgets.container.WCatppuccinWindow;
import static me.pindour.catppuccin.gui.themes.catppuccin.icons.CatppuccinBuiltinIcons.*;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.*;
import meteordevelopment.meteorclient.gui.widgets.pressable.*;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import net.minecraft.*;
import java.util.*;
import static local.slimeui.SlimeUI.*;
import static meteordevelopment.meteorclient.utils.Utils.*;

final class Details extends WindowScreen {
    final Item item;
    final CatppuccinGuiTheme cat;
    final Edits edits=new Edits(this);
    final Map<String,Boolean> expanded=new HashMap<>();
    final LinkedHashSet<Integer> held=new LinkedHashSet<>();
    Ref<?> listening;
    WLabel status;
    WCheckbox active;
    List<Entry> visible=List.of();
    final Map<String,WContainer> controls=new LinkedHashMap<>();
    boolean refresh;
    WButton more;
    Details(CatppuccinGuiTheme cat,Item item){
        super(cat,cat.favorite(item.favorite()),item.name());
        this.cat=cat;this.item=item;
        WFavorite star=(WFavorite)window.icon;
        star.tooltip="收藏模块";
        star.action=()->item.favorite(star.checked);
    }
    @Override protected void method_25426(){
        boolean returning=!firstInit;
        super.method_25426();
        if(returning)rebuild();
    }
    @Override public void method_25410(int width,int height){
        super.method_25410(width,height);
        rebuild();
    }
    @Override public void initWidgets(){
        var w=(WCatppuccinWindow)window;
        w.minWidth=400;
        w.view.spacing=0;
        w.addDirect(theme.horizontalSeparator()).padHorizontal(w.padding*2).expandX();
        var bottom=w.addDirect(theme.horizontalList()).expandX().padHorizontal(w.padding*2).padVertical(w.padding).widget();
        if(item.module().hasBindFlag()){
            active=Feedback.manual(bottom.add(theme.checkbox(item.active())).widget());
            active.action=()->{
                if(active.checked!=item.active())item.toggle();
                active.checked=item.active();
            };
            bottom.add(theme.label("启用")).padLeft(4);
        }
        status=bottom.add(theme.label("")).expandCellX().centerY().widget();
        status.color(cat.accentColor());
        more=bottom.add(theme.button("高级编辑")).right().widget();
        more.tooltip="打开 Slime 的完整编辑器，包括自定义功能";
        more.action=this::advanced;
        rebuild();
    }
    void advanced(){gui().openConfigurateScreen(item.module());}
    void rebuild(){
        refresh=false;
        sections.forEach((s,k)->expanded.put(k,s.isExpanded()));sections.clear();
        window.clear();controls.clear();
        window.view.maxHeight=Math.max(theme.scale(72),getWindowHeight()-theme.scale(166));
        double p=cat.pad();
        var info=window.add(theme.verticalList()).padHorizontal(p).padBottom(p).expandX().widget();
        info.spacing=p;
        if(!item.description().isBlank())info.add(theme.label(item.description(),Math.min(getWindowWidth()/3.0,theme.scale(455)))).expandX();
        var src=info.add(theme.horizontalList()).expandX().widget();
        src.add(theme.label("SlimefunHelper").color(cat.accentColor()));
        src.add(theme.label(" / "+tr("widget.click-gui.module-group-name."+item.group(),item.group())+" / "+item.module().getName()).color(cat.textSecondaryColor()));
        visible=SlimeCompat.entries(item.module()).stream().filter(Entry::shouldShow).toList();
        var refs=new ArrayList<>(visible);
        refs.removeIf(e->e.ref()==item.module().getBindFlag());
        if(!refs.isEmpty() && refs.getFirst().ref().getValue() instanceof MultiKeyBind){
            addRow(info,refs.removeFirst(),true);
        }
        if(!refs.isEmpty()){
            info.add(theme.horizontalSeparator()).expandX();
            Map<String,List<Entry>> groups=SlimeCompat.groups(refs);
            for(var entry:groups.entrySet()){
                String key=entry.getKey();
                String title=SlimeCompat.title(key);
                if(title.startsWith("config.index."))title=title.substring(title.lastIndexOf('.')+1).replace('-',' ');
                var section=window.add(theme.section(fit(title,theme.scale(350)),expanded.getOrDefault(key,true))).expandX().widget();
                sections.put(section,key);
                for(var e:entry.getValue()) addRow(section,e,false);
            }
        }else if(controls.isEmpty()){
            info.add(theme.label("此模块使用 Slime 的专用控件。").color(cat.textSecondaryColor()));
            info.add(theme.button("打开专用编辑器")).expandX().widget().action=this::advanced;
        }
        if(active!=null)active.checked=item.active();
        invalidate();
    }
    final Map<WSection,String> sections=new IdentityHashMap<>();
    void addRow(WContainer parent,Entry e,boolean primary){
        var row=parent.add(theme.horizontalList()).expandX().padHorizontal(3).padVertical(1).widget();
        String full=primary?"快捷键":label(e);
        var name=row.add(theme.label(fit(full,theme.scale(214)))).padRight(theme.scale(11)).expandCellX().centerY().widget();
        String desc=tr(e.keyName()+".tooltips","");
        name.tooltip=desc.isBlank()?full:full+"\n"+desc;
        var ctl=row.add(theme.horizontalList()).right().centerY().widget();
        controls.put(e.keyName(),ctl);
        edits.create(ctl,e.ref(),full);
        if(e.ref().hasDefaultValue()){
            var reset=row.add(theme.button(RESET.texture())).right().centerY().widget();
            reset.tooltip="恢复默认值";
            reset.action=()->{e.ref().resetValue();refresh=true;};
        }
    }
    @Override public void method_25393(){
        super.method_25393();
        if(active!=null)active.checked=item.active();
        if(!binding() && (refresh || !SlimeCompat.entries(item.module()).stream().filter(Entry::shouldShow).toList().equals(visible)))
            rebuild();
    }
    void report(String s){status.set(s);}
    @SuppressWarnings("unchecked")
    boolean write(Ref<?> ref,Object value){
        if(Objects.equals(ref.getValue(),value))return true;
        try{
            ((Ref<Object>)ref).setValue(value);
            if(Objects.equals(ref.getValue(),value)){report("");return true;}
        }catch(IllegalArgumentException ignored){}
        report("值无效，已保留原值");return false;
    }
    boolean binding(){return listening!=null;}
    void listen(Ref<?> ref,WButton button){
        held.clear();listening=ref;
        button.set("请按键…");
        report("Esc 取消   Del 清除");
    }
    private void finish(boolean cancel){
        var ref=listening;
        listening=null;report("");
        if(!cancel){
            MultiKeyBind old=(MultiKeyBind)ref.getValue();
            int[] codes=held.stream().mapToInt(Integer::intValue).toArray();
            try{
                var replacement=new MultiKeyBind(codes).withToggleOnRelease(old.isToggleOnRelease()).withAllowVanilla(old.isAllowVanilla());
                if(write(ref,replacement)&&!Objects.equals(old,ref.getValue()))UiAudio.bound();
            }
            catch(IllegalArgumentException ex){report("无法绑定该按键");}
        }
        held.clear();refresh=true;
    }
    @Override public boolean method_25404(class_11908 key){
        if(!binding())return super.method_25404(key);
        int code=key.comp_4795();
        if(code==256)finish(true);
        else if(code==261||code==259){held.clear();finish(false);}
        else if(code>0)held.add(code);
        return true;
    }
    @Override public boolean method_16803(class_11908 key){
        if(!binding())return super.method_16803(key);
        if(held.contains(key.comp_4795()))finish(false);
        return true;
    }
    @Override public boolean method_25402(class_11909 click,boolean twice){
        if(!binding()){ClientView.point(this,click);return super.method_25402(click,twice);}
        held.add(KeyCode.getKeyCodeFromMouseAction(click.method_74245()));finish(false);return true;
    }
    @Override public boolean method_25400(class_11905 c){return binding() || super.method_25400(c);}
}
