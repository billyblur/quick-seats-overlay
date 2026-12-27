package coach.ui;

import java.util.Random;

/** The dials and the cube: looks that go with the car's own instrument screen. Everything here was drawn for Hybrid Coach. */
final class Theme {
    static final int ORIGINAL = 0, SMART = 1, SPORT = 2, ECO = 3, CUBE = 4, SMART_DARK = 5; // the last is Smart after dark, not one of its own
    static final String[] NAMES = { "Original", "Smart", "Sport", "Eco", "Cube", "", "Ember", "Sunset", "Aurora", "Gold", "Mono", "Digital", "My own" };
    /** as they stand on the page with the themes */
    static final int[] ORDER = { 0, 1, 2, 3, 4, 6, 7, 8, 9, 10, 11, 12 };
    static boolean skin(int t) { return t >= Skin.FIRST; }
    static int valid(int t) { return t >= 0 && t <= Skin.OWN && t != SMART_DARK ? t : 0; }
    /** a face so light that what's written on it has to be dark */
    static boolean bright(int t) { return t == SMART || skin(t) && Skin.of(t).bright(); }
    /** how the big numbers are written */
    static int weight(int t) { return t == SPORT ? Pen.SLANT : t == ECO ? Pen.LIGHT : skin(t) ? Skin.of(t).weight() : Pen.BOLD; }
    /** the same for small ones, where thin would be too thin */
    static int stout(int t) { return weight(t) == Pen.SLANT ? Pen.SLANT : Pen.BOLD; }
    /** the picture of this theme, for the ones that are kept */
    static String name(int t) { return skin(t) ? Skin.name(t) : "" + t; }
    // by theme; the first is never used
    static final int[] ACCENT = room(new int[] { 0, 0xffa9d4ff, 0xffff2f2a, 0xff27a4ff, 0xff4f7dff, 0xff9fd0ff }), EDGE = room(new int[] { 0, 0xfff4faff, 0xffeaf1f3, 0xfff0faff, 0xff2a6bff, 0xfff4faff });
    static final int[] SOFT = room(new int[] { 0xff98a4b5, 0xff3a4149, 0xffc3ced3, 0xffa3bddb, 0xffa3b4e8, 0xffb9c6d3 });
    private static final int[] TOP = room(new int[] { 0, 0xff20242b, 0xff14151c, 0xff11203a, 0xff081120, 0xff171a20 }), LOW = room(new int[] { 0, 0xff050608, 0xff050508, 0xff060912, 0xff020409, 0xff040506 });
    private static final int[] CARD_TOP = room(new int[] { 0, 0xff272c34, 0xff20222a, 0xff172844, 0xff141d47, 0xff1f242b }), CARD_LOW = room(new int[] { 0, 0xff13161a, 0xff0f1015, 0xff0a1324, 0xff0a0f28, 0xff0f1216 });
    static final int[] PLATE = room(new int[] { 0x0a0d12, 0x1a1d22, 0x121318, 0x0b1730, 0x0b1030, 0x14171c });
    static final int R = 300, HUB = 206, TRACK = 238;
    private static int[] room(int[] v) { return java.util.Arrays.copyOf(v, Skin.ALL); }
    static { dress(); }
    /** what the skins give to the pages: called again when the owner's own changes */
    static void dress() {
        for (int t = Skin.FIRST; t < Skin.ALL; t++) {
            Skin s = Skin.of(t);
            boolean black = s.base == 0xff000000;
            ACCENT[t] = s.light; EDGE[t] = Skin.mix(s.light, 0xffffffff, 0.6);
            SOFT[t] = s.soft();
            TOP[t] = Skin.mix(s.base, s.light, 0.06); LOW[t] = Skin.mix(s.base, 0xff000000, 0.7);
            CARD_TOP[t] = black ? 0xff131416 : Skin.mix(Skin.mix(s.base, 0xffffffff, 0.05), s.light, 0.085); CARD_LOW[t] = black ? 0xff08090a : Skin.mix(s.base, 0xff000000, 0.35);
            PLATE[t] = Skin.mix(s.base, s.light, 0.05) & 0xffffff;
        }
    }
    /** what's picked: on its own colour or, where that's too dark to read on, a lighter one */
    static int button(int t) { return Skin.mix(ACCENT[t], 0xffffffff, 0.08); }

