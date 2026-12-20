package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class Android18KitTest {
    final MatchEngine game=new MatchEngine(ANDROID18,FRIEZA);
    final FighterState self=game.p1, foe=game.p2;

    Android18KitTest() {
        self.y=foe.y=Motion.FLOOR;
        self.stamina=foe.stamina=500;
        foe.x=self.x+220;
        self.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    final InputFrame guard=new InputFrame(0,Set.of(),Set.of(),true);

    @Test void fastStaminaRegen() {
        waitTicks(1);
        assertEquals(506,self.stamina);
        var walk=new InputFrame(1,Set.of(),Set.of());
        game.step(walk,EMPTY);
        game.step(walk,EMPTY);
        assertEquals(509,self.stamina);
    }

    @Test void lowKiWhenHit() {
        self.ki=0;
        foe.x=self.x+60;
        game.step(EMPTY,press(PUNCH));
        waitTicks(9);
        assertEquals(2,self.ki);
    }

    @Test void barrageFiresFiveShots() {
        self.ki=50;
        game.step(press(SKILL),EMPTY);
        for(int i=1;i<=25;i++) {
            assertEquals(i%6==1?1:0,game.drainEvents().stream().filter(e->e.kind()==GameEvent.Kind.LAUNCH).count());
            if(i<25) waitTicks(1);
        }
        assertEquals(0,self.ki);
        assertEquals(500,self.stamina);
        waitTicks(25);
        assertEquals(75,foe.hp);
    }

    @Test void deathBeamCancelsBarrage() {
        foe.ki=50;
        game.step(press(SKILL),EMPTY);
        game.step(EMPTY,press(SKILL));
        waitTicks(40);
        assertEquals(87,foe.hp);
    }

    @Test void barrageBlocked() {
        foe.stamina=1000;
        game.step(press(SKILL),guard);
        for(int i=0;i<45;i++) game.step(EMPTY,guard);
        assertEquals(90,foe.hp);
        assertEquals(15,foe.ki);
    }

    @Test void accelDanceStopsOnGuard() {
        for(int i=0;i<10;i++) game.step(EMPTY,guard);
        game.step(press(BEAM),guard);
        for(int i=0;i<5;i++) game.step(EMPTY,guard);
        waitTicks(45);
        assertEquals(89,foe.hp);
        assertEquals(3,foe.ki);
    }

    @Test void accelDanceParried() {
        game.step(press(BEAM),guard);
        for(int i=0;i<5;i++) game.step(EMPTY,guard);
        assertTrue(self.stun>0);
        waitTicks(45);
        assertEquals(90,foe.hp);
        assertEquals(10,foe.ki);
    }

    @Test void accelDanceAtWall() {
        foe.x=1152;
        self.x=800;
        game.step(press(BEAM),EMPTY);
        waitTicks(40);
        assertEquals(0,self.ki);
        assertEquals(66,foe.hp);
        assertEquals(20,foe.ki);
        assertEquals(1152,foe.x);
        assertTrue(self.x<=foe.x-48);
    }

    @Test void pointBlankDanceCountsInTraining() {
        var training=new src.training.TrainingSession();
        foe.x=self.x+48;
        training.step(game,press(BEAM));
        assertTrue(training.done(src.training.TrainingSession.Lesson.BEAM));
    }

    @Test void mirroredDanceAtLeftWall() {
        self.direction=-1;
        self.x=400;
        foe.x=0;
        game.step(press(BEAM),EMPTY);
        for(int i=0;i<35;i++) {
            assertEquals(0,foe.x);
            assertTrue(self.x>=48);
            waitTicks(1);
        }
        assertEquals(66,foe.hp);
    }

    @Test void accelDanceWhiffRecovery() {
        foe.x=1000;
        game.step(press(BEAM),EMPTY);
        waitTicks(9);
        assertEquals(500,self.x);
        for(int i=0;i<40;i++) game.step(press(PUNCH),EMPTY);
        assertEquals(src.entity.Action.Kame,self.action);
        game.step(press(PUNCH),EMPTY);
        assertEquals(src.entity.Action.Punch,self.action);
    }
}
