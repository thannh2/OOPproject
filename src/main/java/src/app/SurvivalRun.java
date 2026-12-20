package src.app;

import java.util.function.IntConsumer;
import src.ai.CpuController;
import src.combat.*;
import src.combat.MatchEngine.Outcome;

/**
 * One survival run: P1 keeps fighting the CPU until a round is lost. Pure model,
 * GamePanel asks it for the CPU and the round result like it asks RoundController.
 */
public final class SurvivalRun {
    public static final int HEAL=20, START_REACTION=24, STEP=3, MIN_REACTION=8;
    private int round=1, wins, best, startBest, hp=MoveDef.MAX_HP;
    private Outcome result=Outcome.ACTIVE;
    private final IntConsumer onBest;

    public SurvivalRun() { this(0,best->{}); }
    /** Starts from a saved best; onBest hears every new best so it can be stored. */
    public SurvivalRun(int best,IntConsumer onBest) {
        this.best=startBest=Math.max(0,best);
        this.onBest=onBest;
    }

    public int round() { return round; }
    public int wins() { return wins; }
    public int best() { return best; }
    public int hp() { return hp; }
    /** True once this run has gone past the best it started from. */
    public boolean newBest() { return wins>startBest; }
    public boolean over() { return result==Outcome.P2 || result==Outcome.DRAW; }
    public int reaction() { return Math.max(MIN_REACTION,START_REACTION-STEP*(round-1)); }
    public long seed() { return round; }
    public int seconds(long tick) { return (int)Math.max(0,(RoundController.LIMIT-tick+59)/60); }

    public CpuController cpu() { return new CpuController(seed(),reaction()); }
    public void prepare(MatchEngine engine) {
        hp=round==1 ? engine.p1.fighter.maxHp() : Math.min(hp,engine.p1.fighter.maxHp());
        engine.p1.hp=hp;
    }

    /** Settles the round once. A KO wins over the clock; a draw ends the run. */
    public Outcome resolve(MatchSnapshot frame) {
        if (result!=Outcome.ACTIVE) return result;
        result=frame.outcome();
        if (result==Outcome.ACTIVE && frame.tick()>=RoundController.LIMIT) {
            int difference=frame.p1().hp()-frame.p2().hp();
            result=difference==0 ? Outcome.DRAW : difference>0 ? Outcome.P1 : Outcome.P2;
        }
        if (result==Outcome.P1) {
            wins++;
            if (wins>best) {
                best=wins;
                onBest.accept(best);
            }
            hp=Math.min(frame.p1().fighter().maxHp(),frame.p1().hp()+HEAL);
        }
        return result;
    }

    public void next() {
        if (result!=Outcome.P1) throw new IllegalStateException("Chưa thể sang vòng");
        round++;
        result=Outcome.ACTIVE;
    }

    public void restart() {
        startBest=best;
        round=1;
        wins=0;
        hp=MoveDef.MAX_HP;
        result=Outcome.ACTIVE;
    }
}
