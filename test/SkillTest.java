import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import src.render.FighterRenderer;
import java.util.*;
import static src.input.InputFrame.Button.*;

class SkillTest {
    private final MatchEngine m = new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA);
    private final InputFrame beam = new InputFrame(0, Set.of(BEAM), Set.of(BEAM));
    private final InputFrame held = new InputFrame(0, Set.of(), Set.of(BEAM));
    private final InputFrame idle = InputFrame.EMPTY;
    SkillTest() { m.p1.y = m.p2.y = 535; }

    @Test void projectile() {
        var b = new Projectile();
        b.launch(100,50,1);
        b.step();
        assertEquals(115,b.x);
        assertEquals(171,b.box().x());
        b.launch(100,50,-1);
        b.step();
        assertEquals(85,b.box().x());
        for(int i=0;i<20;i++) b.step();
        assertFalse(b.active);
        assertEquals(Box.EMPTY,b.box());
    }
    @Test void payOnceAndResetPerCast() {
        m.p1.ki=99;
        m.step(beam,idle);
        assertEquals(99,m.p1.ki);
        assertTrue(m.drainEvents().isEmpty());
        for (int i=1;i<=2;i++) {
            m.p1.ki=100;
            m.step(beam,idle);
            assertEquals(0,m.p1.ki);
            for(int j=1;j<120;j++) m.step(held,idle);
            assertEquals(1,m.drainEvents().stream().filter(e -> e.sound().equals("kame")).count());
            assertEquals(Math.max(0,100-64*i),m.p2.hp);
            assertFalse(m.beams[0].active);
        }
    }
    @Test void releaseAndDodge() {
        m.p1.ki=100;
        m.step(beam,idle);
        for(int i=2;i<=23;i++) m.step(idle,idle);
        assertEquals(100,m.p2.hp);
        m.step(idle,idle);
        assertEquals(92,m.p2.hp);
        m.p2.y=200;
        for(int i=25;i<=45;i++) m.step(idle,idle);
        assertTrue(m.p2.hp>50);
    }
    @Test void fourFramesBothDirections() {
        var r = new FighterRenderer();
        for (var f : FighterDef.values()) for (int dir : new int[]{-1,1}) {
            var images = new HashSet<>();
            for (int age : new int[]{1,16,31,46}) {
                var picture = r.sprite(new FrameState(f,0,0,dir,100,0,Tuning.STAMINA_MAX,src.entity.Action.Kame,age));
                assertNotNull(picture);
                images.add(picture);
            }
            assertEquals(4,images.size());
        }
    }
    @Test void shotCooldownAndSingleHit() {
        var shot = new InputFrame(0, Set.of(SHOT), Set.of(SHOT));
        m.p2.x=400;
        for (int i=0;i<60;i++) m.step(shot,idle);
        assertEquals(94,m.p2.hp);
        assertFalse(m.shots[0].active);
        assertEquals(1,m.drainEvents().stream().filter(e -> e.sound().equals("kiBlast")).count());
        m.step(shot,idle);
        assertTrue(m.shots[0].active);
    }
    @Test void occupiedShotDoesNotSpendCooldown() {
        var shot = new InputFrame(0, Set.of(SHOT), Set.of(SHOT));
        m.p1.x=0;
        m.p2.x=1152;
        m.step(shot,idle);
        for(int i=1;i<60;i++) m.step(idle,idle);
        assertTrue(m.shots[0].active);
        m.step(shot,idle);
        assertEquals(0,m.p1.skillCooldown);
        assertEquals(src.entity.Action.Idle,m.p1.action);
        for(int i=0;i<40 && m.shots[0].active;i++) m.step(idle,idle);
        assertFalse(m.shots[0].active);
        m.step(shot,idle);
        assertTrue(m.shots[0].active);
    }
    @Test void pointBlankBothDirections() {
        m.p1.x=300;
        m.p2.x=348;
        var shot = new InputFrame(0,Set.of(SHOT),Set.of(SHOT));
        m.step(shot,shot);
        assertEquals(95,m.p1.hp);
        assertEquals(94,m.p2.hp);
    }

    @Test void beamArtFitsBothHitboxes() {
        var renderer=new src.render.SkillRenderer();
        for(boolean flash:new boolean[]{false,true}) {
            var caster=flash?m.p2:m.p1;
            caster.action=src.entity.Action.Kame;
            caster.age=flash?30:24;
            var b=m.beams[flash?1:0];
            b.step(caster);
            var canvas=new java.awt.image.BufferedImage(1280,720,java.awt.image.BufferedImage.TYPE_INT_ARGB);
            var g=canvas.createGraphics();
            renderer.draw(g,m);
            g.dispose();
            assertEquals(0,canvas.getRGB(640,b.y-1));
            assertEquals(0,canvas.getRGB(640,b.y+b.height));
            assertNotEquals(0,canvas.getRGB(640,b.y+b.height/2));
            if(flash) assertNotEquals(0,canvas.getRGB(640,b.y+3*b.height/4));
            b.active=false;
        }
    }

    @Test void liveBeamStartsAtOutstretchedHands() {
        var renderer=new FighterRenderer();
        m.p1.add(new Effect(Effect.Kind.SUPER,360));
        m.p1.action=m.p2.action=src.entity.Action.Kame;
        m.p1.age=24;
        m.p2.age=30;
        assertSame(src.assets.AssetStore.image("/res/hd/arena/goku/S1/gokuMegaKameha_9.png"),renderer.sprite(m.p1.frame()));
        assertSame(src.assets.AssetStore.image("/res/hd/arena/vegeta/basic/rvegetaFinalFlash_6.png"),renderer.sprite(m.p2.frame()));
        m.beams[1].step(m.p2);
        var canvas=new java.awt.image.BufferedImage(1280,720,java.awt.image.BufferedImage.TYPE_INT_ARGB);
        var g=canvas.createGraphics();
        new src.render.SkillRenderer().draw(g,m);
        g.dispose();
        assertNotEquals(0,canvas.getRGB(m.p2.x+40,m.p2.y+55));
    }
}
