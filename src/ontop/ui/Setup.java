package ontop.ui;

import coach.ui.Dial;
import coach.ui.Pen;
import static ontop.ui.Shapes.*;

/** The app itself: one page with every choice on it, and a small screen that shows what they do. */
public final class Setup {
    private static final int BLUE = 0xff2f7df6, CARD = 0xff15181d, CARD2 = 0xff1f242b, TEXT = 0xffffffff, DIM = 0xff98a2b0, EDGE = 0xff2b323c;
    private static final String[] WHERE = { "Everywhere", "CarPlay only", "Off" }, PANELS = { "Solid", "See-through", "Clear" }, SIDES = { "Left side", "Right side" }, BUTTONS = { "Solid", "See-through", "Seat only", "Minimal" };
    private static final String[][] SAY = { { "The easiest one to see.", "Drag it anywhere." }, { "You can see the map through it.", "Drag it anywhere." }, { "Just the seat, nothing behind it.", "Drag it anywhere." }, { "A thin line at the edge.", "Hold it for a moment to move it." } };
    /** the page is always 1920 wide; how high it is depends on what the car's own bar leaves of the screen */
    public static final double LOW = 624;
    private static final double PX = 40, PY = 88, T = 88, EW = 940, EX = 1030; // T: under the title. EW, EX: the second page's two columns
    private double H, K, PW, PH, RX, LX, RW, cardY, cardH, air; // RX: the names of the rows, LX and RW: the rows
    { high(LOW); }
    public void high(double h) {
        if (Math.abs(h - H) < 0.5) return;
        H = h; double more = Math.max(0, h - LOW);
        PH = 316 + Math.min(36, more * 0.4); K = PH / Dock.H; PW = Dock.W * K; RX = PX + PW + 46; LX = RX + 196; RW = 1880 - LX;
        air = Math.min(22, more * 0.1); cardH = 156 + Math.min(44, more * 0.3);
        double room = h - 16 - cardH - (PY + PH + 48); cardY = PY + PH + 48 + room * (more > 150 ? 0.4 : 1);
    }
    private double rowAt(int i) { return T + i * (68 + air) + (i > 1 ? 40 : 0); }
    private double line(int k) { return T + 106 + k * (66 + Math.min(air, 12)); }
    /** the middle of what box says, for tests */
    public double[] middle(int id) { double[] b = box(id); return new double[] { b[0] + b[2] / 2, b[1] + b[3] / 2 }; }
    private final Dock dock, demo = new Dock(new Dock.Car() { @Override public void heat(int what, int level) { } });
    /** plays the car turning a seat down, over and over */
    private final Dock low = new Dock(new Dock.Car() { @Override public void heat(int what, int level) { } });
    private long round = -1; private int step;
    /** what's behind the version number: the car's own answers */
    public interface Check { String[] lines(); }
    public Check check;
    private final Runnable changed;
    private static final String NONE = "No heated seats found yet. Is the car on?";
    private final String version;
    private long since = -1;
    private int pressed = -1;

    public Setup(Dock dock, String version, Runnable changed) { this.dock = dock; this.version = version; this.changed = changed; }

