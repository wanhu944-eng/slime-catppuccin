package local.slimeui;

import me.matl114.plugins.SlimefunHelperPlugin;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.FabricLoader;

/** This entrypoint is discovered by Slime 1.2.x. The 1.1.x path never loads this class. */
public final class SlimePlugin implements SlimefunHelperPlugin {
    private ModContainer owner;
    @Override public String getPluginId(){return "slime_catppuccin_bridge";}
    @Override public ModContainer getContainer(){
        return owner!=null?owner:FabricLoader.getInstance().getModContainer(getPluginId()).orElseThrow();
    }
    @Override public void onDiscovered(ModContainer value){owner=value;}
    @Override public void onConfigBootstrap(){SlimeCompat.bootstrap("plugin");}
    @Override public void onListenerBootstrap(){}
    @Override public void onModuleBootstrap(){}
    @Override public void postInitialize(){SlimeCompat.bootstrap("plugin");}
}