    /** what numbers inside a dial are written in: Smart's middle is silver */
    static int ink(int t) { return t == SMART ? 0xff12161b : skin(t) ? Skin.of(t).ink() : 0xffffffff; }
    /** a colour of the owner, dark enough to read on silver */
    static int onDial(int t, int c) { return !bright(t) ? c : 0xff000000 | (int) ((c >> 16 & 255) * 0.56) << 16 | (int) ((c >> 8 & 255) * 0.56) << 8 | (int) ((c & 255) * 0.56); }

    /** a colour let through, 0 to 1 */
    static int a(int c, double a) { return (c & 0xffffff) | (int) Math.round(255 * Math.max(0, Math.min(1, a))) << 24; }

    /** under Live, where a skin shows more */
    static void scene(Pen p, int t, double w, double h, double cx) { if (skin(t)) Skin.of(t).back(p, w, h, cx, true); else back(p, t, w, h, cx); }
    static void back(Pen p, int t, double w, double h, double cx) {
        if (skin(t)) { Skin.of(t).back(p, w, h, cx, false); return; }
        p.fade(0, 0, w, h, 0, TOP[t], LOW[t]);
        p.disc(cx, h / 2 + 20, 900, cx, h / 2 + 20, 900, new float[] { 0, 1 }, new int[] { a(ACCENT[t], 0.11), a(ACCENT[t], 0) });
    }

    static void card(Pen p, int t, double x, double y, double w, double h, double r) {
        p.fade(x, y, w, h, r, CARD_TOP[t], CARD_LOW[t]);
        p.rim(x, y, w, h, r, 1.6, a(ACCENT[t], 0.55), a(ACCENT[t], 0.06));
    }

    /** a card's colour half way down */
    static int middle(int t) { int a = CARD_TOP[t], b = CARD_LOW[t]; return 0xff000000 | ((a >> 16 & 255) + (b >> 16 & 255)) / 2 << 16 | ((a >> 8 & 255) + (b >> 8 & 255)) / 2 << 8 | ((a & 255) + (b & 255)) / 2; }

    /** light on both sides of a circle */
    static void light(Pen p, double r, int c, double strong, double reach) {
        double all = r + reach;
        float in = (float) ((r - reach) / all), mid = (float) (r / all);
        p.disc(0, 0, all, 0, 0, all, new float[] { in, in + (mid - in) * 0.6f, mid, mid + (1 - mid) * 0.4f, 1 }, new int[] { a(c, 0), a(c, strong * 0.28), a(c, strong), a(c, strong * 0.28), a(c, 0) });
    }

    /** the same, only outside the circle */
    private static void halo(Pen p, double r, int c, double strong, double reach) {
        double all = r + reach;
        float mid = (float) (r / all);
        p.disc(0, 0, all, 0, 0, all, new float[] { mid - 0.006f, mid, mid + (1 - mid) * 0.4f, 1 }, new int[] { a(c, 0), a(c, strong), a(c, strong * 0.28), a(c, 0) });
    }

    /** the parts of a dial that never move, 300 around 0, 0. Small ones get fewer marks and keep their light inside 333 */
    static void dial(Pen p, int t, boolean big) { face(p, t, big); frame(p, t, big); }

