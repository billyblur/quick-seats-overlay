package ontop.ui;

import coach.ui.Dial;
import coach.ui.Pen;
import static ontop.ui.Shapes.*;

/** What floats on top: one round seat button, wherever its owner puts it. A tap opens the panel. */
public final class Dock {
    public interface Car { /** ask for a level; the answer comes back through Heat.heard */ void heat(int what, int level); }
    public static final int RINGS = 0, GAUGES = 1, SLIDERS = 2, CABIN = 3, OEM = 4;
    public static final String[] LOOKS = { "Rings", "Gauges", "Sliders", "Cabin", "OEM" };
    public static final double W = 1920, H = 720, BALL = 84, EDGE = 10;
    static final long OPEN_FOR = 6000;
    private static final int TEXT = 0xffffffff, DIM = 0xff9a9ca3, BASE = 0xf8141518, WELL = 0xff2a2b30, OFFICON = 0xffd4d5da;
    private static final int[] WARM = { 0xffffd02e, 0xffff9420, 0xffff4433 }, COOL = { 0xff8ce4ff, 0xff3fb4ff, 0xff2f74ff };

    public final Heat[] heats = { new Heat(Heat.DRIVER, 3), new Heat(Heat.WHEEL, 1), new Heat(Heat.PASSENGER, 3), new Heat(Heat.REAR_LEFT, 2), new Heat(Heat.REAR_RIGHT, 2) };
    public boolean hidden;              // the reverse camera is on
    /** the button's middle, for the phone's screen and for the car's own */
    public final double[][] places = { { 1850, 356 }, { 1850, 210 } }; // on CarPlay: beside the music, clear of the map, the next turn and Ultra's temperature
    public int place, look = RINGS;
    public static final String[] THEMES = { "Dark", "Eco", "Sport", "Smart", "Sunset", "Aurora", "Gold", "Ember", "Digital", "Mono" };
    /** the round button: 0 solid, 1 see-through, 2 only the seat with nothing behind it */
    public int back;
    /** behind the panel: 0 solid, 1 see-through, 2 nothing at all */
    public int behind;
    /** the colours of every look: 0 is dark, or the car's own navy with OEM; then Dial.THEMES */
    public int theme;
    /** minimal: until it's touched it is only a thin line at the edge of the screen, or a small dot away from the edges */
    public boolean quiet;
    /** 0 on every screen, 1 only over CarPlay and Android Auto, 2 off */
    public int where;
    /** not in this version: nothing turns it on. Temperature and fan under the panel; air: the driver's side, the fan, the passenger's side */
    public boolean climate, fahrenheit;
    public final Heat[] air = { new Heat(Heat.TEMP_DRIVER, 1), new Heat(Heat.FAN, 8), new Heat(Heat.TEMP_PASSENGER, 1) };
    /** what holding the button turns on: a level for each of the heats, below 0 for cooling */
    public boolean favourite = true;
    public final int[] fav = { 3, 1, 0, 0, 0 };
    /** which of the first-time tips were shown: 1 for the button, 2 for the line. dirty: something here has to be kept */
    public int seen;
    public boolean dirty;
    /** the air over the round button stands still: in the car nothing is drawn again while nothing happens */
    public boolean calm;
    boolean still;                      // the picture in the app: no tips and no news
    /** the driver sits on the right */
    public boolean right;

    private final Car car;
    private double open, bx, by, gone, idle, tuck;
    private boolean slim, out; // pressed while it was a line; and then held long enough to come out and be moved
    private long pressedAt;
    private boolean fired;              // held long enough for the favourite
    private String bubble; private long bubbleAt, bubbleFor, born = -1;
    private final int[] before = new int[5]; private final long[] changedAt = new long[5], fell = { -9999, -9999, -9999, -9999, -9999 };
    private double seatSee = 1;
    private final double[] fill = new double[5]; // each level on its way, below 0 for cooling
    private boolean wantOpen, held, moved, set;
    private double x0, y0, ox, oy;
    private long touched = -OPEN_FOR, last = -1;
    private int pressed = -1, was, wasLook, sliding = -1, slid;

    public Dock(Car car) { this.car = car; }

    private int count() { int n = 0; for (Heat h : heats) if (h.here) n++; return n; }
    private boolean cools() { for (Heat h : heats) if (h.here && h.cools) return true; return false; }
    private boolean rear() { return heats[3].here || heats[4].here; }
    private static double ease(double q) { return 1 - Math.pow(1 - q, 3); }
    private static double keepX(double x) { return Math.max(EDGE + BALL / 2, Math.min(W - EDGE - BALL / 2, x)); }
    /** where the free part of the screen begins: the car's own screens have their bar at the top, and it would hide what's behind it. CarPlay hasn't */
    private double top() { return place == 1 ? 96 + EDGE : EDGE; }
    private double keepY(double y) { return Math.max(top() + BALL / 2, Math.min(H - EDGE - BALL / 2, y)); }
    /** the edge it tucks into: 0 left, 1 right, 2 top, 3 bottom, or -1 for a dot where it is */
    private int side() { double[] d = { bx, W - bx, by, H - by }; int s = 0; for (int i = 1; i < 4; i++) if (d[i] < d[s]) s = i; return d[s] <= 110 ? s : -1; }
    /** what can be touched of the line or the dot */
    private double[] zone() {
        int s = side(); double x = s < 0 ? bx - 32 : s == 0 ? 0 : s == 1 ? W - 40 : bx - 60, y = s < 0 ? by - 32 : s == 2 ? 0 : s == 3 ? H - 40 : by - 60, w = s < 0 ? 64 : s < 2 ? 40 : 120, h = s < 0 ? 64 : s < 2 ? 120 : 40;
        double x2 = Math.min(W, x + w), y2 = Math.min(H, y + h); x = Math.max(0, x); y = Math.max(0, y);
        return new double[] { x, y, x2 - x, y2 - y };
    }
    private boolean away() { return hidden || where == 2 || where == 1 && place == 1; }
    /** for the picture in the app: open or away, without anyone touching it */
    void show(boolean opened, long now) { wantOpen = opened; touched = opened ? now : Math.min(touched, now - 1100); }
    public boolean isTucked() { return tuck >= 1; }
    public boolean isOpen() { return wantOpen; }
    private boolean waiting() { for (Heat h : heats) if (h.waiting()) return true; return false; }

    // ---- where everything is

