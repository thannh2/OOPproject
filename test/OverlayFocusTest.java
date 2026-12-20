package src.main;

import java.awt.Graphics2D;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import src.ui.MenuButton;
import src.ui.Scene;
import static org.junit.jupiter.api.Assertions.*;

class OverlayFocusTest {
    private static final class FocusProbe extends Scene {
        boolean requested;
        FocusProbe(Runnable resume) {
            super(resume);
            place(new MenuButton("Resume",resume) {
                @Override public boolean requestFocusInWindow() {
                    requested=true;
                    return true;
                }
            },0,0,100,50);
        }
        @Override protected void paintScene(Graphics2D g) {}
    }

    @Test void focusAfterAttachmentAndResume() throws Exception {
        var show=GamePanel.class.getDeclaredMethod("showOverlay",Scene.class);
        show.setAccessible(true);
        var root=new JPanel();
        SwingUtilities.invokeAndWait(()->{
            var game=new GamePanel();
            game.showPause();
            game.remove(0);
            var overlay=new FocusProbe(game::resume);
            try { show.invoke(game,overlay); }
            catch (ReflectiveOperationException e) { throw new AssertionError(e); }
            assertFalse(game.isShowing());
            root.add(game);
        });
        try {
            SwingUtilities.invokeAndWait(root::addNotify);
            SwingUtilities.invokeAndWait(()->{
                var game=(GamePanel)root.getComponent(0);
                var overlay=(FocusProbe)game.getComponent(0);
                assertTrue(overlay.isShowing());
                assertTrue(overlay.requested,"Missing focus request after attachment");
                ((JButton)overlay.getComponent(0)).doClick(0);
                long tick=game.engine().tick;
                game.update();
                assertTrue(game.engine().tick>tick);
            });
        } finally {
            SwingUtilities.invokeAndWait(root::removeNotify);
        }
    }
}
