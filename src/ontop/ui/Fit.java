package ontop.ui;

/**
 * What this car has and how it has to be asked, worked out from its own answers instead of from a list of models.
 * Known from real cars: the Elantra CN7 takes seat commands on the settings service but only reports its seats on the body service, and its wheel
 * wants a command that stays; the IONIQ 6 reports on the settings service, and its wheel wants a button press that is let go.
 */
public final class Fit {
    /** where the seats' levels are read; commands go to the settings service on every car seen so far */
    public static final int NOWHERE = 0, SETTINGS = 1, BODY = 2;
    /** how the wheel is switched */
    public static final int NO_WHEEL = 0, PRESS = 1, HOLD = 2;
    public int seats = NOWHERE, wheel = NO_WHEEL, steps = 3;
    public boolean cools, rearLeft, rearRight;
    public int rearSteps = 2;

    /** -1, 15, 250 and up: the car didn't say */
    static boolean told(int v) { return v > 0 && v < 15; }

    /**
     * settings, body: the driver's seat option on either service, with the body service's state beside it; rear seats' options; wheelOption: 1 when there's a wheel heater;
     * wheelState: its light as the settings service has it, -1 when it can't be read; wheelCommand: whether the held command exists
     */
    public static Fit of(int settings, int body, int bodyState, int left, int right, int wheelOption, int wheelState, boolean wheelCommand) {
        Fit f = new Fit();
        int option = 0;
        if (told(settings)) { f.seats = SETTINGS; option = settings; }
        // with the ignition off the body service gives option 7 with state 15, on a car without cooling too: that's not an answer
        else if (told(body) && Heat.seatLevel(bodyState, 3) != Integer.MIN_VALUE) { f.seats = BODY; option = body; }
        if (option == 1) f.steps = 2;
        f.cools = f.passengerCools = option >= 3;
        f.rearLeft = told(left); f.rearRight = told(right);
        if (left > 1 && told(left) || right > 1 && told(right)) f.rearSteps = 3;
        if (wheelOption == 1) f.wheel = wheelState >= 0 && wheelState < 15 ? PRESS : wheelCommand ? HOLD : NO_WHEEL;
        return f;
    }
    /** the passenger's seat is there, and has cooling of its own; the rear seats are read on the body service */
    public boolean passenger = true, passengerCools, rearBody;
    private static boolean level(int code) { return Heat.seatLevel(code, 3) != Integer.MIN_VALUE; }
    /**
     * Everything the car says. Each seat's option comes with its state, because an option alone can be left over from a car that's off.
     * s is the settings service, b the body service; rear: left option, left state, right option, right state
     */
    public static Fit of(int s, int sState, int b, int bState, int sPass, int bPass, int[] sRear, int[] bRear, int sWheel, int bWheel, int w1, int w2, boolean hold, boolean press) {
        boolean light = w1 >= 0 && w1 < 3 || w2 >= 0 && w2 < 3;
        Fit f = of(level(sState) ? s : -1, b, bState, 0, 0, 0, -1, false);
        int pass = f.seats == SETTINGS ? sPass : bPass;
        f.passenger = f.seats != NOWHERE && pass != 0; f.passengerCools = told(pass) ? pass >= 3 : f.cools;
        for (int k = 0; k < 2; k++) {
            int[] r = k == 0 ? sRear : bRear; boolean left = told(r[0]) && level(r[1]), right = told(r[2]) && level(r[3]);
            if (!left && !right) continue;
            f.rearLeft = left; f.rearRight = right; f.rearBody = k == 1; f.rearSteps = left && r[0] > 1 || right && r[2] > 1 ? 3 : 2; f.rearCools = left && r[0] >= 3 || right && r[2] >= 3;
            break;
        }
        if (sWheel == 1 || bWheel == 1) f.wheel = light && press ? PRESS : hold ? HOLD : NO_WHEEL;
        return f;
    }
    public boolean rearCools;
    public boolean has(int what) { return what == Heat.WHEEL ? wheel != NO_WHEEL : what == Heat.DRIVER ? seats != NOWHERE : what == Heat.PASSENGER ? seats != NOWHERE && passenger : what == Heat.REAR_LEFT ? rearLeft : what == Heat.REAR_RIGHT && rearRight; }
    public boolean cools(int what) { return what == Heat.DRIVER ? cools : what == Heat.PASSENGER ? passengerCools : what >= Heat.REAR_LEFT && rearCools; }
    /** the same words for the same car */
    public String key() {
        String s = seats == NOWHERE ? "no seats" : (seats == SETTINGS ? "seats S" : "seats B") + steps + (cools ? "c" : "") + (passenger ? "+" + (passengerCools ? "c" : "") : "");
        return s + (rearLeft || rearRight ? " rear " + (rearBody ? "B" : "S") + rearSteps + (rearCools ? "c" : "") + (rearLeft ? "L" : "") + (rearRight ? "R" : "") : "") + (wheel == PRESS ? " wheel press" : wheel == HOLD ? " wheel hold" : "");
    }
    public boolean nothing() { return seats == NOWHERE && wheel == NO_WHEEL && !rearLeft && !rearRight; }

    public void onto(Heat[] h) {
        for (Heat x : h) { x.here = has(x.what); x.cools = cools(x.what); if (x.what != Heat.WHEEL) x.steps = x.what < Heat.REAR_LEFT ? steps : rearSteps; }
    }
}
