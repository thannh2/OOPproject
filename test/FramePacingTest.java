import org.junit.jupiter.api.Test;
import src.app.GameClock;
import src.input.InputFrame.Button;
import src.input.InputRouter;
import src.ui.PauseButton;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class FramePacingTest {
    @Test void jitterAndFocusDoNotRepeatPunch() {
        for(int fps:new int[]{30,60}) {
            var clock=new GameClock();
            var input=new InputRouter();
            input.key(java.awt.event.KeyEvent.VK_J,true);
            int ticks=0, paints=0, punches=0;
            long now=0;
            for(int i=0;i<=400;i++) {
                int steps=clock.advance(now);
                ticks+=steps;
                for(int j=0;j<steps;j++)
                    if(input.poll(1).pressed().contains(Button.PUNCH)) punches++;
                if(clock.shouldPaint(now,fps)) paints++;
                int delay=clock.nextDelayMillis(now);
                assertTrue(delay>=1 && delay<=17);
                now+=(8+i%2)*1_000_000L;
            }
            assertEquals(204,ticks);
            assertEquals(fps*3.4,paints,1);
            assertEquals(1,punches);
            clock.reset();
            input.clear();
            assertEquals(0,clock.advance(now+2_000_000_000L));
            assertEquals(0,clock.droppedSteps());
            assertTrue(input.poll(1).pressed().isEmpty());
        }
    }

    @Test void deadlineFollowsSimulationEvenAtThirtyFps() {
        var c=new GameClock();
        c.advance(0);
        c.shouldPaint(0,30);
        assertTrue(c.nextDelayMillis(0)>c.nextDelayMillis(10_000_000));
        assertEquals(1,c.nextDelayMillis(20_000_000));
        int ticks=0;
        for(long now=0;now<=10_000_000_000L;) {
            ticks+=c.advance(now);
            c.shouldPaint(now,30);
            now+=c.nextDelayMillis(now)*1_000_000L;
        }
        assertEquals(600,ticks,1);
        assertEquals(0,c.droppedSteps());
    }

    @Test void pauseArtworkTracksHoverResizeAndDeviceScale() {
        var button=new PauseButton(()->{});
        button.setSize(138,54);
        var output=new BufferedImage(300,120,BufferedImage.TYPE_INT_ARGB);
        var g=output.createGraphics();
        try {
            button.paint(g);
            int normal=output.getRGB(30,18);
            assertEquals(src.ui.Theme.PANEL.getRGB(),normal);
            button.getModel().setRollover(true);
            button.paint(g);
            assertNotEquals(normal,output.getRGB(30,18));
            button.getModel().setRollover(false);
            g.scale(2,2);
            button.paint(g);
            assertEquals(normal,output.getRGB(220,75));
            button.setSize(100,44);
            button.getModel().setPressed(true);
            button.paint(g);
            assertEquals(src.ui.Theme.ORANGE.getRGB(),output.getRGB(45,30));
        } finally { g.dispose(); }
    }
}
