import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.util.*;
import src.app.SurvivalRun;
import src.settings.RecordStore;

class RecordTest {
    @Test void savesAndLoadsBest(@TempDir Path tmp) throws Exception {
        var store=new RecordStore(tmp);
        assertEquals(0,store.best());
        store.save(7);
        assertEquals(7,new RecordStore(tmp).best());
        assertFalse(Files.exists(tmp.resolve("settings.properties")));
    }

    @Test void badFileMeansNoRecord(@TempDir Path tmp) throws Exception {
        var file=tmp.resolve("survival.properties");
        Files.writeString(file,"best=abc\n");
        assertEquals(0,new RecordStore(tmp).best());
        Files.writeString(file,"best=-3\n");
        assertEquals(0,new RecordStore(tmp).best());
    }

    @Test void unwritableConfigKeepsBestForSession(@TempDir Path tmp) throws Exception {
        // A file blocks directory creation even when the test process can bypass chmod.
        var config=Files.writeString(tmp.resolve("config"),"keep");
        var store=new RecordStore(config);
        var failed=new ArrayList<Integer>();
        var run=new SurvivalRun(store.best(),best->{
            // Same failure policy as DragonSmashBall.saveBest (JFrame needs a display).
            try { store.save(best); }
            catch (java.io.IOException | SecurityException ex) { failed.add(best); }
        });
        var win=SurvivalTest.at(run,300,80,0);
        assertDoesNotThrow(()->{ run.resolve(win); });
        assertEquals(List.of(1),failed);
        assertTrue(run.newBest());
        run.next();
        run.resolve(SurvivalTest.at(run,300,0,60));
        assertTrue(run.over() && run.newBest());
        run.restart();
        assertEquals(1,run.best());
        assertFalse(run.newBest());
        assertEquals(0,new RecordStore(config).best());
        assertEquals("keep",Files.readString(config));
    }

    @Test void runStartsFromSavedBest() {
        var run=new SurvivalRun(5,b->fail("không được báo kỷ lục thấp hơn"));
        assertEquals(5,run.best());
        run.resolve(SurvivalTest.at(run,300,80,0));
        assertEquals(5,run.best());
        run.restart();
        assertEquals(5,run.best());
    }

    @Test void reportsEachNewBest() {
        var saved=new ArrayList<Integer>();
        var run=new SurvivalRun(1,saved::add);
        run.resolve(SurvivalTest.at(run,300,80,0));
        run.next();
        run.resolve(SurvivalTest.at(run,300,80,0));
        run.next();
        run.resolve(SurvivalTest.at(run,300,80,0));
        assertEquals(List.of(2,3),saved);
    }

    @Test void islandButtonShowsBest() {
        assertEquals("Sinh tồn",src.ui.IslandScreen.survivalLabel(0));
        assertEquals("Sinh tồn   ·   Kỷ lục 4",src.ui.IslandScreen.survivalLabel(4));
    }

    @Test void newBestOnlyWhenRunBeatsOldBest() {
        var run=new SurvivalRun(1,b->{});
        run.resolve(SurvivalTest.at(run,300,80,0));
        assertFalse(run.newBest());
        run.next();
        run.resolve(SurvivalTest.at(run,300,80,0));
        assertTrue(run.newBest());
        run.restart();
        assertFalse(run.newBest());
        run.resolve(SurvivalTest.at(run,300,80,0));
        run.next();
        run.resolve(SurvivalTest.at(run,300,80,0));
        assertFalse(run.newBest(),"hòa kỷ lục 2 không tính là mới");
    }
}
