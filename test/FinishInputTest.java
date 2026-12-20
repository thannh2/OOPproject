package src.main;

import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static java.awt.event.KeyEvent.*;

class FinishInputTest {
    @Test void repeatAcrossFocusMustNotSkipOrReplay() {
        var held=new DragonSmashBall.HeldKeys();
        var panel=new JPanel();
        var down=new KeyEvent(panel,KEY_PRESSED,0,0,VK_ENTER,'\n');
        var up=new KeyEvent(panel,KEY_RELEASED,0,0,VK_ENTER,'\n');
        assertFalse(held.repeat(down));
        held.focusLost(true);
        assertTrue(held.repeat(down));
        assertFalse(held.repeat(up));
        assertFalse(held.repeat(down));
        held.focusLost(false);
        assertFalse(held.repeat(down));
    }
}