    /** what a dial is made of */
    static void face(Pen p, int t, boolean big) {
        if (skin(t)) { Skin.of(t).face(p, big); return; }
        int c = ACCENT[t];
        boolean smart = t == SMART || t == SMART_DARK;
        if (big) p.disc(0, 0, 430, 0, 0, 430, new float[] { 0.62f, 0.74f, 1 }, new int[] { a(c, t == SPORT || t == SMART_DARK ? 0.2 : smart ? 0.24 : 0.34), a(c, t == SPORT ? 0.06 : 0.1), a(c, 0) });
        else p.box(-314, -314, 628, 628, 314, 0xd005070a);
        if (smart) {
            p.disc(0, 0, R, -60, -150, 520, new float[] { 0, 0.45f, 1 }, t == SMART ? new int[] { 0xffffffff, 0xffdcdee4, 0xff9296a4 } : new int[] { 0xff59616b, 0xff30363d, 0xff13161a });
            Random r = new Random(3); // brushed metal
            for (int i = 0; i < 150; i++) p.arc(0, 0, HUB + r.nextDouble() * (R - HUB - 4), 0.7 + r.nextDouble(), r.nextInt(360), 60 + r.nextInt(200), r.nextBoolean() ? 0x0cffffff : t == SMART ? 0x0c3c465a : 0x14000000);
        } else if (t == SPORT) {
            p.box(-R, -R, 2 * R, 2 * R, R, 0xff1e2326);
            double s = Math.sqrt(0.5);
            for (int i = 0; i < 56; i++) { // carbon: threads across threads
                double d = -R + 6 + i * 10.6, half = Math.sqrt(Math.max(0, (R - 12) * (R - 12) - d * d));
                for (double e = -half + (i % 2) * 5; e < half; e += 10) {
                    if (d * d + e * e < (HUB - 8) * (HUB - 8)) continue;
                    double x = (d + e) * s, y = (e - d) * s;
                    p.line(x, y, x + 4 * s, y + 4 * s, 5.2, 0xff4c585e);
                    p.line(x, y, x + 3 * s, y + 3 * s, 2.2, 0xff6d7b82);
                }
            }
            p.disc(0, 0, R, 40, -210, 560, new float[] { 0, 0.5f, 1 }, new int[] { 0x3dd8ecf2, 0x0a000000, 0xa6000000 });
        } else {
            p.disc(0, 0, R, -60, -140, 520, new float[] { 0, 0.55f, 1 }, new int[] { 0xff3c74ad, 0xff1f416b, 0xff0f1c36 });
        }
        int[] hub = t == SMART ? new int[] { 0xffdadcdf, 0xff8d9196 } : t == SMART_DARK ? new int[] { 0xff434a53, 0xff121519 } : t == SPORT ? new int[] { 0xff4a5258, 0xff1b1e22 } : new int[] { 0xff1d3159, 0xff08182c };
        p.disc(0, 0, HUB, 0, -105, 365, new float[] { 0, 1 }, hub);
        if (t == SPORT) { p.arc(0, 0, HUB - 12, 1.5, 0, 360, 0x40000000); p.arc(0, 0, HUB - 50, 1.5, 0, 360, 0x24000000); }
        double shine = t == SMART ? 0.3 : 0.16;
        p.disc(0, 0, R, 0, -430, 380, new float[] { 0, 0.4f, 1 }, new int[] { a(0xffffffff, shine), a(0xffffffff, shine), 0x00ffffff });
    }

    /** its edges, marks and light: these alone make a dial you can see through */
    static void frame(Pen p, int t, boolean big) {
        if (skin(t)) { Skin.of(t).frame(p, big); return; }
        int c = ACCENT[t];
        if (t == SPORT) { light(p, 301, 0xffff1d1d, big ? 0.55 : 0.7, 26); p.rim(-297, -297, 594, 594, 297, 9, 0xffff4a48, 0xffb01018); p.arc(0, 0, 297, 1.8, 190, 100, 0xb0ffc9c4); p.arc(0, 0, 289, 1.8, 0, 360, 0xccdfe8ea); }
        else if (t == ECO) { light(p, 304, 0xff1f8dff, 0.8, 20); p.rim(-299, -299, 598, 598, 299, 6, 0xffffffff, 0xff9fc3e6); }
        else { p.rim(-298, -298, 596, 596, 298, 9, 0xffa9adb3, t == SMART ? 0xff3f434a : 0xff2c3036); p.arc(0, 0, 291, 1.8, 0, 360, t == SMART ? 0xe6ffffff : 0xb3ffffff); }
        int n = big ? 50 : 10;
        for (int i = 0; i <= n; i++) {
            boolean lead = i % (n / 10) == 0, hot = i > n * 0.82 && t == SPORT;
            double q = Math.toRadians(135 + 270.0 * i / n), in = lead ? 262 : 274, cos = Math.cos(q), sin = Math.sin(q);
            int k = t == SMART ? 0xff23282e : hot ? 0xffff3a34 : t == SPORT ? 0xffe4eef0 : 0xffe6f3ff;
            p.line(cos * in, sin * in, cos * 287, sin * 287, lead ? big ? 5 : 11 : 2.2, a(k, lead ? 0.95 : 0.6));
        }
        p.arc(0, 0, TRACK, big ? 26 : 34, 135, 270, t == SMART ? 0x42404858 : t == SPORT ? 0xa6000000 : 0x8c000000);
        if (t == SMART) { halo(p, HUB, 0xff5fb4ff, 0.85, 44); halo(p, HUB, 0xffffffff, 1, 22); }
        if (t == SMART_DARK) { halo(p, HUB, 0xff4fa8ff, 0.8, 44); halo(p, HUB, 0xffd8ecff, 0.8, 16); }
        if (t == SPORT) { halo(p, HUB, 0xffff2413, 1, 43); halo(p, HUB, 0xffffa08c, 0.9, 12); }
        if (t == ECO) { light(p, HUB, c, 0.95, 40); light(p, HUB + 3, 0xff8fd8ff, 0.5, 14); }
        p.arc(0, 0, HUB, big ? t == SPORT ? 5 : 4 : 9, 0, 360, a(EDGE[t], 0.95));
    }

