import org.junit.jupiter.api.Test;
import src.input.*;
import static java.awt.event.KeyEvent.*;
import static src.input.InputFrame.Button.*;
import static org.junit.jupiter.api.Assertions.*;

class InputRouterTest {
    final InputRouter input = new InputRouter();
    @Test void guardIsAlwaysAvailable() {
        for(int seat=1;seat<=2;seat++) {
            int key=KeyMap.guard(KeyMap.DEFAULT,seat);
            input.key(key,true);
            assertTrue(input.poll(seat).guard());
            assertFalse(input.poll(3-seat).guard());
            input.key(key,false);
            assertFalse(input.poll(seat).guard());
        }
    }
    @Test void tap() {
        input.key(VK_J,true);
        input.key(VK_J,false);
        assertTrue(input.poll(1).pressed().contains(PUNCH));
        assertEquals(InputFrame.EMPTY,input.poll(1));
    }
    @Test void repeatAndLaptop() {
        input.key(VK_7,true);
        input.key(VK_J,true);
        assertTrue(input.poll(1).pressed().contains(PUNCH));
        assertTrue(input.poll(2).pressed().contains(PUNCH));
        for (int i=0;i<30;i++) {
            input.key(VK_J,true);
            assertTrue(input.poll(1).pressed().isEmpty());
        }
        input.key(VK_NUMPAD5,true);
        assertTrue(input.poll(2).pressed().contains(BEAM));
    }
    @Test void cancelAndClear() {
        input.key(VK_A,true);
        input.key(VK_D,true);
        assertEquals(0,input.poll(1).axis());
        input.key(VK_W,true);
        input.key(VK_9,true);
        input.clear();
        assertEquals(InputFrame.EMPTY,input.poll(1));
        assertEquals(InputFrame.EMPTY,input.poll(2));
    }
    @Test void modifierRelease() {
        var panel = new javax.swing.JPanel();
        input.install(panel);
        input.key(VK_D,true);
        assertEquals(1,input.poll(1).axis());
        var key = javax.swing.KeyStroke.getKeyStroke(VK_D, SHIFT_DOWN_MASK | CTRL_DOWN_MASK, true);
        var binding = panel.getInputMap(javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW).get(key);
        assertNotNull(binding);
        panel.getActionMap().get(binding).actionPerformed(null);
        assertEquals(0,input.poll(1).axis());
    }

    @Test void routerEmitsSkill() {
        for(int code:new int[]{VK_U,VK_NUMPAD4,VK_6}) {
            input.key(code,true);
            int seat=code==VK_U?1:2;
            assertTrue(input.poll(seat).pressed().contains(SKILL));
            assertTrue(input.poll(seat).pressed().isEmpty());
            input.key(code,false);
        }
    }
}
