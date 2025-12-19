package pg1_task2;
public class GradientLine extends Line {
    public final int argbStart;
    public final int argbEnd;
    public GradientLine(Point a, Point b, int argbStart, int argbEnd) {
        super(a, b, argbStart); // keep color field meaningful (start color)
        this.argbStart = argbStart;
        this.argbEnd = argbEnd;
    }
}
