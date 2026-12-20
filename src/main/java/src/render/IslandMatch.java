package src.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import src.assets.ModernPack;
import src.combat.*;
import src.ui.Theme;

/** Fixed exhibition matchup. Use the existing Goku and Vegeta simulation seats. */
public final class IslandMatch {
    final DeviceImages images=new DeviceImages(48);
    public final FighterRenderer fighters;
    public final StageRenderer stage;
    public final int level;
    public final boolean reduced;
    private final BufferedImage[] portraits;
    private final BufferedImage[] halos;

    public IslandMatch(int level,boolean reduced) {
        this.level=level;
        this.reduced=reduced;
        portraits=new BufferedImage[2];
        halos=new BufferedImage[2];
        fighters=new FighterRenderer();
        stage=StageRenderer.forStage(src.app.MatchConfig.StageId.MAP3,level,reduced);
        var sound=ModernPack.load("sound");
        for(String name:src.audio.AudioBus.ISLAND) sound.open(name+".wav");
        for(int i=0;i<2;i++) {
            portraits[i]=new BufferedImage(216,216,BufferedImage.TYPE_INT_ARGB_PRE);
            var p=portraits[i].createGraphics();
            p.setColor(new Color(0x0A192E));
            p.fillRect(0,0,216,216);
            p.scale(4,4);
            fighters.idle(p,i+1,i==0?-45:-66,i==0?-21:-25);
            p.dispose();
            halos[i]=new BufferedImage(160,160,BufferedImage.TYPE_INT_ARGB_PRE);
            var h=halos[i].createGraphics();
            var c=Theme.seat(i+1);
            h.setPaint(new RadialGradientPaint(80,80,80,new float[]{0,.18f,.48f,1},
                new Color[]{Color.WHITE,c,new Color(c.getRed(),c.getGreen(),c.getBlue(),88),
                    new Color(c.getRed(),c.getGreen(),c.getBlue(),0)}));
            h.fillRect(0,0,160,160);
            h.dispose();
        }
    }
    private IslandMatch(IslandMatch source,int level,boolean reduced) {
        this.level=level;
        this.reduced=reduced;
        portraits=source.portraits;
        halos=source.halos;
        fighters=source.fighters;
        stage=StageRenderer.forStage(src.app.MatchConfig.StageId.MAP3,level,reduced);
    }

    public IslandMatch withEffects(int level,boolean reduced) {
        return this.level==level && this.reduced==reduced ? this : new IslandMatch(this,level,reduced);
    }
    public Image portrait(int seat) { return portraits[seat-1]; }
    public void glow(Graphics2D g,int side,int x,int y,int radius) {
        images.draw(g,halos[side-1],x-radius,y-radius,2*radius,2*radius);
    }
    public void draw(Graphics2D g,MatchEngine engine,MatchSnapshot frame,FxTimeline fx,int elapsed,FinishSequence finish) {
        int gap=Math.abs(frame.p1().x()-frame.p2().x());
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        for(int side=1;side<=2;side++) {
            FrameState f=side==1?frame.p1():frame.p2();
            fighters.draw(g,f);
            int y=f.y()-6-(gap<54 && side==1?23:0);
            g.setColor(Theme.INK);
            g.fillRect(f.x()+44,y-16,40,20);
            Theme.center(g,"P"+side,f.x()+64,y,16,Theme.seat(side));
            SkillRenderer.energy(g,this,engine,side,f,fx,finish!=null);
        }
        Effects.contacts(g,this,frame,fx,elapsed);
        if(finish!=null) finish.fragments(g,elapsed);
    }
}
