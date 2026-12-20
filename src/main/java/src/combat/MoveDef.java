package src.combat;

import src.entity.Action;

public final class MoveDef {
    public static boolean active(Action action,int age) {
        return switch (action) {
            case Punch -> age>=Tuning.PUNCH_START && age<=Tuning.PUNCH_END;
            case Kick -> age>=Tuning.KICK_START && age<=Tuning.KICK_END;
            default -> false;
        };
    }
    public static final int MAX_HP=Tuning.MAX_HP;
    private MoveDef() {}
    private static final Box PUNCH = new Box(80,56,48,17);
    private static Box punch(FighterDef fighter) {
        int extra=fighter.reachBonus();
        return extra==0?PUNCH:new Box(PUNCH.x(),PUNCH.y(),PUNCH.width()+extra,PUNCH.height());
    }
    private static final Box KICK = new Box(56,64,70,16);
    private static final Box BODY = new Box(40,32,48,85);
    private static final Box HURT = new Box(38,30,52,88);

    public static boolean canReach(FrameState self,FrameState target) {
        return canReach(self,target,Action.Punch);
    }

    public static boolean canReach(FrameState self,FrameState target,Action action) {
        Box strike=switch(action) {
            case Punch -> punch(self.fighter());
            case Kick -> KICK;
            default -> Box.EMPTY;
        };
        int x=self.x()+(self.direction()>0?strike.x():128-strike.x()-strike.width());
        return new Box(x,self.y()+strike.y(),strike.width(),strike.height()).overlaps(
                new Box(target.x()+HURT.x(),target.y()+HURT.y(),HURT.width(),HURT.height()));
    }

    public static Box body(FighterState f) { return BODY.at(f); }
    public static Box hurt(FighterState f) { return HURT.at(f); }
    public static Box attack(FighterState f) {
        if (!active(f.action,f.age)) return Box.EMPTY;
        return switch (f.action) {
            case Punch -> punch(f.fighter).at(f);
            case Kick -> KICK.at(f);
            default -> Box.EMPTY;
        };
    }
}
