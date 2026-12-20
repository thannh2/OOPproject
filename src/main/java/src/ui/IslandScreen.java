package src.ui;

import java.awt.*;
import src.render.IslandMatch;
import static src.ui.Theme.*;

public final class IslandScreen extends Scene {
    private final IslandMatch art;
    public IslandScreen(IslandMatch art,Runnable start,Runnable survival,Runnable cycle,Runnable controls,Runnable home) {
        this(art,start,survival,cycle,controls,home,0);
    }
    /** best, when above 0, is shown on the survival button. */
    public IslandScreen(IslandMatch art,Runnable start,Runnable survival,Runnable cycle,Runnable controls,Runnable home,int best) {
        super(home);
        this.art=art;
        button("Bắt đầu",446,378,388,60,start);
        button(survivalLabel(best),446,448,388,54,survival);
        var fx=button(art.reduced?"Đã giảm chuyển động":"Hiệu ứng   ·   "+new String[]{"Tắt","Thấp","Cao"}[art.level],
                446,512,388,54,cycle);
        fx.setEnabled(!art.reduced);
        button("Phím điều khiển",446,576,388,54,controls);
        button("Quay lại",446,640,388,54,home);
    }
    public static String survivalLabel(int best) {
        return best>0 ? "Sinh tồn   ·   Kỷ lục "+best : "Sinh tồn";
    }
    @Override protected void paintScene(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        art.stage.backdrop(g,0,0);

        g.setColor(new Color(5,12,31,145));
        g.fillRect(0,0,1280,720);
        center(g,"ĐẤU MỞ RỘNG     /     2 NGƯỜI",640,78,23,BLUE);
        center(g,"ĐẢO KAME",640,170,82,PAPER);
        center(g,"60 giây mỗi hiệp    ·    Thắng 2 hiệp    ·    Luật nâng cao",640,211,24,PAPER);
        center(g,"GOKU    /    P1",236,240,30,BLUE);
        center(g,"P2    /    VEGETA",1044,240,30,ORANGE);
        g.scale(3.5,3.5);
        art.fighters.idle(g,1,11,67);
        art.fighters.idle(g,2,227,67);
    }
}
