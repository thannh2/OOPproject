import org.junit.jupiter.api.Test;
import src.main.GamePanel;
import java.util.jar.JarFile;
import static org.junit.jupiter.api.Assertions.*;

class AssetStoreTest {
    @Test void exactPaths() throws Exception {
        try (var jar = new JarFile("build/libs/dragon-smash-ball.jar")) {
            for (var path : src.assets.AssetCatalog.IMAGES) {
                assertNotNull(jar.getEntry(path.substring(1)), path);
                assertSame(src.assets.AssetStore.image(path), src.assets.AssetStore.image(path));
            }
        }
        var error = assertThrows(IllegalArgumentException.class, () -> src.assets.AssetStore.image("/missing.png"));
        assertTrue(error.getMessage().contains("/missing.png"));
    }
    @Test void idle() {
        var panel = new GamePanel();
        int count = src.assets.AssetStore.decodedCount();
        var first = panel.engine().beams[0];
        var second = panel.engine().beams[1];
        for (int i=0; i<600; i++) panel.update();
        assertEquals(count, src.assets.AssetStore.decodedCount());
        assertSame(first, panel.engine().beams[0]);
        assertSame(second, panel.engine().beams[1]);
    }
}
