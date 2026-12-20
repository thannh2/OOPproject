package src.combat;

public interface MoveSet {
    default int shotSpeed() { return Tuning.SHOT_SPEED; }
    default int shotDamage() { return Tuning.SHOT_DAMAGE; }
    default int shotCooldown() { return Tuning.SHOT_COOLDOWN; }
    /** First and last fighter age, inclusive, at which the beam exists. */
    default int beamLength() { return Tuning.BEAM_LENGTH; }
    int beamStart();
    int beamEnd();
    int beamDamage();

    final class Goku implements MoveSet {
        @Override public int beamEnd() { return Tuning.KAME_END; }
        @Override public int beamStart() { return Tuning.KAME_START; }
        @Override public int beamDamage() { return Tuning.KAME_DAMAGE; }
    }

    final class Gohan implements MoveSet {
        @Override public int beamLength() { return Tuning.MASENKO_LENGTH; }
        @Override public int beamStart() { return Tuning.MASENKO_START; }
        @Override public int beamEnd() { return Tuning.MASENKO_END; }
        @Override public int beamDamage() { return Tuning.MASENKO_DAMAGE; }
    }

    final class Sennin implements MoveSet {
        public int shotDamage() { return Tuning.SENNIN_SHOT_DAMAGE; }
        public int beamLength() { return Tuning.MAFUBA_LENGTH; }
        public int beamStart() { return Tuning.MAFUBA_START; }
        public int beamEnd() { return beamStart(); }
        public int beamDamage() { return 0; }
    }

    final class Beerus implements MoveSet {
        public int beamLength() { return Tuning.HAKAI_RANGE; }
        public int beamStart() { return Tuning.HAKAI_START; }
        public int beamEnd() { return beamStart(); }
        public int beamDamage() { return Tuning.HAKAI_DAMAGE; }
    }

    final class Android18 implements MoveSet {
        public int beamLength() { return Tuning.DANCE_RANGE; }
        public int beamStart() { return 1; }
        public int beamEnd() { return Tuning.DANCE_END; }
        public int beamDamage() { return Math.ceilDiv(Tuning.DANCE_DAMAGE,Tuning.DANCE_HITS); }
    }

    final class Nappa implements MoveSet {
        public int beamLength() { return Tuning.CANNON_LENGTH; }
        public int beamStart() { return Tuning.CANNON_START; }
        public int beamEnd() { return beamStart()+(Tuning.CANNON_PULSES-1)*Tuning.CANNON_INTERVAL; }
        public int beamDamage() { return Tuning.CANNON_DAMAGE; }
    }
    final class Buu implements MoveSet {
        public int shotDamage() { return Tuning.BUU_SHOT_DAMAGE; }
        public int beamLength() { return Tuning.CANDY_LENGTH; }
        public int beamStart() { return Tuning.CANDY_START; }
        public int beamEnd() { return beamStart(); }
        public int beamDamage() { return 0; }
    }

    final class Cell implements MoveSet {
        public int beamLength() { return 2*Tuning.EXPLOSION_RADIUS; }
        public int beamStart() { return Tuning.EXPLOSION_TICK; }
        public int beamEnd() { return Tuning.EXPLOSION_TICK; }
        public int beamDamage() { return Tuning.EXPLOSION_DAMAGE; }
    }

    final class Frieza implements MoveSet {
        public int shotSpeed() { return Tuning.FRIEZA_SHOT_SPEED; }
        public int shotDamage() { return Tuning.FRIEZA_SHOT_DAMAGE; }
        public int beamLength() { return Tuning.DEATH_BEAM_LENGTH; }
        public int beamStart() { return Tuning.DEATH_BEAM_TICK; }
        public int beamEnd() { return Tuning.DEATH_BEAM_TICK; }
        public int beamDamage() { return Tuning.DEATH_BEAM_DAMAGE; }
    }

    final class Piccolo implements MoveSet {
        public int beamStart() { return Tuning.MAKANKO_START; }
        public int beamEnd() { return Tuning.MAKANKO_END; }
        public int beamDamage() { return Tuning.MAKANKO_DAMAGE; }
    }

    final class Vegeta implements MoveSet {
        @Override public int shotSpeed() { return Tuning.VEGETA_SHOT_SPEED; }
        @Override public int shotDamage() { return Tuning.VEGETA_SHOT_DAMAGE; }
        @Override public int shotCooldown() { return Tuning.VEGETA_SHOT_COOLDOWN; }
        @Override public int beamStart() { return Tuning.FLASH_START; }
        @Override public int beamEnd() { return Tuning.FLASH_END; }
        @Override public int beamDamage() { return Tuning.FLASH_DAMAGE; }
    }

    static MoveSet of(FighterDef fighter) {
        return Kit.of(fighter).beam();
    }
}
