package local.slimeui;

import static local.slimeui.Canvas.*;
import static local.slimeui.SlimeUI.*;
import static local.slimeui.UiAudio.*;
import net.minecraft.class_156;
import net.minecraft.class_310;
import java.util.List;
import java.nio.file.Files;

/** The compact palette and sound controls share the same Slime preferences as 1.5.0. */
final class Appearance {
    static final int[] SWATCH={0xcba6f7,0xb4befe,0x89b4fa,0x74c7ec,0x5eead4,0xa6e3a1,0xf9e2af,0xfab387,0xf38ba8,0xf5c2e7};
    static final String[] NAMES={"锦葵紫","薰衣草","晴空蓝","冰川蓝","薄荷青","抹茶绿","奶油黄","蜜桃橙","珊瑚红","樱花粉"};
    final Browser b;
    final Canvas ui;
    private String info="";
    private boolean folded;
    private TextEntry input;
    boolean focused(){return input!=null&&b.entry==input;}
    Appearance(Browser b){this.b=b;ui=b.ui;}
    static int hex(String s){
        s=s.strip();
        if(!s.matches("#?([a-fA-F0-9]{6}|[a-fA-F0-9]{3})"))throw new IllegalArgumentException();
        s=s.replace("#","");
        if(s.length()==3)s=s.replaceAll("(.)","$1$1");
        return Integer.parseInt(s,16);
    }
    void draw(){
        int height=b.audio?508:486,y=(ui.h-height+1)/2;
        ui.window(734,y,452,folded?45:height,45,false);
        ui.text("界面",747,y+23,TEXT,false);
        ui.indicator(1167,y+23,folded?1:0);
        ui.add(734,y,452,45,null,k->{if(k==0||k==1){folded=!folded;UiAudio.click();}});
        if(folded)return;
        for(int i=0;i<2;i++){
            int x=750+i*213;
            boolean audio=i==1,active=b.audio==audio;
            ui.rect(x,y+60,209,32,3,active?ui.accent:ui.surface1,active?64:ui.over(x,y+60,209,32)?130:68);
            ui.text(audio?"提示音":"主题与界面",x+104,y+76,active?ui.highlight:TEXT,true);
            ui.add(x,y+60,209,32,null,k->{if(k==0&&b.audio!=audio){b.audio=audio;info="";UiAudio.click();}});
        }
        if(b.audio)audio(y);else palette(y);
    }
    private void toggle(String key,boolean value){
        prefs.setProperty(key,String.valueOf(value));save();UiAudio.click();
    }
    private void module(String id){
        b.all.stream().filter(i->i.module().getName().equals(id)).findFirst().ifPresentOrElse(b::inspect,SlimeUI::original);
    }
    private void palette(int y){
        boolean custom=Boolean.parseBoolean(prefs.getProperty("theme.enabled","false"));
        boolean tint=Boolean.parseBoolean(prefs.getProperty("theme.tintPanels","true"));
        ui.check("独立主题色",750,y+122,custom,()->toggle("theme.enabled",!custom));
        ui.check("面板同色",976,y+122,tint,()->toggle("theme.tintPanels",!tint));
        ui.button("恢复默认",1093,y+106,79,32,false,()->{
            prefs.remove("theme.enabled");prefs.remove("theme.rgb");prefs.remove("theme.tintPanels");save();
        });
        String label=custom?"自定义":"默认紫色";
        for(int i=0;i<SWATCH.length;i++){
            int x=753+(int)Math.round(i*42.67),rgb=SWATCH[i];
            boolean selected=custom&&ui.accent==rgb;
            if(selected||ui.over(x-2,y+149,36,32))ui.rect(x-2,y+149,36,32,6,TEXT,selected?245:120);
            if(selected){label=NAMES[i];ui.rect(x-1,y+150,34,30,5,ui.head,255);}
            ui.rect(x,y+151,32,28,4,rgb,255);
            if(selected)ui.rect(x+12,y+161,8,8,4,ui.head,255);
            ui.add(x-2,y+149,36,32,null,k->{if(k==0)b.setColor(rgb);});
        }
        ui.rect(750,y+193,253,32,3,ui.accent,60);ui.rect(756,y+196,4,26,2,ui.accent,255);
        ui.text(label,876,y+209,ui.highlight,true);
        String value=String.format("#%06X",ui.accent);
        ui.rect(1006,y+193,117,32,3,focused()?input.invalid()?0xf38ba8:ui.accent:ui.surface1,220);
        ui.rect(1008,y+195,113,28,2,ui.base,255);
        if(focused()&&input.selected())ui.rect(1011,y+197,105,24,2,ui.accent,84);
        String shown=focused()?input.text+(input.selected()?"":"│"):value;
        ui.text(fit(shown,105),1012,y+209,focused()&&input.invalid()?0xf38ba8:SOFT,false);
        ui.add(1006,y+193,117,32,null,k->{
            if(k!=0||focused())return;
            UiAudio.click();
            b.entry=input=new TextEntry("主题色",value,s->{b.previewColor(hex(s));save();return true;});
        });
        ui.rect(1126,y+193,46,32,3,ui.over(1126,y+193,46,32)?ui.surface1:ui.surface,255);
        ui.text("应用",1149,y+209,TEXT,true);
        ui.add(1126,y+193,46,32,null,k->{if(k==0){if(focused())input.accept(b);else b.setColor(ui.accent);}});
        for(int i=0;i<3;i++){
            int shift=16-8*i,v=(ui.accent>>shift)&255,cy=y+242+(int)Math.round(i*25.25);
            ui.text(List.of("红","绿","蓝").get(i),750,cy,new int[]{0xf38ba8,0xa6e3a1,0x89b4fa}[i],false);
            b.slider(789,cy,335,v,255,n->b.previewColor((StartupColor.read()&~(255<<shift))|(n<<shift)),SlimeUI::save);
            ui.text(Integer.toString(v),1137,cy,SOFT,false);
        }
        ui.rect(743,y+318,436,2,0,ui.surface,235);
        ui.button("界面快捷键与原版选项",743,y+329,436,32,false,()->module("ClickGui"));
        ui.button("游戏内字体",743,y+368,436,32,false,()->module("Font"));
        ui.button("重置面板位置和展开状态",743,y+407,436,32,false,()->{b.layout.reset();b.offsets.clear();b.select(Browser.Page.MODULES);});
        ui.button("打开原版 Slime 界面",743,y+446,436,32,false,SlimeUI::original);
    }
    private void check(Switch setting,int x,int y){
        ui.check(setting.label,x,y,setting.on(),()->{
            setting.set(!setting.on());info="";
            if(setting.on()){if(setting==Switch.WHEEL)UiAudio.wheel();else UiAudio.click();}
        });
    }
    private void audio(int y){
        check(Switch.MASTER,750,y+122);
        ui.button("恢复默认",1093,y+106,79,32,false,()->{UiAudio.reset();info="";});
        ui.text("音量",750,y+156,TEXT,false);
        b.slider(811,y+155,301,volume(),100,UiAudio::volume,()->{flush();UiAudio.click();});
        ui.text(volume()+"%",1123,y+156,SOFT,false);
        check(Switch.CLICK,750,y+189);check(Switch.MODULE,897,y+189);check(Switch.KEY,1044,y+189);
        check(Switch.WHEEL,750,y+230);
        b.slider(900,y+230,142,wheelVolume(),100,UiAudio::wheelVolume,()->{flush();UiAudio.wheel();});
        ui.text(wheelVolume()+"%",1055,y+230,SOFT,false);
        preview(1107,y+214,()->{info=UiAudio.wheel()?"":"请检查拨轮开关和音量";});
        ui.rect(750,y+256,422,2,0,ui.surface,225);
        int row=y+266;
        for(Cue cue:Cue.values()){
            ui.text(cue.label,750,row+16,TEXT,false);
            var now=b.choices.stream().filter(t->t.id().equals(selected(cue))).findFirst().orElse(b.choices.getFirst());
            ui.rect(851,row,252,32,3,ui.surface,ui.over(851,row,252,32)?220:136);
            ui.text("‹",865,row+16,ui.highlight,true);ui.text("›",1090,row+16,ui.highlight,true);
            ui.text(fit(now.name(),204),977,row+16,TEXT,true);
            ui.add(851,row,252,32,null,k->{
                if(k!=0)return;
                int n=Math.floorMod(b.choices.indexOf(now)+(ui.mx<977?-1:1),b.choices.size());
                b.selectTone(cue,b.choices.get(n));
            });
            preview(1107,row,()->{info=UiAudio.play(cue)?"":"请检查提示音和音量";});
            row+=40;
        }
        ui.rect(750,y+428,422,2,0,ui.surface,225);
        if(hasFiles()){
            ui.button("打开音效目录",750,y+437,226,32,false,()->{
                try{class_156.method_668().method_60932(Files.createDirectories(UiAudio.folder()));}
                catch(Exception e){info="无法打开音效目录";}
            });
            ui.button("重载资源",979,y+437,193,32,false,()->{
                var mc=class_310.method_1551();flush();info="正在重载资源…";
                mc.method_1521().whenCompleteAsync((ok,err)->{
                    if(mc.field_1755!=b)return;
                    if(err!=null)info="重载失败，请检查音效文件";
                    else{b.choices=tones();info="";}
                    ui.dirty=true;
                },mc);
            });
        }
        int n=b.choices.size()-PRESETS.size();
        String hint=!hasFiles()?"此版本使用内置音效":n==0?"添加 .ogg 文件后，点击重载资源":"已载入 "+n+" 个自定义音效";
        if(!audible())hint="操作音效已静音";
        ui.text(info.isEmpty()?hint:info,960,y+(hasFiles()?487:455),SOFT,true);
    }
    private void preview(int x,int y,Runnable play){
        ui.rect(x,y,65,32,3,ui.over(x,y,65,32)?ui.surface1:ui.surface,255);
        ui.text("试听",x+32,y+16,TEXT,true);
        ui.add(x,y,65,32,null,k->{if(k==0)play.run();});
    }
}
