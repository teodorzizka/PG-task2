package pg1_task2;

public interface Raster {
    int getWidth();
    int getHeight();
    void setPixel(int x, int y, int argb);
    int getPixel(int x, int y);
    void clear(int argb);
}
