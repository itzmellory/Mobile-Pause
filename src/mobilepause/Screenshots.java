package mobilepause;
import arc.Core;
import arc.files.Fi;
import arc.util.Log;
import mindustry.Vars;
public class Screenshots{
    public static void apply(){
        String sub = Core.settings.getString(Prefs.folder, "").trim();
        try{
            Fi dir = resolve(sub);
            dir.mkdirs();
            Vars.screenshotDirectory = dir;
        }catch(Throwable error){
            Log.err("Mobile Pause: could not use the screenshot folder, the default one is used.", error);
            Vars.screenshotDirectory = Vars.dataDirectory.child("screenshots/");
        }
    }
    public static String path(){
        return Vars.screenshotDirectory == null ? "" : Vars.screenshotDirectory.absolutePath();
    }
    private static Fi resolve(String sub){
        if(sub.isEmpty()) return Vars.dataDirectory.child("screenshots/");
        if(sub.charAt(0) == '/' || sub.length() > 1 && sub.charAt(1) == ':') return Fi.get(sub);
        return Vars.dataDirectory.child(sub);
    }
}
