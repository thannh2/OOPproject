package src.combat;

import java.util.*;
import src.entity.Action;
import src.input.InputFrame;

public final class MatchEngine {
    public final FighterState p1, p2;
    public final Projectile[] shots = new Projectile[2];
    public final Beam[] beams = new Beam[2];
    private final List<GameEvent> events = new ArrayList<>();
    private final List<HitEvent> hits = new ArrayList<>();
    public long tick;
    private int hits1,hits2;
    private final boolean timed;

    public MatchSnapshot snapshot() {
        return new MatchSnapshot(tick,p1.frame(),p2.frame(),hits1,hits2,outcome(),beams[0].notice(p1),beams[1].notice(p2));
    }

    public enum Outcome { ACTIVE, P1, P2, DRAW }
    public Outcome outcome() {
        if (p1.hp <= 0) return p2.hp <= 0 ? Outcome.DRAW : Outcome.P2;
        return p2.hp <= 0 ? Outcome.P1 : Outcome.ACTIVE;
    }

    public MatchEngine(FighterDef first, FighterDef second) {
        this(first,second,RuleSet.CLASSIC);
    }

    public MatchEngine(FighterDef first,FighterDef second,RuleSet rules) {
        this(first,second,rules,false);
    }

    public MatchEngine(FighterDef first,FighterDef second,RuleSet rules,boolean modern) {
        timed=rules.timed();
        p1 = new FighterState(first, 100, 1);
        p2 = new FighterState(second, 1000, -1);
        for (int i=0; i<2; i++) {
            shots[i] = new Projectile();
            beams[i] = new Beam();
        }
    }

    public void step(InputFrame first, InputFrame second) {
        if (outcome()!=Outcome.ACTIVE || timed && tick>=RoundController.LIMIT) {
            clearSkills();
            return;
        }
        tick++;
        // Lock the column before either player moves on the casting tick.
        prepareStorm(p1,p2);
        prepareStorm(p2,p1);
        beams[0].request(p1,first);
        beams[1].request(p2,second);
        p1.guard.move(p1,first,!shots[0].active,tick);
        p2.guard.move(p2,second,!shots[1].active,tick);
        Motion.dash(p1,p2);
        Motion.dash(p2,p1);
        Motion.separate(p1, p2);
        advance(p1,0);
        advance(p2,1);
        hits.clear();
        collect(p1,p2,0);
        collect(p2,p1,1);
        for(int i=0;i<hits.size();i++) {
            var hit=hits.get(i);
            int slot=hit.attacker()==p1?0:1;
            var projectile=hit.pellet()!=null?hit.pellet():hit.source()==Action.Buff?hit.attacker().ball:shots[slot];
            hits.set(i,hit.attacker().guard.resolve(hit,tick,projectile.direction));
        }

        for (var hit : hits) {
            int target = hit.target()==p1 ? 1 : 2;
            if (target==1) hits2++; else hits1++;
            var victim=hit.target();
            boolean deathBeam=hit.source()==Action.Kame && hit.attacker().kit==Kit.FRIEZA;
            boolean casting=victim.action==Action.Kame && victim.age<=victim.moves.beamEnd()
                    || victim.action==Action.Buff && victim.kit==Kit.SENNIN && victim.age<=Tuning.SENZU_TICKS;
            if (!hit.blocked() && casting
                    && (deathBeam || !victim.has(Effect.Kind.RAGE))) {
                beams[target-1].interrupt(hit);
                // Rage protects against stun, but Death Beam still cancels the cast.
                if (victim.has(Effect.Kind.RAGE)) victim.enter(Action.Idle);
            }
            int slot=2-target;
            Box hurt=MoveDef.hurt(hit.target());
            Box attack=switch(hit.source()) {
                case Buff -> hit.attacker().kit==Kit.NAPPA ? hit.attacker().stormBox() : hit.attacker().ball.contactBox();
                case Skill -> (hit.pellet()!=null?hit.pellet():shots[slot]).contactBox();
                case Kame -> hit.attacker().kit==Kit.ANDROID18?MoveDef.body(hit.attacker()):beams[slot].box();
                default -> MoveDef.attack(slot==0?p1:p2);
            };
            int x=(Math.max(hurt.x(),attack.x())+Math.min(hurt.x()+hurt.width(),attack.x()+attack.width()))/2;
            int y=(Math.max(hurt.y(),attack.y())+Math.min(hurt.y()+hurt.height(),attack.y()+attack.height()))/2;
            events.add(new GameEvent(hit.target().fighter.id+"/getHit",target,hit.source(),hit.blocked(),
                    hit.kind(),3-target,tick,x,y));
        }
        for (var hit:hits) {
            if (hit.source()!=Action.Kame) continue;
            var caster=hit.attacker();
            if (hit.blocked() && caster.kit==Kit.ANDROID18) caster.enter(Action.Idle);
            if (hit.blocked() && caster.kit==Kit.NAPPA && !caster.connected) {
                caster.connected=true;
                var target=hit.target();
                target.x=Math.clamp(target.x+caster.direction*Tuning.CANNON_PUSH,0,Motion.MAX_X);
            }
            if (hit.blocked()) caster.kit.onBeamBlocked(hit.target());
            else if (caster.kit!=Kit.SENNIN) caster.kit.onBeamHit(hit.target(),caster.age==caster.moves.beamStart());
        }
        HitResolver.apply(hits);
        // Drain even the Ki earned from a simultaneous strike.
        for (var hit:hits) {
            if (!hit.blocked() && hit.source()==Action.Kame && hit.attacker().kit==Kit.SENNIN)
                Kit.SENNIN.onBeamHit(hit.target(),true);
        }
        finishSenzu(p1);
        finishSenzu(p2);
        p1.touchCandy(p2);
        p2.touchCandy(p1);
        if (p1.guard.finish(p1)) cue(p1,0,p1.fighter.id+"/getHit",GameEvent.Kind.GUARD_BREAK);
        if (p2.guard.finish(p2)) cue(p2,1,p2.fighter.id+"/getHit",GameEvent.Kind.GUARD_BREAK);
        if (outcome()!=Outcome.ACTIVE || timed && tick>=RoundController.LIMIT) {
            clearSkills();
        } else {
            if (p1.action != Action.Kame) beams[0].active = false;
            if (p2.action != Action.Kame) beams[1].active = false;
        }
    }