    /** 0-2 where, 10-13 button, 20-24 look, 30-39 theme, 40-41 the wheel's side, 50-52 behind the popup, 60-61 the pages; on the second page 70 favourite, 72 what's on now, 73 the tip, 80-84 heat, 90-94 cool, 100 + 10 * seat + level: x, y, w, h */
    private double[] box(int id) {
        if (id == 60 || id == 61) return new double[] { 310 + (id - 60) * 170, 16, 170, 58 };
        if (id == 62) return new double[] { 1560, 12, 320, 66 };
        if (id == 70) return new double[] { PX + EW - 140, T + 16, 110, 60 };
        if (id == 72) return new double[] { PX + 30, H - 94, 330, 60 };
        if (id == 73) return new double[] { EX + 30, H - 94, 330, 60 };
        if (id >= 80) {
            int i = id >= 100 ? (id - 100) / 10 : id % 10, k = 0; for (int j = 0; j < i; j++) if (dock.heats[j].here) k++;
            double y = line(k), w = 480.0 / 4;
            return id < 100 ? new double[] { PX + 180 + (id < 90 ? 0 : 112), y, 108, 56 } : new double[] { PX + 430 + (id % 10) * w, y, w, 56 };
        }
        if (id < 10) return new double[] { LX + id * (RW / 3), rowAt(0), RW / 3, 60 };
        if (id < 20) return new double[] { LX + (id - 10) * (RW / 4), rowAt(1), RW / 4, 60 };
        if (id < 30) return new double[] { PX + (id - 20) * 148, cardY, 138, cardH };
        if (id >= 50) return new double[] { LX + (id - 50) * (RW / 3), rowAt(2), RW / 3, 60 };
        if (id >= 40) return new double[] { LX + (id - 40) * (RW / 2), rowAt(3), RW / 2, 60 };
        return new double[] { 796 + (id - 30) * 108.5, cardY, 107, cardH };
    }
    private int page;
    private final boolean[] cool = new boolean[5];
    private int[] ids() {
        if (page == 0) return IDS;
        if (page == 2) return new int[] { 60, 61, 62 };
        java.util.ArrayList<Integer> v = new java.util.ArrayList<Integer>(); v.add(60); v.add(61); v.add(62); v.add(70); v.add(73);
        if (dock.favourite) { v.add(72); for (int i = 0; i < 5; i++) if (dock.heats[i].here) { if (dock.heats[i].cools) { v.add(80 + i); v.add(90 + i); } for (int l = 0; l <= dock.heats[i].steps; l++) v.add(100 + 10 * i + l); } }
        int[] a = new int[v.size()]; for (int i = 0; i < a.length; i++) a[i] = v.get(i); return a;
    }
    private boolean cooled(int i) { return dock.heats[i].cools && (dock.fav[i] < 0 || dock.fav[i] == 0 && cool[i]); }
    private int favourite(int i) { return Math.min(dock.heats[i].steps, dock.fav[i] < 0 && !dock.heats[i].cools ? 0 : Math.abs(dock.fav[i])); }
    private static final int[] IDS = { 60, 61, 62, 0, 1, 2, 10, 11, 12, 13, 20, 21, 22, 23, 24, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 50, 51, 52 };
    private boolean chosen(int id) { return id < 10 ? dock.where == id : id < 20 ? button() == id - 10 : id < 30 ? dock.look == id - 20 : id < 40 ? dock.theme == id - 30 : id < 50 ? dock.right == (id == 41) : dock.behind == id - 50; }
    private long toldAt = -9999;
    private int button() { return dock.quiet ? 3 : dock.back; }

    public boolean down(double x, double y) { pressed = -1; for (int id : ids()) { double[] b = box(id); if (x >= b[0] && x < b[0] + b[2] && y >= b[1] && y < b[1] + b[3]) pressed = id; } return pressed >= 0; }
    public void up(double x, double y, long now) {
        int id = pressed; pressed = -1; if (id < 0) return;
        double[] b = box(id); if (x < b[0] - 20 || x > b[0] + b[2] + 20 || y < b[1] - 20 || y > b[1] + b[3] + 20) return;
        if (id < 10) dock.where = id; else if (id < 20) { dock.quiet = id == 13; if (id < 13) dock.back = id - 10; } else if (id < 30) dock.look = id - 20; else if (id < 40) dock.theme = id - 30; else if (id < 50) dock.flip(id == 41); else dock.behind = id - 50;
        if (id >= 60) {
            if (id == 62) page = page == 2 ? 0 : 2;
            else if (id < 70) page = id - 60;
            else if (id == 70) dock.favourite = !dock.favourite;
            else if (id == 72) for (int i = 0; i < 5; i++) { dock.fav[i] = dock.heats[i].here ? dock.heats[i].shown() : dock.fav[i]; cool[i] = dock.fav[i] < 0; }
            else if (id == 73) { dock.seen = 0; toldAt = now; }
            else if (id < 100) { int i = id % 10; cool[i] = id >= 90; dock.fav[i] = cool[i] ? -Math.abs(dock.fav[i]) : Math.abs(dock.fav[i]); }
            else { int i = (id - 100) / 10, l = id % 10; boolean c = cooled(i); dock.fav[i] = c ? -l : l; cool[i] = c; }
            changed.run(); return;
        }
        since = id >= 10 && id < 20 ? now - 4200 : now; // a button is seen best with the panel away
        changed.run();
    }
    public void tick(long now) {
        if (since < 0) since = now;
        if (page == 1) {
            low.seen = 3; low.theme = dock.theme; low.look = dock.look; low.back = dock.back;
            for (int i = 1; i < 5; i++) low.heats[i].here = false;
            long at = round < 0 ? 99999 : now - round;
            if (at > 6400) { round = now; step = 0; low.heats[0].heard(3, now); }
            else if (at > 1600 && step == 0) { step = 1; low.aged(0); low.heats[0].heard(2, now); }
            low.tick(now);
        } else round = -1;
        boolean any = false;
        for (int i = 0; i < 5; i++) { Heat a = dock.heats[i], b = demo.heats[i]; b.here = a.here; b.cools = a.cools; b.steps = a.steps; any |= a.here; int v = i == 0 ? a.steps : i == 1 ? 1 : i == 2 ? a.cools ? -2 : 1 : 0; if (b.says != v) b.heard(v, now); }
        demo.still = true;
        demo.look = dock.look; demo.theme = dock.theme; demo.quiet = dock.quiet; demo.back = dock.back; demo.behind = dock.behind; demo.flip(dock.right); demo.hidden = dock.where == 2;
        demo.show(any && (now - since) % 7600 < 4200, now); demo.tick(now);
    }

