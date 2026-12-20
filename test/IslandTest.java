import org.junit.jupiter.api.Test;
import src.render.StageRenderer;
import static org.junit.jupiter.api.Assertions.*;

class IslandTest {
    @Test void dayNightStorm() {
        assertTrue(StageRenderer.sun(300)>0);
        assertTrue(StageRenderer.sun(2100)<0);
        assertEquals(StageRenderer.sun(300),StageRenderer.sun(3900),.001);
        assertTrue(StageRenderer.storm(2490));
        assertFalse(StageRenderer.storm(200));
        assertTrue(StageRenderer.lightning(2490));
        assertFalse(StageRenderer.lightning(2505));
    }
}
