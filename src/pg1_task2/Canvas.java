package pg1_task2;
import pg1_task2.fill.PaternFill;
import pg1_task2.fill.SolidFill;

import javax.swing.JPanel;
import java.awt.Dimension;
import java.awt.Graphics;


public class Canvas extends JPanel {
    protected final RasterBufferedImage raster;
    protected final LineRasterizer.Bresenham lineRasterizer;
    protected final LineDrawer lineDrawer;
    protected final PolygonRasterizer polygonRasterizer;
    protected final int backgroundColor = 0xFFFFFFFF;
    protected final int boundaryColor = 0xFF000000;
    protected PaternFill fillPattern = new SolidFill(0xFF66CCFF);


    public Canvas(int w, int h) {
        this.raster = new RasterBufferedImage(w, h);
        this.lineRasterizer = new LineRasterizer.Bresenham(raster);
        this.lineDrawer = new LineDrawer(lineRasterizer);
        this.polygonRasterizer = new PolygonRasterizer(lineDrawer);
        setPreferredSize(new Dimension(w, h));
        setFocusable(true);
        clearAll();
    }
    protected void clearAll() {
        raster.clear(backgroundColor);
        repaint();
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.drawImage(raster.getImage(), 0, 0, null);
    }
}
