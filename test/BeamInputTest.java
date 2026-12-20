import java.awt.image.BufferedImage;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.entity.Action;
import src.input.*;
import src.render.*;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static java.awt.event.KeyEvent.*;

class BeamInputTest {
    static MatchEngine game(boolean modern, RuleSet rules) {
        var m=new MatchEngine(FighterDef.GOKU,FighterDef.VEGETA,rules,modern);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p1.ki=100;
        return m;
    }

    static InputFrame press(InputFrame.Button... buttons) {
        return new InputFrame(0,Set.of(buttons),Set.of());
    }

    static void hold(MatchEngine m,int ticks) {
        var keys=new InputRouter();
        keys.key(VK_I,true);
        for(int i=0;i<ticks;i++) m.step(keys.poll(1),EMPTY);
        keys.key(VK_I,false);
        m.step(keys.poll(1),EMPTY);
    }

    static int[] hint(MatchEngine m) {
        var frame=m.snapshot();
        var image=new BufferedImage(1280,160,BufferedImage.TYPE_INT_RGB);
        var g=image.createGraphics();
        new HudRenderer(frame,KeyMap.DEFAULT).draw(g,frame,new Effects(true));
        g.dispose();
        return image.getRGB(280,103,250,30,null,0,250);
    }

    @Test void hudDistinguishesRejectedPressEvenAfterRecovery() {
        var m=game(true,RuleSet.CLASSIC);
        var ready=hint(m);
        m.p1.stun=2;
        m.p1.action=Action.Hit;
        hold(m,6);
        assertEquals(Action.Idle,m.p1.action);
        assertFalse(Arrays.equals(ready,hint(m)),"I during stun looked identical to ready");
        for(int i=0;i<60;i++) m.step(EMPTY,EMPTY);
        assertArrayEquals(ready,hint(m));
    }

    @Test void stunnedBuuCannotSpendEitherSkill() {
        var m=new MatchEngine(FighterDef.BUU,FighterDef.ANDROID18);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p1.hp=60;
        m.p1.ki=100;
        m.p1.stun=3;
        for(var key:List.of(BEAM,SKILL)) {
            m.step(press(key),EMPTY);
            assertEquals(100,m.p1.ki);
            assertEquals(60,m.p1.hp);
            assertEquals(Beam.Notice.STUN,m.snapshot().beam1());
        }
        m.step(EMPTY,EMPTY);
        m.step(press(SKILL),EMPTY);
        assertEquals(75,m.p1.hp);
        assertEquals(50,m.p1.ki);
    }

    @Test void interruptedCandyRefundsOnceAndRetryDoesNotHideIt() {
        var m=new MatchEngine(FighterDef.BUU,FighterDef.ANDROID18);
        m.p1.y=m.p2.y=Motion.FLOOR;
        m.p2.x=m.p1.x+48;
        m.p1.ki=100;
        m.step(press(BEAM),press(PUNCH));
        assertEquals(0,m.p1.ki);
        assertEquals(Beam.Notice.CHARGING,m.snapshot().beam1());
        while(m.tick<8) m.step(EMPTY,EMPTY);
        assertEquals(Beam.Notice.INTERRUPTED,m.snapshot().beam1());
        int ki=m.p1.ki;
        m.step(press(BEAM),EMPTY);
        assertAll(()->assertEquals(5,ki),()->assertEquals(ki,m.p1.ki),
                ()->assertEquals(Beam.Notice.INTERRUPTED,m.snapshot().beam1()));
    }

