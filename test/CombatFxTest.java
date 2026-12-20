import org.junit.jupiter.api.Test;
import src.combat.*;
import src.input.InputFrame;
import src.render.*;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class CombatFxTest {
    @Test void missGuardAndImpact() {
        for(int distance:new int[]{200,60}) for(boolean guard:new boolean[]{false,true}) {
            var m=new MatchEngine(FighterDef.GOKU,FighterDef.GOKU,RuleSet.CLASSIC);
            m.p1.y=m.p2.y=Motion.FLOOR;
            m.p2.x=m.p1.x+distance;
            var fx=new FxTimeline(2,false);
            for(int i=0;i<11;i++) {
                var before=m.snapshot();
                m.step(i==0?new InputFrame(0,Set.of(InputFrame.Button.PUNCH),Set.of()):InputFrame.EMPTY,
                        new InputFrame(0,Set.of(),Set.of(),guard));
                for(var e:m.drainEvents()) fx.accept(e,before,m.snapshot());
            }
            if(distance==200) assertNull(fx.hit(2));
            else {
                var e=fx.hit(2);
                assertEquals(guard?GameEvent.Kind.BLOCK:GameEvent.Kind.HIT,e.kind());
                var normal=new Effects(false);
                var quiet=new Effects(true);
                normal.accept(e,m.snapshot(),m.snapshot());
                quiet.accept(e,m.snapshot(),m.snapshot());
                assertTrue(normal.shake(m.tick)!=0);
                assertEquals(0,quiet.shake(m.tick));
                assertEquals(1,e.seat());
                assertEquals(8,e.tick());
                assertTrue(e.x()>=m.p2.x+38 && e.x()<=m.p2.x+90);
            }
        }
    }
    @Test void fxChoiceReusesFighters() {
        var high=new IslandMatch(2,false);
        var off=high.withEffects(0,false);
        var quiet=off.withEffects(2,true);
        assertSame(high.fighters,off.fighters);
        assertSame(high.fighters,quiet.fighters);
        assertSame(high.portrait(1),quiet.portrait(1));
        assertTrue(quiet.reduced);
    }

    @Test void shotMuzzle() {
        for(int dir:new int[]{-1,1}) {
            var game=new MatchEngine(FighterDef.GOKU,FighterDef.GOKU,RuleSet.CLASSIC);
            game.p1.y=game.p2.y=Motion.FLOOR;
            game.p1.x=540;
            game.p1.direction=dir;
            game.step(new InputFrame(0,Set.of(InputFrame.Button.SHOT),Set.of()),InputFrame.EMPTY);
            var shot=game.shots[0].box();
            var launch=game.drainEvents().getFirst();
            assertEquals(GameEvent.Kind.LAUNCH,launch.kind());
            assertEquals(game.p1.x+64+55*dir,launch.x());
            assertEquals(game.p1.y+58,launch.y());
            assertEquals(22,(shot.x()+22-launch.x())*dir);
            assertTrue(launch.y()>=shot.y() && launch.y()<shot.y()+shot.height());
        }
        for(int i=0;i<3;i++) {
            var fx=new FxTimeline(i,true);
            assertFalse(fx.flash());
            assertEquals(0,fx.particles());
            assertEquals(0,new Effects(true).shake(1));
            assertEquals(new int[]{0,48,128}[i],new FxTimeline(i,false).particles());
        }
    }
}
