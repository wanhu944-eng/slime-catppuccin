package local.slimeui;

import java.io.IOException;
import java.nio.file.Files;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinGuiTheme;
import me.pindour.catppuccin.gui.themes.catppuccin.colors.CatppuccinAccentColor;
import me.pindour.catppuccin.gui.themes.catppuccin.flavors.CatppuccinFlavors;
import meteordevelopment.meteorclient.gui.GuiThemes;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2507;

/** Startup can precede Meteor's GUI initialization. Never set a global theme here. */
public final class StartupColor {
    private StartupColor(){}
    public static int read(){
        if(Boolean.parseBoolean(SlimeUI.prefs.getProperty(SlimeTheme.ENABLED,"false"))){
            int rgb=SlimeTheme.parse(SlimeUI.prefs.getProperty(SlimeTheme.COLOR,""));
            if(rgb>=0)return rgb;
        }
        if(GuiThemes.get() instanceof CatppuccinGuiTheme active)
            return SlimeTheme.pack(active.accentColor());
        var path=FabricLoader.getInstance().getGameDir()
            .resolve("meteor-client/gui/themes/Catppuccin Screenshot.nbt");
        try{
            if(Files.isRegularFile(path)){
                var root=class_2507.method_10633(path);
                String flavor="Mocha",accent="Mauve";
                if(root!=null){
                    var groups=root.method_68568("settings").method_68569("groups");
                    for(int i=0;i<groups.size();i++){
                        var items=groups.method_68582(i).method_68569("settings");
                        for(int j=0;j<items.size();j++){
                            var item=items.method_68582(j);
                            String key=item.method_68564("name","");
                            if(key.equalsIgnoreCase("Flavor"))flavor=item.method_68564("value",flavor);
                            if(key.equalsIgnoreCase("Accent"))accent=item.method_68564("value",accent);
                        }
                    }
                }
                return SlimeTheme.pack(CatppuccinFlavors.valueOf(flavor)
                    .getColor(CatppuccinAccentColor.valueOf(accent).toColor()));
            }
        }catch(IOException | RuntimeException ex){
            System.err.println("[Slime UI] Cannot read startup palette: "+ex);
        }
        return 0xcba6f7;
    }
}
