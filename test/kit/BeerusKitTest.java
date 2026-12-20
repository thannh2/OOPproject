package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class BeerusKitTest {
    final MatchEngine game=new MatchEngine(BEERUS,FRIEZA);
    final FighterState self=game.p1, foe=game.p2;

    BeerusKitTest() {
        self.y=foe.y=Motion.FLOOR;
        self.stamina=foe.stamina=500;
        foe.x=self.x+220;
        self.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    final InputFrame guard=new InputFrame(0,Set.of(),Set.of(),true);
    @Test void parryRestoresStamina() {
        assertEquals(95,self.hp);
        foe.x=self.x+60;
        game.step(guard,press(PUNCH));
        for(int i=1;i<8;i++) game.step(guard,EMPTY);
        assertEquals(500-7*2+200,self.stamina);
        assertTrue(foe.stun>0);
    }

    @Test void parryCapsAtMax() {
        self.stamina=990;
        foe.x=self.x+60;
        game.step(guard,press(PUNCH));
        for(int i=1;i<8;i++) game.step(guard,EMPTY);
        assertEquals(1000,self.stamina);
    }

    @Test void destructionOrbSlows() {
        game.step(press(SKILL),EMPTY);
        assertEquals(50,self.ki);
        assertEquals(6,self.ball.speed);
        for(int i=0;i<40 && self.ball.active;i++) waitTicks(1);
        assertEquals(78,foe.hp);
        waitTicks(89);
        assertTrue(foe.has(Effect.Kind.SLOW));
        waitTicks(1);
        assertFalse(foe.has(Effect.Kind.SLOW));
    }

    @Test void orbCanBeBlocked() {
        game.step(press(SKILL),guard);
        for(int i=0;i<40;i++) game.step(EMPTY,guard);
        assertTrue(foe.hp>78);
        assertFalse(foe.has(Effect.Kind.SLOW));
    }

    @Test void hakaiBlocksRegen() {
        foe.x=self.x+90;
        game.step(press(BEAM),guard);
        assertEquals(0,self.ki);
        for(int i=1;i<29;i++) game.step(EMPTY,guard);
        assertEquals(90,foe.hp);
        game.step(EMPTY,guard);
        assertEquals(72,foe.hp);
        int before=foe.stamina;
        waitTicks(300);
        assertEquals(before,foe.stamina);
        waitTicks(1);
        assertEquals(before+4,foe.stamina);
    }

    @Test void hakaiInterruptible() {
        foe.x=self.x+80;
        foe.ki=50;
        game.step(press(BEAM),EMPTY);
        waitTicks(27);
        game.step(EMPTY,press(SKILL));
        assertTrue(self.stun>0);
        waitTicks(40);
        assertEquals(90,foe.hp);
    }

    @Test void hakaiParryable() {
        foe.x=self.x+80;
        game.step(press(BEAM),EMPTY);
        waitTicks(28);
        game.step(EMPTY,guard);
        assertEquals(90,foe.hp);
        assertTrue(self.stun>0);
    }

    @Test void roundTimeoutClearsBothEffects() {
        var round=new MatchEngine(BEERUS,GOKU,RuleSet.ROUNDS);
        round.tick=RoundController.LIMIT-1;
        round.p2.add(new Effect(Effect.Kind.SLOW,90));
        round.p2.add(new Effect(Effect.Kind.NO_REGEN,300));
        round.step(EMPTY,EMPTY);
        assertFalse(round.p2.has(Effect.Kind.SLOW));
        assertFalse(round.p2.has(Effect.Kind.NO_REGEN));
    }

    @Test void hakaiMissesBeyondReach() {
        foe.x=self.x+91;
        game.step(press(BEAM),EMPTY);
        waitTicks(30);
        assertEquals(90,foe.hp);
    }
}
