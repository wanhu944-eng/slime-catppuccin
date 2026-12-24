package local.slimeui.mixin;

import local.slimeui.UiAudio;
import me.matl114.hacks.modules.task.ModuleSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Slime 1.2.2.4 calls this after HotKeyUtils changes a flag, before the chat setting is checked. */
@Mixin(value=ModuleSettings.class,remap=false)
public abstract class ToggleMixin {
    @Inject(method="sendToggleMessage",at=@At("HEAD"))
    private void slimeui$toggle(String name,boolean enabled,CallbackInfo ci){
        UiAudio.hotkey(enabled);
    }
}
