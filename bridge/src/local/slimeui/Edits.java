package local.slimeui;

import me.matl114.hacks.utils.config.*;
import me.matl114.managers.config.Ref;
import me.matl114.managers.config.ConfigEnum;
import me.matl114.managers.input.MultiKeyBind;
import meteordevelopment.meteorclient.gui.widgets.containers.*;
import meteordevelopment.meteorclient.gui.screens.settings.ColorSettingScreen;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import java.util.*;
import java.util.function.*;
import static meteordevelopment.meteorclient.MeteorClient.mc;
import static local.slimeui.SlimeUI.*;

final class Edits {
    final Details screen;
    Edits(Details screen){this.screen=screen;}
    void create(WHorizontalList row,Ref<?> ref,String label){
        var theme=screen.cat;
        Object v=ref.getValue();
        SlimeCompat.Choice e=SlimeCompat.choice(v);
        if(v instanceof MultiKeyBind bind){
            var b=row.add(theme.button(bind.isEmpty()?"未绑定":fit(bind.getKeyStr(),theme.scale(152)))).minWidth(80).widget();
            b.tooltip="点击后按下组合键，松开即保存";
            b.action=()->screen.listen(ref,b);
            var mode=row.add(theme.dropdown(new String[]{"按下","松开"},bind.isToggleOnRelease()?"松开":"按下")).widget();
            mode.action=()->screen.write(ref,((MultiKeyBind)ref.getValue()).withToggleOnRelease(mode.get().equals("松开")));
            var vanilla=row.add(theme.checkbox(bind.isAllowVanilla())).widget();
            vanilla.tooltip="允许原版按键同时生效";
            row.add(theme.label("原版").color(theme.textSecondaryColor())).widget().tooltip=vanilla.tooltip;
            vanilla.action=()->screen.write(ref,((MultiKeyBind)ref.getValue()).withAllowVanilla(vanilla.checked));
        } else if(v instanceof WrapColor col){
            var color=new SettingColor(new java.awt.Color(col.asRGB()));
            row.add(theme.quad(color)).centerY();
            String hex=String.format("#%06X",col.asRGB()&0xffffff);
            var edit=row.add(theme.button(hex)).widget();
            edit.action=()->{
                var setting=new ColorSetting.Builder().name(label).defaultValue(color).build();
                var picker=new ColorSettingScreen(theme,setting);
                picker.action=()->{
                    var c=setting.get();
                    screen.write(ref,new WrapColor(new java.awt.Color(c.r,c.g,c.b)));
                };
                mc.method_1507(picker);
            };
        } else if(v instanceof TracingOption t){
            var box=row.add(theme.checkbox(t.box())).widget();row.add(theme.label("边框"));
            var line=row.add(theme.checkbox(t.line())).widget();row.add(theme.label("追踪线"));
            box.action=line.action=()->screen.write(ref,new TracingOption(box.checked,line.checked));
        } else if(v instanceof EntrySet<?> set && v.getClass()==EntrySet.class){
            var edit=row.add(theme.button("已选 "+set.idList().size()+" 项")).widget();
            edit.action=()->mc.method_1507(new Picker(screen,label,ref,set));
            edit.tooltip="选择列表中的项目";
        } else if(v instanceof EntryPrimitiveMap<?,?> map && v.getClass()==EntryPrimitiveMap.class &&
                  Set.of("color","boolean","int","double").contains(map.valueType().typeName())){
            var edit=row.add(theme.button("已设 "+map.map().size()+" 项")).widget();
            edit.action=()->mc.method_1507(new Picker(screen,label,ref,new MapDraft<>(map)));
            edit.tooltip="为不同项目单独设置值";
        } else if(e!=null){
            var drop=row.add(theme.dropdown(e.values().toArray(String[]::new),e.value())).widget();
            drop.action=()->{var value=e.with(drop.get());if(value==null||!screen.write(ref,value))screen.refresh=true;};
        } else if(v instanceof WidgetPos pos && (pos.type==0 || pos.type==1)){
            var mode=row.add(theme.dropdown(new String[]{"比例","像素"},pos.type==0?"比例":"像素")).widget();
            mode.action=()->{screen.write(ref,pos.withType(mode.get().equals("比例")?0:1));screen.refresh=true;};
            Vec2 point=pos.type==0?pos.toPercentage():pos.toLength();
            var x=row.add(theme.doubleEdit(point.x(),-1e9,1e9,-1,1,pos.type==0?5:0,true)).widget();
            var y=row.add(theme.doubleEdit(point.y(),-1e9,1e9,-1,1,pos.type==0?5:0,true)).widget();
            x.tooltip="X";y.tooltip="Y";
            x.action=y.action=()->{
                var p=new Vec2(x.get(),y.get());
                screen.write(ref,pos.type==0?pos.withPercentage(p):pos.withLength(p));
            };
        } else if(v instanceof Pos3 pos){
            var x=row.add(theme.intEdit(pos.x(),Integer.MIN_VALUE,Integer.MAX_VALUE,true)).widget();
            var y=row.add(theme.intEdit(pos.y(),Integer.MIN_VALUE,Integer.MAX_VALUE,true)).widget();
            var z=row.add(theme.intEdit(pos.z(),Integer.MIN_VALUE,Integer.MAX_VALUE,true)).widget();
            x.tooltip="X";y.tooltip="Y";z.tooltip="Z";
            x.action=y.action=z.action=()->screen.write(ref,new Pos3(x.get(),y.get(),z.get()));
        } else if(v instanceof Vec2 || v instanceof LabelVec2){
            Vec2 pt=v instanceof LabelVec2 lv?lv.data():(Vec2)v;
            var x=row.add(theme.doubleEdit(pt.x(),-1e9,1e9,-1,1,5,true)).minWidth(68).widget();
            var y=row.add(theme.doubleEdit(pt.y(),-1e9,1e9,-1,1,5,true)).minWidth(68).widget();
            x.tooltip="X"; y.tooltip="Y";
            x.action=y.action=()->{
                var result=new Vec2(x.get(),y.get());
                screen.write(ref,v instanceof LabelVec2 lv?lv.withData(result):result);
            };
        } else if(v instanceof Vec3 || v instanceof LabelVec3){
            Vec3 pt=v instanceof LabelVec3 lv?lv.data():(Vec3)v;
            var x=row.add(theme.doubleEdit(pt.x(),-1e9,1e9,-1,1,5,true)).minWidth(54).widget();
            var y=row.add(theme.doubleEdit(pt.y(),-1e9,1e9,-1,1,5,true)).minWidth(54).widget();
            var z=row.add(theme.doubleEdit(pt.z(),-1e9,1e9,-1,1,5,true)).minWidth(54).widget();
            x.tooltip="X";y.tooltip="Y";z.tooltip="Z";
            x.action=y.action=z.action=()->{
                var result=new Vec3(x.get(),y.get(),z.get());
                screen.write(ref,v instanceof LabelVec3 lv?lv.withData(result):result);
            };
        } else if(v instanceof OptionalPrimitive<?> opt && (opt.getValue() instanceof Number || opt.getValue() instanceof Boolean)){
            var present=row.add(theme.checkbox(opt.isPresent())).widget();
            present.tooltip="使用自定义值";
            present.action=()->{screen.write(ref,opt.withPresent(present.checked));screen.refresh=true;};
            if(opt.isPresent())primitive(row,opt.getValue(),value->screen.write(ref,with(opt,value)));
        } else if(v instanceof StringFormat fmt){
            text(row,fmt.formatString(),s->screen.write(ref,fmt.withFormatString(s)));
        } else if(v instanceof RegistryRegex<?> re){
            text(row,re.getParent().regex(),s->screen.write(ref,re.withParent(new Regex(s))));
        } else if(v instanceof Regex re && v.getClass()==Regex.class){
            text(row,re.regex(),s->screen.write(ref,new Regex(s)));
        } else if(v instanceof String s){
            text(row,s,x->screen.write(ref,x));
        } else if(!primitive(row,v,x->screen.write(ref,x))){
            String title=v instanceof EntrySet<?> set?"已选 "+set.list().size()+" 项":"编辑…";
            var b=row.add(theme.button(title)).widget();b.action=screen::advanced;
            b.tooltip="在 Slime 完整编辑器中修改「"+label+"」";
        }
    }
    @SuppressWarnings("unchecked")
    private static <T> OptionalPrimitive<T> with(OptionalPrimitive<T> opt,Object value){
        return opt.withValue((T)value);
    }
    void text(WHorizontalList row,String value,Predicate<String> commit){
        var box=row.add(screen.cat.textBox(value)).minWidth(186).widget();
        String[] last={value};
        box.actionOnUnfocused=()->{
            if(last[0].equals(box.get()))return;
            try{if(commit.test(box.get()))last[0]=box.get();else box.set(last[0]);}
            catch(IllegalArgumentException ex){screen.report("格式不正确");box.set(last[0]);}
        };
    }
    record Choice(Object value,String display){
        public String toString(){return display;}
    }
    boolean primitive(WHorizontalList row,Object v,Predicate<Object> commit){
        var t=screen.cat;
        if(v instanceof Boolean b){
            var check=row.add(t.checkbox(b)).widget();
            check.action=()->{if(!commit.test(check.checked))check.checked=!check.checked;};
        }else if(v instanceof Integer n){
            int high=(int)Math.min(1000000000L,Math.max(10,Math.abs((long)n)*2));
            var edit=row.add(t.intEdit(n,Integer.MIN_VALUE,Integer.MAX_VALUE,n<0?-high:0,high)).minWidth(194).widget();
            edit.action=()->{if(!commit.test(edit.get()))screen.refresh=true;};
        }else if(v instanceof Double n){
            double high=Math.max(1,Math.abs(n)*2);
            var edit=row.add(t.doubleEdit(n,-Double.MAX_VALUE,Double.MAX_VALUE,n<0?-high:0,high,5,false)).minWidth(194).widget();
            edit.action=()->{if(!Double.isFinite(edit.get())||!commit.test(edit.get()))screen.refresh=true;};
        }else if(v instanceof Enum<?> en){
            var choices=Arrays.stream(en.getDeclaringClass().getEnumConstants()).map(o->
                new Choice(o,fit(o instanceof ConfigEnum c?clean(c.getDisplay().getString()):o.name(),t.scale(208)))).toArray(Choice[]::new);
            var dd=row.add(t.dropdown(choices,choices[en.ordinal()])).widget();
            dd.action=()->{if(!commit.test(dd.get().value()))screen.refresh=true;};
        }else return false;
        return true;
    }
}
