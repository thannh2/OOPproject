package src.combat;

public final class Tuning {
    private Tuning() {}

    public static final int INTERRUPT_MIN_KI=5, INTERRUPT_TICKS_PER_PERCENT=2, INTERRUPT_NOTICE_TICKS=60;

    public static final int BEERUS_HP=95, BEERUS_PARRY_WINDOW=9, BEERUS_REFUND=200;
    public static final double BEERUS_DAMAGE=0.6;
    public static final int BEERUS_PUNCH_COST=90, BEERUS_PUNCH_TICKS=22;
    public static final int ORB_SPEED=6, ORB_DAMAGE=12, ORB_SLOW=90, ORB_SIZE=82, ORB_RANGE=290;
    public static final int HAKAI_RANGE=90, HAKAI_START=30, HAKAI_DAMAGE=18, HAKAI_LOCK=300;

    public static final double ANDROID_DAMAGE=0.6;
    public static final double ANDROID_REGEN=1.5;
    public static final int ANDROID_KI_HIT=2, ANDROID_PUNCH_COST=82;
    public static final int BARRAGE_COUNT=5, BARRAGE_INTERVAL=6, BARRAGE_DAMAGE=3, BARRAGE_SPEED=21;
    public static final int BARRAGE_RANGE=420, BARRAGE_SIZE=40, BARRAGE_X=24, BARRAGE_Y=44;
    public static final int DANCE_RANGE=400, DANCE_SPEED=40, DANCE_TICKS=DANCE_RANGE/DANCE_SPEED;
    public static final int DANCE_INTERVAL=5, DANCE_HITS=5, DANCE_DAMAGE=24, DANCE_RECOVERY=40;
    public static final int DANCE_END=DANCE_TICKS+(DANCE_HITS-1)*DANCE_INTERVAL;

    public static final int NAPPA_HP=115;
    public static final double NAPPA_WALK=0.85, NAPPA_DAMAGE=0.6;
    public static final int STORM_POSE=20, STORM_TICK=40, STORM_WIDTH=48, STORM_HEIGHT=380;
    public static final int STORM_DAMAGE=14, STORM_LIFT=8, STORM_FLASH=10, STORM_RANGE=90;
    public static final int CANNON_START=18, CANNON_INTERVAL=6, CANNON_PULSES=3, CANNON_RECOVERY=45;
    public static final int CANNON_LENGTH=700, CANNON_PUSH=120, CANNON_DAMAGE=9, CANNON_HEIGHT=32;
    public static final int CANNON_X=16, CANNON_Y=19;

    public static final int STAMINA_MAX=1000, REGEN_IDLE=4, REGEN_WALK=1;
    public static final int COST_JUMP=60, COST_PUNCH=50, COST_KICK=110, COST_SHOT=120, COST_GUARD_HOLD=2;
    public static final int BLOCK_DRAIN_PUNCH=80, BLOCK_DRAIN_KICK=160, BLOCK_DRAIN_SHOT=100, BLOCK_DRAIN_BEAM=60;
    public static final int BLOCK_POSE=8, TICKS_PER_SECOND=60;
    public static final int GUARD_BREAK_STUN=60, GUARD_RELOCK=300, PARRY_WINDOW=6, PARRY_STUN=20;
    public static final int CHAIN_WINDOW=4, CHAIN_PROTECTION=12, DMG_CHAIN=3;
    public static final int DMG_PUNCH=4, DMG_KICK=7, CHIP_PERCENT=20, KICK_PUSH=30;
    public static final int STRONG_AT=700, WEAK_AT=250, WALK=10, WEAK_WALK=6;
    public static final double STRONG_MUL=1.25, WEAK_MUL=0.6;
    public static final int PUNCH_TICKS=12, PUNCH_START=8, PUNCH_END=10;
    public static final int KICK_TICKS=20, KICK_START=13, KICK_END=16;
    public static final int KI_MAX=100, KI_PUNCH=6, KI_KICK=9, KI_SHOT=5, KI_HIT=4, KI_BLOCK=3, KI_PARRY=10;
    public static final int SKILL_COST=50, ULT_COST=100;

