package pg1_task2;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class RasterBufferedImage implements Raster {
    private final BufferedImage img;
    public RasterBufferedImage(int w, int h) {
        img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        clear(0xFFFFFFFF);
    }

    public BufferedImage getImage() { return img; }
    @Override public int getWidth()  { return img.getWidth(); }
    @Override public int getHeight() { return img.getHeight(); }
    @Override
    public void setPixel(int x, int y, int argb) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return;
        img.setRGB(x, y, argb);
    }



    @Override
    public int getPixel(int x, int y) {
        if (x < 0 || y < 0 || x >= getWidth() || y >= getHeight()) return 0;
        return img.getRGB(x, y);
    }



    @Override
    public void clear(int argb) {
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(argb, true));
        g.fillRect(0, 0, getWidth(), getHeight());
        g.dispose();
    }
}
