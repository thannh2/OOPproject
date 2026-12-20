package src.combat;

import src.entity.Action;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;

public final class Motion {
    public static final int FLOOR = 535;
    static final int MAX_X = 1280 - 128;
    private Motion() {}

    public static void step(FighterState f, InputFrame input) {
        step(f, input, true);
    }

    static void step(FighterState f, InputFrame input, boolean shotAvailable) {
        if (f.has(Effect.Kind.CANDY)) input=InputFrame.EMPTY;
        boolean noRegen=f.has(Effect.Kind.NO_REGEN);
        boolean silenced=f.has(Effect.Kind.SILENCE);
        boolean wasSuper=f.has(Effect.Kind.SUPER);
        f.tickEffects();
        if (f.skillCooldown > 0) f.skillCooldown--;
        if (f.hp <= 0) {
            f.enter(Action.Lose);
            return;
        }
        if (f.stun > 0) {
            if (f.action==Action.Buff) f.age++;
            f.stun--;
            fall(f);
            return;
        }
        int duration=duration(f);
        if (f.age < duration) {
            // A missed dash skips the combo frames and goes straight to recovery.
            if (f.kit==Kit.ANDROID18 && f.action==Action.Kame && !f.connected && f.age==Tuning.DANCE_TICKS)
                f.age=Tuning.DANCE_END;
            f.age++;
            return;
        }
        var buttons = input.pressed();
        if (f.landed() && buttons.contains(JUMP) && f.spend(Tuning.COST_JUMP)) {
            f.velY = -20;
        } else if (f.landed()) {
            int punchCost=f.kit==Kit.BEERUS ? Tuning.BEERUS_PUNCH_COST
                    : f.kit==Kit.ANDROID18 ? Tuning.ANDROID_PUNCH_COST : Tuning.COST_PUNCH;
            if (buttons.contains(PUNCH) && f.spend(punchCost)) { f.enter(Action.Punch); return; }
            if (buttons.contains(KICK) && f.spend(Tuning.COST_KICK)) { f.enter(Action.Kick); return; }
            if (!silenced && buttons.contains(BEAM) && cast(f,BEAM,Tuning.ULT_COST)) return;
            if (!silenced && buttons.contains(SKILL) && cast(f,SKILL,Tuning.SKILL_COST)) return;
            if (shotAvailable && f.skillCooldown == 0 && buttons.contains(SHOT) && f.spend(Tuning.COST_SHOT)) {
                f.skillCooldown = f.moves.shotCooldown();
                f.enter(Action.Skill);
                return;
            }
        }
        if (input.axis() != 0) {
            f.direction = input.axis();
            f.x = Math.clamp(f.x + input.axis()*f.walkSpeed(), 0, MAX_X);
        }
        fall(f);
        Action next = !f.landed() ? (f.velY < 0 ? Action.Up : Action.Down)
            : input.axis() < 0 ? Action.Left : input.axis() > 0 ? Action.Right : Action.Idle;
        if (f.action != next) f.enter(next);
        else f.age++;
        if (wasSuper && !f.has(Effect.Kind.SUPER)) return;
        if (!noRegen && f.landed() && !f.guard.guarding()) {
            int amount=next==Action.Idle?Tuning.REGEN_IDLE:Tuning.REGEN_WALK;
            if (f.kit==Kit.ANDROID18) {
                double regen=amount*Tuning.ANDROID_REGEN+f.regenFraction;
                amount=(int)regen;
                f.regenFraction=regen-amount;
            }
            f.gainStamina(amount);
        }
    }

    private static boolean cast(FighterState f,InputFrame.Button button,int cost) {
        if (f.ki<cost) return false;
        if (button==f.kit.beamButton()) {
            if (f.skillCooldown>0) return false;
            f.enter(Action.Kame);
            f.skillCooldown=f.kit==Kit.ANDROID18?Tuning.DANCE_TICKS+Tuning.DANCE_RECOVERY:duration(f);
        } else {
            if (f.ball.active || f.stormAge>0) return false;
            f.kit.buff(f);
            f.enter(Action.Buff);
        }
        f.ki-=cost;
        return true;
    }

    static int duration(FighterState f) {
        return switch (f.action) {
            case Punch -> f.kit==Kit.BEERUS ? Tuning.BEERUS_PUNCH_TICKS : Tuning.PUNCH_TICKS;
            case Kick -> Tuning.KICK_TICKS;
            case Skill -> 6;
            case Kame -> f.kit==Kit.ANDROID18 ? Tuning.DANCE_END+(f.connected?0:Tuning.DANCE_RECOVERY)
                    : f.kit==Kit.NAPPA ? f.moves.beamEnd()+Tuning.CANNON_RECOVERY
                    : f.kit==Kit.SENNIN ? Tuning.MAFUBA_TICKS
                    : f.kit==Kit.FRIEZA ? Tuning.DEATH_BEAM_RECOVERY : Math.max(Tuning.ULT_TICKS,f.moves.beamEnd());
            case Buff -> f.kit==Kit.ANDROID18 ? Tuning.BARRAGE_INTERVAL*Tuning.BARRAGE_COUNT : f.kit==Kit.NAPPA ? Tuning.STORM_POSE : f.kit==Kit.SENNIN ? Tuning.SENZU_TICKS : Tuning.BUFF_POSE;
            default -> 0;
        };
    }

    private static void fall(FighterState f) {
        f.y = Math.min(FLOOR, f.y + f.velY);
        f.velY = f.landed() ? 0 : f.velY + 1;
    }

    static void dash(FighterState f,FighterState target) {
        if (f.kit!=Kit.ANDROID18 || f.action!=Action.Kame || f.connected || f.age>Tuning.DANCE_TICKS) return;
        int gap=(target.x-f.x)*f.direction;
        int step=gap<0?Tuning.DANCE_SPEED:Math.clamp(gap-48,0,Tuning.DANCE_SPEED);
        f.x=Math.clamp(f.x+step*f.direction,0,MAX_X);
    }

    static void separate(FighterState a, FighterState b) {
        if (!a.landed() || !b.landed()) return;
        FighterState left = a.x <= b.x ? a : b;
        FighterState right = left == a ? b : a;
        int overlap = 48 - (right.x - left.x);
        if (overlap <= 0) return;
        left.x = Math.clamp(left.x - overlap/2, 0, MAX_X - 48);
        right.x = left.x + 48;
    }
}
