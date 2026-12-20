package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class PiccoloKitTest {
    final MatchEngine game=new MatchEngine(PICCOLO,GOKU);
    final FighterState p=game.p1, target=game.p2;
    PiccoloKitTest() { p.y=target.y=Motion.FLOOR; }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void idle(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }

    @Test void longerPunchReach() {
        for(int d:new int[]{-1,1}) {
            p.direction=d;
            target.x=p.x+d*104;
            assertTrue(MoveDef.canReach(p.frame(),target.frame()));
            assertFalse(MoveDef.canReach(p.frame(),target.frame(),src.entity.Action.Kick));
            target.x+=d;
            assertFalse(MoveDef.canReach(p.frame(),target.frame()));
        }
        target.x=204;
        game.step(press(PUNCH),EMPTY);
        idle(7);
        assertEquals(95,target.hp);
    }

    @Test void cpuChoosesSafeRegenOrUltimate() {
        p.ki=50;
        p.hp=70;
        assertEquals(SKILL,p.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        target.x=180;
        assertNull(p.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        p.ki=100;
        assertEquals(BEAM,p.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
    }

    @Test void regenTimingSpeedAndCap() {
        p.hp=50;
        p.ki=50;
        game.step(press(SKILL),EMPTY);
        assertEquals(0,p.ki);
        assertEquals(5,p.walkSpeed());
        idle(5);
        assertEquals(50,p.hp);
        idle(1);
        assertEquals(51,p.hp);
        idle(114);
        assertEquals(70,p.hp);
        assertEquals(10,p.walkSpeed());
        p.hp=99;
        p.ki=50;
        game.step(press(SKILL),EMPTY);
        idle(120);
        assertEquals(100,p.hp);
    }

    @Test void regenCancelsOnHit() {
        target.x=160;
        p.hp=50;
        p.ki=50;
        game.step(press(SKILL),press(PUNCH));
        idle(7);
        assertEquals(46,p.hp);
        assertEquals(10,p.walkSpeed());
        idle(120);
        assertEquals(46,p.hp);
    }

    @Test void cannotCastBelowCost() {
        p.ki=49;
        game.step(press(SKILL),EMPTY);
        assertEquals(49,p.ki);
        assertFalse(p.has(Effect.Kind.REGEN));
        p.ki=99;
        game.step(press(BEAM),EMPTY);
        assertEquals(99,p.ki);
        assertEquals(Beam.Notice.LOW_KI,game.snapshot().beam1());
    }

    @Test void makankoPiercesGuard() {
        var guard=new InputFrame(0,Set.of(),Set.of(),true);
        p.ki=100;
        p.stamina=500;
        game.step(press(BEAM),guard);
        assertEquals(0,p.ki);
        for(int i=1;i<59;i++) game.step(EMPTY,guard);
        assertFalse(game.beams[0].active);
        assertTrue(target.guard.guarding());
        game.step(EMPTY,guard);
        assertEquals(30,game.beams[0].box().height());
        assertEquals(91,target.hp);
        idle(3);
        assertEquals(82,target.hp);
    }

    @Test void makankoInterruptedDuringCharge() {
        target.x=160;
        p.ki=100;
        game.step(press(BEAM),press(PUNCH));
        idle(7);
        assertEquals(Beam.Notice.INTERRUPTED,game.snapshot().beam1());
        idle(90);
        assertEquals(100,target.hp);
    }
}
