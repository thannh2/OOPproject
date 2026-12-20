package src.combat;

public enum RuleSet {
    CLASSIC, ROUNDS;

    public boolean timed() { return this==ROUNDS; }
    public RuleSet toggleRounds() { return timed()?CLASSIC:ROUNDS; }
}
