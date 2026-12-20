package src.render;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import src.app.MatchConfig.StageId;
import src.assets.AssetStore;

/** Overscan for pan and shake. Prepare at 1.5 device pixels per logical pixel. */
final class StageLayers {
    private static final EnumMap<StageId,StageLayers> cache=new EnumMap<>(StageId.class);
    static synchronized StageLayers get(StageId id) {
        return cache.computeIfAbsent(id,StageLayers::new);
    }

    final BufferedImage landscape,floor;
    final int top,edge,overlap;

    private StageLayers(StageId id) {
        String name=switch(id) {
            case MAP0 -> "grass";
            case MAP1 -> "ruins";
            case MAP2 -> "ocean";
            case MAP3 -> throw new IllegalArgumentException("Island uses sea and house");
        };
        var atlas=AssetStore.image("/res/stages/"+name+"/atlas.png");
        top=id==StageId.MAP2?36:12;
        edge=id==StageId.MAP2?486:530;
        overlap=id==StageId.MAP0?42:8;
        int bottom=switch(id) {
            case MAP0 -> 570;
            case MAP1 -> 600;
            default -> 515;
        };
        landscape=strip(atlas,0,bottom,edge-top+overlap,true);
        floor=strip(atlas,id==StageId.MAP0?838:id==StageId.MAP1?880:844,1024,720-edge,id==StageId.MAP0);
    }

    private static BufferedImage strip(BufferedImage atlas,int start,int end,int height,boolean alpha) {
        var image=new BufferedImage(2112,height*3/2,alpha?BufferedImage.TYPE_INT_ARGB_PRE:BufferedImage.TYPE_INT_RGB);
        var g=image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(atlas,0,0,image.getWidth(),image.getHeight(),0,start,atlas.getWidth(),end,null);
        g.dispose();
        return image;
    }
}
