package pg1_task2;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Polygon {
    protected final List<Point> vertices = new ArrayList<>();



    public void add(Point p) { vertices.add(p); }
    public void clear() { vertices.clear(); }
    public int size() { return vertices.size(); }
    public Point get(int i) { return vertices.get(i); }
    public void set(int i, Point p) { vertices.set(i, p); }
    public void reverse() { Collections.reverse(vertices); }
    public List<Point> getVertices() { return Collections.unmodifiableList(vertices); }
    public boolean isValid() { return size() >= 3; }

    public static Polygon rectangleFromBaseAndPoint(Point a, Point b, Point c) {
        Polygon p = new Polygon();
        Point u = b.sub(a);
        double len = Math.hypot(u.x, u.y);
        if (len == 0) { p.add(a); p.add(a); p.add(a); p.add(a); return p; }


        Point n = new Point(-u.y / len, u.x / len);
        double h = cross(u, c.sub(a)) / len;

        Point d = a.add(n.mul(h));
        Point e = b.add(n.mul(h));
        p.add(a); p.add(b); p.add(e); p.add(d);
        return p;
    }


    public static Polygon clipConvex(Polygon subject, Polygon clip) {
        if (subject == null || clip == null || !subject.isValid() || !clip.isValid()) return null;

        List<Point> output = new ArrayList<>(subject.vertices);
        boolean ccw = signedArea(clip) > 0;
        for (int i = 0; i < clip.size(); i++) {
            Point A = clip.get(i);
            Point B = clip.get((i + 1) % clip.size());


            List<Point> input = output;
            output = new ArrayList<>();
            if (input.isEmpty()) break;




            Point S = input.get(input.size() - 1);
            for (Point E : input) {
                boolean Ein = inside(E, A, B, ccw);
                boolean Sin = inside(S, A, B, ccw);
                if (Ein) {
                    if (!Sin) output.add(intersection(S, E, A, B));
                    output.add(E);
                } else if (Sin) {
                    output.add(intersection(S, E, A, B));
                }
                S = E;
            }
        }

        Polygon res = new Polygon();
        for (Point p : output) res.add(p);
        return res.isValid() ? res : null;
    }

    private static boolean inside(Point P, Point A, Point B, boolean ccw) {
        double c = cross(B.sub(A), P.sub(A));
        return ccw ? c >= 0 : c <= 0;
    }

    private static Point intersection(Point S, Point E, Point A, Point B) {
        Point r = E.sub(S);
        Point s = B.sub(A);
        double denom = cross(r, s);
        if (Math.abs(denom) < 1e-12) return E;
        double t = cross(A.sub(S), s) / denom;
        return new Point(S.x + t * r.x, S.y + t * r.y);
    }

    private static double signedArea(Polygon p) {
        double area2 = 0;
        for (int i = 0; i < p.size(); i++) {
            Point a = p.get(i);
            Point b = p.get((i + 1) % p.size());
            area2 += a.x * b.y - b.x * a.y;
        }
        return area2 / 2.0;
    }
    private static double cross(Point a, Point b) {
        return a.x * b.y - a.y * b.x;
    }
}
