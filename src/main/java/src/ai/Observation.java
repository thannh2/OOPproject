package src.ai;

import src.combat.*;

/** Both immutable frames include stamina, Ki and effects before either input is applied. */
public record Observation(FrameState self, FrameState other, Box incoming, int travel, boolean outgoing,
                          boolean otherGuarding, int cooldown) {
    public static Observation forSeat(MatchEngine game,int seat) {
        var self=seat==1?game.p1:game.p2;
        var other=seat==1?game.p2:game.p1;
        var shot=game.shots[2-seat];
        for (var pellet:other.barrage) {
            if (pellet.active && (pellet.x-self.x-64)*pellet.direction<=0) {
                shot=pellet;
                break;
            }
        }
        return new Observation(self.frame(),other.frame(),shot.box(),shot.active?shot.direction:0,
                game.shots[seat-1].active,other.guard.guarding(),self.skillCooldown);
    }

    public int distance() { return Math.abs(self.x()-other.x()); }
}
