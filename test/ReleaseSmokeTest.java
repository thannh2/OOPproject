import org.junit.jupiter.api.Test;
import src.app.*;
import src.audio.AudioBus;
import src.combat.FighterDef;
import src.main.GamePanel;
import src.settings.Settings;

import javax.swing.*;
import java.io.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.jar.JarFile;
import static org.junit.jupiter.api.Assertions.*;

class ReleaseSmokeTest {
    @Test void allStagesAndSeatsResetWithoutNewVoices() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            int[] opened={0},closed={0};
            try (var audio=new AudioBus(path->{
                opened[0]++;
                return new AudioBus.Voice() {
                    public void start(boolean looping) {}
                    public void stop() {}
                    public void close() { closed[0]++; }
                };
            })) {
                int n=0;
                for(var a:FighterDef.values()) for(var b:FighterDef.values()) for(var stage:MatchConfig.StageId.values()) {
                    var config=new MatchConfig(a,b,stage,src.combat.RuleSet.CLASSIC);
                    var game=new GamePanel(audio,config,Settings.DEFAULT,()->{},()->{},()->{},()->{});
                    for(int i=0;i<100;i++) {
                        game.update();
                        game.showPause();
                        game.restartGame();
                        assertEquals(0,game.engine().tick);
                        assertEquals(config,game.config());
                        assertEquals(1,game.getComponentCount());
                    }
                    n++;
                }
                assertEquals(484,n);
                assertEquals(13,opened[0]);
            }
            assertEquals(opened[0],closed[0]);
        });
    }
}
