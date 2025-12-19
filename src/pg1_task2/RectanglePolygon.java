package pg1_task2;

public class RectanglePolygon extends Polygon {

    public RectanglePolygon() { super(); }
    public static RectanglePolygon fromBaseAndPoint(Point a, Point b, Point c) {
        Polygon p = Polygon.rectangleFromBaseAndPoint(a, b, c);
        if (p == null || p.size() != 4) return null;
        RectanglePolygon rp = new RectanglePolygon();
        for (int i = 0; i < p.size(); i++) rp.add(p.get(i));
        return rp;
    }
}
