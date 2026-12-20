import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
class RoundTest {
    @Test void selectable() { assertNotNull(RuleSet.valueOf("ROUNDS")); }
    static final src.app.MatchConfig config=src.app.MatchConfig.DEFAULT.withRules(RuleSet.ROUNDS);
    private MatchSnapshot at(int tick,int first,int second) {
        var game=config.newMatch();
        game.tick=tick;
        game.p1.hp=first;
        game.p2.hp=second;
        return game.snapshot();
    }
    @Test void twoNilAndTwoOne() {
        for(boolean split:new boolean[]{false,true}) {
            var rounds=new RoundController();
            assertEquals(MatchEngine.Outcome.P1,rounds.resolve(at(56,10,0)));
            rounds.resolve(at(56,10,0));
            assertEquals("1 – 0",rounds.score());
            rounds.next();
            assertEquals(2,rounds.number());
            if(split) {
                rounds.resolve(at(3600,15,20));
                assertEquals("Hết giờ",rounds.reason());
                rounds.next();
                assertEquals(3,rounds.number());
            }
            rounds.resolve(at(3600,10,0));
            assertEquals("KO",rounds.reason());
            assertTrue(rounds.finished());
            assertEquals(split?"2 – 1":"2 – 0",rounds.score());
            assertThrows(IllegalStateException.class,rounds::next);
        }
    }
    @Test void drawReplay() {
        var r=new RoundController();
        for(int hp:new int[]{0,50}) {
            assertEquals(MatchEngine.Outcome.DRAW,r.resolve(at(3600,hp,hp)));
            assertEquals("0 – 0",r.score());
            r.next();
            assertEquals(1,r.number());
        }
        assertEquals(MatchEngine.Outcome.P2,r.resolve(at(40,0,30)));
    }
    @Test void lastTickPauseAndRestart() {
        var panel=new src.main.GamePanel(new src.audio.AudioBus(p->null),config,src.settings.Settings.DEFAULT,
            ()->{},()->{},()->{},()->{});
        var game=panel.engine();
        game.tick=3599;
        game.p1.y=game.p2.y=535;
        game.p1.x=300;
        game.p2.x=360;
        game.p1.action=src.entity.Action.Punch;
        game.p1.age=7;
        panel.showPause();
        for(int i=0;i<90;i++) panel.update();
        assertEquals(3599,game.tick);
        panel.resume();
        panel.update();
        assertEquals(95,game.p2.hp);
        assertEquals("1 – 0",panel.rounds().score());
        ((src.ui.ResultOverlay)panel.getComponent(0)).navigate(java.awt.event.KeyEvent.VK_ENTER);
        assertEquals(0,panel.engine().tick);
        assertEquals(1000,panel.engine().p1.stamina);
        assertFalse(panel.engine().p1.guard.broken());
        assertEquals(100,panel.engine().p2.hp);
        assertEquals("1 – 0",panel.rounds().score());
        panel.engine().p2.hp=0;
        panel.update();
        assertTrue(panel.rounds().finished());
        panel.restartGame();
        assertEquals("0 – 0",panel.rounds().score());
        assertNull(new src.main.GamePanel().rounds());
    }

    @Test void effectsClearOnRoundEnd() {
        var panel=new src.main.GamePanel(new src.audio.AudioBus(p->null),config,src.settings.Settings.DEFAULT,
                ()->{},()->{},()->{},()->{});
        for(boolean last:new boolean[]{false,true}) {
            var m=panel.engine();
            assertTrue(m.p1.frame().effects().isEmpty());
            assertTrue(m.p2.frame().effects().isEmpty());
            assertFalse(m.beams[0].active);
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p1.add(new Effect(Effect.Kind.SUPER,100));
            m.p2.add(new Effect(Effect.Kind.PRIDE,100));
            m.p1.action=src.entity.Action.Kame;
            m.p1.age=23;
            m.tick=last?0:RoundController.LIMIT-2;
            panel.update();
            assertTrue(m.beams[0].active);
            if(last) {
                m.p2.hp=1;
                m.p1.age=26;
            }
            panel.update();
            assertEquals(last,panel.rounds().finished());
            assertFalse(m.beams[0].active);
            assertTrue(m.p1.frame().effects().isEmpty());
            assertTrue(m.p2.frame().effects().isEmpty());
            assertNotEquals(src.entity.Action.Kame,m.p1.action);
            if(!last) ((src.ui.ResultOverlay)panel.getComponent(0)).navigate(java.awt.event.KeyEvent.VK_ENTER);
        }
    }
}
