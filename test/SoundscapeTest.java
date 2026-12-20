import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.audio.AudioBus;
import src.app.MatchConfig.StageId;
import src.combat.*;
import src.entity.Action;

class SoundscapeTest {
    @Test void uniqueBackgroundAndVoicePerAction() {
        var loops=new HashSet<String>();
        var started=new ArrayList<String>();
        try(var bus=new AudioBus(path->new AudioBus.Voice() {
            public void start(boolean loop) {
                if(loop) loops.add(path); else started.add(path);
            }
            public void stop() { loops.remove(path); }
            public void close() { stop(); }
        })) {
            bus.loadIsland();
            bus.setMusic("backmusic");
            for(var stage:StageId.values()) {
                bus.ambience(stage);
                assertEquals(2,loops.size());
                String name=switch(stage) {
                    case MAP0 -> "night";
                    case MAP1 -> "city";
                    case MAP2 -> "ocean";
                    case MAP3 -> "island";
                };
                String folder=stage==StageId.MAP0 || stage==StageId.MAP1 ? "/res/music/" : "/res/modern/sound/";
                assertTrue(loops.contains(folder+name+".wav"));
            }
            bus.setMusic("menu");
            assertEquals(1,loops.size());
            for(var fighter:FighterDef.values()) for(var action:List.of(Action.Punch,Action.Kick,Action.Skill,Action.Kame))
                bus.shout(fighter,action);
            assertEquals(8,new HashSet<>(started).size());
            bus.setEnabled(false);
            bus.ambience(StageId.MAP0);
            assertTrue(loops.isEmpty());
            bus.shout(FighterDef.GOKU,Action.Punch);
            assertEquals(44,started.size());
            assertEquals(started.subList(0,4),started.subList(40,44));
            assertEquals(started.subList(0,4),started.subList(36,40));
            assertEquals(started.subList(0,4),started.subList(32,36));
            assertEquals(started.subList(0,4),started.subList(28,32));
            assertEquals(started.subList(0,4),started.subList(24,28));
            assertEquals(started.subList(0,4),started.subList(20,24));
            assertEquals(started.subList(0,4),started.subList(16,20));
            assertEquals(started.subList(0,4),started.subList(12,16));
            assertEquals(started.subList(0,4),started.subList(8,12));
        }
    }

    @Test void allSamplesDecodeWithHeadroom() throws Exception {
        for(var name:AudioBus.ISLAND) {
            var url=getClass().getResource("/res/modern/sound/"+name+".wav");
            assertNotNull(url,name);
            try(var stream=javax.sound.sampled.AudioSystem.getAudioInputStream(url)) {
                assertEquals(44100,stream.getFormat().getSampleRate());
                assertEquals(1,stream.getFormat().getChannels());
                assertEquals(16,stream.getFormat().getSampleSizeInBits());
                var data=java.nio.ByteBuffer.wrap(stream.readAllBytes()).order(java.nio.ByteOrder.LITTLE_ENDIAN);
                if(Set.of("island","ocean","wind","ruins").contains(name)) {
                    int seam=Math.abs(data.getShort(0)-data.getShort(data.limit()-2));
                    assertTrue(seam<200,name+" loop step "+seam);
                }
                int peak=0;
                while(data.hasRemaining()) peak=Math.max(peak,Math.abs((int)data.getShort()));
                assertTrue(peak>512 && peak<30000,name+" "+peak);
            }
        }
    }
}