    /** a plate of what the theme's dial is made of, for the small styles that aren't round dials */
    static void plate(Pen p, int t, double w, double h, double r) {
        r = Math.min(r, Math.min(w, h) / 2);
        if (skin(t)) { Skin.of(t).plate(p, w, h, r); return; }
        if (t == SPORT) {
            p.box(0, 0, w, h, r, 0xff1b2023);
            double s = Math.sqrt(0.5), all = (w + h) * s, step = 4.9;
            int n = (int) (all / step) + 2;
            for (int i = 0; i < n; i++) { // carbon: threads across threads
                double d = i * step - h * s;
                for (double e = (i % 2) * 2.4; e < all; e += 4.8) {
                    double x = (e + d) * s, y = (e - d) * s;
                    if (!inside(x, y, w, h, r) || !inside(x + 1.6, y + 1.6, w, h, r)) continue;
                    p.line(x, y, x + 1.5, y + 1.5, 2.4, 0xff485359);
                    p.line(x, y, x + 1, y + 1, 1, 0xff69767d);
                }
            }
            p.fade(0, 0, w, h, r, 0x33dcecf2, 0x99000000);
            p.rim(3, 3, w - 6, h - 6, r - 3, 5, 0xffff4a48, 0xffb01018);
            p.rim(6.2, 6.2, w - 12.4, h - 12.4, r - 6.2, 1, 0xb3dfe8ea, 0x66dfe8ea);
        } else if (t == SMART || t == SMART_DARK) {
            boolean dark = t == SMART_DARK;
            p.fade(0, 0, w, h, r, dark ? 0xff4b525b : 0xfff6f7f8, dark ? 0xff15181c : 0xffa9acb8);
            Random k = new Random(3); // brushed along its length
            boolean wide = w >= h;
            for (int i = 0; i < 70; i++) {
                double at = 4 + k.nextDouble() * ((wide ? h : w) - 8), in = at < r ? r - Math.sqrt(Math.max(0, 2 * r * at - at * at)) : (wide ? h : w) - at < r ? r - Math.sqrt(Math.max(0, 2 * r * ((wide ? h : w) - at) - ((wide ? h : w) - at) * ((wide ? h : w) - at))) : 0;
                double from = in + 4, to = (wide ? w : h) - in - 4, x0 = from + k.nextDouble() * (to - from) * 0.6, x1 = Math.min(to, x0 + (to - from) * (0.2 + 0.5 * k.nextDouble()));
                int c = k.nextBoolean() ? dark ? 0x10ffffff : 0x33ffffff : dark ? 0x22000000 : 0x12303848;
                if (wide) p.line(x0, at, x1, at, 0.9, c); else p.line(at, x0, at, x1, 0.9, c);
            }
            p.rim(2, 2, w - 4, h - 4, r - 2, 4, 0xffa9adb3, dark ? 0xff2c3036 : 0xff4b5057);
            p.rim(4.8, 4.8, w - 9.6, h - 9.6, r - 4.8, 1.2, dark ? 0xb39fd0ff : 0xffffffff, dark ? 0x409fd0ff : 0xb3ffffff);
        } else if (t == ECO) {
            p.fade(0, 0, w, h, r, 0xff30619a, 0xff0d1931);
            p.rim(3, 3, w - 6, h - 6, r - 3, 6, 0x991f8dff, 0x801f8dff);
            p.rim(2.2, 2.2, w - 4.4, h - 4.4, r - 2.2, 2.4, 0xffffffff, 0xff7db4ec);
        } else {
            p.fade(0, 0, w, h, r, 0xff16309c, 0xff080b1c);
            for (double y = h * 0.45, step = 5; y < h - 4; y += step, step *= 1.12) for (double x = 4; x < w - 4; x += 6.5) { // the lights on the ground
                double up = Math.sin(x * 0.075 + y * 0.11) * 2.2;
                if (inside(x - 2, y + up - 2, w, h, r - 2) && inside(x + 2, y + up + 2, w, h, r - 2)) p.box(x - 0.9, y + up - 0.9, 1.8, 1.8, 0.9, a(0xff4aa8ff, 0.2 + 0.4 * (y - h * 0.45) / (h * 0.55)));
            }
            p.rim(3, 3, w - 6, h - 6, r - 3, 6, 0x801c3cff, 0x661c3cff);
            p.rim(1.8, 1.8, w - 3.6, h - 3.6, r - 1.8, 2, WIRE, a(WIRE, 0.6));
        }
    }
    private static boolean inside(double x, double y, double w, double h, double r) {
        if (x < 1 || y < 1 || x > w - 1 || y > h - 1) return false;
        double cx = Math.max(r, Math.min(w - r, x)), cy = Math.max(r, Math.min(h - r, y));
        return (x - cx) * (x - cx) + (y - cy) * (y - cy) <= (r - 1) * (r - 1);
    }

