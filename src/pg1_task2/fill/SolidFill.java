package pg1_task2.fill;

public class SolidFill implements PaternFill {
    private final int color;
    public SolidFill(int color) { this.color = color; }
    @Override public int colorAt(int x, int y) { return color; }
}