    private int ring() { return count() > 4 ? 148 : look == GAUGES ? 186 : look == RINGS ? 152 : look == OEM ? 150 : 156; }
    /** from left to right as the seats are in the car: the driver's comes last of the front ones when the wheel is on the right */
    private static final int[] LEFT = { 0, 1, 2, 3, 4 }, RIGHT = { 2, 1, 0, 3, 4 };
    private int before(int i) { int k = 0; for (int j : right ? RIGHT : LEFT) { if (j == i) break; if (heats[j].here) k++; } return k; }
    /** the wheel is on the other side: the button goes to the other side too, away from CarPlay's own bar */
    public void flip(boolean toRight) { if (toRight == right) return; right = toRight; for (double[] p : places) p[0] = W - p[0]; }
    private double dial() { return ring() - 10; }
    private double[] size() {
        int n = count();
        if (look == SLIDERS) return new double[] { 28 * 2 + n * 128 + (n - 1) * 18 + 18 + 84, cools() ? 408 : 330 };
        if (look == RINGS) return new double[] { 28 * 2 + n * ring() + 10 + 84, cools() ? 324 : 248 };
        if (look == GAUGES) return new double[] { 28 * 2 + n * ring() + 10 + 84, 22 + dial() + 56 + (cools() ? 72 : 0) };
        if (look == OEM) return new double[] { 28 + n * ring() + 116, 228 + (cools() ? 74 : 0) };
        return new double[] { 456, 60 + 96 + (heats[0].here ? 190 : 0) + (cools() ? 76 : 0) + (rear() ? 168 : 0) + 12 };
    }
    private double[] panel() {
        double[] s = size(); boolean toLeft = bx > W / 2; double out = (1 - ease(open)) * 36;
        double x = toLeft ? bx - BALL / 2 - 16 - s[0] + out : bx + BALL / 2 + 16 - out;
        return new double[] { x, Math.max(top(), Math.min(H - EDGE - s[1] - (airs() > 0 ? 94 : 0), by - s[1] / 2)), s[0], s[1] };
    }
    private int airs() { int n = 0; if (climate) for (Heat h : air) if (h.here) n++; return n; }
    /** the extra row, a card of its own under the panel */
    private double[] strip() { double[] b = panel(); double w = 18 + airs() * 190; return new double[] { bx > W / 2 ? b[0] + b[2] - w : b[0], b[1] + b[3] + 10, w, 84 }; }
    private double[] cap(int i, double x, double y) { int k = 0; for (int j = right ? 2 : 0; j != i; j += right ? -1 : 1) if (air[j].here) k++; return new double[] { x + 14 + k * 190, y + 11, 180, 62 }; }
    private int lowest(int i) { return i == 1 ? 1 : fahrenheit ? 61 : 33; }
    private int highest(int i) { return i == 1 ? air[1].steps : fahrenheit ? 83 : 55; }
    private String value(int i) {
        int v = air[i].shown(); if (i == 1) return v <= 0 ? "Off" : "" + v;
        return v <= lowest(i) ? "LO" : v >= highest(i) ? "HI" : fahrenheit ? v + "\u00b0" : v / 2 + (v % 2 == 0 ? "" : ".5") + "\u00b0";
    }
    private double[] bubbleBox() {
        String[] s = bubble.split("\n"); int n = 0; for (String x : s) n = Math.max(n, x.length());
        double w = n * 12.4 + 48, h = 30 + s.length * 30; return new double[] { bx > W / 2 ? bx - BALL / 2 - 14 - w : bx + BALL / 2 + 14, Math.max(top(), Math.min(H - EDGE - h, by - h / 2)), w, h };
    }
    private void say(String s, long time, long now) { bubble = s; bubbleAt = now; bubbleFor = time; }
    /** the part of the panel that belongs to a seat or the wheel */
    private double[] spot(int i) {
        double[] p = panel(); int k = before(i);
        if (look == SLIDERS) return new double[] { p[0] + 28 + k * 146, p[1] + 26, 128, 224 };
        if (look == RINGS) return new double[] { p[0] + 28 + k * ring(), p[1] + 26, ring(), 196 };
        if (look == GAUGES) return new double[] { p[0] + 28 + k * ring(), p[1] + 20, ring(), dial() + 42 };
        if (look == OEM) return new double[] { p[0] + 14 + k * ring(), p[1] + 14, ring(), 200 };
        boolean second = i == Heat.REAR_RIGHT || (i == Heat.PASSENGER) != right && i < Heat.REAR_LEFT;
        double x = p[0] + 28 + (second ? 208 : 0), y = p[1] + 26;
        if (i == Heat.WHEEL) return new double[] { x, y, 192, 88 };
        y += 96; if (i >= Heat.REAR_LEFT) y += (heats[0].here ? 190 : 0) + (cools() ? 76 : 0);
        return new double[] { x, y, 192, i >= Heat.REAR_LEFT ? 154 : 178 };
    }
    private double[] swap(int i) { double[] s = spot(i); double w = look == RINGS || look == GAUGES || look == OEM ? Math.min(148, s[2] - 8) : s[2]; return new double[] { s[0] + (s[2] - w) / 2, look == SLIDERS ? s[1] + 288 : s[1] + s[3] + (look == RINGS ? 10 : look == GAUGES ? 4 : look == OEM ? 2 : 8), w, 62 }; }
    private double[] off() { double[] p = panel(); if (look == OEM) return new double[] { p[0] + p[2] - 14 - 108, p[1] + 14, 108, 200 }; return look == CABIN ? new double[] { p[0] + p[2] / 2 - 100 + (right ? -108 : 108), p[1] + 30, 200, 78 } : new double[] { p[0] + p[2] - 28 - 84, p[1] + 26 + (look == SLIDERS ? 70 : look == GAUGES ? dial() / 2 - 52 : 26), 84, 84 }; }
    private static boolean in(double[] r, double x, double y) { return x >= r[0] && x < r[0] + r[2] && y >= r[1] && y < r[1] + r[3]; }

    /** what of the screen it needs: x, y, w, h. The window over the other app is only ever this big, so everything else stays touchable */
    public double[] bounds() {
        double x = bx - BALL / 2, y = by - BALL / 2, r = x + BALL, b = y + BALL;
        if (tuck > 0) { double[] z = zone(); if (tuck >= 1 && open <= 0 && bubble == null && !held) return z; x = Math.min(x, z[0]); y = Math.min(y, z[1]); r = Math.max(r, z[0] + z[2]); b = Math.max(b, z[1] + z[3]); }
        if (open > 0) { double[] p = panel(); x = Math.min(x, p[0]); y = Math.min(y, p[1]); r = Math.max(r, p[0] + p[2]); b = Math.max(b, p[1] + p[3]); if (airs() > 0) { double[] c = strip(); x = Math.min(x, c[0]); r = Math.max(r, c[0] + c[2]); b = Math.max(b, c[1] + c[3]); } }
        else if (bubble != null) { double[] c = bubbleBox(); x = Math.min(x, c[0]); y = Math.min(y, c[1]); r = Math.max(r, c[0] + c[2]); b = Math.max(b, c[1] + c[3]); }
        if (held) { x = Math.min(x, bx - 52); y = Math.min(y, by - 52); r = Math.max(r, bx + 52); b = Math.max(b, by + 52); }
        return new double[] { x, y, r - x, b - y };
    }

    // ---- for a car, where every part has a window of its own: all as x, y, w, h

