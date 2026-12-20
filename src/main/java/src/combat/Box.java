package src.combat;

public record Box(int x, int y, int width, int height) {
    public static final Box EMPTY = new Box(0,0,0,0);
    public boolean overlaps(Box other) {
        return width > 0 && height > 0 && other.width > 0 && other.height > 0
            && x < other.x + other.width && x + width > other.x
            && y < other.y + other.height && y + height > other.y;
    }

    public Box at(FighterState f) {
        return new Box(f.x + (f.direction > 0 ? x : 128 - x - width), f.y + y, width, height);
    }
}
