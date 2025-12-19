package pg1_task2;

public class PolygonRasterizer {
    private final LineDrawer lineDrawer;

    public PolygonRasterizer(LineDrawer lineDrawer) {
        this.lineDrawer = lineDrawer;
    }

    public void drawPolyline(Polygon poly, int color) {
        if (poly == null || poly.size() < 2) return;
        for (int i = 0; i < poly.size() - 1; i++) {
            lineDrawer.draw(new Line(poly.get(i), poly.get(i + 1), color));
        }
    }

    public void drawOutline(Polygon poly, int color) {
        if (poly == null || poly.size() < 2) return;

        drawPolyline(poly, color);



        if (poly.size() >= 3) {
            lineDrawer.draw(new Line(poly.get(poly.size() - 1), poly.get(0), color));
        }
    }
}
