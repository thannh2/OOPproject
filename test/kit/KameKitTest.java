package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class KameKitTest {
    final MatchEngine game=new MatchEngine(KAME_SENNIN,FRIEZA);
    final FighterState self=game.p1, foe=game.p2;

    KameKitTest() {
        self.y=foe.y=Motion.FLOOR;
        self.stamina=foe.stamina=500;
        foe.x=self.x+220;
        self.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    @Test void wideParryWindow() {
        foe.x=self.x+48;
        var guard=new InputFrame(0,Set.of(),Set.of(),true);
        game.step(EMPTY,press(KICK));
        for(int i=0;i<12;i++) game.step(guard,EMPTY);
        assertEquals(20,foe.stun);
        assertEquals(90,self.hp);
    }

    @Test void senzuLostOnHit() {
        self.hp=55;
        foe.ki=50;
        game.step(press(SKILL),EMPTY);
        waitTicks(58);
        foe.stamina=500;
        game.step(EMPTY,press(SKILL));
        waitTicks(65);
        assertEquals(49,self.hp);
        assertEquals(65,self.ki);
    }

    @Test void senzuCompletesAndCaps() {
        self.hp=55;
        self.stamina=200;
        game.step(press(SKILL),EMPTY);
        waitTicks(58);
        assertEquals(55,self.hp);
        assertEquals(50,self.ki);
        game.step(EMPTY,EMPTY);
        assertEquals(80,self.hp);
        assertEquals(700,self.stamina);
        game.step(press(SKILL),EMPTY);
        waitTicks(59);
        assertEquals(90,self.hp);
        assertEquals(1000,self.stamina);
    }

    void seal() {
        foe.ki=100;
        game.step(press(BEAM),EMPTY);
        waitTicks(self.moves.beamStart()-1);
        assertEquals(260,game.beams[0].length);
        assertEquals(0,self.ki);
    }

    @Test void mafubaDrainsKiAndSilences() {
        seal();
        assertEquals(0,foe.ki);
        assertTrue(foe.has(Effect.Kind.SILENCE));
        foe.ki=100;
        for(int i=0;i<480;i++) game.step(EMPTY,press(i%2==0?SKILL:BEAM));
        assertEquals(100,foe.ki);
        assertFalse(foe.has(Effect.Kind.SILENCE));
        game.step(EMPTY,press(SKILL));
        assertEquals(50,foe.ki);
    }

    @Test void roundEndsSilence() {
        var round=new MatchEngine(FRIEZA,KAME_SENNIN,RuleSet.ROUNDS);
        round.p1.add(new Effect(Effect.Kind.SILENCE,480));
        round.tick=RoundController.LIMIT-1;
        round.step(EMPTY,EMPTY);
        assertFalse(round.p1.has(Effect.Kind.SILENCE));
    }

    @Test void guardStopsMafuba() {
        var guard=new InputFrame(0,Set.of(),Set.of(),true);
        foe.ki=100;
        game.step(press(BEAM),guard);
        for(int i=1;i<15;i++) game.step(EMPTY,guard);
        assertFalse(foe.has(Effect.Kind.SILENCE));
        assertEquals(100,foe.ki);
        assertTrue(foe.stamina<450);
    }

    @Test void senzuLostToPunch() {
        foe.x=self.x+48;
        self.hp=60;
        game.step(press(SKILL),press(PUNCH));
        waitTicks(60);
        assertEquals(56,self.hp);
    }

    @Test void cpuChoosesBothSkills() {
        assertEquals(BEAM,self.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        self.hp=50;
        self.ki=50;
        foe.x=self.x+500;
        assertEquals(SKILL,self.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
    }

    @Test void outOfRange() {
        foe.x=self.x+500;
        seal();
        assertEquals(100,foe.ki);
        assertFalse(foe.has(Effect.Kind.SILENCE));
    }
}
