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

    @Override public boolean method_25402(class_11909 e,boolean twice){
        return pointerDown(e.comp_4798(),e.comp_4799(),e.method_74245());
    }
    @Override public boolean method_25406(class_11909 e){
        return pointerUp(e.comp_4798(),e.comp_4799(),e.method_74245());
    }
    @Override public boolean method_25403(class_11909 e,double dx,double dy){
        return pointerDrag(e.comp_4798(),e.comp_4799(),e.method_74245());
    }
    @Override public boolean method_25404(class_11908 e){
        return keyDown(e.comp_4795(),e.comp_4797())||super.method_25404(e);
    }
    @Override public boolean method_16803(class_11908 e){
        return keyUp(e.comp_4795())||super.method_16803(e);
    }
    @Override public boolean method_25400(class_11905 e){
        String text=Character.isValidCodePoint(e.comp_4793())&&e.method_74227()?e.method_74226():"";
        return input(text,e.comp_4794())||super.method_25400(e);
    }
}
