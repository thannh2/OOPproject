package src.app;

import src.assets.FighterCatalog;
import src.combat.*;

public final class SelectionModel {
    private FighterDef first, second;
    public FighterDef first() { return first; }
    public FighterDef second() { return second; }
    public boolean ready() { return first != null && second != null; }

    public boolean pick(int index) {
        return pick(first == null ? 1 : 2, index);
    }

    public boolean pick(int seat, int index) {
        var fighter = FighterCatalog.PLAYABLE.get(index);
        if (fighter == null) return false;
        if (seat == 1 && first == null) first = fighter;
        else if (seat == 2 && second == null) second = fighter;
        else return false;
        return true;
    }

    public void clear(int seat) {
        if (seat == 1) first = null;
        if (seat == 2) second = null;
    }

    public void undo() {
        if (second != null) second = null;
        else first = null;
    }

    public MatchConfig lock(MatchConfig.StageId stage) {
        if (!ready()) throw new IllegalStateException("Chọn đủ hai người chơi");
        return new MatchConfig(first, second, stage, RuleSet.CLASSIC);
    }
}
