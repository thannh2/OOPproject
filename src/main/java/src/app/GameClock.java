package src.app;

/** EDT only. Remainder is measured in nanoseconds times ticks per second. */
public final class GameClock {
    private long last, remainder, dropped;

    /** Lifetime total. A reset excludes time spent paused, but preserves prior losses. */
    public long droppedSteps() { return dropped; }
    private boolean started;

    public int advance(long now) {
        if (!started) {
            last = now;
            started = true;
        }
        long elapsed = Math.max(now - last, 0L);
        if (elapsed > 1_000_000_000L) {
            // Count whole ticks beyond the old clamp without carrying that time into play.
            long excess = elapsed - 1_000_000_000L;
            dropped += excess / 1_000_000_000L * 60
                    + (excess % 1_000_000_000L * 60 + remainder) / 1_000_000_000L;
            elapsed = 1_000_000_000L;
        }
        last = now;
        remainder += elapsed * 60;
        int steps = (int)(remainder / 1_000_000_000L);
        remainder %= 1_000_000_000L;
        int run = Math.min(steps, 5);
        dropped += steps - run;
        return run;
    }

    private long nextPaint=Long.MIN_VALUE;
    public boolean shouldPaint(long now,int fps) {
        if (now<nextPaint) return false;
        long interval=1_000_000_000L/fps;
        // Preserve partial intervals across timer pulses, but never burst after a stall.
        nextPaint=(nextPaint<=now-interval ? now : nextPaint)+interval;
        return true;
    }

    /** Time left until the earlier of the next simulation tick and paint deadline.
     * Wake a little early to absorb Swing timer jitter. Recheck on the EDT, never spin. */
    public int nextDelayMillis(long now) {
        if (!started) return 1;
        long nextTick = last + (1_000_000_000L - remainder + 59) / 60;
        long due = nextPaint == Long.MIN_VALUE ? nextTick : Math.min(nextTick, nextPaint);
        long remaining = due - now;
        return (int)Math.max(1, remaining / 1_350_000L);
    }

    public void reset() {
        nextPaint=Long.MIN_VALUE;
        started = false;
        remainder = 0;
    }
}
