package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.ai.Observation;
import src.combat.*;
import src.entity.Action;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class GohanKitTest {
    final MatchEngine game=new MatchEngine(GOHAN,VEGETA);
    final FighterState gohan=game.p1, other=game.p2;
    final InputFrame guard=new InputFrame(0,Set.of(),Set.of(),true);

    GohanKitTest() {
        gohan.y=other.y=Motion.FLOOR;
        other.x=400;
    }

    InputFrame press(InputFrame.Button button) { return new InputFrame(0,Set.of(button),Set.of()); }
    void idle(int ticks) { for(int i=0;i<ticks;i++) game.step(EMPTY,EMPTY); }
    void rage() {
        gohan.ki=100;
        game.step(press(BEAM),EMPTY);
        assertEquals(0,gohan.ki);
        assertEquals(Action.Buff,gohan.action);
    }

    private final src.render.FighterRenderer renderer=new src.render.FighterRenderer();

    private void expectSprite(String folder,String... poses) {
        var sprite=renderer.sprite(gohan.frame());
        for(String pose:poses)
            if(sprite==src.assets.AssetStore.image("/res/hd/"+folder+"/"+pose+".png")) return;
        fail("Unexpected "+gohan.action+" sprite for "+folder);
    }

    @Test void rageSpritesExpire() {
        expectSprite("gohan","idle","idle2");
        rage();
        expectSprite("gohan-ssj","buff");
        idle(479);
        expectSprite("gohan-ssj","idle","idle2");
        idle(1);
        expectSprite("gohan","idle","idle2");
    }

    @Test void mirroredMasenkoDuringRage() {
        rage();
        idle(19);
        gohan.x=other.x+300;
        gohan.direction=-1;
        gohan.ki=50;
        game.step(press(SKILL),EMPTY);
        idle(9);
        expectSprite("gohan-ssj","rkame3");
    }

    @Test void roundEndsDuringRage() {
        rage();
        idle(19);
        game.step(guard,EMPTY);
        expectSprite("gohan-ssj","guard");
        other.hp=0;
        idle(1);
        expectSprite("gohan","idle","idle2");
    }

    @Test void sixKiOnHit() {
        other.x=160;
        game.step(EMPTY,press(PUNCH));
        idle(7);
        assertEquals(6,gohan.ki);
        assertEquals(95,gohan.hp);
    }

    @Test void rageScalesWithMissingHp() {
        gohan.ki=99;
        game.step(press(BEAM),EMPTY);
        assertEquals(99,gohan.ki);
        assertEquals(Beam.Notice.LOW_KI,game.snapshot().beam1());
        rage();
        assertEquals(1,gohan.damageMul());
        gohan.hp=50;
        idle(479);
        assertEquals(1.4,gohan.damageMul(),1e-9);
        idle(1);
        assertEquals(1,gohan.damageMul());
    }

    @Test void rageIgnoresStun() {
        rage();
        other.ki=100;
        game.step(EMPTY,press(BEAM));
        idle(29);
        assertTrue(gohan.hp<100);
        assertEquals(0,gohan.stun);
        game.step(press(PUNCH),EMPTY);
        assertEquals(Action.Punch,gohan.action);
    }

    @Test void rageStillLosesGuard() {
        rage();
        idle(19);
        gohan.stamina=1;
        game.step(guard,EMPTY);
        assertTrue(gohan.guard.broken());
        assertEquals(0,gohan.stun);
    }

    @Test void rageResistsParry() {
        rage();
        idle(19);
        other.x=160;
        game.step(press(PUNCH),EMPTY);
        idle(6);
        game.step(EMPTY,guard);
        assertEquals(10,other.ki);
        assertEquals(0,gohan.stun);
    }

    @Test void masenkoShortRange() {
        other.x=gohan.x+120+500-38;
        gohan.ki=50;
        game.step(press(SKILL),EMPTY);
        idle(9);
        assertEquals(500,game.beams[0].box().width());
        assertEquals(100,other.hp);
        assertFalse(game.beams[0].box().overlaps(MoveDef.hurt(other)));
        other.x--;
        assertTrue(game.beams[0].box().overlaps(MoveDef.hurt(other)));
    }

    @Test void masenkoCostChargePulseAndSlow() {
        gohan.ki=49;
        game.step(press(SKILL),EMPTY);
        assertEquals(49,gohan.ki);
        assertEquals(Beam.Notice.LOW_KI,game.snapshot().beam1());
        gohan.ki=50;
        gohan.stamina=500;
        game.step(press(SKILL),EMPTY);
        assertEquals(0,gohan.ki);
        idle(8);
        assertFalse(game.beams[0].active);
        assertEquals(100,other.hp);
        idle(1);
        assertTrue(game.beams[0].pulse());
        assertEquals(95,other.hp);
        assertEquals(120,other.frame().timers().get(Effect.Kind.SLOW));
        idle(2);
        assertEquals(95,other.hp);
        idle(1);
        assertFalse(game.beams[0].active);
        assertEquals(95,other.hp);
    }

    @Test void masenkoBlockedDoesNotSlow() {
        gohan.ki=50;
        for(int i=0;i<10;i++) game.step(i==0?press(SKILL):EMPTY,guard);
        assertEquals(99,other.hp);
        assertEquals(3,other.ki);
        assertFalse(other.has(Effect.Kind.SLOW));
    }

    @Test void trainingDistinguishesRageFromBeam() {
        var training=new src.training.TrainingSession();
        gohan.ki=100;
        training.step(game,press(BEAM));
        assertEquals("S2",training.history().get(0));
        assertFalse(training.done(src.training.TrainingSession.Lesson.BEAM));
    }

    @Test void masenkoHitsAtLastPixelFacingLeft() {
        var mirror=new MatchEngine(VEGETA,GOHAN);
        mirror.p1.y=mirror.p2.y=Motion.FLOOR;
        mirror.p1.x=mirror.p2.x-581;
        mirror.p2.ki=50;
        for(int i=0;i<10;i++) mirror.step(EMPTY,i==0?press(SKILL):EMPTY);
        assertEquals(mirror.p2.x+8-500,mirror.beams[1].box().x());
        assertTrue(mirror.p1.has(Effect.Kind.SLOW));
    }

    @Test void cpuChoosesSkills() {
        gohan.ki=50;
        assertEquals(SKILL,gohan.kit.cpuWants(Observation.forSeat(game,1)));
        other.x=1000;
        assertNull(gohan.kit.cpuWants(Observation.forSeat(game,1)));
        gohan.ki=100;
        gohan.hp=40;
        assertEquals(BEAM,gohan.kit.cpuWants(Observation.forSeat(game,1)));
    }
}
