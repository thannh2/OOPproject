import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import java.util.Set;
class GuardTest {
    @Test void onlyTimingIsOptional() {
        assertEquals(RuleSet.CLASSIC,src.app.MatchConfig.DEFAULT.rules());
        assertArrayEquals(new RuleSet[]{RuleSet.CLASSIC,RuleSet.ROUNDS},RuleSet.values());
    }
    private final InputFrame idle=InputFrame.EMPTY;
    private final InputFrame punch=new InputFrame(0,Set.of(PUNCH),Set.of());
    private final InputFrame kick=new InputFrame(0,Set.of(KICK),Set.of(KICK));
    private final InputFrame guard=new InputFrame(1,Set.of(),Set.of(),true);

    private MatchEngine game(RuleSet rules) {
        var m=new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA,rules);
        m.p1.x=300;
        m.p2.x=360;
        m.p1.y=m.p2.y=535;
        return m;
    }
    private void tick(MatchEngine m,boolean reverse,InputFrame attack,InputFrame defend) {
        m.step(reverse?defend:attack,reverse?attack:defend);
    }

    @Test void facingAndGuard() {
        for(boolean reverse:new boolean[]{true,false}) for(boolean facing:new boolean[]{true,false}) {
            var m=game(RuleSet.CLASSIC);
            var target=reverse?m.p1:m.p2;
            if(!facing) target.direction*=-1;
            int start=target.x;
            for(int i=0;i<8;i++) tick(m,reverse,i==0?punch:idle,guard);
            assertEquals(start,target.x);
            assertEquals(facing?99:95,target.hp);
            assertEquals(!facing,(reverse?m.p2:m.p1).guard.canChain(m.tick));
        }
    }

    @Test void projectileBeamAndAir() {
        var m=game(RuleSet.CLASSIC);
        m.step(new InputFrame(0,Set.of(SHOT),Set.of()),guard);
        assertEquals(99,m.p2.hp);
        assertEquals(898,m.p2.stamina);
        m.p1.skillCooldown=0;
        m.p1.ki=100;
        for(int i=0;i<6;i++) m.step(idle,guard);
        m.step(new InputFrame(0,Set.of(BEAM),Set.of()),guard);
        for(int i=0;i<23;i++) m.step(idle,guard);
        assertEquals(95,m.p2.hp);
        assertEquals(778,m.p2.stamina);
        var air=game(RuleSet.CLASSIC);
        air.p2.y=530;
        air.step(new InputFrame(0,Set.of(SHOT),Set.of()),guard);
        assertEquals(94,air.p2.hp);
    }

    @Test void punchKickChainStillWorks() {
        for(boolean reverse:new boolean[]{true,false}) for(int delay=1;delay<=5;delay++) {
            var m=game(RuleSet.ROUNDS);
            var target=reverse?m.p1:m.p2;
            tick(m,reverse,punch,idle);
            for(int i=1;i<7+delay;i++) tick(m,reverse,idle,idle);
            tick(m,reverse,kick,idle);
            if(delay>4) { assertEquals(95,target.hp); continue; }
            assertEquals(91,target.hp);
            var hold=new InputFrame(0,Set.of(),Set.of(KICK));
            for(int i=1;i<=21;i++) {
                tick(m,reverse,hold,idle);
                assertEquals(91,target.hp);
                if(i>=10) {
                    assertEquals(0,target.stun);
                    assertTrue(target.guard.protectedAt(m.tick));
                }
            }
            tick(m,reverse,hold,idle);
            assertFalse(target.guard.protectedAt(m.tick));
        }
    }

    @Test void whiffCannotChain() {
        var m=game(RuleSet.CLASSIC);
        m.p2.x=900;
        for(int i=0;i<9;i++) m.step(i==0?punch:i==8?kick:idle,idle);
        assertEquals(src.entity.Action.Punch,m.p1.action);
        assertFalse(m.p1.guard.canChain(m.tick));
    }

    @Test void latePunchCannotCancelPaidBeam() {
        var m=game(RuleSet.CLASSIC);
        m.p2.x=398;
        m.p1.ki=100;
        m.step(punch,idle);
        for(int i=2;i<=8;i++) m.step(idle,idle);
        m.step(idle,idle);
        m.step(idle,new InputFrame(-1,Set.of(),Set.of()));
        assertEquals(95,m.p2.hp);
        m.step(idle,idle);
        m.step(idle,idle);
        m.step(new InputFrame(0,Set.of(BEAM),Set.of()),idle);
        assertEquals(src.entity.Action.Kame,m.p1.action);
        assertEquals(0,m.p1.ki);
        m.step(kick,idle);
        assertEquals(src.entity.Action.Kame,m.p1.action);
    }

    @Test void counterAfterChain() {
        for(boolean reverse:new boolean[]{true,false}) for(int delay=1;delay<=4;delay++) {
            var m=game(RuleSet.CLASSIC);
            var target=reverse?m.p1:m.p2;
            for(int i=1;i<=8;i++) tick(m,reverse,i==1?punch:idle,idle);
            int locked=0;
            for(int i=1;i<=delay;i++) {
                if(target.stun>0) locked++;
                tick(m,reverse,i==delay?kick:idle,idle);
            }
            assertEquals(91,target.hp);
            for(int i=0;i<9;i++) {
                if(target.stun>0) locked++;
                tick(m,reverse,idle,idle);
            }
            assertEquals(9+delay,locked);
            for(int i=0;i<13;i++) tick(m,reverse,idle,i==0?punch:idle);
            assertEquals(95,(reverse?m.p2:m.p1).hp);
        }
    }
    private MatchEngine beforeKick() {
        var m=game(RuleSet.CLASSIC);
        m.step(kick,guard);
        for(int i=2;i<=12;i++) m.step(idle,guard);
        return m;
    }
    @Test void blockTakesChipAndStamina() {
        var m=beforeKick();
        m.step(idle,guard);
        assertEquals(99,m.p2.hp);
        assertEquals(1000-26-160,m.p2.stamina);
        assertEquals(3,m.p2.ki);
        assertEquals(0,m.p1.ki);
    }
    @Test void holdingGuardDrains() {
        var m=game(RuleSet.ROUNDS);
        for(int i=0;i<10;i++) m.step(idle,guard);
        assertEquals(980,m.p2.stamina);
        m.p2.stamina=1;
        m.step(idle,guard);
        assertTrue(m.p2.guard.broken());
        assertEquals(60,m.p2.stun);
    }
    @Test void guardBreaksAtZero() {
        var m=beforeKick();
        m.p2.stamina=100;
        m.step(idle,guard);
        assertEquals(0,m.p2.stamina);
        assertEquals(60,m.p2.stun);
        assertEquals(1,m.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.GUARD_BREAK).count());
    }
    @Test void simultaneousBlocksBreakOnlyOnce() {
        var m=beforeKick();
        m.p2.stamina=100;
        m.shots[0].launch(300,575,1);
        m.step(idle,guard);
        assertEquals(2,m.snapshot().hits1());
        assertEquals(0,m.p2.stamina);
        assertEquals(60,m.p2.stun);
        assertEquals(1,m.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.GUARD_BREAK).count());
    }
    @Test void secondChipKoCancelsBreak() {
        var m=beforeKick();
        m.p2.stamina=100;
        m.p2.hp=2;
        m.shots[0].launch(300,575,1);
        m.step(idle,guard);
        assertEquals(2,m.snapshot().hits1());
        assertEquals(src.entity.Action.Lose,m.p2.action);
        assertFalse(m.drainEvents().stream().anyMatch(e->e.kind()==GameEvent.Kind.GUARD_BREAK));
    }
    @Test void parryDoesNotCancelIncomingShot() {
        var m=game(RuleSet.CLASSIC);
        m.step(punch,idle);
        for(int i=2;i<8;i++) m.step(idle,idle);
        m.shots[0].launch(300,575,1);
        m.step(idle,guard);
        assertEquals(20,m.p1.stun);
        assertEquals(99,m.p2.hp);
        assertEquals(900,m.p2.stamina);
        assertEquals(13,m.p2.ki);
    }
    @Test void chainNeedsStamina() {
        var m=game(RuleSet.CLASSIC);
        m.p1.stamina=159;
        m.step(punch,idle);
        for(int i=2;i<=8;i++) m.step(idle,idle);
        m.step(kick,idle);
        assertEquals(109,m.p1.stamina);
        assertEquals(src.entity.Action.Punch,m.p1.action);
    }
    @Test void cannotGuardUntilRelock() {
        var m=beforeKick();
        m.p2.stamina=100;
        m.step(idle,guard);
        for(int i=0;i<60;i++) m.step(idle,guard);
        m.p2.stamina=299;
        m.step(idle,guard);
        assertFalse(m.p2.guard.guarding());
        m.p2.stamina=300;
        m.step(idle,guard);
        assertTrue(m.p2.guard.guarding());
        assertFalse(m.p2.guard.broken());
    }
    @Test void parryInWindow() {
        for(int delay:new int[]{0,4,6}) {
            var m=game(RuleSet.CLASSIC);
            for(int i=1;i<=8;i++) m.step(i==1?punch:idle,i>=8-delay?guard:idle);
            assertEquals(100,m.p2.hp);
            assertEquals(1000-2*delay,m.p2.stamina);
            assertEquals(20,m.p1.stun);
            assertEquals(10,m.p2.ki);
            assertFalse(m.p1.guard.canChain(m.tick));
            assertTrue(m.drainEvents().stream().anyMatch(e->e.kind()==GameEvent.Kind.PARRY));
        }
    }
    @Test void lateGuardIsPlainBlock() {
        var m=game(RuleSet.CLASSIC);
        for(int i=1;i<=8;i++) m.step(i==1?punch:idle,guard);
        assertEquals(99,m.p2.hp);
        assertEquals(904,m.p2.stamina);
        assertEquals(0,m.p1.stun);
    }
    @Test void koBeatsGuardBreak() {
        var m=beforeKick();
        m.p2.hp=1;
        m.p2.stamina=100;
        m.step(idle,guard);
        assertEquals(src.entity.Action.Lose,m.p2.action);
        assertFalse(m.p2.guard.broken());
        assertFalse(m.drainEvents().stream().anyMatch(e->e.kind()==GameEvent.Kind.GUARD_BREAK));
    }
    @Test void kickPushesGuard() {
        var m=beforeKick();
        m.step(idle,guard);
        assertEquals(390,m.p2.x);
    }
}
