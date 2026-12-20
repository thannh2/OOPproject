import org.junit.jupiter.api.Test;
import java.util.*;
import src.audio.AudioBus;
import static org.junit.jupiter.api.Assertions.*;

class AudioBusTest {
    static class Fake implements AudioBus.Voice {
        int starts, closed;
        boolean running;
        public void start(boolean loop) { starts++; running = true; }
        public void stop() { running = false; }
        public void close() { closed++; }
    }
    @Test void missing() {
        var silent = new AudioBus(path -> null);
        silent.playEffect("s17");
        silent.setMusic("menu");
        silent.close();
        var old = new Fake();
        var bus = new AudioBus(path -> path.endsWith("/s26.wav") ? old : null);
        bus.playEffect("s26");
        bus.playEffect("s17");
        assertEquals(1, old.starts);
        bus.close();
    }
    @Test void boundedAndClosed() {
        List<Fake> all = new ArrayList<>();
        var bus = new AudioBus(path -> {
            assertNotNull(getClass().getResource(path), path);
            var v = new Fake();
            all.add(v);
            return v;
        });
        for (int i=0;i<50;i++) {
            bus.setMusic(i%2==0 ? "menu" : "backmusic");
            assertEquals(1, all.stream().filter(v -> v.running).count());
        }
        for (String id : List.of("s17","s26","s27","kame","kiBlast","goku/punch","goku/kick","vegeta/punch","vegeta/kick"))
            bus.playEffect(id);
        assertEquals(9, all.stream().filter(v -> v.running).count());
        bus.setEnabled(false);
        assertTrue(all.stream().noneMatch(v -> v.running));
        bus.close();
        bus.close();
        assertEquals(13, all.size());
        assertTrue(all.stream().allMatch(v -> v.closed==1));
    }
}
