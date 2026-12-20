package src.ui;

import java.awt.*;
import src.render.DeviceImages;
import src.app.MatchConfig;
import src.assets.AssetStore;
import src.assets.FighterCatalog;
import src.combat.FighterDef;
import static src.ui.Theme.*;

public final class VersusScreen extends Scene {
    private final transient DeviceImages cards=new DeviceImages(4);
    private final MatchConfig config;
    private final src.settings.Settings.Names names;
    public String player(int side) { return names.player(side); }
    public VersusScreen(MatchConfig config,Runnable play,Runnable help,Runnable back,java.util.function.Consumer<MatchConfig> update) {
        this(config,src.settings.Settings.DEFAULT.names(),play,help,back,update);
    }
    public VersusScreen(MatchConfig config,src.settings.Settings.Names names,Runnable play,Runnable help,Runnable back,java.util.function.Consumer<MatchConfig> update) {
        super(back);
        this.names=names.forMode(config.mode());
        this.config=config;
        button("Bắt đầu",445,425,390,64,play);
        button("Hướng dẫn",445,502,390,60,help);
        button("Đổi sân",445,575,390,60,back);
        if (config.mode()!=MatchConfig.Mode.TRAINING)
            button(config.rules().timed()?"Thắng 2 hiệp · 60 giây":"Một ván · Không giờ",445,350,390,56,
                    ()->update.accept(config.withRules(config.rules().toggleRounds())));
        if (config.mode().cpu()) {
            boolean easy=config.mode()==MatchConfig.Mode.CPU_EASY;
            button(easy?"Máy P2 · Dễ":"Máy P2 · Thường",445,275,390,56,()->
                update.accept(config.withMode(easy?MatchConfig.Mode.CPU_NORMAL:MatchConfig.Mode.CPU_EASY)));
        }
    }

    @Override protected void paintScene(Graphics2D g) {
        cover(g,src.render.StageRenderer.preview(config.stage()),1280,720);
        g.setColor(new Color(9,15,32,184));
        g.fillRect(0,0,1280,720);
        center(g,StageScreen.name(config.stage()),640,94,44,PAPER);
        if (config.mode()==MatchConfig.Mode.TRAINING) {
            center(g,"LUYỆN TẬP",640,190,45,GOLD);
            center(g,"F9 đổi bên  ·  F6 đổi bia",640,239,24,PAPER);
        } else if (config.mode().cpu()) center(g,"VS",640,186,70,GOLD);
        else center(g,"VS",640,235,96,GOLD);
        for(int i=1;i<=2;i++) {
            var id=i==1?config.p1():config.p2();
            int x=i==1?240:1040;
            g.setColor(seat(i));
            g.fillRect(x-154,148,308,447);
            if (id==FighterDef.GOHAN) {
                g.setColor(INK);
                g.fillRect(x-150,152,300,439);
                cards.draw(g,AssetStore.image(FighterCatalog.avatar(id)),x-150,152,300,300);
                cards.draw(g,AssetStore.image("/res/hd/gohan/idle.png"),x-70,452,140,140);
            } else cards.draw(g,AssetStore.image("/res/hd/cards/"+(id==FighterDef.CELL || id==FighterDef.BUU?id.id+"XB":id.id)+"Card.png"),x-150,152,300,439);
            center(g,player(i),x,639,fit(g,player(i),32,370),seat(i));
            center(g,id.displayName(),x,678,26,PAPER);
        }
    }
}
