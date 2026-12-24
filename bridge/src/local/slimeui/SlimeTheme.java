package local.slimeui;

import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinGuiTheme;
import me.pindour.catppuccin.renderer.CatppuccinRenderer;
import me.pindour.catppuccin.renderer.text.RichTextRenderer;
import me.pindour.catppuccin.utils.ColorUtils;
import meteordevelopment.meteorclient.utils.render.color.Color;
import java.util.Locale;
import static local.slimeui.SlimeUI.prefs;

/** Private, unregistered theme used only by one Slime browser and its children. */
final class SlimeTheme extends CatppuccinGuiTheme {
    static final String ENABLED="theme.enabled", COLOR="theme.rgb", TINT="theme.tintPanels";
    final CatppuccinGuiTheme origin;
    boolean enabled,tint;
    int rgb;
    private boolean pending;
    private Color accent,activeText,base,mantle,crust,surface0,surface1,surface2,overlay0,overlay1,overlay2;

    SlimeTheme(CatppuccinGuiTheme parent){
        origin=parent;
        moduleAlignment.set(parent.moduleAlignment.get());
        windowShadow.set(parent.windowShadow.get());
        cornerRadius.set(parent.cornerRadius.get());
        smallCornerRadius.set(parent.smallCornerRadius.get());
        guiAnimation.set(parent.guiAnimation.get());
        guiAnimationDuration.set(parent.guiAnimationDuration.get());
        flavor.set(parent.flavor.get());
        int stored=parse(prefs.getProperty(COLOR,""));
        enabled=stored>=0 && Boolean.parseBoolean(prefs.getProperty(ENABLED,"false"));
        tint=Boolean.parseBoolean(prefs.getProperty(TINT,"true"));
        rgb=stored<0?pack(parent.accentColor()):stored;
        refreshColors();
    }
    static int pack(Color c){return (c.r<<16)|(c.g<<8)|c.b;}
    static Color opaque(int rgb){return new Color((rgb>>16)&255,(rgb>>8)&255,rgb&255,255);}
    static String hex(int v){return String.format(Locale.ROOT,"#%06X",v&0xffffff);}
    static int parse(String raw){
        String s=raw.strip();
        if(s.startsWith("#"))s=s.substring(1);
        if(!s.matches("[0-9a-fA-F]{3}|[0-9a-fA-F]{6}"))return -1;
        if(s.length()==3)s=""+s.charAt(0)+s.charAt(0)+s.charAt(1)+s.charAt(1)+s.charAt(2)+s.charAt(2);
        return Integer.parseInt(s,16);
    }
    void update(boolean use,int color,boolean tintPanels){
        color&=0xffffff;
        if(enabled==use && color==rgb && tint==tintPanels)return;
        enabled=use;rgb=color;tint=tintPanels;
        refreshColors();
        pending=true;
    }
    void saveChanges(){
        if(!pending)return;
        prefs.setProperty(ENABLED,Boolean.toString(enabled));
        prefs.setProperty(COLOR,hex(rgb));
        prefs.setProperty(TINT,Boolean.toString(tint));
        SlimeUI.save();
        pending=false;
    }
    void reset(){
        prefs.remove(ENABLED);prefs.remove(COLOR);prefs.remove(TINT);
        enabled=false;rgb=pack(origin.accentColor());tint=true;pending=false;
        refreshColors();SlimeUI.save();
    }
    private static double brightness(Color c){return (c.r*.2126+c.g*.7152+c.b*.0722)/255.0;}
    private void refreshColors(){
        if(!enabled)return;
        accent=opaque(rgb);
        // Keep the exact chosen RGB for indicators. Improve contrast of active
        // text for very dark accents on Mocha and pale accents on Latte.
        double gap=Math.abs(brightness(accent)-brightness(origin.mantleColor()));
        activeText=ColorUtils.interpolateColor(accent,origin.textColor(),Math.clamp(.77-gap, .20, .77));
        float[] hsv=java.awt.Color.RGBtoHSB(accent.r,accent.g,accent.b,null);
        base=shade(origin.baseColor(),hsv);mantle=shade(origin.mantleColor(),hsv);
        crust=shade(origin.crustColor(),hsv);
        surface0=shade(origin.surface0Color(),hsv);surface1=shade(origin.surface1Color(),hsv);
        surface2=shade(origin.surface2Color(),hsv);
        overlay0=shade(origin.overlay0Color(),hsv);overlay1=shade(origin.overlay1Color(),hsv);
        overlay2=shade(origin.overlay2Color(),hsv);
    }
    private static Color shade(Color source,float[] hsv){
        float value=Math.max(source.r,Math.max(source.g,source.b))/255f;
        float sat=Math.min(1f,hsv[1]*2.7f)*(.55f*(1-value)+.04f);
        int packed=java.awt.Color.HSBtoRGB(hsv[0],sat,value);
        return opaque(packed).a(source.a);
    }
    @Override public Color accentColor(){return enabled?accent:origin.accentColor();}
    @Override public Color activeTextColor(){return enabled?activeText:origin.activeTextColor();}
    @Override public Color textHighlightColor(){return enabled?accent:origin.textHighlightColor();}
    @Override public Color textColor(){return origin.textColor();}
    @Override public Color textSecondaryColor(){return origin.textSecondaryColor();}
    @Override public Color baseColor(){return enabled&&tint?base:origin.baseColor();}
    @Override public Color mantleColor(){return enabled&&tint?mantle:origin.mantleColor();}
    @Override public Color crustColor(){return enabled&&tint?crust:origin.crustColor();}
    @Override public Color surface0Color(){return enabled&&tint?surface0:origin.surface0Color();}
    @Override public Color surface1Color(){return enabled&&tint?surface1:origin.surface1Color();}
    @Override public Color surface2Color(){return enabled&&tint?surface2:origin.surface2Color();}
    @Override public Color overlay0Color(){return enabled&&tint?overlay0:origin.overlay0Color();}
    @Override public Color overlay1Color(){return enabled&&tint?overlay1:origin.overlay1Color();}
    @Override public Color overlay2Color(){return enabled&&tint?overlay2:origin.overlay2Color();}

    @Override public double windowOpacity(){return origin.windowOpacity();}
    @Override public double backgroundOpacity(){return origin.backgroundOpacity();}
    @Override public double scale(double v){return origin.scale(v);}
    @Override public double layoutFactor(){return origin.layoutFactor();}
    @Override public boolean categoryIcons(){return origin.categoryIcons();}
    @Override public boolean hideHUD(){return origin.hideHUD();}
    @Override public boolean useRichText(){return origin.useRichText();}
    @Override public RichTextRenderer richTextRenderer(){return origin.richTextRenderer();}
    @Override public void beforeRender(){
        // The shared font renderer retains the first theme it sees. Keep that
        // reference on Meteor's theme even if Slime is opened first.
        CatppuccinRenderer.get().setTheme(origin);
        super.beforeRender();
    }
}