    public boolean visible() { return gone < 1 && count() > 0; }
    /** the round button's middle, and how far around it things can be drawn */
    public double middleX() { return bx; }
    public double middleY() { return by; }
    public double reach() { return quiet ? 160 : 76; }
    /** where the panel goes (it slides in from the side) or the few words, with room for the shadow; null when there's neither */
    public double[] underArea() {
        if (!wantOpen && open <= 0) { if (bubble == null) return null; double[] b = bubbleBox(); return new double[] { b[0] - 30, b[1] - 30, b[2] + 60, b[3] + 66 }; }
        double o = open; open = 1; double[] b = panel(); double h = b[3] + (airs() > 0 ? 94 : 0); open = o;
        return new double[] { b[0] - 66, b[1] - 30, b[2] + 132, h + 66 };
    }
    /** what takes touches: the panel as soon as it's asked for, the button or its line otherwise */
    public double[] touchArea() {
        double o = open; open = wantOpen ? 1 : 0; double[] b = bounds(); open = o; return b;
    }
    /** a touch somewhere else on the screen */
    public void outside() { if (!held) wantOpen = false; }
    /** the car woke up: what it says now is where things start, not news */
    public void fresh(long now) { for (int i = 0; i < 5; i++) { before[i] = heats[i].says; changedAt[i] = now; fell[i] = -9999; } }
    /** something is on its way, so it has to be drawn again soon */
    public boolean busy(long now) {
        if (held || wantOpen || open > 0 || bubble != null || waiting() || gone != (away() ? 1 : 0)) return true;
        for (int i = 0; i < 5; i++) if (fill[i] != heats[i].shown() || now - fell[i] < 1900 || now - heats[i].refusedAt < 1900) return true;
        double[] at = places[place];
        return bx != at[0] || by != at[1] || idle < 1 && now - touched > 3000 || (quiet ? tuck < 1 && now - touched > 1000 : tuck > 0);
    }

    public void tick(long now) {
        double d = last < 0 ? 0 : Math.min(0.05, (now - last) / 1000.0); last = now;
        double[] at = places[place];
        at[0] = keepX(at[0]); at[1] = keepY(at[1]);
        if (!set) { set = true; tuck = quiet ? 1 : 0; bx = at[0]; by = at[1]; for (int i = 0; i < 5; i++) fill[i] = heats[i].shown(); }
        for (Heat h : heats) h.check(now); for (Heat h : air) h.check(now);
        if (born < 0) { born = now; for (int i = 0; i < 5; i++) { before[i] = heats[i].says; changedAt[i] = now; } }
        for (int i = 0; i < 5; i++) if (!heats[i].waiting() && heats[i].says != before[i]) news(i, now);
        if (bubble != null && (now - bubbleAt > bubbleFor || away() || wantOpen)) bubble = null;
        int tip = quiet ? 2 : 1;
        if (!still && bubble == null && (seen & tip) == 0 && now - born > 1200 && !away() && !held && open <= 0 && count() > 0) {
            seen |= tip; dirty = true;
            say(quiet ? "Tap the line to open it\nHold it, then drag to move it" : favourite ? "Tap to open, drag to move\nHold for your favourite" : "Tap to open, drag to move", 12000, now);
        }
        if (held && !moved && !fired && favourite && !still && now - pressedAt > 1000) { fired = true; favour(now); }
        if (wantOpen && now - touched > (quiet ? 4000 : OPEN_FOR) && !waiting() && sliding < 0) wantOpen = false;
        if (away()) { wantOpen = held = false; sliding = -1; }
        if (count() == 0 || place != was || look != wasLook) { wantOpen = wantOpen && count() > 0 && place == was; if (!wantOpen) open = 0; }
        was = place; wasLook = look;
        open = step(open, wantOpen ? 1 : 0, d / 0.26); gone = step(gone, away() ? 1 : 0, d / 0.18);
        if (held && slim && !moved && now - pressedAt > 350) out = true;
        tuck = step(tuck, quiet && !wantOpen && !(held && (!slim || out)) && now - touched > (slim && !out ? -1 : 1000) ? 1 : 0, d / 0.24);
        idle = step(idle, !wantOpen && !held && now - touched > 3000 ? 1 : 0, d / 0.5);
        for (int i = 0; i < 5; i++) { double to = i == sliding ? slid : heats[i].shown(); fill[i] += (to - fill[i]) * Math.min(1, d * (now - fell[i] < 1800 ? 2.6 : 13)); if (Math.abs(fill[i] - to) < 0.004) fill[i] = to; }
        if (!held) { bx += (at[0] - bx) * Math.min(1, d * 14); by += (at[1] - by) * Math.min(1, d * 14); if (Math.abs(bx - at[0]) + Math.abs(by - at[1]) < 0.5) { bx = at[0]; by = at[1]; } }
    }
    /** the car changed a level. Seats go from high to medium after half an hour or so by themselves, and that's worth showing */
    private void news(int i, long now) {
        int was = before[i], is = heats[i].says; boolean down = was != 0 && Math.abs(is) < Math.abs(was) && (is == 0 || is > 0 == was > 0), alone = now - changedAt[i] > 300000;
        before[i] = is; changedAt[i] = now;
        if (still || !down || !heats[i].here || now - heats[i].mineAt < 4000) return;
        fell[i] = now;
        if (alone && !quiet && !wantOpen) say(heats[i].name() + (i == Heat.WHEEL ? " heat" : " seat") + (is == 0 ? " turned off" : " is now on " + heats[i].word()), 3200, now);
    }
    /** for the simulator: as if this level had been on for a long time */
    public void aged(int i) { changedAt[i] -= 3600000; heats[i].mineAt -= 3600000; }
    private int favOf(int i) { Heat h = heats[i]; int v = Math.min(h.steps, Math.abs(fav[i])); return !h.here ? 0 : fav[i] < 0 ? h.cools ? -v : 0 : v; }
    /** the favourite; or everything off when that's already what's on */
    private void favour(long now) {
        boolean same = true, any = false;
        for (int i = 0; i < 5; i++) if (heats[i].here) { same &= heats[i].shown() == favOf(i); any |= favOf(i) != 0; }
        wantOpen = false; touched = now;
        if (!any) { say("Pick your favourite in the app", 2600, now); return; }
        for (int i = 0; i < 5; i++) if (heats[i].here) want(heats[i], same ? 0 : favOf(i), now);
        say(same ? "All off" : "Favourite on", 1800, now);
    }
    private static double step(double v, double to, double by) { return v < to ? Math.min(to, v + by) : Math.max(to, v - by); }

    // ---- touching it

