package coach.core;

import java.util.Arrays;
import java.util.Calendar;

/**
 * What the ambient light does when it doesn't follow the car: one or two colours and a way to show them. The styles and how long they take are
 * those of Light Studio by DeFlight, LLC (MIT, NOTICE.txt), so they feel the same; Fade is ours, it glides along the light's own wheel.
 */
public final class Style {
    public static final int STATIC = 0, TURNS = 1, FADE = 2, PULSE = 3, BOTH = 4, RAINBOW = 5;
    public static final String[] NAMES = { "Static", "Take turns", "Fade", "Pulse", "Pulse both", "Rainbow" };
    /** one round, slow, medium and fast */
    private static final int[][] TAKES = { { 6000, 3000, 1200 }, { 6000, 3000, 1200 }, { 12000, 6000, 3000 }, { 6000, 3000, 1200 }, { 6000, 3000, 1200 }, { 60000, 20000, 6000 } };

    public final int how, speed, a, b; // the colours as the light is told them
    private final int[] way;

    public Style(int how, int speed, int a, int b) {
        this.how = Math.max(0, Math.min(RAINBOW, how));
        this.speed = Math.max(0, Math.min(2, speed));
        this.a = a;
        this.b = b;
        way = this.how == FADE ? path(near(a), a, b) : null;
    }

    /** "2.1.ff030a.1e5f2fa" */
    public String text() { return how + "." + speed + "." + Integer.toHexString(a) + "." + Integer.toHexString(b); }
    public static Style read(String s) {
        try {
            String[] v = s.split("\\.");
            int a = Integer.parseInt(v[2], 16), b = Integer.parseInt(v[3], 16);
            return v.length != 4 || a < 0 || b < 0 || a > 0x1ffffff || b > 0x1ffffff ? null : new Style(Integer.parseInt(v[0]), Integer.parseInt(v[1]), a, b);
        } catch (RuntimeException e) {
            return null;
        }
    }

    public static boolean two(int how) { return how == TURNS || how == FADE || how == BOTH; }
    public boolean pulses() { return how == PULSE || how == BOTH; }

    /** the colour this long after it began */
    public int color(long t) {
        int p = TAKES[how][speed]; // the light itself blends from one colour to the next in 0.9 s
        switch (how) {
            case TURNS: return t / (p / 2) % 2 == 1 ? b : a;
            case BOTH: return (t + p / 2) / p % 2 == 1 ? b : a; // changes while it's dark
            case RAINBOW: return Wheel.RING[(int) (t % p * 64 / p)];
            case FADE:
                double s = Math.max(0, Math.min(1, (there(t, p) - 0.15) / 0.7)); // a moment on each
                s = s * s * (3 - 2 * s);
                int k = (int) Math.round(way.length * s);
                return way.length == 0 ? s < 0.5 ? a : b : k == 0 ? a : k == way.length ? b : way[k - 1];
            default: return a;
        }
    }
    /** how much of the brightness, 0 to 1 */
    public double dim(long t) { return pulses() ? 1 - there(t, TAKES[how][speed]) : 1; }
    private static double there(long t, int p) { double f = t % p / (double) p; return f < 0.5 ? 2 * f : 2 - 2 * f; }

    // ---- along the wheel

    /** how long a change across the wheel takes, ms: quick, smooth, slow. Colours close together are there sooner */
    private static final int[] GLIDE = { 1000, 2200, 4500 };
    public static long takes(int steps, int pace) { return Math.min(GLIDE[pace], Math.abs(steps) * GLIDE[pace] / 14L); }

