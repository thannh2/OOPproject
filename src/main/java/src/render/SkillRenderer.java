package src.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import src.assets.AssetStore;
import src.combat.*;

public final class SkillRenderer {
    private final DeviceImages images=new DeviceImages(24);
    private final BufferedImage[][] shots = new BufferedImage[2][2];

    // The arena sheets include transparent padding around each beam segment.
    static BufferedImage part(String name) {
        String path="/res/hd/arena/entity/"+name+".png";
        if (AssetStore.class.getResource(path)==null) return null;
        var image=AssetStore.image(path);
        int left=image.getWidth(),top=image.getHeight(),right=0,bottom=0;
        for(int y=0;y<image.getHeight();y++) for(int x=0;x<image.getWidth();x++) {
            if ((image.getRGB(x,y)>>>24)==0) continue;
            left=Math.min(left,x);
            top=Math.min(top,y);
            right=Math.max(right,x);
            bottom=Math.max(bottom,y);
        }
        return left>right?null:image.getSubimage(left,top,right-left+1,bottom-top+1);
    }

    private static final Ray[] FLASH=Ray.flash(), KAME=Ray.kame("kameha"), MEGA=Ray.kame("megaKameha"),
            MASENKO=Ray.kame("masenko");

    private record Ray(BufferedImage back,BufferedImage body,BufferedImage head,BufferedImage sparks) {

        private static Ray[] flash() {
            String root="finalFlash/finalFlash";
            var body=part(root+"_body_1");
            var head=part(root+"_head_1");
            var frames=new Ray[6];
            for(int i=0;i<6;i++) {
                var back=i<2?"1_"+(i+1):i==2?"2_1":"3_"+(i-2);
                frames[i]=new Ray(part(root+"_back"+back),body,head,part(root+"BackEffect_"+(1+i%3)));
            }
            return frames;
        }

        private static Ray[] kame(String name) {
            String root=name+"/"+name+"_";
            var frames=new Ray[5];
            for(int i=0;i<5;i++) {
                String phase=i==0?"1_1":"2_"+i;
                frames[i]=new Ray(part(root+"back"+phase),part(root+"body"+phase),
                        part(root+(i==0?"head0_1":"head1_1")),null);
            }
            return frames;
        }
    }

    public SkillRenderer() {
        for (int i=0; i<2; i++) {
            shots[0][i] = AssetStore.image("/res/hd/skill/kiBlast/kiBlast" + (i+1) + ".png");
            shots[1][i] = AssetStore.image("/res/hd/skill/kiBlast/rkiBlast" + (i+1) + ".png");
        }
    }

    public void draw(Graphics2D g, MatchEngine m) {
        drawDance(g,m.p1);
        drawDance(g,m.p2);
        drawBarrage(g,m.p1);
        drawBarrage(g,m.p2);
        drawStorm(g,m.p1);
        drawStorm(g,m.p2);
        drawHakai(g,m.p1);
        drawHakai(g,m.p2);
        drawBall(g,m.p1.ball);
        drawBall(g,m.p2.ball);
        for (var shot : m.shots) {
            if (!shot.active) continue;
            var image = shots[shot.direction>0 ? 0 : 1][shot.age/3%2];
            images.draw(g,image,shot.x,shot.y,100,40);
        }
        for (int i=0;i<m.beams.length;i++) {
            var beam=m.beams[i];
            if (beam.active) drawBeam(g,images,beam,i==0?m.p1:m.p2);
        }
    }

    private static void drawDance(Graphics2D g,FighterState f) {
        if (f.kit!=Kit.ANDROID18 || f.action!=src.entity.Action.Kame || f.age>Tuning.DANCE_END) return;
        var old=g.getPaint();
        int x=f.x+64,y=f.y+60;
        g.setColor(new Color(255,238,128,190));
        if (f.age<Tuning.DANCE_TICKS) {
            for (int i=-2;i<=2;i++)
                g.drawLine(x,y+i*9,x-f.direction*(50+(f.age+i+2)%4*12),y+i*9);
        } else {
            int phase=(f.age-Tuning.DANCE_TICKS)%Tuning.DANCE_INTERVAL;
            g.drawArc(x+f.direction*32-36,y-32,72,64,(f.direction>0?-60:120)+phase*12,90);
        }
        g.setPaint(old);
    }

