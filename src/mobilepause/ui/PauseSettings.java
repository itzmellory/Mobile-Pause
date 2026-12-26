package mobilepause.ui;
import arc.Core;
import arc.scene.style.Drawable;
import arc.scene.style.TextureRegionDrawable;
import mobilepause.Prefs;
import mindustry.Vars;
public class PauseSettings{
    public static void init(){
        Drawable icon = new TextureRegionDrawable(Core.atlas.find("mobile-pause-settings"));
        Vars.ui.settings.addCategory("@mobilepause.settings", icon, table -> {
            table.pref(new HeaderSetting());
            table.pref(new ToggleSetting(Prefs.pause, "mobilepause.pause.name", "mobilepause.pause.desc", value -> HudButtons.rebuild()));
            table.pref(new ToggleSetting(Prefs.screenshot, "mobilepause.screenshot.name", "mobilepause.screenshot.desc", value -> HudButtons.rebuild()));
            table.pref(new ToggleSetting(Prefs.tiled, "mobilepause.tiled.name", "mobilepause.tiled.desc", value -> {}));
            table.pref(new FolderSetting());
        });
    }
}
