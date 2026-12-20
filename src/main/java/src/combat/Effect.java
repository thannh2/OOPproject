package src.combat;

public record Effect(Kind kind, int ticksLeft) {
    public enum Kind { SUPER, PRIDE, SLOW, RAGE, REGEN, ABSORB, CANDY, SILENCE, NO_REGEN }
}
