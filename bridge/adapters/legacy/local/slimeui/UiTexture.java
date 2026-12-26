package local.slimeui;

import net.minecraft.*;

/** One registered texture per visible screen. Update only when its content changes. */
public final class UiTexture implements AutoCloseable {
    private final class_1060 owner;
    private final class_2960 key;
    private final class_1043 texture;
    final int width,height;
    public UiTexture(class_1060 owner,class_2960 key,int width,int height){
        this.owner=owner;this.key=key;this.width=width;this.height=height;
        texture=new class_1043(width,height,false);
        owner.method_4616(key,texture);
    }
    void upload(int[] pixels){upload(pixels,false);}
    public void upload(int[] pixels,boolean opaque){
        if(pixels.length!=width*height)throw new IllegalArgumentException("Unexpected canvas size");
        var image=texture.method_4525();
        int mask=opaque?0xff000000:0;
        for(int y=0,i=0;y<height;y++)for(int x=0;x<width;x++)
            GraphicsBackend.put(image,x,y,pixels[i++]|mask);
        texture.method_4524();
        // The panel is already antialiased at framebuffer resolution. Interpolating it
        // again softens CJK strokes on 1.21.1 when the GUI scale rounds up.
        texture.method_4527(opaque,false);
    }
    private long firstFrame;
    static final long FADE_NS=71_428_571L;
    void show(class_332 ctx,int w,int h,long closing){
        long now=System.nanoTime();
        if(firstFrame==0)firstFrame=now;
        long elapsed=closing==0?now-firstFrame:FADE_NS-(now-closing);
        show(ctx,w,h,(int)(255*Math.clamp(elapsed/(double)FADE_NS,0,1)));
    }
    public void show(class_332 ctx,int w,int h,int alpha){
        GraphicsBackend.draw(ctx,key,w,h,width,height,alpha);
    }
    @Override public void close(){owner.method_4615(key);}
}
