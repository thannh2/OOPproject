package src.render;

import java.awt.*;
import src.combat.*;

public final class DebugOverlay {
    private DebugOverlay() {}
    public static void draw(Graphics2D g, MatchEngine match) {
        g.setColor(Color.WHITE);
        g.drawString("Tick " + match.tick, 600, 95);
        for (var shot : match.shots) box(g,shot.box(),Color.RED);
        for (var beam : match.beams) box(g,beam.box(),Color.RED);
        for (var fighter : new FighterState[]{match.p1, match.p2}) {
            box(g, MoveDef.body(fighter), Color.YELLOW);
            box(g, MoveDef.hurt(fighter), Color.CYAN);
            box(g, MoveDef.attack(fighter), Color.RED);
        }
    }
    private static void box(Graphics2D g, Box b, Color color) {
        if (b.width() <= 0 || b.height() <= 0) return;
        g.setColor(color);
        g.drawRect(b.x(), b.y(), b.width()-1, b.height()-1);
    }
}
