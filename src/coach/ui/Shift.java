package coach.ui;

/** The same pen, moved and scaled: for a small picture inside a page. */
final class Shift implements Pen {
    private final Pen p;
    private final double x, y, k;
    Shift(Pen p, double x, double y, double k) { this.p = p; this.x = x; this.y = y; this.k = k; }
    public void box(double a, double b, double w, double h, double r, int c) { p.box(x + a * k, y + b * k, w * k, h * k, r * k, c); }
    public void arc(double a, double b, double r, double t, double s, double e, int c) { p.arc(x + a * k, y + b * k, r * k, t * k, s, e, c); }
    public void line(double a, double b, double c, double d, double t, int col) { p.line(x + a * k, y + b * k, x + c * k, y + d * k, t * k, col); }
    public void text(String s, double a, double b, double z, int w, int l, int c) { p.text(s, x + a * k, y + b * k, z * k, w, l, c); }
    public double width(String s, double z, int w) { return p.width(s, z * k, w) / k; }
    private double[] moved(double[] v) { double[] m = new double[v.length]; for (int i = 0; i < v.length; i++) m[i] = (i % 2 == 0 ? x : y) + v[i] * k; return m; }
    public void fade(double a, double b, double w, double h, double r, int c, int d) { p.fade(x + a * k, y + b * k, w * k, h * k, r * k, c, d); }
    public void rim(double a, double b, double w, double h, double r, double t, int c, int d) { p.rim(x + a * k, y + b * k, w * k, h * k, r * k, t * k, c, d); }
    public void disc(double a, double b, double r, double gx, double gy, double gr, float[] at, int[] c) { p.disc(x + a * k, y + b * k, r * k, x + gx * k, y + gy * k, gr * k, at, c); }
    public void shape(double[] v, int c, int d) { p.shape(moved(v), c, d); }
    public void path(double[] v, boolean closed, double t, int c) { p.path(moved(v), closed, t * k, c); }
    public void neon(String s, double a, double b, double z, int c, int d, int g) { p.neon(s, x + a * k, y + b * k, z * k, c, d, g); }
    public void slope(String s, double a, double b, double z, int c, double up) { p.slope(s, x + a * k, y + b * k, z * k, c, up); }
    public void turned(String s, double a, double b, double angle, double z, int w, int c) { p.turned(s, x + a * k, y + b * k, angle, z * k, w, c); }
    public void layer(String key, double see, double a, double b, double w, double h, final Drawing d) {
        p.layer(key + "/" + Math.round(k * 1000), see, x + a * k, y + b * k, w * k, h * k, new Drawing() { @Override public void on(Pen q) { d.on(new Shift(q, 0, 0, k)); } });
    }
}
