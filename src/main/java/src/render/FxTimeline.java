package src.render;

import src.combat.*;

public final class FxTimeline {
    private final GameEvent[] hits=new GameEvent[2];
    private final int level;
    public FxTimeline(int level,boolean reduced) {
        this.level=reduced?0:Math.clamp(level,0,2);
    }
    public void accept(GameEvent event,MatchSnapshot before,MatchSnapshot after) {
        if(event.targetSeat()!=0 && event.tick()==after.tick() && after.tick()>before.tick())
            hits[event.targetSeat()-1]=event;
    }
    public GameEvent hit(int seat) { return hits[seat-1]; }
    public boolean flash() { return level==2; }
    public int particles() { return level==0?0:level==1?48:128; }
    public String sound(GameEvent e) {
        return switch(e.kind()) {
            case BLOCK, PARRY, GUARD_BREAK -> "block";
            case HIT -> "hit";
            case SWING -> "swing";
            case LAUNCH -> "launch";
            case CHARGE -> "charge";
        };
    }
}
