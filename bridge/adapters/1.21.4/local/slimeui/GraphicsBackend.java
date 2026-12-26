package local.slimeui;
import net.minecraft.*;


final class GraphicsBackend {
    static void put(class_1011 image,int x,int y,int argb){
        image.method_61941(x,y,argb);
    }
    static void draw(class_332 ctx,class_2960 id,int w,int h,int tw,int th,int alpha){
        ctx.method_25293(class_1921::method_62277,id,0,0,0f,0f,w,h,tw,th,tw,th,(alpha<<24)|0xffffff);
    }
}
