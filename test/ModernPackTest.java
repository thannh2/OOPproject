package src.assets;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ModernPackTest {
    @Test void failClosed() {
        var files=Map.of("page.png","abc".getBytes());
        String row="ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad  page.png";
        assertNotNull(ModernPack.verify("demo",List.of(row),files::get));
        for(var bad:List.of(List.of(row,row),List.of(row.replace("page","Page")),
                List.of(row.replace("page","../page")),List.of("0"+row.substring(1)),List.of(row.replace("page","lost"))))
            assertNull(ModernPack.verify("demo",bad,files::get));
        assertNull(ModernPack.verify("",List.of(row),files::get));
        assertNull(ModernPack.load("../saiyans"));
        assertDoesNotThrow(()->new src.ui.HomeScreen(()->{},()->{},()->{},()->{}));
    }
}
