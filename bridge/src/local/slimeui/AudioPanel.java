package local.slimeui;

import java.nio.file.Files;
import java.util.*;
import me.pindour.catppuccin.api.text.RichText;
import me.pindour.catppuccin.gui.themes.catppuccin.CatppuccinWidget;
import me.pindour.catppuccin.utils.ColorUtils;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.widgets.WLabel;
import meteordevelopment.meteorclient.gui.widgets.containers.*;
import meteordevelopment.meteorclient.gui.widgets.input.WSlider;
import meteordevelopment.meteorclient.gui.widgets.pressable.*;
import net.minecraft.class_11909;
import net.minecraft.class_156;
import static local.slimeui.UiAudio.*;
import static meteordevelopment.meteorclient.MeteorClient.mc;

/** Appearance and sound share a panel, but each has its own reset and persistence. */
final class AudioPanel extends WVerticalList {
    final Browser owner;
    final List<Tone> choices=UiAudio.tones();
    final Map<Switch,WCheckbox> switches=new EnumMap<>(Switch.class);
    final Map<Cue,Selector> pickers=new EnumMap<>(Cue.class);
    final Map<Cue,WButton> previews=new EnumMap<>(Cue.class);
    WSlider volume,wheelLevel;
    WButton wheelPreview;
    WLabel level,status;
    WButton reset,folder,reload;
    private int saveTicks;
    private String hint;

