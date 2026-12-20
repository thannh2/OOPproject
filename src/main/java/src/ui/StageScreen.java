package src.ui;

import java.awt.*;
import java.util.function.Consumer;
import src.app.MatchConfig.StageId;
import src.render.StageRenderer;
import static src.ui.Theme.*;

public final class StageScreen extends Scene {
    public static String name(StageId stage) { return stage.label(); }

    public StageScreen(StageId current,Consumer<StageId> select,Runnable back) {
        super(back);
        for(var stage : StageId.values()) {
            int i=stage.ordinal();
            var image=StageRenderer.preview(stage);
            var tile=new MenuButton(name(stage),()->select.accept(stage)) {
                @Override protected void paintComponent(Graphics graphics) {
                    var g=(Graphics2D)graphics.create();
                    quality(g);
                    g.scale(getWidth()/410.0,getHeight()/246.0);
                    g.drawImage(image,0,0,410,246,null);
                    g.setColor(new Color(8,16,32,225));
                    g.fillRect(0,195,410,51);
                    text(g,"0"+(i+1),18,230,24,GOLD);
                    text(g,name(stage),74,230,24,PAPER);
                    g.setColor(selected()?GOLD:getModel().isRollover()?BLUE:LINE);
                    g.setStroke(new BasicStroke(6));
                    g.drawRect(3,3,404,240);
                    g.dispose();
                }
            };
            place(tile,218+(i%2)*434,117+(i/2)*266,410,246);
            if(current==stage) focus(tile);
        }
        button("Quay lại",975,650,240,52,back);
    }

    @Override protected void paintScene(Graphics2D g) {
        backdrop(g);
        heading(g,"Chọn sân đấu","← →   Chọn sân       Enter   Xác nhận       Esc   Quay lại");
    }
}