    private static void drawBarrage(Graphics2D g,FighterState fighter) {
        if (fighter.barrage.isEmpty()) return;
        var old=g.getPaint();
        for (var pellet:fighter.barrage) {
            if (!pellet.active) continue;
            int x=pellet.x,y=pellet.y,size=Tuning.BARRAGE_SIZE;
            g.setColor(new Color(255,148,30,160));
            g.fillOval(x-pellet.direction*size/2,y+size/4,size,size/2);
            g.setColor(Color.ORANGE);
            g.fillOval(x,y,size,size);
            g.setColor(Color.WHITE);
            g.fillOval(x+size/6,y+size/6,size*2/3,size*2/3);
        }
        g.setPaint(old);
    }

    private static void drawStorm(Graphics2D g,FighterState f) {
        if (f.stormAge==0) return;
        var b=f.stormBox();
        int base=b.y()+b.height();
        var old=g.getPaint();
        g.setColor(new Color(255,178,28,190));
        g.fillOval(b.x(),base-9,b.width(),18);
        if (f.stormAge>=Tuning.STORM_TICK) {
            g.setPaint(new GradientPaint(b.x(),0,new Color(255,97,0,140),f.stormX,0,Color.WHITE,true));
            g.fillRoundRect(b.x(),b.y(),b.width(),b.height(),b.width(),b.width());
            for(int i=-3;i<=3;i++)
                g.fillPolygon(new int[]{f.stormX-15,f.stormX+i*24,f.stormX+15},
                        new int[]{base,base-170+Math.abs(i)*25,base},3);
        }
        g.setPaint(old);
    }

    private static void drawHakai(Graphics2D g,FighterState f) {
        if (f.kit!=Kit.BEERUS || f.action!=src.entity.Action.Kame) return;
        int t=f.age-Tuning.HAKAI_START;
        if (t>10) return;
        int r=t<0?8+f.age*12/Tuning.HAKAI_START:30+t*3;
        int x=f.x+64+f.direction*(t<0?22:60),y=f.y+53;
        var old=g.getPaint();
        g.setPaint(new RadialGradientPaint(x,y,r,new float[]{0,.3f,.7f,1},
                new Color[]{Color.WHITE,new Color(0xf0baff),new Color(143,30,255,170),new Color(90,0,180,0)}));
        g.fillOval(x-r,y-r,2*r,2*r);
        g.setColor(new Color(0xf6ddff));
        for(int i=0;i<3;i++) g.drawArc(x-r,y-r,2*r,2*r,12*t+i*120,76);
        g.setPaint(old);
    }

    private static void drawBall(Graphics2D g,Projectile ball) {
        if (!ball.active) return;
        int size=ball.box().width(),r=size/2;
        var old=g.getPaint();
        g.setPaint(new RadialGradientPaint(ball.x+r,ball.y+r,r,
                new float[]{0,.63f,.84f,.95f,1},
                new Color[]{new Color(0x180528),new Color(0x49095d),new Color(size==Tuning.ORB_SIZE?0x952aff:0xdc18ac),Color.WHITE,new Color(0xff4499)}));
        g.fillOval(ball.x,ball.y,size,size);
        g.setColor(new Color(0xff95dc));
        for (int i=0;i<3;i++)
            g.drawArc(ball.x+6,ball.y+6,size-12,size-12,ball.age*4+i*120,75);
        g.setPaint(old);
    }

    static void cellAura(Graphics2D g,FrameState f) {
        if (f.fighter()!=FighterDef.CELL) return;
        int x=f.x()+64,y=f.y()+55;
        if (f.effects().contains(Effect.Kind.ABSORB)) {
            var stroke=g.getStroke();
            g.setStroke(new BasicStroke(3));
            g.setColor(new Color(0x75ff84));
            for (int i=0;i<4;i++) g.drawArc(x-49,y-60,98,120,i*90+f.age()*5,64);
            g.setStroke(stroke);
        }
        if (f.action()!=src.entity.Action.Kame || f.age()>=Tuning.EXPLOSION_TICK) return;
        int r=Tuning.EXPLOSION_RADIUS;
        g.setColor(new Color(255,203,45,155));
        g.drawOval(x-r,y-r,2*r,2*r);
        int size=r*f.age()/Tuning.EXPLOSION_TICK;
        g.drawOval(x-size,y-size,2*size,2*size);
    }

