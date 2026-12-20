package src.render;

import java.awt.*;
import src.combat.MatchSnapshot;
import src.entity.Action;
import src.ui.Theme;

/** Presentation clock in nanoseconds. No simulation steps, input polling or scoring here. */
public final class FinishSequence {
    private final boolean special,reduced;
    private final int x,y;
    private long start,paused;
    private boolean stopped,skipped;
    private MatchSnapshot frozen;
    public FinishSequence(boolean special,boolean reduced,int x,int y) {
        this.special=special;
        this.reduced=reduced;
        this.x=x;
        this.y=y;
    }
    public static boolean special(Action source,boolean seriesOver) {
        return seriesOver && source==Action.Kame;
    }
    public void start(MatchSnapshot frozen,long now) {
        this.frozen=frozen;
        start=now;
        stopped=skipped=false;
    }
    public void pause(long now) {
        if(!stopped) { paused=now; stopped=true; }
    }
    public void resume(long now) {
        if(stopped) { start+=now-paused; stopped=false; }
    }
    public int elapsed(long now) {
        return (int)Math.clamp(((stopped?paused:now)-start)/1_000_000L,0L,1600L);
    }
    public boolean finished(long now) { return skipped || elapsed(now)>=(special?1600:650); }
    public void skip() { if(!stopped) skipped=true; }

    public void fragments(Graphics2D g,int ms) {
        if(reduced || ms<80 || ms>850) return;
        double t=(ms-80)/770.0;
        var shard=(Graphics2D)g.create();
        shard.translate(x,y);
        shard.setComposite(AlphaComposite.SrcOver.derive((float)(1-t)));
        int count=special?18:9;
        for(int i=0;i<count;i++) {
            var p=(Graphics2D)shard.create();
            double angle=i*2.4;
            double radius=14+Math.sqrt(t)*(60+17*(i%6));
            p.translate(Math.cos(angle)*radius,Math.sin(angle)*radius+72*t*t-42*t);
            p.rotate(angle+6*t);
            p.setColor(i%3==0?Color.WHITE:Theme.GOLD);
            p.fillPolygon(new int[]{-3,1,4,0},new int[]{0,-13,3,7},4);
            p.dispose();
        }
        shard.dispose();
    }
    public void title(Graphics2D g,int ms) {
        int inset=special?50:26;
        g.setColor(new Color(5,11,25,225));
        g.fillRect(0,0,1280,inset);
        g.fillRect(0,720-inset,1280,inset);
        if(ms<(special?330:145)) return;
        var t=(Graphics2D)g.create();
        t.translate(640,338);
        t.shear(-.19,0);
        t.setColor(new Color(6,13,29,222));
        t.fillRect(-220,-126,440,204);
        t.setColor(Theme.GOLD);
        t.fillRect(-220,-126,440,5);
        Theme.center(t,"KO",4,9,150,Theme.ORANGE);
        Theme.center(t,"KO",0,3,150,Theme.PAPER);
        String winner=frozen.p1().hp()>0?"P1":"P2";
        Theme.center(t,winner+"   /   "+(frozen.p1().hp()>0?"GOKU":"VEGETA")+" THẮNG",0,54,27,Theme.GOLD);
        t.dispose();
        Theme.center(g,"Enter   Bỏ qua",640,705,18,Theme.PAPER);
    }
}
