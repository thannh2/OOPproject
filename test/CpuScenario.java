import java.util.Set;
import src.ai.*;
import src.combat.*;
import src.input.InputFrame;

/** Classic, human on P1. React to the scene from 15 ticks ago. */
final class CpuScenario {
    private static final InputFrame PUNCH=new InputFrame(0,Set.of(InputFrame.Button.PUNCH),Set.of());
    private static final InputFrame RIGHT=new InputFrame(1,Set.of(),Set.of());
    private static final InputFrame LEFT=new InputFrame(-1,Set.of(),Set.of());

    enum Player { STILL, CONTINUOUS, BURST }
    record Result(long ticks,int hits,boolean ko,boolean humanWon) {}

    static Result play(boolean easy,Player player,boolean swap,long seed) {
        var game=swap ? new MatchEngine(FighterDef.VEGETA,FighterDef.GOKU)
                      : new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
        var cpu=new CpuController(seed,easy);
        var round=new RoundController();
        var delay=new InputFrame[15];
        long nextPunch=0;
        int taps=0;
        while(round.result()==MatchEngine.Outcome.ACTIVE) {
            var human=InputFrame.EMPTY;
            if(player!=Player.STILL) {
                int slot=(int)(game.tick%delay.length);
                var plan=delay[slot];
                var view=game.snapshot();
                delay[slot]=MoveDef.canReach(view.p1(),view.p2()) ? PUNCH :
                        view.p1().x()<view.p2().x() ? RIGHT : LEFT;
                if(plan==PUNCH) {
                    // Spread the 12-tick clock across seeds to avoid phase locking with Normal.
                    if(player==Player.CONTINUOUS) {
                        if((game.tick+seed)%12==0) human=PUNCH;
                    } else if(game.tick>=nextPunch) {
                        human=PUNCH;
                        nextPunch=game.tick+(++taps%2==0 ? 60 : 12);
                    }
                } else if(plan!=null) human=plan;
            }
            game.step(human,cpu.decide(Observation.forSeat(game,2)));
            round.resolve(game.snapshot());
        }
        return new Result(game.tick,game.snapshot().hits2(),game.p1.hp==0,round.result()==MatchEngine.Outcome.P1);
    }

    record Defense(int guards,int parries) {}

    static Defense incomingMelee(boolean easy,InputFrame.Button attack) {
        var cpu=new CpuController(123,easy);
        int guards=0,parries=0;
        for(int i=0;i<100;i++) {
            var m=new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p2.x=m.p1.x+60;
            m.step(new InputFrame(0,Set.of(attack),Set.of()),InputFrame.EMPTY);
            for(int t=1;t<(attack==InputFrame.Button.KICK?13:8);t++) m.step(InputFrame.EMPTY,cpu.decide(Observation.forSeat(m,2)));
            for(var event:m.drainEvents()) {
                if(event.targetSeat()==2 && event.blocked()) guards++;
                if(event.kind()==GameEvent.Kind.PARRY) parries++;
            }
        }
        return new Defense(guards,parries);
    }
}
