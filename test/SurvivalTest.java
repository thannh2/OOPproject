import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.ai.Observation;
import src.app.*;
import src.combat.*;
import src.combat.MatchEngine.Outcome;

class SurvivalTest {
    static final MatchConfig CONFIG=new MatchConfig(FighterDef.GOKU,FighterDef.VEGETA,MatchConfig.StageId.MAP3,
            RuleSet.CLASSIC,MatchConfig.Mode.SURVIVAL,true);

    static MatchSnapshot at(SurvivalRun run,long tick,int first,int second) {
        var game=CONFIG.newMatch();
        run.prepare(game);
        game.tick=tick;
        if (first>=0) game.p1.hp=first;
        game.p2.hp=second;
        return game.snapshot();
    }

    @Test void carriesAndHeals() {
        var run=new SurvivalRun();
        assertEquals(Outcome.P1,run.resolve(at(run,300,50,0)));
        assertEquals(70,run.hp());
        run.next();
        assertEquals(70,at(run,1,-1,100).p1().hp());
        run.resolve(at(run,300,95,0));
        assertEquals(100,run.hp());
    }

    @Test void winAdvancesLossEnds() {
        var run=new SurvivalRun();
        run.resolve(at(run,300,80,0));
        assertEquals(1,run.wins());
        run.next();
        assertEquals(2,run.round());
        assertEquals(Outcome.P2,run.resolve(at(run,300,0,40)));
        assertTrue(run.over());
        assertEquals(1,run.wins());
        assertThrows(IllegalStateException.class,run::next);
    }

    @Test void nextNeedsAResult() {
        assertThrows(IllegalStateException.class,new SurvivalRun()::next);
    }

    @Test void timeoutComparesHp() {
        var run=new SurvivalRun();
        assertEquals(Outcome.ACTIVE,run.resolve(at(run,RoundController.LIMIT-1,40,30)));
        assertEquals(Outcome.P1,run.resolve(at(run,RoundController.LIMIT,40,30)));
        run.next();
        assertEquals(Outcome.DRAW,run.resolve(at(run,RoundController.LIMIT,30,30)));
        assertTrue(run.over());
    }

    @Test void koBeatsTimeoutAndResolvesOnce() {
        var run=new SurvivalRun();
        var frame=at(run,RoundController.LIMIT,10,0);
        assertEquals(Outcome.P1,run.resolve(frame));
        assertEquals(Outcome.P1,run.resolve(frame));
        assertEquals(1,run.wins());
        assertEquals(30,run.hp());
    }

    @Test void reactionRamps() {
        var run=new SurvivalRun();
        int[] expected={24,21,18,15,12,9,8,8};
        for (int i=0;i<expected.length;i++) {
            assertEquals(expected[i],run.reaction(),"round "+run.round());
            assertEquals(run.round(),run.seed());
            run.resolve(at(run,300,100,0));
            run.next();
        }
    }

    @Test void sameSeedSameCpu() {
        var run=new SurvivalRun();
        var a=run.cpu();
        var b=run.cpu();
        var game=CONFIG.newMatch();
        for (int i=0;i<200;i++) {
            var view=Observation.forSeat(game,2);
            assertEquals(a.decide(view),b.decide(view),"decision "+i);
            game.p2.x=(game.p2.x+37)%1100;
        }
    }

    @Test void restartKeepsBest() {
        var run=new SurvivalRun();
        for (int i=0;i<2;i++) { run.resolve(at(run,300,100,0)); run.next(); }
        run.resolve(at(run,300,0,50));
        run.restart();
        assertEquals(1,run.round());
        assertEquals(100,run.hp());
        assertEquals(0,run.wins());
        assertEquals(2,run.best());
        assertFalse(run.over());
    }

    @Test void classicAfterSurvival() {
        var run=new SurvivalRun();
        run.resolve(at(run,300,20,0));
        var classic=MatchConfig.DEFAULT.newMatch();
        assertEquals(100,classic.p1.hp);
        assertSame(MoveSet.of(FighterDef.GOKU),classic.p1.moves);
        assertFalse(MatchConfig.Mode.SURVIVAL.cpu());
    }

    @Test void firstRoundUsesStandard24Ticks() {
        var first=new SurvivalRun().cpu();
        var explicit=new src.ai.CpuController(1,24);
        var game=CONFIG.newMatch();
        for (int i=0;i<120;i++) {
            var view=Observation.forSeat(game,2);
            assertEquals(first.decide(view),explicit.decide(view));
        }
    }
}
