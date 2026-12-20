import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.app.*;
import src.assets.AssetStore;
import src.input.KeyMap;
import src.ui.*;

class HdUiTest {
    private static BufferedImage paint(Scene scene) {
        scene.setSize(1280,720);
        scene.doLayout();
        var image=new BufferedImage(2560,1440,BufferedImage.TYPE_INT_RGB);
        var g=image.createGraphics();
        g.scale(2,2);
        scene.paint(g);
        g.dispose();
        return image;
    }

    private static void check(BufferedImage screen,String path,int x,int y,int w,int h) {
        var src=AssetStore.image("/res/hd/"+path+".png");
        assertTrue(src.getWidth()>=2*w && src.getHeight()>=2*h,path);
        var reference=new BufferedImage(2*w,2*h,BufferedImage.TYPE_INT_ARGB);
        var g=reference.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src,0,0,2*w,2*h,null);
        g.dispose();
        int count=0,matched=0;
        // Skip seat badges across the top of the tiles.
        for(int j=w==100?56:0;j<2*h;j++) for(int i=0;i<2*w;i++) {
            int pixel=reference.getRGB(i,j);
            if((pixel>>>24)!=255) continue;
            count++;
            if(screen.getRGB(2*x+i,2*y+j)==pixel) matched++;
        }
        assertTrue(count>1000 && matched>=.99*count,path+" "+matched+"/"+count);
    }

    @Test void retinaSelectionAndCards() throws Exception {
        SwingUtilities.invokeAndWait(()->{
            Runnable noop=()->{};
            var model=new SelectionModel();
            var select=paint(new SelectScreen(model,KeyMap.DEFAULT,noop,noop));
            check(select,"goku/idle",42,188,256,240);
            check(select,"vegeta/ridle",982,188,256,240);
            check(select,"map/goku",351,106,100,100);
            check(select,"map/vegeta",667,106,100,100);
            model.pick(2);
            model.pick(0);
            select=paint(new SelectScreen(model,KeyMap.DEFAULT,noop,noop));
            check(select,"vegeta/vegetaIdle",42,188,256,240);
            check(select,"goku/ridle",982,188,256,240);
            var versus=paint(new VersusScreen(MatchConfig.DEFAULT,noop,noop,noop,c->{}));
            check(versus,"cards/gokuCard",90,152,300,439);
            check(versus,"cards/vegetaCard",890,152,300,439);
        });
    }
}