    public static final int SHOT_SPEED=15, SHOT_DAMAGE=5, SHOT_COOLDOWN=60;
    public static final int VEGETA_SHOT_SPEED=20, VEGETA_SHOT_DAMAGE=4, VEGETA_SHOT_COOLDOWN=30;
    public static final int SENNIN_HP=90, SENNIN_PARRY_WINDOW=11, SENNIN_SHOT_DAMAGE=2;
    public static final double SENNIN_WALK=0.8, SENNIN_DAMAGE=1.15;
    public static final int SENZU_TICKS=60, SENZU_HP=25, SENZU_STAMINA=500, SENZU_RANGE=450;
    public static final int MAFUBA_LENGTH=260, MAFUBA_START=15, MAFUBA_TICKS=30, SILENCE_TICKS=480;
    public static final int BUU_HP=120, BUU_HEAL=15, BUU_STUN=30, CANDY_LENGTH=450, CANDY_START=44, CANDY_TICKS=90;
    public static final int BUU_SHOT_DAMAGE=2;
    public static final double BUU_WALK=0.8;
    public static final int CELL_HP=83, CELL_EXTRA_KI=2, ABSORB_TICKS=360, ABSORB_PERCENT=40;
    public static final int EXPLOSION_TICK=60, EXPLOSION_RADIUS=220, EXPLOSION_DAMAGE=25, EXPLOSION_COST=10;
    public static final int FRIEZA_HP=90, FRIEZA_SHOT_SPEED=25, FRIEZA_SHOT_DAMAGE=4;
    public static final int DEATH_BEAM_LENGTH=900, DEATH_BEAM_DAMAGE=6, DEATH_BEAM_STUN=18;
    public static final int DEATH_BEAM_OFFSET=40, DEATH_BEAM_HEIGHT=10, DEATH_BEAM_TICK=1, DEATH_BEAM_RECOVERY=54;
    public static final int DEATH_BALL_SIZE=160, DEATH_BALL_SPEED=4, DEATH_BALL_DAMAGE=20;
    public static final int DEATH_BALL_STUN=60, DEATH_BALL_CHIP=50;
    public static final int GOHAN_KI_HIT=6, RAGE_TICKS=480;
    public static final double RAGE_DAMAGE=0.8;
    public static final int MASENKO_LENGTH=500, MASENKO_START=10, MASENKO_END=12, MASENKO_DAMAGE=5;
    public static final int PICCOLO_REACH=15, REGEN_TICKS=120, REGEN_INTERVAL=6, REGEN_HP=1;
    public static final double REGEN_WALK_MUL=0.5;
    public static final int MAKANKO_START=60, MAKANKO_END=74, MAKANKO_CENTER_Y=35, MAKANKO_HEIGHT=30, MAKANKO_DAMAGE=9;
    public static final int CPU_REGEN_RANGE=350;
    public static final int BEAM_LENGTH=1100;
    public static final int EASY_GUARD_PERCENT=15, NORMAL_GUARD_PERCENT=60;
    public static final int EASY_PARRY_PERCENT=0, NORMAL_PARRY_PERCENT=35;
    public static final int NORMAL_GUARD_HOLD=28;
    public static final int EASY_ATTACK_PERCENT=75, EASY_IDLE_PERCENT=10, EASY_REST=24;
    public static final int CPU_SKILL_RANGE=300, CPU_RETREAT_AT=300;
    public static final int BUFF_TICKS=360, BUFF_POSE=20, SLOW_TICKS=120, ULT_TICKS=60, PULSE_TICKS=3;
    public static final int KAME_START=24, KAME_END=45, KAME_DAMAGE=6, KAME_HEIGHT=70, KAME_CHIP=50;
    public static final int FLASH_START=30, FLASH_END=54, FLASH_DAMAGE=5, FLASH_HEIGHT=100, FLASH_STUN=45;
    public static final double VEGETA_KICK_DRAIN=1.25;
    public static final int MAX_HP=100, SUPER_CAP=300, PRIDE_HEAL=2, PRIDE_DRAIN=2;
    public static final double SUPER_DAMAGE=1.3, SUPER_WALK=1.4, SLOW_WALK=0.5, PRIDE_RECEIVED=1.2;

    public static int scale(int base,int stamina) {
        return scale(base,stamina,1);
    }

    static int scale(int base,int stamina,double effects) {
        double multiplier=stamina>=STRONG_AT ? STRONG_MUL : stamina<=WEAK_AT ? WEAK_MUL : 1;
        return Math.max(1,(int)Math.round(base*multiplier*effects));
    }
}
