package local.slimeui;

import me.pindour.catppuccin.api.text.RichText;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinWidget;
import me.pindour.catppuccin.utils.ColorUtils;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.*;
import meteordevelopment.meteorclient.gui.widgets.input.*;
import meteordevelopment.meteorclient.gui.widgets.pressable.*;
import meteordevelopment.meteorclient.utils.render.color.Color;
import static local.slimeui.SlimeTheme.*;

final class PalettePanel extends WVerticalList {
    record Preset(String name,int value){}
    static final Preset[] PALETTE={
        new Preset("锦葵紫",0xCBA6F7),new Preset("薰衣草",0xB4BEFE),new Preset("晴空蓝",0x89B4FA),
        new Preset("冰川蓝",0x74C7EC),new Preset("薄荷青",0x5EEAD4),new Preset("抹茶绿",0xA6E3A1),
        new Preset("奶油黄",0xF9E2AF),new Preset("蜜桃橙",0xFAB387),new Preset("珊瑚红",0xF38BA8),
        new Preset("樱花粉",0xF5C2E7)
    };
    final SlimeTheme style;
    final WSlider[] sliders=new WSlider[3];
    final WLabel[] amounts=new WLabel[3];
    final Swatch[] choices=new Swatch[PALETTE.length];
    WCheckbox enabled,tint;
    WTextBox input;
    WButton apply,reset;
    boolean invalid;
    int saveTicks;

    PalettePanel(SlimeTheme style){this.style=style;}
    @Override public void init(){
        spacing=theme.scale(6);
        var head=add(theme.horizontalList()).expandX().widget();
        enabled=head.add(theme.checkbox(style.enabled)).centerY().widget();
        enabled.tooltip="只改变 Slime 界面。关闭后跟随彗星，保留上次选择的颜色。";
        enabled.action=()->choose(enabled.checked,style.rgb,style.tint,true);
        var label=head.add(theme.label("独立主题色",true)).expandCellX().centerY().widget();
        label.tooltip=enabled.tooltip;
        label.action=()->{enabled.checked=!enabled.checked;enabled.action.run();};
        tint=head.add(theme.checkbox(style.tint)).centerY().widget();
        tint.tooltip="开启独立主题色后，面板和标题栏也会跟随所选颜色";
        tint.action=()->choose(style.enabled,style.rgb,tint.checked,true);
        var tintText=head.add(theme.label("面板同色")).centerY().padRight(theme.scale(14)).widget();
        tintText.tooltip=tint.tooltip;
        tintText.action=()->{tint.checked=!tint.checked;tint.action.run();};
        reset=head.add(theme.button("恢复默认")).centerY().widget();
        reset.tooltip="恢复跟随彗星，只重置配色";
        reset.action=()->{style.reset();invalid=false;sync();};

        var colors=add(theme.horizontalList()).expandX().padVertical(theme.scale(3)).widget();
        colors.spacing=theme.scale(4);
        for(int i=0;i<PALETTE.length;i++)choices[i]=colors.add(new Swatch(PALETTE[i])).expandX().widget();

        var custom=add(theme.horizontalList()).expandX().widget();
        custom.add(new Preview()).expandX().centerY();
        input=custom.add(theme.textBox(hex(style.rgb),"#RRGGBB")).minWidth(109).centerY().widget();
        input.tooltip="输入六位或三位十六进制颜色，回车应用。选色或调节滑条将开启独立主题色。";
        input.action=()->invalid=false;
        apply=custom.add(theme.button("应用")).centerY().widget();
        apply.action=this::submit;

        for(int i=0;i<3;i++){
            int channel=i;
            var line=add(theme.horizontalList()).expandX().widget();
            var name=line.add(theme.label(new String[]{"红","绿","蓝"}[i])).centerY().minWidth(24).widget();
            name.color(opaque(new int[]{0xF38BA8,0xA6E3A1,0x89B4FA}[i]));
            var slider=line.add(theme.slider(0,0,255)).centerY().expandX().widget();
            sliders[i]=slider;
            slider.action=()->{
                int shift=16-8*channel;
                int value=(int)Math.round(slider.get());
                choose(true,(style.rgb&~(255<<shift))|(value<<shift),style.tint,false);
            };
            slider.actionOnRelease=style::saveChanges;
            amounts[i]=line.add(theme.label("255")).minWidth(33).right().centerY().widget();
        }
        sync();
    }
    void submit(){
        int c=parse(input.get());
        if(c<0){invalid=true;return;}
        choose(true,c,style.tint,true);
        input.setFocused(false);
    }
    void choose(boolean on,int c,boolean panels,boolean commit){
        invalid=false;
        style.update(on,c,panels);
        if(commit)style.saveChanges();else saveTicks=6;
        sync();
    }
    void sync(){
        enabled.checked=style.enabled;tint.checked=style.tint;
        input.set(hex(style.rgb));
        for(int i=0;i<3;i++){
            int value=(style.rgb>>(16-i*8))&255;
            sliders[i].set(value);
            amounts[i].set(Integer.toString(value));
        }
    }
    void tick(){if(saveTicks>0 && --saveTicks==0)style.saveChanges();}

    final class Swatch extends WPressable implements CatppuccinWidget {
        final Preset preset;
        final Color color;
        Swatch(Preset p){
            preset=p;color=opaque(p.value);
            tooltip=p.name+"  "+hex(p.value);
        }
        @Override protected void onCalculateSize(){width=theme.scale(32);height=theme.scale(32);}
        @Override protected void onPressed(int button){
            if(button==0 && mouseOver)choose(true,preset.value,style.tint,true);
        }
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            boolean selected=style.enabled&&style.rgb==preset.value;
            double inset=theme.scale(3);
            if(selected||mouseOver){
                roundedRect().bounds(this).radius(radius()).color(selected?color:style.textSecondaryColor()).render();
                double edge=theme.scale(1.5);
                roundedRect().pos(x+edge,y+edge).size(width-2*edge,height-2*edge)
                    .radius(Math.max(1,radius()-edge)).color(style.crustColor()).render();
            }
            roundedRect().pos(x+inset,y+inset).size(width-2*inset,height-2*inset)
                .radius(smallRadius()).color(color).render();
            if(selected){
                double d=theme.scale(7);
                roundedRect().pos(x+(width-d)/2,y+(height-d)/2).size(d,d)
                    .radius(d/2).color(new Color(26,28,45,230)).render();
            }
        }
    }
    final class Preview extends WWidget implements CatppuccinWidget {
        @Override protected void onCalculateSize(){width=theme.scale(151);height=theme.textHeight()+theme.pad()*2;}
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            Color c=invalid?style.redColor():style.accentColor();
            roundedRect().bounds(this).color(ColorUtils.withAlpha(c,60)).radius(smallRadius()).render();
            double p=theme.pad();
            roundedRect().pos(x+p,y+p/2).size(theme.scale(4),height-p).color(c).radius(smallRadius()).render();
            String name="自定义";
            for(var preset:PALETTE)if(preset.value==style.rgb)name=preset.name;
            if(!style.enabled)name="跟随彗星";
            if(invalid)name="请输入有效色值";
            var title=RichText.of(name);
            renderer().text(title,x+(width-style.textWidth(title))/2,y+(height-theme.textHeight())/2,
                invalid?style.redColor():style.activeTextColor());
        }
    }
}
