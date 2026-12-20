package src.training;

import java.util.Set;
import src.combat.FighterState;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;

public enum DummyController {
    STILL("Đứng yên"), APPROACH("Tiến tới"), JUMPING("Nhảy"), FIRE("Bắn Ki");

    public final String label;
    DummyController(String label) { this.label=label; }

    public InputFrame decide(FighterState dummy,FighterState student,long tick) {
        int axis=Integer.compare(student.x,dummy.x);
        return switch (this) {
            case STILL -> InputFrame.EMPTY;
            case APPROACH -> new InputFrame(Math.abs(student.x-dummy.x)>60?axis:0,Set.of(),Set.of());
            case JUMPING -> dummy.landed()?new InputFrame(0,Set.of(JUMP),Set.of()):InputFrame.EMPTY;
            case FIRE -> {
                if (axis!=0 && dummy.direction!=axis) yield new InputFrame(axis,Set.of(),Set.of());
                yield tick%90==40 ? new InputFrame(0,Set.of(SHOT),Set.of()) : InputFrame.EMPTY;
            }
        };
    }
}
