import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import static src.combat.Effect.Kind.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;

class EffectTest {
    private final MatchEngine game=new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
    private final FighterState a=game.p1,b=game.p2;
    private final InputFrame walk=new InputFrame(1,Set.of(),Set.of());

    EffectTest() {
        a.y=b.y=Motion.FLOOR;
        b.x=a.x+70;
        a.stamina=500;
    }

    private void attack(InputFrame.Button button,boolean guard,int ticks) {
        var defend=new InputFrame(0,Set.of(),Set.of(),guard);
        for(int i=0;i<ticks;i++)
            game.step(i==0?new InputFrame(0,Set.of(button),Set.of()):InputFrame.EMPTY,defend);
    }

    @Test void superSpeedsAndHits() {
        a.add(new Effect(SUPER,20));
        Motion.step(a,walk);
        assertEquals(114,a.x);
        attack(PUNCH,false,8);
        assertEquals(95,b.hp);
    }

    @Test void superFatigueOnExpire() {
        for(int stamina:new int[]{900,200,0}) {
            a.stamina=stamina;
            a.add(new Effect(SUPER,1));
            a.tickEffects();
            assertEquals(Math.min(stamina,300),a.stamina);
        }
    }

    @Test void fatigueCapsIdleOnExpiryTick() {
        for(int stamina:new int[]{900,200,0}) {
            a.stamina=stamina;
            a.add(new Effect(SUPER,1));
            Motion.step(a,InputFrame.EMPTY);
            assertEquals(Math.min(stamina,300),a.stamina);
            Motion.step(a,InputFrame.EMPTY);
            assertEquals(Math.min(stamina,300)+4,a.stamina);
        }
    }

    @Test void prideCrushesGuardAndHeals() {
        a.add(new Effect(PRIDE,60));
        attack(PUNCH,true,8);
        assertEquals(1000-16-160,b.stamina);
        a.hp=97;
        for(int i=0;i<4;i++) game.step(InputFrame.EMPTY,InputFrame.EMPTY);
        attack(PUNCH,false,8);
        assertEquals(99,a.hp);
        for(int i=0;i<4;i++) game.step(InputFrame.EMPTY,InputFrame.EMPTY);
        attack(PUNCH,false,8);
        assertEquals(100,a.hp);
    }

    @Test void prideTakesMoreDamage() {
        b.add(new Effect(PRIDE,20));
        attack(KICK,false,13);
        assertEquals(92,b.hp);
    }

    @Test void slowHalvesWalk() {
        a.add(new Effect(SLOW,2));
        Motion.step(a,walk);
        assertEquals(105,a.x);
    }

    @Test void sameKindRefreshes() {
        a.add(new Effect(SUPER,30));
        a.add(new Effect(SUPER,2));
        var frame=a.frame();
        a.tickEffects();
        assertTrue(a.has(SUPER));
        a.tickEffects();
        assertFalse(a.has(SUPER));
        assertEquals(Set.of(SUPER),frame.effects());
    }
}
