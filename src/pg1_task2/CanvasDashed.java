package pg1_task2;
import java.awt.event.*;

public class CanvasDashed extends Canvas {
    private Point start = null;
    private Point current = null;
    private boolean dragging = false;
    public CanvasDashed(int w, int h) {
        super(w, h);
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                start = new Point(e.getX(), e.getY());
                current = start;
                dragging = true;
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (!dragging) return;
                dragging = false;
                Point end = new Point(e.getX(), e.getY());
                lineDrawer.draw(new DashedLine(start, end, 0xFF000000, 2, 3));
                start = null;
                current = null;
                repaint();
            }
        });
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseDragged(MouseEvent e) {
                if (!dragging) return;
                current = new Point(e.getX(), e.getY());
                redrawPreview();
            }
        });
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (Character.toUpperCase(e.getKeyChar()) == 'C') clearAll();
            }
        });
    }


    private void redrawPreview() {
        raster.clear(backgroundColor);
        if (start != null && current != null) {
            lineRasterizer.rasterizeDashedLine(start.ix(), start.iy(), current.ix(), current.iy(), 0xFFFF0000, 2, 3);
        }
        repaint();
    }
}