    /** false when the touch isn't for it */
    public boolean down(double x, double y, long now) {
        moved = slim = out = fired = false; pressed = sliding = -1;
        if (away() || gone > 0 || count() == 0) return false;
        if (tuck > 0.5 ? in(zone(), x, y) : Math.hypot(x - bx, y - by) < BALL / 2 + 10) { bubble = null; slim = tuck > 0.5; pressedAt = now; held = true; x0 = x; y0 = y; ox = bx - x; oy = by - y; pressed = 20; touched = now; return true; }
        if (open > 0.6) {
            for (int i = 0; i < 5; i++) if (heats[i].here) {
                if (heats[i].cools && in(swap(i), x, y)) pressed = (x < swap(i)[0] + swap(i)[2] / 2 ? 10 : 50) + i;
                else if (in(spot(i), x, y)) { pressed = i; x0 = x; y0 = y; slid = heats[i].shown(); }
            }
            if (in(off(), x, y)) pressed = 5;
            if (airs() > 0) for (int i = 0; i < 3; i++) if (air[i].here) { double[] s = strip(), c = cap(i, s[0], s[1]); if (in(c, x, y)) pressed = 30 + i * 2 + (x > c[0] + c[2] / 2 ? 1 : 0); }
            if (pressed >= 0 || in(panel(), x, y) || airs() > 0 && in(strip(), x, y)) { touched = now; return true; }
        }
        if (bubble != null && open <= 0 && in(bubbleBox(), x, y)) { bubble = null; return true; }
        wantOpen = false; // anywhere else puts it away
        return false;
    }
    public void drag(double x, double y, long now) {
        if (fired) return;
        if (held) {
            if (!moved && Math.hypot(x - x0, y - y0) < 18) return;
            if (slim && !out && side() >= 0) { held = slim = false; pressed = -1; wantOpen = true; touched = now; return; } // a quick swipe in from the edge opens it
            out = true;
            moved = true; wantOpen = false; pressed = -1; touched = now;
            bx = keepX(x + ox); by = keepY(y + oy);
        } else if (look == SLIDERS && pressed >= 0 && pressed < 5 && (sliding >= 0 || Math.abs(y - y0) > 16)) {
            Heat h = heats[pressed]; double[] s = spot(pressed); sliding = pressed; touched = now;
            int v = (int) Math.max(0, Math.min(h.steps, Math.ceil((s[1] + s[3] - y) / s[3] * h.steps - 0.12)));
            slid = h.cools && h.cooling ? -v : v;
        }
    }
    /** the touch was taken away: nothing was chosen */
    public void cancel(long now) { held = fired = slim = moved = false; pressed = sliding = -1; touched = now; }
    public void up(double x, double y, long now) {
        int p = pressed; pressed = -1; slim = false;
        if (fired) { fired = held = false; touched = now; return; }
        if (held) { held = false; if (moved) { places[place][0] = bx; places[place][1] = by; touched = now; return; } }
        if (sliding >= 0) { int i = sliding; sliding = -1; want(heats[i], slid, now); touched = now; return; }
        if (p == 20) wantOpen = !wantOpen;
        else if (p == 5) { for (Heat h : heats) if (h.here) want(h, 0, now); }
        else if (p >= 30 && p < 50) { int i = (p - 30) / 2; Heat h = air[i]; int v = Math.max(lowest(i), Math.min(highest(i), h.shown() + (p % 2 == 1 ? 1 : -1))); if (v != h.shown()) { h.ask(v, now); car.heat(h.what, v); } }
        else if (p >= 10) { boolean cool = p >= 50; Heat h = heats[p - (cool ? 50 : 10)]; touched = now; if (h.cooling == cool) return; h.cooling = cool; // the side that was tapped, never just the other one
            int v = Math.abs(h.shown()); if (v > 0) want(h, h.cooling ? -v : v, now); }
        else if (p >= 0) want(heats[p], heats[p].next(), now);
        if (p >= 0) touched = now;
    }
    private void want(Heat h, int level, long now) { if (level == h.shown()) return; h.ask(level, now); car.heat(h.what, level); }

    // ---- drawing it

    /** yellow, orange, red; or light to deep blue. v may be on its way between two levels */
    static int shade(double v, int steps) {
        double a = Math.abs(v); int[] t = v < 0 ? COOL : WARM;
        double at = steps == 1 ? 1 : steps == 2 ? (a <= 1 ? 0 : (a - 1) * 2) : Math.max(0, a - 1);
        return at <= 0 ? t[0] : at >= 2 ? t[2] : at < 1 ? mix(t[0], t[1], at) : mix(t[1], t[2], at - 1);
    }
    private static void shadow(Pen p, double x, double y, double w, double h, double r, double q) { for (int i = 1; i <= 5; i++) p.box(x - i * 4, y - i * 4 + 7, w + i * 8, h + i * 8, r + i * 4, see(0x12000000, q)); }

