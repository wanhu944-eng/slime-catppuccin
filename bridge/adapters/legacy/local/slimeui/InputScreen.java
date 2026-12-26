package local.slimeui;

import net.minecraft.*;

/** Convert platform callbacks once. The browser owns all interaction state. */
abstract class InputScreen extends class_437 {
    InputScreen(class_2561 title){super(title);}
    abstract boolean pointerDown(double x,double y,int button);
    abstract boolean pointerUp(double x,double y,int button);
    abstract boolean pointerDrag(double x,double y,int button);
    abstract boolean keyDown(int key,int mods);
    abstract boolean keyUp(int key);
    abstract boolean input(String text,int mods);

    @Override public boolean method_25402(double x,double y,int button){return pointerDown(x,y,button);}
    @Override public boolean method_25406(double x,double y,int button){return pointerUp(x,y,button);}
    @Override public boolean method_25403(double x,double y,int button,double dx,double dy){return pointerDrag(x,y,button);}
    @Override public boolean method_25404(int key,int scan,int mods){
        return keyDown(key,mods)||super.method_25404(key,scan,mods);
    }
    @Override public boolean method_16803(int key,int scan,int mods){
        return keyUp(key)||super.method_16803(key,scan,mods);
    }
    @Override public boolean method_25400(char c,int mods){
        String text=Character.isISOControl(c)?"":String.valueOf(c);
        return input(text,mods)||super.method_25400(c,mods);
    }
}
