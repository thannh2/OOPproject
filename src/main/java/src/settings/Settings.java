package src.settings;

import java.util.*;
import src.input.*;
import static java.awt.event.KeyEvent.*;

public record Settings(int width,int fps,int music,int effects,boolean muted,boolean reduced,
                       Map<Integer,KeyMap> keys, Names names) {
    public record Names(String first,String second) implements java.io.Serializable {
        public Names {
            first=clean(first,"Player 1");
            second=clean(second,"Player 2");
        }
        private static String clean(String raw,String fallback) {
            String s=java.text.Normalizer.normalize(raw.strip(),java.text.Normalizer.Form.NFC);
            if(s.isEmpty()) return fallback;
            return s.substring(0,s.offsetByCodePoints(0,Math.min(12,s.codePointCount(0,s.length())))).stripTrailing();
        }
        public String player(int side) { return side==1?first:second; }
        public Names forMode(src.app.MatchConfig.Mode mode) {
            return switch(mode) {
                case CPU_EASY -> new Names(first,"Máy · Dễ");
                case CPU_NORMAL -> new Names(first,"Máy · Thường");
                case SURVIVAL -> new Names(first,"Máy");
                default -> this;
            };
        }
    }
    public Settings(int width,int fps,int music,int effects,boolean muted,boolean reduced,Map<Integer,KeyMap> keys) {
        this(width,fps,music,effects,muted,reduced,keys,new Names("",""));
    }
    public enum Preset { BOTH, LAPTOP, NUMPAD }
    public static final Settings DEFAULT=new Settings(1280,60,70,80,false,false,KeyMap.DEFAULT);
    public int height() { return width==800?600:width*9/16; }

    public Settings {
        if ((width!=800 && width!=1280 && width!=1920) || (fps!=30 && fps!=60)
                || music<0 || music>100 || effects<0 || effects>100)
            throw new IllegalArgumentException("Giá trị ngoài giới hạn");
        keys=Map.copyOf(keys);
        for (int code : keys.keySet()) checkKey(code);
        if (!new HashSet<>(keys.values()).equals(new HashSet<>(KeyMap.DEFAULT.values())))
            throw new IllegalArgumentException("Thiếu phím điều khiển");
    }

    private static void checkKey(int code) {
        if (code==VK_ESCAPE || code==VK_F3 || code==VK_ENTER || code==VK_TAB || code==VK_SPACE)
            throw new IllegalArgumentException("Phím dành cho hệ thống");
        if (!(code>=VK_A && code<=VK_Z || code>=VK_0 && code<=VK_9 ||
                code>=VK_LEFT && code<=VK_DOWN || code>=VK_NUMPAD0 && code<=VK_NUMPAD9))
            throw new IllegalArgumentException("Dùng chữ, số hoặc phím mũi tên");
    }

    public static Map<Integer,KeyMap> preset(Preset preset) {
        var result=new HashMap<>(KeyMap.DEFAULT);
        if (preset==Preset.LAPTOP) result.keySet().removeIf(k->k>=VK_NUMPAD0 && k<=VK_NUMPAD9);
        if (preset==Preset.NUMPAD) result.keySet().removeIf(k->k>=VK_0 && k<=VK_9);
        return Map.copyOf(result);
    }

    public Settings rebind(KeyMap binding,int code) {
        checkKey(code);
        var taken=keys.get(code);
        if (taken!=null && !taken.equals(binding))
            throw new IllegalArgumentException(KeyMap.name(code)+" đã gán cho P"+taken.seat()+" · "+taken.button());
        var updated=new HashMap<>(keys);
        updated.values().removeIf(binding::equals);
        updated.put(code,binding);
        return new Settings(width,fps,music,effects,muted,reduced,updated,names);
    }
}
