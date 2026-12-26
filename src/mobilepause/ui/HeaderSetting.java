package mobilepause.ui;
import arc.Core;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import mindustry.Vars;
import mindustry.graphics.Pal;
import mindustry.mod.Mods.LoadedMod;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable;
public class HeaderSetting extends SettingsTable.Setting{
    public HeaderSetting(){
        super("mobilepause-header");
    }
    @Override
    public void add(SettingsTable table){
        float width = Math.min(560f, Core.graphics.getWidth() / 1.2f / Scl.scl(1f));
        LoadedMod mod = Vars.mods.getMod("mobile-pause");
        table.table(Styles.black6, card -> {
            card.margin(12f);
            card.left();
            Label intro = new Label(Core.bundle.get("mobilepause.header"));
            intro.setWrap(true);
            card.add(intro).growX().left().row();
            if(mod != null){
                Label version = new Label(Core.bundle.format("mobilepause.version", mod.meta.version));
                version.setColor(Pal.accent);
                card.add(version).left().padTop(6f);
            }
        }).width(width).left().padTop(4f).row();
    }
}
