import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.ai.CpuController;
import src.ai.Observation;
import src.combat.*;
import src.entity.Action;
import static src.combat.FighterDef.*;
import static src.combat.MatchEngine.Outcome.*;

class BalanceTest {
    private static final int MATCHES=200;

    @Test void everyCpuCanChooseItsFirstSkill() {
        for(var fighter:FighterDef.values()) {
            var game=new MatchEngine(fighter,GOKU);
            game.p1.ki=Tuning.SKILL_COST;
            game.p1.hp=fighter.maxHp()/2;
            game.p1.x=100;
            game.p2.x=180;
            var kit=Kit.of(fighter);
            var near=kit.cpuWants(Observation.forSeat(game,1));
            game.p2.x=900;
            var far=kit.cpuWants(Observation.forSeat(game,1));
            var skill=src.input.InputFrame.Button.SKILL;
            assertTrue(near==skill || far==skill,fighter.name());
        }
    }

    @Test void beerusDuels() {
        assertAll(() -> check(BEERUS,GOKU), () -> check(BEERUS,VEGETA),
                () -> check(BEERUS,GOHAN), () -> check(BEERUS,PICCOLO),
                () -> check(BEERUS,FRIEZA), () -> check(BEERUS,CELL),
                () -> check(BEERUS,BUU), () -> check(BEERUS,KAME_SENNIN),
                () -> check(BEERUS,NAPPA), () -> check(BEERUS,ANDROID18));
    }

    @Test void android18Duels() {
        assertAll(() -> check(ANDROID18,NAPPA), () -> check(ANDROID18,GOKU), () -> check(ANDROID18,VEGETA),
                () -> check(ANDROID18,GOHAN), () -> check(ANDROID18,PICCOLO),
                () -> check(ANDROID18,FRIEZA), () -> check(ANDROID18,CELL),
                () -> check(ANDROID18,BUU), () -> check(ANDROID18,KAME_SENNIN));
    }

    @Test void nappaDuels() {
        assertAll(() -> check(NAPPA,GOKU), () -> check(NAPPA,VEGETA),
                () -> check(NAPPA,GOHAN), () -> check(NAPPA,PICCOLO),
                () -> check(NAPPA,FRIEZA), () -> check(NAPPA,CELL),
                () -> check(NAPPA,BUU), () -> check(NAPPA,KAME_SENNIN));
    }

    @Test void normalDuels() {
        assertAll(() -> check(GOKU,GOKU), () -> check(GOKU,VEGETA), () -> check(VEGETA,VEGETA),
                () -> check(GOHAN,GOKU), () -> check(GOHAN,VEGETA),
                () -> check(PICCOLO,GOKU), () -> check(PICCOLO,VEGETA), () -> check(PICCOLO,GOHAN),
                () -> check(FRIEZA,GOKU), () -> check(FRIEZA,VEGETA),
                () -> check(FRIEZA,GOHAN), () -> check(FRIEZA,PICCOLO),
                () -> check(CELL,GOKU), () -> check(CELL,VEGETA), () -> check(CELL,GOHAN),
                () -> check(CELL,PICCOLO), () -> check(CELL,FRIEZA),
                () -> check(BUU,GOKU), () -> check(BUU,VEGETA), () -> check(BUU,GOHAN),
                () -> check(BUU,PICCOLO), () -> check(BUU,FRIEZA), () -> check(BUU,CELL),
                () -> check(KAME_SENNIN,GOKU), () -> check(KAME_SENNIN,VEGETA),
                () -> check(KAME_SENNIN,GOHAN), () -> check(KAME_SENNIN,PICCOLO),
                () -> check(KAME_SENNIN,FRIEZA), () -> check(KAME_SENNIN,CELL), () -> check(KAME_SENNIN,BUU));
    }

    private static void check(FighterDef first,FighterDef second) {
        int wins=0,losses=0,skills=0,breaks=0;
        long ticks=0;
        for(int i=0;i<MATCHES;i++) {
            boolean swap=i%2!=0;
            var game=swap ? new MatchEngine(second,first) : new MatchEngine(first,second);
            var left=new CpuController(2L*i,false);
            var right=new CpuController(2L*i+1,false);
            boolean used=false,broken=false;
            while(game.outcome()==ACTIVE) {
                if(game.tick>=600*Tuning.TICKS_PER_SECOND) fail("Trận chưa kết thúc "+first+"/"+second+" #"+i);
                game.step(left.decide(Observation.forSeat(game,1)),right.decide(Observation.forSeat(game,2)));
                used |= casting(game.p1) || casting(game.p2);
                for(var event:game.drainEvents()) broken |= event.kind()==GameEvent.Kind.GUARD_BREAK;
            }
            if(game.outcome()==(swap?P2:P1)) wins++;
            if(game.outcome()==(swap?P1:P2)) losses++;
            ticks+=game.tick;
            if(used) skills++;
            if(broken) breaks++;
        }
        double seconds=(double)ticks/MATCHES/Tuning.TICKS_PER_SECOND;
        String stats=first+"/"+second+" W/L/D="+wins+"/"+losses+"/"+(MATCHES-wins-losses)
                +" seconds="+seconds+" skillMatches="+skills+" breakMatches="+breaks;
        System.out.println(stats);
        if(first!=second) assertTrue(wins>=80 && wins<=120,stats);
        assertTrue(seconds>=30 && seconds<=120,stats);
        assertTrue(skills>=160,stats);
        assertTrue(breaks>0,stats);
    }

    private static boolean casting(FighterState fighter) {
        return fighter.action==Action.Buff || fighter.action==Action.Kame;
    }
}
