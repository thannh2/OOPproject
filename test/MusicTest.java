package src.audio;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.*;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.MatchConfig;
import src.combat.MatchEngine.Outcome;

class MusicTest {
    @Test void pcmAndSeams() throws Exception {
        for(String id:List.of("home","select","map0","map1","map2","map3","survival","win","loss","night","city")) {
            try(var stream=AudioSystem.getAudioInputStream(getClass().getResource("/res/music/"+id+".wav"))) {
                var format=stream.getFormat();
                assertEquals(AudioFormat.Encoding.PCM_SIGNED,format.getEncoding());
                assertEquals(44100,format.getSampleRate());
                assertEquals(16,format.getSampleSizeInBits());
                assertEquals(1,format.getChannels());
                assertFalse(format.isBigEndian());
                var pcm=java.nio.ByteBuffer.wrap(stream.readAllBytes()).order(java.nio.ByteOrder.LITTLE_ENDIAN);
                assertEquals(stream.getFrameLength()*2,pcm.limit());
                assertTrue(Math.abs(pcm.getShort(0)-pcm.getShort(pcm.limit()-2))<200,id);
                if(id.equals("win") || id.equals("loss")) assertTrue(stream.getFrameLength()<=8*44100);
            }
        }
    }

    private final BlockingQueue<String> starts=new LinkedBlockingQueue<>();
    private final BlockingQueue<Long> stops=new LinkedBlockingQueue<>();
    private final AtomicInteger active=new AtomicInteger(), peak=new AtomicInteger();
    private volatile boolean intermediate,loadedOnEdt;
    private AudioBus.Voice load(String path) {
        if(!path.startsWith("/res/music/")) return null;
        loadedOnEdt|=SwingUtilities.isEventDispatchThread();
        return new AudioBus.Voice() {
            public void start(boolean loop) {
                peak.accumulateAndGet(active.incrementAndGet(),Math::max);
                starts.add(path+" "+loop);
            }
            public void volume(int level) { if(level>0 && level<60) intermediate=true; }
            public void stop() { active.decrementAndGet(); stops.add(System.nanoTime()); }
            public void close() {}
        };
    }

    private void expect(String id,boolean loop) throws Exception {
        assertEquals("/res/music/"+id+".wav "+loop,starts.poll(2,TimeUnit.SECONDS));
    }

    @Test void mutedDuringLoadNeverStartsStaleTrack() throws Exception {
        var loading=new CountDownLatch(1);
        var resume=new CountDownLatch(1);
        var closed=new CountDownLatch(1);
        try(var bus=new AudioBus(path->{
            if(!path.endsWith("/home.wav")) return null;
            loading.countDown();
            try { assertTrue(resume.await(2,TimeUnit.SECONDS)); }
            catch(InterruptedException e) { throw new AssertionError(e); }
            return new AudioBus.Voice() {
                public void start(boolean loop) { starts.add(path); }
                public void stop() {}
                public void close() { closed.countDown(); }
            };
        })) {
            bus.home();
            assertTrue(loading.await(2,TimeUnit.SECONDS));
            bus.setEnabled(false);
            resume.countDown();
            assertTrue(closed.await(2,TimeUnit.SECONDS));
            assertTrue(starts.isEmpty());
        }
    }

    @Test void routesFadeAndMute() throws Exception {
        try(var bus=new AudioBus(this::load)) {
            bus.levels(60,0);
            SwingUtilities.invokeAndWait(bus::home);
            expect("home",true);
            long start=System.nanoTime();
            bus.selection();
            expect("select",true);
            long elapsed=TimeUnit.NANOSECONDS.toMillis(stops.poll(2,TimeUnit.SECONDS)-start);
            assertTrue(elapsed>=MusicPlayer.FADE_MS-20 && elapsed<=MusicPlayer.FADE_MS+100,"ms "+elapsed);
            assertTrue(intermediate);
            assertEquals(1,active.get());
            for(var stage:MatchConfig.StageId.values()) {
                bus.match(MatchConfig.DEFAULT.withStage(stage));
                expect("map"+stage.ordinal(),true);
            }
            bus.match(MatchConfig.DEFAULT.withMode(MatchConfig.Mode.SURVIVAL));
            expect("survival",true);
            bus.result(Outcome.P1);
            expect("win",false);
            bus.result(Outcome.P2);
            expect("loss",false);
            assertEquals(2,peak.get());
            assertFalse(loadedOnEdt);
            bus.result(Outcome.DRAW);
            assertEquals(0,active.get());
            bus.home();
            expect("home",true);
            bus.levels(0,100);
            bus.selection();
            assertEquals(0,active.get());
            assertNull(starts.poll(100,TimeUnit.MILLISECONDS));
        }
    }
}
