package src.combat;

import src.entity.Action;
import java.util.EnumMap;
import static src.combat.Effect.Kind.*;

public final class FighterState {
    public final FighterDef fighter;
    public final java.util.List<Projectile> barrage=new java.util.ArrayList<>();
    double regenFraction;

    public final Projectile ball;
    public final Guard guard=new Guard();
    public final Kit kit;
    public final MoveSet moves;
    public int x, y = 100, direction, velY;
    public int hp, ki;
    public int stamina=Tuning.STAMINA_MAX;

    private final EnumMap<Effect.Kind,Integer> effects=new EnumMap<>(Effect.Kind.class);

    public void add(Effect effect) {
        if (effect.ticksLeft()>0) effects.put(effect.kind(),effect.ticksLeft());
    }

    public boolean has(Effect.Kind kind) { return effects.containsKey(kind); }

    public void tickEffects() {
        if (effects.isEmpty()) return;
        if (effects.getOrDefault(SUPER,0)==1) stamina=Math.clamp(stamina,0,Tuning.SUPER_CAP);
        int regen=effects.getOrDefault(REGEN,0);
        if (hp>0 && regen>0 && (Tuning.REGEN_TICKS-regen+1)%Tuning.REGEN_INTERVAL==0)
            hp=Math.min(fighter.maxHp(),hp+Tuning.REGEN_HP);
        effects.replaceAll((kind,left)->left-1);
        effects.values().removeIf(left->left==0);
    }

    public double damageMul() {
        if (kit==Kit.BEERUS) return Tuning.BEERUS_DAMAGE;
        if (kit==Kit.SENNIN) return Tuning.SENNIN_DAMAGE;
        if (kit==Kit.ANDROID18) return Tuning.ANDROID_DAMAGE;
        if (kit==Kit.NAPPA) return Tuning.NAPPA_DAMAGE;
        if (has(RAGE)) return 1+Tuning.RAGE_DAMAGE*(fighter.maxHp()-hp)/fighter.maxHp();
        return has(SUPER)?Tuning.SUPER_DAMAGE:1;
    }

    void healBuu() {
        if (hp>0) hp=Math.min(fighter.maxHp(),hp+Tuning.BUU_HEAL);
    }

    void touchCandy(FighterState target) {
        if (kit==Kit.BUU && hp>0 && !has(CANDY) && target.has(CANDY)
                && MoveDef.hurt(this).overlaps(MoveDef.hurt(target))) {
            target.effects.remove(CANDY);
            healBuu();
        }
    }

    void cancelRegen() { effects.remove(REGEN); }

    void stunFor(int ticks) {
        if (has(RAGE)) return;
        stun=Math.max(stun,ticks);
        enter(Action.Hit);
    }

    public int walkSpeed() {
        double speed=stamina<=Tuning.WEAK_AT?Tuning.WEAK_WALK:Tuning.WALK;
        if (kit==Kit.SENNIN) speed*=Tuning.SENNIN_WALK;
        if (kit==Kit.NAPPA) speed*=Tuning.NAPPA_WALK;
        if (kit==Kit.BUU) speed*=Tuning.BUU_WALK;
        if (has(SUPER)) speed*=Tuning.SUPER_WALK;
        if (has(REGEN)) speed*=Tuning.REGEN_WALK_MUL;
        if (has(SLOW)) speed*=Tuning.SLOW_WALK;
        return (int)Math.round(speed);
    }

    public boolean spend(int cost) {
        if (cost<0 || stamina<cost) return false;
        stamina-=cost;
        return true;
    }
    public void gainStamina(int amount) {
        stamina=Math.clamp((long)stamina+amount,0,Tuning.STAMINA_MAX);
    }
    public void gainKi(int amount) {
        ki=Math.clamp((long)ki+amount,0,Tuning.KI_MAX);
    }

    public Action action = Action.Idle;
    boolean connected;
    public int stormAge, stormX;
    public Box stormBox() {
        return new Box(stormX-Tuning.STORM_WIDTH/2,Motion.FLOOR+120-Tuning.STORM_HEIGHT,
                Tuning.STORM_WIDTH,Tuning.STORM_HEIGHT);
    }

    public int age, stun, skillCooldown;
    public boolean landed() { return y == Motion.FLOOR; }

    public FighterState(FighterDef fighter, int x, int direction) {
        this.fighter = fighter;
        hp = fighter.maxHp();
        kit=Kit.of(fighter);
        ball=new Projectile(kit==Kit.BEERUS?Tuning.ORB_SIZE:Tuning.DEATH_BALL_SIZE);
        moves=kit.beam();
        this.x = x;
        this.direction = direction;
    }

    void clearSkills() {
        barrage.clear();
        stormAge=0;
        ball.active=false;
        effects.clear();
        if (action==Action.Buff || action==Action.Kame) enter(Action.Idle);
    }

    void enter(Action next) {
        action = next;
        connected = false;
        age = 1;
    }

    public FrameState frame() {
        return new FrameState(fighter, x, y, direction, hp, ki, stamina, action, age,
                effects,guard.guarding(),guard.blockTicks,guard.broken(),stun);
    }
}
