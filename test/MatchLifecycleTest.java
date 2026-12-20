import org.junit.jupiter.api.Test;
import src.main.GamePanel;
import src.app.GameClock;
import src.app.MatchSession.State;
import javax.swing.SwingUtilities;
import static org.junit.jupiter.api.Assertions.*;

class MatchLifecycleTest {
    @Test void pauseAndFreshRematch() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new GamePanel();
            for (int round=0; round<20; round++) {
                panel.engine().p1.ki = 100;
                panel.engine().shots[0].launch(250, 100, 1);
                panel.engine().shots[0].direction = 1;
                panel.engine().beams[1].active = true;
                panel.showPause();
                panel.showPause();
                assertEquals(2, panel.getComponentCount());
                for (int i=0; i<600; i++) panel.update();
                assertEquals(100, panel.engine().p1.y);
                assertEquals(100, panel.engine().p1.hp);
                assertEquals(100, panel.engine().p1.ki);
                assertEquals(250, panel.engine().shots[0].x);
                assertTrue(panel.engine().beams[1].active);
                panel.resume();
                panel.engine().p1.velY = 19;
                panel.engine().p1.stun = 9;
                panel.engine().p1.hp = 0;
                panel.update();
                assertEquals(State.RESULT, panel.state());
                var overlay = panel.getComponent(0);
                for (int i=0; i<150; i++) panel.update();
                assertSame(overlay, panel.getComponent(0));
                panel.restartGame();
                assertEquals(State.FIGHTING, panel.state());
                assertEquals(0, panel.engine().p1.ki);
                assertEquals(0, panel.engine().p1.velY);
                assertEquals(0, panel.engine().p1.stun);
                assertEquals(100, panel.engine().p1.hp);
                assertFalse(panel.engine().beams[1].active);
                assertFalse(panel.engine().shots[0].active);
            }
        });
    }

    @Test void fixedRateCappedNoCatchUp() {
        GameClock clock = new GameClock();
        int ticks = 0;
        for (int i=0; i<=1000; i++) ticks += clock.advance(i*1_000_000L);
        assertEquals(60, ticks);
        assertEquals(5, clock.advance(4_000_000_000L));
        clock.reset();
        assertEquals(0, clock.advance(30_000_000_000L));
        assertEquals(1, clock.advance(30_017_000_000L));
    }
}
