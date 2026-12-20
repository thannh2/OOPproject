package src.main;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import src.combat.Motion;

class IndicatorTest {
    @Test void lowerFighterStaysBelowTheOtherLabel() {
        var upper=GamePanel.indicatorBounds(300,Motion.FLOOR-10,null);
        var lower=GamePanel.indicatorBounds(300,Motion.FLOOR,upper);
        assertTrue(lower.y>upper.y+upper.height);
        assertTrue(lower.y+lower.height<=720);
    }

    @Test void adjacentFightersKeepBothLabelsVisible() {
        var first=GamePanel.indicatorBounds(550,Motion.FLOOR,null);
        for(int dx:new int[]{-128,-127,-45,0,45,127,128}) {
            for(int dy=-35;dy<=0;dy++) {
                var second=GamePanel.indicatorBounds(550+dx,Motion.FLOOR+dy,first);
                assertFalse(first.intersects(second),"dx="+dx+", dy="+dy);
                assertTrue(second.y+second.height<=720);
                if(Math.abs(dx)>=128 || dy<=-30) assertEquals(first.y+dy,second.y);
            }
        }
    }
}
