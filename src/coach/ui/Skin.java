package coach.ui;

import java.util.Random;

/**
 * The looks that don't go with the car's own instrument screen: each its own colours, and put together from parts, so the owner can put one
 * together too. Drawn on the same 300 around 0, 0 as Theme's dials, with the same track for the bar.
 */
final class Skin {
    // the parts. What's kept of the owner's own look are these numbers, so new ones go at the end
    static final int SMOOTH = 0, LIGHT = 1, METAL = 2, SUNSET = 3, AURORA = 4, SCREEN = 5;                  // the face
    static final int LINE = 0, SOLID = 1, TEETH = 2, NEON = 3, BARE = 4;                                    // its edge
    static final int LINES = 0, WEDGES = 1, BATONS = 2, DOTS = 3, NO_MARKS = 4;                             // the marks
    static final int FULL = 0, BLOCKS = 1, SLIM = 2;                                                        // the bar
    static final int BLADE = 0, DOT = 1, HAIR = 2, NO_NEEDLE = 3;                                           // what shows the foot
    static final int THIN = 0, THICK = 1, SLANTED = 2;                                                      // the numbers
    static final int PLAIN = 0, GLOW = 1, DUSK = 2, NORTH = 3, STARS = 4;                                   // what's behind it
    static final String[] PARTS = { "Dial", "Edge", "Marks", "Bar", "Needle", "Numbers", "Behind" };
    static final String[][] CAN = { { "Smooth", "Light", "Metal", "Sunset", "Aurora", "Digital" }, { "Line", "Metal", "Teeth", "Neon", "None" }, { "Lines", "Wedges", "Bars", "Dots", "None" },
            { "Full", "Blocks", "Slim" }, { "Blade", "Dot", "Line", "None" }, { "Thin", "Bold", "Slanted" }, { "Plain", "Glow", "Sunset", "Aurora", "Stars" } };

    final int light, second, base;      // its light, a second one beside it, and the dark it lies in
    final int[] part;                   // one of CAN for each of PARTS
    final double glow;
    final int[] flow;                   // gas, electric, recovering, the engine's mark, heat: what they are to start with

    Skin(int light, int second, int base, double glow, int[] part, int[] flow) { this.light = light; this.second = second; this.base = base; this.glow = glow; this.part = part; this.flow = flow; }

    static final Skin[] MADE = {
        // Ember: a night drive in the nineties
        new Skin(0xffffa028, 0xffff6a14, 0xff1c0f05, 0.75, new int[] { SMOOTH, TEETH, WEDGES, FULL, HAIR, THICK, GLOW }, new int[] { 0xffff5a36, 0xffffd98a, 0xffb9e06a, 0xfffff1d6, 0xffff9c78 }),
        // Sunset: pink over a purple sea
        new Skin(0xffff5cb8, 0xffffb347, 0xff1e0b36, 0.9, new int[] { SUNSET, NEON, LINES, FULL, BLADE, SLANTED, DUSK }, new int[] { 0xffff8a3c, 0xffd08bff, 0xffffe45c, 0xffffffff, 0xffff7a9c }),
        // Aurora: lights over a dark forest
        new Skin(0xff3dffb4, 0xffa6ff6e, 0xff05170f, 0.7, new int[] { AURORA, LINE, DOTS, FULL, DOT, THIN, NORTH }, new int[] { 0xffff9a70, 0xff56f5bd, 0xffd4ff63, 0xfff4ffe6, 0xffffc27a }),
        // Gold: a watch
        new Skin(0xffdcb56c, 0xfff6e3b4, 0xff20160d, 0.5, new int[] { LIGHT, SOLID, BATONS, SLIM, HAIR, THIN, GLOW }, new int[] { 0xffff8a5e, 0xff6fcf9f, 0xffd9dd72, 0xffe2a93c, 0xffffb884 }),
        // Mono: nothing but black and white
        new Skin(0xffffffff, 0xff9aa0a8, 0xff000000, 0, new int[] { SMOOTH, BARE, LINES, SLIM, DOT, THIN, PLAIN }, new int[] { 0xff8f959d, 0xffffffff, 0xffc9cdd3, 0xffffffff, 0xffaeb3ba }),
        // Digital: a dashboard of the eighties
        new Skin(0xffd4ff3a, 0xffffa52e, 0xff0c1005, 0.45, new int[] { SCREEN, LINE, NO_MARKS, BLOCKS, NO_NEEDLE, THICK, PLAIN }, new int[] { 0xffff9a2e, 0xffd4ff3a, 0xff8dff8a, 0xffff4f6d, 0xffffd24a }) };

