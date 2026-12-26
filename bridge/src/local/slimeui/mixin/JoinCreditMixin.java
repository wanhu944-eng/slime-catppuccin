package local.slimeui.mixin;

import local.slimeui.StartupColor;
import net.minecraft.class_2561;
import net.minecraft.class_2678;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** One local HUD line per play session. Respawn and dimension changes keep the same handler. */
@Mixin(value=class_634.class,remap=false)
public abstract class JoinCreditMixin {
    @Unique private boolean slimeui$creditShown;

    @Inject(method="method_11120(Lnet/minecraft/class_2678;)V",at=@At("TAIL"))
    private void slimeui$showCredit(class_2678 packet,CallbackInfo ci){
        if(slimeui$creditShown)return;
        slimeui$creditShown=true;
        int accent=StartupColor.read();
        // Very dark custom accents need a lighter tint on the chat background.
        if((accent>>16)*299+((accent>>8)&255)*587+(accent&255)*114<112000)
            accent=((accent&0xfefefe)>>>1)+0x7f7f7f;
        var message=class_2561.method_43470("[Slime] ").method_54663(accent)
            .method_10852(class_2561.method_43470("Catppuccin UI 已加载").method_54663(0xf2f4ff))
            .method_10852(class_2561.method_43470(" · 出品人 ").method_54663(0xbac2de))
            .method_10852(class_2561.method_43470("L___0").method_54663(0xffdf80));
        class_310.method_1551().field_1705.method_1743().method_1812(message);
    }
}
