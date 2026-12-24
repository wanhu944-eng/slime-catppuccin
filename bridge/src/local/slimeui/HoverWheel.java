package local.slimeui;

import meteordevelopment.meteorclient.gui.widgets.WWidget;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import meteordevelopment.meteorclient.gui.widgets.containers.WView;
import net.minecraft.class_156;
import net.minecraft.class_310;

/** Follow the real cursor on the current browser, never a per-frame animation or a button's replayed motion. */
final class HoverWheel {
    private static final long STEP_MS=28;
    private SlimeUI.Item hovered;
    private long lastTick=-1;
    private double lastX=Double.NaN,lastY=Double.NaN;
    private boolean held;

    void reset(){
        hovered=null;
        held=false;
    }
    void button(boolean down){held=down;}
    void moved(Browser browser,double x,double y){
        if(x==lastX && y==lastY)return;
        lastX=x;lastY=y;
        if(held||browser.locked||browser.taskAfterRender!=null||!UiAudio.wheelEnabled())return;
        var client=class_310.method_1551();
        if(client.field_1755!=browser||client.method_18506()!=null)return;
        int scale=client.method_22683().method_4495();
        step(hit(browser,x*scale,y*scale),class_156.method_658());
    }
    void step(SlimeUI.Item item,long now){
        if(item==hovered)return;
        hovered=item;
        // Drop sub-frame crossings instead of queuing a tail of clicks after the pointer stops.
        if(item==null||(lastTick>=0 && now-lastTick<STEP_MS))return;
        if(UiAudio.wheel())lastTick=now;
    }
    private static SlimeUI.Item hit(Browser browser,double x,double y){
        if(browser.page==Browser.Page.MODULES){
            for(int n=browser.panels.size()-1;n>=0;n--){
                var panel=browser.panels.get(n);
                if(panel.containsRows(x,y))return rowAt(panel.view,x,y);
            }
        }else if((browser.page==Browser.Page.FIND||browser.page==Browser.Page.STARS)&&browser.results!=null){
            for(WWidget p=browser.results.parent;p!=null;p=p.parent)
                if(p instanceof WView&&!p.isOver(x,y))return null;
            return rowAt(browser.results,x,y);
        }
        return null;
    }
    private static SlimeUI.Item rowAt(WContainer list,double x,double y){
        for(int i=0;i<list.cells.size();i++){
            var widget=list.cells.get(i).widget();
            if(!widget.isOver(x,y)||y>=widget.y+widget.height)continue;
            if(widget instanceof Row row)return row.item;
            if(widget instanceof Search.Hit result)return result.item;
        }
        return null;
    }
}
