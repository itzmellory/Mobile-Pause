package mobilepause.shot;
import arc.Core;
import arc.files.Fi;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.gl.FrameBuffer;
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
import mindustry.graphics.Lod;
public class TiledShot{
    private static boolean running;
    public static void take(){
        if(running) return;
        long w = (long)Vars.world.width() * Vars.tilesize;
        long h = (long)Vars.world.height() * Vars.tilesize;
        long memory = w * h * 4 / 1024 / 1024;
        boolean fits = !Vars.checkScreenshotMemory || memory < (Vars.mobile ? 65 : 120);
        boolean gpu = Math.max(w, h) <= Vars.maxTextureSize;
        if((fits && gpu) || !Core.settings.getBool(Prefs.tiled, true)){
            Vars.renderer.takeMapScreenshot();
            return;
        }
        new Job((int)w, (int)h).start();
    }
    private static class Job{
        private final int w, h, tile, cols, rows, stride;
        private final Fi file;
        private final ExecutorService writer = Executors.newSingleThreadExecutor();
        private PngStream png;
        private FrameBuffer buffer;
        private Future<?> pending;
        private byte[] band;
        private int bandRows;
        private int col, row;
        private boolean wasPlaying;
        Job(int w, int h){
            this.w = w;
            this.h = h;
            this.tile = Math.max(256, Math.min(Vars.mobile ? 1024 : 2048, Vars.maxTextureSize));
            this.cols = (w + tile - 1) / tile;
            this.rows = (h + tile - 1) / tile;
            this.stride = 1 + w * 3;
            Vars.screenshotDirectory.mkdirs();
            this.file = Vars.screenshotDirectory.child("screenshot-" + Time.millis() + ".png");
        }
        void start(){
            running = true;
            try{
                png = new PngStream(file.write(false), w, h);
                buffer = new FrameBuffer(tile, tile);
                nextBand();
                wasPlaying = !Vars.net.client() && Vars.state.is(State.playing);
                if(wasPlaying){
                    Vars.state.set(State.paused);
                }
                Vars.ui.loadfrag.show(Core.bundle.get("mobilepause.shot.progress"));
                Vars.ui.loadfrag.showProgressBar();
                Vars.ui.loadfrag.setProgress(0f);
                Core.app.post(this::step);
            }catch(Throwable error){
                fail(error);
            }
        }
        private void nextBand(){
            bandRows = Math.min(tile, h - row * tile);
            band = new byte[bandRows * stride];
        }
        private void step(){
            try{
                renderTile();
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
                    finish();
                }else{
                    Core.app.post(this::step);
                }
            }catch(Throwable error){
                fail(error);
            }
        }
        private void renderTile() throws Exception{
            int x0 = col * tile;
            int y0 = row * tile;
            int tw = Math.min(tile, w - x0);
            float vpW = Core.camera.width, vpH = Core.camera.height, px = Core.camera.position.x, py = Core.camera.position.y;
            byte[] pixels;
            try{
                Lod.disable = true;
                Vars.disableUI = true;
                Vars.renderer.drawWeather = false;
                Core.camera.width = tile;
                Core.camera.height = tile;
                Core.camera.position.x = Vars.tilesize / 2f + x0 + tile / 2f;
                Core.camera.position.y = h + Vars.tilesize / 2f - y0 - tile / 2f;
                buffer.begin(Color.clear);
                Vars.renderer.draw();
                Draw.flush();
                pixels = ScreenUtils.getFrameBufferPixels(0, 0, tile, tile, true);
                buffer.end();
            }finally{
                Vars.disableUI = false;
                Vars.renderer.drawWeather = true;
                Lod.disable = false;
                Core.camera.width = vpW;
                Core.camera.height = vpH;
                Core.camera.position.set(px, py);
            }
            for(int r = 0; r < bandRows; r++){
                int source = r * tile * 4;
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
        private void fail(Throwable error){
            Log.err(error);
            if(png != null){
                png.abort();
            }
            cleanup();
            file.delete();
            Vars.ui.showException("@screenshot.error", error);
        }
        private void cleanup(){
            running = false;
            writer.shutdown();
            if(buffer != null){
                buffer.dispose();
            }
            Vars.ui.loadfrag.hide();
            if(wasPlaying && Vars.state.is(State.paused)){
                Vars.state.set(State.playing);
            }
        }
    }
}
