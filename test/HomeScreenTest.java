package src.ui;

import java.awt.Rectangle;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HomeScreenTest {
    @Test void heroFloatsButAllSevenButtonsStayPut() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Runnable noop=()->{};
            var home=new HomeScreen(noop,noop,noop,noop,noop,noop,noop);
            home.setSize(1280,720);
            home.doLayout();
            assertEquals(7,home.getComponentCount());
            for(int t=0;t<=144;t++) {
                assertTrue(Math.abs(home.heroY()-56)<=11);
                if(t%36==0) assertEquals(new int[]{56,67,56,45,56}[t/36],home.heroY());
                for(int i=0;i<6;i++) assertEquals(new Rectangle(96,276+i*60,420,53),home.getComponent(i).getBounds());
                assertEquals(new Rectangle(760,578,436,58),home.getComponent(6).getBounds());
                home.tick();
            }
        });
    }
}
