package local.slimeui;
import net.minecraft.*;
import static local.slimeui.SlimeUI.*;

/** No Meteor linkage on game versions without the matching Catppuccin theme. */
final class ClientView {
    static boolean open(){
        var mc=class_310.method_1551();
        if(mc==null)return false;
        if(!handleKey())mc.method_1507(new Browser(mc.field_1755));
        return true;
    }
    static boolean handleKey(){
        if(class_310.method_1551().field_1755 instanceof Browser b){
            if(b.listen==null&&b.entry==null)b.method_25419();
            return true;
        }
        return false;
    }
    static double width(String s){return Canvas.measure(s);}
    static void settings(Item item){
        if(class_310.method_1551().field_1755 instanceof Browser b)b.inspect(item);
        else gui().openConfigurateScreen(item.module());
    }
}
