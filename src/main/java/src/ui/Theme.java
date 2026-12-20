package src.ui;

import java.awt.*;
import java.awt.image.BufferedImage;

public final class Theme {
    private Theme() {}
    public static final Color INK=new Color(0x101827), PANEL=new Color(0x19283E),
        PAPER=new Color(0xF6F4E8), GOLD=new Color(0xFFD354), BLUE=new Color(0x50D9F5),
        ORANGE=new Color(0xFF9262), MUTED=new Color(0xBBCCDF), LINE=new Color(0x415777);
    public static Color seat(int seat) { return seat==1 ? BLUE : ORANGE; }
    public static Font font(int size) { return new Font(Font.SANS_SERIF,Font.BOLD,size); }
    public static void quality(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
    }
    public static void text(Graphics2D g,String s,int x,int baseline,int size,Color color) {
        g.setFont(font(size));
        g.setColor(color);
        g.drawString(s,x,baseline);
    }
    public static int fit(Graphics2D g,String s,int size,int width) {
        while(size>1 && g.getFontMetrics(font(size)).stringWidth(s)>width) size--;
        return size;
    }
    public static void center(Graphics2D g,String s,int x,int baseline,int size,Color color) {
        text(g,s,x-g.getFontMetrics(font(size)).stringWidth(s)/2,baseline,size,color);
    }
    public static void cover(Graphics2D g,BufferedImage image,int w,int h) {
        double scale=Math.max((double)w/image.getWidth(),(double)h/image.getHeight());
        int iw=(int)Math.ceil(image.getWidth()*scale), ih=(int)Math.ceil(image.getHeight()*scale);
        g.drawImage(image,(w-iw)/2,(h-ih)/2,iw,ih,null);
    }
    public static void backdrop(Graphics2D g) {
        g.setPaint(new GradientPaint(0,0,new Color(0x213653),620,720,new Color(0x081222)));
        g.fillRect(0,0,1280,720);
        g.setColor(new Color(255,255,255,9));
        for (int x=0;x<1800;x+=54) g.drawLine(x,0,x-420,720);
    }
    public static void heading(Graphics2D g,String title,String tip) {
        g.setColor(GOLD);
        g.fillRect(56,38,9,44);
        text(g,title,82,76,44,PAPER);
        text(g,tip,58,688,23,MUTED);
    }
}
