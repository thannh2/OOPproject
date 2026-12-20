package src.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import src.app.MatchConfig.StageId;
import src.assets.AssetStore;
import java.util.EnumMap;
import java.awt.geom.AffineTransform;
import src.combat.*;

/** One solar orbit per round, sampled only from the simulation clock. */
public final class StageRenderer {
    public static final int GROUND=Motion.FLOOR+118;
    private static final int HORIZON=392;
    private static final BufferedImage house,sea,cloud,stars,sun,moon,gulls;
    private final int rainCount;
    private BufferedImage rain;
    // A single texture keeps every time of day resident on the Java2D Metal pipeline.
    private static final int BAND=8;
    private static final BufferedImage skies;
    private final boolean reduced;

    private final StageId id;
    private final StageLayers layers;
    private static final EnumMap<StageId,BufferedImage> previews=new EnumMap<>(StageId.class);

    public static StageRenderer forStage(StageId id,int level,boolean reduced) {
        return new StageRenderer(id,new FxTimeline(level,reduced).particles(),reduced);
    }

    public static synchronized BufferedImage preview(StageId id) {
        return previews.computeIfAbsent(id,key->{
            var image=new BufferedImage(1920,1080,BufferedImage.TYPE_INT_RGB);
            var g=image.createGraphics();
            g.scale(1.5,1.5);
            forStage(key,0,true).backdrop(g,0,key==StageId.MAP0?2220:540);
            g.dispose();
            return image;
        });
    }

    static {
        var pack=src.assets.ModernPack.load("island");
        house=pack==null?null:pack.image("house.png");
        sea=pack==null?null:pack.image("sea.png");
        cloud=pack==null?null:pack.image("cloud.png");
        sun=orb(false);
        moon=orb(true);
        stars=stars();
        gulls=birds();
        skies=new BufferedImage(181*BAND,HORIZON,BufferedImage.TYPE_INT_RGB);
        var skyPainter=skies.createGraphics();
        for(int i=0;i<=180;i++) {
            double elevation=i/90.0-1;
            double daylight=Math.clamp((elevation+.25)*2,0,1);
            double sunset=Math.max(0,1-Math.abs(elevation)*2.25);
            Color top=mix(mix(0x050e37,0x0065cb,daylight).getRGB(),0x6a4095,sunset);
            Color bottom=mix(mix(0x4e77ba,0x83f3ff,daylight).getRGB(),0xff974c,sunset);
            skyPainter.setPaint(new GradientPaint(0,0,top,0,HORIZON,bottom));
            skyPainter.fillRect(i*BAND,0,BAND,HORIZON);
        }
        skyPainter.dispose();
    }

    private StageRenderer(StageId id,int count,boolean reduced) {
        this.id=id;
        layers=id==StageId.MAP3?null:StageLayers.get(id);
        this.reduced=reduced;
        rainCount=count;
    }

    private static Color mix(int a,int b,double t) {
        Color x=new Color(a),y=new Color(b);
        return new Color((int)(x.getRed()*(1-t)+y.getRed()*t),
                (int)(x.getGreen()*(1-t)+y.getGreen()*t),(int)(x.getBlue()*(1-t)+y.getBlue()*t));
    }

    private static Color[] palette(int rgb) {
        Color[] colors=new Color[256];
        for(int i=0;i<256;i++) colors[i]=new Color(rgb | i<<24,true);
        return colors;
    }
    private static final Color[] glints=palette(0xfffcda),glow=palette(0xd0ff41),
            sparks=palette(0xffff8a),smoke=palette(0x2e2330),shadow=palette(0x120f32),
            twilight=palette(0xff631c),blue=palette(0x091148),clouds=palette(0x0e123f),
            window=palette(0xffc75d),lamp=palette(0xffeda2);
    private static final Color grass=new Color(85,143,33,160),fire=new Color(255,178,99,174),
            gold=new Color(255,187,72,195);

