package mobilepause.ui;
import arc.Core;
import arc.Events;
import arc.scene.Element;
import arc.scene.style.Drawable;
import arc.scene.ui.Image;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Table;
import mobilepause.Prefs;
import mobilepause.shot.TiledShot;
import mindustry.Vars;
import mindustry.core.GameState.State;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.gen.Icon;
import mindustry.input.MobileInput;
import mindustry.ui.Styles;
public class HudButtons{
    private static final float width = 155f, height = 48f, margin = 12f;
    private static Table stack;
    public static void init(){
        Vars.ui.hudGroup.fill(table -> {
            stack = table;
            table.visible(HudButtons::shown);
        });
        rebuild();
        Events.on(WorldLoadEvent.class, event -> rebuild());
    }
    public static void rebuild(){
        if(stack == null) return;
        stack.clear();
        stack.bottom().left();
        if(Core.settings.getBool(Prefs.screenshot, true)){
            stack.button(Core.bundle.get("mobilepause.screenshot"), Icon.image, Styles.clearTogglet, TiledShot::take).width(width).height(height).margin(margin).row();
        }
        if(Core.settings.getBool(Prefs.pause, true) && !Vars.net.client()){
            stack.button(Core.bundle.get("mobilepause.pause"), Icon.pause, Styles.clearTogglet, HudButtons::togglePause).width(width).height(height).margin(margin).checked(button -> Vars.state.isPaused()).disabled(button -> Vars.state.isCampaign() && Vars.state.afterGameOver).update(HudButtons::refresh).row();
        }
        stack.spacerY(HudButtons::offset).row();
    }
    private static MobileInput input(){
        return Vars.control.input instanceof MobileInput mobile ? mobile : null;
    }
    private static boolean shown(){
        MobileInput input = input();
        if(input == null || !Vars.state.isGame()) return false;
        return !input.hasSchematic() && !input.logicHideHud && !Vars.ui.consolefrag.shown() && !(Vars.state.isEditor() && Core.settings.getBool("editor-blocks-shown"));
    }
    private static float offset(){
        MobileInput input = input();
        if(input == null) return 0f;
        float value = height;
        if(input.commandMode) value += height;
        if(input.showCancel()) value += 50f;
        return value;
    }
    private static void togglePause(){
        if(Vars.net.client() || Vars.renderer.isCutscene()) return;
        if(Vars.state.isCampaign() && Vars.state.afterGameOver) return;
        if(Vars.state.rules.pauseDisabled){
            Vars.ui.showInfoToast(Core.bundle.get("mobilepause.pausedisabled"), 3f);
            return;
        }
        if(Vars.state.is(State.paused) || Vars.state.is(State.playing)){
            Vars.state.set(Vars.state.isPaused() ? State.playing : State.paused);
        }
    }
    private static void refresh(TextButton button){
        boolean paused = Vars.state.isPaused();
        if(button.userObject instanceof Boolean last && last == paused) return;
        button.userObject = paused;
        button.setText(Core.bundle.get(paused ? "mobilepause.resume" : "mobilepause.pause"));
        Drawable icon = paused ? Icon.play : Icon.pause;
        for(Element child : button.getChildren()){
            if(child instanceof Image image){
                image.setDrawable(icon);
            }
        }
    }
}
