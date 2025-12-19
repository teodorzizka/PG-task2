package pg1_task2;

public class DashedGradientLine extends GradientLine {
    public final int dashLen;
    public final int gapLen;
    public DashedGradientLine(Point a, Point b, int argbStart, int argbEnd, int dashLen, int gapLen) {
        super(a, b, argbStart, argbEnd);
        this.dashLen = dashLen;
        this.gapLen = gapLen;
    }
}
