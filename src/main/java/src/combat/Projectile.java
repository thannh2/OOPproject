package src.combat;

public final class Projectile {
    public int x, y, direction, age, speed;
    public boolean active;
    private final int diameter;

    public Projectile() { this(0); }
    Projectile(int diameter) { this.diameter=diameter; }

    public void launch(int x, int y, int direction) {
        launch(x, y, direction, Tuning.SHOT_SPEED);
    }

    public void launch(int x, int y, int direction, int speed) {
        this.speed = speed;
        this.x = x;
        this.y = y;
        this.direction = direction;
        active = true;
        age = 0;
    }

    public void step() {
        if (!active) return;
        x += direction * speed;
        age++;
        active = x < 1280 && x + (diameter==0?100:diameter) > 0;
    }

    public Box box() {
        return active ? contactBox() : Box.EMPTY;
    }
    Box contactBox() {
        if (diameter>0) return new Box(x,y,diameter,diameter);
        return new Box(x + (direction > 0 ? 56 : 0), y, 44,40);
    }
}
