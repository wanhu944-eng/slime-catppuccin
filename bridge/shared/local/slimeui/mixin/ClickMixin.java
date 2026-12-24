package local.slimeui.mixin;
import local.slimeui.SlimeUI;
import me.matl114.hacks.modules.task.ClickGui;
import me.matl114.managers.input.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=ClickGui.class,remap=false)
public abstract class ClickMixin {
    @Inject(method="openClickGui",at=@At("HEAD"),cancellable=true)
    private void slimeui$open(CallbackInfo ci) {
        if(SlimeUI.open()) ci.cancel();
    }
    @Inject(method="onHotkey",at=@At("HEAD"),cancellable=true)
    private void slimeui$key(IHotKey key,IInputManager im,CallbackInfoReturnable<Boolean> cb) {
        if(SlimeUI.handleKey()) cb.setReturnValue(true);
    }
}
