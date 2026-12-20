package src.render;

/** Per-panel EDT log. Read after sampling. No I/O or collection growth in the render loop. */
public final class FrameProbe {
    public static final int CAPACITY=32768;
    public enum Kind { PULSE, REQUEST, INPUT, PAINT }
    private final Kind[] kinds=new Kind[CAPACITY];
    private final long[] times=new long[CAPACITY], values=new long[CAPACITY];
    private int size;
    private boolean overflow, pending, visible;
    private long pressed;

    public int size() { return size; }
    public boolean overflow() { return overflow; }
    public Kind kind(int i) { return kinds[i]; }
    public long time(int i) { return times[i]; }
    public long value(int i) { return values[i]; }

    private void add(Kind kind,long time,long value) {
        if(size==CAPACITY) { overflow=true; return; }
        kinds[size]=kind;
        times[size]=time;
        values[size++]=value;
    }

    public void clear() {
        size=0;
        overflow=false;
        cancelInput();
    }

    public void pulse(long now,int steps) { add(Kind.PULSE,now,steps); }
    public void request(long now) { add(Kind.REQUEST,now,0); }

    // Only P1's idle-to-punch transition is instrumented. An unrelated repaint
    // between the Swing action and the first simulation update must not count.
    public void input(long when) {
        if(pending) return;
        add(Kind.INPUT,when,0);
        pending=true;
        pressed=when;
    }

    public void updated(boolean punching) {
        if(!punching) cancelInput();
        else visible=pending;
    }

    public void cancelInput() { pending=visible=false; }

    public void painted(long end) {
        add(Kind.PAINT,end,visible?end-pressed:0);
        if(visible) cancelInput();
    }
}
