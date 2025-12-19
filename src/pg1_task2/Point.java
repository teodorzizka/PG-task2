package pg1_task2;

public final class Point {
    public final double x;
    public final double y;
    public Point(double x, double y) { this.x = x; this.y = y; }
    public int ix() { return (int) Math.round(x); }
    public int iy() { return (int) Math.round(y); }
    public Point add(Point o) { return new Point(x + o.x, y + o.y); }
    public Point sub(Point o) { return new Point(x - o.x, y - o.y); }
    public Point mul(double k) { return new Point(x * k, y * k); }
}
