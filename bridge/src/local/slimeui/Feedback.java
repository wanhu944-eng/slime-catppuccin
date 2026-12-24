package local.slimeui;
import java.util.*;
import meteordevelopment.meteorclient.gui.widgets.WWidget;

public final class Feedback {
    private static final Set<WWidget> handled=Collections.newSetFromMap(new WeakHashMap<>());
    // A module row, preview or selector already supplies its own feedback.
    static <T extends WWidget> T manual(T widget){handled.add(widget);return widget;}
    public static void pressed(WWidget widget,int button){
        if(!(widget.theme instanceof SlimeTheme)||button!=0||!widget.mouseOver||widget instanceof Row||handled.contains(widget))return;
        UiAudio.click();
    }
}
