package coach.core;

/**
 * The colours of the car's ambient light: its own wheel of 64, and white. The light takes no others, so the whole app picks from these.
 * Each has a number to send and a colour that looks like it on a screen.
 */
public final class Wheel {
    /** the wheel as a ring, red, amber, green, blue, violet */
    public static final int[] RING = {
        0xff030a, 0xfe2200, 0xff3017, 0xff3c2a, 0xff4131, 0xff4949, 0xff5858, 0xff606a, 0xff6b74, 0xff7171, 0xff7d73, 0xff896b, 0xff9477,
        0xffa06f, 0xffac71, 0xffb16c, 0xffbf7b, 0xfecf8a, 0xffd893, 0xfeeda5, 0xf7ffb6, 0xe6feba, 0xd2ffbc, 0xaffebf, 0x77fec4, 0x3affc6,
        0x0affeb, 0x00d9f5, 0x00b4ff, 0x00a1ff, 0x008cff, 0x007dff, 0x0073fe, 0x0063ff, 0x0055ff, 0x003eff, 0x1900ff, 0x3700ff, 0x5100ff,
        0x6400ff, 0x6d2aff, 0x7a34ff, 0x7d19ff, 0x8000ff, 0x8200ff, 0x8f00ff, 0x9c00ff, 0xa700ff, 0xb000ff, 0xc300fe, 0xcd00fe, 0xe800fe,
        0xff00f1, 0xff00c3, 0xff009e, 0xff0089, 0xff0075, 0xff006f, 0xff006a, 0xff0065, 0xfe005f, 0xff0048, 0xfe003a, 0xfe001e };
    public static final int WHITE = 64, FRESH = 65, ALL = 70;
    /** after white: the car's other named colours, each under its number: orchid green, jade, ice blue, ocean blue, moon white. The light takes these, white and the ring, and stays as it was for anything else (tried on a CN7 HEV, 27 Dec 2026) */
    private static final int[] NAMED = { 0x17ed715, 0x103c7c0, 0x1b7e4fc, 0x1188efd, 0x1f4e9df }, NAMED_SEEN = { 0xff7ed715, 0xff10c7bf, 0xffb7e4fc, 0xff188efd, 0xfff6e2c4 };
    // where the screen's colours were matched to the light's by eye; the ones between are mixed
    private static final int[] AT = { 0, 2, 15, 19, 21, 23, 24, 26, 28, 34, 37, 45, 53, 64 };
    private static final int[] SEEN = { 0xff5d6c, 0xff8b3d, 0xffc24a, 0xffe45c, 0xb6e34a, 0xa8dc52, 0x35d07f, 0x2dd4bf, 0x38bdf8, 0x3d9bff, 0x7c83ff, 0xb07cff, 0xff7ac6, 0xff5d6c };
    private static final int[] SCREEN = new int[ALL];
    static {
        for (int k = 0; k < 64; k++) {
            int i = 0;
            while (AT[i + 1] <= k) i++;
            double part = (k - AT[i]) / (double) (AT[i + 1] - AT[i]);
            int c = 0;
            for (int s = 16; s >= 0; s -= 8) c |= (int) Math.round((SEEN[i] >> s & 255) * (1 - part) + (SEEN[i + 1] >> s & 255) * part) << s;
            SCREEN[k] = 0xff000000 | c;
        }
        SCREEN[WHITE] = 0xfff2f5f9;
        for (int i = 0; i < NAMED.length; i++) SCREEN[FRESH + i] = NAMED_SEEN[i];
    }

    /** as it looks on a screen */
    public static int screen(int k) { return SCREEN[Math.max(0, Math.min(ALL - 1, k))]; }

    /** which one a colour on the screen is, or is closest to */
    public static int of(int color) {
        int best = 0;
        long least = Long.MAX_VALUE;
        for (int k = FRESH; k < ALL; k++) if ((SCREEN[k] & 0xffffff) == (color & 0xffffff)) return k; // only when picked, never as the closest to something else
        for (int k = 0; k < FRESH; k++) {
            long r = (color >> 16 & 255) - (SCREEN[k] >> 16 & 255), g = (color >> 8 & 255) - (SCREEN[k] >> 8 & 255), b = (color & 255) - (SCREEN[k] & 255), d = r * r + g * g + b * b;
            if (d < least) { least = d; best = k; }
        }
        return best;
    }

    /** the light's only strong green, its named orchid green. The greens of the ring come out nearly white, mint is the closest to a green among them */
    public static final int GREEN = 0x17ed715, MINT = 0x3affc6;
    /** what the light is told; white is better as the car's named colour, which goes with 0x1000000 added. The app's own green is the strong one */
    public static int light(int k) { return k >= FRESH ? NAMED[Math.min(ALL - 1, k) - FRESH] : k == WHITE ? 0x1e5f2fa : k == 24 ? GREEN : RING[k]; }

    /** which one the light shows, 0xrrggbb */
    public static int step(int shown) {
        for (int k = WHITE; k < ALL; k++) if ((light(k) & 0xffffff) == shown) return k;
        return Style.near(shown);
    }

    // ---- which drive mode a number of the car stands for

    public static final int SMART = 1, SPORT = 2, ECO = 3, CUBE = 4;

    /** 101 to 104 are the instrument screen's own looks, less is the drive mode. 0 when not known. The owner knows best.
     *  The Elantra Hybrid says 1 for Sport and 2 for both Eco and Smart, and nothing at all when it goes from one of these to the other (tried 27 Dec 2026), so ECO stands for the two */
    public static int mode(int code, java.util.Map<Integer, Integer> taught) {
        Integer said = taught.get(code);
        if (said != null) return said;
        return code > 100 && code <= 104 ? code - 100 : code == 1 || code == 5 ? SPORT : code == 2 ? ECO : 0;
    }
    /** "9:1;2:3;" */
    public static String text(java.util.Map<Integer, Integer> taught) {
        StringBuilder b = new StringBuilder();
        for (java.util.Map.Entry<Integer, Integer> x : taught.entrySet()) b.append(x.getKey()).append(':').append(x.getValue()).append(';');
        return b.toString();
    }
    public static void read(String s, java.util.Map<Integer, Integer> to) {
        to.clear();
        for (String x : s.split(";")) {
            String[] v = x.split(":");
            try {
                if (v.length == 2) { int t = Integer.parseInt(v[1]); if (t > 0 && t < 4) to.put(Integer.parseInt(v[0]), t); }
            } catch (NumberFormatException e) { }
        }
    }
}
