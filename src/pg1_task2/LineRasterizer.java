package pg1_task2;

public abstract class LineRasterizer {
    protected final Raster raster;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public abstract void rasterizeLine(int x1, int y1, int x2, int y2, int argb);
    public void rasterizeDashedLine(int x1, int y1, int x2, int y2, int argb, int dashLen, int gapLen) {
        rasterizeLine(x1, y1, x2, y2, argb);
    }

    public void rasterizeGradientLine(int x1, int y1, int x2, int y2, int argbStart, int argbEnd) {
        rasterizeLine(x1, y1, x2, y2, argbStart);
    }



    public void rasterizeDashedGradientLine(int x1, int y1, int x2, int y2,
                                            int argbStart, int argbEnd,
                                            int dashLen, int gapLen) {
        rasterizeDashedLine(x1, y1, x2, y2, argbStart, dashLen, gapLen);
    }


    public static final class Bresenham extends LineRasterizer {
        public Bresenham(Raster raster) { super(raster); }

        @Override
        public void rasterizeLine(int x1, int y1, int x2, int y2, int argb) {
            drawCore(x1, y1, x2, y2, new SolidStyle(argb));
        }

        @Override
        public void rasterizeDashedLine(int x1, int y1, int x2, int y2, int argb, int dashLen, int gapLen) {
            drawCore(x1, y1, x2, y2, new DashedSolidStyle(argb, dashLen, gapLen));
        }

        @Override
        public void rasterizeGradientLine(int x1, int y1, int x2, int y2, int argbStart, int argbEnd) {
            drawCore(x1, y1, x2, y2, new GradientStyle(argbStart, argbEnd, false, 1, 0));
        }

        @Override
        public void rasterizeDashedGradientLine(int x1, int y1, int x2, int y2,
                                                int argbStart, int argbEnd,
                                                int dashLen, int gapLen) {
            drawCore(x1, y1, x2, y2, new GradientStyle(argbStart, argbEnd, true, dashLen, gapLen));
        }

        private interface Style {
            int colorAt(int step, int stepsTotal);
        }

        private static final class SolidStyle implements Style {
            private final int argb;
            SolidStyle(int argb) { this.argb = argb; }
            @Override public int colorAt(int step, int stepsTotal) { return argb; }
        }


        private static final class DashedSolidStyle implements Style {
            private final int argb, dashLen, gapLen, period;
            DashedSolidStyle(int argb, int dashLen, int gapLen) {
                this.argb = argb;
                this.dashLen = Math.max(1, dashLen);
                this.gapLen = Math.max(0, gapLen);
                this.period = this.dashLen + this.gapLen;
            }
            @Override public int colorAt(int step, int stepsTotal) {
                if (gapLen == 0) return argb;
                int m = step % period;
                return (m < dashLen) ? argb : Integer.MIN_VALUE;
            }
        }


        private static final class GradientStyle implements Style {
            private final int a1,r1,g1,b1;
            private final int a2,r2,g2,b2;
            private final boolean dashed;
            private final int dashLen, gapLen, period;
            GradientStyle(int argbStart, int argbEnd, boolean dashed, int dashLen, int gapLen) {
                this.a1 = (argbStart >>> 24) & 0xFF;
                this.r1 = (argbStart >>> 16) & 0xFF;
                this.g1 = (argbStart >>>  8) & 0xFF;
                this.b1 = (argbStart       ) & 0xFF;
                this.a2 = (argbEnd >>> 24) & 0xFF;
                this.r2 = (argbEnd >>> 16) & 0xFF;
                this.g2 = (argbEnd >>>  8) & 0xFF;
                this.b2 = (argbEnd       ) & 0xFF;
                this.dashed = dashed;
                this.dashLen = Math.max(1, dashLen);
                this.gapLen = Math.max(0, gapLen);
                this.period = this.dashLen + this.gapLen;
            }
            @Override public int colorAt(int step, int stepsTotal) {
                if (dashed && gapLen > 0) {
                    int m = step % period;
                    if (m >= dashLen) return Integer.MIN_VALUE;
                }
                double t = (stepsTotal <= 1) ? 0.0 : (double) step / (double)(stepsTotal - 1);
                int a = (int)Math.round(a1 + (a2 - a1) * t);
                int r = (int)Math.round(r1 + (r2 - r1) * t);
                int g = (int)Math.round(g1 + (g2 - g1) * t);
                int b = (int)Math.round(b1 + (b2 - b1) * t);
                return (a << 24) | (r << 16) | (g << 8) | b;
            }
        }



        private void drawCore(int x1, int y1, int x2, int y2, Style style) {
            int dx = Math.abs(x2 - x1);
            int dy = Math.abs(y2 - y1);
            int sx = x1 < x2 ? 1 : -1;
            int sy = y1 < y2 ? 1 : -1;
            int err = dx - dy;
            int stepsTotal = Math.max(dx, dy) + 1;
            int step = 0;
            while (true) {
                int argb = style.colorAt(step, stepsTotal);
                if (argb != Integer.MIN_VALUE) {
                    raster.setPixel(x1, y1, argb);
                }

                if (x1 == x2 && y1 == y2) break;


                int e2 = 2 * err;
                if (e2 > -dy) { err -= dy; x1 += sx; }
                if (e2 < dx)  { err += dx; y1 += sy; }
                step++;
            }
        }
    }
}
