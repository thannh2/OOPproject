import org.junit.jupiter.api.Test;
import src.app.GameClock;
import src.app.MatchConfig;
import src.input.InputFrame;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class FrameTimingTest {
    @Test void resetDoesNotCatchUp() {
        var clock=new GameClock();
        clock.advance(0);
        clock.advance(16_000_000);
        clock.reset();
        assertEquals(0,clock.advance(5_000_000_000L));
        assertEquals(0,clock.advance(5_001_000_000L));
        assertEquals(0,clock.droppedSteps());
        assertTrue(clock.shouldPaint(5_001_000_000L,60));
    }

    @Test void stallCountsDroppedSteps() {
        var clock=new GameClock();
        clock.advance(0);
        assertEquals(5,clock.advance(200_000_000));
        assertEquals(7,clock.droppedSteps());
        clock.reset();
        assertEquals(0,clock.advance(900_000_000));
        assertEquals(7,clock.droppedSteps());
    }

    @Test void includesTimeBeyondClampWithoutChangingSimulation() {
        var clock=new GameClock();
        clock.advance(0);
        assertEquals(5,clock.advance(1_525_000_000L));
        assertEquals(86,clock.droppedSteps());
        // The original clock discards the fraction above one second.
        assertEquals(0,clock.advance(1_535_000_000L));
        assertEquals(1,clock.advance(1_545_000_000L));
        clock.reset();
        clock.advance(0);
        assertEquals(5,clock.advance(2_000_000_000L));
        assertEquals(86+115,clock.droppedSteps());
    }

    @Test void sixtyAndThirtyShareSimulation() {
        var a=new GameClock();
        var b=new GameClock();
        var first=MatchConfig.DEFAULT.newMatch();
        var second=MatchConfig.DEFAULT.newMatch();
        var move=new InputFrame(1,Set.of(),Set.of());
        int slow=0,fast=0;
        for(long now=0;now<=10_000_000_000L;now+=8_000_000) {
            if(a.shouldPaint(now,30)) slow++;
            if(b.shouldPaint(now,60)) fast++;
            int steps=a.advance(now);
            assertEquals(steps,b.advance(now));
            for(int i=0;i<steps;i++) {
                first.step(move,InputFrame.EMPTY);
                second.step(move,InputFrame.EMPTY);
                assertEquals(first.snapshot(),second.snapshot());
            }
        }
        assertEquals(600,first.tick);
        assertEquals(300,slow,2);
        assertEquals(600,fast,2);
        assertEquals(0,a.droppedSteps()+b.droppedSteps());
    }
}
