import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.*;

class StaminaTest {
    private final FighterState f=new FighterState(FighterDef.GOKU,100,1);

    @Test void spendFailsWithoutChange() {
        assertEquals(1000,f.stamina);
        f.stamina=40;
        assertFalse(f.spend(50));
        assertEquals(40,f.stamina);
        assertTrue(f.spend(40));
        assertFalse(f.spend(1));
        assertEquals(0,f.frame().stamina());
    }
    @Test void gainClamps() {
        f.stamina=900;
        f.gainStamina(500);
        assertEquals(1000,f.stamina);
        f.gainStamina(-5000);
        f.gainStamina(-1);
        assertEquals(0,f.stamina);
    }
    @Test void kiClamps() {
        f.ki=95;
        f.gainKi(9);
        assertEquals(100,f.ki);
        f.gainKi(-110);
        assertEquals(0,f.ki);
    }
    @Test void scaleByStamina() {
        assertEquals(5,Tuning.scale(4,1000));
        assertEquals(7,Tuning.scale(7,500));
        assertEquals(2,Tuning.scale(4,100));
        assertEquals(1,Tuning.scale(1,0));
        assertEquals(5,Tuning.scale(4,700));
        assertEquals(2,Tuning.scale(4,250));
    }
}
