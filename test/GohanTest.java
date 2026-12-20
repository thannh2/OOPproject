import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import src.app.*;
import src.combat.*;
import src.input.*;
import src.ui.SelectScreen;
import static java.awt.event.KeyEvent.*;
import static org.junit.jupiter.api.Assertions.*;

class GohanTest {
    private int bottom(BufferedImage image) {
        for(int y=image.getHeight()-1;y>=0;y--)
            for(int x=0;x<image.getWidth();x++)
                if((image.getRGB(x,y)>>>24)>0) return y;
        throw new AssertionError("Empty sprite");
    }

    @Test void frames() throws Exception {
        var raw=Path.of("res/gohan");
        var hd=Path.of("res/hd/gohan");
        try(var files=Files.list(raw);var copies=Files.list(hd)) {
            assertEquals(56,files.count());
            assertEquals(56,copies.count());
        }
        try(var files=Files.list(raw)) {
            for(var file:files.toList()) {
                String name=file.getFileName().toString();
                var frame=ImageIO.read(file.toFile());
                var large=ImageIO.read(hd.resolve(name).toFile());
                assertTrue(frame.getColorModel().hasAlpha() && large.getColorModel().hasAlpha(),name);
                assertEquals(120,frame.getWidth());
                assertEquals(120,frame.getHeight());
                assertTrue(large.getWidth()>=240 && large.getHeight()>=240);
                var ref=Path.of("res/goku",name.replace("guard","idle"));
                if(!Files.exists(ref)) ref=Path.of("res/goku",name.substring(1));
                assertEquals(bottom(ImageIO.read(ref.toFile())),bottom(frame),2,name);
            }
        }
    }

    @Test void selectAndFinish() throws Exception {
        var model=new SelectionModel();
        SwingUtilities.invokeAndWait(()->{
            var screen=new SelectScreen(model,KeyMap.DEFAULT,()->{},()->{});
            screen.navigate(VK_J);
            screen.navigate(VK_RIGHT);
            screen.navigate(VK_RIGHT);
            screen.navigate(VK_RIGHT);
            screen.navigate(VK_RIGHT);
            screen.navigate(VK_RIGHT);
            screen.navigate(VK_7);
        });
        assertEquals(FighterDef.GOHAN,model.second());
        var match=model.lock(MatchConfig.StageId.MAP0).newMatch();
        var shot=new InputFrame(0,Set.of(InputFrame.Button.SHOT),Set.of());
        for(int i=0;i<3600 && match.outcome()==MatchEngine.Outcome.ACTIVE;i++) {
            match.step(InputFrame.EMPTY,i%75==0?shot:InputFrame.EMPTY);
            match.drainEvents();
        }
        assertEquals(MatchEngine.Outcome.P2,match.outcome());
    }
}
