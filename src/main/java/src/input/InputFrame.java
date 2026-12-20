package src.input;

import java.util.Set;

public record InputFrame(int axis, Set<Button> pressed, Set<Button> held,boolean guard) {
    public InputFrame(int axis,Set<Button> pressed,Set<Button> held) {
        this(axis,pressed,held,false);
    }
    public enum Button { LEFT, RIGHT, JUMP, PUNCH, KICK, SHOT, BEAM, SKILL }
    public InputFrame {
        pressed = Set.copyOf(pressed);
        held = Set.copyOf(held);
    }
    public static final InputFrame EMPTY = new InputFrame(0, Set.of(), Set.of());
}