    private static void drawBeam(Graphics2D g,DeviceImages images,Beam b,FighterState caster) {
        if (caster.kit==Kit.BEERUS) return;
        if (caster.kit==Kit.NAPPA) {
            int x=b.direction>0?b.x:b.x-b.length, y=b.y+b.height/2;
            int r=b.height/2-b.age%Tuning.CANNON_INTERVAL;
            var old=g.getPaint();
            g.setPaint(new GradientPaint(x,y-r,new Color(163,50,255,165),x,y,Color.WHITE,true));
            g.fillRoundRect(x,y-r,b.length,2*r,2*r,2*r);
            g.fillOval(b.x-6,y-6,12,12);
            g.setPaint(old);
            return;
        }
        if (caster.kit==Kit.CELL) {
            int r=Tuning.EXPLOSION_RADIUS;
            var old=g.getPaint();
            g.setPaint(new RadialGradientPaint(b.x+r,b.y+r,r,new float[]{0,.65f,.92f,1},
                    new Color[]{new Color(255,255,210,100),new Color(255,160,10,185),Color.WHITE,new Color(255,96,0,0)}));
            g.fillOval(b.x,b.y,2*r,2*r);
            g.setPaint(old);
            return;
        }
        if (caster.kit==Kit.SENNIN) {
            int y=b.y+b.height/2;
            for (int i=0;i<b.length;i+=8) {
                int h=12+i*(b.height-12)/b.length;
                g.setColor(i%16==0?Color.WHITE:new Color(0x36ffbf));
                g.drawOval(b.x+b.direction*i-6,y-h/2,12,h);
            }
            return;
        }
        if (caster.kit==Kit.BUU) {
            int x=b.direction>0?b.x:b.x-b.length, y=b.y+b.height/2;
            g.setColor(new Color(0xff52af));
            g.fillRoundRect(x,y-10,b.length,20,18,18);
            g.setColor(Color.WHITE);
            g.fillRoundRect(x,y-4,b.length,8,8,8);
            return;
        }
        if (caster.kit==Kit.FRIEZA) {
            int x=b.direction>0?b.x:b.x-b.length;
            g.setColor(new Color(0xd60088));
            g.fillRoundRect(x,b.y,b.length,b.height,10,10);
            g.setColor(Color.WHITE);
            g.fillRect(x,b.y+b.height/2-1,b.length,3);
            g.fillOval(b.x-7,b.y+b.height/2-7,14,14);
            return;
        }
        if (caster.kit==Kit.PICCOLO) {
            int x=b.direction>0?b.x:b.x-b.length, y=b.y+b.height/2;
            g.setColor(new Color(0x9733d6));
            g.fillRoundRect(x,y-8,b.length,16,16,16);
            g.setColor(Color.WHITE);
            g.fillRect(x,y-3,b.length,6);
            var stroke=g.getStroke();
            var gold=new Color(0xffd13b);
            var violet=new Color(0xea92ff);
            g.setStroke(new BasicStroke(4));
            for(int i=0;i<b.length;i+=4) {
                double phase=i*0.10-b.age*0.55;
                g.setColor(Math.cos(phase)>0?gold:violet);
                g.drawLine(b.x+b.direction*i,y+(int)(13*Math.sin(phase)),
                        b.x+b.direction*(i+4),y+(int)(13*Math.sin(phase+0.4)));
            }
            g.setStroke(stroke);
            return;
        }
        boolean masenko=caster.kit==Kit.GOHAN;
        var frames=masenko?MASENKO:caster.kit==Kit.VEGETA?FLASH:caster.has(Effect.Kind.SUPER)?MEGA:KAME;
        boolean flash=frames==FLASH;
        int phase=(b.age-b.start)/Tuning.PULSE_TICKS;
        int loop=flash?3:1;
        var ray=frames[phase<loop?phase:loop+(phase-loop)%(frames.length-loop)];
        int h=b.height,d=b.direction,length=b.length;
        if (ray.back()==null || ray.body()==null || ray.head()==null) {
            int left=d>0?b.x:b.x-length;
            if (masenko) {
                int width=length-h;
                g.setColor(new Color(255,143,16,145));
                g.fillRoundRect(left,b.y,length,h,h,h);
                g.setColor(new Color(0xffdf42));
                g.fillRoundRect(left,b.y+7,length,h-14,h,h);
                g.setColor(Color.WHITE);
                g.fillRoundRect(left+6,b.y+h/3,length-12,h/3,h/3,h/3);
                g.fillOval(left+(d>0?width:0)+12,b.y+12,h-24,h-24);
                for(int i=0;i<5;i++) {
                    int x=left+20+(i*93+b.age*19)%width;
                    g.fillRect(x,b.y+12,40,3);
                    g.fillRect(x,b.y+h-15,40,3);
                }
                return;
            }
            g.setColor(flash?Color.YELLOW:Color.CYAN);
            g.fillRect(left,b.y,length,h);
            g.setColor(Color.WHITE);
            g.fillRect(left,b.y+h/4,length,h/2);
            return;
        }
        int join=flash?8:h/3;
        int margin=flash?h/5:h/6;
        images.draw(g,ray.body(),b.x+d*join,b.y+margin,d*(length-h/2-join),h-2*margin);
        int inset=flash?40:8;
        if (ray.sparks()!=null) images.draw(g,ray.sparks(),b.x-d*inset,b.y,d*h/4,h);
        images.draw(g,ray.back(),b.x-d*inset,b.y,d*h,h);
        images.draw(g,ray.head(),b.x+d*(length-h),b.y,d*h,h);
    }

