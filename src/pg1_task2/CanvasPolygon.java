package pg1_task2;
import pg1_task2.fill.SeedFill;

import java.awt.event.*;

public class CanvasPolygon extends Canvas {
    protected enum Mode { POLYGON, SEED_FILL, RECT_BASE, RECT_HEIGHT }
    protected Mode mode = Mode.POLYGON;
    protected final Polygon userPolygon = new Polygon();
    protected Polygon rectangle = null;
    protected Point dragPoint = null;
    protected boolean dragging = false;
    protected Point rectA = null;
    protected Point rectB = null;
    protected SeedFill.Mode seedMode = SeedFill.Mode.BY_BOUNDARY;
    protected boolean seedSet = false;
    protected int seedX = 0;
    protected int seedY = 0;



    public CanvasPolygon(int w, int h) {
        super(w, h);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (mode == Mode.RECT_BASE) {
                    rectA = new Point(e.getX(), e.getY());
                    rectB = rectA;
                    dragging = true;
                    dragPoint = rectB;
                    redraw();
                    return;
                }
                if (mode == Mode.POLYGON) {
                    dragging = true;
                    dragPoint = new Point(e.getX(), e.getY());
                    redraw();
                }
            }


            @Override public void mouseReleased(MouseEvent e) {
                if (!dragging) return;
                dragging = false;
                if (mode == Mode.RECT_BASE && rectA != null) {
                    rectB = new Point(e.getX(), e.getY());
                    dragPoint = null;
                    mode = Mode.RECT_HEIGHT;
                    redraw();
                    return;
                }
                if (mode == Mode.POLYGON) {
                    Point p = new Point(e.getX(), e.getY());
                    userPolygon.add(p);
                    dragPoint = null;
                    redraw();
                }
            }


            @Override public void mouseClicked(MouseEvent e) {
                if (mode == Mode.SEED_FILL) {
                    seedSet = true;
                    seedX = e.getX();
                    seedY = e.getY();
                    redraw();
                    return;
                }
                if (mode == Mode.RECT_HEIGHT && rectA != null && rectB != null) {
                    Point c = new Point(e.getX(), e.getY());
                    rectangle = Polygon.rectangleFromBaseAndPoint(rectA, rectB, c);
                    rectA = null; rectB = null;
                    mode = Mode.RECT_BASE;
                    redraw();
                }
            }
        });


        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (!dragging) return;
                if (mode == Mode.RECT_BASE && rectA != null) {
                    rectB = new Point(e.getX(), e.getY());
                    dragPoint = rectB;
                    redraw();
                    return;
                }
                if (mode == Mode.POLYGON) {
                    dragPoint = new Point(e.getX(), e.getY());
                    redraw();
                }
            }


            @Override public void mouseMoved(MouseEvent e) {
                if (mode == Mode.POLYGON) {
                    dragPoint = new Point(e.getX(), e.getY());
                    redraw();
                }
            }
        });

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                char k = Character.toUpperCase(e.getKeyChar());
                switch (k) {
                    case 'C': clearState(); break;
                    case 'P': mode = Mode.POLYGON; break;
                    case 'F': mode = Mode.SEED_FILL; break;
                    case 'M':
                        seedMode = (seedMode == SeedFill.Mode.BY_BOUNDARY)
                                ? SeedFill.Mode.BY_BACKGROUND
                                : SeedFill.Mode.BY_BOUNDARY;
                        System.out.println("SeedFill mode: " + seedMode);
                        break;
                    case 'R':
                        mode = Mode.RECT_BASE;
                        break;
                    default: break;
                }
                redraw();
            }
        });

        redraw();
    }


    protected void clearState() {
        userPolygon.clear();
        rectangle = null;
        rectA = rectB = null;
        dragPoint = null;
        dragging = false;
        seedSet = false;
        clearAll();
        redraw();
    }

    protected void doSeedFill(int x, int y) {
        new SeedFill(raster, x, y, backgroundColor, boundaryColor, fillPattern, seedMode).fill();
    }
    protected void redraw() {
        raster.clear(backgroundColor);
        polygonRasterizer.drawOutline(userPolygon, boundaryColor);
        if (rectangle != null) polygonRasterizer.drawOutline(rectangle, boundaryColor);
        if (seedSet) {
            doSeedFill(seedX, seedY);
            polygonRasterizer.drawOutline(userPolygon, boundaryColor);
            if (rectangle != null) polygonRasterizer.drawOutline(rectangle, boundaryColor);
        }
        if (mode == Mode.POLYGON && dragging && dragPoint != null && userPolygon.size() >= 1) {
            Point last = userPolygon.get(userPolygon.size() - 1);
            lineDrawer.draw(new Line(last, dragPoint, boundaryColor));
            if (userPolygon.size() >= 2) {
                Point first = userPolygon.get(0);
                lineDrawer.draw(new Line(first, dragPoint, boundaryColor));
            }
        }
        if (mode == Mode.RECT_BASE && dragging && rectA != null && rectB != null) {
            lineRasterizer.rasterizeLine(rectA.ix(), rectA.iy(), rectB.ix(), rectB.iy(), 0xFFFF0000);
        }
        repaint();
    }
}
