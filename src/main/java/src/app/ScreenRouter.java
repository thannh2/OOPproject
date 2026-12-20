package src.app;

import java.awt.CardLayout;
import javax.swing.*;

public final class ScreenRouter extends JPanel {
    private Runnable leave = () -> {};
    public ScreenRouter() { super(new CardLayout()); }
    public void showScreen(JPanel next, Runnable cleanup) {
        leave.run();
        removeAll();
        add(next, "current");
        leave = cleanup;
        revalidate();
        repaint();
    }
}