    private static void finishSenzu(FighterState f) {
        if (f.kit==Kit.SENNIN && f.action==Action.Buff && f.age==Tuning.SENZU_TICKS && f.hp>0) {
            f.hp=Math.min(f.fighter.maxHp(),f.hp+Tuning.SENZU_HP);
            f.gainStamina(Tuning.SENZU_STAMINA);
        }
    }

    public void clearSkills() {
        p1.clearSkills();
        p2.clearSkills();
        for (var beam:beams) beam.clear();
        for (var shot:shots) shot.active=false;
    }

    private void cue(FighterState f,int slot,String sound,GameEvent.Kind kind) {
        events.add(new GameEvent(sound,0,f.action,false,kind,slot+1,tick,f.x+64+55*f.direction,f.y+58));
    }

    private static void prepareStorm(FighterState f,FighterState target) {
        if (f.kit!=Kit.NAPPA) return;
        if (f.stormAge>0 && ++f.stormAge>Tuning.STORM_TICK+Tuning.STORM_FLASH) f.stormAge=0;
        if (f.stormAge==0) f.stormX=target.x+64;
    }

    private void advance(FighterState f, int slot) {
        if (f.guard.justChained()) cue(f,slot,f.fighter.id+"/kick",GameEvent.Kind.SWING);
        if (f.age == 1) {
            switch (f.action) {
                case Punch -> cue(f,slot,f.fighter.id + "/punch",GameEvent.Kind.SWING);
                case Kick -> cue(f,slot,f.fighter.id + "/kick",GameEvent.Kind.SWING);
                case Skill -> {
                    // Mirror the 100px sprite within the 128px fighter. Its tip must
                    // still overlap an opponent at the minimum 48px separation.
                    shots[slot].launch(f.x + (f.direction == 1 ? 48 : -20), f.y+40, f.direction, f.moves.shotSpeed());
                    cue(f,slot,"kiBlast",GameEvent.Kind.LAUNCH);
                }
                case Buff -> { if (f.ball.active) cue(f,slot,"kiBlast",GameEvent.Kind.LAUNCH); }
                case Kame -> cue(f,slot,"kame",GameEvent.Kind.CHARGE);
                default -> {}
            }
        }
        if (f.kit==Kit.ANDROID18) {
            if (f.action==Action.Buff && (f.age-1)%Tuning.BARRAGE_INTERVAL==0) {
                var pellet=new Projectile(Tuning.BARRAGE_SIZE);
                pellet.launch(f.x+64+f.direction*Tuning.BARRAGE_X-Tuning.BARRAGE_SIZE/2,f.y+Tuning.BARRAGE_Y,f.direction,Tuning.BARRAGE_SPEED);
                f.barrage.add(pellet);
                cue(f,slot,"kiBlast",GameEvent.Kind.LAUNCH);
            }
            for (var pellet:f.barrage) pellet.step();
            f.barrage.removeIf(p -> !p.active);
        }
        f.ball.step();
        shots[slot].step();
        beams[slot].step(f);
    }

