package local.slimeui;

import java.util.*;
import me.matl114.hacks.utils.config.EntrySet;
import me.matl114.managers.config.Ref;
import meteordevelopment.meteorclient.gui.WindowScreen;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.input.WTextBox;
import meteordevelopment.meteorclient.gui.widgets.containers.WView;
import meteordevelopment.meteorclient.gui.widgets.pressable.*;
import net.minecraft.class_2960;
import net.minecraft.class_11909;
import static local.slimeui.SlimeUI.*;
import static meteordevelopment.meteorclient.utils.Utils.getWindowHeight;

final class Picker extends WindowScreen {
    private record Option(class_2960 id,String label,String key){}
    private static final int PAGE_SIZE=60;
    final Ref<?> ref;
    final Details owner;
    final EntrySet<?> source;
    MapDraft<?,?> draft;
    final List<Option> options;
    final Set<class_2960> selected;
    WView view;
    WTextBox field;
    WLabel counter;
    WCheckbox selectedOnly;
    WButton done;
    String query="";
    int page;
    boolean only;
    Picker(Details owner,String title,Ref<?> ref,MapDraft<?,?> draft){
        this(owner,title,ref,draft.asSet());
        this.draft=draft;
    }
    Picker(Details owner,String title,Ref<?> ref,EntrySet<?> source){
        super(owner.cat,title);
        this.owner=owner;this.ref=ref;this.source=source;
        selected=new LinkedHashSet<>(source.idList());
        var registry=source.registry();
        var type=path(registry.method_46765().method_29177());
        String prefix=switch(type){
            case "entity_type"->"entity";case "mob_effect"->"effect";case "block_entity_type"->"block";default->type;
        };
        var all=new LinkedHashSet<>(selected);
        all.addAll(registry.method_10235());
        options=all.stream().map(id->{
            var key=id.toString().replace(':','.').replace('/','.');
            String fallback=path(id).replace('_',' ');
            String label=tr(prefix+"."+key,fallback);
            return new Option(id,label,compact(label+" "+id));
        }).sorted(Comparator.<Option>comparingInt(a->selected.contains(a.id)?0:1)
            .thenComparing(a->a.id.toString())).toList();
    }
    static String path(class_2960 id){String s=id.toString();return s.substring(s.indexOf(':')+1);}
    @Override public boolean method_25402(class_11909 e,boolean twice){
        ClientView.point(this,e);
        return super.method_25402(e,twice);
    }
    @Override protected void method_25426(){
        boolean returning=!firstInit;
        super.method_25426();
        if(returning)populate();
    }
    @Override public void method_25410(int w,int h){
        super.method_25410(w,h);reload();
    }
    @Override public void initWidgets(){
        window.minWidth=draft==null?456:568;
        var top=add(theme.horizontalList()).expandX().widget();
        field=top.add(theme.textBox(query,"搜索中文名或 ID")).minWidth(230).expandX().widget();
        field.setFocused(true);field.setCursorMax();
        field.action=()->{query=field.get();page=0;populate();};
        selectedOnly=top.add(theme.checkbox(only)).widget();
        top.add(theme.label("仅看已选"));
        selectedOnly.action=()->{only=selectedOnly.checked;page=0;populate();};
        view=add(theme.view()).expandX().widget();
        view.maxHeight=Math.min(theme.scale(440),getWindowHeight()-theme.scale(265));
        view.scrollOnlyWhenMouseOver=true;
        view.spacing=theme.scale(3);
        var foot=add(theme.horizontalList()).expandX().widget();
        foot.add(theme.button("上一页")).widget().action=()->{if(page>0){page--;populate();}};
        counter=foot.add(theme.label("")).expandCellX().centerX().widget();
        foot.add(theme.button("下一页")).widget().action=()->{page++;populate();};
        done=foot.add(theme.button("保存")).widget();
        done.action=()->{
            if(screenWrite())method_25419();
            else counter.set("Slime 未接受此设置");
        };
        done.tooltip="保存选择。按 Esc 取消";
        populate();
    }
    private boolean screenWrite(){
        try{return owner.write(ref,draft==null?new EntrySet<>(new ArrayList<>(selected),source.registry()):draft.finish(selected));}
        catch(IllegalArgumentException ex){return false;}
    }
    void populate(){
        String needle=compact(query);
        var hits=options.stream().filter(a->(!only||selected.contains(a.id)) && a.key.contains(needle)).toList();
        int pages=Math.max(1,(hits.size()+PAGE_SIZE-1)/PAGE_SIZE);
        page=Math.clamp(page,0,pages-1);
        view.clear();
        if(hits.isEmpty())view.add(theme.label("没有匹配项")).centerX().pad(12);
        for(var option:hits.subList(page*PAGE_SIZE,Math.min(hits.size(),(page+1)*PAGE_SIZE))){
            var row=view.add(theme.horizontalList()).expandX().padVertical(1).widget();
            var toggle=row.add(theme.checkbox(selected.contains(option.id))).widget();
            var name=row.add(theme.label(fit(option.label,theme.scale(195)))).expandCellX().widget();
            name.tooltip=option.label;
            var text=row.add(theme.label(fit(path(option.id),theme.scale(197))).color(theme.textSecondaryColor())).right().widget();
            text.tooltip=option.id.toString();
            if(draft!=null && toggle.checked)draft.controls(this,row,option.id,option.label);
            toggle.action=()->{
                if(toggle.checked)selected.add(option.id);else selected.remove(option.id);
                if(only||draft!=null)taskAfterRender=this::populate;
                count(pages);
            };
            name.action=text.action=()->{toggle.checked=!toggle.checked;toggle.action.run();};
        }
        count(pages);
    }
    void count(int pages){counter.set("已选 "+selected.size()+"   ·   "+(page+1)+" / "+pages);}
}
