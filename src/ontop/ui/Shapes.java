package ontop.ui;

import coach.ui.Pen;

/** The pictures: solid shapes, drawn on a sheet of 100 by 100 around x, y. */
final class Shapes {
    private Shapes() { }
    static int see(int c, double q) { return (int) Math.round((c >>> 24) * Math.max(0, Math.min(1, q))) << 24 | c & 0xffffff; }
    static int mix(int a, int b, double q) {
        q = Math.max(0, Math.min(1, q)); int r = 0;
        for (int s = 0; s < 32; s += 8) r |= (int) Math.round((a >>> s & 255) * (1 - q) + (b >>> s & 255) * q) << s;
        return r;
    }
    /** a box with round corners, turned by this many degrees */
    static double[] block(double cx, double cy, double w, double h, double r, double turn, double ox, double oy, double k) {
        r = Math.min(r, Math.min(w, h) / 2); int n = 7; double[] v = new double[4 * n * 2]; int i = 0; double s = Math.sin(Math.toRadians(turn)), c = Math.cos(Math.toRadians(turn));
        for (int q = 0; q < 4; q++) for (int j = 0; j < n; j++) {
            double a = Math.toRadians(q * 90 + 90.0 * j / (n - 1)), x = (q == 0 || q == 3 ? 1 : -1) * (w / 2 - r) + Math.cos(a) * r, y = (q < 2 ? 1 : -1) * (h / 2 - r) + Math.sin(a) * r;
            v[i++] = ox + (cx + x * c - y * s - 50) * k; v[i++] = oy + (cy + x * s + y * c - 50) * k;
        }
        return v;
    }
    /** a seat from the side with air rising from it. on: how many of the three waves are lit; faint waves when 0 */
    static void seat(Pen p, double x, double y, double size, int c, int faint, int on, double move) {
        double k = size / 100;
        p.shape(block(24.5, 15, 22, 15, 6.5, -12, x, y, k), c, c);
        p.shape(block(32, 52, 21, 54, 9, -12, x, y, k), c, c);
        p.shape(block(58, 82, 56, 20, 9.5, 3, x, y, k), c, c);
        for (int i = 0; i < 3; i++) wave(p, x + (52 + i * 15 - 50) * k, y + (62 - 50) * k, 36 * k, k, i < on ? c : faint, move + i * 0.8);
    }
    private static void wave(Pen p, double x, double y, double tall, double k, int c, double move) {
        int n = 11; double[] v = new double[n * 2];
        for (int j = 0; j < n; j++) { v[j * 2] = x + Math.sin(j * 0.63 + move) * 3.3 * k; v[j * 2 + 1] = y - j * tall / (n - 1); }
        p.path(v, false, 6 * k, c);
    }
    static void wheel(Pen p, double x, double y, double size, int c) {
        double k = size / 100;
        p.arc(x, y, 40 * k, 11 * k, 0, 360, c);
        p.shape(block(50, 50, 30, 23, 10, 0, x, y, k), c, c);
        p.shape(block(24, 48, 30, 9, 4, 0, x, y, k), c, c); p.shape(block(76, 48, 30, 9, 4, 0, x, y, k), c, c); p.shape(block(50, 74, 10, 28, 4, 0, x, y, k), c, c);
    }
    static void power(Pen p, double x, double y, double size, int c) { double k = size / 100; p.arc(x, y + 3 * k, 34 * k, 9.5 * k, -55, 290, c); p.line(x, y - 42 * k, x, y - 6 * k, 9.5 * k, c); }
}
