package src.app;

public final class MatchSession {
    public enum State { READY, FIGHTING, PAUSED, FINISHING, RESULT }
    private final src.ai.CpuController cpu;
    public MatchSession() { this(MatchConfig.Mode.LOCAL,0); }
    public MatchSession(MatchConfig.Mode mode,long seed) {
        this(mode.cpu()?new src.ai.CpuController(seed,mode==MatchConfig.Mode.CPU_EASY):null);
    }
    /** A null cpu leaves P2 to the human keys. */
    public MatchSession(src.ai.CpuController cpu) { this.cpu=cpu; }
    public src.input.InputFrame second(src.combat.MatchEngine game,src.input.InputFrame human) {
        if (cpu==null) return human;
        return cpu.decide(src.ai.Observation.forSeat(game,2));
    }
    private State state = State.READY;
    public State state() { return state; }
    public void start() { if (state == State.READY) state = State.FIGHTING; }
    public void pause() { if (state == State.FIGHTING) state = State.PAUSED; }
    public void resume() { if (state == State.PAUSED) state = State.FIGHTING; }
    public void cinematic() { if(state==State.FIGHTING) state=State.FINISHING; }
    public void finish() { if (state == State.FIGHTING || state==State.FINISHING) state = State.RESULT; }
}
