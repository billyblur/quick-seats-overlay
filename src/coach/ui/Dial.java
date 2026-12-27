package coach.ui;

/** Hybrid Coach's own dials and cards, for other apps by the same maker. */
public final class Dial {
    private Dial() { }
    public static final int[] THEMES = { Theme.ECO, Theme.SPORT, Theme.SMART, 7, 8, 9, 6, 11, 10 };
    public static final String[] NAMES = { "Eco", "Sport", "Smart", "Sunset", "Aurora", "Gold", "Ember", "Digital", "Mono" };
    /** the dial, this big, around x, y */
    public static void face(Pen p, final int t, double see, double x, double y, double size) {
        final double k = size / 628, h = size / 2;
        p.layer("coach dial " + t + " " + Math.round(size), see, x - h, y - h, size, size, new Pen.Drawing() { @Override public void on(Pen q) { Theme.dial(new Shift(q, h, h, k), t, false); } });
    }
    public static void card(Pen p, final int t, double see, double x, double y, final double w, final double h, final double r) {
        p.layer("coach card " + t + " " + Math.round(w) + " " + Math.round(h), see, x, y, w, h, new Pen.Drawing() { @Override public void on(Pen q) { q.box(0, 0, w, h, r, 0xff000000 | Theme.PLATE[t]); Theme.card(q, t, 0, 0, w, h, r); q.rim(1.5, 1.5, w - 3, h - 3, r - 1.5, 2, Theme.a(Theme.ACCENT[t], 0.75), Theme.a(Theme.ACCENT[t], 0.2)); } });
    }
    /** the same pen for a smaller picture at x, y */
    public static Pen small(Pen p, double x, double y, double k) { return new Shift(p, x, y, k); }
    public static int ink(int t) { return Theme.ink(t); }
    public static int plate(int t) { return 0xff000000 | Theme.PLATE[t]; }
    public static int accent(int t) { return Theme.ACCENT[t]; }
    public static boolean bright(int t) { return Theme.bright(t); }
    /** where the level runs, as a part of the size */
    public static final double TRACK = 238.0 / 628;
}