    private static BufferedImage orb(boolean night) {
        var image=new BufferedImage(384,384,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=image.createGraphics();
        src.ui.Theme.quality(g);
        Color edge=night?new Color(161,209,255,130):new Color(255,213,72,210);
        g.setPaint(new RadialGradientPaint(192,192,192,new float[]{0,.25f,.3f,.56f,1},
                new Color[]{Color.WHITE,Color.WHITE,edge,new Color(255,250,218,53),new Color(255,255,255,0)}));
        g.fillRect(0,0,384,384);
        if(night) {
            g.setColor(new Color(143,180,222,95));
            g.fillOval(162,161,28,30);
            g.fillOval(202,200,15,16);
            g.fillOval(180,177,20,19);
        }
        g.dispose();
        return image;
    }

    private static BufferedImage stars() {
        var layer=new BufferedImage(1280,HORIZON,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=layer.createGraphics();
        var rand=new Random(55);
        for(int i=0;i<430;i++) {
            int x=rand.nextInt(1280),y=rand.nextInt(HORIZON);
            g.setColor(new Color(221,249,255,55+rand.nextInt(200)));
            g.fillRect(x,y,2,2);
            if(i%15==0) {
                g.fillRect(x-3,y,7,1);
                g.fillRect(x,y-3,1,7);
            }
        }
        g.dispose();
        return layer;
    }

    private static BufferedImage birds() {
        var sheet=new BufferedImage(480,40,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=sheet.createGraphics();
        src.ui.Theme.quality(g);
        for(int i=0;i<8;i++) {
            int x=i*60+30,flap=(int)(14*Math.sin(i*Math.PI/4));
            g.setColor(new Color(0x143054));
            g.fillPolygon(new int[]{x-28,x-10,x,x+10,x+28,x+10,x,x-10},
                    new int[]{21-flap,14-flap/2,20,14-flap/2,21-flap,18-flap/2,26,18-flap/2},8);
            g.setColor(Color.WHITE);
            g.fillOval(x-5,19,13,4);
        }
        g.dispose();
        return sheet;
    }

    private static BufferedImage rainLayer(int count) {
        var layer=new BufferedImage(1280,720,BufferedImage.TYPE_INT_ARGB_PRE);
        var g=layer.createGraphics();
        var random=new Random(233);
        for(int i=0;i<count;i++) {
            int x=random.nextInt(1280),y=random.nextInt(720),len=10+random.nextInt(24);
            g.setColor(new Color(193,235,255,70+random.nextInt(95)));
            g.drawLine(x,y,x-len/3,y+len);
        }
        g.dispose();
        return layer;
    }

    private static double angle(long tick) {
        return (tick%RoundController.LIMIT+360)*2*Math.PI/RoundController.LIMIT;
    }
    public static double sun(long tick) { return Math.sin(angle(tick)); }
    public static boolean storm(long tick) { return tick>=2320 && tick<2880; }
    public static boolean lightning(long tick) {
        return tick>=2490 && tick<2502 || tick>=2730 && tick<2742;
    }
    public static boolean thunder(long tick) { return tick==2514 || tick==2754; }

    private static void bolt(Graphics2D g,int x) {
        int[] xs={x,x-43,x-28,x-66,x-37,x-90,x-62,x-115};
        int[] ys={98,156,163,212,208,291,280,393};
        g.setColor(new Color(139,191,255,115));
        g.setStroke(new BasicStroke(10));
        g.drawPolyline(xs,ys,xs.length);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(2));
        g.drawPolyline(xs,ys,xs.length);
        g.drawPolyline(new int[]{x-64,x-95,x-92,x-141},new int[]{211,226,245,298},4);
    }

    // Only the EDT presents frames. One worker owns the spare until its future completes.
    private BufferedImage front,spare;
    private GraphicsConfiguration device;
    private final DeviceImages rainImages=new DeviceImages(4,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    private final DeviceImages shadows=new DeviceImages(12);
    private CompletableFuture<Void> pending;
    private long shown;
    private int shownPan,nextPan;
    private static final int STEP=3;

    public void animate(Graphics2D g,int pan,long tick) {
        var t=g.getTransform();
        double scale=t.getScaleX();
        int w=Math.max(1,(int)Math.round(1288*scale)),h=Math.max(1,(int)Math.round(720*t.getScaleY()));
        boolean resize=device!=g.getDeviceConfiguration() || front==null || front.getWidth()!=w || front.getHeight()!=h;
        if(resize || tick<shown || tick-shown>STEP*3 || Math.abs(pan-shownPan)>6) {
            if(pending!=null) pending.join();
            if(resize) {
                if(front!=null) { front.flush(); spare.flush(); }
                device=g.getDeviceConfiguration();
                front=device.createCompatibleImage(w,h,Transparency.OPAQUE);
                spare=device.createCompatibleImage(w,h,Transparency.OPAQUE);
            }
            compose(front,pan,tick);
            shown=tick;
            shownPan=pan;
            pending=null;
        } else if(tick>=shown+STEP && pending.isDone()) {
            pending.join();
            var old=front;
            front=spare;
            spare=old;
            shown+=STEP;
            shownPan=nextPan;
            pending=null;
        }
        if(pending==null) {
            nextPan=pan;
            long next=shown+STEP;
            pending=CompletableFuture.runAsync(()->compose(spare,pan,next));
        }
        DeviceImages.blit(g,t,front,(int)Math.round(t.getTranslateX()-4*scale),(int)Math.round(t.getTranslateY()));
        light=light(localTime(tick),pan);
        weather(g,tick);
    }

    private void compose(BufferedImage image,int pan,long tick) {
        var g=image.createGraphics();
        try {
            src.ui.Theme.quality(g);
            g.scale(image.getWidth()/1288.0,image.getHeight()/720.0);
            g.translate(4,0);
            // The grass strip has translucent pixels below the sky.
            if(id==StageId.MAP0) {
                g.setColor(Color.BLACK);
                g.fillRect(-4,548,1288,172);
            }
            scenery(g,pan,tick,light(localTime(tick),pan));
        } finally { g.dispose(); }
    }

    private long localTime(long tick) { return id==StageId.MAP0?tick+1800:tick; }

    public void backdrop(Graphics2D g,int pan,long tick) {
        light=light(localTime(tick),pan);
        scenery(g,pan,tick,light);
        weather(g,tick);
    }

    private void scenery(Graphics2D g,int pan,long weather,Light light) {
        long tick=localTime(weather);
        if(id==StageId.MAP3 && house==null) {
            src.ui.Theme.cover(g,AssetStore.image(id.image()),1280,720);
            return;
        }
        double altitude=sun(tick);
        float night=(float)Math.clamp(-altitude*2.5+.12,0,1);
        float dusk=(float)Math.max(0,1-Math.abs(altitude)*2.25);
        long movement=reduced?0:tick;
        int x=solarX(tick,pan);
        int y=HORIZON-(int)(211*altitude);
        int tide=(int)(4*Math.sin(movement*.042));
        int u=BAND*(int)Math.round(90+90*altitude);
        Object interpolation=g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        // Nearest keeps neighbouring bands of the atlas from bleeding into this one.
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(skies,-4,0,1284,HORIZON,u+1,0,u+BAND-1,HORIZON,null);
        g.drawImage(skies,-4,HORIZON,1284,550,u+1,HORIZON-1,u+BAND-1,HORIZON,null);
        if(night>0) {
            g.setComposite(AlphaComposite.SrcOver.derive(night));
            g.drawImage(stars,0,0,null);
            g.setComposite(AlphaComposite.SrcOver);
        }
        if(altitude>-.25) g.drawImage(sun,x-135,y-135,270,270,null);
        if(altitude<.25) g.drawImage(moon,1280-x-112,2*HORIZON-y-112,224,224,null);
        g.setComposite(AlphaComposite.SrcOver.derive(.88f-night*.66f));
        for(int i=0;i<4;i++) {
            int cx=(int)((movement*(i%2==0?2:1)/5+430L*i+300)%2000)-610+pan/2;
            int w=i%2==0?580:418;
            g.drawImage(cloud,cx,155+(i*53)%112,w,w/3,null);
        }
        g.setComposite(AlphaComposite.SrcOver);
        if(altitude>0 && !reduced) {
            for(int i=0;i<7;i++) {
                int bx=(int)((tick+180)%1650)-180+31*i;
                int by=222+(int)(22*Math.sin(tick*.013+i*.46))+Math.abs(3-i)*9;
                int frame=(int)((tick/5+i)%8)*60;
                g.drawImage(gulls,bx,by,bx+26,by+17,frame,0,frame+60,40,null);
            }
        }
        if(layers==null) {
            // Crop the fixed palm shadows printed on the bottom corners of the beach.
            g.drawImage(sea,-30+pan/3,HORIZON,1310+pan/3,732+tide,312,0,sea.getWidth()-312,sea.getHeight(),null);
            g.drawImage(house,282+pan,130,716,358,null);
            project(g,light,palmLeft,282+pan,425,238,295,0);
            project(g,light,houseMask,520+pan,425,287,295,0);
            project(g,light,palmRight,807+pan,425,191,295,0);
        } else {
            int shift=pan/2;
            g.drawImage(layers.landscape,-64+shift,layers.top,1408,layers.edge-layers.top+layers.overlap,null);
            int wave=id==StageId.MAP2?tide:0;
            g.drawImage(layers.floor,-64+pan,layers.edge+wave,1408,720-layers.edge-wave,null);
            if(id==StageId.MAP0) {
                tree(g,light,121+shift,510,125);
                tree(g,light,1158+shift,515,107);
            } else {
                int baseY=id==StageId.MAP1?510:447;
                int w=id==StageId.MAP1?222:170;
                for(int side=0;side<2;side++) {
                    int left=side==0?-64+shift:1344+shift-w;
                    cast(g,light,left,baseY,w,baseY-layers.top);
                    if(id==StageId.MAP1) cast(g,light,side==0?176+shift:980+shift,484,126,225);
                }
            }
        }
        if(!reduced && (id==StageId.MAP2 || id==StageId.MAP3)) {
            for(int i=0;i<46;i++) {
                int dx=(int)(Math.sin(i*23+tick*.046)*(26+i*2));
                int length=18+(int)(14*Math.sin(i*37+tick*.08));
                int surface=id==StageId.MAP2?420: HORIZON;
                int row=surface+i*6+(int)(3*Math.sin(tick*.053+i));
                if(layers==null && row<480 && Math.abs(light.x()+dx-640-pan)<340) continue;
                g.setColor(glints[170-i*3]);
                g.fillRect(light.x()+dx-length/2,row,length,2);
            }
        }
        if(dusk>0) {
            g.setColor(twilight[(int)(dusk*78)]);
            g.fillRect(-4,0,1288,720);
        }
        if(night>0) {
            g.setColor(blue[(int)(night*135)]);
            g.fillRect(-4,0,1288,720);
            if(layers==null) {
                // Pool of light in the front window of the house at night.
                g.setColor(window[(int)(night*154)]);
                g.fillRect(659+pan,351,16,36);
                g.fillRect(677+pan,351,17,36);
                g.setColor(lamp[(int)(night*164)]);
                g.fillRect(740+pan,358,10,16);
            }
        }
        if(!reduced) ambient(g,movement,night,pan);
        if(interpolation!=null) g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,interpolation);
        if(storm(weather)) {
            double weight=Math.min(1,Math.min(weather-2320,2880-weather)/100.0);
            g.setColor(clouds[(int)(weight*97)]);
            g.fillRect(-4,0,1288,720);
        }
    }

    private void weather(Graphics2D g,long weather) {
        if(storm(weather) && rainCount>0) {
            if(rain==null) rain=rainLayer(rainCount);
            long tick=localTime(weather);
            if(lightning(weather)) bolt(g,weather<2600?1140:242);
            int dx=(int)(tick*4%1280),dy=(int)(tick*12%720);
            for(int i=0;i<=1;i++) for(int j=-1;j<=0;j++)
                rainImages.draw(g,rain,1280*i-dx,720*j+dy,1280,720);
        }
    }

    public record Light(int x,double elevation,float opacity) {
        public double offset(double anchor,double height) {
            return (anchor-x)*height*(1.15-elevation)/850;
        }
        double depth(double height) { return height*(.14+.24*(1-elevation)); }
    }
    private static int solarX(long tick,int pan) {
        return 640-(int)(535*Math.cos(angle(tick)))+pan/4;
    }
    public static Light light(long tick,int pan) {
        double altitude=sun(tick);
        int x=solarX(tick,pan);
        return new Light(altitude<0?1280-x:x,Math.abs(altitude),
                (float)((altitude<0?.19:.60)*(.4+.6*Math.abs(altitude))));
    }
    private Light light;
    private static final BufferedImage palmLeft=islandMask(0,590);
    private static final BufferedImage houseMask=islandMask(590,710);
    private static final BufferedImage palmRight=islandMask(1300,474);

    private static BufferedImage islandMask(int start,int width) {
        return house==null?null:mask(house.getSubimage(start,0,width,731));
    }

    private static BufferedImage mask(BufferedImage image) {
        var result=new BufferedImage(image.getWidth(),image.getHeight(),BufferedImage.TYPE_INT_ARGB_PRE);
        var g=result.createGraphics();
        g.drawImage(image,0,0,null);
        g.setComposite(AlphaComposite.SrcIn);
        g.setColor(new Color(0x120f32));
        g.fillRect(0,0,result.getWidth(),result.getHeight());
        g.dispose();
        return result;
    }
    private static final ThreadLocal<AffineTransform> projection=ThreadLocal.withInitial(AffineTransform::new);
    private void project(Graphics2D g,Light light,BufferedImage shape,int x,int y,int w,int h,int lift) {
        double dx=light.offset(x+w*.5,h);
        double depth=light.depth(h);
        var transform=projection.get();
        transform.setTransform(w/(double)shape.getWidth(),0,-dx/shape.getHeight(),
                -depth/shape.getHeight(),x+dx+light.offset(x+w*.5,lift),y+depth);
        g.setComposite(AlphaComposite.SrcOver.derive(light.opacity()));
        g.drawImage(shape,transform,null);
        g.setComposite(AlphaComposite.SrcOver);
    }
    public void ground(Graphics2D g,FrameState f,BufferedImage sprite) {
        double anchor=f.x()+64;
        double x=f.x()+light.offset(anchor,Motion.FLOOR-f.y());
        var original=g.getComposite();
        g.setComposite(AlphaComposite.SrcOver.derive(light.opacity()));
        try {
            shadows.draw(g,sprite,x,GROUND,128,light.depth(118),light.offset(anchor,118),true);
        } finally { g.setComposite(original); }
    }
    private void cast(Graphics2D g,Light light,int x,int y,int w,int height) {
        int dx=(int)light.offset(x+w*.5,height),dy=(int)light.depth(height);
        g.setColor(shadow[(int)(light.opacity()*220)]);
        g.fillPolygon(new int[]{x,x+w,x+w+dx,x+dx},new int[]{y,y,y+dy,y+dy},4);
    }
    private void tree(Graphics2D g,Light light,int x,int y,int h) {
        cast(g,light,x-4,y,8,h);
        g.fillOval(x+(int)light.offset(x,h)-46,y+(int)light.depth(h)-8,92,17);
    }
    private void ambient(Graphics2D g,long t,float night,int pan) {
        if(id==StageId.MAP0) {
            g.setColor(grass);
            for(int i=0;i<140;i++) {
                int x=(i*137)%1380-50+pan,y=697+i%23;
                g.drawLine(x,y,x+(int)(6*Math.sin(.056*t+i)),y-8-i%13);
            }
            if(night>0) for(int i=0;i<55;i++) {
                int x=(i*137)%1280+(int)(12*Math.sin(t*.02+i)),y=455+i*79%164+(int)(9*Math.cos(t*.04+i));
                int alpha=(int)(night*(135+115*Math.sin(i+t*.05)));
                g.setColor(glow[alpha/5]);
                g.fillOval(x-5,y-5,13,13);
                g.setColor(sparks[alpha]);
                g.fillRect(x,y,3,3);
            }
        } else if(id==StageId.MAP1) {
            for(int i=0;i<32;i++) {
                int age=(int)((t+i*17)%190),size=18+age/3;
                int x=(i%2==0?217:1040)+pan/2+age/3+(int)(9*Math.sin(i+t*.02));
                g.setColor(smoke[55-age/4]);
                g.fillOval(x-size/2,285-age,size,size);
            }
            g.setColor(fire);
            for(int i=0;i<80;i++) {
                g.fillRect((int)((i*313+t/2)%1280),560-(int)((i*119+t)%405),3,2);
            }
            g.setColor(gold);
            for(int i=0;i<4;i++) if((t/7+i*3)%13>1)
                g.fillRect(227+pan/2,350+26*i,8,6);
        }
    }
}
