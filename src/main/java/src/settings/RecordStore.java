package src.settings;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/** Survival best, kept in its own file so settings.properties stays as it was. */
public final class RecordStore {
    private final Path file;
    public RecordStore(Path dir) { file=dir.resolve("survival.properties"); }
    public static RecordStore local() { return new RecordStore(SettingsStore.localDir()); }

    /** 0 when the file is missing or unreadable: a lost record must not stop the game. */
    public int best() {
        if (Files.notExists(file)) return 0;
        try (var in=Files.newInputStream(file)) {
            var p=new Properties();
            p.load(in);
            return Math.max(0,Integer.parseInt(p.getProperty("best","0").trim()));
        } catch (IOException | IllegalArgumentException ex) {
            return 0;
        }
    }

    public void save(int best) throws IOException {
        var p=new Properties();
        p.setProperty("best",""+best);
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),"survival-",".tmp");
        try {
            try (var out=Files.newOutputStream(tmp)) { p.store(out,"Dragon Smash Ball Z"); }
            Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
