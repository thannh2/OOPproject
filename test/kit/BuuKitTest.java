package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class BuuKitTest {
    final MatchEngine game=new MatchEngine(BUU,FRIEZA);
    final FighterState buu=game.p1, foe=game.p2;

    BuuKitTest() {
        buu.y=foe.y=Motion.FLOOR;
        buu.stamina=foe.stamina=500;
        foe.x=buu.x+220;
        buu.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    void transform() {
        game.step(press(BEAM),EMPTY);
        waitTicks(43);
        assertEquals(0,buu.ki);
        assertEquals(450,game.beams[0].length);
        assertEquals(foe.fighter.maxHp(),foe.hp);
        assertTrue(foe.has(Effect.Kind.CANDY));
    }

    @Test void candyLocksInput() {
        transform();
        int x=foe.x;
        foe.ki=100;
        for(int i=0;i<90;i++) {
            game.step(EMPTY,new InputFrame(1,Set.of(PUNCH,SKILL,BEAM,JUMP),Set.of(),i%2==0));
            assertEquals(x,foe.x);
            assertTrue(foe.landed());
            assertEquals(100,foe.ki);
            assertFalse(foe.guard.guarding());
            assertEquals(i<89,foe.has(Effect.Kind.CANDY));
        }
        game.step(EMPTY,press(PUNCH));
        assertEquals(src.entity.Action.Punch,foe.action);
    }

    @Test void touchCandyHeals() {
        buu.hp=70;
        transform();
        var walk=new InputFrame(1,Set.of(),Set.of());
        for(int i=0;i<40;i++) game.step(walk,EMPTY);
        assertEquals(85,buu.hp);
        assertFalse(foe.has(Effect.Kind.CANDY));
    }

    @Test void secondSeatCanEatCandyButCannotRevive() {
        var mirror=new MatchEngine(GOKU,BUU);
        mirror.p1.y=mirror.p2.y=Motion.FLOOR;
        mirror.p1.x=mirror.p2.x-48;
        mirror.p2.hp=50;
        mirror.p1.add(new Effect(Effect.Kind.CANDY,90));
        mirror.step(EMPTY,EMPTY);
        assertEquals(65,mirror.p2.hp);
        assertFalse(mirror.p1.has(Effect.Kind.CANDY));
        mirror.p1.add(new Effect(Effect.Kind.CANDY,90));
        mirror.p2.hp=0;
        mirror.step(EMPTY,EMPTY);
        assertFalse(mirror.p1.has(Effect.Kind.CANDY));
        assertEquals(0,mirror.p2.hp);
    }

    @Test void survivalStartsFullAndCapsHealing() {
        var run=new src.app.SurvivalRun();
        run.prepare(game);
        assertEquals(120,buu.hp);
        buu.hp=110;
        foe.hp=0;
        run.resolve(game.snapshot());
        run.next();
        assertEquals(120,run.hp());
        run.restart();
        run.prepare(game);
        assertEquals(120,buu.hp);
    }

    @Test void cpuChoosesByRangeAndHealth() {
        assertEquals(BEAM,buu.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        buu.ki=50;
        foe.x=buu.x+500;
        assertNull(buu.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        buu.hp=90;
        assertEquals(SKILL,buu.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
    }

    @Test void guardStopsCandy() {
        game.step(press(BEAM),EMPTY);
        waitTicks(42);
        game.step(EMPTY,new InputFrame(0,Set.of(),Set.of(),true));
        assertFalse(foe.has(Effect.Kind.CANDY));
    }

    @Test void regenSelfStun() {
        assertEquals(120,buu.hp);
        assertEquals(8,buu.walkSpeed());
        buu.hp=70;
        game.step(press(SKILL),EMPTY);
        assertEquals(85,buu.hp);
        assertEquals(50,buu.ki);
        assertEquals(30,buu.stun);
        for(int i=0;i<30;i++) game.step(press(PUNCH),EMPTY);
        assertEquals(0,buu.stun);
        assertNotEquals(src.entity.Action.Punch,buu.action);
        game.step(press(PUNCH),EMPTY);
        assertEquals(src.entity.Action.Punch,buu.action);
    }

    @Test void healingCapsAtMax() {
        buu.hp=119;
        transform();
        foe.x=buu.x+48;
        waitTicks(40);
        assertEquals(120,buu.hp);
        buu.ki=50;
        game.step(press(SKILL),EMPTY);
        assertEquals(120,buu.hp);
        assertEquals(0,buu.ki);
    }

    @Test void roundEndsCandy() {
        var round=new MatchEngine(GOKU,BUU,RuleSet.ROUNDS);
        round.tick=RoundController.LIMIT-1;
        round.p1.add(new Effect(Effect.Kind.CANDY,90));
        round.step(EMPTY,EMPTY);
        assertFalse(round.p1.has(Effect.Kind.CANDY));
    }

    @Test void deathBeamInterruptsCandy() {
        foe.ki=50;
        game.step(press(BEAM),EMPTY);
        waitTicks(41);
        game.step(EMPTY,press(SKILL));
        assertEquals(21,buu.ki);
        assertEquals(Beam.Notice.INTERRUPTED,game.snapshot().beam1());
        waitTicks(2);
        assertFalse(foe.has(Effect.Kind.CANDY));
    }
}
