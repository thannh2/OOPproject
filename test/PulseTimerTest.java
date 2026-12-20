package src.main;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PulseTimerTest {
    @Test void rearmedPulseSurvivesExpiryInsidePreviousListener() throws Exception {
        var pulses=new CountDownLatch(2);
        var timer=DragonSmashBall.pulseTimer(event->{
            pulses.countDown();
            if(pulses.getCount()!=1) return;
            var source=(Timer)event.getSource();
            source.restart();
            // Hold the EDT until TimerQueue posts the next one-shot, as during a slow route.
            long limit=System.nanoTime()+TimeUnit.SECONDS.toNanos(1);
            while(source.isRunning() && System.nanoTime()<limit) LockSupport.parkNanos(100_000);
        });
        try {
            SwingUtilities.invokeAndWait(timer::start);
            assertTrue(pulses.await(2,TimeUnit.SECONDS),"Lost rearmed Swing pulse");
        } finally {
            SwingUtilities.invokeAndWait(timer::stop);
        }
    }
}
