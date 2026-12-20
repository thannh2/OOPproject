package src.render;

import java.awt.*;
import src.settings.Settings;
import java.awt.image.BufferedImage;
import java.util.Map;
import src.assets.*;
import src.combat.*;
import src.input.*;
import static src.ui.Theme.*;

public final class HudRenderer {
    private final DeviceImages images=new DeviceImages(6,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    private final DeviceImages portraits=new DeviceImages(2);
    private final boolean modern;
    private final Image[] faces=new Image[2];
    private final String[] beamKey=new String[2], ultimateKey=new String[2];
    public HudRenderer(MatchSnapshot frame,Map<Integer,KeyMap> keys) {
        this(frame,keys,null);
    }
    private final int[] labelSize=new int[2];
    private final String[] labels=new String[2];
    public String label(int side) { return labels[side-1]; }
    public HudRenderer(MatchSnapshot frame,Map<Integer,KeyMap> keys,IslandMatch island) {
        this(frame,keys,island,Settings.DEFAULT.names());
    }
    public HudRenderer(MatchSnapshot frame,Map<Integer,KeyMap> keys,IslandMatch island,Settings.Names names) {
        modern=island!=null;
        for (int i=0;i<2;i++) {
            var f=i==0?frame.p1():frame.p2();
            labels[i]=names.player(i+1)+" · "+f.fighter().displayName();
            boolean fixedPortrait=modern && f.fighter()==(i==0?FighterDef.GOKU:FighterDef.VEGETA);
            faces[i]=fixedPortrait?island.portrait(i+1):AssetStore.image(FighterCatalog.avatar(f.fighter()));
            ultimateKey[i]=KeyMap.label(keys,i+1,InputFrame.Button.BEAM);
            beamKey[i]=KeyMap.label(keys,i+1,Kit.of(f.fighter()).beamButton());
        }
    }
    public static int fill(int value,int max,int width) {
        return Math.clamp(value,0,max)*width/max;
    }
    private void bar(Graphics2D g,boolean right,int x,int y,int w,int h,int amount,Color color) {
        g.setColor(color);
        g.fillRect(right?x+w-amount:x,y,amount,h);
    }
    public String ready(int side) { return "["+beamKey[side-1]+"]"; }

    public void drawRound(Graphics2D g,RoundController rounds,long tick) {
        g.setColor(INK);
        g.fillRoundRect(557,86,166,64,10,10);
        center(g,"H"+rounds.number()+"   "+rounds.score(),640,111,22,PAPER);
        center(g,rounds.seconds(tick)+" s",640,141,26,GOLD);
    }

    public void drawSurvival(Graphics2D g,src.app.SurvivalRun run,long tick) {
        g.setColor(INK);
        g.fillRoundRect(557,86,166,64,10,10);
        center(g,"Vòng "+run.round(),640,111,22,PAPER);
        center(g,run.seconds(tick)+" s",640,141,26,GOLD);
    }

    // Reuse the same translucent plate for both seats. Bars, text and portraits
    // stay live, while rounded outlines are rasterized once per display scale.
    private BufferedImage plate;
    private final BufferedImage[] badges=new BufferedImage[2];
    private double rasterScale;

    private static BufferedImage rounded(int w,int h,int radius,Color color,double scale,int seat) {
        var layer=new BufferedImage((int)Math.ceil(w*scale),(int)Math.ceil(h*scale),
                BufferedImage.TYPE_INT_ARGB_PRE);
        var g=layer.createGraphics();
        try {
            quality(g);
            g.scale((double)layer.getWidth()/w,(double)layer.getHeight()/h);
            g.setColor(color);
            g.fillRoundRect(0,0,w,h,radius,radius);
            if(seat!=0) center(g,"P"+seat,w/2,22,21,INK);
        } finally { g.dispose(); }
        return layer;
    }

    public void draw(Graphics2D g,MatchSnapshot frame,Effects fx) {
        double scale=g.getTransform().getScaleX();
        if(scale<=0) return;
        if(scale!=rasterScale) {
            if(plate!=null) {
                plate.flush();
                for(var badge:badges) badge.flush();
            }
            plate=rounded(524,118,18,new Color(10,19,35,235),scale,0);
            for(int i=0;i<2;i++) {
                badges[i]=rounded(54,28,8,seat(i+1),scale,i+1);
                labelSize[i]=fit(g,labels[i],21,296);
            }
            rasterScale=scale;
        }
        boolean close=Math.abs(frame.p1().x()-frame.p2().x())<74 &&
                Math.abs(frame.p1().y()-frame.p2().y())<40;
        for(int n=1;n<=2;n++) {
            boolean right=n==2;
            FrameState f=right?frame.p2():frame.p1();
            int panel=right?730:26;
            int x=right?panel+18:panel+112;
            int portrait=right?panel+432:panel+14;
            Color color=seat(n);
            images.draw(g,plate,panel,20,524,118);
            g.setColor(color);
            g.fillRect(portrait,34,78,78);
            portraits.draw(g,faces[n-1],portrait+3,37,72,72);
            center(g,"P"+n,portrait+39,133,22,color);
            text(g,label(n),x,45,labelSize[n-1],PAPER);
            text(g,"HP "+f.hp(),x+304,45,20,PAPER);
            bar(g,right,x,52,394,16,394,LINE);
            bar(g,right,x,52,394,16,fill(fx.trail(n,f.hp(),frame.tick()),f.fighter().maxHp(),394),new Color(0xED5858));
            bar(g,right,x,52,394,16,fill(f.hp(),f.fighter().maxHp(),394),new Color(0x70E694));
            var stamina=f.stamina()<=Tuning.WEAK_AT?new Color(0xED5858):GOLD;
            bar(g,right,x,73,394,6,394,LINE);
            bar(g,right,x,73,394,6,fill(f.stamina(),Tuning.STAMINA_MAX,394),stamina);
            boolean full=f.ki()==Tuning.KI_MAX;
            bar(g,right,x,84,394,9,394,LINE);
            bar(g,right,x,84,394,9,fill(f.ki(),Tuning.KI_MAX,394),full?GOLD:color);
            g.setColor(PAPER);
            g.fillRect(x+fill(Tuning.SKILL_COST,Tuning.KI_MAX,394)-1,82,2,13);
            text(g,"Thể lực "+f.stamina()/10,x+134,113,17,stamina);
            text(g,"Ki "+f.ki()+"/"+Tuning.KI_MAX,x,113,17,full?GOLD:color);
            var notice=right?frame.beam2():frame.beam1();
            if(f.effects().contains(Effect.Kind.SILENCE)) {
                text(g,"Cấm chiêu "+Math.ceilDiv(f.timers().get(Effect.Kind.SILENCE),Tuning.TICKS_PER_SECOND)+"s",x+142,132,16,ORANGE);
            } else if(notice!=null) {
                String hint=switch(notice) {
                    case STUN -> "Đang choáng";
                    case BUSY -> "Đang ra đòn";
                    case AIR -> "Cần chạm đất";
                    case GUARD -> "Thả đỡ để bắn";
                    case OTHER -> "Ưu tiên phím khác";
                    case COOLDOWN -> "Chiêu đang hồi";
                    case INTERRUPTED -> "Bị ngắt";
                    case LOW_KI -> "Chưa đủ Ki";
                    case RETRY -> "Bấm lại "+ready(n);
                    case CHARGING -> "Đang tụ lực";
                };
                text(g,hint,x+142,132,16,notice==Beam.Notice.CHARGING?GOLD:ORANGE);
            } else if(f.ki()>=Kit.of(f.fighter()).beamCost()) {
                String key=full?"["+ultimateKey[n-1]+"]":ready(n);
                text(g,key+"  Đủ Ki",x+142,132,16,GOLD);
            }
            for(var kind:Effect.Kind.values()) {
                var ticks=f.timers().get(kind);
                if(ticks==null || kind==Effect.Kind.SILENCE || f.effects().contains(Effect.Kind.CANDY) && kind!=Effect.Kind.CANDY) continue;
                String label=switch(kind) {
                    case SUPER -> "▲ Siêu Saiyan";
                    case PRIDE -> "▲ Kiêu hãnh";
                    case SILENCE -> "Cấm chiêu";
                    case CANDY -> "Kẹo";
                    case ABSORB -> "+ Hấp thụ";
                    case REGEN -> "+ Tái sinh";
                    case RAGE -> "▲ Bộc phát";
                    case NO_REGEN -> "Khóa hồi lực";
                    case SLOW -> "▼ Chậm";
                };
                label+=" "+Math.ceilDiv(ticks,Tuning.TICKS_PER_SECOND)+"s";
                int edge=kind==Effect.Kind.SLOW?x+394-g.getFontMetrics(font(15)).stringWidth(label):x;
                text(g,label,edge,kind==Effect.Kind.SLOW?113:132,15,kind==Effect.Kind.SLOW?ORANGE:GOLD);
            }
            if(modern) continue;
            int mid=f.x()+64;
            int top=Math.max(148,f.y()-26-(close && n==1?34:0));
            if (f.y()<170) top=f.y()+120;
            images.draw(g,badges[n-1],mid-27,top,54,28);
        }
    }
}
