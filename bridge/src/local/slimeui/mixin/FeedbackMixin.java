package local.slimeui.mixin;

import local.slimeui.Feedback;
import meteordevelopment.meteorclient.gui.widgets.pressable.WPressable;
import net.minecraft.class_11909;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Meteor dispatches a press on release. Check the private Slime theme before playing. */
@Mixin(value=WPressable.class,remap=false)
public abstract class FeedbackMixin {
    @Shadow protected boolean pressed;
    @Inject(method="onMouseReleased",at=@At("HEAD"))
    private void slimeui$press(class_11909 event,CallbackInfoReturnable<Boolean> ci){
        if(pressed)Feedback.pressed((WPressable)(Object)this,event.method_74245());
    }
}
