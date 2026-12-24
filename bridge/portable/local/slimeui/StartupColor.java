package local.slimeui;
import static local.slimeui.SlimeUI.prefs;

public final class StartupColor {
    static final int MAUVE=0xcba6f7;
    private StartupColor(){}
    public static int read(){
        if(Boolean.parseBoolean(prefs.getProperty("theme.enabled","false"))){
            String s=prefs.getProperty("theme.rgb","");
            if(s.matches("#?[0-9a-fA-F]{6}"))return Integer.parseInt(s.replace("#",""),16);
        }
        return MAUVE;
    }
}
