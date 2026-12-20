package src.main;

import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import src.app.GameClock;
import src.app.MatchConfig;
import src.app.ScreenRouter;
import src.ui.CountdownScreen;
import static org.junit.jupiter.api.Assertions.*;

class CountdownFocusTest {
    @Test void visibleCountdownReachesMatchWithoutFocusReturn() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var screens=new ScreenRouter();
            var count=new CountdownScreen(MatchConfig.DEFAULT,
                    ()->screens.showScreen(new GamePanel(),()->{}),()->{});
            screens.showScreen(count,()->{});
            screens.addNotify();
            try {
                assertTrue(count.isShowing());
                assertFalse(count.isFocusOwner());
                var clock=new GameClock();
                // No gained event after a loss. Advance three seconds in 50 ms pulses.
                for(long now=0;now<=3_000_000_000L;now+=50_000_000L) {
                    if(!DragonSmashBall.active(count,true,false)) break;
                    for(int n=clock.advance(now);n>0;n--) count.tick();
                }
                var game=assertInstanceOf(GamePanel.class,screens.getComponent(0));
                assertTrue(game.isShowing());
                game.focusLost();
                assertEquals(src.app.MatchSession.State.PAUSED,game.state());
            } finally {
                screens.removeNotify();
            }
        });
    }
}