    /** the parts that do: how hard it works, the engine's mark (NaN for none), and the foot (NaN for none) */
    /** where nothing is asked of the car on the power band; less is charging, more is the gas pedal */
    static final int ZERO = 205;
    /**
     * Charge, eco and power in one band on the track. edge: where eco ends, the engine usually starts there. at: the needle; both are angles.
     * wide: of the band; own: the three colours; lit: what moves the car right now, push: the same past the edge, where the engine is; words: with their names
     */
    static void band(Pen p, int t, double at, double edge, double wide, int[] own, int lit, int push, boolean words) {
        double cap = Math.toDegrees(wide / 2 / TRACK), pad = cap + 0.7;
        double[] ends = { 135, ZERO, edge, 405 };
        String[] name = { "CHARGE", "ECO", "POWER" };
        boolean light = bright(t);
        for (int i = 0; i < 3; i++) {
            double from = ends[i] + (i == 0 ? 0 : pad), to = ends[i + 1] - (i == 2 ? 0 : pad);
            if (to - from < 1) continue;
            p.arc(0, 0, TRACK, wide, from, to - from, light ? 0x59303848 : 0xb0060a10);
            p.arc(0, 0, TRACK, wide - 3, from, to - from, a(own[i], light ? 0.42 : 0.3));
            // as far as the needle, from where the band is zero
            double a = i == 0 ? Math.max(from, at) : from, b = i == 0 ? to : Math.min(to, at);
            boolean on = i == 0 ? at < ZERO - 1.5 : at > ends[i] + 1.5;
            if (on && b >= a) { int c = i == 0 ? own[0] : i == 1 ? lit : push; p.arc(0, 0, TRACK, wide + 12, a, b - a, a(c, 0.16)); p.arc(0, 0, TRACK, wide - 3, a, b - a, c); }
            if (!words) continue;
            double mid = (from + to) / 2, size = 21;
            if ((to - from) * Math.PI / 180 * TRACK + wide - 8 < p.width(name[i], size, Pen.BOLD) * 1.12) continue; // no room: eco is short at speed
            boolean over = on && (i == 0 ? at < mid : at > mid);
            word(p, name[i], mid, size, over ? 0xff0b0f15 : light ? 0xff1b2129 : 0xffe6eef7, i != 1);
        }
    }
    /** letters along the band; in: their heads point to the middle, easier to read low on a dial */
    private static void word(Pen p, String s, double mid, double size, int color, boolean in) {
        double all = 0, gap = size * 0.09, r = TRACK + (in ? 1 : -1) * size * 0.36;
        for (int i = 0; i < s.length(); i++) all += p.width(s.substring(i, i + 1), size, Pen.BOLD) + gap;
        double x = -all / 2;
        for (int i = 0; i < s.length(); i++) {
            String one = s.substring(i, i + 1);
            double w = p.width(one, size, Pen.BOLD) + gap, q = mid + (in ? -1 : 1) * Math.toDegrees((x + w / 2) / TRACK);
            p.turned(one, Math.cos(Math.toRadians(q)) * r, Math.sin(Math.toRadians(q)) * r, q + (in ? -90 : 90), size, Pen.BOLD, color);
            x += w;
        }
    }