    private void collect(FighterState f, FighterState target, int slot) {
        HitResolver.melee(f,target,hits);
        Box hurt = MoveDef.hurt(target);
        if (f.stormAge==Tuning.STORM_TICK && f.stormBox().overlaps(hurt))
            hits.add(new HitEvent(f,target,Tuning.STORM_DAMAGE,target.fighter.kiOnHit(),0,Action.Buff,GameEvent.Kind.HIT));
        if (f.ball.box().overlaps(hurt)) {
            f.ball.active=false;
            if (f.kit==Kit.BEERUS) hits.add(new HitEvent(f,target,Tuning.ORB_DAMAGE,target.fighter.kiOnHit(),0,Action.Buff,GameEvent.Kind.HIT));
            else hits.add(new HitEvent(f,target,Tuning.DEATH_BALL_DAMAGE,target.fighter.kiOnHit(),0,Action.Buff));
        }
        if (shots[slot].box().overlaps(hurt)) {
            shots[slot].active = false;
            hits.add(new HitEvent(f,target,f.moves.shotDamage(),target.fighter.kiOnHit(),Tuning.KI_SHOT,Action.Skill));
        }
        if (f.kit==Kit.ANDROID18) {
            for (var pellet:f.barrage) if (pellet.box().overlaps(hurt)) {
                pellet.active=false;
                hits.add(new HitEvent(f,target,Tuning.BARRAGE_DAMAGE,target.fighter.kiOnHit(),0,Action.Skill,GameEvent.Kind.HIT,pellet));
            }
            dance(f,target,hurt);
            return;
        }
        if (!beams[slot].pulse()) return;
        if (f.kit==Kit.CELL) {
            f.hp=Math.max(1,f.hp-Tuning.EXPLOSION_COST);
            if (!target.landed() || Math.abs(target.x-f.x)>Tuning.EXPLOSION_RADIUS) return;
        }
        if (!beams[slot].box().overlaps(hurt)) return;
        // Status-only beams land without the minimum damage applied to ordinary attacks.
        if (f.kit==Kit.BEERUS) {
            if (Math.abs(target.x-f.x)<=Tuning.HAKAI_RANGE)
                hits.add(new HitEvent(f,target,Tuning.HAKAI_DAMAGE,target.fighter.kiOnHit(),0,Action.Kame,GameEvent.Kind.HIT));
            return;
        }
        if (f.kit==Kit.BUU || f.kit==Kit.SENNIN) hits.add(new HitEvent(f,target,0,0,0,Action.Kame,GameEvent.Kind.HIT));
        else hits.add(new HitEvent(f,target,f.moves.beamDamage(),target.fighter.kiOnHit(),0,Action.Kame));
    }

    private void dance(FighterState f,FighterState target,Box hurt) {
        if (f.action!=Action.Kame || !MoveDef.body(f).overlaps(hurt) || (target.x-f.x)*f.direction<=0) return;
        if (!f.connected) {
            if (f.age>Tuning.DANCE_TICKS) return;
            f.connected=true;
            // Anchor the combo clock to contact, even for a point-blank dash.
            f.age=Tuning.DANCE_TICKS;
        }
        if ((f.age-Tuning.DANCE_TICKS)%Tuning.DANCE_INTERVAL!=0) return;
        int damage=f.moves.beamDamage();
        if (f.age==Tuning.DANCE_END) damage=Tuning.DANCE_DAMAGE-(Tuning.DANCE_HITS-1)*damage;
        hits.add(new HitEvent(f,target,damage,target.fighter.kiOnHit(),0,Action.Kame,GameEvent.Kind.HIT));
    }

    public List<GameEvent> drainEvents() {
        var result = List.copyOf(events);
        events.clear();
        return result;
    }
}
