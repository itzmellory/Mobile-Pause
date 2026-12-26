package mobilepause.ui;
import arc.Core;
import arc.graphics.Color;
import arc.func.Boolc;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Scl;
import mindustry.ui.Elems;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable;
public class ToggleSetting extends SettingsTable.Setting{
    private final String key;
    private final String descKey;
    private final Boolc changed;
    public ToggleSetting(String key, String nameKey, String descKey, Boolc changed){
        super(key);
        this.key = key;
        this.descKey = descKey;
        this.changed = changed;
        this.title = Core.bundle.get(nameKey);
    }
    @Override
    public void add(SettingsTable table){
        float width = Math.min(560f, Core.graphics.getWidth() / 1.2f / Scl.scl(1f));
        table.table(Styles.black6, card -> {
            card.margin(10f);
            card.left();
            card.add(Elems.check(title, () -> Core.settings.getBool(key, true), value -> {
                Core.settings.put(key, value);
                changed.get(value);
            })).growX().height(48f).row();
            Label desc = new Label(Core.bundle.get(descKey));
            desc.setWrap(true);
            desc.setColor(Color.lightGray);
            card.add(desc).growX().left().padLeft(6f).padTop(2f);
        }).width(width).left().padTop(8f).row();
    }
}
