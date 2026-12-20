import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.entity.Action;
import src.input.InputFrame;
import static src.combat.FighterDef.*;
import static src.combat.Effect.Kind.*;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import java.util.Set;

class KitTest {
    private final MatchEngine game=new MatchEngine(GOKU,VEGETA);
    private final InputFrame skill=new InputFrame(0,Set.of(SKILL),Set.of());
    private final InputFrame beam=new InputFrame(0,Set.of(BEAM),Set.of());
    private final InputFrame guard=new InputFrame(0,Set.of(),Set.of(),true);

    KitTest() { game.p1.y=game.p2.y=Motion.FLOOR; }

    @Test void skillNeedsFiftyKi() {
        assertSame(Kit.GOHAN,Kit.of(GOHAN));
        game.p1.ki=49;
        game.step(skill,EMPTY);
        assertEquals(49,game.p1.ki);
        assertFalse(game.p1.has(SUPER));
        game.p1.ki=50;
        game.step(skill,EMPTY);
        assertEquals(0,game.p1.ki);
        assertTrue(game.p1.has(SUPER));
        for(int i=1;i<20;i++) game.step(EMPTY,EMPTY);
        assertEquals(Action.Buff,game.p1.action);
        game.step(EMPTY,EMPTY);
        assertEquals(Action.Idle,game.p1.action);
    }

    @Test void ultimateNeedsFullKi() {
        game.p1.ki=99;
        game.step(beam,EMPTY);
        assertEquals(Beam.Notice.LOW_KI,game.snapshot().beam1());
        assertEquals(Action.Idle,game.p1.action);
        assertEquals(99,game.p1.ki);
    }

    private void cast(boolean flash,InputFrame defend) {
        var caster=flash?game.p2:game.p1;
        caster.ki=100;
        caster.stamina=500;
        for(int i=0;i<(flash?30:24);i++) {
            var input=i==0?beam:EMPTY;
            game.step(flash?defend:input,flash?input:defend);
        }
        assertEquals(flash?100:70,game.beams[flash?1:0].box().height());
    }

    @Test void kameSlowsOnHit() {
        cast(false,EMPTY);
        assertTrue(game.p2.has(SLOW));
        for(int i=1;i<120;i++) game.p2.tickEffects();
        assertTrue(game.p2.has(SLOW));
        game.p2.tickEffects();
        assertFalse(game.p2.has(SLOW));
    }

    @Test void kamePiercesHalfWhenBlocked() {
        cast(false,guard);
        assertEquals(97,game.p2.hp);
        assertFalse(game.p2.has(SLOW));
    }

    @Test void finalFlashStunsOnFirstPulse() {
        cast(true,EMPTY);
        assertEquals(95,game.p1.hp);
        assertEquals(45,game.p1.stun);
        for(int i=0;i<3;i++) game.step(EMPTY,EMPTY);
        assertEquals(42,game.p1.stun);
    }

    @Test void finalFlashBreaksGuard() {
        cast(true,guard);
        assertTrue(game.p1.guard.broken());
        assertEquals(60,game.p1.stun);
        assertEquals(1,game.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.GUARD_BREAK).count());
    }

    @Test void vegetaPrideActivates() {
        game.p2.ki=50;
        game.step(EMPTY,skill);
        assertEquals(0,game.p2.ki);
        for(int i=1;i<360;i++) game.step(EMPTY,EMPTY);
        assertTrue(game.p2.has(PRIDE));
        game.step(EMPTY,EMPTY);
        assertFalse(game.p2.has(PRIDE));
    }

    @Test void vegetaKickStacksWithPride() {
        game.p2.x=160;
        game.p2.add(new Effect(PRIDE,30));
        for(int i=0;i<13;i++) game.step(guard,i==0?new InputFrame(0,Set.of(KICK),Set.of()):EMPTY);
        assertEquals(1000-26-400,game.p1.stamina);
    }

    @Test void superExpiresAtZeroWithoutUnderflow() {
        game.p1.ki=50;
        game.step(skill,EMPTY);
        for(int i=1;i<360;i++) game.step(EMPTY,EMPTY);
        assertTrue(game.p1.has(SUPER));
        game.p1.stamina=0;
        game.step(EMPTY,EMPTY);
        assertFalse(game.p1.has(SUPER));
        assertEquals(0,game.p1.stamina);
    }

    @Test void flashMissedFirstPulseDoesNotStunForFortyFive() {
        game.p1.y=100;
        game.p1.velY=-20;
        cast(true,EMPTY);
        assertEquals(100,game.p1.hp);
        game.p1.y=Motion.FLOOR;
        game.p1.velY=0;
        for(int i=0;i<3;i++) game.step(EMPTY,EMPTY);
        assertEquals(95,game.p1.hp);
        assertEquals(9,game.p1.stun);
    }

    @Test void fullKiAfterRejectionShowsCurrentBlocker() {
        game.step(beam,EMPTY);
        assertEquals(Beam.Notice.LOW_KI,game.snapshot().beam1());
        game.p1.ki=100;
        game.step(guard,EMPTY);
        assertEquals(Beam.Notice.GUARD,game.snapshot().beam1());
    }
}
