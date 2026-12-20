package src.ui;

import java.awt.*;
import src.render.DeviceImages;
import src.assets.AssetStore;
import src.app.MatchConfig.StageId;
import src.render.StageRenderer;
import static src.ui.Theme.*;

public final class HomeScreen extends Scene {
    private final transient DeviceImages heroes=new DeviceImages(2);
    private final Image hero;
    private final transient StageRenderer sky=StageRenderer.forStage(StageId.MAP3,0,false);
    private int tick;
    private static final Color[] mist=new Color[60];
    static {
        for(int i=0;i<mist.length;i++) mist[i]=new Color(255,236,137,150-i*2);
    }

    public void tick() { tick=(tick+1)%36000; }
    int heroY() { return 56+(int)Math.round(11*Math.sin(tick*Math.PI/72)); }

    public HomeScreen(Runnable start,Runnable help,Runnable settings,Runnable exit) {
        this(start,help,settings,exit,()->{},()->{});
    }

    public HomeScreen(Runnable start,Runnable help,Runnable settings,Runnable exit,Runnable practice,Runnable cpu) {
        this(start,help,settings,exit,practice,cpu,null);
    }

    public HomeScreen(Runnable start,Runnable help,Runnable settings,Runnable exit,Runnable practice,Runnable cpu,Runnable sample) {
        this(start,help,settings,exit,practice,cpu,sample,null);
    }

    public HomeScreen(Runnable start,Runnable help,Runnable settings,Runnable exit,Runnable practice,Runnable cpu,Runnable sample,Runnable moves) {
        super(() -> {});
        String path="/res/hd/menu/songokumenu.png";
        hero=getClass().getResource(path)==null ? null : AssetStore.image(path);
        button("Đấu hai người",96,276,420,53,start);
        button("Hướng dẫn",96,336,420,53,help);
        button("Cài đặt",96,396,420,53,settings);
        button("Luyện tập",96,456,420,53,practice);
        button("Đấu máy",96,516,420,53,cpu);
        button("Thoát game",96,576,420,53,exit);
        if(moves!=null) button("Chiêu thức",760,506,436,58,moves);
        if(sample!=null) button("Đấu mở rộng  ·  Đảo Kame",760,578,436,58,sample);
    }

    @Override protected void paintScene(Graphics2D g) {
        sky.animate(g,0,tick+180);
        g.setColor(GOLD);
        g.fillPolygon(new int[]{0,766,534,0},new int[]{0,0,720,720},4);
        g.setColor(INK);
        g.fillPolygon(new int[]{0,756,524,0},new int[]{0,0,720,720},4);
        if(hero!=null) {
            int y=heroY();
            for(int i=0;i<6;i++) {
                int age=(tick+i*10)%60,size=30-age/3;
                g.setColor(mist[age]);
                g.fillOval(1090+age*3,y+416+(i%3)*13-age/2,size,size*2/3);
            }
            heroes.draw(g,hero,702,y,444,592);
        }
        g.setColor(BLUE);
        for(int x=100;x<174;x+=20) g.fillPolygon(new int[]{x,x+13,x+4,x-9},new int[]{60,60,78,78},4);
        text(g,"ĐỐI KHÁNG  /  1 VS 1",196,78,22,BLUE);
        g.shear(-0.13,0);
        g.setFont(font(91));
        g.setColor(new Color(0xB3462E));
        g.drawString("DRAGON",124,182);
        g.setColor(GOLD);
        g.drawString("DRAGON",124,176);
        g.setFont(font(69));
        g.setColor(PAPER);
        g.drawString("SMASH BALL",120,253);
        g.setColor(ORANGE);
        g.drawString("Z",120+g.getFontMetrics().stringWidth("SMASH BALL")+10,253);
        g.shear(0.13,0);
        text(g,"↑ ↓   Chọn      Enter   Xác nhận",100,666,22,MUTED);
    }
}
