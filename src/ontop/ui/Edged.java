package ontop.ui;

import coach.ui.Pen;

/** The same pen, but light words get a dark edge: for a panel that lets the map through. */
final class Edged implements Pen {
    private final Pen p;
    Edged(Pen p) { this.p = p; }
    public void text(String s, double x, double y, double z, int w, int l, int c) {
        int r = c >> 16 & 255, g = c >> 8 & 255, b = c & 255, high = Math.max(r, Math.max(g, b)), low = Math.min(r, Math.min(g, b));
        if (high > 80) {
            double o = Math.max(1.9, z * 0.11);
            for (int k = 0; k < 8; k++) p.text(s, x + Math.cos(k * Math.PI / 4) * o, y + Math.sin(k * Math.PI / 4) * o, z, w, l, Shapes.see(0xc0000000, (c >>> 24) / 255.0));
            if (high - low < 40) c = c & 0xff000000 | Shapes.mix(c | 0xff000000, 0xffffffff, high < 130 ? 0.5 : 0.9) & 0xffffff; // greys would sink into the map
        }
        p.text(s, x, y, z, w, l, c);
    }
    public void box(double x, double y, double w, double h, double r, int c) { p.box(x, y, w, h, r, c); }
    public void arc(double x, double y, double r, double t, double s, double e, int c) { p.arc(x, y, r, t, s, e, c); }
    public void line(double a, double b, double c, double d, double t, int col) { p.line(a, b, c, d, t, col); }
    public double width(String s, double z, int w) { return p.width(s, z, w); }
    public void fade(double x, double y, double w, double h, double r, int c, int d) { p.fade(x, y, w, h, r, c, d); }
    public void rim(double x, double y, double w, double h, double r, double t, int c, int d) { p.rim(x, y, w, h, r, t, c, d); }
    public void disc(double x, double y, double r, double gx, double gy, double gr, float[] at, int[] c) { p.disc(x, y, r, gx, gy, gr, at, c); }
    public void shape(double[] v, int c, int d) { p.shape(v, c, d); }
    public void path(double[] v, boolean closed, double t, int c) { p.path(v, closed, t, c); }
    public void neon(String s, double x, double y, double z, int c, int d, int g) { p.neon(s, x, y, z, c, d, g); }
    public void slope(String s, double x, double y, double z, int c, double up) { p.slope(s, x, y, z, c, up); }
    public void turned(String s, double x, double y, double a, double z, int w, int c) { p.turned(s, x, y, a, z, w, c); }
    public void layer(String k, double see, double x, double y, double w, double h, Drawing d) { p.layer(k, see, x, y, w, h, d); }
}
