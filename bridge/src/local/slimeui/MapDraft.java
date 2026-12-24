package local.slimeui;

import java.util.*;
import me.matl114.hacks.utils.config.*;
import meteordevelopment.meteorclient.gui.screens.settings.ColorSettingScreen;
import meteordevelopment.meteorclient.gui.widgets.containers.WHorizontalList;
import meteordevelopment.meteorclient.settings.ColorSetting;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.class_2960;
import net.minecraft.class_5251;
import static meteordevelopment.meteorclient.MeteorClient.mc;

// Only commit after Save. Visiting the color picker must preserve draft changes.
final class MapDraft<T,V> {
    final EntryPrimitiveMap<T,V> original;
    final Map<class_2960,Object> values=new LinkedHashMap<>();
    MapDraft(EntryPrimitiveMap<T,V> original){
        this.original=original;
        original.map().forEach((k,v)->values.put(original.registry().method_10221(k.entry()),v));
    }
    EntrySet<T> asSet(){
        return new EntrySet<>(new ArrayList<>(values.keySet()),original.registry());
    }
    @SuppressWarnings("unchecked")
    EntryPrimitiveMap<T,V> finish(Set<class_2960> selected){
        var entries=new LinkedHashMap<Holder<T>,V>();
        for(var id:selected){
            var key=original.registry().method_63535(id);
            if(key==null)throw new IllegalArgumentException("Unknown id "+id);
            entries.put(Holder.of(original.registry(),key),(V)value(id));
        }
        return new EntryPrimitiveMap<>(original.registry(),original.valueType(),original.defaultValuePrimitive(),entries);
    }
    private Object value(class_2960 id){
        return values.computeIfAbsent(id,k->{
            var def=original.defaultValuePrimitive();
            if(def.isPresent())return def.get().value();
            var empty=original.valueType().createEmpty();
            if(empty!=null)return empty;
            return switch(original.valueType().typeName()){
                case "color" -> class_5251.method_27717(0xffffff);
                case "boolean" -> Boolean.TRUE;
                case "double" -> Double.valueOf(1);
                case "int" -> Integer.valueOf(0);
                default -> throw new IllegalArgumentException(original.valueType().typeName());
            };
        });
    }
    void controls(Picker parent,WHorizontalList row,class_2960 id,String label){
        var t=parent.owner.cat;
        var v=value(id);
        if(v instanceof class_5251 rgb){
            var sample=new SettingColor(new java.awt.Color(rgb.method_27716()));
            row.add(t.quad(sample)).centerY();
            var edit=row.add(t.button(String.format("#%06X",rgb.method_27716()&0xffffff))).right().widget();
            edit.action=()->{
                var setting=new ColorSetting.Builder().name(label).defaultValue(sample).build();
                var picker=new ColorSettingScreen(t,setting);
                picker.action=()->{
                    var c=setting.get();
                    values.put(id,class_5251.method_27717((c.r<<16)|(c.g<<8)|c.b));
                };
                mc.method_1507(picker);
            };
        }else if(v instanceof Boolean val){
            var enabled=row.add(t.checkbox(val)).widget();
            enabled.action=()->values.put(id,enabled.checked);
            row.add(t.label("启用"));
        }else if(v instanceof Double val){
            var num=row.add(t.doubleEdit(val,-Double.MAX_VALUE,Double.MAX_VALUE,0,1,5,true)).widget();
            num.action=()->{if(Double.isFinite(num.get()))values.put(id,num.get());};
        }else if(v instanceof Integer val){
            var num=row.add(t.intEdit(val,Integer.MIN_VALUE,Integer.MAX_VALUE,true)).widget();
            num.action=()->values.put(id,num.get());
        }
    }
}
