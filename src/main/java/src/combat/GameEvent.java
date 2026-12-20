package src.combat;

import src.entity.Action;

/** seat is the emitter. A target of zero denotes a cue without contact. */
public record GameEvent(String sound,int targetSeat,Action source,boolean blocked,
                        Kind kind,int seat,long tick,int x,int y) {
    public enum Kind { SWING, CHARGE, LAUNCH, BLOCK, HIT, PARRY, GUARD_BREAK }
    public GameEvent(String sound,int targetSeat,Action source,boolean blocked) {
        this(sound,targetSeat,source,blocked,targetSeat==0?Kind.SWING:blocked?Kind.BLOCK:Kind.HIT,
                targetSeat==0?0:3-targetSeat,0,0,0);
    }
    public GameEvent(String sound) { this(sound,0,null,false); }
}