    static void hands(Pen p, int t, double go, double foot, double mark, int c, int c2, int markColor, boolean big) {
        if (skin(t)) { Skin.of(t).hands(p, go, foot, mark, c, c2, markColor, big); return; }
        double w = big ? 19 : 25;
        if (go > 0.01) {
            double sweep = 270 * Math.min(1, go);
            p.arc(0, 0, TRACK, w + 26, 135, sweep, a(c2, t == SMART ? 0.1 : 0.14));
            p.arc(0, 0, TRACK, w + 11, 135, sweep, a(c2, t == SMART ? 0.16 : 0.22));
            p.arc(0, 0, TRACK, w, 135, sweep, c2);
            if (c2 != c) p.arc(0, 0, TRACK, w, 135, sweep / 2, c);
            if (big) p.arc(0, 0, TRACK + 3.6, 4, 136, Math.max(1, sweep - 2), 0x8cffffff);
        }
        if (!Double.isNaN(mark)) {
            double q = Math.toRadians(135 + 270 * mark), cos = Math.cos(q), sin = Math.sin(q);
            p.line(cos * 224, sin * 224, cos * 270, sin * 270, big ? 10 : 18, 0x73000000);
            p.line(cos * 224, sin * 224, cos * 270, sin * 270, big ? 7 : 14, markColor);
        }
        if (!Double.isNaN(foot)) {
            double q = Math.toRadians(135 + 270 * Math.max(0, Math.min(1, foot))), cos = Math.cos(q), sin = Math.sin(q), half = big ? 9 : 15;
            int k = t == SMART ? 0xff11161d : t == SPORT ? 0xffff2a2a : 0xffd6f0ff;
            double[] v = { cos * 292, sin * 292, cos * 212 - sin * half, sin * 212 + cos * half, cos * 212 + sin * half, sin * 212 - cos * half };
            double[] shade = v.clone();
            for (int i = 0; i < 6; i++) shade[i] += i % 2 == 0 ? 2 : 4;
            p.shape(shade, 0x66000000, 0x66000000);
            if (t != SMART) p.path(v, true, 10, a(k, 0.16));
            p.shape(v, k, k);
            if (t == SMART) p.path(v, true, 1.6, 0xccffffff);
        }
    }

    // ---- the cube: 1 from its middle to each face, seen from a little above, the near corner in front

    private static final double[][] CORNERS = { { -1, -1 }, { -1, 1 }, { 1, 1 }, { 1, -1 } };
    private static double[] corner(double x, double y, double z) {
        double s = Math.sqrt(0.5), across = (x - z) * s, away = (x + z) * s, near = 12.7 / (12.7 + away);
        return new double[] { across * near, -(y * near + away * 0.198 * near) };
    }
    /** a square lying at a height, x and y in turn: the near corner, left, far, right */
    private static double[] square(double size, double y) {
        double[] v = new double[8];
        for (int i = 0; i < 4; i++) { double[] c = corner(CORNERS[i][0] * size, y, CORNERS[i][1] * size); v[2 * i] = c[0]; v[2 * i + 1] = c[1]; }
        return v;
    }
    /** the corners of the cube's floor and lid */
    static double[] floor(double k) { return times(square(1, -1), k); }
    static double[] lid(double k) { return times(square(1, 1), k); }
    private static final double[] LIT = square(0.8, -1); // the lit band on the floor of the cube
    private static final int WIRE = 0xff97a9ff, ROYAL = 0xff1c3cff;
    private static double[] times(double[] v, double k) { double[] m = new double[v.length]; for (int i = 0; i < v.length; i++) m[i] = v[i] * k; return m; }
    private static void glow(Pen p, double[] v, boolean closed, double w, int c, double strong, double reach) {
        for (int i = 6; i > 0; i--) { double k = i / 6.0; p.path(v, closed, w + reach * k * k * 2, a(c, strong * 0.11 * (1.25 - k))); }
    }
    private static void spark(Pen p, double x, double y, double r, int c, int light) {
        p.disc(x, y, r * 3.2, x, y, r * 3.2, new float[] { 0, 1 }, new int[] { a(light, 0.75), a(light, 0) });
        p.box(x - r, y - r, 2 * r, 2 * r, r, c);
    }

