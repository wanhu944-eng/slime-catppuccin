package local.slimeui;

import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.modules.HackModules;
import me.matl114.hacks.modules.task.ClickGui;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinGuiTheme;
import meteordevelopment.meteorclient.gui.GuiThemes;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import static meteordevelopment.meteorclient.MeteorClient.mc;

import static local.slimeui.SlimeUI.*;

final class ClientView {
    static CatppuccinGuiTheme theme(){return (CatppuccinGuiTheme)GuiThemes.get();}
    static double width(String s){return theme().textWidth(s);}
    public static boolean open(){
        if(!(GuiThemes.get() instanceof CatppuccinGuiTheme) || mc==null)return false;
        if(handleKey()) return true;
        mc.method_1507(new Browser(new SlimeTheme(theme())));
        return true;
    }
    public static boolean handleKey(){
        if(mc==null)return false;
        if(mc.field_1755 instanceof Details d && d.binding())return true;
        if(mc.field_1755 instanceof Browser || mc.field_1755 instanceof Details || mc.field_1755 instanceof Picker){
            mc.field_1755.method_25419();return true;
        }
        return false;
    }
    // A view propagates movement before updating its own hover state.
    static void point(class_437 screen,class_11909 e){
        for(int i=0;i<3;i++)screen.method_16014(e.comp_4798(),e.comp_4799());
    }
    static void settings(Item item){
        var local=mc.field_1755 instanceof Browser b?b.cat:new SlimeTheme(theme());
        mc.method_1507(new Details(local,item));
    }
}
