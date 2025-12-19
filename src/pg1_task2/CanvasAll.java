package pg1_task2;

import pg1_task2.fill.ScanLine;
import pg1_task2.fill.SeedFill;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CanvasAll extends Canvas {

    private enum Mode { LINE, POLYGON, SEED_FILL, RECT_BASE, RECT_HEIGHT, CLIP_EDIT }

    private static final class StyledLine {
        final Point a, b;
        final boolean gradient;
        final boolean dashed;
        final int c1, c2;
        final int dashLen, gapLen;

        StyledLine(Point a, Point b, boolean gradient, int c1, int c2, boolean dashed, int dashLen, int gapLen) {
            this.a = a; this.b = b;
            this.gradient = gradient;
            this.dashed = dashed;
            this.c1 = c1; this.c2 = c2;
            this.dashLen = dashLen; this.gapLen = gapLen;
        }
    }

    private final List<StyledLine> lines = new ArrayList<>();
    private boolean gradientMode = false;
    private boolean dashedMode = false;
    private static final int DASH_LEN = 6;
    private static final int GAP_LEN  = 4;

    private Point lineStart = null;
    private Point lineCurrent = null;
    private boolean draggingLine = false;

    private final List<Polygon> polygons = new ArrayList<>();
    private Polygon currentPolygon = new Polygon();
    private Point polyCurrent = null;
    private boolean draggingPoly = false;
    private SeedFill.Mode seedMode = SeedFill.Mode.BY_BOUNDARY;

    private static final class SeedAction {
        final int x, y;
        final SeedFill.Mode mode;
        SeedAction(int x, int y, SeedFill.Mode mode) { this.x = x; this.y = y; this.mode = mode; }
    }
    private final List<SeedAction> seedActions = new ArrayList<>();


    private final List<RectanglePolygon> rectangles = new ArrayList<>();
    private Point rectA = null, rectB = null;
    private boolean draggingRect = false;

    private boolean plusHeld = false;
    private boolean rectBaseDone = false;
    private Mode rectReturnMode = Mode.LINE;

    private boolean rectArmedByButton = false;


    private final Polygon clipPolygon = new Polygon();
    private boolean showClip = false;
    private boolean showClipBeforeEdit = false;

    private boolean fillClipped = false;
    private Polygon clipped = null;

    private int clipDragIndex = -1;
    private static final int VTX_PICK_RADIUS = 18;

    private Mode mode = Mode.LINE;

    private boolean fillStoredPolygons = false;

    public CanvasAll(int w, int h) {
        super(w, h);

        buildDefaultClipPolygon(w, h);

        initMouse();
        initKeyBindings();
        initHeldKeys();

        redrawScene();
    }


    public void armRectangleFromPanel() {
        rectArmedByButton = true;
        rectReturnMode = mode;
        mode = Mode.RECT_BASE;
        rectA = rectB = null;
        rectBaseDone = false;
        redrawScene();
        requestFocusInWindow();
    }

    private void initHeldKeys() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ADD || e.getKeyChar() == '+') {
                    plusHeld = true;
                }
            }
            @Override
            public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ADD || e.getKeyChar() == '+') {
                    plusHeld = false;
                }
            }
        });
    }

    private void initMouse() {
        MouseAdapter ma = new MouseAdapter() {

            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                Point p = new Point(e.getX(), e.getY());

                if (mode == Mode.CLIP_EDIT) {
                    clipDragIndex = pickVertexIndex(clipPolygon, p, VTX_PICK_RADIUS);
                    return;
                }


                if (plusHeld || rectArmedByButton) {
                    if (plusHeld) rectReturnMode = mode;
                    rectArmedByButton = false;

                    mode = Mode.RECT_BASE;
                    rectA = p;
                    rectB = p;
                    rectBaseDone = false;
                    draggingRect = true;
                    redrawScene();
                    return;
                }

                if (mode == Mode.LINE) {
                    lineStart = p;
                    lineCurrent = p;
                    draggingLine = true;
                    redrawScene();
                    return;
                }

                if (mode == Mode.POLYGON) {
                    polyCurrent = p;
                    draggingPoly = true;
                    redrawScene();
                }
            }

            @Override public void mouseDragged(MouseEvent e) {
                Point mouse = new Point(e.getX(), e.getY());

                if (mode == Mode.CLIP_EDIT) {
                    if (clipDragIndex >= 0) {
                        clipPolygon.set(clipDragIndex, mouse);
                        clipped = null;
                        redrawScene();
                    }
                    return;
                }

                if (mode == Mode.LINE && draggingLine && lineStart != null) {
                    lineCurrent = e.isShiftDown() ? getSnappedPoint(lineStart, mouse) : mouse;
                    redrawScene();
                    return;
                }

                if (mode == Mode.POLYGON && draggingPoly) {
                    int n = currentPolygon.size();
                    if (n >= 1 && e.isShiftDown()) {
                        Point last = currentPolygon.get(n - 1);
                        polyCurrent = getSnappedPoint(last, mouse);
                    } else {
                        polyCurrent = mouse;
                    }
                    redrawScene();
                    return;
                }

                if (mode == Mode.RECT_BASE && draggingRect && rectA != null) {
                    rectB = mouse;
                    redrawScene();
                }
            }

            @Override public void mouseReleased(MouseEvent e) {
                Point mouse = new Point(e.getX(), e.getY());

                if (mode == Mode.CLIP_EDIT) {
                    clipDragIndex = -1;
                    return;
                }

                if (mode == Mode.LINE && draggingLine) {
                    draggingLine = false;
                    if (lineStart != null) {
                        Point end = e.isShiftDown() ? getSnappedPoint(lineStart, mouse) : mouse;

                        int c1 = gradientMode ? 0xFFFF0000 : 0xFF000000;
                        int c2 = gradientMode ? 0xFF0000FF : 0xFF000000;

                        lines.add(new StyledLine(
                                lineStart, end,
                                gradientMode, c1, c2,
                                dashedMode, DASH_LEN, GAP_LEN
                        ));
                    }
                    lineStart = null;
                    lineCurrent = null;
                    redrawScene();
                    return;
                }

                if (mode == Mode.POLYGON && draggingPoly) {
                    draggingPoly = false;

                    if (SwingUtilities.isRightMouseButton(e)) {
                        closeCurrentPolygon();
                    } else {
                        Point end = mouse;
                        int n = currentPolygon.size();
                        if (n >= 1 && e.isShiftDown()) {
                            Point last = currentPolygon.get(n - 1);
                            end = getSnappedPoint(last, mouse);
                        }
                        currentPolygon.add(end);
                    }

                    polyCurrent = null;
                    redrawScene();
                    return;
                }

                if (mode == Mode.RECT_BASE && draggingRect) {
                    draggingRect = false;
                    rectB = mouse;
                    rectBaseDone = true;
                    mode = Mode.RECT_HEIGHT;
                    redrawScene();
                }
            }

            @Override public void mouseClicked(MouseEvent e) {

                if (mode == Mode.SEED_FILL) {
                    seedActions.add(new SeedAction(e.getX(), e.getY(), seedMode));
                    redrawScene();
                    return;
                }

                if (mode == Mode.RECT_HEIGHT && rectBaseDone && rectA != null && rectB != null) {
                    RectanglePolygon rp = RectanglePolygon.fromBaseAndPoint(rectA, rectB, new Point(e.getX(), e.getY()));
                    if (rp != null) rectangles.add(rp);

                    rectA = rectB = null;
                    rectBaseDone = false;
                    mode = rectReturnMode;
                    redrawScene();
                }
            }
        };

        addMouseListener(ma);
        addMouseMotionListener(ma);
    }

    private void initKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();
        bind(im, am, 'C', this::clearAllState);
        bind(im, am, 'L', () -> { mode = Mode.LINE; });
        bind(im, am, 'P', () -> { mode = Mode.POLYGON; });
        bind(im, am, 'N', () -> { currentPolygon = new Polygon(); polyCurrent = null; });
        bind(im, am, 'G', () -> { gradientMode = !gradientMode; });
        bind(im, am, 'D', () -> { dashedMode = !dashedMode; });
        bind(im, am, 'F', () -> { mode = Mode.SEED_FILL; });
        bind(im, am, 'M', () -> {
            seedMode = (seedMode == SeedFill.Mode.BY_BOUNDARY)
                    ? SeedFill.Mode.BY_BACKGROUND
                    : SeedFill.Mode.BY_BOUNDARY;
        });

        bind(im, am, 'O', this::clipLastPolygon);
        bind(im, am, 'S', () -> { fillClipped = !fillClipped; });
        bind(im, am, 'K', () -> { showClip = !showClip; });
        bind(im, am, 'E', () -> {
            if (mode == Mode.CLIP_EDIT) {
                mode = Mode.POLYGON;
                showClip = showClipBeforeEdit;
            } else {
                showClipBeforeEdit = showClip;
                mode = Mode.CLIP_EDIT;
                showClip = true;
            }
        });

        bind(im, am, 'I', () -> {
            clipPolygon.reverse();
            clipped = null;
        });

        bind(im, am, 'V', () -> { fillStoredPolygons = !fillStoredPolygons; });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "closePoly");
        am.put("closePoly", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                closeCurrentPolygon();
                redrawScene();
            }
        });
    }
    private void bind(InputMap im, ActionMap am, char key, Runnable action) {
        String name = "key_" + key;
        im.put(KeyStroke.getKeyStroke(key), name);
        im.put(KeyStroke.getKeyStroke(Character.toLowerCase(key)), name);
        am.put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                action.run();
                redrawScene();
            }
        });
    }




    private void clearAllState() {
        lines.clear();
        polygons.clear();
        currentPolygon = new Polygon();
        polyCurrent = null;

        rectangles.clear();
        rectA = rectB = null;
        rectBaseDone = false;
        draggingRect = false;
        rectArmedByButton = false;

        lineStart = lineCurrent = null;
        draggingLine = false;
        draggingPoly = false;

        seedActions.clear();

        clipped = null;

        raster.clear(backgroundColor);
        repaint();
    }
    private void closeCurrentPolygon() {
        if (currentPolygon == null || currentPolygon.size() < 3) {
            currentPolygon = new Polygon();
            return;
        }
        Polygon stored = new Polygon();
        for (int i = 0; i < currentPolygon.size(); i++) stored.add(currentPolygon.get(i));
        polygons.add(stored);

        currentPolygon = new Polygon();
        polyCurrent = null;
    }

    private void clipLastPolygon() {
        if (polygons.isEmpty()) return;
        Polygon subject = polygons.get(polygons.size() - 1);
        clipped = Polygon.clipConvex(subject, clipPolygon);
    }




    private void buildDefaultClipPolygon(int w, int h) {
        clipPolygon.clear();
        clipPolygon.add(new Point(w * 0.25, h * 0.20));
        clipPolygon.add(new Point(w * 0.75, h * 0.18));
        clipPolygon.add(new Point(w * 0.85, h * 0.50));
        clipPolygon.add(new Point(w * 0.70, h * 0.85));
        clipPolygon.add(new Point(w * 0.30, h * 0.82));
    }
    private void redrawScene() {
        raster.clear(backgroundColor);
        for (StyledLine l : lines) drawStyledLine(l);
        for (Polygon p : polygons) {
            if (fillStoredPolygons && mode != Mode.SEED_FILL) {
                new ScanLine(raster, p, fillPattern).fill();
            }
            polygonRasterizer.drawOutline(p, boundaryColor);
        }
        polygonRasterizer.drawPolyline(currentPolygon, boundaryColor);
        if (mode == Mode.POLYGON && polyCurrent != null && currentPolygon.size() >= 1) {
            Point last = currentPolygon.get(currentPolygon.size() - 1);
            lineDrawer.draw(new Line(last, polyCurrent, boundaryColor));
        }
        for (RectanglePolygon rp : rectangles) {
            if (fillStoredPolygons && mode != Mode.SEED_FILL) {
                new ScanLine(raster, rp, fillPattern).fill();
            }
            polygonRasterizer.drawOutline(rp, boundaryColor);
        }
        if ((mode == Mode.RECT_BASE || mode == Mode.RECT_HEIGHT) && rectA != null && rectB != null) {
            lineDrawer.draw(new Line(rectA, rectB, 0xFFFF0000));
        }
        if (showClip) {
            polygonRasterizer.drawOutline(clipPolygon, 0xFFFF8800);
            drawVertices(clipPolygon, 0xFFFF8800);
        }
        if (clipped != null) {
            if (fillClipped && mode != Mode.SEED_FILL) new ScanLine(raster, clipped, fillPattern).fill();
            polygonRasterizer.drawOutline(clipped, 0xFFAA00AA);
        }
        if (!seedActions.isEmpty()) {
            for (SeedAction a : seedActions) {
                new SeedFill(raster, a.x, a.y, backgroundColor, boundaryColor, fillPattern, a.mode).fill();
            }
            for (Polygon p : polygons) polygonRasterizer.drawOutline(p, boundaryColor);
            polygonRasterizer.drawPolyline(currentPolygon, boundaryColor);
            for (RectanglePolygon rp : rectangles) polygonRasterizer.drawOutline(rp, boundaryColor);
            if (showClip) polygonRasterizer.drawOutline(clipPolygon, 0xFFFF8800);
            if (clipped != null) polygonRasterizer.drawOutline(clipped, 0xFFAA00AA);
        }
        if (mode == Mode.LINE && draggingLine && lineStart != null && lineCurrent != null) {
            StyledLine preview = new StyledLine(
                    lineStart, lineCurrent,
                    gradientMode, gradientMode ? 0xFFFF0000 : 0xFF000000,
                    gradientMode ? 0xFF0000FF : 0xFF000000,
                    dashedMode, DASH_LEN, GAP_LEN
            );
            drawStyledLine(preview);
        }
        repaint();
    }



    private void drawStyledLine(StyledLine l) {
        if (l.gradient && l.dashed) {
            lineDrawer.draw(new DashedGradientLine(l.a, l.b, l.c1, l.c2, l.dashLen, l.gapLen));
        } else if (l.gradient) {
            lineDrawer.draw(new GradientLine(l.a, l.b, l.c1, l.c2));
        } else if (l.dashed) {
            lineDrawer.draw(new DashedLine(l.a, l.b, l.c1, l.dashLen, l.gapLen));
        } else {
            lineDrawer.draw(new Line(l.a, l.b, l.c1));
        }
    }


    private void drawVertices(Polygon p, int color) {
        if (p == null) return;
        for (int i = 0; i < p.size(); i++) {
            Point v = p.get(i);
            drawMarker(v.ix(), v.iy(), color);
        }
    }
    private void drawMarker(int x, int y, int argb) {
        for (int dx = -5; dx <= 5; dx++) raster.setPixel(x + dx, y, argb);
        for (int dy = -5; dy <= 5; dy++) raster.setPixel(x, y + dy, argb);
    }
    private static int pickVertexIndex(Polygon poly, Point mouse, int radiusPx) {
        if (poly == null) return -1;
        int best = -1;
        double bestD2 = radiusPx * radiusPx;
        for (int i = 0; i < poly.size(); i++) {
            Point v = poly.get(i);
            double dx = v.x - mouse.x;
            double dy = v.y - mouse.y;
            double d2 = dx*dx + dy*dy;
            if (d2 <= bestD2) {
                bestD2 = d2;
                best = i;
            }
        }
        return best;
    }





    private static Point getSnappedPoint(Point start, Point mouse) {
        double x0 = start.x, y0 = start.y;
        double xm = mouse.x, ym = mouse.y;
        double dx = xm - x0;
        double dy = ym - y0;
        double xh = xm, yh = y0;
        double xv = x0, yv = ym;
        double s1 = (dx + dy) / 2.0;
        double xd1 = x0 + s1;
        double yd1 = y0 + s1;
        double s2 = (dx - dy) / 2.0;
        double xd2 = x0 + s2;
        double yd2 = y0 - s2;
        double d2h = dist2(xm, ym, xh, yh);
        double d2v = dist2(xm, ym, xv, yv);
        double d2d1 = dist2(xm, ym, xd1, yd1);
        double d2d2 = dist2(xm, ym, xd2, yd2);
        double bestX = xh, bestY = yh, best = d2h;
        if (d2v < best)  { best = d2v;  bestX = xv;  bestY = yv;  }
        if (d2d1 < best) { best = d2d1; bestX = xd1; bestY = yd1; }
        if (d2d2 < best) { best = d2d2; bestX = xd2; bestY = yd2; }
        return new Point((int)Math.round(bestX), (int)Math.round(bestY));
    }


    private static double dist2(double x1, double y1, double x2, double y2) {
        double dx = x1 - x2;
        double dy = y1 - y2;
        return dx * dx + dy * dy;
    }



    public boolean isShowClip() { return showClip; }
    public boolean isFillStoredPolygons() { return fillStoredPolygons; }
    public boolean isFillClipped() { return fillClipped; }
    public SeedFill.Mode getSeedMode() { return seedMode; }
    public String getModeName() { return mode.name(); }


    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(raster.getImage(), 0, 0, null);
    }
}