    static final int FIRST = 6, OWN = 12, TWIN = 13, ALL = 15; // as themes: 6 to 11 those above, 12 the owner's, 13 and 14 the light ones as they are on a map without a face
    static final int GOLD = 9;
    private static Skin own = own(new int[] { 43, 53, METAL, NEON, DOTS, FULL, BLADE, THICK, STARS });
    private static int key = 1;
    /** the owner's, from his two colours on the wheel and the parts */
    static void set(int[] made) {
        int k = java.util.Arrays.hashCode(made);
        if (k == key) return;
        key = k;
        own = own(made);
        Theme.dress();
    }
    private static Skin own(int[] v) {
        int light = coach.core.Wheel.screen(v[0]), second = coach.core.Wheel.screen(v[1]);
        int[] part = new int[PARTS.length];
        for (int i = 0; i < part.length; i++) part[i] = Math.max(0, Math.min(CAN[i].length - 1, v[2 + i]));
        return new Skin(light, second, mix(0xff06070a, light, 0.09), 0.75, part, null);
    }
    static Skin of(int t) { return t == OWN ? own : t == TWIN ? MADE[GOLD - FIRST].dark() : t == TWIN + 1 ? own.dark() : MADE[t - FIRST]; }
    /** which picture this is: the owner's changes */
    static String name(int t) { return t == OWN || t == TWIN + 1 ? t + "/" + key : "" + t; }
    private Skin dark() { int[] v = part.clone(); if (v[0] == LIGHT) v[0] = SMOOTH; return new Skin(light, second, base, glow, v, flow); }

    /** what its numbers are written in, and the words beside them */
    int ink() { return bright() ? 0xff2a1c08 : part[0] == SCREEN ? mix(light, 0xffffffff, 0.3) : 0xffffffff; }
    int soft() { return bright() ? 0xff55452c : base == 0xff000000 ? 0xffa3a9b2 : mix(0xffc3c8d0, light, part[0] == SUNSET ? 0.12 : 0.25); }
    boolean bright() { return part[0] == LIGHT; }
    int weight() { return part[5] == THIN ? Pen.LIGHT : part[5] == SLANTED ? Pen.SLANT : Pen.BOLD; }

    static int mix(int a, int b, double much) {
        int c = 0xff000000;
        for (int s = 0; s < 24; s += 8) c |= (int) Math.round((a >> s & 255) * (1 - much) + (b >> s & 255) * much) << s;
        return c;
    }
    private static int a(int c, double a) { return Theme.a(c, a); }

    // ---- the dial

    private static final int R = Theme.R, HUB = Theme.HUB, TRACK = Theme.TRACK;
    private static final int IVORY = 0xfff6efdf, SAND = 0xffcdbd9c;

