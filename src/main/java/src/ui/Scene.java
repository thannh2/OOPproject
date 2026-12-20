package src.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import static java.awt.event.KeyEvent.*;

public abstract class Scene extends JPanel {
    private final Map<Component,Rectangle> areas=new LinkedHashMap<>();
    private final ArrayList<MenuButton> choices=new ArrayList<>();
    private int current=-1;
    private final Set<Integer> armed=new HashSet<>();
    protected final Runnable back;

    protected Scene(Runnable back) {
        super(null);
        this.back=back;
        setBackground(Color.BLACK);
        setPreferredSize(new Dimension(1280,720));
        for (int key : new int[]{VK_UP,VK_DOWN,VK_RIGHT,VK_LEFT,VK_ENTER,VK_SPACE,VK_ESCAPE})
            bind(key);
    }

    protected final void bind(int key) {
        // A release from the previous scene must not navigate the new one.
        var press=KeyStroke.getKeyStroke(key,0,false);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(press,press);
        getActionMap().put(press,new AbstractAction() {
            public void actionPerformed(ActionEvent event) { armed.add(key); }
        });
        var stroke=KeyStroke.getKeyStroke(key,0,true);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(stroke,stroke);
        getActionMap().put(stroke,new AbstractAction() {
            public void actionPerformed(ActionEvent event) {
                if (armed.remove(key)) navigate(key);
            }
        });
    }

    public void navigate(int key) {
        switch (key) {
            case VK_ESCAPE -> back.run();
            case VK_ENTER,VK_SPACE -> { if (current>=0) choices.get(current).doClick(0); }
            case VK_UP,VK_LEFT -> move(-1);
            case VK_DOWN,VK_RIGHT -> move(1);
        }
    }

    private void move(int delta) {
        for (int n=1; n<=choices.size(); n++) {
            int i=Math.floorMod(current+n*delta,choices.size());
            if (choices.get(i).isEnabled()) { focus(choices.get(i)); return; }
        }
    }

    protected final MenuButton currentButton() { return choices.get(current); }

    public final void focus(MenuButton button) {
        if (current>=0) choices.get(current).current(false);
        current=choices.indexOf(button);
        button.current(true);
        if (!button.isFocusOwner() && isShowing()) button.requestFocusInWindow();
    }

    public final void initialFocus() {
        if (current>=0 && choices.get(current).isEnabled()) focus(choices.get(current));
        else move(1);
    }

    protected final MenuButton button(String label,int x,int y,int w,int h,Runnable action) {
        return place(new MenuButton(label,action),x,y,w,h);
    }

    protected final <T extends MenuButton> T place(T b,int x,int y,int w,int h) {
        add(b);
        areas.put(b,new Rectangle(x,y,w,h));
        choices.add(b);
        b.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent event) { focus(b); }
        });
        if (current<0 && b.isEnabled()) focus(b);
        return b;
    }

    @Override public void doLayout() {
        var vp=Viewport.fit(getWidth(),getHeight());
        areas.forEach((component,r) -> {
            component.setBounds(vp.bounds(r.x,r.y,r.width,r.height));
            component.setFont(Theme.font(Math.max(14,(int)Math.round(24*vp.scale()))));
        });
    }

    @Override protected final void paintComponent(Graphics original) {
        super.paintComponent(original);
        Graphics2D g=Viewport.fit(getWidth(),getHeight()).graphics(original);
        paintScene(g);
        g.dispose();
    }
    protected abstract void paintScene(Graphics2D g);
}
