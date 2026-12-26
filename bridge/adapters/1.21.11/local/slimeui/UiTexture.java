package local.slimeui;

import java.nio.IntBuffer;
import net.minecraft.*;
import org.lwjgl.system.MemoryUtil;

/** Browser texture for the 1.21.11 GUI renderer, owned by the current screen. */
final class UiTexture implements AutoCloseable {
    private final class_1060 owner;
    private final class_2960 key;
    private final class_1043 texture;
    private final IntBuffer pixels;
    final int width,height;
    UiTexture(class_1060 owner,class_2960 key,int width,int height){
        this.owner=owner;this.key=key;this.width=width;this.height=height;
        texture=new class_1043("Slime module browser",width,height,false);
        owner.method_4616(key,texture);
        pixels=MemoryUtil.memIntBuffer(texture.method_4525().method_67769(),width*height);
    }
    void upload(int[] data){
        if(data.length!=pixels.capacity())throw new IllegalArgumentException("Unexpected canvas size");
        for(int i=0;i<data.length;i++)
            pixels.put(i,Integer.reverseBytes(Integer.rotateLeft(data[i],8)));
        texture.method_4524();
    }
    private long firstFrame;
    static final long FADE_NS=71_428_571L;
    void show(class_332 ctx,int w,int h,long closing){
        long now=System.nanoTime();
        if(firstFrame==0)firstFrame=now;
        long elapsed=closing==0?now-firstFrame:FADE_NS-(now-closing);
        int alpha=(int)(255*Math.clamp(elapsed/(double)FADE_NS,0,1));
        ctx.method_25293(class_10799.field_56883,key,0,0,0,0,w,h,width,height,width,height,(alpha<<24)|0xffffff);
    }
    @Override public void close(){owner.method_4615(key);}
}
