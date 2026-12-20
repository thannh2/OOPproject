import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.MatchConfig;
import src.combat.*;
import src.input.InputFrame;
import static src.combat.FighterDef.*;

class MoveSetTest {
    static InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    static MatchEngine game(FighterDef first,FighterDef second,boolean modern) {
        var g=new MatchEngine(first,second,RuleSet.CLASSIC,modern);
        g.p1.y=g.p2.y=Motion.FLOOR;
        g.p1.x=100;
        g.p2.x=500;
        return g;
    }
    static void idle(MatchEngine g,int ticks) { for(int i=0;i<ticks;i++) g.step(InputFrame.EMPTY,InputFrame.EMPTY); }

    @Test void sameKitInEveryMode() {
        for (var f:FighterDef.values()) {
            var m=MoveSet.of(f);
            assertSame(m,game(f,f,false).p1.moves);
            assertSame(m,game(f,f,true).p2.moves);
            assertArrayEquals(f==BEERUS?new int[]{15,5,60,30,30,18}:f==ANDROID18?new int[]{15,5,60,1,30,5}:f==NAPPA?new int[]{15,5,60,18,30,9}:f==KAME_SENNIN?new int[]{15,2,60,15,15,0}:f==BUU?new int[]{15,2,60,44,44,0}:f==CELL?new int[]{15,5,60,60,60,25}:f==FRIEZA?new int[]{25,4,60,1,1,6}:f==VEGETA?new int[]{20,4,30,30,54,5}:f==PICCOLO?new int[]{15,5,60,60,74,9}:f==GOHAN?new int[]{15,5,60,10,12,5}:new int[]{15,5,60,24,45,6},
                    new int[]{m.shotSpeed(),m.shotDamage(),m.shotCooldown(),m.beamStart(),m.beamEnd(),m.beamDamage()});
        }
    }

    @Test void signatures() {
        var goku=MoveSet.of(GOKU);
        assertEquals(24,goku.beamStart());
        assertEquals(6,goku.beamDamage());
        var vegeta=MoveSet.of(VEGETA);
        assertEquals(30,vegeta.shotCooldown());
        assertEquals(20,vegeta.shotSpeed());
        assertEquals(30,vegeta.beamStart());
        assertEquals(54,vegeta.beamEnd());
    }

    @Test void beamWindowFollowsMoveSet() {
        for (boolean modern:new boolean[]{true,false}) {
            int start=24;
            var g=game(GOKU,VEGETA,modern);
            g.p1.ki=Tuning.KI_MAX;
            g.step(press(InputFrame.Button.BEAM),InputFrame.EMPTY);
            idle(g,start-2);
            assertFalse(g.beams[0].active,"tick "+g.tick);
            idle(g,1);
            assertTrue(g.beams[0].active,"tick "+g.tick);
            assertEquals(start,g.beams[0].start);
        }
    }

    @Test void oneHitPerPulse() {
        var g=game(GOKU,VEGETA,true);
        g.p1.ki=Tuning.KI_MAX;
        g.step(press(InputFrame.Button.BEAM),InputFrame.EMPTY);
        idle(g,70);
        assertEquals(100-8*8,g.p2.hp);
    }

    @Test void vegetaShotDamageAndCooldown() {
        var g=game(VEGETA,GOKU,true);
        g.step(press(InputFrame.Button.SHOT),InputFrame.EMPTY);
        assertEquals(30,g.p1.skillCooldown);
        idle(g,40);
        assertEquals(95,g.p2.hp);
    }

    @Test void mirrorBothSeats() {
        for (var f:FighterDef.values()) {
            var g=game(f,f,true);
            g.p2.x=1000;
            g.p2.direction=-1;
            g.step(press(InputFrame.Button.SHOT),press(InputFrame.Button.SHOT));
            idle(g,80);
            assertEquals(g.p1.hp,g.p2.hp,f.id);
            assertEquals(f.maxHp()-(f==BEERUS || f==NAPPA || f==ANDROID18?4:Tuning.scale(MoveSet.of(f).shotDamage(),g.p1.stamina)),g.p1.hp,f.id);
        }
    }

    @Test void classicUsesFighterKit() {
        assertSame(MoveSet.of(GOKU),MatchConfig.DEFAULT.newMatch().p1.moves);
        assertFalse(MatchConfig.DEFAULT.modern());
        var modern=MatchConfig.DEFAULT.withModern(true).withRules(RuleSet.CLASSIC).withMode(MatchConfig.Mode.CPU_EASY);
        assertTrue(modern.modern());
        assertInstanceOf(MoveSet.Goku.class,modern.newMatch().p1.moves);
        assertInstanceOf(MoveSet.Vegeta.class,modern.newMatch().p2.moves);
    }
}
