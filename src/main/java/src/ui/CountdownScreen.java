package src.ui;

import java.awt.*;
import src.app.MatchConfig;
import src.render.StageRenderer;
import static src.ui.Theme.*;

public final class CountdownScreen extends Scene {
    private final src.render.IslandMatch island;
    private final MatchConfig config;
    private final transient StageRenderer stage;
    private final Runnable begin;
    private int remaining=180;
    public CountdownScreen(MatchConfig config,Runnable begin,Runnable cancel) {
        this(config,begin,cancel,null);
    }
    public CountdownScreen(MatchConfig config,Runnable begin,Runnable cancel,src.render.IslandMatch island) {
        super(cancel);
        this.island=island;
        this.config=config;
        this.begin=begin;
        stage=StageRenderer.forStage(config.stage(),0,island==null || island.reduced);
    }
    public void tick() {
        if (remaining>0 && --remaining==0) begin.run();
    }
    public int number() { return (remaining+59)/60; }
    @Override protected void paintScene(Graphics2D g) {
        stage.backdrop(g,0,180-remaining);
        g.setColor(new Color(10,20,38,165));
        g.fillRect(0,0,1280,720);
        center(g,island==null?"SẴN SÀNG":config.stage().label()+"   /   GOKU  ×  VEGETA",640,215,44,PAPER);
        center(g,String.valueOf(number()),640,479,247,GOLD);
        center(g,"Esc   Quay lại",640,642,24,PAPER);
    }
}