    void face(Pen p, boolean big) {
        if (!big) p.box(-314, -314, 628, 628, 314, a(mix(base, 0xff000000, 0.4), 0.84));
        else if (glow > 0) p.disc(0, 0, 430, 0, 0, 430, new float[] { 0.62f, 0.74f, 1 }, new int[] { a(light, 0.32 * glow), a(light, 0.1 * glow), a(light, 0) });
        Random r = new Random(5);
        int hubTop = mix(base, light, 0.2), hubLow = mix(base, 0xff000000, 0.45);
        switch (part[0]) {
            case LIGHT:
                p.disc(0, 0, R, -70, -150, 540, new float[] { 0, 0.5f, 1 }, new int[] { 0xfffffcf4, mix(IVORY, light, 0.12), mix(SAND, light, 0.3) });
                p.disc(0, 0, HUB, 0, -90, 370, new float[] { 0, 1 }, new int[] { 0xfffffaf0, mix(IVORY, SAND, 0.75) });
                for (int i = 0; i < 120; i++) { // rays from the middle, as cut into a watch
                    double q = Math.toRadians(3.0 * i), in = 46, out = HUB - 6;
                    p.line(Math.cos(q) * in, Math.sin(q) * in, Math.cos(q) * out, Math.sin(q) * out, 1.2, i % 2 == 0 ? 0x12785a28 : 0x2effffff);
                }
                break;
            case METAL:
                p.disc(0, 0, R, -60, -150, 520, new float[] { 0, 0.45f, 1 }, new int[] { mix(0xff5a6068, light, 0.22), mix(0xff30343b, light, 0.14), mix(0xff121418, light, 0.05) });
                for (int i = 0; i < 150; i++) p.arc(0, 0, HUB + r.nextDouble() * (R - HUB - 4), 0.7 + r.nextDouble(), r.nextInt(360), 60 + r.nextInt(200), r.nextBoolean() ? 0x0effffff : 0x16000000);
                p.disc(0, 0, HUB, 0, -105, 365, new float[] { 0, 1 }, new int[] { mix(0xff3f444c, light, 0.16), mix(0xff101216, light, 0.05) });
                break;
            case SUNSET:
                p.disc(0, 0, R, 0, -160, 520, new float[] { 0, 0.5f, 1 }, new int[] { mix(base, light, 0.34), mix(base, light, 0.12), mix(base, 0xff000000, 0.3) });
                p.fade(-HUB, -HUB, 2 * HUB, 2 * HUB, HUB, mix(base, 0xff000000, 0.25), mix(base, light, 0.5));
                p.disc(0, 74, 150, 0, 74, 150, new float[] { 0, 1 }, new int[] { a(second, 0.42), a(second, 0) }); // where the sun went down
                double sea = 74;
                double half = Math.sqrt(HUB * HUB - sea * sea) - 3;
                p.line(-half, sea, half, sea, 2, a(second, 0.75));
                for (int i = 1; i < 7; i++) { // the sea: lines that come closer
                    double y = sea + 4.2 * i * i, w = HUB * HUB - y * y;
                    if (w > 0) p.line(3 - Math.sqrt(w), y, Math.sqrt(w) - 3, y, 1.4, a(light, 0.14 + 0.05 * i));
                }
                for (int i = -7; i <= 7; i++) { // and lines that run towards you
                    double x0 = i * 24, dx = i * 62, dy = HUB, lo = 0, hi = 1;
                    for (int k = 0; k < 16; k++) { double m = (lo + hi) / 2, x = x0 + dx * m, y = sea + dy * m; if (x * x + y * y < (HUB - 3) * (HUB - 3)) lo = m; else hi = m; }
                    if (lo > 0.02) p.line(x0, sea, x0 + dx * lo, sea + dy * lo, 1.3, a(light, 0.26));
                }
                break;
            case AURORA:
                p.disc(0, 0, R, -50, -150, 520, new float[] { 0, 0.5f, 1 }, new int[] { mix(base, light, 0.24), mix(base, light, 0.09), mix(base, 0xff000000, 0.35) });
                p.disc(0, 0, HUB, 0, -100, 365, new float[] { 0, 1 }, new int[] { mix(base, light, 0.14), mix(base, 0xff000000, 0.5) });
                curtain(p, 0, 2 * HUB - 8, HUB, 0.17);
                break;
            case SCREEN:
                p.box(-R, -R, 2 * R, 2 * R, R, mix(base, 0xff000000, 0.35));
                p.box(-HUB, -HUB, 2 * HUB, 2 * HUB, HUB, mix(base, light, 0.035));
                for (double y = -R + 10; y < R - 8; y += 8) { double w = Math.sqrt(R * R - y * y) - 8; p.line(-w, y, w, y, 1.6, a(light, 0.045)); }
                break;
            default:
                p.disc(0, 0, R, -60, -150, 520, new float[] { 0, 0.55f, 1 }, new int[] { mix(base, light, 0.16), mix(base, light, 0.05), mix(base, 0xff000000, 0.5) });
                p.disc(0, 0, HUB, 0, 150, 380, new float[] { 0, 1 }, new int[] { mix(base, light, base == 0xff000000 ? 0.06 : 0.22), hubLow });
        }
        if (part[0] != SCREEN && part[0] != SMOOTH) { double shine = part[0] == LIGHT ? 0.34 : 0.1; p.disc(0, 0, R, 0, -430, 380, new float[] { 0, 0.4f, 1 }, new int[] { a(0xffffffff, shine), a(0xffffffff, shine), 0x00ffffff }); }
    }

