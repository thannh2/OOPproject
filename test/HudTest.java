import org.junit.jupiter.api.Test;
import src.app.MatchConfig;
import src.combat.*;
import src.input.*;
import src.render.*;
import src.ui.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;

class HudTest {
    @Test void snapshotAndRemap() {
        var m=MatchConfig.DEFAULT.newMatch();
        var before=m.snapshot();
        m.p1.hp=5;
        assertEquals(100,before.p1().hp());
        assertEquals(5,m.snapshot().p1().hp());
        var settings=src.settings.Settings.DEFAULT.rebind(new KeyMap(2,InputFrame.Button.BEAM),KeyEvent.VK_Q);
        assertEquals("[Q]",new HudRenderer(before,settings.keys()).ready(2));
        for(int hp:new int[]{0,5,100}) assertEquals(hp*394/100,HudRenderer.fill(hp,100,394));
        for(int ki:new int[]{0,99,100}) assertEquals(ki*394/100,HudRenderer.fill(ki,100,394));
        assertEquals(394,HudRenderer.fill(120,100,394));
        assertEquals(0,HudRenderer.fill(-5,100,394));
    }
    @Test void oneEventPerContactAndNoRepaintSideEffects() {
        var m=new MatchEngine(FighterDef.GOKU,FighterDef.GOKU);
        m.p1.y=m.p2.y=535;
        m.p2.x=m.p1.x+60;
        var strike=new InputFrame(0,Set.of(InputFrame.Button.PUNCH),Set.of());
        m.step(strike,InputFrame.EMPTY);
        for(int i=0;i<6;i++) m.step(InputFrame.EMPTY,InputFrame.EMPTY);
        var before=m.snapshot();
        assertEquals(0,before.hits1());
        m.step(InputFrame.EMPTY,InputFrame.EMPTY);
        var after=m.snapshot();
        assertEquals(1,after.hits1());
        assertEquals(0,after.hits2());
        var contacts=m.drainEvents().stream().filter(e->e.targetSeat()!=0).toList();
        assertEquals(1,contacts.size());
        assertEquals(2,contacts.getFirst().targetSeat());
        var fx=new Effects(false);
        var low=new Effects(true);
        for(var effect:new Effects[]{fx,low}) effect.accept(contacts.getFirst(),before,after);
        assertEquals(2,fx.shake(after.tick()));
        assertEquals(0,fx.shake(after.tick()+4));
        assertEquals(0,low.shake(after.tick()));
        assertEquals(95,low.trail(2,95,after.tick()));
        assertEquals(100,fx.trail(2,95,after.tick()));
        assertEquals(95,fx.trail(2,95,after.tick()+12));
        var g=new java.awt.image.BufferedImage(1280,720,1).createGraphics();
        var hud=new HudRenderer(after,KeyMap.DEFAULT);
        for(int i=0;i<12;i++) { fx.draw(g,after); hud.draw(g,after,fx); }
        g.dispose();
        assertTrue(m.drainEvents().isEmpty());
        assertEquals(after,m.snapshot());
    }
    @Test void heldEnterCannotSkipDraw() {
        var m=MatchConfig.DEFAULT.newMatch();
        m.p1.hp=m.p2.hp=0;
        int[] starts={0};
        var result=new ResultOverlay(m.snapshot(),()->starts[0]++,()->{},()->{});
        assertEquals("HÒA",result.title());
        var release=result.getActionMap().get(KeyStroke.getKeyStroke("released ENTER"));
        release.actionPerformed(null);
        assertEquals(0,starts[0]);
        var press=result.getActionMap().get(KeyStroke.getKeyStroke("pressed ENTER"));
        for(int i=0;i<15;i++) press.actionPerformed(null);
        release.actionPerformed(null);
        release.actionPerformed(null);
        assertEquals(1,starts[0]);
    }
    @Test void arrowReleasedAfterKoCannotChangeChoice() {
        var m=MatchConfig.DEFAULT.newMatch();
        m.p2.hp=0;
        int[] starts={0};
        var result=new ResultOverlay(m.snapshot(),()->starts[0]++,()->fail(),()->fail());
        result.getActionMap().get(KeyStroke.getKeyStroke("released LEFT")).actionPerformed(null);
        result.navigate(KeyEvent.VK_ENTER);
        assertEquals(1,starts[0]);
    }

    @Test void hudDrawsStaminaBar() {
        var m=MatchConfig.DEFAULT.newMatch();
        var image=new java.awt.image.BufferedImage(1280,720,1);
        var g=image.createGraphics();
        var hud=new HudRenderer(m.snapshot(),KeyMap.DEFAULT);
        m.p2.stamina=200;
        hud.draw(g,m.snapshot(),new Effects(false));
        g.dispose();
        assertEquals(Theme.GOLD.getRGB(),image.getRGB(531,75));
        assertEquals(0xffed5858,image.getRGB(1141,75));
        assertEquals(Theme.LINE.getRGB(),image.getRGB(749,75));
        assertEquals(Theme.PAPER.getRGB(),image.getRGB(335,88));
    }

    @Test void buffBreakAndParryPaintEvenWithoutOrdinaryHit() {
        var m=MatchConfig.DEFAULT.newMatch();
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p1.ki=50;
        var fx=new Effects(false);
        var before=m.snapshot();
        m.step(new InputFrame(0,Set.of(InputFrame.Button.SKILL),Set.of()),
                new InputFrame(0,Set.of(),Set.of(),true));
        m.p2.stamina=1;
        m.step(InputFrame.EMPTY,new InputFrame(0,Set.of(),Set.of(),true));
        var after=m.snapshot();
        m.drainEvents().forEach(e->fx.accept(e,before,after));
        var image=new java.awt.image.BufferedImage(1280,720,2);
        var g=image.createGraphics();
        fx.draw(g,after);
        for(var f:java.util.List.of(after.p1(),after.p2())) {
            var pixels=image.getRGB(f.x(),f.y(),128,120,null,0,128);
            assertTrue(java.util.Arrays.stream(pixels).anyMatch(pixel->pixel!=0),f.toString());
        }
        fx.accept(new GameEvent("",1,src.entity.Action.Kick,true,GameEvent.Kind.PARRY,2,2,164,596),before,after);
        fx.draw(g,after);
        g.dispose();
        assertTrue(java.util.Arrays.stream(image.getRGB(100,535,128,120,null,0,128)).anyMatch(p->p==-1));
    }
}
