package local.slimeui;

import java.nio.file.Path;
import java.util.*;
import java.util.regex.Pattern;
import net.minecraft.*;
import static local.slimeui.SlimeUI.prefs;

/** Feedback is local to the Slime bridge. All sounds use Minecraft's UI bus. */
public final class UiAudio {
    private UiAudio(){}
    private static final String PREFIX="audio.";
    private static final String NS="slime_catppuccin_bridge";
    private static final Pattern FILE=Pattern.compile("[a-z0-9_-][a-z0-9._-]*\\.ogg");
    enum Cue {
        CLICK("click","按钮点击"), BIND("bind","绑定按键"), ON("on","模块开启"), OFF("off","模块关闭");
        final String id,label;
        Cue(String id,String label){this.id=id;this.label=label;}
        String key(){return PREFIX+"tone."+id;}
    }
    enum Switch {
        MASTER("enabled","操作音效","关闭后，所有 Slime 界面音效和试听都会静音"),
        CLICK("clicks","界面点击","按钮、选项和标签页"),
        WHEEL("wheel","滑过拨轮","移到另一项功能时响一格，适用于模块、搜索和收藏。音量相对于上方总音量。"),
        MODULE("modules","鼠标开关","用鼠标开关模块时，按实际状态播放开启或关闭音效"),
        KEY("keys","快捷键","绑定按键或用快捷键切换模块时播放");
        final String key,label,tip;
        Switch(String key,String label,String tip){this.key=PREFIX+key;this.label=label;this.tip=tip;}
        boolean on(){return Boolean.parseBoolean(prefs.getProperty(key,"true"));}
        void set(boolean value){prefs.setProperty(key,Boolean.toString(value));SlimeUI.save();}
    }
    record Tone(String id,String name){}
    static final List<Tone> PRESETS=List.of(new Tone("glass","琉璃"),new Tone("wood","木琴"),
        new Tone("water","水滴"),new Tone("synth","电子"));
    static final int DEFAULT_VOLUME=35;
    static final int DEFAULT_WHEEL=78;
    private static int volume=readVolume("volume",DEFAULT_VOLUME);
    private static int wheelVolume=readVolume("wheelVolume",DEFAULT_WHEEL);
    private static boolean dirty;
    private static boolean warned;
    private static int readVolume(String name,int fallback){
        try{return Math.clamp(Integer.parseInt(prefs.getProperty(PREFIX+name,Integer.toString(fallback))),0,100);}
        catch(NumberFormatException ignored){return fallback;}
    }
    static int wheelVolume(){return wheelVolume;}
    static void wheelVolume(int value){
        wheelVolume=Math.clamp(value,0,100);
        prefs.setProperty(PREFIX+"wheelVolume",Integer.toString(wheelVolume));
        dirty=true;
    }
    static int volume(){return volume;}
    static void volume(int value){
        volume=Math.clamp(value,0,100);
        prefs.setProperty(PREFIX+"volume",Integer.toString(volume));
        dirty=true;
    }
    static void flush(){if(dirty){SlimeUI.save();dirty=false;}}
    static String selected(Cue cue){return prefs.getProperty(cue.key(),PRESETS.getFirst().id());}
    static void select(Cue cue,Tone tone){
        prefs.setProperty(cue.key(),tone.id());
        SlimeUI.save();
    }
    static void reset(){
        prefs.stringPropertyNames().stream().filter(k->k.startsWith(PREFIX)).toList().forEach(prefs::remove);
        volume=DEFAULT_VOLUME;wheelVolume=DEFAULT_WHEEL;dirty=false;SlimeUI.save();
    }
    private static final boolean FILES=SlimeCompat.present("me.matl114.hacks.modules.resources.DirectSoundInstance");
    static boolean hasFiles(){return FILES;}
    static Path folder(){return class_310.method_1551().field_1697.toPath().resolve("slimefunhelper/assets/slimefunhelper/sounds/ui");}
    static List<Tone> tones(){
        List<Tone> tones=new ArrayList<>(PRESETS);
        if(!FILES)return tones;
        var resources=class_310.method_1551().method_1478();
        String path="slimefunhelper:sounds/ui/";
        resources.method_14488("sounds/ui",id->id.toString().startsWith(path)).keySet().stream()
            .map(id->id.toString().substring(path.length())).filter(name->FILE.matcher(name).matches())
            .sorted().forEach(name->tones.add(new Tone("file/"+name,name.substring(0,name.length()-4))));
        return tones;
    }
    static void click(){if(Switch.CLICK.on())play(Cue.CLICK);}
    static void bound(){if(Switch.KEY.on())play(Cue.BIND);}
    static void toggle(boolean enabled){if(Switch.MODULE.on())play(enabled?Cue.ON:Cue.OFF);}
    public static void hotkey(boolean enabled){if(Switch.KEY.on())play(enabled?Cue.ON:Cue.OFF);}
    static boolean audible(){return Switch.MASTER.on()&&volume>0;}
    static boolean wheelEnabled(){return audible()&&wheelVolume>0&&Switch.WHEEL.on();}
    static boolean wheel(){
        if(!wheelEnabled())return false;
        try{
            return event(class_310.method_1551().method_1483(),"ui.wheel",volume*wheelVolume*.0001f);
        }catch(RuntimeException e){return failed(e);}
    }
    private static boolean event(class_1144 sounds,String id,float gain){
        var event=class_2960.method_60655(NS,id);
        if(sounds==null||sounds.method_4869(event)==null)return false;
        AudioPlatform.send(sounds,class_1109.method_4757(class_3414.method_47908(event),1f,gain));
        return true;
    }
    private static boolean failed(RuntimeException e){
        if(!warned){warned=true;System.err.println("[Slime UI] Sound playback: "+e);}
        return false;
    }
    static boolean play(Cue cue){
        if(!audible())return false;
        try{
            var client=class_310.method_1551();
            if(client==null)return false;
            var sounds=client.method_1483();
            if(sounds==null)return false;
            String tone=selected(cue);
            float gain=volume*.01f;
            if(FILES&&tone.startsWith("file/")){
                String name=tone.substring(5);
                if(FILE.matcher(name).matches()){
                    var id=class_2960.method_60655("slimefunhelper","sounds/ui/"+name);
                    if(client.method_1478().method_14486(id).isPresent()){
                        try{LocalSample.play(sounds,id,gain);return true;}
                        catch(LinkageError e){SlimeCompat.warn("external audio",e);}
                    }
                }
            }
            String style=PRESETS.getFirst().id();
            for(Tone t:PRESETS)if(t.id.equals(tone)){style=t.id;break;}
            return event(sounds,"ui."+style+"_"+cue.id,gain);
        }catch(RuntimeException e){return failed(e);}
    }
}
