package src.combat;

import src.entity.Action;

record HitEvent(FighterState attacker,FighterState target,int damage,int ki,int attackerKi,Action source,GameEvent.Kind kind,Projectile pellet) {
    HitEvent(FighterState attacker,FighterState target,int damage,int ki,int attackerKi,Action source,GameEvent.Kind kind) {
        this(attacker,target,damage,ki,attackerKi,source,kind,null);
    }
    boolean blocked() { return kind!=GameEvent.Kind.HIT; }
    HitEvent(FighterState attacker,FighterState target,int damage,int ki,int attackerKi,Action source) {
        this(attacker,target,Tuning.scale(damage,attacker.stamina,
                attacker.damageMul()*(target.has(Effect.Kind.PRIDE)?Tuning.PRIDE_RECEIVED:1)),ki,attackerKi,source,GameEvent.Kind.HIT);
    }
}
