package src.ai;

import java.util.Random;
import java.util.Set;
import src.combat.*;
import src.entity.Action;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;

public final class CpuController {
    private final Random random;
    private record Difficulty(int reaction,int attackPercent,int dodgeOutOfFour,
                              int idlePercent,int restTicks,int guardPercent,int parryPercent,int guardHold) {}
    private static final Difficulty EASY=new Difficulty(30,Tuning.EASY_ATTACK_PERCENT,1,
            Tuning.EASY_IDLE_PERCENT,Tuning.EASY_REST,Tuning.EASY_GUARD_PERCENT,Tuning.EASY_PARRY_PERCENT,0);
    private final Difficulty difficulty;
    private static final InputFrame GUARD=new InputFrame(0,Set.of(),Set.of(),true);
    private int attackAge,guardFrom;
    private int streak;
    private int wait;
    private InputFrame continued=InputFrame.EMPTY;

    public CpuController(long seed,boolean easy) {
        this(seed,easy?EASY:standard(12));
    }

    /** reaction is the number of ticks between two decisions. */
    public CpuController(long seed,int reaction) {
        this(seed,standard(reaction));
    }

    private static Difficulty standard(int reaction) {
        return new Difficulty(reaction,100,3,0,0,Tuning.NORMAL_GUARD_PERCENT,Tuning.NORMAL_PARRY_PERCENT,Tuning.NORMAL_GUARD_HOLD);
    }

    private CpuController(long seed,Difficulty difficulty) {
        random=new Random(seed);
        this.difficulty=difficulty;
        wait=difficulty.reaction();
    }

    public InputFrame decide(Observation view) {
        // Melee wind-ups are shorter than a decision interval. Roll once per swing.
        int impact=switch(view.other().action()) {
            case Punch -> Tuning.PUNCH_START;
            case Kick -> Tuning.KICK_START;
            default -> 0;
        };
        int age=view.other().age();
        if (age<impact && view.self().stamina()>=Tuning.CPU_RETREAT_AT &&
                view.self().y()==Motion.FLOOR && MoveDef.canReach(view.other(),view.self(),view.other().action()) &&
                MoveDef.canReach(view.self(),view.other())) {
            if (attackAge==0 || age<attackAge) {
                // A held block expires on a new swing so each attack gets its own roll.
                if (continued==GUARD) continued=InputFrame.EMPTY;
                int roll=random.nextInt(100);
                int window=impact-1-Tuning.PARRY_WINDOW;
                // A late ordinary block would automatically parry even on Easy.
                if (roll<difficulty.parryPercent()) guardFrom=window;
                else if (roll<difficulty.guardPercent() && age<window) guardFrom=age;
                else guardFrom=-1;
            }
            attackAge=age;
            if (guardFrom>=0) {
                continued=difficulty.guardHold()>0?GUARD:InputFrame.EMPTY;
                if (difficulty.guardHold()>0) wait=difficulty.guardHold();
                return age>=guardFrom?GUARD:InputFrame.EMPTY;
            }
        } else attackAge=0;
        if (--wait>0) return continued;
        wait=difficulty.reaction();
        var move=choose(view);
        // Only directional holds persist after choose(). Each attack is an edge, like a key press.
        continued=move.axis()==0?InputFrame.EMPTY:move;
        return move;
    }

    private InputFrame choose(Observation v) {
        var self=v.self();
        int dx=v.other().x()-self.x();
        int towards=Integer.compare(dx,0);
        int distance=v.distance();
        if (self.stamina()<Tuning.CPU_RETREAT_AT)
            return distance<Tuning.CPU_SKILL_RANGE?walk(-towards):InputFrame.EMPTY;
        if (self.direction()!=towards) return walk(towards);
        if (self.y()!=Motion.FLOOR) return walk(towards);
        if (v.travel()!=0) {
            int gap=(self.x()+64-v.incoming().x()-v.incoming().width()/2)*v.travel();
            if (gap>70 && gap<430 && random.nextInt(4)>=4-difficulty.dodgeOutOfFour()) return press(JUMP);
        }
        var skill=self.effects().contains(src.combat.Effect.Kind.SILENCE)?null:Kit.of(self.fighter()).cpuWants(v);
        if (skill!=null) return press(skill);
        if (MoveDef.canReach(self,v.other())) {
            if (difficulty!=EASY)
                return press(v.otherGuarding() && MoveDef.canReach(self,v.other(),Action.Kick)?KICK:PUNCH);
            if (random.nextInt(100)>=difficulty.attackPercent())
                return InputFrame.EMPTY;
            if (++streak==2) {
                wait+=difficulty.restTicks();
                streak=0;
            }
            return press(random.nextBoolean()?PUNCH:KICK);
        }
        if (difficulty.idlePercent()>0 && random.nextInt(100)<difficulty.idlePercent())
            return InputFrame.EMPTY;
        if (distance>220 && v.cooldown()<=1 && !v.outgoing() && random.nextInt(4)==0) return press(SHOT);
        return walk(towards);
    }

    private static InputFrame walk(int axis) { return new InputFrame(axis,Set.of(),Set.of()); }
    private static InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
}
