package ontop.ui;

/** One thing that can be warm (or cooled): a seat or the wheel. Levels: 3 to 1 heat, 0 off, -1 to -3 cooling. */
public final class Heat {
    public static final int DRIVER = 0, WHEEL = 1, PASSENGER = 2, REAR_LEFT = 3, REAR_RIGHT = 4;
    /** the extra row: temperatures in half degrees C (or whole F), and the fan */
    public static final int TEMP_DRIVER = 5, FAN = 6, TEMP_PASSENGER = 7;
    /** how long the car has to do what was asked before it's called a no */
    static final long WAIT = 3000, WHEEL_WAIT = 9000; // some wheels take their time to say so
    public final int what;
    public boolean here = true, cools;
    public int steps;                   // a wheel only knows on and off; some seats have low and high only
    /** what the car says, and what was asked for while it hasn't said so yet */
    public int says, asked;
    long askedAt = -1, refusedAt = -10000, mineAt = -100000;
    boolean cooling;                    // which way the next tap goes

    public Heat(int what, int steps) { this.what = what; this.steps = steps; }
    public boolean waiting() { return askedAt >= 0; }
    public int shown() { return waiting() ? asked : says; }
    public String name() { return what == DRIVER ? "Driver" : what == WHEEL ? "Wheel" : what == PASSENGER ? "Passenger" : what == REAR_LEFT ? "Rear left" : "Rear right"; }
    public String word() {
        int v = Math.abs(shown());
        return v == 0 ? "Off" : steps == 1 ? "On" : v == steps ? "High" : v == 1 ? "Low" : "Medium";
    }
    /** the way the car's own buttons go: high, medium, low, off */
    int next() { int v = Math.abs(shown()); int n = v == 0 ? steps : v - 1; return cooling && cools ? -n : n; }
    void ask(int level, long now) { if (level == shown()) return; asked = level; askedAt = mineAt = now; if (level == says) askedAt = -1; }
    /** the car's own word, from any button or package */
    public void heard(int level, long now) {
        says = level;
        if (level != 0) cooling = level < 0;
        if (waiting() && asked == level) askedAt = -1;
    }
    void check(long now) { if (waiting() && now - askedAt > (what == WHEEL ? WHEEL_WAIT : WAIT)) { askedAt = -1; refusedAt = now; } }

    // ---- the numbers this car's seats use: 2 off, 3 to 5 cooling, 6 to 8 heat
    public static int seatCode(int level, int steps) {
        int v = Math.abs(level);
        if (v == 0) return 2;
        if (steps == 2 && v == 2) v = 3; // low and high, without a medium
        return level > 0 ? 5 + v : 2 + v;
    }
    /** Integer.MIN_VALUE for a number that says nothing, such as 0 for no such seat or 15 for not known yet */
    public static int seatLevel(int code, int steps) {
        if (code == 2) return 0;
        if (code < 3 || code > 8) return Integer.MIN_VALUE;
        int v = code >= 6 ? code - 5 : code - 2;
        if (steps == 2) v = v == 1 ? 1 : 2;
        return code >= 6 ? v : -v;
    }
}
