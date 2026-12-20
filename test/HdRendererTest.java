import java.awt.RenderingHints;
import java.awt.CompositeContext;
import java.awt.geom.AffineTransform;
import java.awt.image.*;
import java.nio.file.*;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import src.app.*;
import src.assets.*;
import src.audio.AudioBus;
import src.combat.*;
import src.entity.Action;
import src.main.GamePanel;
import src.input.InputFrame;
import java.util.Set;
import src.render.*;
import src.settings.Settings;
import static org.junit.jupiter.api.Assertions.*;

class HdRendererTest {
    @Test void fighterBlitsDevicePixelsAndDropsOldScale() {
        var renderer=new FighterRenderer();
        var g=new BufferedImage(600,600,BufferedImage.TYPE_INT_RGB).createGraphics();
        var buffers=new java.util.ArrayList<DataBuffer>();
        try {
            // Inspect the actual source raster while Java2D composites it.
            g.setComposite((source,dest,hints)->new CompositeContext() {
                public void dispose() {}
                public void compose(Raster src,Raster in,WritableRaster out) {
                    assertTrue(g.getTransform().isIdentity());
                    assertEquals(buffers.size()==2?192:256,src.getWidth());
                    assertEquals(buffers.size()==2?180:240,src.getHeight());
                    buffers.add(src.getDataBuffer());
                }
            });
            for(double scale:new double[]{2,2,1.5,2}) {
                var t=AffineTransform.getTranslateInstance(7,9);
                t.scale(scale,scale);
                g.setTransform(t);
                renderer.idle(g,1,5,10);
                assertEquals(t,g.getTransform());
            }
            assertEquals(4,buffers.size());
            assertSame(buffers.get(0),buffers.get(1));
            assertNotSame(buffers.get(0),buffers.get(3));
        } finally { g.dispose(); }
    }

    @Test void everySourceHasHdCopy() throws Exception {
        for(String folder:new String[]{"goku","gokuu","vegeta","skill"}) {
            try(var paths=Files.walk(Path.of("res",folder))) {
                for(var path:paths.filter(p->p.toString().matches(".*\\.(png|jpg)")).toList()) {
                    var original=ImageIO.read(path.toFile());
                    var hd=ImageIO.read(AssetStore.url("/res/hd/"+Path.of("res").relativize(path).toString().replace('\\','/')));
                    assertTrue(hd.getWidth()>=2*original.getWidth(),path.toString());
                    assertTrue(hd.getHeight()>=2*original.getHeight(),path.toString());
                }
            }
        }
    }

    @Test void allActionsUseHdInBothDirections() {
        var renderer=new FighterRenderer();
        for(var fighter:FighterDef.values()) for(var action:Action.values())
            for(int dir:new int[]{-1,1}) for(int age=0;age<=60;age++) {
                var image=renderer.sprite(new FrameState(fighter,0,0,dir,100,0,Tuning.STAMINA_MAX,action,age));
                assertTrue(image.getHeight()>=240);
                assertTrue(image.getWidth()>=240);
            }
        assertNull(ModernPack.load("saiyans"));
    }

    @Test void movementAdvancesEveryTickAndPunchHoldsThreeTicksPerPose() {
        var clock=new GameClock();
        var engine=MatchConfig.DEFAULT.newMatch();
        engine.p1.y=engine.p2.y=Motion.FLOOR;
        var move=new InputFrame(1,Set.of(),Set.of());
        var renderer=new FighterRenderer();
        clock.advance(0);
        for(int tick=1;tick<=60;tick++) {
            assertEquals(1,clock.advance((tick*1_000_000_000L+59)/60));
            int x=engine.p1.x;
            engine.step(move,InputFrame.EMPTY);
            assertEquals(x+10,engine.snapshot().p1().x());
        }
        var punch=new InputFrame(0,Set.of(InputFrame.Button.PUNCH),Set.of());
        for(int tick=0;tick<12;tick++) {
            engine.step(tick==0?punch:InputFrame.EMPTY,InputFrame.EMPTY);
            assertSame(AssetStore.image("/res/hd/goku/punch"+(tick/3+1)+".png"),
                    renderer.sprite(engine.snapshot().p1()));
        }
    }