    /** night, a blue glow behind the horizon, and the ground */
    static void night(Pen p, double cx, double w, double h, double horizon, double reach, double r) {
        p.fade(0, 0, w, r > 0 ? h : horizon + 2, r, 0xff151a3c, 0xff0a0f26);
        p.disc(cx, horizon, reach, cx, horizon, reach, new float[] { 0, 0.35f, 1 }, new int[] { 0xd01a48e0, 0x7a1236b0, 0x00102a80 });
        p.fade(0, horizon, w, h - horizon - r, 0, 0xff0a0f26, 0xff060917);
        if (r > 0) p.fade(0, h - 2 * r, w, 2 * r, r, 0xff060917, 0xff060917);
        p.disc(cx, h, reach, cx, h, reach, new float[] { 0, 1 }, new int[] { 0x40143cc0, 0x00143cc0 });
    }

    /** the same night without the ground, for the pages full of cards */
    static void sky(Pen p, double w, double h) {
        p.fade(0, 0, w, h, 0, 0xff151a3c, 0xff060917);
        p.disc(w / 2, h * 0.3, 1000, w / 2, h * 0.3, 1000, new float[] { 0, 0.35f, 1 }, new int[] { 0xb01a48e0, 0x621236b0, 0x00102a80 });
    }

    /** rows of small lights that roll over the ground around 0, 0 */
    static void waves(Pen p, double wide, double deep, double z) {
        int rows = 15, half = 17;
        for (int j = 0; j < rows; j++) {
            double d = (j + 0.5) / rows, y = -deep * 0.42 + deep * Math.pow(d, 1.35);
            for (int i = -half; i <= half; i++) {
                double x = (i / (double) half) * wide * (0.8 + 0.28 * d) + Math.sin(j * 0.62 + i * 0.28) * 7 * z, up = Math.sin(i * 0.42 + j * 0.5) * 8 * z * (0.4 + d);
                double far = Math.sqrt(x * x / (wide * wide) + (d - 0.45) * (d - 0.45) * 3.2), light = 1.05 - far;
                if (light <= 0.04) continue;
                double r = (1.2 + 2.3 * d) * z;
                p.box(x - r, y + up - r, 2 * r, 2 * r, r, a(j % 3 == 0 ? 0xff63d4ff : 0xff3a93ff, Math.min(1, light * (0.85 + 0.45 * d))));
            }
        }
    }

