package src.render;

import java.awt.*;
import src.combat.*;
import src.ui.Theme;

public final class Effects {
    private final boolean reduced;
    private final DeviceImages images=new DeviceImages(12);
    private final long[] parry={-100,-100}, broken={-100,-100}, healed={-100,-100};
    private static final java.awt.image.BufferedImage[] BURST=new java.awt.image.BufferedImage[6];
    static {
        for(int i=0;i<BURST.length;i++) BURST[i]=SkillRenderer.part("kiBurst/kiBurst_"+(i+1));
    }
    private final long[] lastHit={-100,-100};
    private final int[] oldHp={100,100};

    public Effects(boolean reduced) { this.reduced=reduced; }

    public void accept(GameEvent event, MatchSnapshot before, MatchSnapshot after) {
        int side=event.targetSeat();
        if(event.kind()==GameEvent.Kind.GUARD_BREAK) broken[event.seat()-1]=after.tick();
        if(side==0) return;
        if(event.kind()==GameEvent.Kind.PARRY) parry[side-1]=after.tick();
        var attacker=side==1?after.p2():after.p1();
        if(!event.blocked() && (attacker.effects().contains(Effect.Kind.PRIDE) || attacker.effects().contains(Effect.Kind.ABSORB))
                && attacker.hp()>(side==1?before.p2():before.p1()).hp()) healed[2-side]=after.tick();
        lastHit[side-1]=after.tick();
        oldHp[side-1]=side==1 ? before.p1().hp() : before.p2().hp();
    }

    public int trail(int side,int hp,long tick) {
        long age=tick-lastHit[side-1];
        if (reduced || age>=12) return hp;
        return hp+(int)((oldHp[side-1]-hp)*(12-age)/12);
    }
    public int shake(long tick) {
        long age=tick-Math.max(lastHit[0],lastHit[1]);
        if (reduced || age>=4) return 0;
        return new int[]{2,-2,1,-1}[(int)age];
    }
    public void skills(Graphics2D g,MatchSnapshot frame) {
        SkillRenderer.cellAura(g,frame.p1());
        SkillRenderer.cellAura(g,frame.p2());
        if(reduced) return;
        for(int i=0;i<2;i++) {
            var f=i==0?frame.p1():frame.p2();
            int x=f.x()+64,y=f.y()+60;
            if((f.fighter()==FighterDef.BUU || f.fighter()==FighterDef.KAME_SENNIN) && f.action()==src.entity.Action.Buff) {
                g.setColor(new Color(0x73ffb0));
                for (int d:new int[]{-1,1}) {
                    int h=y+50-(f.age()*4+(d+1)*25)%120;
                    g.fillRect(x+d*54-11,h-3,22,6);
                    g.fillRect(x+d*54-3,h-11,6,22);
                }
            } else if(f.effects().contains(Effect.Kind.RAGE)) {
                int phase=(int)(frame.tick()%24);
                g.setColor(new Color(255,195,36,190));
                g.setStroke(new BasicStroke(3));
                for (int side:new int[]{-1,1}) {
                    int edge=x+side*(64+phase/4);
                    g.drawPolyline(new int[]{x+side*37,edge,edge-side*12,edge,x+side*26},
                            new int[]{y+54,y+18,y+24,y-27,y-78},5);
                }
                for(int j=0;j<12;j++) {
                    int dx=(j%2==0?1:-1)*(46+j*7%27);
                    int py=y+60-(phase*5+j*31)%144;
                    g.setColor(j%3==0?Color.WHITE:Theme.GOLD);
                    g.fillPolygon(new int[]{x+dx-3,x+dx+3,x+dx*4/5},new int[]{py,py,py-22},3);
                }
            } else if(f.action()==src.entity.Action.Buff && f.fighter()!=FighterDef.CELL) {
                var burst=BURST[Math.clamp((f.age()-1)*BURST.length/Tuning.BUFF_POSE,0,BURST.length-1)];
                if(burst!=null) {
                    int w=burst.getWidth()/2,h=burst.getHeight()/2;
                    images.draw(g,burst,x-w/2,y-h/2,w,h);
                } else {
                    g.setColor(Theme.GOLD);
                    g.drawOval(x-55,y-60,110,120);
                }
            }
            if(frame.tick()-parry[i]<3) {
                g.setColor(Color.WHITE);
                g.fillOval(x+30*f.direction()-17,y-17,34,34);
            }
            int age=(int)(frame.tick()-broken[i]);
            if(age<14) {
                g.setColor(Theme.BLUE);
                for(int j=0;j<8;j++) {
                    double angle=j*Math.PI/4;
                    int dx=x+(int)((24+age*3)*Math.cos(angle));
                    int dy=y+(int)((32+age*3)*Math.sin(angle))+age;
                    g.fillPolygon(new int[]{dx-6,dx+5,dx},new int[]{dy,dy-4,dy+9},3);
                }
            }
            int rise=(int)(frame.tick()-healed[i]);
            if(rise<18) {
                g.setColor(new Color(0x70E694));
                for(int j=-2;j<=2;j++) {
                    int px=x+j*20,py=y+28-4*rise+12*(j%2);
                    g.fillRect(px-5,py-2,11,5);
                    g.fillRect(px-2,py-5,5,11);
                }
            }
        }
    }

    public void draw(Graphics2D g, MatchSnapshot frame) {
        skills(g,frame);
        for(int seat=1;seat<=2;seat++) {
            long age=frame.tick()-lastHit[seat-1];
            if(age>=4) continue;
            FrameState f=seat==1?frame.p1():frame.p2();
            int x=f.x()+64, y=f.y()+61;
            g.setColor(Theme.GOLD);
            g.setStroke(new BasicStroke(4));
            if(reduced) {
                g.drawLine(x-16,y-10,x+16,y+10);
                g.drawLine(x-16,y+10,x+16,y-10);
            } else {
                int r=14+5*(int)age;
                for(int i=0;i<8;i++) {
                    double a=i*Math.PI/4;
                    int dx=(int)(r*Math.cos(a)),dy=(int)(r*Math.sin(a));
                    g.drawLine(x+dx/2,y+dy/2,x+dx,y+dy);
                }
            }
        }
    }

    static void contacts(Graphics2D g,IslandMatch art,MatchSnapshot frame,FxTimeline fx,int elapsed) {
        for(int side=1;side<=2;side++) {
            var e=fx.hit(side);
            if(e==null) continue;
            int age=(int)(frame.tick()-e.tick())+Math.max(0,elapsed-80)/22;
            if(age>9) continue;
            int x=e.x(),y=e.y(),r=17+age*3;
            if(e.blocked()) {
                g.setStroke(new BasicStroke(5));
                g.setColor(Theme.seat(side));
                int d=(side==1?frame.p1():frame.p2()).direction();
                g.drawArc(x-d*24-29,y-44,58,88,d==1?-65:115,130);
                g.setColor(Color.WHITE);
                g.drawArc(x-d*24-23,y-37,46,74,d==1?-44:136,88);
            } else {
                if(fx.flash()) art.glow(g,e.seat(),x,y,62-age*5);
                g.setStroke(new BasicStroke(3));
                g.setColor(Theme.GOLD);
                for(int j=0;j<8;j++) {
                    double a=j*Math.PI/4+.35;
                    int dx=(int)(r*Math.cos(a)),dy=(int)(r*Math.sin(a));
                    g.drawLine(x+dx*age/10,y+dy*age/10,x+dx,y+dy);
                }
            }
        }
    }
}
