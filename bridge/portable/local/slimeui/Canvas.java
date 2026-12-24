package local.slimeui;

import java.awt.*;
import java.awt.image.*;
import java.awt.font.FontRenderContext;
import java.util.List;
import java.util.ArrayList;
import java.util.function.IntConsumer;
import net.minecraft.*;
import static local.slimeui.SlimeUI.*;

/** Cache the whole panel until the hovered row, layout or a setting changes. */
final class Canvas implements AutoCloseable {
    static final int TEXT=0xeeeef7, SOFT=0xbac2da;
    static final int W=1920;
    private static final Font FONT=chooseFont();
    private static final FontRenderContext METRICS=new FontRenderContext(null,true,true);
    private static final class_2960 ID=class_2960.method_60655("slime_catppuccin_bridge","browser");
    private static Font chooseFont(){
        for(String s:List.of("Microsoft YaHei UI","PingFang SC","Noto Sans CJK SC","Dialog")){
            Font f=new Font(s,Font.PLAIN,18);
            if(f.canDisplay('模'))return f;
        }
        return new Font("Dialog",Font.PLAIN,18);
    }
    static double measure(String s){return FONT.getStringBounds(s,METRICS).getWidth();}
    static int mix(int a,int b,int pct){
        int color=0;
        for(int n=0;n<24;n+=8)color|=((((a>>n)&255)*(100-pct)+((b>>n)&255)*pct)/100)<<n;
        return color;
    }
    record Hit(int x,int y,int w,int h,Item item,IntConsumer action){
        boolean at(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
    }
    record Scroll(int x,int y,int w,int h,IntConsumer action){
        boolean at(double px,double py){return px>=x&&py>=y&&px<x+w&&py<y+h;}
    }
    final List<Hit> hits=new ArrayList<>();
    final List<Scroll> scroll=new ArrayList<>();
    int h,accent,head,panel,highlight;
    boolean dirty=true;
    double mx=-1,my=-1;
    private UiTexture texture;
    private BufferedImage image;
    private Graphics2D g;
    Hit at(double x,double y){
        for(int i=hits.size()-1;i>=0;i--)if(hits.get(i).at(x,y))return hits.get(i);
        return null;
    }
    void draw(class_332 ctx,int w,int height,Runnable paint){
        var client=class_310.method_1551();
        int tw=Math.clamp(client.method_22683().method_4489(),960,2560);
        int th=(int)Math.clamp(Math.round((double)tw*height/w),360,2160);
        if(texture==null||tw!=texture.width||th!=texture.height){
            close();
            texture=new UiTexture(client.method_1531(),ID,tw,th);
            image=new BufferedImage(tw,th,BufferedImage.TYPE_INT_ARGB);
            dirty=true;
        }
        if(dirty){
            h=(int)Math.round((double)W*height/w);
            accent=StartupColor.read();
            highlight=mix(accent,TEXT,((accent>>8)&255)<80?40:10);
            head=0x11111b;panel=0x181825;
            if(Boolean.parseBoolean(prefs.getProperty("theme.tintPanels","true"))){
                head=mix(head,accent,3);panel=mix(panel,accent,5);
            }
            g=image.createGraphics();
            hits.clear();scroll.clear();
            try{
                g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,tw,th);
                g.setComposite(AlphaComposite.SrcOver);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_ON);
                g.scale(tw/(double)W,th/(double)h);
                rect(0,0,W,h,0,0x080818,105);
                paint.run();
            }finally{g.dispose();g=null;}
            texture.upload(((DataBufferInt)image.getRaster().getDataBuffer()).getData(),false);
            dirty=false;
        }
        texture.show(ctx,w,height,255);
    }
    void rect(int x,int y,int w,int h,int radius,int rgb,int alpha){
        g.setColor(new Color(rgb|(alpha<<24),true));g.fillRoundRect(x,y,w,h,radius*2,radius*2);
    }
    void text(String s,int x,int centerY,int rgb,boolean center){
        g.setColor(new Color(rgb));g.setFont(FONT);
        var m=g.getFontMetrics();
        g.drawString(s,center?x-m.stringWidth(s)/2:x,centerY+(m.getAscent()-m.getDescent())/2);
    }
    void card(int x,int y,int w,int h){
        rect(x-1,y-1,w+2,h+2,10,0x070710,92);
        rect(x,y,w,h,9,panel,222);
    }
    void add(int x,int y,int w,int h,Item item,IntConsumer action){hits.add(new Hit(x,y,w,h,item,action));}
    boolean over(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    void button(String s,int x,int y,int w,int h,boolean current,Runnable click){
        boolean hot=over(x,y,w,h);
        rect(x,y,w,h,5,current?accent:TEXT,current?(hot?94:65):(hot?31:12));
        text(fit(s,w-12),x+w/2,y+h/2,current?highlight:TEXT,true);
        add(x,y,w,h,null,k->{if(k==0){UiAudio.click();click.run();}});
    }
    public void close(){
        if(texture!=null)texture.close();
        texture=null;image=null;hits.clear();scroll.clear();
    }
}
