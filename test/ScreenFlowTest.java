import org.junit.jupiter.api.Test;
import src.app.*;
import src.ui.*;
import src.input.*;
import static java.awt.event.KeyEvent.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;

class ScreenFlowTest {
    @Test void independentSeats() {
        var s=new SelectionModel();
        s.pick(2,2);
        assertNull(s.first());
        assertNotNull(s.second());
        s.pick(1,2);
        assertSame(s.first(),s.second());
        s.clear(1);
        assertFalse(s.ready());
        assertNotNull(s.second());
    }
    @Test void laptopAndLock() {
        var s=new SelectionModel();
        int[] next={0};
        var view=new SelectScreen(s,KeyMap.DEFAULT,()->next[0]++,()->next[0]--);
        view.navigate(VK_J);
        assertFalse(s.ready());
        view.navigate(VK_7);
        assertTrue(s.ready());
        view.navigate(VK_8);
        assertFalse(s.ready());
        view.navigate(VK_LEFT);
        view.navigate(VK_LEFT);
        view.navigate(VK_7);
        view.navigate(VK_ENTER);
        assertEquals(1,next[0]);
        assertSame(s.first(),s.second());
    }
    @Test void countdownAndHeld() {
        int[] start={0};
        var count=new CountdownScreen(MatchConfig.DEFAULT,()->start[0]++,()->start[0]--);
        for(int n=3;n>0;n--) {
            assertEquals(n,count.number());
            assertEquals(0,start[0]);
            for(int i=0;i<60;i++) count.tick();
        }
        count.tick();
        assertEquals(1,start[0]);
        var input=new InputRouter();
        input.blockHeld(Set.of(VK_J));
        input.key(VK_J,true);
        assertEquals(InputFrame.EMPTY,input.poll(1));
        input.key(VK_J,false);
        input.key(VK_J,true);
        assertTrue(input.poll(1).pressed().contains(InputFrame.Button.PUNCH));
    }
}
