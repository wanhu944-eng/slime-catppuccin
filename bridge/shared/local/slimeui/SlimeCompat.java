package local.slimeui;

import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.modules.task.ClickGui;
import me.matl114.managers.config.Ref;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import java.lang.reflect.*;
import java.util.*;

/** Only this class knows the shapes of Slime's moving configuration API.
 * The value, key, filtering and grouping still belong to Slime. */
final class SlimeCompat {
    private static final ClassLoader LOADER=SlimeCompat.class.getClassLoader();
    private static final Set<String> warned=new HashSet<>();
    private static boolean ready;
    private static Method group,showGroups,title,extras;
    static boolean bootstrap(String via){
        if(!ready){
            group=find(ClickGui.class,"collectConfigSubGroups",List.class);
            showGroups=find(ClickGui.class,"shouldUseConfigSubGroups",Map.class);
            title=find(ClickGui.class,"getConfigSubGroupTitle",String.class);
            extras=find(ClickGui.class,"getExtraSelections",ClickGui.ClickGuiMetaData.class);
            ready=true;
            String version=FabricLoader.getInstance().getModContainer("slimefunhelper").orElseThrow()
                .getMetadata().getVersion().getFriendlyString();
            String wrapper=present("me.matl114.hacks.api.WrapperConfigRef")?"top-level":"nested";
            System.out.println("[Slime UI] Slime "+version+" via "+via+" settings="+wrapper+
                " grouping="+(group!=null)+" extra-tabs="+(extras!=null));
        }
        return ready;
    }
    static boolean present(String name){return LOADER.getResource(name.replace('.','/')+".class")!=null;}
    static void warn(String feature,Throwable cause){
        if(warned.add(feature))System.err.println("[Slime UI] Fallback for "+feature+" ("+cause+")");
    }
    private static Method find(Class<?> type,String name,Class<?>... types){
        try{
            Method m=type.getDeclaredMethod(name,types);
            if(Modifier.isPublic(m.getModifiers())||m.trySetAccessible())return m;
        }catch(ReflectiveOperationException|RuntimeException|LinkageError ignored){}
        return null;
    }
    private static Object call(Method m,Object self,Object... args){
        if(m==null)return null;
        try{return m.invoke(self,args);}
        catch(ReflectiveOperationException|RuntimeException|LinkageError e){
            warn(m.getName(),e.getCause()==null?e:e.getCause());
            return null;
        }
    }
    private record Access(Method ref,Method key,Method path,Method show){}
    private static final ClassValue<Access> FIELDS=new ClassValue<>(){
        @Override protected Access computeValue(Class<?> cls){
            return new Access(find(cls,"ref"),find(cls,"keyName"),find(cls,"path"),find(cls,"shouldShow"));
        }
    };
    record Entry(Object source,Ref<?> ref,String keyName){
        String[] path(){
            var a=call(FIELDS.get(source.getClass()).path,source);
            return a instanceof String[] path&&path.length>0?path:new String[]{keyName};
        }
        boolean shouldShow(){return Boolean.TRUE.equals(call(FIELDS.get(source.getClass()).show,source));}
    }
    static List<Entry> entries(BaseModule module){
        var out=new ArrayList<Entry>();
        // Do not let javac emit a checkcast to either version of WrapperConfigRef.
        List<?> raw=module.getEditableConfig();
        for(Object e:raw){
            if(e==null)continue;
            Access a=FIELDS.get(e.getClass());
            if(call(a.ref,e) instanceof Ref<?> r && call(a.key,e) instanceof String key)
                out.add(new Entry(e,r,key));
        }
        return out;
    }
    static Map<String,List<Entry>> groups(List<Entry> rows){
        var gui=ClickGui.INSTANCE;
        var flat=Map.of("",rows);
        if(group==null||showGroups==null||title==null||!gui.enableConfigSubGroup.get())return flat;
        var byRef=new IdentityHashMap<Object,Entry>();
        List<Object> source=new ArrayList<>();
        for(Entry e:rows){source.add(e.source);byRef.put(e.source,e);}
        if(!(call(group,gui,source) instanceof Map<?,?> map)||map.size()<=1||
            !Boolean.TRUE.equals(call(showGroups,gui,map)))return flat;
        var result=new LinkedHashMap<String,List<Entry>>();
        for(var bucket:map.entrySet()){
            if(!(bucket.getValue() instanceof List<?> list))return flat;
            var items=new ArrayList<Entry>();
            for(var raw:list){
                var row=byRef.remove(raw);
                if(row==null)return flat;
                items.add(row);
            }
            result.put((String)bucket.getKey(),items);
        }
        return byRef.isEmpty()?result:flat;
    }
    static String title(String key){
        if(key==null||key.isBlank())return "常规设置";
        return call(title,ClickGui.INSTANCE,key) instanceof class_2561 t?SlimeUI.clean(t.getString()):key;
    }
    static Object extra(Object meta,String key){
        var result=call(extras,ClickGui.INSTANCE,meta);
        return result instanceof Map<?,?> map?map.get(key):null;
    }
    record Choice(String value,List<String> values,Constructor<?> create){
        Object with(String s){
            try{return create.newInstance(s,values);}
            catch(ReflectiveOperationException|RuntimeException e){warn("StringEnum",e);return null;}
        }
    }
    static Choice choice(Object value){
        if(value==null||!value.getClass().getName().equals("me.matl114.hacks.utils.config.StringEnum"))return null;
        Class<?> type=value.getClass();
        try{
            if(call(find(type,"value"),value) instanceof String text &&
                call(find(type,"values"),value) instanceof List<?> all && !all.isEmpty())
                return new Choice(text,all.stream().map(String.class::cast).toList(),type.getConstructor(String.class,List.class));
        }catch(ReflectiveOperationException|RuntimeException e){warn("StringEnum",e);}
        return null;
    }
}
