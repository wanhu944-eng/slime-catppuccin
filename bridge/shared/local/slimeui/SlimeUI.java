package local.slimeui;

import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.modules.HackModules;
import me.matl114.hacks.modules.task.ClickGui;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public final class SlimeUI {
    private static boolean bypass;
    private static final Path FILE=FabricLoader.getInstance().getConfigDir().resolve("slime-screenshot-ui.properties");
    static final Properties prefs=new Properties();
    static {
        if(Files.isRegularFile(FILE)) try(var in=Files.newInputStream(FILE)){prefs.load(in);}
        catch(IOException | IllegalArgumentException ex){System.err.println("[Slime UI] "+ex);}
    }
    static void save(){
        try{
            Files.createDirectories(FILE.getParent());
            var temp=FILE.resolveSibling(FILE.getFileName()+".tmp");
            try(var out=Files.newOutputStream(temp)){prefs.store(out,"Slime Catppuccin UI");}
            Files.move(temp,FILE,StandardCopyOption.REPLACE_EXISTING);
        }catch(IOException ex){System.err.println("[Slime UI] "+ex);}
    }
    static ClickGui gui(){return ClickGui.INSTANCE;}
    public static boolean open(){
        if(bypass||!SlimeCompat.bootstrap("legacy"))return false;
        try{return ClientView.open();}
        catch(LinkageError|RuntimeException error){SlimeCompat.warn("module browser",error);return false;}
    }
    public static boolean handleKey(){return ClientView.handleKey();}
    static void original(){
        bypass=true;
        try{gui().openClickGui();}finally{bypass=false;}
    }
    static void settings(Item item){
        try{ClientView.settings(item);}
        catch(LinkageError|RuntimeException error){
            SlimeCompat.warn("settings editor",error);
            gui().openConfigurateScreen(item.module());
        }
    }
    // Early Slime versions don't register a resource pack for local translations.
    // Some releases ship English aliases for the translated keys. Prefer the user's
    // own locale entries in those versions, without replacing Minecraft's resources.
    private static Map<String,String> localLang=Map.of();
    private static void readLabels(Reader in,Map<String,String> labels){
        for(var pair:com.google.gson.JsonParser.parseReader(in).getAsJsonObject().entrySet()){
            if(pair.getValue().isJsonPrimitive()&&pair.getValue().getAsJsonPrimitive().isString())
                labels.put(pair.getKey(),pair.getValue().getAsString());
        }
    }
    private static void language(){
        localLang=Map.of();
        var code=class_310.method_1551().method_1526().method_4669();
        if(!code.matches("[a-zA-Z0-9_-]+"))return;
        var map=new HashMap<String,String>();
        if(code.equals("zh_cn")){
            try(var bytes=SlimeUI.class.getResourceAsStream("/assets/slime_catppuccin_bridge/translations/zh_cn.json")){
                if(bytes!=null)readLabels(new InputStreamReader(bytes,java.nio.charset.StandardCharsets.UTF_8),map);
                map.putIfAbsent("widget.click-gui.module-name.Tasks.ConfigPreset","配置预设");
            }catch(IOException|RuntimeException ex){SlimeCompat.warn("Chinese labels",ex);}
        }
        var file=FabricLoader.getInstance().getGameDir().resolve("slimefunhelper/assets/slimefunhelper/lang/"+code+".json");
        if(Files.isRegularFile(file))try(var in=Files.newBufferedReader(file)){
            readLabels(in,map);
        }catch(IOException|RuntimeException ex){SlimeCompat.warn("local language",ex);}
        localLang=map;
    }
    static String tr(String key,String fallback){
        var local=localLang.get(key);
        if(local!=null&&!local.isBlank())return clean(local);
        return clean(class_2561.method_48321(key,fallback).getString());
    }
    private static final String[][] COLUMNS={
        {"Combat"},{"Inv","Slimefun"},{"Move"},{"Render"},{"Survival"},
        {"Interaction","Mine"},{"Tasks","Chat"},{"Extra","Resource","Model"}
    };
    static List<List<String>> columns(Map<String,List<Item>> groups){
        var layout=new ArrayList<List<String>>();
        var rest=new LinkedHashSet<>(groups.keySet());
        for(var column:COLUMNS){
            var ids=new ArrayList<String>();
            for(String id:column)if(rest.remove(id))ids.add(id);
            layout.add(ids);
        }
        for(var id:rest)layout.stream().min(Comparator.comparingInt(List::size)).orElseThrow().add(id);
        return layout;
    }
    static String clean(String s){return s.replaceAll("§[0-9a-fk-orA-FK-ORxX]","").strip();}
    static String fit(String input,double available){
        String s=input;
        if(ClientView.width(s)<=available)return s;
        int low=0,high=s.codePointCount(0,s.length());
        while(low<high){
            int mid=(low+high+1)/2;
            if(ClientView.width(s.substring(0,s.offsetByCodePoints(0,mid))+"…")<=available)low=mid;
            else high=mid-1;
        }
        return s.substring(0,s.offsetByCodePoints(0,low))+"…";
    }
    static String compact(String s){return s.toLowerCase(Locale.ROOT).replaceAll("[\\s_.-]+","");}
    static String label(SlimeCompat.Entry entry){
        var path=entry.path();
        return tr(entry.keyName(),path[path.length-1].replace('-',' '));
    }
    record Item(BaseModule module,String group,String name,String description,String index){
        boolean active(){return module.hasBindFlag() && module.getBindFlag().get();}
        void toggle(){
            boolean before=active();
            module.getBindFlag().toggle();
            boolean after=active();
            if(before!=after)UiAudio.toggle(after);
        }
        void press(int button){
            if(button==0 && module.hasBindFlag())toggle();
            else if(button==0||button==1){UiAudio.click();settings(this);}
        }
        String id(){return group+"."+module.getName();}
        boolean favorite(){return prefs.containsKey("favorite."+id());}
        void favorite(boolean yes){
            String k="favorite."+id();
            if(yes)prefs.setProperty(k,"true");else prefs.remove(k);
            save();
        }
        String tip(){
            String id=name.equals(module.getName())?name:name+"  ·  "+module.getName();
            return description.isBlank()?id:id+"\n"+description;
        }
    }
    static Map<String,List<Item>> registry(){
        language();
        var result=new LinkedHashMap<String,List<Item>>();
        for(var group:HackModules.getModuleGroups()){
            String g=group.getName();
            String category=tr("widget.click-gui.module-group-name."+g,g);
            var list=new ArrayList<Item>();
            for(var m:gui().getShowModuleList(group).toList()){
                var name=clean(gui().getModuleName(m).getString());
                var key="widget.click-gui.module-name."+g+"."+m.getName();
                if(name.equals(m.getName())||localLang.containsKey(key))name=tr(key,name);
                var desc=gui().getModuleDescriptionTooltips(m).stream().map(v->clean(v.getString()))
                    .filter(v->!v.isBlank() && !v.equals("暂无介绍")).collect(Collectors.joining("\n"));
                if(desc.isBlank())desc=tr(key+".tooltips","");
                StringBuilder search=new StringBuilder(name+" "+m.getName()+" "+g+" "+category);
                for(var e:SlimeCompat.entries(m))if(e.shouldShow())
                    search.append(" ").append(label(e)).append(" ").append(e.keyName());
                list.add(new Item(m,g,name,desc,compact(search.toString())));
            }
            if(!list.isEmpty())result.put(g,List.copyOf(list));
        }
        return result;
    }
}
