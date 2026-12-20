import org.junit.jupiter.api.Test;
import java.util.jar.JarFile;
import static org.junit.jupiter.api.Assertions.*;

class DistributionTest {
    @Test void executableMediaOnly() throws Exception {
        try (var jar = new JarFile("build/libs/dragon-smash-ball.jar")) {
            assertEquals("src.main.Main", jar.getManifest().getMainAttributes().getValue("Main-Class"));
            assertNotNull(jar.getEntry("src/main/Main.class"));
            assertNotNull(jar.getEntry("res/imagesUI/menu/title.png"));
            assertFalse(jar.stream().anyMatch(e -> e.getName().matches(".*(Test.class|[.]java|[.]sh)$")));
        }
    }
}