    @Test void fixedHdSizeInEveryModeAtNearAndFarDistances() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            var island=new IslandMatch(2,false);
            var canvas=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
            try(var audio=new AudioBus(path->null)) {
                for(var mode:MatchConfig.Mode.values()) for(boolean extended:new boolean[]{false,true}) {
                    boolean survival=mode==MatchConfig.Mode.SURVIVAL;
                    if(survival && !extended || extended && !survival && mode!=MatchConfig.Mode.LOCAL) continue;
                    var config=MatchConfig.DEFAULT.withMode(mode).withModern(extended)
                            .withRules(survival?RuleSet.CLASSIC:extended?RuleSet.ROUNDS:RuleSet.CLASSIC);
                    var panel=new GamePanel(audio,config,Settings.DEFAULT,()->{},()->{},()->{},()->{},
                            extended?island:null,survival?new SurvivalRun():null);
                    panel.setSize(1920,1080);
                    var m=panel.engine();
                    for(int gap:new int[]{200,900}) {
                        m.p1.x=120;
                        m.p2.x=120+gap;
                        m.p1.y=m.p2.y=Motion.FLOOR;
                        panel.update();
                        var g=canvas.createGraphics();
                        panel.paint(g);
                        g.dispose();
                        checkSprite(canvas,m.p1.frame(),"/res/hd/goku/idle.png");
                        checkSprite(canvas,m.p2.frame(),"/res/hd/vegeta/ridle.png");
                    }
                }
            }
        });
    }

    private static void checkSprite(BufferedImage canvas,FrameState f,String path) {
        var expected=new BufferedImage(192,180,BufferedImage.TYPE_INT_ARGB);
        var g=expected.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.translate((f.x()&1)*.5,(f.y()&1)*.5);
        g.scale(1.5,1.5);
        g.drawImage(AssetStore.image(path),0,0,128,120,null);
        g.dispose();
        int matched=0,opaque=0;
        for(int y=0;y<180;y++) for(int x=0;x<192;x++) {
            int pixel=expected.getRGB(x,y);
            if((pixel>>>24)!=255) continue;
            opaque++;
            if(pixel==canvas.getRGB(f.x()*3/2+x,f.y()*3/2+y)) matched++;
        }
        assertTrue(opaque>2000 && matched>=opaque*.99,path+" "+f+" matched="+matched+"/"+opaque);
    }

    private static final InputFrame GUARD=new InputFrame(0,Set.of(),Set.of(),true);

    @Test void guardFallbackWithoutSprite() {
        var m=new MatchEngine(FighterDef.GOHAN,FighterDef.VEGETA);
        m.p1.y=Motion.FLOOR;
        var r=new FighterRenderer();
        var image=new BufferedImage(1280,720,2);
        var g=image.createGraphics();
        r.draw(g,m.p1.frame());
        int[] idle=image.getRGB(100,535,128,120,null,0,128);
        g.setBackground(new java.awt.Color(0,true));
        g.clearRect(0,0,1280,720);
        m.step(GUARD,InputFrame.EMPTY);
        r.draw(g,m.p1.frame());
        g.dispose();
        assertFalse(java.util.Arrays.equals(idle,image.getRGB(100,535,128,120,null,0,128)));
    }

    @Test void guardUsesSpriteWhenPresent() {
        var m=MatchConfig.DEFAULT.newMatch();
        var r=new FighterRenderer();
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p2.x=m.p1.x+60;
        m.step(new InputFrame(0,Set.of(InputFrame.Button.KICK),Set.of()),GUARD);
        assertSame(AssetStore.image("/res/hd/arena/vegeta/basic/rvegetaBlock_1.png"),r.sprite(m.p2.frame()));
        for(int i=1;i<13;i++) m.step(InputFrame.EMPTY,GUARD);
        assertSame(AssetStore.image("/res/hd/arena/vegeta/basic/rvegetaDef_1.png"),r.sprite(m.p2.frame()));
        m.p2.stamina=1;
        m.step(InputFrame.EMPTY,GUARD);
        assertSame(AssetStore.image("/res/hd/arena/vegeta/basic/rvegetaTouchedMedium_1.png"),r.sprite(m.p2.frame()));
    }

    @Test void superUsesS1Frames() {
        var r=new FighterRenderer();
        for(var fighter:java.util.List.of(FighterDef.GOKU,FighterDef.GOHAN)) {
            var m=new MatchEngine(fighter,FighterDef.VEGETA);
            m.p1.y=Motion.FLOOR;
            m.p1.add(new Effect(Effect.Kind.SUPER,360));
            assertSame(AssetStore.image("/res/hd/arena/goku/S1/gokuIdle_1.png"),r.sprite(m.p1.frame()));
            m.step(GUARD,InputFrame.EMPTY);
            assertSame(AssetStore.image("/res/hd/arena/goku/S1/gokuBlock_1.png"),r.sprite(m.p1.frame()));
        }
    }

    @Test void beamArtAnimatesDuringTheLiveWindow() {
        var r=new SkillRenderer();
        for(var fighter:FighterDef.values()) {
            var m=new MatchEngine(fighter,FighterDef.GOKU);
            m.p1.y=Motion.FLOOR;
            m.p1.action=Action.Kame;
            var image=new BufferedImage(1280,720,2);
            var g=image.createGraphics();
            var frames=new java.util.HashSet<Integer>();
            for(int tick=0;tick<12;tick+=3) {
                g.setBackground(new java.awt.Color(0,true));
                g.clearRect(0,0,1280,720);
                m.p1.age=m.p1.moves.beamStart()+tick;
                m.beams[0].step(m.p1);
                r.draw(g,m);
                frames.add(java.util.Arrays.hashCode(image.getRGB(150,535,800,120,null,0,800)));
            }
            g.dispose();
            assertTrue(frames.size()>1,fighter.toString());
        }
    }
}
