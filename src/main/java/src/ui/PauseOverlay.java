package src.ui;

import java.awt.*;
import static src.ui.Theme.*;

public final class PauseOverlay extends Scene {
    public PauseOverlay(Runnable resume,Runnable menu,Runnable exit) {
        super(resume);
        setOpaque(false);
        button("Tiếp tục",418,285,444,66,resume);
        button("Quay lại màn hình chính",418,368,444,66,menu);
        button("Thoát trò chơi",418,451,444,66,exit);
    }
    static void shade(Graphics2D g) {
        g.setColor(new Color(5,10,20,185));
        g.fillRect(0,0,1280,720);
        g.setColor(INK);
        g.fillRoundRect(317,117,646,486,24,24);
        g.setColor(GOLD);
        g.fillRect(548,117,184,6);
    }
    @Override protected void paintScene(Graphics2D g) {
        shade(g);
        center(g,"TẠM DỪNG",640,228,53,PAPER);
        center(g,"Esc   Tiếp tục",640,567,22,MUTED);
    }
}
