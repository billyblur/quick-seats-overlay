package ontop.ui;

/** Everything its owner chose, as one line. Numbers that make no sense are left as they were, and a shorter line from an older version is fine. */
public final class Keep {
    private Keep() { }
    public static String text(Dock d) {
        StringBuilder b = new StringBuilder("1");
        for (double[] p : d.places) b.append(' ').append(Math.round(p[0])).append(' ').append(Math.round(p[1]));
        for (int v : new int[] { d.look, d.theme, d.quiet ? 1 : 0, d.where, d.back, d.right ? 1 : 0, d.behind, d.favourite ? 1 : 0, d.seen }) b.append(' ').append(v);
        for (int v : d.fav) b.append(' ').append(v);
        return b.toString();
    }
    public static void read(Dock d, String s) {
        if (s == null) return;
        String[] p = s.trim().split("\\s+"); int[] v = new int[p.length]; int n = 0;
        try { for (; n < p.length; n++) v[n] = Integer.parseInt(p[n]); } catch (NumberFormatException e) { }
        if (n < 1 || v[0] != 1) return;
        if (n > 4) for (int i = 0; i < 2; i++) if (in(v[1 + i * 2], 0, 1920) && in(v[2 + i * 2], 0, 720)) { d.places[i][0] = v[1 + i * 2]; d.places[i][1] = v[2 + i * 2]; }
        if (n > 5 && in(v[5], 0, 4)) d.look = v[5];
        if (n > 6 && in(v[6], 0, 9)) d.theme = v[6];
        if (n > 7) d.quiet = v[7] == 1;
        if (n > 8 && in(v[8], 0, 2)) d.where = v[8];
        if (n > 9 && in(v[9], 0, 2)) d.back = v[9];
        if (n > 10) d.right = v[10] == 1;
        if (n > 11 && in(v[11], 0, 2)) d.behind = v[11];
        if (n > 12) d.favourite = v[12] == 1;
        if (n > 13 && in(v[13], 0, 3)) d.seen = v[13];
        for (int i = 0; i < 5 && 14 + i < n; i++) if (in(v[14 + i], -3, 3)) d.fav[i] = v[14 + i];
    }
    private static boolean in(int v, int low, int high) { return v >= low && v <= high; }
}