    /** light that hangs down in folds, soft on top and fading out below. in: the circle it stays in, 0 for none */
    private void curtain(Pen p, double mid, double wide, double in, double strong) {
        int n = in > 0 ? 100 : 240;
        double one = wide / n, k = in > 0 ? in : 300;
        for (int band = 0; band < 3; band++) for (int i = 0; i < n; i++) {
            double x = mid - wide / 2 + (i + 0.5) * one, u = i / (double) n * (in > 0 ? 1 : 2.4), s = band * 2.1;
            double top = -0.62 + band * 0.24 + 0.16 * Math.sin(u * 5 + s) + 0.06 * Math.sin(u * 13 + s * 2), len = 0.7 + 0.22 * Math.sin(u * 8 + 1 + s);
            double fold = 0.5 + 0.5 * Math.sin(u * 19 + s * 1.3 + 2 * Math.sin(u * 6)), much = strong * (0.25 + 0.75 * fold * fold) * (band == 1 ? 0.7 : 1);
            double y0 = top * k, peak = y0 + len * k * 0.3, y1 = y0 + len * k;
            int c = band == 1 ? second : light;
            if (in > 0) {
                double edge = Math.sqrt(Math.max(0, (in - 4) * (in - 4) - (x - mid) * (x - mid)));
                double a0 = much, cut = Math.max(y0, -edge), end = Math.min(y1, edge);
                if (cut < peak && end > peak) p.fade(x - one / 2, cut, one + 0.5, peak - cut, 0, a(c, a0 * (cut - y0) / (peak - y0)), a(c, a0));
                double from = Math.max(cut, peak);
                if (end > from + 1) p.fade(x - one / 2, from, one + 0.5, end - from, 0, a(c, a0 * (y1 - from) / (y1 - peak)), a(c, a0 * (y1 - end) / (y1 - peak)));
            } else {
                p.fade(x - one / 2, y0, one + 0.5, peak - y0, 0, a(c, 0), a(c, much));
                p.fade(x - one / 2, peak, one + 0.5, y1 - peak, 0, a(c, much), a(c, 0));
            }
        }
    }

