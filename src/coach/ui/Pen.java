package coach.ui;

/** What the screens are drawn with: Android's canvas in the car, Java2D for looking at them on a desk. */
public interface Pen {
    int LIGHT = 0, REGULAR = 1, BOLD = 2, SLANT = 3, LEFT = 0, CENTER = 1, RIGHT = 2;
    void box(double x, double y, double w, double h, double r, int color);
    void arc(double cx, double cy, double r, double thick, double start, double sweep, int color); // degrees, 0 = right, clockwise, round ends
    void line(double x1, double y1, double x2, double y2, double thick, int color);
    void text(String s, double x, double baseline, double size, int weight, int align, int color);
    double width(String s, double size, int weight);

    // for the themes
    interface Drawing { void on(Pen p); }
    /** a box that goes from one colour at the top to another at the bottom */
    void fade(double x, double y, double w, double h, double r, int top, int bottom);
    /** the edge of a box, from one colour at the top left to another at the bottom right */
    void rim(double x, double y, double w, double h, double r, double thick, int from, int to);
    /** a disc lit from gx, gy: the colours are at these parts of gr */
    void disc(double cx, double cy, double r, double gx, double gy, double gr, float[] at, int[] colors);
    /** a filled shape, x and y in turn */
    void shape(double[] xy, int top, int bottom);
    void path(double[] xy, boolean closed, double thick, int color);
    /** a number made of light, around cx */
    void neon(String s, double cx, double baseline, double size, int top, int bottom, int glow);
    /** a small word on a wall that goes up to the right by this much for each step across */
    void slope(String s, double cx, double baseline, double size, int color, double up);
    /** a word around x, on a line that goes through y at this angle, degrees clockwise */
    void turned(String s, double x, double y, double angle, double size, int weight, int color);
    /** something that stays the same as long as its key does: drawn once and kept as a picture. It draws from 0, 0. see: how much of it shows, 0 to 1 */
    void layer(String key, double see, double x, double y, double w, double h, Drawing d);
}
