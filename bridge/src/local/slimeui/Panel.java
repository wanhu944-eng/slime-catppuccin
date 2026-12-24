package local.slimeui;

import me.pindour.catppuccin.gui.themes.catppuccin.widgets.container.WCatppuccinWindow;
import net.minecraft.class_11909;
import static meteordevelopment.meteorclient.utils.Utils.*;
import static local.slimeui.SlimeUI.*;

// Slime owns its own panel positions. No Meteor category or window config is written.
final class Panel extends WCatppuccinWindow {
    final String group;
    final double defaultX,defaultY;
    final String key;
    Panel(String group,String title,double x,double y){
        super(null,title);
        this.group=group;
        defaultX=x;defaultY=y;
        key="window."+group+".";
        expanded=Boolean.parseBoolean(prefs.getProperty(key+"open","true"));
        animProgress=expanded?1:0;
    }
    boolean containsRows(double x,double y){
        return expanded&&!dragging&&isOver(x,y)&&view.isOver(x,y);
    }
    private double position(String axis,double size,double fallback){
        try {
            double fraction=Double.parseDouble(prefs.getProperty(key+axis,"NaN"));
            if(Double.isFinite(fraction))return fraction*size;
        }catch(NumberFormatException ignored){}
        return fallback;
    }
    @Override protected void onCalculateWidgetPositions(){
        if(!dragging){
            moved=false;
            x=Math.round(Math.clamp(position("x",getWindowWidth(),defaultX),0,Math.max(0,getWindowWidth()-width)));
            y=Math.round(Math.clamp(position("y",getWindowHeight(),defaultY),0,Math.max(0,getWindowHeight()-height)));
        }
        super.onCalculateWidgetPositions();
    }
    @Override public void setExpanded(boolean value){
        super.setExpanded(value);
        prefs.setProperty(key+"open",String.valueOf(value));
        save();
    }
    @Override public boolean mouseReleased(class_11909 click){
        boolean remember=dragging && dragged;
        boolean result=super.mouseReleased(click);
        if(remember){
            prefs.setProperty(key+"x",Double.toString(x/getWindowWidth()));
            prefs.setProperty(key+"y",Double.toString(y/getWindowHeight()));
            save();invalidate();
        }
        return result;
    }
}
