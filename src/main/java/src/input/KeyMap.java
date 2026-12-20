package src.input;

import java.util.*;
import static java.awt.event.KeyEvent.*;
import src.input.InputFrame.Button;

public record KeyMap(int seat, Button button) {
    public static final Map<Integer, KeyMap> DEFAULT;
    static {
        Map<Integer, KeyMap> keys = new HashMap<>();
        bind(keys, 1, VK_A,VK_D,VK_W,VK_J,VK_K,VK_L,VK_I,VK_U);
        bind(keys, 2, VK_LEFT,VK_RIGHT,VK_UP,VK_NUMPAD1,VK_NUMPAD2,VK_NUMPAD3,VK_NUMPAD5,VK_NUMPAD4);
        bind(keys, 2, VK_LEFT,VK_RIGHT,VK_UP,VK_7,VK_8,VK_9,VK_0,VK_6);
        DEFAULT = Map.copyOf(keys);
    }
    // Keep existing user mappings intact, including S or Down reassigned before Phase D.
    public static int guard(Map<Integer,KeyMap> keys,int seat) {
        int preferred=seat==1?VK_S:VK_DOWN;
        if (!keys.containsKey(preferred)) return preferred;
        return seat==1 ? VK_F1 : VK_F10;
    }

    public static String label(Map<Integer,KeyMap> keys,int seat,Button button) {
        var wanted=new KeyMap(seat,button);
        return keys.entrySet().stream().filter(e -> e.getValue().equals(wanted))
            .map(Map.Entry::getKey).sorted().map(KeyMap::name)
            .reduce((a,b) -> a+" / "+b).orElse("Chưa gán");
    }

    public static String name(int code) {
        if (code>=VK_NUMPAD0 && code<=VK_NUMPAD9) return "Num "+(code-VK_NUMPAD0);
        return switch (code) {
            case VK_LEFT -> "←";
            case VK_RIGHT -> "→";
            case VK_UP -> "↑";
            case VK_DOWN -> "↓";
            default -> getKeyText(code);
        };
    }

    private static void bind(Map<Integer, KeyMap> keys, int seat, int... codes) {
        for (var button : Button.values()) keys.put(codes[button.ordinal()], new KeyMap(seat,button));
    }
}
