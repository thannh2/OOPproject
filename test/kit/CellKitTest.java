package kit;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import static src.input.InputFrame.EMPTY;
import static src.combat.FighterDef.*;

class CellKitTest {
    final MatchEngine game=new MatchEngine(CELL,FRIEZA);
    final FighterState cell=game.p1, foe=game.p2;

    CellKitTest() {
        cell.y=foe.y=Motion.FLOOR;
        cell.stamina=foe.stamina=500;
        foe.x=cell.x+220;
        cell.ki=100;
    }

    InputFrame press(InputFrame.Button b) { return new InputFrame(0,Set.of(b),Set.of()); }
    void waitTicks(int n) { for(int i=0;i<n;i++) game.step(EMPTY,EMPTY); }
    void charge() {
        game.step(press(BEAM),EMPTY);
        assertEquals(0,cell.ki);
        waitTicks(58);
        assertEquals(90,foe.hp);
    }

    @Test void cpuPicksBothSkills() {
        assertEquals(BEAM,cell.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
        cell.ki=50;
        assertEquals(SKILL,cell.kit.cpuWants(src.ai.Observation.forSeat(game,1)));
    }

    @Test void lifestealFortyPercent() {
        cell.hp=50;
        cell.stamina=1000;
        foe.x=cell.x+50;
        game.step(press(SKILL),EMPTY);
        assertEquals(50,cell.ki);
        waitTicks(25);
        game.step(press(PUNCH),EMPTY);
        waitTicks(7);
        assertEquals(85,foe.hp);
        assertEquals(52,cell.hp);
        assertEquals(58,cell.ki);
        waitTicks(360-(int)game.tick);
        assertTrue(cell.has(Effect.Kind.ABSORB));
        waitTicks(1);
        assertFalse(cell.has(Effect.Kind.ABSORB));
    }

    @Test void explosionUnblockable() {
        charge();
        game.step(EMPTY,new InputFrame(0,Set.of(),Set.of(),true));
        assertEquals(65,foe.hp);
        assertEquals(CELL.maxHp()-10,cell.hp);
        assertEquals(2,cell.ki);
        waitTicks(15);
        assertEquals(65,foe.hp);
    }

    @Test void explosionLeavesCellAtOne() {
        cell.hp=5;
        charge();
        waitTicks(1);
        assertEquals(1,cell.hp);
        assertEquals(65,foe.hp);
    }

    @Test void jumpDodgesExplosion() {
        foe.x=cell.x+60;
        charge();
        game.step(EMPTY,press(JUMP));
        assertEquals(90,foe.hp);
    }

    @Test void explosionAlsoHitsBehindCell() {
        foe.x=cell.x-80;
        charge();
        waitTicks(1);
        assertEquals(65,foe.hp);
    }

    @Test void absorptionCapsAtMaxHp() {
        cell.hp=CELL.maxHp()-1;
        foe.x=cell.x+50;
        game.step(press(SKILL),EMPTY);
        waitTicks(25);
        game.step(press(KICK),EMPTY);
        waitTicks(12);
        assertEquals(CELL.maxHp(),cell.hp);
        assertEquals(61,cell.ki);
    }

    @Test void outsideRadius() {
        foe.x++;
        charge();
        waitTicks(1);
        assertEquals(90,foe.hp);
        assertEquals(CELL.maxHp()-10,cell.hp);
    }

    @Test void deathBeamInterruptsExplosion() {
        foe.stamina=400;
        foe.ki=50;
        game.step(press(BEAM),EMPTY);
        waitTicks(57);
        game.step(EMPTY,press(SKILL));
        assertEquals(Beam.Notice.INTERRUPTED,game.snapshot().beam1());
        waitTicks(65);
        assertEquals(CELL.maxHp()-6,cell.hp);
        assertEquals(90,foe.hp);
    }
}
