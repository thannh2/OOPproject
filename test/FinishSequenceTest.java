import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.*;
import src.audio.AudioBus;
import src.combat.*;
import src.main.GamePanel;
import src.render.*;
import src.settings.Settings;
import javax.swing.*;

class FinishSequenceTest {
    @Test void durationAndFocus() {
        var m=MatchConfig.DEFAULT.newMatch();
        m.p2.hp=0;
        for(boolean special:new boolean[]{false,true}) {
            var seq=new FinishSequence(special,false,500,500);
            seq.start(m.snapshot(),0);
            seq.pause(80_000_000);
            assertFalse(seq.finished(4_000_000_000L));
            seq.resume(1_080_000_000);
            long end=special?2_600_000_000L:1_650_000_000L;
            assertFalse(seq.finished(end-1));
            assertTrue(seq.finished(end));
        }
        assertFalse(FinishSequence.special(src.entity.Action.Kame,false));
        assertTrue(FinishSequence.special(src.entity.Action.Kame,true));
        assertFalse(FinishSequence.special(src.entity.Action.Punch,true));
    }

    private static void key(JComponent game,String stroke) {
        Object id=game.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(KeyStroke.getKeyStroke(stroke));
        if(id!=null) game.getActionMap().get(id).actionPerformed(null);
    }
    @Test void freezeSkipReplayAndNeutral() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var game=new GamePanel(new AudioBus(path->null),MatchConfig.DEFAULT.withRules(RuleSet.ROUNDS),
                    Settings.DEFAULT,()->{},()->{},()->{},()->{},new IslandMatch(2,false));
            var m=game.engine();
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p2.x=m.p1.x+65;
            m.p2.hp=5;
            key(game,"pressed ENTER");
            key(game,"pressed J");
            for(int i=0;i<8;i++) game.update();
            key(game,"released ENTER");
            assertEquals(MatchSession.State.FINISHING,game.state());
            var frozen=m.snapshot();
            for(int i=0;i<100;i++) game.update();
            assertEquals(frozen,m.snapshot());
            assertEquals("1 – 0",game.rounds().score());
            key(game,"pressed ENTER");
            game.update();
            assertEquals(MatchSession.State.RESULT,game.state());
            var overlay=(JComponent)game.getComponent(0);
            key(overlay,"released ENTER");
            assertEquals(MatchSession.State.RESULT,game.state());
            key(overlay,"pressed ENTER");
            key(overlay,"released ENTER");
            assertEquals(MatchSession.State.FIGHTING,game.state());
            assertEquals(2,game.rounds().number());
            m=game.engine();
            m.tick=3599;
            game.update();
            assertEquals(MatchSession.State.RESULT,game.state());
            assertEquals("Hết giờ",game.rounds().reason());
            game.restartGame();
            m=game.engine();
            assertEquals(100,m.p1.hp);
            assertEquals("0 – 0",game.rounds().score());
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p2.x=m.p1.x+65;
            m.p1.hp=m.p2.hp=5;
            m.tick=3592;
            key(game,"pressed J");
            key(game,"pressed 7");
            for(int i=0;i<8;i++) game.update();
            assertEquals(MatchSession.State.RESULT,game.state());
            assertEquals(MatchEngine.Outcome.DRAW,game.rounds().result());
            assertEquals("0 – 0",game.rounds().score());
        });
    }
}
