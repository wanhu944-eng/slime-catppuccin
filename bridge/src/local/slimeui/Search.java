package local.slimeui;

// Slime-backed version of Pindour's Catppuccin search, GPLv3.
import me.pindour.catppuccin.api.render.Corners;
import me.pindour.catppuccin.api.text.*;
import me.pindour.catppuccin.gui.themes.catppuccin.*;
import me.pindour.catppuccin.gui.themes.catppuccin.widgets.input.*;
import me.pindour.catppuccin.gui.widgets.input.WSearch;
import me.pindour.catppuccin.utils.ColorUtils;
import meteordevelopment.meteorclient.gui.renderer.GuiRenderer;
import meteordevelopment.meteorclient.gui.widgets.containers.WContainer;
import net.minecraft.class_11909;
import static me.pindour.catppuccin.gui.themes.catppuccin.icons.CatppuccinBuiltinIcons.*;
import static local.slimeui.SlimeUI.*;

final class Search extends WCatppuccinSearch {
    final Browser owner;
    Search(Browser owner){this.owner=owner;}
    @Override public void init(){
        super.init();
        owner.field=textBox;
        owner.results=searchResults.add(theme.verticalList()).padHorizontal(theme.scale(8)).expandX().widget();
        owner.results.spacing=0;
        textBox.set(owner.query);
        textBox.setCursorMax();
        updateResults();
    }
    @Override public void updateResults(){
        if(owner.results==null)return;
        owner.query=textBox.get();owner.refresh();
    }
    @Override protected WSearchHeader createHeader(WSearch search){return new Header(search);}
    @Override protected WResultsContainer createResultsContainer(){return new Results();}
    static final class Header extends WSearchHeader implements CatppuccinWidget {
        Header(WSearch search){super(search);}
        @Override public void init(){
            var row=add(theme.horizontalList()).expandX().pad(theme.scale(12)).widget();
            row.add(theme().texture(SEARCH.texture(),theme.textHeight())).center();
            var box=(WCatppuccinTextBox)theme.textBox("","搜索模块或设置…");
            box.shouldRenderBackground(false);
            row.add(box).expandX();
            search.initTextBox(box);
            row.add(theme.label("Esc 关闭"));
        }
        @Override protected void onRender(GuiRenderer renderer,double mouseX,double mouseY,double delta){
            roundedRect().bounds(this).color(theme().crustColor()).radius(radius(),Corners.TOP).render();
        }
    }
    static final class Results extends WResultsContainer implements CatppuccinWidget {
        @Override public void init(){
            super.init();
            addDirect(theme.label("左键切换模块，右键打开设置").color(theme.textSecondaryColor())).pad(theme.pad()).centerX();
        }
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            roundedRect().bounds(this).color(ColorUtils.withAlpha(theme().baseColor(),theme().windowOpacity())).radius(radius(),Corners.BOTTOM).render();
        }
    }
    static final class Hit extends WSearchResult implements CatppuccinWidget {
        final Item item;
        final String query;
        final boolean setting;
        Hit(Item item,String query){
            super(null);
            this.item=item;this.query=query;
            setting=!compact(item.name()+" "+item.module().getName()+" "+item.group()+" "+tr("widget.click-gui.module-group-name."+item.group(),item.group())).contains(query);
        }
        @Override public void init(){
            var row=add(theme.horizontalList()).expandX().pad(6).widget();
            row.add(new Glyph(setting)).pad(theme.pad()).center();
            var info=row.add(theme.verticalList()).expandX().widget();
            info.add(theme.label(item.name())).expandX();
            String detail=setting?SlimeCompat.entries(item.module()).stream().filter(e->e.shouldShow() && compact(label(e)+" "+e.keyName()).contains(query))
                    .map(SlimeUI::label).findFirst().orElse(item.module().getName()):item.description();
            String trail=tr("widget.click-gui.module-group-name."+item.group(),item.group())+" / "+item.module().getName();
            if(!detail.isBlank())trail+="   ·   "+detail.replace('\n',' ');
            var desc=RichText.of(fit(trail,theme.scale(393))).scale(TextScale.SMALL.get());
            info.add(theme().label(desc).color(theme.textSecondaryColor()));
            tooltip=item.tip();
        }
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            if(mouseOver)background(getBackgroundColor(pressed,false),ColorUtils.withAlpha(theme().accentColor(),theme().backgroundOpacity()*0.5)).render();
        }
        @Override public boolean onMouseReleased(class_11909 click){
            if(pressed && mouseOver){
                item.press(click.method_74245());
            }
            pressed=false;
            return false;
        }
    }
    static final class Glyph extends WContainer implements CatppuccinWidget {
        final boolean setting;
        Glyph(boolean setting){this.setting=setting;}
        @Override public void init(){
            var c=setting?theme().blueColor():theme().greenColor();
            add(theme().texture((setting?SETTING:CUBE).texture(),theme.textHeight()).color(c)).pad(theme.pad()).center();
        }
        @Override protected void onRender(GuiRenderer r,double mx,double my,double delta){
            roundedRect().bounds(this).color(ColorUtils.withAlpha(setting?theme().blueColor():theme().greenColor(),60)).radius(smallRadius()).render();
        }
    }
}
