package mobilepause.ui;
import arc.Core;
import arc.graphics.Color;
import arc.scene.ui.Label;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Scl;
import mobilepause.Prefs;
import mobilepause.Screenshots;
import mindustry.Vars;
import mindustry.gen.Icon;
import mindustry.graphics.Pal;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable;
public class FolderSetting extends SettingsTable.Setting{
    public FolderSetting(){
        super(Prefs.folder);
        this.title = Core.bundle.get("mobilepause.folder.name");
    }
    @Override
    public void add(SettingsTable table){
        float width = Math.min(560f, Core.graphics.getWidth() / 1.2f / Scl.scl(1f));
        table.table(Styles.black6, card -> {
            card.margin(12f);
            card.left();
            Label name = new Label(title, Styles.outlineLabel);
            name.setColor(Pal.accent);
            card.add(name).left().row();
            Label desc = new Label(Core.bundle.get("mobilepause.folder.desc"));
            desc.setWrap(true);
            desc.setColor(Color.lightGray);
            card.add(desc).growX().left().padTop(2f).row();
            TextField field = card.field(Core.settings.getString(Prefs.folder, ""), value -> Core.settings.put(Prefs.folder, value.trim())).growX().height(48f).padTop(8f).get();
            field.setMessageText(Core.bundle.get("mobilepause.folder.hint"));
            card.row();
            card.table(buttons -> {
                buttons.left();
                buttons.button(Core.bundle.get("mobilepause.folder.apply"), Icon.ok, Styles.flatt, () -> {
                    Screenshots.apply();
                    Vars.ui.showInfoFade(Core.bundle.format("mobilepause.folder.applied", Screenshots.path()));
                }).size(170f, 44f).padRight(8f);
                buttons.button(Core.bundle.get("mobilepause.folder.reset"), Icon.refresh, Styles.flatt, () -> {
                    field.setText("");
                    Core.settings.put(Prefs.folder, "");
                    Screenshots.apply();
                    Vars.ui.showInfoFade(Core.bundle.format("mobilepause.folder.applied", Screenshots.path()));
                }).size(170f, 44f);
            }).left().padTop(8f).row();
            Label current = new Label("");
            current.setWrap(true);
            current.setColor(Pal.accent);
            current.setFontScale(0.85f);
            current.update(() -> current.setText(Core.bundle.format("mobilepause.folder.current", Screenshots.path())));
            card.add(current).growX().left().padTop(8f);
        }).width(width).left().padTop(8f).row();
    }
}
