package local.slimeui.startup;

import java.nio.IntBuffer;
import local.slimeui.StartupColor;
import net.minecraft.*;
import org.lwjgl.system.MemoryUtil;

/** One dynamic texture, owned by the initial SplashOverlay and used on the render thread. */
public final class StartupArt implements AutoCloseable {
    private static final class_2960 SKY=class_2960.method_60655("slime_catppuccin_bridge","startup/sky");
    private final class_1060 textures;
    private final int color;
    private long last,resizedAt;
    private double displayed,seconds;
    private class_1043 texture;
    private IntBuffer pixels;
    private NightLake lake;

    public StartupArt(class_310 client,long now){
        textures=client.method_1531();
        last=now;
        color=StartupColor.read();
    }

    private void create(int width){
        close();
        lake=new NightLake(width,color);
        texture=new class_1043("Slime night lake",width,NightLake.H,false);
        textures.method_4616(SKY,texture);
        pixels=MemoryUtil.memIntBuffer(texture.method_4525().method_67769(),width*NightLake.H);
    }

    public void draw(class_332 ctx,long now,long finished,float progress){
        int w=ctx.method_51421(),h=ctx.method_51443();
        double after=finished<0?-1:(now-finished)*.001;
        if(after>=2||w<=0||h<=0)return;
        int width=Math.clamp(Math.round(NightLake.H*(double)w/h),320,1440);
        if(lake==null||lake.w==width)resizedAt=now;
        boolean init=lake==null||lake.w!=width&&now-resizedAt>=160;
        if(init){
            create(width);
            resizedAt=now;
        }
        width=lake.w;
        if(init||now-last>=16){
            // Smooth actual progress without making it regress on a reload stage change.
            double target=finished>=0?1:Math.clamp((double)progress,0,1);
            // A blocking resource upload can take most of the first second.
            // Bound the visual step so a missed frame doesn't teleport the comet.
            double dt=Math.clamp(now-last,0,65)*.001;
            seconds+=dt;
            double step=1-Math.exp(-dt/(finished>=0?.114:.19));
            displayed+=Math.min(Math.max(0,target-displayed)*step,dt*2.65);
            if(after>.60)displayed=1;
            double bar=Math.clamp((1-after)/.34,0,1);
            int[] data=lake.render(seconds,displayed,bar);
            // NativeImage's RGBA byte order is ABGR as a little-endian int.
            for(int i=0;i<data.length;i++)
                pixels.put(i,Integer.reverseBytes((data[i]<<8)|255));
            texture.method_4524();
            last=now;
        }
        int alpha=(int)Math.round(255*Math.min(1,2-after));
        ctx.method_25293(class_10799.field_56883,SKY,0,0,0,0,w,h,width,NightLake.H,
            width,NightLake.H,(alpha<<24)|0xffffff);
    }

    @Override public void close(){
        if(texture!=null)textures.method_4615(SKY);
        pixels=null;
        texture=null;
        lake=null;
    }
}
