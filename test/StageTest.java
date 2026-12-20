import java.awt.image.BufferedImage;
import java.util.HashSet;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import src.app.*;
import src.app.MatchConfig.*;
import src.audio.AudioBus;
import src.combat.RuleSet;
import src.main.GamePanel;
import src.render.*;
import src.settings.Settings;
import src.ui.StageScreen;
import static org.junit.jupiter.api.Assertions.*;

class StageTest {
    @Test void cachedBackdropAllocatesLittleOnPaintingThread() {
        var bean=java.lang.management.ManagementFactory.getThreadMXBean();
        if(!(bean instanceof com.sun.management.ThreadMXBean memory) ||
                !memory.isThreadAllocatedMemorySupported() || !memory.isThreadAllocatedMemoryEnabled()) return;
        var g=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB).createGraphics();
        try {
            src.ui.Theme.quality(g);
            for(var id:StageId.values()) {
                var stage=StageRenderer.forStage(id,2,false);
                for(int i=0;i<12;i++) stage.animate(g,0,540);
                long start=memory.getCurrentThreadAllocatedBytes();
                for(int i=0;i<60;i++) stage.animate(g,0,540+i%3);
                long bytes=(memory.getCurrentThreadAllocatedBytes()-start)/60;
                assertTrue(bytes<2048,id+" allocated "+bytes+" bytes per cached paint");
            }
        } finally { g.dispose(); }
    }

    @Test void selectionAndRenderedLandscapeAcrossModes() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var choices=new HashSet<StageId>();
            var screen=new StageScreen(StageId.MAP3,choices::add,()->{});
            for(var c:screen.getComponents()) if(c instanceof JButton button) button.doClick(0);
            assertEquals(StageId.values().length,choices.size());
            var art=new IslandMatch(2,false);
            var actual=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);
            var expected=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);
            var g=actual.createGraphics();
            var ref=expected.createGraphics();
            src.ui.Theme.quality(ref);
            try(var bus=new AudioBus(path->null)) {
                for(var id:choices) for(var mode:Mode.values()) for(boolean modern:new boolean[]{false,true}) {
                    if(modern && mode!=Mode.LOCAL && mode!=Mode.SURVIVAL || !modern && mode==Mode.SURVIVAL) continue;
                    var config=MatchConfig.DEFAULT.withStage(id).withMode(mode).withModern(modern);
                    if(modern) config=config.withRules(mode==Mode.LOCAL?RuleSet.ROUNDS:RuleSet.CLASSIC);
                    var run=mode==Mode.SURVIVAL?new SurvivalRun():null;
                    var panel=new GamePanel(bus,config,Settings.DEFAULT,()->{},()->{},()->{},()->{},modern?art:null,run);
                    panel.setSize(1280,720);
                    panel.paint(g);
                    var e=panel.engine();
                    int pan=(576-(e.p1.x+e.p2.x)/2)/12;
                    StageRenderer.forStage(id,modern?2:1,false).backdrop(ref,pan,e.tick);
                    int matches=0;
                    for(int y=310;y<490;y+=10) for(int x=350;x<930;x+=10)
                        if(actual.getRGB(x,y)==expected.getRGB(x,y)) matches++;
                    assertTrue(matches==18*58,config+" "+matches);
                }
            }
            g.dispose();
            ref.dispose();
        });
    }

    @Test void fullHdSkyLandscapeAndFloorMoveIndependently() {
        var images=new HashSet<Integer>();
        var a=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
        var b=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
        var g=a.createGraphics();
        var h=b.createGraphics();
        g.scale(1.5,1.5);
        h.scale(1.5,1.5);
        for(var id:StageId.values()) {
            var renderer=StageRenderer.forStage(id,1,false);
            renderer.backdrop(g,0,540);
            renderer.backdrop(h,36,540);
            assertEquals(1920,StageRenderer.preview(id).getWidth());
            assertEquals(1080,StageRenderer.preview(id).getHeight());
            assertTrue(images.add(a.getRGB(960,900)));
            for(int y:new int[]{315,580,950}) {
                int changes=0;
                for(int x=0;x<1920;x++) if(a.getRGB(x,y)!=b.getRGB(x,y)) changes++;
                assertTrue(changes>60,id+" y="+y);
            }
        }
        g.dispose();
        h.dispose();
    }

    @Test void projectedFighterSilhouetteChangesSidesOnEveryStage() {
        var canvas=new BufferedImage(1280,720,BufferedImage.TYPE_INT_RGB);
        var g=canvas.createGraphics();
        var player=MatchConfig.DEFAULT.newMatch().p1;
        player.x=576;
        player.y=src.combat.Motion.FLOOR;
        var pose=player.frame();
        var sprite=new FighterRenderer().sprite(pose);
        for(var id:StageId.values()) {
            var renderer=StageRenderer.forStage(id,1,false);
            for(int tick:new int[]{60,540,1020,1860,2820}) {
                renderer.backdrop(g,0,(tick+(id==StageId.MAP0?1800:0))%3600);
                g.setColor(java.awt.Color.WHITE);
                g.fillRect(0,650,1280,70);
                renderer.ground(g,pose,sprite);
                long total=0,count=0;
                for(int y=650;y<720;y++) for(int x=460;x<820;x++) {
                    if(canvas.getRGB(x,y)!=-1) { total+=x; count++; }
                }
                assertTrue(count>0);
                double center=total/(double)count;
                if(tick==540) assertEquals(640,center,16);
                else if(tick==60 || tick==1860) assertTrue(center>640);
                else assertTrue(center<640);
            }
        }
        g.dispose();
    }

    @Test void shadowsPointAwayFromSunAndMoon() {
        for(int tick:new int[]{60,540,1020,1860,2340,2820}) {
            var light=StageRenderer.light(tick,0);
            for(int anchor:new int[]{120,360,640,920,1160}) {
                double dx=light.offset(anchor,118);
                assertEquals(Math.signum(anchor-light.x()),Math.signum(dx),.0001);
            }
        }
        var morning=StageRenderer.light(60,0);
        var noon=StageRenderer.light(540,0);
        var evening=StageRenderer.light(1020,0);
        assertTrue(morning.offset(640,200)>0 && evening.offset(640,200)<0);
        assertEquals(0,noon.offset(640,200),.001);
        assertTrue(morning.opacity()<noon.opacity());
        assertTrue(StageRenderer.light(1860,0).opacity()<morning.opacity());
    }
}
