import java.nio.file.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PiccoloAssetsTest {
    private int foot(BufferedImage image) {
        for(int y=image.getHeight()-1;y>=0;y--)
            for(int x=0;x<image.getWidth();x++)
                if((image.getRGB(x,y)>>>24)!=0) return y;
        return -1;
    }

    @Test void indexedFramesAndAnchor() throws Exception { check("piccolo"); }
    @Test void friezaFramesAndAnchor() throws Exception { check("frieza"); }

    @Test void cellFramesAndAnchor() throws Exception { check("cell"); }
    @Test void buuFramesAndAnchor() throws Exception { check("buu"); }
    @Test void beerusFramesAndAnchor() throws Exception { check("beerus"); }
    @Test void android18FramesAndAnchor() throws Exception { check("android18"); }
    @Test void nappaFramesAndAnchor() throws Exception { check("nappa"); }
    @Test void kameFramesAndAnchor() throws Exception { check("kame-sennin"); }

    @Test void gohanSsjFramesAndAnchor() throws Exception { check("gohan-ssj"); }

    private void check(String fighter) throws Exception {
        int baseline=foot(ImageIO.read(Path.of("res/goku/idle.png").toFile()));
        for(String dir:new String[]{"res/"+fighter,"res/hd/"+fighter}) {
            java.util.List<Path> pngs;
            try(var files=Files.list(Path.of(dir))) {
                pngs=files.filter(p->p.toString().endsWith(".png")).toList();
            }
            assertEquals(58,pngs.size(),dir);
            int scale=dir.contains("hd")?2:1;
            for(Path file:pngs) {
                String name=file.getFileName().toString();
                var image=ImageIO.read(file.toFile());
                assertEquals(120*scale,image.getWidth());
                assertEquals(120*scale,image.getHeight());
                assertTrue(image.getColorModel().hasAlpha());
                assertEquals(0,image.getRGB(0,0)>>>24);
                int bottom=foot(image);
                assertTrue(bottom>=0,name);
                if(name.contains("idle")) assertTrue(Math.abs(bottom/scale-baseline)<=2,name);
            }
        }
    }
}
