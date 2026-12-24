package local.slimeui;
import net.minecraft.*;
import com.mojang.blaze3d.systems.RenderSystem;

final class GraphicsBackend {
    static void put(class_1011 image,int x,int y,int argb){
        image.method_4305(x,y,(argb&0xff00ff00)|((argb&0xff)<<16)|((argb>>>16)&0xff));
    }
    static void draw(class_332 ctx,class_2960 id,int w,int h,int tw,int th,int alpha){
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ctx.method_51422(1,1,1,alpha/255f);
        try{ctx.method_25293(id,0,0,w,h,0f,0f,tw,th,tw,th);}
        finally{ctx.method_51422(1,1,1,1);RenderSystem.disableBlend();}
    }
}
