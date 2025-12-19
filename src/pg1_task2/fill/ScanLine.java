package pg1_task2.fill;

import pg1_task2.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ScanLine implements Filler {

    private final Raster raster;
    private final Polygon polygon;
    private final PaternFill pattern;

    public ScanLine(Raster raster, Polygon polygon, PaternFill pattern) {
        this.raster = raster;
        this.polygon = polygon;
        this.pattern = pattern;
    }

    @Override
    public void fill() {
        if (polygon == null || polygon.size() < 3) return;

        int H = raster.getHeight();


        @SuppressWarnings("unchecked")
        List<Edge>[] ET = new List[H];
        for (int i = 0; i < H; i++) ET[i] = new ArrayList<>();

        int n = polygon.size();
        int minY = Integer.MAX_VALUE;
        int maxY = Integer.MIN_VALUE;



        for (int i = 0; i < n; i++) {
            Point p1 = polygon.get(i);
            Point p2 = polygon.get((i + 1) % n);

            int x1 = p1.ix(), y1 = p1.iy();
            int x2 = p2.ix(), y2 = p2.iy();

            if (y1 == y2) continue;


            if (y1 > y2) {
                int tx = x1; x1 = x2; x2 = tx;
                int ty = y1; y1 = y2; y2 = ty;
            }

            if (y2 <= 0 || y1 >= H) continue;

            double invSlope = (x2 - x1) / (double) (y2 - y1);

            int yStart = clamp(y1, 0, H - 1);
            int yEnd = clamp(y2, 0, H);

            double xAtYStart = x1 + (yStart - y1) * invSlope;
            ET[yStart].add(new Edge(yEnd, xAtYStart, invSlope));


            minY = Math.min(minY, yStart);
            maxY = Math.max(maxY, yEnd);
        }
        List<Edge> AET = new ArrayList<>();

        for (int y = minY; y < maxY; y++) {
            AET.addAll(ET[y]);

            final int yy = y;
            AET.removeIf(e -> yy >= e.yMax);


            AET.sort(Comparator.comparingDouble(e -> e.x));

            for (int i = 0; i + 1 < AET.size(); i += 2) {
                int xStart = (int) Math.ceil(AET.get(i).x);
                int xEnd = (int) Math.floor(AET.get(i + 1).x);

                for (int x = xStart; x <= xEnd; x++) {
                    raster.setPixel(x, y, pattern.colorAt(x, y));
                }
            }


            for (Edge e : AET) {
                e.x += e.invSlope;
            }
        }
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
