package pg1_task2;
public class LineDrawer {
    private final LineRasterizer rasterizer;

    public LineDrawer(LineRasterizer rasterizer) {
        this.rasterizer = rasterizer;
    }

    public void draw(Line line) {
        rasterizer.rasterizeLine(line.a.ix(), line.a.iy(), line.b.ix(), line.b.iy(), line.color);
    }
    public void draw(DashedLine line) {
        rasterizer.rasterizeDashedLine(
                line.a.ix(), line.a.iy(),
                line.b.ix(), line.b.iy(),
                line.color,
                line.dashLen, line.gapLen
        );
    }

    public void draw(GradientLine line) {
        rasterizer.rasterizeGradientLine(
                line.a.ix(), line.a.iy(),
                line.b.ix(), line.b.iy(),
                line.argbStart, line.argbEnd
        );
    }


    public void draw(DashedGradientLine line) {
        rasterizer.rasterizeDashedGradientLine(
                line.a.ix(), line.a.iy(),
                line.b.ix(), line.b.iy(),
                line.argbStart, line.argbEnd,
                line.dashLen, line.gapLen
        );
    }
}