    static void energy(Graphics2D g,IslandMatch art,MatchEngine m,int side,FrameState f,
                       FxTimeline fx,boolean finishing) {
        int d=f.direction(),x=f.x()+64+55*d,y=f.y()+58;
        if (f.fighter()==FighterDef.PICCOLO && f.action()==src.entity.Action.Kame) y=f.y()+Tuning.MAKANKO_CENTER_Y;
        var color=src.ui.Theme.seat(side);
        var shot=m.shots[side-1];
        var beam=m.beams[side-1];
        var fighter=side==1?m.p1:m.p2;
        drawDance(g,fighter);
        drawBarrage(g,fighter);
        drawStorm(g,fighter);
        if (f.fighter()==FighterDef.NAPPA && f.action()==src.entity.Action.Kame) {
            x=f.x()+64+d*Tuning.CANNON_X;
            y=f.y()+Tuning.CANNON_Y;
        }
        drawHakai(g,fighter);
        drawBall(g,fighter.ball);
        boolean charge=f.fighter()!=FighterDef.BEERUS && f.fighter()!=FighterDef.ANDROID18 && (f.fighter()!=FighterDef.NAPPA || f.age()<=beam.end)
                && f.fighter()!=FighterDef.CELL && f.fighter()!=FighterDef.FRIEZA && f.action()==src.entity.Action.Kame;
        if(charge || f.action()==src.entity.Action.Skill) {
            int t=f.age();
            int start=beam.start,end=beam.end;
            int r=charge?(t<start?40-t*16/start: t<=end?37:Math.max(0,60-t)):32-3*t;
            if(fx.flash()) art.glow(g,side,x,y,r+14);
            g.setStroke(new BasicStroke(3));
            for(int i=0;i<3;i++) {
                int a=120*i+(art.reduced?0:t*11);
                g.setColor(color);
                g.drawArc(x-r/2,y-r,r,2*r,a,91);
                g.setColor(Color.WHITE);
                g.drawArc(x-r/2,y-r,r,2*r,a,36);
            }
        }
        if(shot.active) {
            var box=shot.box();
            int sx=box.x()+22,sy=box.y()+20;
            int tail=shot.age<=4?x:sx-84*shot.direction;
            int ty=shot.age<=4?y:sy;
            g.setColor(color);
            g.fillPolygon(new int[]{tail,sx,sx},new int[]{ty,sy-16,sy+16},3);
            art.glow(g,side,sx,sy,fx.flash()?58:36);
            g.setColor(Color.WHITE);
            g.fillOval(sx-14,sy-11,28,22);
            g.setStroke(new BasicStroke(2));
            g.drawArc(sx-22,sy-19,44,38,shot.direction==1?-72:108,144);
        }
        var hit=fx.hit(3-side);
        if(beam.active || (finishing && f.fighter()!=FighterDef.ANDROID18 && hit!=null && hit.tick()==m.tick && hit.source()==src.entity.Action.Kame)) {
            drawBeam(g,art.images,beam,side==1?m.p1:m.p2);
            art.glow(g,side,x,y,68);
        }
    }
}