    void frame(Pen p, boolean big) {
        boolean bright = bright();
        int pale = mix(light, 0xffffffff, 0.55), deep = mix(light, 0xff000000, 0.6), mark = bright ? 0xff4a3414 : pale;
        switch (part[1]) {
            case SOLID:
                p.rim(-298, -298, 596, 596, 298, 13, pale, deep);
                p.arc(0, 0, 287, 1.8, 0, 360, a(bright ? deep : pale, 0.75));
                break;
            case TEETH:
                p.arc(0, 0, 294, 11, 0, 360, mix(base, light, 0.16));
                int k = big ? 90 : 40;
                for (int i = 0; i < k; i++) { double q = 2 * Math.PI * i / k, c = Math.cos(q), s = Math.sin(q); p.line(c * 292, s * 292, c * 297, s * 297, big ? 6 : 10, mix(base, light, 0.2 + 0.28 * Math.max(0, -s))); }
                p.arc(0, 0, 286, 2, 0, 360, a(light, 0.8));
                break;
            case NEON:
                Theme.light(p, 299, light, 0.6 * Math.max(0.4, glow), 26);
                p.arc(0, 0, 298, 6, 0, 360, pale);
                Theme.light(p, 286, second, 0.35 * Math.max(0.4, glow), 14);
                p.arc(0, 0, 287, 2.4, 0, 360, second);
                break;
            case BARE: break;
            default:
                if (glow > 0) Theme.light(p, 298, light, 0.4 * glow, 16);
                p.arc(0, 0, 298, 3.4, 0, 360, a(bright ? deep : light, 0.95));
        }
        int n = big ? 50 : 10;
        for (int i = 0; i <= n && part[2] != NO_MARKS; i++) {
            boolean lead = i % (n / 10) == 0;
            double q = Math.toRadians(135 + 270.0 * i / n), cos = Math.cos(q), sin = Math.sin(q);
            if (part[2] == DOTS) { double d = lead ? big ? 5 : 9 : 2.2; p.box(cos * 273 - d, sin * 273 - d, 2 * d, 2 * d, d, a(lead ? mark : light, lead ? 0.95 : 0.6)); }
            else if (part[2] == WEDGES && lead) { double w = big ? 7 : 13; p.shape(new double[] { cos * 282 - sin * w, sin * 282 + cos * w, cos * 282 + sin * w, sin * 282 - cos * w, cos * 258, sin * 258 }, mark, mark); }
            else if (part[2] == BATONS) { if (lead) { p.line(cos * 262, sin * 262, cos * 277, sin * 277, big ? 9 : 15, a(bright ? deep : 0xff000000, 0.7)); p.line(cos * 262, sin * 262, cos * 277, sin * 277, big ? 5 : 9, bright ? mix(light, 0xff6a4a14, 0.35) : light); } else p.box(cos * 270 - 1.8, sin * 270 - 1.8, 3.6, 3.6, 1.8, a(mark, 0.6)); }
            else p.line(cos * (lead ? 262 : 273), sin * (lead ? 262 : 273), cos * 283, sin * 283, lead ? big ? 4 : 10 : 2, a(mark, lead ? 0.95 : 0.5));
        }
        if (part[3] == BLOCKS) blocks(p, 0, 1, big, a(bright ? 0xff3a2c14 : light, bright ? 0.16 : 0.13), 0);
        else p.arc(0, 0, TRACK, part[3] == SLIM ? big ? 13 : 20 : big ? 26 : 34, 135, 270, bright ? 0x33503c18 : mix2(base));
        // the hub
        if (glow > 0) { if (bright) { p.arc(0, 0, HUB + 4, 10, 0, 360, a(deep, 0.16)); } else Theme.light(p, HUB, light, 0.85 * glow, 34); }
        p.arc(0, 0, HUB, big ? 4 : 9, 0, 360, a(bright ? mix(light, 0xff6a4a14, 0.25) : part[1] == BARE ? second : pale, part[1] == BARE ? 0.4 : 0.95));
        if (part[1] == SOLID) p.arc(0, 0, HUB - 9, 1.4, 0, 360, a(bright ? deep : light, 0.5));
    }
    private static int mix2(int base) { return base == 0xff000000 ? 0xff1d1f23 : 0x99000000; }

    /** the bar in blocks: those from one part of it to another, in two colours up to its half */
    private static void blocks(Pen p, double from, double to, boolean big, int c, int first) {
        int n = big ? 45 : 27;
        double one = 270.0 / n, half = Math.toRadians(one * 0.36), in = big ? 225 : 220, out = big ? 251 : 256;
        for (int i = 0; i < n; i++) {
            double at = (i + 0.5) / n;
            if (at < from || at > to) continue;
            double q = Math.toRadians(135 + 270 * at), x0 = Math.cos(q - half), y0 = Math.sin(q - half), x1 = Math.cos(q + half), y1 = Math.sin(q + half);
            int k = first != 0 && at < to / 2 ? first : c;
            p.shape(new double[] { x0 * in, y0 * in, x0 * out, y0 * out, x1 * out, y1 * out, x1 * in, y1 * in }, k, k);
        }
    }

