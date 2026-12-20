package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class FriezaKitTest {
    final MatchEngine game=new MatchEngine(FRIEZA,PICCOLO);
    final FighterState f=game.p1, target=game.p2;
    FriezaKitTest() {
        f.y=target.y=Motion.FLOOR;
        f.stamina=500;
        target.x=500;
    }
    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }

    @Test void fragileAndFast() {
        assertEquals(90,f.hp);
        new src.app.SurvivalRun().prepare(game);
        assertEquals(90,f.hp);
        f.hp=1;
        new src.training.TrainingSession().step(game,EMPTY);
        assertEquals(90,f.hp);
        game.step(press(SHOT),EMPTY);
        assertEquals(25,game.shots[0].speed);
    }

    @Test void cpuPicksBothSkills() {
        f.ki=49;
        assertNull(f.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        f.ki=50;
        assertEquals(SKILL,f.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        f.ki=100;
        assertEquals(BEAM,f.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
    }

    @Test void deathBeamInterruptsChannel() {
        target.hp=70;
        target.ki=50;
        game.step(EMPTY,press(SKILL));
        assertTrue(target.has(Effect.Kind.REGEN));
        f.ki=50;
        game.step(press(SKILL),EMPTY);
        assertFalse(target.has(Effect.Kind.REGEN));
        assertEquals(0,f.ki);
        assertEquals(64,target.hp);
        assertEquals(18,target.stun);
        assertEquals(900,game.beams[0].box().width());
        for(int i=0;i<65;i++) game.step(EMPTY,EMPTY);
        assertEquals(64,target.hp);
        target.ki=100;
        game.step(EMPTY,press(BEAM));
        f.ki=50;
        game.step(press(SKILL),EMPTY);
        assertEquals(Beam.Notice.INTERRUPTED,game.snapshot().beam2());
        for(int i=0;i<75;i++) game.step(EMPTY,EMPTY);
        assertEquals(90,f.hp);
    }

    @Test void beamCancelsMasenkoWithoutStunningRage() {
        var match=new MatchEngine(GOHAN,FRIEZA);
        match.p1.y=match.p2.y=Motion.FLOOR;
        match.p1.add(new Effect(Effect.Kind.RAGE,100));
        match.p1.ki=match.p2.ki=50;
        match.step(press(SKILL),EMPTY);
        match.step(EMPTY,press(SKILL));
        assertEquals(Beam.Notice.INTERRUPTED,match.snapshot().beam1());
        assertEquals(0,match.p1.stun);
        for(int i=0;i<15;i++) match.step(EMPTY,EMPTY);
        assertEquals(90,match.p2.hp);
    }

    @Test void ballSizeSpeedAndCost() {
        f.ki=99;
        game.step(press(BEAM),EMPTY);
        assertFalse(f.ball.active);
        assertEquals(99,f.ki);
        f.ki=100;
        game.step(press(BEAM),EMPTY);
        var box=f.ball.box();
        assertEquals(160,box.width());
        assertEquals(160,box.height());
        game.step(EMPTY,EMPTY);
        assertEquals(box.x()+4,f.ball.x);
        game.clearSkills();
        assertFalse(f.ball.active);
    }

    @Test void deathBallHalfThroughGuard() {
        f.ki=100;
        var guard=new InputFrame(0,Set.of(),Set.of(),true);
        game.step(press(BEAM),guard);
        assertEquals(0,f.ki);
        for(int i=0;i<100;i++) game.step(EMPTY,guard);
        assertEquals(90,target.hp);
        assertEquals(0,target.stun);
    }

    @Test void deathBallHitsOnce() {
        f.ki=100;
        game.step(press(BEAM),EMPTY);
        assertEquals(100,target.hp);
        for(int i=0;i<100 && target.hp==100;i++) game.step(EMPTY,EMPTY);
        assertEquals(80,target.hp);
        assertEquals(60,target.stun);
        for(int i=0;i<100;i++) game.step(EMPTY,EMPTY);
        assertEquals(80,target.hp);
    }

    @Test void jumpClearsDeathBall() {
        f.ki=100;
        game.step(press(BEAM),EMPTY);
        for(int i=0;i<12;i++) game.step(EMPTY,EMPTY);
        assertTrue(f.ball.active);
        var forward=new InputFrame(-1,Set.of(),Set.of());
        game.step(EMPTY,new InputFrame(-1,Set.of(JUMP),Set.of()));
        for(int i=0;i<40;i++) game.step(EMPTY,forward);
        assertTrue(target.landed());
        assertTrue(f.ball.x>MoveDef.hurt(target).x()+MoveDef.hurt(target).width());
        assertEquals(100,target.hp);
    }
}