    public void draw(Pen p, long now) {
        double q = 1 - gone * gone;
        if (q <= 0 || count() == 0) return;
        under(p, now); button(p, now);
    }
    /** the panel or the few words: in a car these have a window of their own */
    public void under(Pen p, long now) {
        double q = 1 - gone * gone;
        if (q <= 0 || count() == 0) return;
        if (open > 0) panel(p, now, ease(open) * q);
        else if (bubble != null) bubble(p, now, q);
    }
    /** the round button, or its line */
    public void button(Pen p, long now) {
        double q = 1 - gone * gone;
        if (q <= 0 || count() == 0) return;
        int most = -1; for (int i = 0; i < 5; i++) if (heats[i].here && Math.abs(fill[i]) > 0.05 && (most < 0 || Math.abs(fill[i]) / heats[i].steps > Math.abs(fill[most]) / heats[most].steps)) most = i;
        double lit = most < 0 ? 0 : Math.min(1, Math.abs(fill[most])), a = q * (1 - idle * (lit > 0 ? 0.12 : 0.4)), r = BALL / 2;
        int c = most < 0 ? OFFICON : shade(fill[most], heats[most].steps);
        long last = -9999; int who = 0; for (int i = 0; i < 5; i++) if (fell[i] > last) { last = fell[i]; who = i; }
        double age = (now - last) / 1600.0; news = age < 0 || age >= 1 ? 0 : Math.sin(Math.PI * age); seatSee = 1;
        if (tuck <= 0 && news > 0) { // the button swells a little, and arrows run down through it
            double k = 1 + Math.round(0.1 * news * 50) / 50.0; // in steps, so the dial's picture is kept p = Dial.small(p, bx * (1 - k), by * (1 - k), k);
            seatSee = Math.max(0, Math.min(1, Math.max(1 - age / 0.12, (age - 0.8) / 0.2)));
        }
        if (tuck > 0) {
            line(p, lit, c, q * ease(tuck));
            if (tuck >= 1) return;
            a *= 1 - ease(tuck); final int s = side(); double go = ease(tuck) * 40, x = bx, y = by;
            bx += s == 0 ? -go : s == 1 ? go : 0; by += s == 2 ? -go : s == 3 ? go : 0;
            button(p, most, lit, c, a, r, now); bx = x; by = y;
        } else button(p, most, lit, c, a, r, now);
        if (tuck <= 0 && news > 0) for (int j = 0; j < 2; j++) {
            double f = (age * 2.2 + j * 0.5) % 1, y = by - 20 + 40 * f, s = (1 - seatSee) * Math.sin(Math.PI * f) * q; double[] v = { bx - 13, y - 6, bx, y + 7, bx + 13, y - 6 };
            int col = bright(theme) && look == GAUGES && back == 0 ? ink(theme) : fill[who] == 0 ? 0xffffffff : shade(fill[who], heats[who].steps);
            if (back > 0) p.path(v, false, 10, see(0x80000000, s)); p.path(v, false, 6, see(col, s));
        }
        double hold = held && !moved && !fired && favourite ? (now - pressedAt - 350) / 650.0 : 0;
        if (hold > 0) { p.arc(bx, by, BALL / 2 + 6, 7, 0, 360, see(0x66000000, q)); p.arc(bx, by, BALL / 2 + 6, 4, -90, 360 * Math.min(1, hold), see(0xffffffff, q)); }
    }
    private double news;
    /** a few words next to the button */
    private void bubble(Pen p, long now, double q) {
        double t = now - bubbleAt, a = q * Math.max(0, Math.min(1, Math.min(t / 180, (bubbleFor - t) / 260))); double[] b = bubbleBox(); String[] s = bubble.split("\n"); double r = s.length > 1 ? 26 : b[3] / 2;
        shadow(p, b[0], b[1], b[2], b[3], r, a);
        p.box(b[0], b[1], b[2], b[3], r, see(0xff000000 | plate(), 0.96 * a)); p.rim(b[0] + 1, b[1] + 1, b[2] - 2, b[3] - 2, r - 1, 2, see(glow(), 0.5 * a), see(glow(), 0.25 * a));
        for (int i = 0; i < s.length; i++) p.text(s[i], b[0] + b[2] / 2, b[1] + 38 + i * 30, 23, i == 0 ? Pen.BOLD : Pen.REGULAR, Pen.CENTER, see(i == 0 ? TEXT : 0xffc9ced6, a));
    }
    /** minimal: grey while everything's off, the level's colour when something's on */
    private void line(Pen p, double lit, int c, double q) {
        int s = side(); boolean down = held && slim; double thick = down ? 11 : 5, len = (down ? 76 : 64) + 34 * news;
        double w = s < 0 ? down ? 26 : 18 : s < 2 ? thick : len, h = s < 0 ? w : s < 2 ? len : thick, off = 3; // CarPlay leaves about 11 empty at its edges, and the line fits in there
        double x = s == 0 ? off : s == 1 ? W - off - w : bx - w / 2, y = s == 2 ? off : s == 3 ? H - off - h : by - h / 2, r = Math.min(w, h) / 2;
        p.box(x - 2, y - 2, w + 4, h + 4, r + 2, see(0x59000000, q));
        p.box(x, y, w, h, r, see(mix(0xffd4d5da, c, lit), q * (down ? 1 : 0.45 + 0.45 * lit)));
    }
    private void button(Pen p, int most, double lit, int c, double a, double r, long now) {
        boolean wheel = most == 1 && heats[0].shown() == 0 && heats[2].shown() == 0; double move = lit > 0 && !calm ? now / 300.0 * Math.signum(-fill[most]) : 0;
        if (back == 0) shadow(p, bx - r, by - r, BALL, BALL, r, a);
        if (back == 0 && look == GAUGES) { ball(p, most, lit, c, a, now); return; }
        if (back < 2) {
            int base = back == 1 ? see(theme == 0 && look != OEM ? 0xff0c0d10 : plate(), pressed == 20 || held ? 0.62 : 0.38) : pressed == 20 || held ? mix(plate(), 0xffffffff, 0.12) : plate();
            p.box(bx - r, by - r, BALL, BALL, r, see(base, a));
            if (back == 1 || theme > 0 || look == OEM) p.arc(bx, by, r - 1.5, 2, 0, 360, see(back == 1 && theme == 0 && look != OEM ? 0xffffffff : glow(), (back == 1 ? 0.4 : 0.6) * (1 - lit) * a));
        }
        if (lit > 0 && back < 2) {
            p.disc(bx, by, r, bx, by + r * 0.5, r * 1.3, new float[] { 0, 1 }, new int[] { see(c, 0.36 * lit * a), see(c, 0) });
            int n = heats[most].steps; double gap = n == 1 ? 0 : 22, sweep = 360.0 / n - gap;
            for (int s = 0; s < n; s++) { double on = Math.abs(fill[most]) - s; p.arc(bx, by, r - 4.5, 5, -90 + gap / 2 + s * 360.0 / n, sweep, back == 1 ? see(on > 0 ? c : 0x59ffffff, a) : see(mix(groove(), c, on), a)); }
        }
        // the seat is made of pieces that overlap, so it rests by getting greyer, not by letting things through
        double rest = idle * (lit > 0 ? 0.12 : 0.4), full = a / (1 - rest);
        double size = back == 2 ? 70 : 46; int ink = mix(back > 0 && lit <= 0 ? 0xffffffff : c, back > 0 ? 0xff7d828c : plate(), rest);
        if (back > 0) edge(p, wheel, bx, by, size, move, a * seatSee);
        if (wheel) wheel(p, bx, by, size, see(ink, full * seatSee)); else seat(p, bx + 1, by, size, see(ink, full * seatSee), see(ink, (back > 0 ? 0.7 : 0.35) * full * seatSee), most < 0 ? 0 : 3, move);
    }