    void hands(Pen p, double go, double foot, double mark, int c, int c2, int markColor, boolean big) {
        boolean bright = bright();
        if (go > 0.01) {
            double sweep = 270 * Math.min(1, go), w = part[3] == SLIM ? big ? 13 : 20 : big ? 19 : 25;
            if (part[3] == BLOCKS) {
                if (glow > 0) p.arc(0, 0, TRACK, (big ? 26 : 36) + 12, 135, sweep, a(c2, 0.12));
                blocks(p, 0, Math.min(1, go), big, c2, c2 != c ? c : 0);
            } else {
                if (glow > 0 || !bright) { p.arc(0, 0, TRACK, w + 26, 135, sweep, a(c2, bright ? 0.08 : 0.13 * Math.max(0.35, glow))); p.arc(0, 0, TRACK, w + 11, 135, sweep, a(c2, bright ? 0.14 : 0.24 * Math.max(0.35, glow))); }
                p.arc(0, 0, TRACK, w, 135, sweep, c2);
                if (c2 != c) p.arc(0, 0, TRACK, w, 135, sweep / 2, c);
                if (big && part[3] == FULL && part[0] != SCREEN) p.arc(0, 0, TRACK + 3.6, 4, 136, Math.max(1, sweep - 2), 0x8cffffff);
            }
        }
        if (!Double.isNaN(mark)) {
            double q = Math.toRadians(135 + 270 * mark), cos = Math.cos(q), sin = Math.sin(q);
            p.line(cos * 224, sin * 224, cos * 266, sin * 266, big ? 10 : 18, bright ? 0x8c3a2808 : 0x99000000);
            p.line(cos * 224, sin * 224, cos * 266, sin * 266, big ? 6.5 : 14, markColor);
        }
        if (Double.isNaN(foot) || part[4] == NO_NEEDLE) return;
        double q = Math.toRadians(135 + 270 * Math.max(0, Math.min(1, foot))), cos = Math.cos(q), sin = Math.sin(q);
        int k = bright ? 0xff2a1c08 : mix(second, 0xffffffff, 0.45);
        if (part[4] == DOT) {
            double d = big ? 9 : 15;
            p.box(cos * 273 - d - 3, sin * 273 - d - 3, 2 * d + 6, 2 * d + 6, d + 3, bright ? 0x66ffffff : 0xb0000000);
            p.box(cos * 273 - d, sin * 273 - d, 2 * d, 2 * d, d, k);
        } else if (part[4] == HAIR) {
            p.line(cos * 213, sin * 213, cos * 284, sin * 284, big ? 9 : 16, bright ? 0x59ffffff : 0x8c000000);
            p.line(cos * 213, sin * 213, cos * 284, sin * 284, big ? 4.5 : 10, bright ? k : second);
        } else {
            double half = big ? 9 : 15;
            double[] v = { cos * 292, sin * 292, cos * 212 - sin * half, sin * 212 + cos * half, cos * 212 + sin * half, sin * 212 - cos * half }, shade = v.clone();
            for (int i = 0; i < 6; i++) shade[i] += i % 2 == 0 ? 2 : 4;
            p.shape(shade, 0x66000000, 0x66000000);
            if (!bright) p.path(v, true, 10, a(second, 0.18));
            p.shape(v, k, k);
        }
    }

    // ---- what's behind it

