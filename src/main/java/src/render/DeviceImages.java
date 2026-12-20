package src.render;

import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.LinkedHashMap;

/** EDT-only cache for the viewport's positive, axis-aligned device transform. */
public final class DeviceImages {
    private record Key(Image source,int width,int height,int shear,boolean shadow,
                       boolean halfX,boolean halfY) {}
    private final LinkedHashMap<Key,BufferedImage> images=new LinkedHashMap<>(16,.75f,true);
    private final int limit;
    private final Object interpolation;
    private GraphicsConfiguration device;
    private double sx,sy;

    public DeviceImages(int limit) { this(limit,RenderingHints.VALUE_INTERPOLATION_BICUBIC); }

    DeviceImages(int limit,Object interpolation) {
        this.limit=limit;
        this.interpolation=interpolation;
    }

    public void draw(Graphics2D g,Image source,int x,int y,int w,int h) {
        draw(g,source,x,y,w,h,0,false);
    }

    void draw(Graphics2D g,Image source,double x,double y,int w,double h,double offset,boolean shadow) {
        var t=g.getTransform();
        var config=g.getDeviceConfiguration();
        if(device!=config || sx!=t.getScaleX() || sy!=t.getScaleY()) {
            images.values().forEach(Image::flush);
            images.clear();
            device=config;
            sx=t.getScaleX();
            sy=t.getScaleY();
        }
        if(sx<=0 || sy<=0 || w==0 || h<=0) return;
        double px=t.getTranslateX()+sx*(w<0?x+w:x),py=t.getTranslateY()+sy*y;
        int width=(int)Math.round(sx*w),height=(int)Math.round(sy*h);
        if(width==0 || height==0) return;
        int shear=(int)Math.round(sx*offset);
        // Preserve the half-pixel phase at 150% without caching arbitrary subpixel positions.
        boolean halfX=!shadow && px-Math.floor(px)==.5;
        boolean halfY=!shadow && py-Math.floor(py)==.5;
        var key=new Key(source,width,height,shear,shadow,halfX,halfY);
        var image=images.get(key);
        if(image==null) {
            int span=Math.abs(width)+Math.abs(shear);
            if(images.size()==limit) {
                var old=images.pollFirstEntry().getValue();
                // Sun movement changes the projection almost every tick. Recycle its backing raster.
                if(shadow && old.getWidth()>=span && old.getHeight()>=height) image=old;
                else old.flush();
            }
            if(image==null) image=device.createCompatibleImage(span,height,Transparency.TRANSLUCENT);
            var p=image.createGraphics();
            try {
                if(shadow) {
                    p.setComposite(AlphaComposite.Clear);
                    p.fillRect(0,0,image.getWidth(),image.getHeight());
                    p.setComposite(AlphaComposite.Src);
                    p.translate(Math.max(0,shear),height);
                    p.shear((double)shear/height,0);
                    p.drawImage(source,0,0,width,-height,null);
                    p.setTransform(new AffineTransform());
                    p.setComposite(AlphaComposite.SrcIn);
                    p.setColor(new Color(0x120f32));
                    p.fillRect(0,0,image.getWidth(),height);
                } else {
                    p.setRenderingHint(RenderingHints.KEY_INTERPOLATION,interpolation);
                    p.translate(halfX?.5:0,halfY?.5:0);
                    p.drawImage(source,Math.max(0,-width),0,width,height,null);
                }
            } finally { p.dispose(); }
            images.put(key,image);
        }
        blit(g,t,image,(int)Math.round(px-(halfX?.5:0))+Math.min(0,shear),
                (int)Math.round(py-(halfY?.5:0)));
    }

    static void blit(Graphics2D g,AffineTransform original,BufferedImage image,int x,int y) {
        g.setTransform(new AffineTransform());
        try { g.drawImage(image,x,y,null); }
        finally { g.setTransform(original); }
    }
}
