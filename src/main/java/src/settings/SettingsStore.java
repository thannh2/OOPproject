package src.settings;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import src.input.*;
import static java.awt.event.KeyEvent.*;

public final class SettingsStore {
    private final Path file;
    public SettingsStore(Path dir) { file=dir.resolve("settings.properties"); }
    public static SettingsStore local() { return new SettingsStore(localDir()); }
    static Path localDir() {
        String dir=System.getProperty("dragon.configDir");
        return dir==null?Path.of(System.getProperty("user.home"),".dragon-smash-ball"):Path.of(dir);
    }

    public record Loaded(Settings settings,String warning) {}
    private static boolean flag(Properties values,String key) {
        return switch (values.getProperty(key,"")) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(key);
        };
    }
    private static int number(Properties values,String key) {
        return Integer.parseInt(values.getProperty(key));
    }
    private static void addSkill(Map<Integer,KeyMap> keys,int seat,int preferred) {
        var skill=new KeyMap(seat,InputFrame.Button.SKILL);
        if (keys.containsValue(skill)) return;
        if (keys.containsKey(preferred)) {
            preferred=VK_A;
            while (preferred<=VK_Z && keys.containsKey(preferred)) preferred++;
            if (preferred>VK_Z) throw new IllegalArgumentException("Không còn phím chữ");
        }
        keys.put(preferred,skill);
    }

    public Loaded load() {
        if (Files.notExists(file)) return new Loaded(Settings.DEFAULT,"");
        try (var stream=Files.newInputStream(file)) {
            Properties p=new Properties();
            p.load(stream);
            if (number(p,"version")!=1) throw new IllegalArgumentException("version");
            Map<Integer,KeyMap> keys=new HashMap<>();
            for (String k : p.stringPropertyNames()) {
                if (!k.startsWith("key.")) continue;
                var parts=p.getProperty(k).split("/",-1);
                if (parts.length!=2) throw new IllegalArgumentException(k);
                keys.put(Integer.parseInt(k.substring(4)),new KeyMap(Integer.parseInt(parts[0]),
                        InputFrame.Button.valueOf(parts[1])));
            }
            addSkill(keys,1,VK_U);
            boolean laptop=keys.entrySet().stream().anyMatch(e->e.getValue().seat()==2 && e.getKey()>=VK_0 && e.getKey()<=VK_9);
            boolean numpad=keys.entrySet().stream().anyMatch(e->e.getValue().seat()==2 && e.getKey()>=VK_NUMPAD0 && e.getKey()<=VK_NUMPAD9);
            var skill=new KeyMap(2,InputFrame.Button.SKILL);
            if (!keys.containsValue(skill)) {
                addSkill(keys,2,laptop && !numpad?VK_6:VK_NUMPAD4);
                if (laptop && numpad) keys.putIfAbsent(VK_6,skill);
            }
            return new Loaded(new Settings(number(p,"width"),number(p,"fps"),number(p,"music"),
                    number(p,"effects"),flag(p,"muted"),flag(p,"reduced"),keys,
                    new Settings.Names(p.getProperty("player1",""),p.getProperty("player2",""))),"");
        } catch (IOException | IllegalArgumentException ex) {
            return new Loaded(Settings.DEFAULT,"Không đọc được cài đặt. Đang dùng mặc định.");
        }
    }

    public void save(Settings settings) throws IOException {
        var p=new Properties();
        p.setProperty("version","1");
        p.setProperty("player1",settings.names().first());
        p.setProperty("player2",settings.names().second());
        p.setProperty("width",""+settings.width());
        p.setProperty("fps",""+settings.fps());
        p.setProperty("music",""+settings.music());
        p.setProperty("effects",""+settings.effects());
        p.setProperty("muted",""+settings.muted());
        p.setProperty("reduced",""+settings.reduced());
        settings.keys().forEach((code,b)->p.setProperty("key."+code,b.seat()+"/"+b.button()));
        Files.createDirectories(file.getParent());
        Path tmp=Files.createTempFile(file.getParent(),"settings-",".tmp");
        try {
            try(var out=Files.newOutputStream(tmp)) { p.store(out,"Dragon Smash Ball Z"); }
            try {
                Files.move(tmp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp,file,StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
}
