import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import java.util.Set;
import static src.input.InputFrame.Button.*;

class HitResolverTest {
    private final InputFrame punch = new InputFrame(0,Set.of(PUNCH),Set.of());
    private final InputFrame idle = InputFrame.EMPTY;
    private MatchEngine pair() {
        var m = new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
        m.p1.x=300;
        m.p2.x=370;
        m.p1.y=m.p2.y=535;
        return m;
    }
    @Test void simultaneousKO() {
        var m=pair();
        m.p1.hp=m.p2.hp=5;
        m.step(punch,punch);
        for(int i=0;i<12;i++) m.step(idle,idle);
        assertEquals(0,m.p1.hp);
        assertEquals(0,m.p2.hp);
        assertEquals(MatchEngine.Outcome.DRAW,m.outcome());
    }
    @Test void edgesAndMirror() {
        var box = new Box(0,0,4,4);
        assertFalse(new Box(1,1,0,0).overlaps(box));
        assertFalse(box.overlaps(new Box(4,0,2,2)));
        assertTrue(box.overlaps(new Box(3,3,2,2)));
        var m=pair();
        m.step(punch,punch);
        for(int i=0;i<12;i++) m.step(idle,idle);
        assertEquals(95,m.p1.hp);
        assertEquals(95,m.p2.hp);
    }
    @Test void oneHitEvenWhileWalkingEitherSide() {
        for(boolean swap : new boolean[]{true,false}) {
            var m=pair();
            var victim=swap ? m.p1 : m.p2;
            m.step(swap?idle:punch,swap?punch:idle);
            for(int i=0;i<6;i++) m.step(idle,idle);
            assertEquals(100,victim.hp);
            var walk=new InputFrame(swap?1:-1,Set.of(),Set.of());
            m.step(swap?walk:idle,swap?idle:walk);
            assertEquals(95,victim.hp);
            assertEquals(4,victim.ki);
            for(int i=0;i<15;i++) m.step(idle,idle);
            assertEquals(95,victim.hp);
        }
    }
    @Test void lateContact() {
        var m=pair();
        m.p2.x=400;
        m.step(punch,idle);
        for(int i=0;i<7;i++) m.step(idle,idle);
        assertEquals(100,m.p2.hp);
        m.p2.x=370;
        m.step(idle,idle);
        assertEquals(95,m.p2.hp);
    }
    private MatchEngine strike(InputFrame.Button b,int stamina) {
        var m=pair();
        m.p1.stamina=stamina;
        m.step(new InputFrame(0,Set.of(b),Set.of()),idle);
        for(int i=1;i<13;i++) m.step(idle,idle);
        return m;
    }
    @Test void punchDealsFourKickSeven() {
        assertEquals(96,strike(PUNCH,500).p2.hp);
        assertEquals(93,strike(KICK,500).p2.hp);
    }
    @Test void strongStaminaHitsHarder() {
        var m=strike(PUNCH,1000);
        assertEquals(95,m.p2.hp);
        assertEquals(1,m.snapshot().hits1());
        assertEquals(96,strike(PUNCH,749).p2.hp);
    }
    @Test void attackerAndVictimGainKi() {
        for(var b:Set.of(PUNCH,KICK,SHOT)) {
            var m=strike(b,500);
            assertEquals(b==PUNCH?6:b==KICK?9:5,m.p1.ki);
            assertEquals(4,m.p2.ki);
        }
    }
}
