package local.slimeui.mixin;

import local.slimeui.startup.StartupArt;
import net.minecraft.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Only the initial game load. Vanilla keeps the logo, screen transition and completion callback. */
@Mixin(value=class_425.class,remap=false)
public abstract class SplashMixin {
    @Shadow @Final private boolean field_18219;
    @Shadow @Final private class_310 field_18217;
    @Shadow @Final private class_4011 field_17767;
    @Shadow private long field_17771;
    @Unique private StartupArt slimeui$scene;
    @Unique private boolean slimeui$failed;

    // The second width lookup is after the clear and immediately before the logo.
    @Inject(method="method_25394",at=@At(value="INVOKE",ordinal=1,
        target="Lnet/minecraft/class_332;method_51421()I"))
    private void slimeui$draw(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
        if(field_18219||slimeui$failed)return;
        try{
            long now=class_156.method_658();
            if(slimeui$scene==null)slimeui$scene=new StartupArt(field_18217,now);
            slimeui$scene.draw(ctx,now,field_17771,field_17767.method_18229());
        }catch(RuntimeException ex){
            slimeui$failed=true;
            slimeui$release();
            System.err.println("[Slime UI] Startup scene unavailable. Using game overlay. "+ex);
        }
    }

    @ModifyArg(method="method_25394",at=@At(value="INVOKE",
        target="Lnet/minecraft/class_332;method_51739(Lnet/minecraft/class_1921;IIIII)V"),index=5)
    private int slimeui$fade(int original){
        return slimeui$scene==null?original:0;
    }

    @Inject(method="method_18103",at=@At("HEAD"),cancellable=true)
    private void slimeui$meter(class_332 ctx,int x0,int y0,int x1,int y1,float opacity,CallbackInfo ci){
        if(slimeui$scene!=null)ci.cancel();
    }

    @Inject(method="method_25394",at=@At(value="INVOKE",
        target="Lnet/minecraft/class_310;method_18502(Lnet/minecraft/class_4071;)V"))
    private void slimeui$done(class_332 ctx,int x,int y,float delta,CallbackInfo ci){
        slimeui$release();
    }

    @Unique private void slimeui$release(){
        if(slimeui$scene!=null)slimeui$scene.close();
        slimeui$scene=null;
    }
}