    @Test void pressureBeforeOnAndAfterImpact() {
        for(boolean modern:new boolean[]{false,true}) for(int at:new int[]{1,7,8,9,14,17,18}) {
            var m=game(modern,RuleSet.CLASSIC);
            m.p2.x=m.p1.x+48;
            var keys=new InputRouter();
            for(int t=1;t<=45;t++) {
                if(t==at) keys.key(VK_I,true);
                if(t==at+6+at%4) keys.key(VK_I,false);
                m.step(keys.poll(1),t%16==1?press(PUNCH):EMPTY);
                assertFalse(m.beams[0].active,"press "+at+" tick "+t);
                if(t==8) assertEquals(9,m.p1.stun);
                if(t==at) assertEquals(at==8?Beam.Notice.INTERRUPTED:
                        at==17?Beam.Notice.RETRY:at>8 && at<17?Beam.Notice.STUN:Beam.Notice.CHARGING,m.snapshot().beam1());
            }
            boolean accepted=at<=8 || at==18;
            assertEquals(accepted?1:0,m.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.CHARGE).count());
            assertEquals(at==18?9:accepted?13:100,m.p1.ki,"press "+at);
        }
    }

    @Test void lockedMovesAirAndSharedCooldownLoseTheEdge() {
        for(var move:List.of(PUNCH,KICK,SHOT,JUMP)) {
            var m=game(true,RuleSet.CLASSIC);
            m.step(press(move),EMPTY);
            if(move==PUNCH || move==KICK) for(int i=0;i<(move==PUNCH?8:12);i++) m.step(EMPTY,EMPTY);
            if(move!=JUMP) assertEquals(Beam.Notice.BUSY,m.snapshot().beam1());
            hold(m,9);
            assertEquals(move==JUMP?Beam.Notice.AIR:move==SHOT?Beam.Notice.COOLDOWN:Beam.Notice.RETRY,m.snapshot().beam1());
            for(int i=0;i<60;i++) m.step(EMPTY,EMPTY);
            assertEquals(100,m.p1.ki);
            assertTrue(m.drainEvents().stream().noneMatch(e->e.kind()==GameEvent.Kind.CHARGE));
        }
        var m=game(true,RuleSet.CLASSIC);
        m.p1.skillCooldown=2;
        hold(m,6);
        assertEquals(100,m.p1.ki);
        assertEquals(Beam.Notice.RETRY,m.snapshot().beam1());
        m.p1.skillCooldown=1;
        m.step(press(BEAM),EMPTY);
        assertEquals(0,m.p1.ki);
    }

    @Test void prioritiesAndGuard() {
        for(var rules:RuleSet.values()) {
            for(var b:List.of(JUMP,PUNCH,KICK,SHOT)) {
                var m=game(true,rules);
                m.step(press(b,BEAM),EMPTY);
                assertEquals(b==SHOT?Beam.Notice.CHARGING:Beam.Notice.OTHER,m.snapshot().beam1());
                assertEquals(b==SHOT?Action.Kame:b==JUMP?Action.Up:b==PUNCH?Action.Punch:Action.Kick,m.p1.action);
            }
            var m=game(true,rules);
            m.step(new InputFrame(0,Set.of(BEAM),Set.of(),true),EMPTY);
            assertEquals(Beam.Notice.GUARD,m.snapshot().beam1());
            assertEquals(100,m.p1.ki);
        }
    }

    @Test void bothSeatsAndCpuStyleEdgesFireOnceWithoutPressure() {
        for(boolean modern:new boolean[]{false,true}) for(boolean cpu:new boolean[]{false,true}) {
            var m=game(modern,RuleSet.CLASSIC);
            m.p2.ki=100;
            var keys=new InputRouter();
            keys.key(VK_I,true);
            keys.key(VK_0,true);
            for(int t=1;t<=60;t++) {
                if(t==9) { keys.key(VK_I,false); keys.key(VK_0,false); }
                m.step(keys.poll(1),cpu?(t==1?press(BEAM):EMPTY):keys.poll(2));
                if(t==1) {
                    assertEquals(0,m.p1.ki);
                    assertEquals(0,m.p2.ki);
                    m.p1.y=300; // Separate the beams vertically so neither interrupts the other.
                }
                assertEquals(t>=24 && t<=45,m.beams[0].active);
                assertEquals(t>=30 && t<=54,m.beams[1].active);
            }
            assertEquals(2,m.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.CHARGE).count());
        }
    }

    @Test void twoRejectedTapsThenKo() {
        var m=game(true,RuleSet.CLASSIC);
        m.p1.hp=10;
        m.p2.x=m.p1.x+48;
        var keys=new InputRouter();
        for(int t=1;t<=24;t++) {
            if(t==9 || t==16) keys.key(VK_I,true);
            if(t==15 || t==23) keys.key(VK_I,false);
            m.step(keys.poll(1),t==1 || t==17?press(PUNCH):EMPTY);
            assertFalse(m.beams[0].active);
        }
        assertEquals(100,m.p1.ki);
        assertEquals(MatchEngine.Outcome.P2,m.outcome());
        assertTrue(m.drainEvents().stream().noneMatch(e->e.kind()==GameEvent.Kind.CHARGE));
        m.step(press(BEAM),EMPTY);
        assertEquals(24,m.tick);
    }

    @Test void punchChainWinsOverBeam() {
        var m=game(true,RuleSet.CLASSIC);
        m.p2.x=m.p1.x+48;
        m.step(press(PUNCH),EMPTY);
        for(int t=2;t<=8;t++) m.step(EMPTY,EMPTY);
        m.step(press(KICK,BEAM),EMPTY);
        assertEquals(Action.Kick,m.p1.action);
        assertEquals(13,m.p1.age);
        assertEquals(100,m.p1.ki);
    }

    @Test void firstPulseAndPunchTradeBeforeBeamIsCleared() {
        var m=game(true,RuleSet.CLASSIC);
        m.p2.x=m.p1.x+48;
        for(int t=1;t<=24;t++) m.step(t==1?press(BEAM):EMPTY,t==17?press(PUNCH):EMPTY);
        assertEquals(95,m.p1.hp);
        assertEquals(92,m.p2.hp);
        assertEquals(4,m.p1.ki);
        assertFalse(m.beams[0].active);
        assertEquals(Beam.Notice.INTERRUPTED,m.snapshot().beam1());
    }
}