    AudioPanel(Browser owner){this.owner=owner;}
    @Override public void init(){
        spacing=theme.scale(7);
        var header=add(theme.horizontalList()).expandX().widget();
        option(header,Switch.MASTER);
        reset=header.add(theme.button("恢复默认")).centerY().right().widget();
        reset.tooltip="只重置提示音，保留主题色和布局";
        reset.action=()->{UiAudio.reset();owner.settingsPage(true);};

        var levels=add(theme.horizontalList()).expandX().widget();
        levels.add(theme.label("音量")).centerY().minWidth(48);
        volume=levels.add(theme.slider(UiAudio.volume(),0,100)).expandX().centerY().widget();
        level=levels.add(theme.label(UiAudio.volume()+"%")).minWidth(46).centerY().right().widget();
        volume.action=()->{
            UiAudio.volume((int)Math.round(volume.get()));
            saveTicks=6;
            level.set(UiAudio.volume()+"%");hint();
        };
        volume.actionOnRelease=()->{UiAudio.flush();preview(Cue.CLICK);};
        var channels=add(theme.horizontalList()).expandX().padVertical(2).widget();
        option(channels,Switch.CLICK);
        option(channels,Switch.MODULE);
        option(channels,Switch.KEY);
        var dial=add(theme.horizontalList()).expandX().widget();
        option(dial,Switch.WHEEL);
        wheelLevel=dial.add(theme.slider(UiAudio.wheelVolume(),0,100)).minWidth(115).expandX().centerY().widget();
        wheelLevel.tooltip="滑过拨轮音量，相对于上方总音量";
        var amount=dial.add(theme.label(UiAudio.wheelVolume()+"%")).minWidth(46).centerY().widget();
        wheelLevel.action=()->{
            UiAudio.wheelVolume((int)Math.round(wheelLevel.get()));
            amount.set(UiAudio.wheelVolume()+"%");
            saveTicks=6;hint();
        };
        wheelLevel.actionOnRelease=()->{UiAudio.flush();previewWheel();};
        wheelPreview=Feedback.manual(dial.add(theme.button("试听")).minWidth(61).centerY().widget());
        wheelPreview.action=this::previewWheel;
        add(theme.horizontalSeparator()).expandX();
        for(Cue cue:Cue.values()){
            var row=add(theme.horizontalList()).expandX().widget();
            row.add(theme.label(cue.label)).minWidth(91).centerY();
            var select=Feedback.manual(row.add(new Selector(cue)).expandX().centerY().widget());
            pickers.put(cue,select);
            WButton play=Feedback.manual(row.add(theme.button("试听")).minWidth(61).centerY().widget());
            play.tooltip="仅试听这一项，遵循音效总开关和音量";
            play.action=()->preview(cue);
            previews.put(cue,play);
        }
        add(theme.horizontalSeparator()).expandX();
        if(!UiAudio.hasFiles()){
            status=add(theme.label("")).centerX().widget();
            status.color(theme.textSecondaryColor());
            hint="此版本使用内置音效";hint();return;
        }
        var files=add(theme.horizontalList()).expandX().widget();
        folder=files.add(theme.button("打开音效目录")).expandX().widget();
        folder.tooltip="放入 Ogg Vorbis 短音效，文件名使用小写字母、数字、下划线或连字符。";
        folder.action=()->{
            try{class_156.method_668().method_60932(Files.createDirectories(UiAudio.folder()));}
            catch(Exception e){status.set("无法打开音效目录");}
        };
        reload=files.add(theme.button("重载资源")).expandX().widget();
        reload.tooltip="重新加载游戏资源并刷新本页，效果与 F3 + T 相同";
        reload.action=()->{
            UiAudio.flush();status.set("正在重载资源…");
            mc.method_1521().whenCompleteAsync((ok,err)->{
                if(mc.field_1755==owner && owner.audio==this){
                    if(err!=null)status.set("重载失败，请检查资源文件");
                    else owner.settingsPage(true);
                }
            },mc);
        };
        status=add(theme.label("")).centerX().widget();
        status.color(theme.textSecondaryColor());
        int n=choices.size()-PRESETS.size();
        hint=n==0?"添加 .ogg 文件后，点击重载资源":"已载入 "+n+" 个自定义音效";
        hint();
    }
    void tick(){if(saveTicks>0&&--saveTicks==0)UiAudio.flush();}
    private void hint(){
        if(status==null)return;
        if(!Switch.MASTER.on())status.set("操作音效已关闭");
        else if(UiAudio.volume()==0)status.set("音量为 0，已静音");
        else if(pickers.values().stream().anyMatch(p->p.index<0))status.set("找不到所选音效，暂用琉璃");
        else status.set(hint);
    }
    private void previewWheel(){
        hint();
        if(!audible())return;
        if(!Switch.WHEEL.on())status.set("请先开启滑过拨轮");
        else if(UiAudio.wheelVolume()==0)status.set("拨轮音量为 0");
        else if(!UiAudio.wheel())status.set("音效不可用，请重载资源");
    }
    private void preview(Cue cue){
        hint();
        if(audible()&&!UiAudio.play(cue))status.set("音效不可用，请重载资源");
    }
    private void option(WHorizontalList line,Switch setting){
        WCheckbox check=Feedback.manual(line.add(theme.checkbox(setting.on())).centerY().widget());
        switches.put(setting,check);
        var label=Feedback.manual(line.add(theme.label(setting.label,setting==Switch.MASTER)).expandCellX().centerY().widget());
        label.tooltip=check.tooltip=setting.tip;
        label.action=()->{check.checked=!check.checked;check.action.run();};
        check.action=()->{
            setting.set(check.checked);
            hint();
            if(check.checked){
                if(setting==Switch.WHEEL)previewWheel();
                else preview(setting==Switch.CLICK||setting==Switch.MASTER?Cue.CLICK:Cue.ON);
            }
        };
    }
    static final class Tab extends WPressable implements CatppuccinWidget {
        final Browser browser;
        final boolean sound;
        final RichText text;
        Tab(Browser browser,boolean sound){
            this.browser=browser;this.sound=sound;text=RichText.bold(sound?"提示音":"主题与界面");
        }
        @Override protected void onCalculateSize(){width=theme.scale(156);height=theme.textHeight()+theme.pad()*2;}
        @Override protected void onPressed(int button){
            if(button==0&&mouseOver&&sound!=browser.audioPage)browser.settingsPage(sound);
        }
        @Override protected void onRender(GuiRenderer r,double xMouse,double yMouse,double dt){
            var t=theme();
            boolean chosen=sound==browser.audioPage;
            var bg=chosen?t.accentColor():t.surface1Color();
            roundedRect().bounds(this).radius(smallRadius()).color(ColorUtils.withAlpha(bg,chosen?64:mouseOver?130:68)).render();
            renderer().text(text,x+(width-t.textWidth(text))/2,y+(height-theme.textHeight())/2,
                chosen?t.activeTextColor():t.textSecondaryColor());
        }
    }
    final class Selector extends WPressable implements CatppuccinWidget {
        final Cue cue;
        int index=-1;
        final RichText left=RichText.of("‹"),right=RichText.of("›");
        RichText name;
        boolean previous;
        Selector(Cue cue){
            this.cue=cue;
            for(int i=0;i<choices.size();i++)if(choices.get(i).id().equals(selected(cue)))index=i;
        }
        @Override public void init(){sync();}
        private void sync(){
            String label=index<0?"琉璃（替代）":choices.get(index).name();
            name=RichText.of(SlimeUI.fit(label,theme.scale(134)));
            tooltip=(index>=PRESETS.size()?label+".ogg\n":"")+"左右切换，自动试听";
        }
        @Override protected void onCalculateSize(){width=theme.scale(190);height=theme.textHeight()+theme.pad()*2;}
        @Override public boolean onMouseReleased(class_11909 click){
            previous=click.method_74245()==1||click.comp_4798()<x+width*.5;
            return super.onMouseReleased(click);
        }
        @Override protected void onPressed(int button){
            if(!mouseOver)return;
            index=Math.floorMod(Math.max(0,index)+(previous?-1:1),choices.size());
            UiAudio.select(cue,choices.get(index));
            sync();preview(cue);
        }
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            var t=theme();
            roundedRect().bounds(this).radius(smallRadius()).color(ColorUtils.withAlpha(t.surface0Color(),mouseOver?220:136)).render();
            double top=y+(height-theme.textHeight())/2,pad=theme.scale(10);
            renderer().text(name,x+(width-t.textWidth(name))/2,top,t.textColor());
            renderer().text(left,x+pad,top,t.accentColor());
            renderer().text(right,x+width-pad-t.textWidth(right),top,t.accentColor());
        }
    }
}
