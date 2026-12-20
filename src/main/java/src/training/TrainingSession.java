package src.training;

import java.util.*;
import src.combat.*;
import src.entity.Action;
import src.input.InputFrame;

/** Session records survive a practice reset. No practice flags live on the versus engine. */
public final class TrainingSession {
    public enum Lesson { PUNCH, DODGE, BEAM }
    private final List<EnumSet<Lesson>> completed=List.of(
            EnumSet.noneOf(Lesson.class),EnumSet.noneOf(Lesson.class));
    private final Deque<String> history=new ArrayDeque<>();
    private int student=1;
    private DummyController dummy=DummyController.STILL;
    private boolean frozen, heal=true, infinite, refilled, passing;
    private int pendingSteps;

    public int student() { return student; }
    public DummyController dummy() { return dummy; }
    public boolean frozen() { return frozen; }
    public boolean heal() { return heal; }
    public boolean infinite() { return infinite; }
    public List<String> history() { return List.copyOf(history); }
    public boolean done(Lesson lesson) { return completed.get(student-1).contains(lesson); }
    public void toggleHeal() { heal=!heal; }
    public void toggleFreeze() { frozen=!frozen; cancelSteps(); }
    public void requestStep() { if (frozen) pendingSteps++; }
    public void cancelSteps() { pendingSteps=0; }
    public boolean advance() {
        if (!frozen) return true;
        if (pendingSteps==0) return false;
        pendingSteps--;
        return true;
    }
    public void nextDummy() {
        dummy=DummyController.values()[(dummy.ordinal()+1)%DummyController.values().length];
    }
    public void swap() { student=3-student; reset(); }
    public void reset() {
        refilled=false;
        history.clear();
        cancelSteps();
        passing=false;
    }
    public FighterState trainee(MatchEngine game) { return student==1 ? game.p1 : game.p2; }
    public void refill(MatchEngine game) {
        trainee(game).ki=Tuning.KI_MAX;
        refilled=true;
    }
    public void toggleKi(MatchEngine game) {
        refilled=false;
        infinite=!infinite;
        trainee(game).ki=infinite?Tuning.KI_MAX:0;
    }

    public void step(MatchEngine game,InputFrame human) {
        FighterState player=trainee(game);
        FighterState bot=student==1 ? game.p2 : game.p1;
        var command=dummy.decide(bot,player,game.tick);
        if (infinite) player.ki=Tuning.KI_MAX;
        if (!human.pressed().isEmpty()) {
            if (history.size()==10) history.removeFirst();
            history.addLast(human.pressed().stream().sorted().map(b->switch(b) {
                case LEFT -> "←";
                case RIGHT -> "→";
                case JUMP -> "↑";
                case PUNCH -> "Đ";
                case KICK -> "K";
                case SHOT -> "Ki";
                case BEAM -> "S2";
                case SKILL -> "S1";
            }).reduce((a,b)->a+"+"+b).orElse(""));
        }
        boolean alreadyCasting=player.action==Action.Kame;
        game.step(student==1?human:command,student==1?command:human);
        var bullet=game.shots[student==1?1:0];
        if (bullet.active && (player.action==Action.Up || player.action==Action.Down)) {
            Box box=bullet.box(), body=MoveDef.hurt(player);
            if (box.x()<body.x()+body.width() && box.x()+box.width()>body.x() &&
                    box.y()>=body.y()+body.height() && player.y<Motion.FLOOR) passing=true;
        }
        if (!bullet.active) passing=false;
        if (passing && (bullet.direction>0 ? bullet.box().x()>player.x+90 : bullet.box().x()+44<player.x+38)) {
            completed.get(student-1).add(Lesson.DODGE);
            passing=false;
        }
        // Point-blank Accel Dance advances to the first combo pose on the casting tick.
        boolean started=player.age==1 || (player.kit==Kit.ANDROID18 && !alreadyCasting);
        if (player.action==Action.Kame && started && !infinite && !refilled) {
            completed.get(student-1).add(Lesson.BEAM);
        }
        if (player.ki==0) refilled=false;
        if (heal) {
            game.p1.hp=game.p1.fighter.maxHp();
            game.p2.hp=game.p2.fighter.maxHp();
        }
    }

    public void observe(GameEvent e) {
        if (!e.blocked() && e.targetSeat()==3-student && e.source()==Action.Punch)
            completed.get(student-1).add(Lesson.PUNCH);
    }
}