    /** a dark edge around a seat or a wheel, so it can be seen on a light map too */
    private static void edge(Pen p, boolean wheel, double cx, double cy, double size, double move, double q) {
        int dark = see(0x66000000, q);
        for (int k = 0; k < 8; k++) {
            double x = cx + Math.cos(k * Math.PI / 4) * size * 0.045, y = cy + 1 + Math.sin(k * Math.PI / 4) * size * 0.045;
            if (wheel) wheel(p, x, y, size, dark); else seat(p, x + 1, y, size, dark, dark, 3, move);
        }
    }
    private void backdrop(Pen p, double[] b, double round, double q) {
        double all = q; if (behind == 0) shadow(p, b[0], b[1], b[2], b[3], round, q);
        if (behind == 1) q *= 0.5;
        if (behind == 2) { }
        else if (theme > 0) Dial.card(p, Dial.THEMES[theme - 1], q, b[0], b[1], b[2], b[3], round);
        else if (look == OEM) { p.fade(b[0], b[1], b[2], b[3], round, see(0xfa1a2a45, q), see(0xfa0a111e, q)); p.rim(b[0] + 1, b[1] + 1, b[2] - 2, b[3] - 2, round - 1, 2, see(0x66a9c4ea, q), see(0x1fa9c4ea, q)); }
        else p.box(b[0], b[1], b[2], b[3], round, see(BASE, q));
        q = all; if (behind == 1 && theme == 0) p.rim(b[0] + 1, b[1] + 1, b[2] - 2, b[3] - 2, round - 1, 2, see(0x59ffffff, q), see(0x26ffffff, q));
    }
    /** temperature and fan: less on the left, more on the right */
    void climate(Pen p, double x, double y, double w, long now, double q) {
        backdrop(p, new double[] { x, y, w, 84 }, look == OEM ? 22 : 42, q);
        for (int i = 0; i < 3; i++) if (air[i].here) {
            double[] c = cap(i, x, y); Heat h = air[i]; double cx = c[0] + c[2] / 2, cy = c[1] + c[3] / 2, r = look == OEM ? 14 : c[3] / 2; boolean no = now - h.refusedAt < 1800;
            p.box(c[0], c[1], c[2], c[3], r, see(well(false), q));
            for (int k = 0; k < 2; k++) {
                double mx = k == 0 ? c[0] + 31 : c[0] + c[2] - 31; int col = i == 1 ? 0xffe4e7ec : k == 0 ? COOL[1] : WARM[1];
                if (pressed == 30 + i * 2 + k) p.box(mx - 27, cy - 27, 54, 54, r - 4, see(0x33ffffff, q));
                p.line(mx - 10, cy, mx + 10, cy, 4.5, see(col, q)); if (k == 1) p.line(mx, cy - 10, mx, cy + 10, 4.5, see(col, q));
            }
            p.text(value(i), cx, cy + 5, 26, Pen.BOLD, Pen.CENTER, see(TEXT, q));
            p.text(no ? "No" : i == 1 ? "Fan" : i == 0 ? "Driver" : "Pass.", cx, cy + 23, 15, Pen.REGULAR, Pen.CENTER, see(no ? 0xffff6f61 : 0xffb4bac4, q));
        }
    }
    private void panel(Pen p, long now, double q) {
        double[] b = panel(); double round = look == OEM ? 22 : look == GAUGES ? 40 : 44;
        if (behind > 0) p = new Edged(p);
        backdrop(p, b, round, q);
        if (airs() > 0) { double[] s = strip(); climate(p, s[0], s[1], s[2], now, q); }
        for (int i = 0; i < 5; i++) if (heats[i].here) {
            Heat h = heats[i]; double[] s = spot(i); boolean no = now - h.refusedAt < 1800;
            double shake = no ? Math.sin((now - h.refusedAt) / 28.0) * 8 * Math.max(0, 1 - (now - h.refusedAt) / 450.0) : 0; s[0] += shake;
            double beat = h.waiting() ? 0.72 + 0.28 * Math.sin(now / 90.0) : 1;
            if (look == SLIDERS) slider(p, h, i, s, now, q, beat, no); else if (look == GAUGES) gauge(p, h, i, s, now, q, beat, no); else if (look == RINGS) ring(p, h, i, s, now, q, beat, no); else if (look == OEM) oem(p, h, i, s, now, q, beat, no); else cabin(p, h, i, s, now, q, beat, no);
            if (h.cools) swap(p, h, swap(i), q);
        }
        boolean any = false; for (Heat h : heats) any |= h.here && h.shown() != 0;
        double[] o = off(); double r = Math.min(o[2], o[3]) / 2;
        int dead = theme == 0 && look != OEM ? 0xff5b5c63 : mix(plate(), 0xffffffff, 0.36);
        if (look == OEM) {
            if (pressed == 5) p.box(o[0], o[1], o[2], o[3], 14, see(0x1fffffff, q));
            if (behind > 0) for (int k = 0; k < 8; k++) power(p, o[0] + o[2] / 2 + Math.cos(k * Math.PI / 4) * 2.6, o[1] + 66 + Math.sin(k * Math.PI / 4) * 2.6, 54, see(0x66000000, q));
            power(p, o[0] + o[2] / 2, o[1] + 66, 54, see(any ? TEXT : dead, q)); p.text("All off", o[0] + o[2] / 2, o[1] + 138, 22, Pen.BOLD, Pen.CENTER, see(any ? TEXT : dead, q)); return;
        }
        if (behind > 0) dead = mix(dead, 0xffffffff, 0.2);
        p.box(o[0], o[1], o[2], o[3], r, see(well(pressed == 5), q));
        if (look == CABIN) { power(p, o[0] + 42, o[1] + o[3] / 2, 32, see(any ? TEXT : dead, q)); p.text("All off", o[0] + 72, o[1] + o[3] / 2 + 8.5, 24, Pen.BOLD, Pen.LEFT, see(any ? TEXT : dead, q)); }
        else { power(p, o[0] + r, o[1] + r, 38, see(any ? TEXT : dead, q)); p.text("All off", o[0] + r, o[1] + o[3] + 32, 21, Pen.REGULAR, Pen.CENTER, see(any ? 0xffd4d5da : dead, q)); }
    }
    private static String word(Heat h, boolean no) { return no ? "Car said no" : h.word(); }

    /** a column that fills up: tap for the next level, or slide it */
    private void slider(Pen p, Heat h, int i, double[] s, long now, double q, double beat, boolean no) {
        double x = s[0], y = s[1], w = s[2], t = s[3], v = Math.abs(fill[i]) / h.steps, r = 38; int c = shade(fill[i], h.steps);
        p.box(x, y, w, t, r, see(well(pressed == i), q));
        if (v > 0.01) {
            double f = Math.max(t * v, 1), d = Math.min(r, t - f);        // a flat top until it's nearly full
            double[] a = half(x, y + t - f, w, f, Math.max(0, r - Math.max(0, t - f)), r);
            p.shape(a, see(mix(c, 0xffffffff, 0.14), q * beat), see(c, q * beat));
        }
        for (int k = 1; k < h.steps; k++) p.box(x + w / 2 - 15, y + t - t * k / h.steps - 2, 30, 4, 2, see(v * h.steps > k + 0.5 ? 0x33000000 : 0x2effffff, q));
        boolean over = v * t > 40; int ink = over ? 0xff1a1206 : OFFICON;
        if (h.what == Heat.WHEEL) wheel(p, x + w / 2, y + t - 39, 50, see(ink, q)); else seat(p, x + w / 2 + 1, y + t - 39, 52, see(ink, q), air(h, ink, over ? 1 : 0, q), Math.abs(h.shown()) * 3 / h.steps, h.shown() == 0 ? 0 : now / 300.0);
        p.text(h.name(), x + w / 2, y + t + 30, 22, Pen.BOLD, Pen.CENTER, see(TEXT, q));
        p.text(i == sliding ? wordOf(h, slid) : word(h, no), x + w / 2, y + t + 55, 19, Pen.REGULAR, Pen.CENTER, see(no ? 0xffff6f61 : DIM, q));
    }
    static String wordOf(Heat h, int v) { v = Math.abs(v); return v == 0 ? "Off" : h.steps == 1 ? "On" : v == h.steps ? "High" : v == 1 ? "Low" : "Medium"; }
    /** a box with its own roundness at the top and at the bottom */
    private static double[] half(double x, double y, double w, double h, double top, double bottom) {
        int n = 9; double[] v = new double[n * 8]; int j = 0; double b = Math.min(bottom, w / 2);
        // where the bottom corners are higher than the fill itself they still have to follow the column's edge
        for (int c = 0; c < 4; c++) for (int k = 0; k < n; k++) {
            double a = Math.toRadians(c * 90 + 90.0 * k / (n - 1)), r = c < 2 ? b : Math.min(top, w / 2);
            double px = (c == 0 || c == 3 ? x + w - r : x + r) + Math.cos(a) * r, py = (c < 2 ? y + h - r : y + r) + Math.sin(a) * r;
            v[j++] = px; v[j++] = Math.max(y, py);
        }
        return v;
    }

