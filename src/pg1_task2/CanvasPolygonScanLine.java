package pg1_task2;
import pg1_task2.fill.ScanLine;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;


public class CanvasPolygonScanLine extends CanvasPolygon {

    private final Polygon clipPolygon = new Polygon();
    private Polygon clipped = null;
    private boolean scanLineFilled = false;
    private boolean showClipPolygon = false;
    public CanvasPolygonScanLine(int w, int h) {
        super(w, h);
        buildFixedClipPolygon(w, h);
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                char k = Character.toUpperCase(e.getKeyChar());
                if (k == 'O') {
                    clipped = Polygon.clipConvex(userPolygon, clipPolygon);
                    scanLineFilled = false;
                    showClipPolygon = true;
                    redraw();
                } else if (k == 'S') {
                    if (clipped != null) scanLineFilled = true;
                    redraw();
                } else if (k == 'K') {
                    showClipPolygon = !showClipPolygon;
                    redraw();
                }
            }
        });
        redraw();
    }



    private void buildFixedClipPolygon(int w, int h) {
        clipPolygon.clear();
        clipPolygon.add(new Point(w * 0.20, h * 0.20));
        clipPolygon.add(new Point(w * 0.80, h * 0.15));
        clipPolygon.add(new Point(w * 0.88, h * 0.50));
        clipPolygon.add(new Point(w * 0.70, h * 0.88));
        clipPolygon.add(new Point(w * 0.25, h * 0.82));
    }

    @Override
    protected void clearState() {
        clipped = null;
        scanLineFilled = false;
        showClipPolygon = false;
        super.clearState();
    }

    @Override
    protected void redraw() {
        raster.clear(backgroundColor);
        polygonRasterizer.drawOutline(userPolygon, boundaryColor);
        if (rectangle != null) polygonRasterizer.drawOutline(rectangle, boundaryColor);
        if (seedSet) {
            doSeedFill(seedX, seedY);
            polygonRasterizer.drawOutline(userPolygon, boundaryColor);
            if (rectangle != null) polygonRasterizer.drawOutline(rectangle, boundaryColor);
        }
        if (showClipPolygon) {
            polygonRasterizer.drawOutline(clipPolygon, 0xFFFF8800);
        }
        if (clipped != null) {
            if (scanLineFilled) new ScanLine(raster, clipped, fillPattern).fill();
            polygonRasterizer.drawOutline(clipped, 0xFFAA00AA);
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
