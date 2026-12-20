package src.ui;

import java.awt.*;

public record Viewport(int x, int y, double scale) {
    public static Viewport fit(int width, int height) {
        double scale = Math.min(width / 1280.0, height / 720.0);
        return new Viewport((int)Math.round((width-1280*scale)/2),
                (int)Math.round((height-720*scale)/2),scale);
    }

    private int pixels(int logical) { return (int)Math.round(logical*scale); }

    public Point logical(int px,int py) {
        if (!bounds(0,0,1280,720).contains(px,py)) return null;
        return new Point((int)Math.round((px-x)/scale),(int)Math.round((py-y)/scale));
    }

    public Rectangle bounds(int u,int v,int w,int h) {
        return new Rectangle(x+pixels(u),y+pixels(v),pixels(u+w)-pixels(u),pixels(v+h)-pixels(v));
    }

    public Graphics2D graphics(Graphics original) {
        Graphics2D g=(Graphics2D)original.create();
        g.clip(bounds(0,0,1280,720));
        g.translate(x,y);
        g.scale(scale,scale);
        Theme.quality(g);
        return g;
    }
}
