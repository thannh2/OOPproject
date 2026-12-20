package src.audio;

import java.util.concurrent.*;
import java.util.function.Function;
import src.audio.AudioBus.Voice;

/** One worker owns loading and transitions. Only mute and volume need immediate access. */
final class MusicPlayer implements AutoCloseable {
    static final int FADE_MS=400;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(
            Thread.ofPlatform().daemon().name("dragon-music").factory());
    private final Function<String,Voice> loader;
    private String requested;
    private long generation;
    private Voice current, outgoing;
    private int level=100;
    private double mix=1;

    MusicPlayer(Function<String,Voice> loader) { this.loader=loader; }

    synchronized void play(String name) {
        if(level==0 || name.equals(requested) || worker.isShutdown()) return;
        requested=name;
        long ticket=++generation;
        worker.execute(()->transition(name,ticket));
    }

    private void transition(String name,long ticket) {
        synchronized(this) { if(ticket!=generation) return; }
        try {
            Voice next=loader.apply("/res/music/"+name+".wav");
            synchronized(this) {
                if(ticket!=generation) { release(next); return; }
                if(next==null) { stop(); return; }
                outgoing=current;
                current=next;
                mix=outgoing==null ? 1 : 0;
                volume(level);
                if(current==null) return;
                current.start(!name.equals("win") && !name.equals("loss"));
            }
            long start=System.nanoTime();
            while(true) {
                synchronized(this) {
                    if(outgoing==null) return;
                    mix=Math.min(1,(System.nanoTime()-start)/(FADE_MS*1_000_000.0));
                    if(ticket!=generation) mix=1;
                    volume(level);
                    if(mix==1) {
                        release(outgoing);
                        outgoing=null;
                        return;
                    }
                }
                Thread.sleep(16);
            }
        } catch(InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch(RuntimeException e) {
            synchronized(this) { if(ticket==generation) stop(); }
            System.err.println("Bỏ qua nhạc "+name+" "+e);
        }
    }

    synchronized void volume(int value) {
        level=value;
        if(value==0) { stop(); return; }
        try {
            if(current!=null) current.volume((int)Math.round(value*mix));
            if(outgoing!=null) outgoing.volume((int)Math.round(value*(1-mix)));
        } catch(RuntimeException e) {
            stop();
            System.err.println(e);
        }
    }

    private static void release(Voice voice) {
        if(voice==null) return;
        try { voice.stop(); } catch(RuntimeException e) { System.err.println(e); }
        try { voice.close(); } catch(RuntimeException e) { System.err.println(e); }
    }

    synchronized void stop() {
        generation++;
        requested=null;
        release(outgoing);
        release(current);
        current=outgoing=null;
    }

    public synchronized void close() {
        stop();
        worker.shutdownNow();
    }
}