    /** live: the page with the dial, at cx; else a page full of cards, where it stays calm */
    void back(Pen p, double w, double h, double cx, boolean live) {
        int top = mix(base, light, base == 0xff000000 ? 0 : 0.06), low = mix(base, 0xff000000, 0.72);
        if (!live) {
            p.fade(0, 0, w, h, 0, top, low);
            if (glow > 0) p.disc(cx, h / 2 + 20, 900, cx, h / 2 + 20, 900, new float[] { 0, 1 }, new int[] { a(light, 0.1 * glow), a(light, 0) });
            return;
        }
        Random r = new Random(11);
        switch (part[6]) {
            case DUSK:
                double sea = h * 0.6;
                p.fade(0, 0, w, sea + 1, 0, mix(base, 0xff000000, 0.45), mix(base, light, 0.42));
                p.disc(cx, sea, 720, cx, sea, 720, new float[] { 0, 0.4f, 1 }, new int[] { a(second, 0.5), a(light, 0.24), a(light, 0) });
                p.fade(0, sea, w, h - sea, 0, mix(base, light, 0.1), mix(base, 0xff000000, 0.6));
                p.line(0, sea, w, sea, 2, a(second, 0.6));
                for (int i = 1; i < 9; i++) { double y = sea + (h - sea) * i * i / 66.0; if (y < h) p.line(0, y, w, y, 1.5, a(light, 0.1 + 0.035 * i)); }
                for (int i = -26; i <= 26; i++) p.line(cx + i * 46, sea, cx + i * 178, h, 1.4, a(light, 0.2));
                break;
            case NORTH:
                p.fade(0, 0, w, h, 0, mix(base, light, 0.07), mix(base, 0xff000000, 0.6));
                stars(p, r, w, h, 90, 0xffe8fff4);
                curtain(new Shift(p, 0, h * 0.42, h / 630), w / 2 * 630 / h, w * 630 / h, 0, 0.24);
                break;
            case STARS:
                p.fade(0, 0, w, h, 0, top, low);
                p.disc(cx, h * 0.45, 820, cx, h * 0.45, 820, new float[] { 0, 1 }, new int[] { a(light, 0.22), a(light, 0) });
                p.disc(w * 0.8, h * 0.9, 700, w * 0.8, h * 0.9, 700, new float[] { 0, 1 }, new int[] { a(second, 0.14), a(second, 0) });
                stars(p, r, w, h, 220, mix(light, 0xffffffff, 0.75));
                break;
            case GLOW:
                p.fade(0, 0, w, h, 0, top, low);
                p.disc(cx, h / 2 + 20, 900, cx, h / 2 + 20, 900, new float[] { 0, 1 }, new int[] { a(light, 0.2), a(light, 0) });
                break;
            default:
                p.fade(0, 0, w, h, 0, mix(base, 0xff000000, 0.3), low);
        }
    }
    private static void stars(Pen p, Random r, double w, double h, int n, int c) {
        for (int i = 0; i < n; i++) { double d = 0.7 + r.nextDouble() * r.nextDouble() * 1.9, x = r.nextDouble() * w, y = r.nextDouble() * h; p.box(x - d, y - d, 2 * d, 2 * d, d, a(c, 0.25 + 0.6 * r.nextDouble())); }
    }

    /** a plate for the small styles that aren't round dials */
    void plate(Pen p, double w, double h, double r) {
        boolean bright = bright();
        int pale = mix(light, 0xffffffff, 0.45), deep = mix(light, 0xff000000, 0.55);
        if (bright) p.fade(0, 0, w, h, r, 0xfffffbf2, mix(SAND, light, 0.25));
        else if (part[0] == SUNSET) p.fade(0, 0, w, h, r, mix(base, 0xff000000, 0.2), mix(base, light, 0.45));
        else if (part[0] == METAL) p.fade(0, 0, w, h, r, mix(0xff4d535b, light, 0.18), mix(0xff131519, light, 0.05));
        else p.fade(0, 0, w, h, r, mix(base, light, base == 0xff000000 ? 0.04 : 0.17), mix(base, 0xff000000, 0.45));
        if (part[0] == SCREEN) for (double y = 6; y < h - 5; y += 5) { double in = y < r ? r - Math.sqrt(r * r - (r - y) * (r - y)) : h - y < r ? r - Math.sqrt(r * r - (r - h + y) * (r - h + y)) : 0; p.line(in + 4, y, w - in - 4, y, 1, a(light, 0.05)); }
        if (part[1] == SOLID) p.rim(2.4, 2.4, w - 4.8, h - 4.8, r - 2.4, 4.4, pale, deep);
        else if (part[1] == NEON) { p.rim(3.4, 3.4, w - 6.8, h - 6.8, r - 3.4, 7, a(light, 0.45), a(light, 0.35)); p.rim(2, 2, w - 4, h - 4, r - 2, 2.6, pale, second); }
        else if (part[1] == BARE) p.rim(1.2, 1.2, w - 2.4, h - 2.4, r - 1.2, 1.4, a(second, 0.5), a(second, 0.3));
        else p.rim(1.8, 1.8, w - 3.6, h - 3.6, r - 1.8, 2.6, bright ? deep : light, a(bright ? deep : light, 0.55));
    }
}
