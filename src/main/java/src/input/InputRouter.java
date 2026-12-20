package src.input;

import java.util.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import static java.awt.event.InputEvent.*;
import src.input.InputFrame.Button;

public final class InputRouter {
    private final Map<Integer,KeyMap> bindings;
    private final int guard1,guard2;
    public InputRouter() { this(KeyMap.DEFAULT); }
    public InputRouter(Map<Integer,KeyMap> keys) {
        bindings=Map.copyOf(keys);
        guard1=KeyMap.guard(keys,1);
        guard2=KeyMap.guard(keys,2);
    }

    private final Set<Integer> blocked = new HashSet<>();
    public void blockHeld(Set<Integer> keys) { blocked.addAll(keys); }
    private final Set<Integer> down = new HashSet<>();
    private final Set<KeyMap> pending = new HashSet<>();

    public void key(int code, boolean pressed) {
        if (!pressed) blocked.remove(code);
        if (blocked.contains(code)) return;
        var binding = bindings.get(code);
        if (binding==null) {
            if (code==guard1 || code==guard2) {
                if (pressed) down.add(code); else down.remove(code);
            }
            return;
        }
        if (!pressed) down.remove(code);
        else if (down.add(code)) pending.add(binding);
    }

    public InputFrame poll(int seat) {
        var held = EnumSet.noneOf(Button.class);
        var pressed = EnumSet.noneOf(Button.class);
        for (int code : down) {
            var key = bindings.get(code);
            if (key!=null && key.seat() == seat) held.add(key.button());
        }
        for (var it = pending.iterator(); it.hasNext();) {
            var key = it.next();
            if (key.seat() == seat) {
                pressed.add(key.button());
                it.remove();
            }
        }
        int axis = (held.contains(Button.RIGHT) ? 1 : 0) - (held.contains(Button.LEFT) ? 1 : 0);
        return new InputFrame(axis, pressed, held,down.contains(seat==1?guard1:guard2));
    }

    public void clear() {
        blocked.clear();
        down.clear();
        pending.clear();
    }

    public void install(JComponent panel) {
        var codes=new HashSet<>(bindings.keySet());
        codes.add(guard1);
        codes.add(guard2);
        for (int code : codes) {
            for (boolean release : new boolean[]{true,false}) {
                var key = KeyStroke.getKeyStroke(code, 0, release);
                panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(key, key);
                if (release) {
                    // A modifier may have been pressed after the movement key.
                    int[] modifiers = {SHIFT_DOWN_MASK, CTRL_DOWN_MASK, META_DOWN_MASK,
                        ALT_DOWN_MASK, ALT_GRAPH_DOWN_MASK};
                    for (int subset=1; subset < (1 << modifiers.length); subset++) {
                        int mask = 0;
                        for (int i=0; i<modifiers.length; i++)
                            if ((subset & (1 << i)) != 0) mask |= modifiers[i];
                        var modified = KeyStroke.getKeyStroke(code, mask, true);
                        panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(modified, key);
                    }
                }
                panel.getActionMap().put(key, new AbstractAction() {
                    public void actionPerformed(ActionEvent event) { key(code, !release); }
                });
            }
        }
    }
}
