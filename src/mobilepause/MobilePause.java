package mobilepause;
import arc.Events;
import arc.util.Log;
import mobilepause.ui.HudButtons;
import mobilepause.ui.PauseSettings;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.mod.Mod;
public class MobilePause extends Mod{
    public MobilePause(){
        Events.on(ClientLoadEvent.class, event -> {
            Screenshots.apply();
            HudButtons.init();
            PauseSettings.init();
        });
        Log.info("Mobile Pause loaded.");
    }
}
