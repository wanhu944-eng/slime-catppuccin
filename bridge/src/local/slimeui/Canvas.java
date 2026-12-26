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
    static final int TEXT=0xf2f4ff, SOFT=0xdae0f1;
    static final int W=1920;
    private static final Font FONT=chooseFont();
    private static final FontRenderContext METRICS=new FontRenderContext(null,true,false);
    private static final class_2960 ID=class_2960.method_60655("slime_catppuccin_bridge","browser");
    private static Font chooseFont(){
        // The game and some Java mobile launchers have no AWT fonts installed.
        // Use a bundled OFL font first so every platform renders real glyphs.
        try(var in=Canvas.class.getResourceAsStream("/assets/slime_catppuccin_bridge/fonts/NotoSansSC-VF.ttf")){
            if(in!=null){
                Font bundled=Font.createFont(Font.TRUETYPE_FONT,in);
                if(bundled.canDisplay('模'))return bundled.deriveFont(Font.BOLD,16f);
            }
        }catch(Exception|LinkageError ignored){}
        try{
            var available=java.util.Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames(java.util.Locale.ROOT));
            for(String s:List.of("Noto Sans SC","Noto Sans CJK SC","Microsoft YaHei","PingFang SC","WenQuanYi Micro Hei")){
                if(!available.contains(s))continue;
                Font f=new Font(s,Font.BOLD,16);
                if(f.canDisplay('模'))return f;
            }
        }catch(Exception|LinkageError ignored){}
        return new Font(Font.DIALOG,Font.PLAIN,16);
    }
    private static final java.util.Map<String,Double> widths=new java.util.HashMap<>();
    static double measure(String s){
        if(s.length()>96)return FONT.getStringBounds(s,METRICS).getWidth();
        if(widths.size()>3000)widths.clear();
        return widths.computeIfAbsent(s,v->FONT.getStringBounds(v,METRICS).getWidth());
    }
    // Maintain enough vertical space for controls on ultrawide monitors.
    static double scale(int width,int height){return Math.max(.001,Math.min(width/(double)W,height/1017.6));}
    static double left(int width,int height){return (width-scale(width,height)*W)/2;}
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
    int h,accent,head,panel,highlight,base,surface,surface1,surface2,overlay;
    double density=1;
    private static int shade(int rgb,float[] hsv){
        if(hsv==null)return rgb;
        float value=(rgb&255)/255f;
        return Color.HSBtoRGB(hsv[0],Math.min(1f,hsv[1]*2.7f)*(.55f*(1-value)+.04f),value)&0xffffff;
    }
    private static double light(int c){return ((c>>16)*.2126+((c>>8)&255)*.7152+(c&255)*.0722)/255;}
    private void colors(){
        accent=StartupColor.read();
        boolean enabled=Boolean.parseBoolean(prefs.getProperty("theme.enabled","false"));
        boolean tint=enabled&&Boolean.parseBoolean(prefs.getProperty("theme.tintPanels","true"));
        float[] hsv=tint?Color.RGBtoHSB(accent>>16,(accent>>8)&255,accent&255,null):null;
        double gap=Math.abs(light(accent)-light(0x181825));
        highlight=mix(accent,TEXT,enabled?(int)Math.round(100*Math.clamp(.77-gap,.20,.77)):20);
        head=shade(0x11111b,hsv);panel=shade(0x181825,hsv);base=shade(0x1e1e2e,hsv);
        surface=shade(0x313244,hsv);surface1=shade(0x45475a,hsv);surface2=shade(0x585b70,hsv);overlay=shade(0x9399b2,hsv);
    }
    private int gw,gh;
    final Motion motion=new Motion();
    boolean dirty=true;
    double mx=-1,my=-1;
    private UiTexture texture;
    private BufferedImage image;
    private Graphics2D g;
    Hit at(double x,double y){
        for(int i=hits.size()-1;i>=0;i--)if(hits.get(i).at(x,y))return hits.get(i);
        return null;
    }
    void draw(class_332 ctx,int w,int height,Runnable paint,long closing){
        var client=class_310.method_1551();
        if(gw!=w||gh!=height){gw=w;gh=height;motion.reset();dirty=true;}
        int fw=client.method_22683().method_4489(),fh=client.method_22683().method_4506();
        if(fw<1||fh<1)return;
        double fit=Math.min(1,Math.min(3840./fw,2160./fh));
        int tw=Math.max(1,(int)Math.round(fw*fit)),th=Math.max(1,(int)Math.round(fh*fit));
        if(texture==null||tw!=texture.width||th!=texture.height){
            close();
            texture=new UiTexture(client.method_1531(),ID,tw,th);
            image=new BufferedImage(tw,th,BufferedImage.TYPE_INT_ARGB);
            dirty=true;
        }
        long now=System.nanoTime();
        if(dirty||motion.needsFrame(now)){
            motion.begin(now);
            double zoom=scale(w,height);
            h=(int)Math.round(height/zoom);
            density=(double)tw*zoom/w;
            colors();
            g=image.createGraphics();
            hits.clear();scroll.clear();
            try{
                g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,tw,th);
                g.setComposite(AlphaComposite.SrcOver);
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS,RenderingHints.VALUE_FRACTIONALMETRICS_OFF);
                g.scale(tw/(double)w,th/(double)height);
                g.translate(left(w,height),0);
                g.scale(zoom,zoom);
                paint.run();
            }finally{g.dispose();g=null;}
            texture.upload(((DataBufferInt)image.getRaster().getDataBuffer()).getData());
            dirty=false;
        }
        texture.show(ctx,w,height,closing);
    }
    void clip(int x,int y,int width,int height){g.setClip(x,y,width,Math.max(0,height));}
    void unclip(){g.setClip(null);}
    void rect(int x,int y,int w,int h,int radius,int rgb,int alpha){
        if(w<=0||h<=0||alpha<=0)return;
        g.setColor(new Color(rgb|(alpha<<24),true));g.fillRoundRect(x,y,w,h,radius*2,radius*2);
    }
    void text(String s,int x,int centerY,int rgb,boolean center){label(s,x,centerY,rgb,center,16.085);}
    void small(String s,int x,int centerY,int rgb,boolean center){label(s,x,centerY,rgb,center,13.8);}
    // Round glyph origins after projection, so strokes stay on physical pixels at any GUI scale.
    private void label(String s,int x,int cy,int rgb,boolean center,double px){
        var t=g.getTransform();
        int size=Math.max(6,(int)Math.round(px*density));
        Font face=FONT.deriveFont((float)size);
        if(face.canDisplayUpTo(s)!=-1){
            Font dialog=new Font(Font.DIALOG,Font.PLAIN,size);
            if(dialog.canDisplayUpTo(s)==-1)face=dialog;
        }
        int left=(int)Math.round(t.getTranslateX()+t.getScaleX()*x);
        int baseline=(int)Math.round(t.getTranslateY()+t.getScaleY()*cy+size*.37);
        g.setTransform(new java.awt.geom.AffineTransform());
        g.setFont(face);g.setColor(new Color(rgb));
        if(center)left-=g.getFontMetrics().stringWidth(s)/2;
        g.drawString(s,left,baseline);
        g.setTransform(t);
    }
    private final java.util.Map<String,BufferedImage> icons=new java.util.HashMap<>();
    void icon(String key,int x,int y,int size,int rgb){
        String name=switch(key){
            case "Combat" -> "swords";case "Inv" -> "user";case "Move" -> "movement";case "Render" -> "eye";
            case "Slimefun","Survival" -> "cube";case "Interaction" -> "exploit";case "Tasks" -> "setting";
            case "Chat" -> "edit";case "Mine" -> "search";case "Resource","Model" -> "bookmark_yes";
            case "bookmark_no","reset" -> key; default -> "question_mark";
        };
        int pixels=Math.max(1,(int)Math.round(size*density));
        var keyId=name+":"+pixels+":"+rgb;
        if(icons.size()>96)icons.clear();
        var cached=icons.computeIfAbsent(keyId,k->{
            var dst=new BufferedImage(pixels,pixels,BufferedImage.TYPE_INT_ARGB);
            var p=dst.createGraphics();
            try(var stream=Canvas.class.getResourceAsStream("/assets/slime_catppuccin_bridge/icons/"+name+".png")){
                var src=javax.imageio.ImageIO.read(java.util.Objects.requireNonNull(stream));
                p.drawImage(src.getScaledInstance(pixels,pixels,Image.SCALE_AREA_AVERAGING),0,0,null);
                p.setComposite(AlphaComposite.SrcIn);p.setColor(new Color(rgb));p.fillRect(0,0,pixels,pixels);
            }catch(java.io.IOException|RuntimeException ex){SlimeCompat.warn("icon "+name,ex);}
            finally{p.dispose();}
            return dst;
        });
        g.drawImage(cached,x,y,size,size,null);
    }
    void band(int x,int y,int w,int h,int r,int color,int alpha,boolean top,boolean bottom){
        if(h<=0||w<=0||alpha<=0)return;
        var a=new java.awt.geom.Path2D.Float();
        int r1=top?Math.min(r,h/2):0,r2=bottom?Math.min(r,h/2):0;
        a.moveTo(x+r1,y);a.lineTo(x+w-r1,y);a.quadTo(x+w,y,x+w,y+r1);
        a.lineTo(x+w,y+h-r2);a.quadTo(x+w,y+h,x+w-r2,y+h);
        a.lineTo(x+r2,y+h);a.quadTo(x,y+h,x,y+h-r2);
        a.lineTo(x,y+r1);a.quadTo(x,y,x+r1,y);a.closePath();
        g.setColor(new Color(color|(alpha<<24),true));g.fill(a);
    }
    void window(int x,int y,int w,int h,int header,boolean search){
        // Preserve the original 40% shadow and 62% fill. Pixels outside the window stay clear.
        rect(x-2,y-2,w+4,h+4,8,head,102);
        band(x,y,w,header,7,head,255,true,h==header);
        if(h<=header)return;
        int top=y+header;
        band(x,top,w,h-header,5,search?base:panel,158,false,true);
        if(!search){
            g.setPaint(new GradientPaint(0,top,new Color(base|(79<<24),true),0,top+12,new Color(base,true)));
            g.fillRect(x,top,w,Math.min(h-header,12));
        }
    }
    void indicator(int cx,int cy,double amount){
        rect(cx-6,cy-1,12,2,0,overlay,255);
        int h=(int)Math.round(amount*6);
        if(h>0)rect(cx-1,cy-h,2,h*2,0,overlay,255);
    }
    void card(int x,int y,int w,int h){
        rect(x-2,y-2,w+4,h+4,8,head,102);
        rect(x,y,w,h,6,panel,158);
    }
    void add(int x,int y,int w,int h,Item item,IntConsumer action){hits.add(new Hit(x,y,w,h,item,action));}
    boolean over(int x,int y,int w,int h){return mx>=x&&mx<x+w&&my>=y&&my<y+h;}
    void chevron(int cx,int cy,boolean sideways){
        var t=g.getTransform();var pen=g.getStroke();
        g.translate(cx,cy);
        if(sideways)g.rotate(-Math.PI/2);
        g.setColor(new Color(TEXT));
        g.setStroke(new BasicStroke(2f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[]{-6,0,6},new int[]{-3,3,-3},3);
        g.setTransform(t);g.setStroke(pen);
    }
    void check(String label,int x,int cy,boolean value,Runnable click){
        int w=29+(label.isEmpty()?0:6+(int)measure(label));
        boolean hot=over(x,cy-14,w,29);
        rect(x,cy-14,29,29,3,hot?overlay:value?mix(surface,accent,40):surface1,212);
        rect(x+2,cy-12,25,25,2,value?mix(surface,accent,40):surface,204);
        if(value)rect(x+3,cy-11,23,23,1,accent,255);
        if(!label.isEmpty())text(label,x+32,cy,TEXT,false);
        add(x,cy-14,w,29,null,k->{if(k==0)click.run();});
    }
    void button(String s,int x,int y,int w,int h,boolean current,Runnable click){
        boolean hot=over(x,y,w,h);
        rect(x,y,w,h,3,current?accent:hot?surface1:surface,current?(hot?94:65):255);
        text(s.length()==1?s:fit(s,w-10),x+w/2,y+h/2,current?highlight:TEXT,true);
        add(x,y,w,h,null,k->{if(k==0){UiAudio.click();click.run();}});
    }
    public void close(){
        if(texture!=null)texture.close();
        texture=null;image=null;hits.clear();scroll.clear();motion.reset();
    }
}
