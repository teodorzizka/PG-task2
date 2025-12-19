package pg1_task2.fill;

import pg1_task2.Filler;
import pg1_task2.Raster;

import java.util.ArrayDeque;
import java.util.Deque;



public class SeedFill implements Filler {
    public enum Mode { BY_BACKGROUND, BY_BOUNDARY }
    private final Raster raster;
    private final int seedX, seedY;
    private final int backgroundColor;
    private final int boundaryColor;
    private final PaternFill pattern;
    private final Mode mode;


    public SeedFill(Raster raster,
                    int seedX, int seedY,
                    int backgroundColor,
                    int boundaryColor,
                    PaternFill pattern,
                    Mode mode) {
        this.raster = raster;
        this.seedX = seedX;
        this.seedY = seedY;
        this.backgroundColor = backgroundColor;
        this.boundaryColor = boundaryColor;
        this.pattern = pattern;
        this.mode = mode;
    }

    @Override
    public void fill() {
        if (raster == null || pattern == null) return;


        int w = raster.getWidth();
        int h = raster.getHeight();
        if (seedX < 0 || seedX >= w || seedY < 0 || seedY >= h) return;
        int start = raster.getPixel(seedX, seedY);
        if (mode == Mode.BY_BACKGROUND && start != backgroundColor) return;
        if (mode == Mode.BY_BOUNDARY && start == boundaryColor) return;

        boolean[] visited = new boolean[w * h];
        Deque<int[]> st = new ArrayDeque<>();
        st.push(new int[]{seedX, seedY});


        while (!st.isEmpty()) {
            int[] p = st.pop();
            int x = p[0], y = p[1];

            if (x < 0 || x >= w || y < 0 || y >= h) continue;
            int idx = y * w + x;
            if (visited[idx]) continue;
            visited[idx] = true;




            int c = raster.getPixel(x, y);
            if (mode == Mode.BY_BACKGROUND) {
                if (c != backgroundColor) continue;
            } else {
                if (c == boundaryColor) continue;
            }

            raster.setPixel(x, y, pattern.colorAt(x, y));
            st.push(new int[]{x + 1, y});
            st.push(new int[]{x - 1, y});
            st.push(new int[]{x, y + 1});
            st.push(new int[]{x, y - 1});
        }
    }
}
