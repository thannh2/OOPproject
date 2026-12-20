package src.combat;

import src.combat.MatchEngine.Outcome;

/** One controller per series. A new engine supplies the clock for each round. */
public final class RoundController {
    public static final int LIMIT=60*60;
    private int first,second;
    private Outcome result=Outcome.ACTIVE;
    private boolean timeout;

    public int number() { return 1+first+second-(decisive()?1:0); }
    public String score() { return first+" – "+second; }
    public Outcome result() { return result; }
    public boolean finished() { return first==2 || second==2; }
    public String reason() { return timeout?"Hết giờ":"KO"; }
    public int seconds(long ticks) { return (int)Math.max(0,(LIMIT-ticks+59)/60); }
    private boolean decisive() { return result==Outcome.P1 || result==Outcome.P2; }

    public Outcome resolve(MatchSnapshot frame) {
        if (result!=Outcome.ACTIVE) return result;
        result=frame.outcome();
        if (result==Outcome.ACTIVE && frame.tick()>=LIMIT) {
            timeout=true;
            int difference=frame.p1().hp()-frame.p2().hp();
            result=difference==0 ? Outcome.DRAW : difference>0 ? Outcome.P1 : Outcome.P2;
        }
        if(result==Outcome.P1) first++;
        if(result==Outcome.P2) second++;
        return result;
    }

    public void next() {
        if (finished() || result==Outcome.ACTIVE) throw new IllegalStateException("Chưa thể chuyển hiệp");
        result=Outcome.ACTIVE;
        timeout=false;
    }
}
