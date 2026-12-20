package src.combat;

import java.util.List;
import src.entity.Action;

final class HitResolver {
    static final int STUN=9;
    private HitResolver() {}

    // One opponent per move. The latch belongs to this attack, never to its victim.
    static void melee(FighterState attacker, FighterState target, List<HitEvent> hits) {
        if (!attacker.connected && MoveDef.attack(attacker).overlaps(MoveDef.hurt(target))) {
            attacker.connected = true;
            boolean punch=attacker.action==Action.Punch;
            hits.add(new HitEvent(attacker,target,punch?Tuning.DMG_PUNCH:Tuning.DMG_KICK,
                    target.fighter.kiOnHit(),punch?Tuning.KI_PUNCH:Tuning.KI_KICK,attacker.action));
        }
    }

    static void apply(List<HitEvent> hits) {
        for (var hit : hits) {
            var f = hit.target();
            f.hp = Math.max(0, f.hp - hit.damage());
            f.gainKi(hit.ki());
            hit.attacker().gainKi(hit.attackerKi()+(!hit.blocked() && hit.attacker().kit==Kit.CELL ? Tuning.CELL_EXTRA_KI : 0));
            if (hit.kind()==GameEvent.Kind.PARRY) {
                if (f.kit==Kit.BEERUS) f.gainStamina(Tuning.BEERUS_REFUND);
                var attacker=hit.attacker();
                if (attacker.hp>0) attacker.stunFor(Tuning.PARRY_STUN);
            } else if (hit.blocked() && hit.source()==Action.Kick) {
                f.x=Math.clamp(f.x-f.direction*Tuning.KICK_PUSH,0,Motion.MAX_X);
            }
            if (hit.blocked() && f.hp>0) continue;
            if (f.hp>0 && f.kit==Kit.NAPPA && hit.source()==Action.Punch
                    && (f.action==Action.Punch || f.action==Action.Kick)) continue;
            f.cancelRegen();
            if (hit.source()==Action.Kame && hit.attacker().kit==Kit.BUU) continue;
            if (f.hp==0) {
                f.stun=0;
                f.enter(Action.Lose);
            } else if (hit.source()==Action.Buff && hit.attacker().kit==Kit.NAPPA) {
                f.velY=-Tuning.STORM_LIFT;
                f.stunFor(2*Tuning.STORM_LIFT+1);
            } else if (hit.source()==Action.Buff && hit.attacker().kit==Kit.BEERUS) {
                f.add(new Effect(Effect.Kind.SLOW,Tuning.ORB_SLOW));
                f.stunFor(STUN);
            } else f.stunFor(hit.source()==Action.Buff?Tuning.DEATH_BALL_STUN:STUN);
        }
        // Resolve healing after simultaneous damage so a KO cannot be undone.
        for (var hit : hits) {
            var attacker=hit.attacker();
            if (hit.blocked() || attacker.hp<=0) continue;
            if (attacker.has(Effect.Kind.ABSORB))
                attacker.hp=Math.min(attacker.fighter.maxHp(),attacker.hp+Math.round(hit.damage()*Tuning.ABSORB_PERCENT/100f));
            if (attacker.has(Effect.Kind.PRIDE))
                attacker.hp=Math.min(attacker.fighter.maxHp(),attacker.hp+Tuning.PRIDE_HEAL);
        }
    }
}
