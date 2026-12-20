import org.junit.jupiter.api.Test;
import src.ui.Viewport;
import java.awt.*;
import static org.junit.jupiter.api.Assertions.*;

class ViewportTest {
    @Test void letterboxAndOutside() {
        var v=Viewport.fit(800,600);
        assertEquals(new Rectangle(0,75,800,450),v.bounds(0,0,1280,720));
        assertNull(v.logical(1,74));
        assertNull(v.logical(1,525));
        assertNull(Viewport.fit(2000,720).logical(12,42));
        assertEquals(1.5,Viewport.fit(1920,1080).scale());
    }
    @Test void roundTrip() {
        for(var v : new Viewport[]{Viewport.fit(800,600),Viewport.fit(1280,720),
                Viewport.fit(1920,1080),Viewport.fit(1221,752)}) {
            for(int x=0;x<1279;x+=17) for(int y=0;y<719;y+=13) {
                Rectangle r=v.bounds(x,y,1,1);
                Point pt=v.logical(r.x,r.y);
                assertNotNull(pt);
                assertTrue(Math.abs(pt.x-x)<=1 && Math.abs(pt.y-y)<=1);
            }
        }
    }
    @Test void buttonsStayInsideAndAcceptKeys() {
        int[] actions={0};
        var home=new src.ui.HomeScreen(()->actions[0]++,()->{},()->{},()->{});
        home.setSize(800,600);
        home.doLayout();
        assertSame(home,home.getComponentAt(100,40));
        for(var button : home.getComponents()) {
            assertTrue(new Rectangle(0,75,800,450).contains(button.getBounds()));
        }
        home.navigate(java.awt.event.KeyEvent.VK_ENTER);
        assertEquals(1,actions[0]);
    }
}
