package src.combat;

import src.entity.Action;
import java.util.Set;
import java.util.Map;

public record FrameState(FighterDef fighter, int x, int y, int direction, int hp, int ki, int stamina, Action action, int age,
                         Map<Effect.Kind,Integer> timers,boolean guarding,int blockTicks,boolean broken,int stun) {
    public FrameState { timers=Map.copyOf(timers); }
    public Set<Effect.Kind> effects() { return timers.keySet(); }

    public FrameState(FighterDef fighter,int x,int y,int direction,int hp,int ki,int stamina,Action action,int age) {
        this(fighter,x,y,direction,hp,ki,stamina,action,age,Map.of(),false,0,false,0);
    }
}
