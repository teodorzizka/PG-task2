package pg1_task2;

public class DashedLine extends Line {
    public final int dashLen;
    public final int gapLen;

    public DashedLine(Point a, Point b, int color, int dashLen, int gapLen) {
        super(a, b, color);
        this.dashLen = dashLen;
        this.gapLen = gapLen;
    }
}
