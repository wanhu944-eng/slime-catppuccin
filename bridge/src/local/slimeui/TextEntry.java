package local.slimeui;

import java.util.function.Predicate;
import net.minecraft.class_310;
import static local.slimeui.Canvas.*;
import static local.slimeui.SlimeUI.*;

/** Overlay with explicit commit. Slime validates the typed value only after confirmation. */
final class TextEntry {
    private final String title;
    private final Predicate<String> commit;
    private boolean select=true;
    private String error="";
    String text;
    TextEntry(String title,String initial,Predicate<String> commit){
        this.title=title;this.text=initial;this.commit=commit;
    }
    static boolean numeric(Object v){
        return v instanceof Integer||v instanceof Short||v instanceof Long||v instanceof Byte||
            v instanceof Double||v instanceof Float;
    }
    static Object parse(Object old,String s){
        if(old instanceof String)return s;
        String input=s.strip();
        if(old instanceof Integer)return Integer.valueOf(input);
        if(old instanceof Long)return Long.valueOf(input);
        if(old instanceof Short)return Short.valueOf(input);
        if(old instanceof Byte)return Byte.valueOf(input);
        if(old instanceof Double){double v=Double.parseDouble(input);if(Double.isFinite(v))return v;}
        if(old instanceof Float){float v=Float.parseFloat(input);if(Float.isFinite(v))return v;}
        throw new IllegalArgumentException();
    }
    void append(String input){
        if(input.isEmpty())return;
        String next=(select?"":text)+input.replace("\r","").replace("\n","");
        if(next.length()>2048){error="输入过长，请使用高级编辑";return;}
        text=next;select=false;error="";
    }
    boolean selected(){return select;}
    boolean invalid(){return !error.isEmpty();}
    void accept(Browser b){
        try{
            if(commit.test(text)){b.entry=null;b.message="";UiAudio.click();}
            else error="此值未生效，请检查范围或使用高级编辑";
        }catch(IllegalArgumentException ex){error="格式有误，请重新输入";}
        select=true;b.ui.dirty=true;
    }
    void key(Browser b,int key,int mods){
        boolean ctrl=(mods&2)!=0;
        if(key==256)b.entry=null;
        else if(key==257||key==335)accept(b);
        else if(ctrl&&key==65)select=true;
        else if(ctrl&&key==86)append(class_310.method_1551().field_1774.method_1460());
        else if(key==259||key==261){
            if(select||ctrl)text="";
            else if(!text.isEmpty())text=text.substring(0,text.offsetByCodePoints(text.length(),-1));
            select=false;error="";
        }else if(key==262||key==269)select=false;
        b.ui.dirty=true;
    }
    void draw(Browser b){
        Canvas ui=b.ui;int y=(ui.h-260)/2;
        ui.scroll.clear();ui.hits.clear();
        ui.rect(0,0,W,ui.h,0,0x05050b,168);
        ui.card(630,y,660,260);
        ui.text(fit(title,580),662,y+35,TEXT,false);
        ui.rect(662,y+69,596,54,7,ui.head,232);
        String visible=text;
        if(measure(text)>540){
            int i=text.offsetByCodePoints(text.length(),-Math.min(64,text.codePointCount(0,text.length())));
            visible=text.substring(i);
            while(!visible.isEmpty()&&measure(visible)>522)visible=visible.substring(visible.offsetByCodePoints(0,1));
            visible="…"+visible;
        }
        if(select)ui.rect(675,y+80,(int)measure(visible)+12,32,4,ui.accent,67);
        ui.text(visible+(select?"":"|"),681,y+96,TEXT,false);
        ui.add(662,y+69,596,54,null,k->select=false);
        ui.text(error.isEmpty()?"Enter 确认      Esc 取消      Ctrl + A 全选":error,662,y+150,error.isEmpty()?SOFT:0xf38ba8,false);
        ui.button("取消",952,y+191,143,42,false,()->b.entry=null);
        ui.rect(1110,y+191,148,42,6,ui.accent,ui.over(1110,y+191,148,42)?99:67);
        ui.text("确认",1184,y+212,ui.highlight,true);
        ui.add(1110,y+191,148,42,null,k->{if(k==0)accept(b);});
    }
}
