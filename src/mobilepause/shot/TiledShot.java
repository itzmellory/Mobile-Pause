package mobilepause.shot;
import arc.Core;
import arc.Events;
import arc.files.Fi;
import arc.util.Log;
import arc.util.ScreenUtils;
import arc.util.Time;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import mobilepause.Prefs;
import mindustry.Vars;
import mindustry.core.GameState.State;
import mindustry.game.EventType.Trigger;
import mindustry.graphics.Lod;
public class TiledShot{
    private static boolean hooked;
    private static Job job;
    public static void take(){
        if(job != null) return;
        long w = (long)Vars.world.width() * Vars.tilesize;
        long h = (long)Vars.world.height() * Vars.tilesize;
        long memory = w * h * 4 / 1024 / 1024;
        boolean fits = !Vars.checkScreenshotMemory || memory < (Vars.mobile ? 65 : 120);
        boolean gpu = Math.max(w, h) <= Vars.maxTextureSize;
        if((fits && gpu) || !Core.settings.getBool(Prefs.tiled, true)){
            Vars.renderer.takeMapScreenshot();
            return;
        }
        hook();
        job = new Job((int)w, (int)h);
        job.start();
    }
    private static void hook(){
        if(hooked) return;
        hooked = true;
        Events.run(Trigger.preDraw, () -> {
            if(job != null) job.aim();
        });
        Events.run(Trigger.postDraw, () -> {
            if(job != null) job.grab();
        });
        Events.run(Trigger.update, () -> {
            if(job != null && Vars.state.isMenu()) job.fail(new IllegalStateException("The game was closed during the screenshot"));
        });
    }
    private static class Job{
        private final int w, h, tileW, tileH, cols, rows, stride;
        private final Fi file;
        private final ExecutorService writer = Executors.newSingleThreadExecutor();
        private PngStream png;
        private Future<?> pending;
        private byte[] band;
        private int bandRows;
        private int col, row;
        private boolean wasPlaying, armed, done;
        private float camX, camY;
        Job(int w, int h){
            this.w = w;
            this.h = h;
            this.tileW = Math.max(256, Core.graphics.getBackBufferWidth());
            this.tileH = Math.max(256, Core.graphics.getBackBufferHeight());
            this.cols = (w + tileW - 1) / tileW;
            this.rows = (h + tileH - 1) / tileH;
            this.stride = 1 + w * 3;
            Vars.screenshotDirectory.mkdirs();
            this.file = Vars.screenshotDirectory.child("screenshot-" + Time.millis() + ".png");
        }
        void start(){
            try{
                camX = Core.camera.position.x;
                camY = Core.camera.position.y;
                png = new PngStream(file.write(false), w, h);
                nextBand();
                wasPlaying = !Vars.net.client() && Vars.state.is(State.playing);
                if(wasPlaying){
                    Vars.state.set(State.paused);
                }
                Lod.disable = true;
                Vars.renderer.drawWeather = false;
                Vars.ui.loadfrag.show(Core.bundle.get("mobilepause.shot.progress"));
                Vars.ui.loadfrag.showProgressBar();
                Vars.ui.loadfrag.setProgress(0f);
                armed = true;
            }catch(Throwable error){
                fail(error);
            }
        }
        private void nextBand(){
            bandRows = Math.min(tileH, h - row * tileH);
            band = new byte[bandRows * stride];
        }
        void aim(){
            if(!armed || done) return;
            int x0 = col * tileW;
            int y0 = row * tileH;
            Core.camera.width = tileW;
            Core.camera.height = tileH;
            Core.camera.position.x = Vars.tilesize / 2f + x0 + tileW / 2f;
            Core.camera.position.y = h + Vars.tilesize / 2f - y0 - tileH / 2f;
            Vars.renderer.drawWeather = false;
            Lod.disable = true;
        }
        void grab(){
            if(!armed || done) return;
            try{
                byte[] pixels = ScreenUtils.getFrameBufferPixels(0, 0, tileW, tileH, true);
                copy(pixels);
                col++;
                if(col == cols){
                    flushBand();
                    col = 0;
                    row++;
                    if(row < rows){
                        nextBand();
                    }
                }
                Vars.ui.loadfrag.setProgress((row * cols + col) / (float)(rows * cols));
                if(row >= rows){
                    armed = false;
                    finish();
                }
            }catch(Throwable error){
                fail(error);
            }
        }
        private void copy(byte[] pixels){
            int x0 = col * tileW;
            int tw = Math.min(tileW, w - x0);
            for(int r = 0; r < bandRows; r++){
                int source = r * tileW * 4;
                int target = r * stride + 1 + x0 * 3;
                for(int c = 0; c < tw; c++){
                    band[target++] = pixels[source];
                    band[target++] = pixels[source + 1];
                    band[target++] = pixels[source + 2];
                    source += 4;
                }
            }
        }
        private void flushBand() throws Exception{
            if(pending != null){
                pending.get();
            }
            byte[] data = band;
            int length = bandRows * stride;
            pending = writer.submit((Callable<Void>)() -> {
                png.write(data, length);
                return null;
            });
        }
        private void finish() throws Exception{
            done = true;
            if(pending != null){
                pending.get();
            }
            writer.submit(() -> {
                png.finish();
                return null;
            }).get();
            cleanup();
            Vars.ui.showInfoFade(Core.bundle.format("screenshot", file.toString()));
        }
        void fail(Throwable error){
            if(done) return;
            done = true;
            Log.err(error);
            if(png != null){
                png.abort();
            }
            cleanup();
            file.delete();
            Vars.ui.showException("@screenshot.error", error);
        }
        private void cleanup(){
            armed = false;
            job = null;
            writer.shutdown();
            Lod.disable = false;
            Vars.renderer.drawWeather = true;
            Core.camera.position.set(camX, camY);
            Vars.ui.loadfrag.hide();
            if(wasPlaying && Vars.state.is(State.paused)){
                Vars.state.set(State.playing);
            }
        }
    }
}
