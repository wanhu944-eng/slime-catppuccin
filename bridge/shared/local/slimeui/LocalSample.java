package local.slimeui;
import me.matl114.hacks.modules.resources.DirectSoundInstance;
import net.minecraft.*;

/** Isolated from older Slime releases without a local sound provider. */
final class LocalSample {
    static void play(class_1144 sounds,class_2960 id,float gain){
        var sample=class_1111.field_40575.method_45115(id);
        var bus=class_1109.method_4757(class_3414.method_47908(sample),1f,gain).method_4774();
        AudioPlatform.send(sounds,new DirectSoundInstance(sample,bus,gain,1f,
            class_1113.method_43221(),false,0,class_1113.class_1114.field_5478,0,0,0,true,false,false,16));
    }
}
