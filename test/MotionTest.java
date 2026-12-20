import src.combat.*;
import src.input.InputFrame;
import static src.input.InputFrame.Button.*;
import java.util.Set;
import org.junit.jupiter.api.Test;
import src.main.GamePanel;
import static org.junit.jupiter.api.Assertions.*;
class MotionTest {
    @Test void ground() {
        var g = new GamePanel();
        for (int i=0; i<100; i++) g.update();
        assertEquals(0, g.engine().p1.velY);
    }
    @Test void jumpWinsAndLands() {
        var f = new FighterState(FighterDef.GOKU, 100,1);
        f.y=535;
        var both = Set.of(JUMP,PUNCH);
        for (int jump=0; jump<50; jump++) {
            Motion.step(f,new InputFrame(0,both,both));
            assertEquals(515,f.y);
            assertEquals(src.entity.Action.Up,f.action);
            for(int i=0;i<99;i++) Motion.step(f,new InputFrame(0,Set.of(),both));
            assertEquals(535,f.y);
            assertEquals(0,f.velY);
        }
    }
    @Test void symmetricAndCorners() {
        var m = new MatchEngine(FighterDef.GOKU,FighterDef.GOKU);
        m.p1.x=100;
        m.p2.x=1052;
        for(int i=0;i<200;i++) {
            m.step(new InputFrame(1,Set.of(),Set.of()), new InputFrame(-1,Set.of(),Set.of()));
            assertEquals(1152,m.p1.x+m.p2.x);
        }
        assertEquals(48,m.p2.x-m.p1.x);
        for(int i=0;i<200;i++) m.step(new InputFrame(1,Set.of(),Set.of()),InputFrame.EMPTY);
        assertEquals(1152,m.p2.x);
        assertEquals(48,m.p2.x-m.p1.x);
        m.step(new InputFrame(1,Set.of(JUMP),Set.of()),InputFrame.EMPTY);
        for(int i=0;i<8;i++) m.step(new InputFrame(1,Set.of(),Set.of()),new InputFrame(-1,Set.of(),Set.of()));
        assertTrue(m.p1.x>m.p2.x);
    }
    private FighterState ready(int stamina) {
        var f=new FighterState(FighterDef.GOKU,100,1);
        f.y=Motion.FLOOR;
        f.stamina=stamina;
        return f;
    }
    @Test void punchIsFasterThanKick() {
        for(var button:Set.of(PUNCH,KICK)) {
            var f=ready(500);
            Motion.step(f,new InputFrame(0,Set.of(button),Set.of()));
            int end=button==PUNCH?12:20;
            for(int age=1;age<=end;age++) {
                assertEquals(button==PUNCH?src.entity.Action.Punch:src.entity.Action.Kick,f.action);
                assertEquals(button==PUNCH?age>=8 && age<=10:age>=13 && age<=16,MoveDef.attack(f)!=Box.EMPTY);
                assertEquals(button==PUNCH?450:390,f.stamina);
                Motion.step(f,InputFrame.EMPTY);
            }
            assertEquals(src.entity.Action.Idle,f.action);
        }
    }
    @Test void noStaminaNoKick() {
        var f=ready(100);
        Motion.step(f,new InputFrame(0,Set.of(KICK),Set.of()));
        assertEquals(src.entity.Action.Idle,f.action);
        assertEquals(104,f.stamina);
    }
    @Test void jumpAndShotPayBeforeRegen() {
        for(var b:Set.of(JUMP,SHOT)) {
            int cost=b==JUMP?60:120;
            var input=new InputFrame(0,Set.of(b),Set.of());
            var f=ready(cost-1);
            Motion.step(f,input);
            assertEquals(src.entity.Action.Idle,f.action);
            f.stamina=cost;
            Motion.step(f,input);
            assertEquals(0,f.stamina);
            assertEquals(b==JUMP?src.entity.Action.Up:src.entity.Action.Skill,f.action);
        }
    }
    @Test void idleRegens() {
        var f=ready(500);
        for(int i=0;i<10;i++) Motion.step(f,InputFrame.EMPTY);
        assertEquals(540,f.stamina);
    }
    @Test void weakWalksSlower() {
        var f=ready(200);
        Motion.step(f,new InputFrame(1,Set.of(),Set.of()));
        assertEquals(106,f.x);
        assertEquals(201,f.stamina);
    }
}
