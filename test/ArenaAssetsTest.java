import org.junit.jupiter.api.Test;
import javax.imageio.ImageIO;
import java.nio.file.*;
import static org.junit.jupiter.api.Assertions.*;

class ArenaAssetsTest {
    private static int foot(Path file) throws Exception {
        var image = ImageIO.read(file.toFile());
        assertTrue(image.getColorModel().hasAlpha(), file.toString());
        for (int y = image.getHeight()-1; y >= 0; y--)
            for (int x = 0; x < image.getWidth(); x++)
                if ((image.getRGB(x,y) >>> 24) != 0) return y;
        return fail("Empty image " + file);
    }

    @Test void inventoryAndAlpha() throws Exception {
        for (String root : new String[]{"res/hd/arena"}) {
            try (var paths = Files.walk(Path.of(root))) {
                var files = paths.filter(Files::isRegularFile).toList();
                assertEquals(2*(354+293)+81, files.size());
                for (var file : files) foot(file);
            }
        }
    }

    @Test void idleFeet() throws Exception {
        for (String fighter : new String[]{"goku", "vegeta"}) {
            int ref = foot(Path.of("res", fighter, fighter.equals("goku") ? "idle.png" : "vegetaIdle.png"));
            for (String form : new String[]{"basic", "S1"})
                for (int i = 1; i <= 4; i++) {
                    var file = Path.of("res/hd/arena", fighter, form, fighter+"Idle_"+i+".png");
                    assertTrue(Math.abs(foot(file)/2-ref) <= 2, file.toString());
                }
        }
    }
}