    /** a round button with its level around it */
    private void ring(Pen p, Heat h, int i, double[] s, long now, double q, double beat, boolean no) {
        double cx = s[0] + s[2] / 2, cy = s[1] + 66, r = 64, a = Math.abs(fill[i]), lit = Math.min(1, a); int c = shade(fill[i], h.steps);
        p.box(cx - 53, cy - 53, 106, 106, 53, see(well(pressed == i), q));
        if (lit > 0) p.box(cx - 53, cy - 53, 106, 106, 53, see(c, lit * q * beat));
        double gap = h.steps == 1 ? 0 : 16, sweep = 360.0 / h.steps - gap;
        for (int k = 0; k < h.steps; k++) p.arc(cx, cy, r, 7, -90 + gap / 2 + k * 360.0 / h.steps, sweep, see(mix(groove(), c, a - k), q));
        int ink = mix(OFFICON, 0xff1a1206, lit);
        if (h.what == Heat.WHEEL) wheel(p, cx, cy, 56, see(ink, q)); else seat(p, cx + 1, cy, 60, see(ink, q), air(h, ink, lit, q), Math.abs(h.shown()) * 3 / h.steps, h.shown() == 0 ? 0 : now / 300.0);
        p.text(h.name(), cx, cy + 102, 22, Pen.BOLD, Pen.CENTER, see(TEXT, q));
        p.text(word(h, no), cx, cy + 127, 19, Pen.REGULAR, Pen.CENTER, see(no ? 0xffff6f61 : DIM, q));
    }

    // ---- the theme's colours; 0 has its own
    private int plate() { return theme == 0 ? look == OEM ? 0xff14213a : 0xff1b1c20 : Dial.plate(Dial.THEMES[theme - 1]); }
    private int glow() { return theme == 0 ? look == OEM ? 0xff5f8fd0 : 0xff8b8d96 : Dial.accent(Dial.THEMES[theme - 1]); }
    /** what's sunk into the panel, plain or while a finger is on it */
    private int well(boolean down) { return theme == 0 && look != OEM ? down ? 0xff3a3b41 : WELL : mix(mix(plate(), glow(), 0.2), 0xffffffff, down ? 0.16 : 0.05); }
    private int groove() { return theme == 0 && look != OEM ? 0xff3c3d43 : mix(mix(plate(), glow(), 0.34), 0xffffffff, 0.06); }
    static boolean bright(int theme) { return theme > 0 && Dial.bright(Dial.THEMES[theme - 1]); }
    static int ink(int theme) { return theme > 0 ? Dial.ink(Dial.THEMES[theme - 1]) : 0xffffffff; }
    static void face(Pen p, int theme, double q, double x, double y, double z) {
        if (theme > 0) { Dial.face(p, Dial.THEMES[theme - 1], q, x, y, z); return; }
        double r = z / 2; p.box(x - r, y - r, z, z, r, see(0xff24252a, q)); p.arc(x, y, r - z * 0.012, z * 0.014, 0, 360, see(0xff565861, q));
        for (int i = 0; i < 11; i++) { double a = Math.toRadians(135 + i * 27), s = Math.sin(a), c = Math.cos(a); p.line(x + c * z * 0.44, y + s * z * 0.44, x + c * z * 0.475, y + s * z * 0.475, z * 0.012, see(0xff9a9ca3, q)); }
        p.box(x - z * 0.32, y - z * 0.32, z * 0.64, z * 0.64, z * 0.32, see(0xff17181c, q));
    }
    /** the level on one of Hybrid Coach's dials: a groove, the lit steps in it and the needle at their end */
    static void level(Pen p, double cx, double cy, double size, double v, int steps, int c, double q) {
        double r = size * Dial.TRACK, w = size * 0.075, a = Math.abs(v), gap = steps == 1 ? 0 : 9, each = (270 - gap * (steps - 1)) / steps;
        for (int k = 0; k < steps; k++) {
            double from = 135 + k * (each + gap), part = Math.max(0, Math.min(1, a - k));
            p.arc(cx, cy, r, w, from, each, see(0xd0070a10, q));
            if (part > 0.02) { p.arc(cx, cy, r, w * 1.9, from, each * part, see(c, 0.22 * q)); p.arc(cx, cy, r, w * 0.82, from, each * part, see(c, q)); }
        }
        double at = Math.toRadians(135 + (a <= 0 ? 0 : Math.min(270, Math.ceil(a - 0.001) * gap - gap + a * each))), x = Math.cos(at), y = Math.sin(at);
        p.line(cx + x * (r - w * 1.25), cy + y * (r - w * 1.25), cx + x * (r + w * 0.7), cy + y * (r + w * 0.7), size * 0.024, see(0xffffffff, q));
    }
    private void gauge(Pen p, Heat h, int i, double[] s, long now, double q, double beat, boolean no) {
        double z = dial(), cx = s[0] + s[2] / 2, cy = s[1] + z / 2, lit = Math.min(1, Math.abs(fill[i])); int c = shade(fill[i], h.steps), ink = ink(theme);
        face(p, theme, q, cx, cy, z);
        if (lit > 0) p.disc(cx, cy, z * 0.33, cx, cy, z * 0.33, new float[] { 0, 1 }, new int[] { see(c, (bright(theme) ? 0.5 : 0.34) * lit * q * beat), see(c, 0) });
        level(p, cx, cy, z, fill[i], h.steps, c, q * beat);
        int k = bright(theme) ? ink : mix(ink, c, lit * 0.85);
        if (h.what == Heat.WHEEL) wheel(p, cx, cy - z * 0.055, z * 0.30, see(k, q)); else seat(p, cx + 1, cy - z * 0.055, z * 0.33, see(k, q), air(h, k, lit, q), Math.abs(h.shown()) * 3 / h.steps, h.shown() == 0 ? 0 : now / 300.0);
        p.text(no ? "No" : h.word(), cx, cy + z * 0.235, z * 0.105, Pen.BOLD, Pen.CENTER, see(no ? 0xffff6f61 : ink, q));
        p.text(no ? "Car said no" : h.name(), cx, s[1] + z + 27, 22, Pen.BOLD, Pen.CENTER, see(no ? 0xffff6f61 : TEXT, q));
    }
    private void ball(Pen p, int most, double lit, int c, double a, long now) {
        double rest = idle * (lit > 0 ? 0.12 : 0.4), full = a / (1 - rest); int ink = mix(bright(theme) ? ink(theme) : lit > 0 ? c : 0xffffffff, bright(theme) ? 0xffffffff : plate(), rest);
        face(p, theme, a, bx, by, BALL);
        level(p, bx, by, BALL, most < 0 ? 0 : fill[most], most < 0 ? 3 : heats[most].steps, c, a);
        boolean wheel = most == 1 && heats[0].shown() == 0 && heats[2].shown() == 0;
        if (wheel) wheel(p, bx, by, 34, see(ink, full * seatSee)); else seat(p, bx + 1, by, 36, see(ink, full * seatSee), see(ink, 0.35 * full * seatSee), most < 0 ? 0 : 3, lit > 0 && !calm ? now / 300.0 * Math.signum(-fill[most]) : 0);
    }