    /** the place on the wheel that looks most like a colour */
    public static int near(int c) {
        switch (c) { // the car's named ones, by what they are, not by their numbers
            case 0x17ed715: return 25;
            case 0x103c7c0: return 26;
            case 0x1b7e4fc: return 27;
            case 0x1188efd: return 30;
            case 0x1f4e9df: c = 0xe5f2fa;
        }
        c &= 0xffffff;
        int best = 0;
        long least = Long.MAX_VALUE;
        for (int i = 0; i < Wheel.RING.length; i++) {
            int o = Wheel.RING[i];
            long r = (c >> 16 & 255) - (o >> 16 & 255), g = (c >> 8 & 255) - (o >> 8 & 255), l = (c & 255) - (o & 255), d = r * r + g * g + l * l;
            if (d < least) { least = d; best = i; }
        }
        return best;
    }
    /** steps from one place to another, the short way round: negative goes back */
    public static int way(int from, int to) {
        int n = Wheel.RING.length, d = ((to - from) % n + n) % n;
        return d > n / 2 ? d - n : d;
    }
    /** the yellows, from salmon to the palest green: between two colours that aren't one of them they'd only look dirty */
    private static boolean yellow(int k) { return k >= 9 && k <= 23; }
    private static boolean white(int c) { return c == 0x1e5f2fa || c == 0x1f4e9df; }
    /** the colours a change goes through, the last one is where it ends. From and to: what is shown and what will be */
    public static int[] path(int at, int from, int to) {
        int[] p = places(at, from, to);
        for (int i = 0; i < p.length; i++) p[i] = Wheel.RING[p[i]];
        return p;
    }
    /** the same, as places on the wheel */
    public static int[] places(int at, int from, int to) {
        int end = near(to), n = way(at, end), k = 0, all = Wheel.RING.length;
        boolean skip = (white(from) || !yellow(at)) && (white(to) || !yellow(end));
        int[] p = new int[Math.abs(n)];
        for (int i = 1; i <= p.length; i++) {
            int here = ((at + (n > 0 ? i : -i)) % all + all) % all;
            if (!skip || !yellow(here)) p[k++] = here;
        }
        return Arrays.copyOf(p, k);
    }

    // ---- holidays

    public static final int CANADA = 1, US = 2;
    private static final String[] DAYS = { "New Year's Day", "Valentine's Day", "St. Patrick's Day", "Easter", "Canada Day", "Independence Day", "Halloween", "Thanksgiving", "Christmas", "New Year's Eve" };
    private static final int GOLD = 0xffb16c, RED = 0xff030a, W = 0x1e5f2fa;
    private static final int[][] LOOKS = { { GOLD, W }, { RED, 0xff009e }, { Wheel.GREEN, W }, { 0xb000ff, Wheel.MINT }, { RED, W }, { RED, 0x0055ff }, { 0xff4131, 0x8f00ff }, { GOLD, 0xff4131 }, { RED, Wheel.GREEN }, { GOLD, 0xb000ff } };

