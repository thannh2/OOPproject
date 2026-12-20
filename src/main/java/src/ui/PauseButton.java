package src.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Cache only the in-game pause button. Its outline otherwise flushes Metal every frame. */
public final class PauseButton extends MenuButton {
    private BufferedImage face;
    private int state;
    private Font font;

    public PauseButton(Runnable action) { super("Ⅱ  Esc",action); }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g=(Graphics2D)graphics;
        var tx=g.getTransform();
        int w=(int)Math.ceil(getWidth()*tx.getScaleX());
        int h=(int)Math.ceil(getHeight()*tx.getScaleY());
        int key=(isEnabled()?1:0) | (getModel().isPressed()?2:0)
                | (getModel().isRollover()?4:0) | (selected()?8:0);
        if(w<=0 || h<=0) return;
        if(face==null || face.getWidth()!=w || face.getHeight()!=h || key!=state || !getFont().equals(font)) {
            if(face!=null) face.flush();
            face=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB_PRE);
            var image=face.createGraphics();
            try {
                image.scale((double)w/getWidth(),(double)h/getHeight());
                super.paintComponent(image);
            } finally { image.dispose(); }
            state=key;
            font=getFont();
        }
        g.drawImage(face,0,0,getWidth(),getHeight(),null);
    }
}