    /** the cabin from above: tap the seat itself */
    private void cabin(Pen p, Heat h, int i, double[] s, long now, double q, double beat, boolean no) {
        double x = s[0], y = s[1], w = s[2], t = s[3], cx = x + w / 2, a = Math.abs(fill[i]), lit = Math.min(1, a); int c = shade(fill[i], h.steps), down = mix(well(pressed == i), 0xffffffff, 0.05);
        if (h.what == Heat.WHEEL) {
            p.arc(cx, y + 92, 74, 17, 197, 146, see(mix(down, c, lit * beat), q));
            p.text(no ? "Car said no" : h.shown() == 0 ? "Wheel" : "Wheel on", cx, y + 74, 21, Pen.BOLD, Pen.CENTER, see(h.shown() == 0 ? DIM : TEXT, q));
            return;
        }
        int back = mix(down, mix(c, 0xff000000, 0.28), lit * beat), pad = mix(down, c, lit * beat), hi = mix(pad, 0xffffffff, 0.10 + 0.08 * lit);
        if (lit > 0) p.disc(cx, y + t / 2, w * 0.62, cx, y + t / 2, w * 0.62, new float[] { 0, 1 }, new int[] { see(c, 0.30 * lit * q), see(c, 0) });
        p.box(cx - 78, y + 14, 24, t - 56, 12, see(back, q)); p.box(cx + 54, y + 14, 24, t - 56, 12, see(back, q));  // the sides
        p.fade(cx - 62, y + 4, 124, t - 46, 30, see(hi, q), see(pad, q));                                             // the cushion
        p.fade(cx - 74, y + t - 58, 148, 42, 21, see(mix(back, 0xffffffff, 0.10), q), see(back, q));                  // the backrest
        p.box(cx - 32, y + t - 13, 64, 15, 7.5, see(back, q));                                                        // the headrest
        int ink = mix(TEXT, 0xff1a1206, lit); double my = y + 4 + (t - 62) / 2;
        p.text(h.name(), cx, my + 1, 21, Pen.BOLD, Pen.CENTER, see(ink, q));
        p.text(no ? "Car said no" : h.word(), cx, my + 25, 19, Pen.REGULAR, Pen.CENTER, see(ink, 0.8 * q));
        double full = h.steps * 24 + (h.steps - 1) * 6;
        for (int k = 0; k < h.steps; k++) p.box(cx - full / 2 + k * 30, y + t - 40, 24, 6, 3, see(lit > 0 ? mix(0x40ffffff, 0xff1a1206, a - k) : mode(h), q));
    }

    /** both sides always wear their own colour, orange and blue; the one in use is filled */
    private void swap(Pen p, Heat h, double[] r, double q) {
        double half = r[2] / 2 - 2, size = r[2] < 146 ? 20 : 22;
        for (int k = 0; k < 2; k++) {
            boolean cool = k == 1, on = h.cooling == cool; int c = cool ? COOL[1] : WARM[1]; double x = r[0] + k * (half + 4), round = 20;
            p.box(x, r[1], half, r[3], round, see(on ? c : mix(plate(), c, 0.22), q));
            if (!on) p.rim(x + 1, r[1] + 1, half - 2, r[3] - 2, round - 1, 2, see(c, 0.55 * q), see(c, 0.55 * q));
            p.text(cool ? "Cool" : "Heat", x + half / 2, r[1] + r[3] / 2 + size * 0.36, size, Pen.BOLD, Pen.CENTER, see(on ? cool ? 0xff05131f : 0xff1a1206 : mix(c, 0xffffffff, 0.25), q));
        }
    }
    /** the way the car's own screens do it: flat tiles, the seat, and its level in bars under it */
    private void oem(Pen p, Heat h, int i, double[] s, long now, double q, double beat, boolean no) {
        double x = s[0], y = s[1], w = s[2], cx = x + w / 2, a = Math.abs(fill[i]), lit = Math.min(1, a); int c = shade(fill[i], h.steps), ink = mix(0xffe8ecf2, c, lit);
        if (pressed == i) p.box(x + 4, y, w - 8, s[3], 14, see(0x1fffffff, q));
        if (lit > 0) p.fade(x + 4, y, w - 8, s[3], 14, see(c, 0), see(c, 0.24 * lit * q * beat));
        p.line(x + w, y + 26, x + w, y + s[3] - 26, 2, see(0x26ffffff, q));
        if (behind > 0) edge(p, h.what == Heat.WHEEL, h.what == Heat.WHEEL ? cx : cx + 1, y + 66, h.what == Heat.WHEEL ? 78 : 84, h.shown() == 0 ? 0 : now / 300.0, q);
        if (h.what == Heat.WHEEL) wheel(p, cx, y + 66, 78, see(ink, q)); else seat(p, cx + 2, y + 66, 84, see(ink, q), air(h, ink, lit, q), Math.abs(h.shown()) * 3 / h.steps, h.shown() == 0 ? 0 : now / 300.0);
        p.text(no ? "Car said no" : h.name(), cx, y + 138, 22, Pen.BOLD, Pen.CENTER, see(no ? 0xffff6f61 : TEXT, q));
        double full = h.steps * 28 + (h.steps - 1) * 7;
        for (int k = 0; k < h.steps; k++) p.box(cx - full / 2 + k * 35, y + 162, 28, 8, 4, see(mix(groove(), c, a - k), q));
    }
    /** what a tap will do while it's off: orange for heat, blue for cooling */
    private static int mode(Heat h) { return h.cools && h.cooling ? COOL[1] : WARM[1]; }
    private static int air(Heat h, int ink, double lit, double q) { return see(mix(mode(h), ink, lit), (0.95 - 0.63 * lit) * q); }
}
