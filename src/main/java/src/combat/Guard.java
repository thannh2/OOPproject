package src.combat;

import src.entity.Action;
import src.input.InputFrame;
import static src.input.InputFrame.Button.KICK;
import static src.combat.Tuning.*;

public final class Guard {
    int blockTicks;
    private long kickUntil=-1, protectedUntil=-1, pressedAt=-1;
    private boolean guarding, held, broken, followUp, parried;

    boolean justChained() { return followUp; }
    public boolean guarding() { return guarding; }
    public boolean broken() { return broken; }
    public void guardPressedAt(long tick) { pressedAt=tick; }
    public boolean protectedAt(long tick) { return tick<=protectedUntil; }
    public boolean canChain(long tick) { return tick<=kickUntil; }

    void move(FighterState f,InputFrame input,boolean shotAvailable,long tick) {
        if (f.has(Effect.Kind.CANDY)) input=InputFrame.EMPTY;
        if (blockTicks>0) blockTicks--;
        guarding=followUp=parried=false;
        if (f.stamina>=GUARD_RELOCK) broken=false;
        if (input.guard() && !held) guardPressedAt(tick);
        held=input.guard();
        if (f.stun>0 || !f.landed()) kickUntil=-1;
        if (canChain(tick) && input.pressed().contains(KICK) && f.spend(COST_KICK)) {
            f.tickEffects();
            kickUntil=-1;
            followUp=true;
            f.enter(Action.Kick);
            f.age=KICK_START;
            if (f.skillCooldown>0) f.skillCooldown--;
            return;
        }
        guarding=held && !broken && f.landed() && f.stun==0 && f.age>=Motion.duration(f);
        if (guarding) kickUntil=-1;
        Motion.step(f,guarding?InputFrame.EMPTY:input,shotAvailable);
        if (f.age==1 && Motion.duration(f)>0) kickUntil=-1;
    }

    HitEvent resolve(HitEvent hit,long tick,int projectileDirection) {
        var attacker=hit.attacker();
        var target=hit.target();
        var defender=target.guard;
        boolean hakai=hit.source()==Action.Kame && attacker.kit==Kit.BEERUS;
        boolean melee=hakai || hit.source()==Action.Punch || hit.source()==Action.Kick
                || hit.source()==Action.Kame && attacker.kit==Kit.ANDROID18;
        int towards=hit.source()==Action.Skill || hit.source()==Action.Buff ? -projectileDirection : Integer.compare(attacker.x,target.x);
        if (hit.source()==Action.Buff && attacker.kit==Kit.NAPPA) towards=Integer.compare(attacker.x,target.x);
        if (hit.source()==Action.Kame && (attacker.kit==Kit.PICCOLO || attacker.kit==Kit.CELL)) return hit;
        if (defender.guarding && target.direction==towards) {
            int window=target.kit==Kit.BEERUS?BEERUS_PARRY_WINDOW:target.kit==Kit.SENNIN?SENNIN_PARRY_WINDOW:PARRY_WINDOW;
            boolean parry=melee && tick-defender.pressedAt<=window;
            if (hakai && !parry) return hit;
            defender.blockTicks=BLOCK_POSE;
            if (parry) {
                defender.parried=true;
                return new HitEvent(attacker,target,0,KI_PARRY,0,hit.source(),GameEvent.Kind.PARRY);
            }
            int cost=switch(hit.source()) {
                case Punch -> BLOCK_DRAIN_PUNCH;
                case Kick -> BLOCK_DRAIN_KICK;
                case Skill -> BLOCK_DRAIN_SHOT;
                case Kame, Buff -> BLOCK_DRAIN_BEAM;
                default -> throw new IllegalArgumentException();
            };
            if (hit.source()==Action.Kick && attacker.fighter==FighterDef.VEGETA)
                cost=(int)(cost*VEGETA_KICK_DRAIN);
            if (attacker.has(Effect.Kind.PRIDE)) cost*=PRIDE_DRAIN;
            target.gainStamina(-cost);
            int chip=switch(hit.source()) {
                case Buff -> attacker.kit==Kit.FRIEZA?DEATH_BALL_CHIP:CHIP_PERCENT;
                case Kame -> attacker.kit==Kit.GOKU?KAME_CHIP:CHIP_PERCENT;
                default -> CHIP_PERCENT;
            };
            return new HitEvent(attacker,target,hit.damage()*chip/100,KI_BLOCK,0,hit.source(),GameEvent.Kind.BLOCK,hit.pellet());
        }
        if (hit.source()==Action.Punch && !defender.protectedAt(tick)) kickUntil=tick+CHAIN_WINDOW;
        if (hit.source()==Action.Kick && followUp) {
            defender.protectedUntil=tick+HitResolver.STUN+CHAIN_PROTECTION;
            return new HitEvent(attacker,target,DMG_CHAIN,hit.ki(),hit.attackerKi(),hit.source());
        }
        return hit;
    }

    // Resolve once after all contacts so a KO always takes precedence.
    boolean finish(FighterState f) {
        if (!guarding) return false;
        if (!parried) f.gainStamina(-COST_GUARD_HOLD);
        if (f.hp==0 || f.stun>0) guarding=false;
        if (f.hp==0 || f.stamina>0) return false;
        guarding=false;
        broken=true;
        f.stunFor(GUARD_BREAK_STUN);
        return true;
    }
}