    /** the cube itself, k from its middle to each face, around 0, 0 */
    static void cube(Pen p, double k) {
        double z = Math.max(0.42, Math.min(1.2, k / 118));
        double[] low = times(square(1, -1), k), high = times(square(1, 1), k), under = times(square(1, -1.4), k), band = times(square(0.8, -1.4), k), lit = times(LIT, k);
        // its picture below
        p.path(under, true, 2 * z, 0x6e4a63ff);
        glow(p, band, true, k * 0.1, 0xff2450ff, 0.6, 7 * z);
        p.path(band, true, k * 0.1, 0x802a55ff);
        p.line(under[0], under[1], under[0], under[1] + k * 0.5, 1.6 * z, 0x404a63ff);
        spark(p, under[2], under[3], 4.5 * z, 0xff5aa8ff, 0xff2f7bff);
        spark(p, under[6], under[7], 4.5 * z, 0xff5aa8ff, 0xff2f7bff);
        // blue glass, clearer in the middle
        double[] all = { low[0], low[1], low[2], low[3], high[2], high[3], high[4], high[5], high[6], high[7], low[6], low[7] };
        p.shape(all, 0x8c1233c8, 0x991441e6);
        p.disc(0, 0, k * 1.02, 0, 0, k * 1.02, new float[] { 0, 0.55f, 1 }, new int[] { 0xa80a1238, 0x660a1238, 0x000a1238 });
        for (int s = 2; s <= 6; s += 4) glow(p, new double[] { low[s], low[s + 1], high[s], high[s + 1] }, false, 2, ROYAL, 2.1, 22 * z);
        glow(p, new double[] { high[2], high[3], high[4], high[5], high[6], high[7] }, false, 2, ROYAL, 1.1, 14 * z);
        for (int e = 0; e < 2; e++) { // echoes inside
            double[] top = times(square(0.72 - e * 0.09, 0.78 - e * 0.08), k), base = times(square(0.72 - e * 0.09, -0.8 + e * 0.05), k);
            p.path(new double[] { base[2], base[3], top[2], top[3], top[0], top[1], top[6], top[7], base[6], base[7] }, false, 1.4 * z, 0x3d6f8dff);
        }
        // the floor
        p.shape(lit, 0x66103078, 0x8f1f7fd0);
        glow(p, lit, true, k * 0.13, 0xff1f55ff, 0.8, 8 * z);
        p.path(lit, true, k * 0.13, 0xff1d49bd);
        p.path(low, true, 2.4 * z, WIRE);
        for (int i = 0; i < 4; i++) p.line(low[2 * i], low[2 * i + 1], high[2 * i], high[2 * i + 1], 2.2 * z, a(WIRE, i == 0 ? 0.6 : i == 2 ? 0.25 : 0.95));
        p.path(high, true, 2.2 * z, a(WIRE, 0.95));
        spark(p, low[2], low[3], 6 * z, 0xffffffff, 0xff8fb6ff);
        spark(p, low[6], low[7], 6 * z, 0xffffffff, 0xff8fb6ff);
        spark(p, high[0], high[1], 6 * z, 0xffffffff, 0xff8fb6ff);
    }

    private static double[] along(double at) {
        double v = Math.max(0, Math.min(1, at)) * 4;
        int i = Math.min(3, (int) v), n = (i + 1) % 4;
        v -= i;
        return new double[] { LIT[2 * i] + (LIT[2 * n] - LIT[2 * i]) * v, LIT[2 * i + 1] + (LIT[2 * n + 1] - LIT[2 * i + 1]) * v };
    }
    private static double[] part(double go, double k) {
        if (go >= 0.999) return times(new double[] { LIT[0], LIT[1], LIT[2], LIT[3], LIT[4], LIT[5], LIT[6], LIT[7], LIT[0], LIT[1] }, k);
        int whole = (int) Math.floor(go * 4);
        double[] v = new double[2 * whole + 4], end = along(go);
        for (int i = 0; i <= whole; i++) { v[2 * i] = LIT[2 * i] * k; v[2 * i + 1] = LIT[2 * i + 1] * k; }
        v[2 * whole + 2] = end[0] * k; v[2 * whole + 3] = end[1] * k;
        return v;
    }

    /** the band on the floor lights up as a ring does, from the near corner round by the left; a white dot is the foot */
    static void edge(Pen p, double k, double go, double foot, double mark, int c, int c2, int markColor) {
        double w = k * 0.13;
        if (go > 0.01) {
            double[] v = part(go, k);
            p.path(v, false, w * 2.5, a(c2, 0.13));
            p.path(v, false, w * 1.6, a(c2, 0.22));
            p.path(v, false, w, c2);
            if (c2 != c) p.path(part(go / 2, k), false, w, c);
        }
        double d = Math.max(4.5, k * 0.075);
        if (!Double.isNaN(mark)) { double[] m = along(mark); p.box(m[0] * k - d, m[1] * k - d, 2 * d, 2 * d, d, markColor); }
        if (!Double.isNaN(foot)) { double[] m = along(foot); d *= 0.75; p.box(m[0] * k - d, m[1] * k - d, 2 * d, 2 * d, d, 0xffffffff); }
    }

    /** the same on its way up from the floor; up: how far it is, 0 to 1 */
    static void number(Pen p, String s, double cx, double base, double size, double up) { if (up > 0.03) number(p, s, cx, base + (1 - up) * size * 0.55, size * (0.35 + 0.65 * up)); }
    static void number(Pen p, String s, double cx, double base, double size) { p.neon(s, cx, base, size, 0xffb4fbff, 0xff3fdcff, 0xff1fa8ff); }
}
