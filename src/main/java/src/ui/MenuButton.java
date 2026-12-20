package src.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import static src.ui.Theme.*;

public class MenuButton extends JButton {
    private boolean current;
    public MenuButton(String text, Runnable action) {
        super(text);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addActionListener(e -> action.run());
        addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { repaint(); }
            public void focusLost(FocusEvent e) { repaint(); }
        });
        // Navigation belongs to the screen, including Space/Enter release.
        setInputMap(WHEN_FOCUSED,new InputMap());
    }
    void current(boolean value) { current=value; repaint(); }
    protected boolean selected() { return isEnabled() && (current || isFocusOwner()); }

    @Override protected void paintComponent(Graphics original) {
        Graphics2D g=(Graphics2D)original.create();
        quality(g);
        int w=getWidth(), h=getHeight(), cut=Math.min(15,h/4);
        boolean hot=selected(), hover=getModel().isRollover() && isEnabled();
        Polygon shape=new Polygon(new int[]{cut,w-2,w-cut-1,1},new int[]{2,2,h-2,h-2},4);
        g.setColor(!isEnabled() ? INK : getModel().isPressed() ? ORANGE : hot ? GOLD :
                hover ? new Color(0x294867) : PANEL);
        g.fill(shape);
        g.setColor(hot ? PAPER : hover ? BLUE : LINE);
        g.setStroke(new BasicStroke(hot || hover ? 3 : 1));
        g.draw(shape);
        int size=Math.max(14,Math.round(getFont().getSize2D()));
        while (size>14 && g.getFontMetrics(font(size)).stringWidth(getText()) > w-2*cut-14) size--;
        var metrics=g.getFontMetrics(font(size));
        center(g,getText(),w/2,(h+metrics.getAscent()-metrics.getDescent())/2,size,
                !isEnabled() ? new Color(0x8192AB) : hot || getModel().isPressed() ? INK : PAPER);
        g.dispose();
    }
}
