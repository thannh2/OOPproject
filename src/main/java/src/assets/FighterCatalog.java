package src.assets;

import java.util.*;
import src.combat.FighterDef;

public final class FighterCatalog {
    private FighterCatalog() {}
    /** One select-screen tile. A null fighter is a locked slot without a move set. */
    public record Slot(String name, FighterDef fighter) {}
    public static final List<Slot> ROSTER = List.of(
        new Slot("Goku",FighterDef.GOKU), new Slot("Piccolo",FighterDef.PICCOLO),
        new Slot("Vegeta",FighterDef.VEGETA), new Slot("Kame Sennin",FighterDef.KAME_SENNIN),
        new Slot("Frieza",FighterDef.FRIEZA), new Slot("Buu",FighterDef.BUU), new Slot("Cell",FighterDef.CELL), new Slot("Gohan",FighterDef.GOHAN),
        new Slot("Nappa",FighterDef.NAPPA), new Slot("Android 18",FighterDef.ANDROID18),
        new Slot("Beerus",FighterDef.BEERUS), new Slot("Chưa công bố",null));
    public static final Map<Integer,FighterDef> PLAYABLE = playable();
    public static String avatar(FighterDef fighter) { return "/res/hd/map/" + (fighter==FighterDef.GOHAN ? "gohanBase" : fighter.id) + ".png"; }

    private static Map<Integer,FighterDef> playable() {
        var slots=new HashMap<Integer,FighterDef>();
        for (int i=0;i<ROSTER.size();i++) if (ROSTER.get(i).fighter()!=null) slots.put(i,ROSTER.get(i).fighter());
        return Map.copyOf(slots);
    }
}
