package src.combat;

import src.entity.Action;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;

public final class Beam {
    public int x, y, direction, age, length=Tuning.BEAM_LENGTH;
    /** Fighter ages bounding the live beam, taken from the caster's MoveSet. */
    public int start=Tuning.KAME_START, end=Tuning.KAME_END, height=Tuning.KAME_HEIGHT;
    public boolean active;
    private int interval=Tuning.PULSE_TICKS;

    public enum Notice { STUN, BUSY, AIR, GUARD, OTHER, COOLDOWN, INTERRUPTED, CHARGING, RETRY, LOW_KI }
    private Notice last;
    private int remaining;
    private int requiredKi;

    void request(FighterState f,InputFrame input) {
        if (remaining>0) remaining--;
        if (remaining>0 && last==Notice.INTERRUPTED && (f.stun>0 || f.ki<f.kit.beamCost())) return;
        var keys=input.pressed();
        if (keys.contains(BEAM) && f.kit.beamButton()==SKILL && !keys.contains(SKILL)) {
            requiredKi=Tuning.ULT_COST;
            last=f.ki<requiredKi?Notice.LOW_KI:null;
        } else if (keys.contains(f.kit.beamButton())) {
            requiredKi=f.kit.beamCost();
            last=f.ki<requiredKi ? Notice.LOW_KI : blockedBy(f,input.guard() && (!f.guard.broken() || f.stamina>=Tuning.GUARD_RELOCK),input);
        } else return;
        remaining=36;
    }

    private static Notice blockedBy(FighterState f,boolean guard,InputFrame input) {
        if (f.stun>0) return Notice.STUN;
        if (f.age<Motion.duration(f)) return Notice.BUSY;
        if (!f.landed()) return Notice.AIR;
        if (guard) return Notice.GUARD;
        var keys=input.pressed();
        if (keys.contains(JUMP) || keys.contains(PUNCH) || keys.contains(KICK)) return Notice.OTHER;
        // Motion decrements cooldown before checking the edge.
        return f.skillCooldown>1 ? Notice.COOLDOWN : null;
    }

    void clear() {
        active=false;
        remaining=0;
        last=null;
    }

    void interrupt(HitEvent hit) {
        var f=hit.target();
        // Several hits can land before HitResolver changes the action.
        if (last==Notice.INTERRUPTED && remaining==Tuning.INTERRUPT_NOTICE_TICKS) return;
        if (f.action==Action.Buff || f.age<f.moves.beamStart()) {
            int cost=f.action==Action.Buff?Tuning.SKILL_COST:f.kit.beamCost();
            int refund=Math.max(Tuning.INTERRUPT_MIN_KI,cost*f.age/(100*Tuning.INTERRUPT_TICKS_PER_PERCENT));
            // HitResolver still awards the normal hit Ki, so only pay the difference.
            f.gainKi(Math.max(0,refund-hit.ki()));
        }
        last=Notice.INTERRUPTED;
        remaining=Tuning.INTERRUPT_NOTICE_TICKS;
    }

    Notice notice(FighterState f) {
        if (f.action==Action.Kame && f.age<f.moves.beamStart()) return Notice.CHARGING;
        if (remaining>0 && last==Notice.INTERRUPTED) return last;
        if (remaining>0 && last==Notice.LOW_KI && f.ki<requiredKi) return last;
        if (f.ki<f.kit.beamCost()) return null;
        var current=blockedBy(f,f.guard.guarding(),InputFrame.EMPTY);
        if (remaining==0 || last==null || last==Notice.LOW_KI) return current;
        if (current==null) return Notice.RETRY;
        return last==Notice.OTHER ? last : current;
    }

    public void step(FighterState f) {
        interval=f.kit==Kit.NAPPA?Tuning.CANNON_INTERVAL:Tuning.PULSE_TICKS;
        height=f.kit.beamHeight();
        length=f.moves.beamLength();
        age = f.age;
        start = f.moves.beamStart();
        end = f.moves.beamEnd();
        active = f.kit!=Kit.ANDROID18 && f.action == Action.Kame && age >= start && age <= end;
        if (!active) return;
        if (f.kit==Kit.CELL) {
            direction=1;
            x=f.x+64-Tuning.EXPLOSION_RADIUS;
            y=f.y+55-Tuning.EXPLOSION_RADIUS;
            return;
        }
        direction = f.direction;
        if (f.kit==Kit.NAPPA) {
            x=f.x+64+direction*Tuning.CANNON_X;
            y=f.y+Tuning.CANNON_Y-height/2;
            return;
        }
        x = f.kit==Kit.BEERUS ? f.x+64 : f.x + 64 + direction*(f.kit==Kit.FRIEZA?Tuning.DEATH_BEAM_OFFSET:56);
        y = f.y + (f.kit==Kit.PICCOLO?Tuning.MAKANKO_CENTER_Y:55) - height/2;
    }

    public boolean pulse() { return active && (age-start)%interval == 0; }
    public Box box() {
        return active ? new Box(direction>0 ? x : x-length, y, length,height) : Box.EMPTY;
    }
}
