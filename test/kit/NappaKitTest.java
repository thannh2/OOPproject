package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class NappaKitTest {
    final MatchEngine game=new MatchEngine(NAPPA,FRIEZA);
    final FighterState self=game.p1, foe=game.p2;

    NappaKitTest() {
        self.y=foe.y=Motion.FLOOR;
        self.stamina=foe.stamina=500;
        foe.x=self.x+220;
        self.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    final InputFrame guard=new InputFrame(0,Set.of(),Set.of(),true);

    @Test void nappaArmorIgnoresPunch() {
        assertEquals(115,self.hp);
        assertEquals(9,self.walkSpeed());
        foe.x=self.x+60;
        game.step(press(KICK),press(PUNCH));
        waitTicks(7);
        assertEquals(111,self.hp);
        assertEquals(src.entity.Action.Kick,self.action);
        assertEquals(0,self.stun);
    }

    @Test void punchingArmorStillTakesDamageAndCanLose() {
        foe.x=self.x+60;
        game.step(press(PUNCH),press(PUNCH));
        waitTicks(7);
        assertEquals(111,self.hp);
        assertEquals(src.entity.Action.Punch,self.action);
        waitTicks(15);
        self.hp=1;
        game.step(press(KICK),press(PUNCH));
        waitTicks(7);
        assertEquals(MatchEngine.Outcome.P2,game.outcome());
    }

    @Test void armorFailsAgainstKickShotAndDeathBeam() {
        for(var key:new InputFrame.Button[]{KICK,SHOT,SKILL}) {
            var duel=new MatchEngine(NAPPA,FRIEZA);
            duel.p1.y=duel.p2.y=Motion.FLOOR;
            duel.p2.x=160;
            duel.p2.ki=50;
            duel.step(press(KICK),press(key));
            for(int i=1;i<13 && duel.p1.stun==0;i++) duel.step(EMPTY,EMPTY);
            assertTrue(duel.p1.stun>0,key.name());
        }
    }

    @Test void giantStormTracksTargetPosition() {
        int hp=foe.hp;
        game.step(press(SKILL),EMPTY);
        assertEquals(50,self.ki);
        waitTicks(19);
        assertEquals(src.entity.Action.Buff,self.action);
        waitTicks(19);
        assertEquals(hp,foe.hp);
        assertEquals(src.entity.Action.Idle,self.action);
        waitTicks(1);
        assertEquals(hp-14,foe.hp);
        assertTrue(foe.velY<0);
    }

    @Test void giantStormDodgeable() {
        int hp=foe.hp;
        var walk=new InputFrame(1,Set.of(),Set.of());
        int center=foe.x+64;
        game.step(press(SKILL),walk);
        assertEquals(center,self.stormX);
        for(int i=1;i<45;i++) game.step(EMPTY,walk);
        assertEquals(center,self.stormX);
        assertEquals(hp,foe.hp);
    }

    @Test void giantStormChip() {
        int hp=foe.hp;
        game.step(press(SKILL),guard);
        for(int i=1;i<40;i++) game.step(EMPTY,guard);
        assertEquals(hp-2,foe.hp);
        assertEquals(0,foe.stun);
    }

    @Test void breakCannonPushesGuard() {
        int x=foe.x;
        game.step(press(BEAM),guard);
        assertEquals(0,self.ki);
        for(int i=2;i<=30;i++) {
            game.step(EMPTY,guard);
            assertEquals(i==18 || i==24 || i==30,game.beams[0].pulse());
        }
        assertEquals(x+120,foe.x);
        assertEquals(700,game.beams[0].length);
    }

    @Test void laterGuardContactStillPushesOnce() {
        foe.x=1000;
        game.step(press(BEAM),guard);
        for(int i=2;i<=18;i++) game.step(EMPTY,guard);
        foe.x=400;
        for(int i=19;i<=30;i++) game.step(EMPTY,guard);
        assertEquals(520,foe.x);
    }

    @Test void breakCannonRecovery() {
        game.step(press(BEAM),EMPTY);
        waitTicks(29);
        for(int i=0;i<45;i++) game.step(press(PUNCH),EMPTY);
        assertEquals(src.entity.Action.Kame,self.action);
        game.step(press(PUNCH),EMPTY);
        assertEquals(src.entity.Action.Punch,self.action);
    }

    @Test void deathBeamCancelsBreakCannon() {
        foe.ki=50;
        game.step(press(BEAM),EMPTY);
        waitTicks(8);
        game.step(EMPTY,press(SKILL));
        assertTrue(self.stun>0);
        waitTicks(8);
        assertFalse(game.beams[0].active);
    }
}