    public void draw(Pen p, long now) {
        p.fade(0, 0, Dock.W, H, 0, 0xff0e1116, 0xff07090c);
        p.text("Quick Seats", PX, 59, 42, Pen.BOLD, Pen.LEFT, TEXT);
        p.text(version, Dock.W - 40, 53, 22, Pen.REGULAR, Pen.RIGHT, 0xff5b6470);
        double[] tabs = box(60); p.box(tabs[0], tabs[1], tabs[2] * 2, tabs[3], 29, CARD2);
        for (int i = 0; i < 2; i++) { double[] b = box(60 + i); if (page == i || pressed == 60 + i) p.box(b[0] + 5, b[1] + 5, b[2] - 10, b[3] - 10, 24, page == i ? BLUE : 0xff2f3742); p.text(i == 0 ? "Style" : "Extras", b[0] + b[2] / 2, b[1] + 37, 24, Pen.BOLD, Pen.CENTER, page == i ? TEXT : 0xffc3cad4); }
        if (page == 1) { extras(p, now); return; }
        if (page == 2) {
            card(p, new double[] { PX, T, 1840, H - 16 - T }, false, false);
            p.text("What the car says", PX + 30, T + 48, 32, Pen.BOLD, Pen.LEFT, TEXT); p.text("If something doesn't work, a photo of this page helps to find out why.", PX + 30, T + 86, 23, Pen.REGULAR, Pen.LEFT, DIM);
            double y = T + 130;
            for (String s : check == null ? new String[] { "Nothing here in the simulator" } : check.lines()) {
                while (s.length() > 0) {
                    int n = s.length(); while (n > 20 && p.width(s.substring(0, n), 24, Pen.REGULAR) > 1780) n--;
                    if (n < s.length()) { int k = s.lastIndexOf(' ', n); if (k > 40) n = k; }
                    p.text(s.substring(0, n), PX + 30, y, 24, Pen.REGULAR, Pen.LEFT, 0xffd4dae2); s = s.substring(n).trim(); y += 32;
                }
                y += 6;
            }
            return;
        }
        // the small screen
        p.fade(PX, PY, PW, PH, 30, 0xff202836, 0xff161c26);
        int road = 0xff34455a;
        p.line(PX + 90, PY + 30, PX + 130, PY + PH - 20, 12, road); p.line(PX + 25, PY + 215, PX + PW - 25, PY + 205, 14, road); p.line(PX + 600, PY + 25, PX + 640, PY + PH - 20, 12, road);
        p.line(PX + 330, PY + PH - 25, PX + 330, PY + 211, 9, 0xff38a3ff); p.line(PX + 330, PY + 211, PX + 618, PY + 207, 9, 0xff38a3ff); p.line(PX + 618, PY + 207, PX + 603, PY + 28, 9, 0xff38a3ff);
        demo.draw(Dial.small(p, PX, PY, K), now);
        p.rim(PX, PY, PW, PH, 30, 2, EDGE, EDGE);
        boolean any = false; for (Heat h : dock.heats) any |= h.here;
        String s = !any ? NONE : dock.where == 2 ? "It's off" : null;
        if (s != null) p.text(s, PX + PW / 2, PY + PH / 2 - 30, 32, Pen.BOLD, Pen.CENTER, TEXT);

        p.text("Show it", RX, rowAt(0) + 39, 25, Pen.REGULAR, Pen.LEFT, DIM); row(p, 0, WHERE);
        p.text("Button", RX, rowAt(1) + 39, 25, Pen.REGULAR, Pen.LEFT, DIM); row(p, 10, BUTTONS);
        p.text(SAY[button()][0] + " " + SAY[button()][1], LX + 6, rowAt(1) + 88, 22, Pen.REGULAR, Pen.LEFT, DIM);
        p.text("Popup", RX, rowAt(2) + 39, 25, Pen.REGULAR, Pen.LEFT, DIM); row(p, 50, PANELS);
        p.text("Steering wheel", RX, rowAt(3) + 39, 25, Pen.REGULAR, Pen.LEFT, DIM); row(p, 40, SIDES);
        p.text("Look", PX, cardY - 16, 25, Pen.REGULAR, Pen.LEFT, DIM);
        for (int i = 0; i < 5; i++) {
            double[] b = box(20 + i); boolean on = chosen(20 + i); double cx = b[0] + b[2] / 2, cy = b[1] + b[3] * 0.41;
            card(p, b, on, pressed == 20 + i);
            if (i == Dock.RINGS) { p.box(cx - 38, cy - 38, 76, 76, 38, 0xffff9420); for (int k = 0; k < 3; k++) p.arc(cx, cy, 47, 6, -82 + k * 120, 104, k < 2 ? 0xffff9420 : 0xff3c3d43); seat(p, cx + 1, cy, 44, 0xff1a1206, 0x521a1206, 2, 0); }
            else if (i == Dock.GAUGES) { Dock.face(p, dock.theme, 1, cx, cy, 108); Dock.level(p, cx, cy, 108, 2, 3, 0xffff9420, 1); int ink = Dock.bright(dock.theme) ? Dock.ink(dock.theme) : 0xffff9420; seat(p, cx + 1, cy, 42, ink, see(ink, 0.32), 2, 0); }
            else if (i == Dock.SLIDERS) for (int k = 0; k < 3; k++) { double x = cx - 52 + k * 37, f = k == 0 ? 96 : k == 1 ? 34 : 66; p.box(x, cy - 48, 30, 96, 12, 0xff34363d); p.box(x, cy + 48 - f, 30, f, 12, k == 0 ? 0xffff4433 : k == 1 ? 0xffffd02e : 0xffff9420); }
            else if (i == Dock.OEM) { p.fade(cx - 50, cy - 50, 100, 100, 14, 0xff1f3050, 0xff0c1424); seat(p, cx + 1, cy - 9, 58, 0xffff9420, 0x52ff9420, 2, 0); for (int k = 0; k < 3; k++) p.box(cx - 32 + k * 23, cy + 32, 18, 6, 3, k < 2 ? 0xffff9420 : 0xff3a4a66); }
            else for (int k = 0; k < 2; k++) { double x = cx - 56 + k * 60; int c = k == 0 ? 0xffff9420 : 0xff4a4c54; p.box(x, cy - 40, 52, 66, 14, c); p.box(x - 3, cy + 20, 58, 18, 9, mix(c, 0xff000000, 0.25)); p.box(x + 12, cy + 41, 28, 8, 4, mix(c, 0xff000000, 0.25)); }
            p.text(Dock.LOOKS[i], cx, b[1] + b[3] - 17, 24, Pen.BOLD, Pen.CENTER, on ? TEXT : 0xffc3cad4);
        }
        p.text("Theme", box(30)[0] + 6, cardY - 16, 25, Pen.REGULAR, Pen.LEFT, DIM);
        for (int i = 0; i < 10; i++) {
            double[] b = box(30 + i); boolean on = chosen(30 + i); double cx = b[0] + b[2] / 2, cy = b[1] + b[3] * 0.41;
            if (on || pressed == 30 + i) card(p, b, on, pressed == 30 + i);
            Dock.face(p, i, 1, cx, cy, 92); Dock.level(p, cx, cy, 92, 2, 3, 0xffff9420, 1);
            p.text(Dock.THEMES[i], cx, b[1] + b[3] - 17, 22, Pen.BOLD, Pen.CENTER, on ? TEXT : 0xffc3cad4);
        }
    }
    private void flip(Pen p, int id, boolean on) { double[] b = box(id); p.box(b[0], b[1], b[2], b[3], 30, on ? BLUE : 0xff343b46); p.box(b[0] + (on ? b[2] - 55 : 5), b[1] + 5, 50, 50, 25, 0xffffffff); }
    private void push(Pen p, int id, String s) { double[] b = box(id); p.box(b[0], b[1], b[2], b[3], 31, pressed == id ? 0xff39424f : 0xff272e38); p.text(s, b[0] + b[2] / 2, b[1] + 40, 24, Pen.BOLD, Pen.CENTER, 0xffe6eaf0); }
    private void extras(Pen p, long now) {
        double[] a = { PX, T, EW, H - 16 - T }, c = { EX, T, 850, 278 + air }, t = { EX, T + 294 + air, 850, H - 16 - T - 294 - air };
        for (double[] b : new double[][] { a, c, t }) card(p, b, false, false);
        p.text("Hold for your favourite", PX + 30, T + 50, 32, Pen.BOLD, Pen.LEFT, TEXT); flip(p, 70, dock.favourite);
        p.text("Hold the button for a second and this comes on. Hold it again to turn it off.", PX + 30, T + 86, 23, Pen.REGULAR, Pen.LEFT, DIM);
        boolean any = false;
        for (int i = 0; i < 5; i++) if (dock.heats[i].here) {
            any = true; Heat h = dock.heats[i]; double[] f = box(100 + 10 * i); boolean cooling = cooled(i); int now1 = favourite(i); double see = dock.favourite ? 1 : 0.35;
            p.text(h.name(), PX + 30, f[1] + 37, 26, Pen.BOLD, Pen.LEFT, see(TEXT, see));
            if (h.cools) { double[] b = box(80 + i); for (int k = 0; k < 2; k++) { boolean on = cooling == (k == 1); int col = k == 1 ? 0xff3fb4ff : 0xffff9420; double x = b[0] + k * 112; p.box(x, b[1], 108, b[3], 20, see(on ? col : mix(CARD, col, 0.18), see)); p.text(k == 1 ? "Cool" : "Heat", x + 54, b[1] + 36, 22, Pen.BOLD, Pen.CENTER, see(on ? 0xff14110b : mix(col, 0xffffffff, 0.2), see)); } }
            p.box(f[0], f[1], f[2] * (h.steps + 1), f[3], 28, see(CARD2, see));
            for (int l = 0; l <= h.steps; l++) {
                double[] b = box(100 + 10 * i + l); boolean on = l == now1; int col = l == 0 ? 0xff59626f : Dock.shade(cooling ? -l : l, h.steps);
                if (on || pressed == 100 + 10 * i + l) p.box(b[0] + 5, b[1] + 5, b[2] - 10, b[3] - 10, 23, see(on ? col : 0xff2f3742, see));
                p.text(Dock.wordOf(h, l), b[0] + b[2] / 2, b[1] + 36, 22, Pen.BOLD, Pen.CENTER, see(on && l > 0 ? 0xff1a1206 : on ? TEXT : 0xffb4bcc8, see));
            }
        }
        if (!any) p.text(NONE, PX + EW / 2, 400, 28, Pen.BOLD, Pen.CENTER, 0xffc3cad4);
        else if (dock.favourite) push(p, 72, "Use what's on now");
        p.text("When your car turns a seat down", EX + 30, T + 50, 32, Pen.BOLD, Pen.LEFT, TEXT);
        p.text("Many cars lower a heated seat by themselves after a while.", EX + 30, T + 86, 23, Pen.REGULAR, Pen.LEFT, DIM);
        p.text("The button shows it going down, so you know why it's cooler.", EX + 30, T + 116, 23, Pen.REGULAR, Pen.LEFT, DIM);
        p.fade(EX + 30, T + 136 + air / 2, 790, 124, 24, 0xff202836, 0xff161c26);
        low.draw(Dial.small(p, EX + 690 - 1850, T + 198 + air / 2 - 356, 1), now);
        p.text("First-time tip", EX + 30, t[1] + 46, 32, Pen.BOLD, Pen.LEFT, TEXT);
        p.text("Shows once: how to open the button and how to move it.", EX + 30, t[1] + 82, 23, Pen.REGULAR, Pen.LEFT, DIM);
        push(p, 73, now - toldAt < 2500 ? "It'll show next time" : "Show the tip again");
    }
    private void card(Pen p, double[] b, boolean on, boolean down) { p.box(b[0], b[1], b[2], b[3], 24, down ? 0xff2a313b : on ? 0xff16294a : CARD); p.rim(b[0], b[1], b[2], b[3], 24, on ? 4 : 2, on ? BLUE : EDGE, on ? BLUE : EDGE); }
    private void row(Pen p, int first, String[] names) {
        double[] a = box(first); p.box(a[0], a[1], RW, a[3], 30, CARD2);
        for (int i = 0; i < names.length; i++) { double[] b = box(first + i); boolean on = chosen(first + i); if (on || pressed == first + i) p.box(b[0] + 5, b[1] + 5, b[2] - 10, b[3] - 10, 27, on ? BLUE : 0xff2f3742); p.text(names[i], b[0] + b[2] / 2, b[1] + 40, 23, Pen.BOLD, Pen.CENTER, on ? TEXT : 0xffc3cad4); }
    }
}