    /** month and day of a holiday, null when that country hasn't got it */
    private static int[] day(int i, int year, int where) {
        switch (i) {
            case 0: return new int[] { 1, 1 };
            case 1: return new int[] { 2, 14 };
            case 2: return new int[] { 3, 17 };
            case 3: return easter(year);
            case 4: return where == CANADA ? new int[] { 7, 1 } : null;
            case 5: return where == US ? new int[] { 7, 4 } : null;
            case 6: return new int[] { 10, 31 };
            case 7: return where == US ? nth(year, 11, Calendar.THURSDAY, 4) : nth(year, 10, Calendar.MONDAY, 2);
            case 8: return new int[] { 12, 25 };
            default: return new int[] { 12, 31 };
        }
    }
    static int[] easter(int y) {
        int a = y % 19, b = y / 100, c = y % 100, d = b / 4, e = b % 4, g = (8 * b + 13) / 25, h = (19 * a + b - d - g + 15) % 30, i = c / 4, k = c % 4, l = (32 + 2 * e + 2 * i - h - k) % 7, m = (a + 11 * h + 22 * l) / 451;
        int n = h + l - 7 * m + 114;
        return new int[] { n / 31, n % 31 + 1 };
    }
    private static int[] nth(int y, int month, int weekday, int n) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(y, month - 1, 1);
        return new int[] { month, 1 + (weekday - c.get(Calendar.DAY_OF_WEEK) + 7) % 7 + 7 * (n - 1) };
    }

    /** which holiday a day is, -1 none */
    public static int holiday(int year, int month, int day, int where) {
        if (where != CANADA && where != US) return -1;
        for (int i = 0; i < DAYS.length; i++) { int[] d = day(i, year, where); if (d != null && d[0] == month && d[1] == day) return i; }
        return -1;
    }
    public static Style look(int holiday) { return new Style(FADE, 1, LOOKS[holiday][0], LOOKS[holiday][1]); }
    /** today's, or null */
    public static Style today(int where) {
        Calendar c = Calendar.getInstance();
        int i = holiday(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), where);
        return i < 0 ? null : look(i);
    }
    /** "Today: Christmas" or "Next: New Year's Eve" */
    public static String next(Calendar from, int where) {
        Calendar c = (Calendar) from.clone();
        for (int n = 0; n < 370; n++) {
            int i = holiday(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH), where);
            if (i >= 0) return (n == 0 ? "Today: " : "Next: ") + DAYS[i];
            c.add(Calendar.DAY_OF_MONTH, 1);
        }
        return "";
    }

    // ---- coming from Light Studio

    /** what its settings file says about the everyday light: "style speed first second brightness holidays", colours as places on the wheel; "" when it can't be read */
    public static String fromStudio(String file, int profile) {
        try {
            String all = file.replace("\\\"", "\"").replace("\\\\", "\\"), mine = inside(all, "\"p" + profile + "\"");
            if (mine == null) return "";
            String every = inside(mine, "\"every\"");
            if (every == null) return "";
            String mode = value(every, "mode", "static"), speed = value(every, "speed", "med");
            int how = mode.equals("alt") || mode.equals("fade") ? TURNS : mode.equals("pulse") ? PULSE : mode.equals("pulse2") ? BOTH : mode.equals("rainbow") ? RAINBOW : STATIC;
            return how + " " + (speed.equals("slow") ? 0 : speed.equals("fast") ? 2 : 1) + " " + place(Integer.parseInt(value(every, "c1", "44"))) + " " + place(Integer.parseInt(value(every, "c2", "54"))) + " " +
                    Math.max(1, Math.min(10, Integer.parseInt(value(every, "bright", "7")))) + " " + (value(mine, "master", "true").equals("true") ? 1 : 0);
        } catch (RuntimeException e) {
            return "";
        }
    }
    /** its list of colours starts at violet, with the reds in another order; after the 64 come the car's named ones: white, moon white, green, jade, ice blue, ocean blue */
    static int place(int c) {
        if (c < 0 || c > 69) return 28;
        if (c > 63) return new int[] { Wheel.WHITE, Wheel.WHITE, 24, 26, 28, 30 }[c - 64];
        return c < 16 ? c + 48 : c > 26 ? c - 16 : new int[] { 7, 8, 5, 6, 9, 10, 0, 1, 2, 3, 4 }[c - 16];
    }
    /** what stands between the brackets after a name */
    private static String inside(String s, String name) {
        int i = s.indexOf(name);
        if (i < 0 || (i = s.indexOf('{', i)) < 0) return null;
        boolean quoted = false;
        int deep = 0;
        for (int k = i; k < s.length(); k++) {
            char c = s.charAt(k);
            if (c == '\\') k++;
            else if (c == '"') quoted = !quoted;
            else if (!quoted && c == '{') deep++;
            else if (!quoted && c == '}' && --deep == 0) return s.substring(i, k + 1);
        }
        return null;
    }
    private static String value(String s, String name, String or) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"" + name + "\"\\s*:\\s*\"?([^\",}]*)").matcher(s);
        return m.find() ? m.group(1).trim() : or;
    }
}
