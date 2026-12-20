import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import src.render.FrameProbe;
import src.main.GamePanel;
import javax.swing.*;
import java.awt.image.BufferedImage;

class FrameProbeTest {
    @Test void boundedAndOptIn() {
        assertNull(new GamePanel().probe());
        var p=new FrameProbe();
        for(int i=0;i<FrameProbe.CAPACITY+1;i++) p.pulse(i,2);
        assertTrue(p.overflow());
        assertEquals(FrameProbe.CAPACITY,p.size());
        assertEquals(0,p.time(0));
        p.clear();
        assertEquals(0,p.size());
        assertFalse(p.overflow());
    }

    @Test void punchRequiresItsOwnUpdatedFullPaint() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            String old=System.getProperty("dragon.frameProbe");
            System.setProperty("dragon.frameProbe","true");
            var g=new BufferedImage(800,600,BufferedImage.TYPE_INT_RGB).createGraphics();
            try {
                var game=new GamePanel();
                game.setSize(800,600);
                game.doLayout();
                for(int i=0;i<40;i++) game.update();
                var p=game.probe();
                var key=KeyStroke.getKeyStroke("pressed J");
                game.getActionMap().get(game.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).get(key))
                    .actionPerformed(null);
                assertEquals(FrameProbe.Kind.INPUT,p.kind(0));
                game.paint(g);
                assertEquals(0,p.value(1));
                game.update();
                g.setClip(0,0,20,20);
                game.paint(g);
                assertEquals(2,p.size());
                g.setClip(0,0,800,600);
                game.paint(g);
                assertEquals(FrameProbe.Kind.PAINT,p.kind(2));
                assertTrue(p.value(2)>0);
                game.paint(g);
                assertEquals(0,p.value(3));
            } finally {
                g.dispose();
                if(old==null) System.clearProperty("dragon.frameProbe");
                else System.setProperty("dragon.frameProbe",old);
            }
        });
    }
}
