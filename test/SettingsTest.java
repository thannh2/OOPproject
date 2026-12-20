import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import src.settings.*;
import src.input.*;
import src.app.*;
import src.ui.*;
import src.audio.AudioBus;
import static org.junit.jupiter.api.Assertions.*;
import static java.awt.event.KeyEvent.*;
import java.nio.file.*;
import java.util.*;

class SettingsTest {
    private final KeyMap punch=new KeyMap(1,InputFrame.Button.PUNCH);
    private final Settings custom=new Settings(800,30,30,50,false,true,
            Settings.preset(Settings.Preset.LAPTOP)).rebind(punch,VK_Q);

    @Test void remap() {
        var input=new InputRouter(custom.keys());
        input.key(VK_Q,true);
        assertTrue(input.poll(1).pressed().contains(InputFrame.Button.PUNCH));
        input.key(VK_J,true);
        assertTrue(input.poll(1).pressed().isEmpty());
        assertEquals("Q",new ControlsScreen(custom.keys(),()->{}).key(1,punch.button()));
        assertThrows(IllegalArgumentException.class,()->custom.rebind(punch,VK_7));
        assertThrows(IllegalArgumentException.class,()->custom.rebind(punch,VK_ESCAPE));
        assertTrue(Settings.preset(Settings.Preset.NUMPAD).containsKey(VK_NUMPAD1));
        assertFalse(custom.keys().containsKey(VK_NUMPAD1));
    }
    @Test void reloadAndCorrupt(@TempDir Path tmp) throws Exception {
        var store=new SettingsStore(tmp);
        assertEquals(Settings.DEFAULT,store.load().settings());
        store.save(custom);
        assertEquals(custom,new SettingsStore(tmp).load().settings());
        store.save(Settings.DEFAULT);
        assertEquals(Settings.DEFAULT,store.load().settings());
        Files.writeString(tmp.resolve("settings.properties"),"version=1\nwidth=oops");
        var loaded=store.load();
        assertFalse(loaded.warning().isBlank());
        assertEquals(Settings.DEFAULT,loaded.settings());
        assertThrows(java.io.IOException.class,()->new SettingsStore(tmp.resolve("settings.properties")).save(custom));
    }
    @Test void cancel() {
        boolean[] cancelled={false};
        var editor=new SettingsScreen(custom,s->fail(),()->cancelled[0]=true);
        editor.navigate(VK_DOWN);
        editor.navigate(VK_RIGHT);
        assertNotEquals(custom,editor.value());
        editor.navigate(VK_ESCAPE);
        assertTrue(cancelled[0]);
        assertEquals(800,custom.width());
    }
    @Test void renderRateDoesNotChangeMatch() {
        var a=MatchConfig.DEFAULT.newMatch();
        var b=MatchConfig.DEFAULT.newMatch();
        GameClock[] clocks={new GameClock(),new GameClock()};
        int[] draws={0,0};
        for(int ms=0;ms<=10_000;ms+=8) {
            for(int n=0;n<2;n++) {
                var m=n==0?a:b;
                int steps=clocks[n].advance(ms*1_000_000L);
                for(int j=0;j<steps;j++) m.step(new InputFrame(1,Set.of(),Set.of()),InputFrame.EMPTY);
                if(clocks[n].shouldPaint(ms*1_000_000L,n==0?30:60)) draws[n]++;
            }
        }
        assertEquals(600,a.tick);
        assertEquals(a.tick,b.tick);
        assertEquals(a.p1.frame(),b.p1.frame());
        assertEquals(a.p2.frame(),b.p2.frame());
        assertEquals(300,draws[0],2);
        assertEquals(600,draws[1],2);
    }

    @Test void levels() {
        class V implements AudioBus.Voice {
            int volume, plays;
            public void start(boolean loop) { plays++; }
            public void volume(int value) { volume=value; }
            public void stop() {}
            public void close() {}
        }
        var music=new V();
        var sfx=new V();
        var bus=new AudioBus(path->path.endsWith("/menu.wav")?music:path.endsWith("/s17.wav")?sfx:null);
        bus.levels(30,70);
        assertEquals(30,music.volume);
        assertEquals(70,sfx.volume);
        bus.levels(0,0);
        bus.setMusic("menu");
        bus.playEffect("s17");
        assertEquals(0,music.plays+sfx.plays);
        bus.close();
    }
    @Test void nonMultipleVolume() {
        var editor=new SettingsScreen(new Settings(1280,60,95,5,false,false,KeyMap.DEFAULT),s->{},()->{});
        for(int i=0;i<3;i++) editor.navigate(VK_DOWN);
        editor.navigate(VK_RIGHT);
        assertEquals(100,editor.value().music());
        editor.navigate(VK_DOWN);
        editor.navigate(VK_LEFT);
        assertEquals(0,editor.value().effects());
    }

    private Settings oldSave(Path tmp,int key) throws Exception {
        var store=new SettingsStore(tmp);
        store.save(custom.rebind(punch,VK_J));
        var file=tmp.resolve("settings.properties");
        var p=new Properties();
        try(var in=Files.newInputStream(file)) { p.load(in); }
        p.values().removeIf(v->v.toString().endsWith("/SKILL"));
        p.put("key."+key,p.remove("key."+VK_J));
        try(var out=Files.newOutputStream(file)) { p.store(out,null); }
        var loaded=store.load();
        assertEquals("",loaded.warning());
        assertEquals(800,loaded.settings().width());
        assertEquals(punch,loaded.settings().keys().get(key));
        return loaded.settings();
    }

    @Test void oldSaveGetsSkillKey(@TempDir Path tmp) throws Exception {
        var keys=oldSave(tmp,VK_H).keys();
        assertEquals(new KeyMap(1,InputFrame.Button.SKILL),keys.get(VK_U));
        assertEquals(new KeyMap(2,InputFrame.Button.SKILL),keys.get(VK_6));
    }

    @Test void oldDualPresetKeepsBothSkillKeys(@TempDir Path tmp) throws Exception {
        var store=new SettingsStore(tmp);
        store.save(Settings.DEFAULT);
        var file=tmp.resolve("settings.properties");
        var lines=Files.readAllLines(file);
        lines.removeIf(line->line.endsWith("/SKILL"));
        Files.write(file,lines);
        assertEquals(new SettingsStore.Loaded(Settings.DEFAULT,""),store.load());
    }

    @Test void skillKeyConflictPicksFreeLetter(@TempDir Path tmp) throws Exception {
        var keys=oldSave(tmp,VK_U).keys();
        assertEquals(new KeyMap(1,InputFrame.Button.SKILL),keys.get(VK_B));
    }
}
