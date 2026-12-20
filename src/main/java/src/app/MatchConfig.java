package src.app;

import java.util.Objects;
import src.combat.*;

public record MatchConfig(FighterDef p1, FighterDef p2, StageId stage, RuleSet rules, Mode mode, boolean modern) {
    public enum Mode {
        LOCAL, TRAINING, CPU_EASY, CPU_NORMAL,
        /** P2 is driven by SurvivalRun's own CPU, not by the VS difficulty toggle. */
        SURVIVAL;
        public boolean cpu() { return this==CPU_EASY || this==CPU_NORMAL; }
    }

    public MatchConfig(FighterDef p1,FighterDef p2,StageId stage,RuleSet rules) {
        this(p1,p2,stage,rules,Mode.LOCAL);
    }
    public MatchConfig(FighterDef p1,FighterDef p2,StageId stage,RuleSet rules,Mode mode) {
        this(p1,p2,stage,rules,mode,false);
    }
    public MatchConfig withStage(StageId next) { return new MatchConfig(p1,p2,next,rules,mode,modern); }
    public MatchConfig withRules(RuleSet next) { return new MatchConfig(p1,p2,stage,next,mode,modern); }
    public MatchConfig withMode(Mode next) { return new MatchConfig(p1,p2,stage,rules,next,modern); }
    public MatchConfig withModern(boolean next) { return new MatchConfig(p1,p2,stage,rules,mode,next); }

    public enum StageId {
        MAP0("Thảo nguyên đêm","/res/imagesUI/map/map0.gif"),
        MAP1("Thành phố đổ nát","/res/imagesUI/map/map1.gif"),
        MAP2("Biển xanh","/res/imagesUI/map/map2.gif"),
        MAP3("Đảo Kame","/res/imagesUI/map/map3.gif");
        private final String label, image;
        StageId(String label,String image) { this.label=label; this.image=image; }
        public String label() { return label; }
        public String image() { return image; }
    }

    public MatchConfig {
        Objects.requireNonNull(p1);
        Objects.requireNonNull(p2);
        Objects.requireNonNull(stage);
        Objects.requireNonNull(rules);
        Objects.requireNonNull(mode);
    }
    public static final MatchConfig DEFAULT =
        new MatchConfig(FighterDef.GOKU, FighterDef.VEGETA, StageId.MAP0, RuleSet.CLASSIC);

    public MatchEngine newMatch() { return new MatchEngine(p1, p2,rules,modern); }
}
