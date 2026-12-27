package ontop.car;

import ontop.ui.Fit;
import ontop.ui.Heat;

/**
 * The seats and the wheel of whatever car this is. Everything goes by the names of the car's own calls: their numbers differ from one firmware to the next.
 * Used on one thread only, except wheelSays.
 */
public final class Cabin {
    public static final int UNKNOWN = Integer.MIN_VALUE;
    /** a wheel's light on the settings service only follows a press after some 5 seconds; until then what was asked for counts */
    static final long SETTLE = 8000;
    /** how long the wheel's button is held, like a finger on the car's own screen */
    static final long PRESS = 200;
    /** how the levels are asked for, driver, passenger, rear left, rear right: on the settings service, on the body service, and the command */
    private static final String[][] SEATS = {
        { "getFrontSeatHeat_DrvState", "getDrvSeatHeatState", "setFrontSeatHeatDrvStep" }, null, { "getFrontSeatHeat_AstState", "getAstSeatHeatState", "setFrontSeatHeatAstStep" },
        { "getRearSeatHeat_LeftState", "getRLSeatHeatState", "setRearSeatHeatLeftStep" }, { "getRearSeatHeat_RightState", "getRRSeatHeatState", "setRearSeatHeatRightStep" } };

    private final Calls calls;
    public final int[] levels = { UNKNOWN, UNKNOWN, UNKNOWN, UNKNOWN, UNKNOWN };
    /** what this car has; null until it has said the same twice */
    public Fit fit;
    /** the ignition is off, or the car hasn't told anything yet: there's nothing to switch */
    public boolean asleep = true;
    private String thought = "";
    private long lookedAt = -100000, toldAt = -100000, pressedAt = -100000, cameraAt = -100000;
    private boolean camera;
    private int wheelAsked;
    private volatile int wheelSaid = -1;
    private volatile boolean wheelLive;
    public String raw = "", last = "nothing yet"; // for the check page

    public Cabin(Calls calls) { this.calls = calls; }

    private int ask(int service, String call) { Integer v = calls.ask(service, call); return v == null ? -1 : v; }

    /** from the car's own listener. The first word can be an empty one; once it has changed it's to be relied on */
    public void wheelSays(int state) {
        if (state != 0 && state != 1) return;
        if (state == 1 || wheelSaid >= 0 && wheelSaid != state) wheelLive = true;
        wheelSaid = state;
    }
    /** whether the wheel's state has to come from the listener */
    public boolean listens() { return fit != null && fit.wheel == Fit.HOLD; }
    /** a car that can't tell about its wheel is taken at our word */
    public boolean wheelTells() { return fit != null && (fit.wheel == Fit.PRESS || wheelLive); }

    private long since;
    private void look(long now) {
        int s = ask(Calls.SETTINGS, "getFrontSeatHeat_DrvOption"), b = ask(Calls.BODY, "getDrvSeatHeatOption"), ss = ask(Calls.SETTINGS, "getFrontSeatHeat_DrvState"), bs = ask(Calls.BODY, "getDrvSeatHeatState");
        int sp = ask(Calls.SETTINGS, "getFrontSeatHeat_AstOption"), bp = ask(Calls.BODY, "getAstSeatHeatOption");
        int sl = ask(Calls.SETTINGS, "getRearSeatHeat_LeftOption"), sr = ask(Calls.SETTINGS, "getRearSeatHeat_RightOption"), sls = ask(Calls.SETTINGS, "getRearSeatHeat_LeftState"), srs = ask(Calls.SETTINGS, "getRearSeatHeat_RightState");
        int bl = ask(Calls.BODY, "getRLSeatHeatOption"), br = ask(Calls.BODY, "getRRSeatHeatOption"), bls = ask(Calls.BODY, "getRLSeatHeatState"), brs = ask(Calls.BODY, "getRRSeatHeatState");
        int w = ask(Calls.SETTINGS, "getSWRC_SteeringwheelHeatingOpt"), bw = ask(Calls.BODY, "getStrgWhlHeatingOpt"), w1 = ask(Calls.SETTINGS, "getSWRC_SteeringwheelHeatIndStep1"), w2 = ask(Calls.SETTINGS, "getSWRC_SteeringwheelHeatIndStep2");
        boolean hold = calls.has(Calls.VOICE, "set_StrgWhlHeated_Cmd_AVN"), press = calls.has(Calls.SETTINGS, "setSWRC_SteeringwheelWarmerSet");
        raw = "front " + s + "/" + ss + " " + b + "/" + bs + ", passenger " + sp + " " + bp + ", rear " + sl + "/" + sls + " " + sr + "/" + srs + " " + bl + "/" + bls + " " + br + "/" + brs + ", wheel " + w + " " + bw + " " + w1 + "/" + w2 + (hold ? " hold" : "") + (press ? " press" : "");
        if (ss == 15 || bs == 15) { thought = ""; return; } // the car's own word for not known: the ignition is off
        Fit f = Fit.of(s, ss, b, bs, sp, bp, new int[] { sl, sls, sr, srs }, new int[] { bl, bls, br, brs }, w, bw, w1, w2, hold, press);
        String t = f.key();
        if (f.nothing()) thought = ""; // asleep, or a car without any: what was known stays
        else if (!t.equals(thought)) thought = t;
        else if (fit == null || !t.equals(fit.key())) { fit = f; since = now; java.util.Arrays.fill(levels, UNKNOWN); }
    }

    /** reads everything once */
    public void read(long now) {
        if (now - lookedAt >= (fit == null || asleep ? 1500 : now - since < 120000 ? 3000 : 15000)) { lookedAt = now; look(now); }
        boolean told = false;
        if (fit != null) for (int i = 0; i < 5; i++) {
            if (i == Heat.WHEEL || !fit.has(i)) continue;
            boolean front = i < Heat.REAR_LEFT, body = front ? fit.seats == Fit.BODY : fit.rearBody;
            levels[i] = Heat.seatLevel(body ? ask(Calls.BODY, SEATS[i][1]) : ask(Calls.SETTINGS, SEATS[i][0]), front ? fit.steps : fit.rearSteps);
            told |= levels[i] != UNKNOWN;
        }
        if (fit != null && fit.wheel != Fit.NO_WHEEL) levels[Heat.WHEEL] = wheel(now);
        if (fit != null && fit.seats == Fit.NOWHERE && !fit.rearLeft && !fit.rearRight) told = levels[Heat.WHEEL] != UNKNOWN; // only a wheel
        if (told) toldAt = now;
        boolean was = asleep;
        asleep = fit == null || now - toldAt > 3000;
        if (!asleep && was) since = now;
        if (asleep && !was) { wheelAsked = 0; pressedAt = -100000; } // the car forgets it too
    }
    private int wheel(long now) {
        if (fit.wheel == Fit.HOLD) return wheelLive ? wheelSaid : wheelAsked;
        if (now - pressedAt < SETTLE) return wheelAsked;
        int a = ask(Calls.SETTINGS, "getSWRC_SteeringwheelHeatIndStep1"), b = ask(Calls.SETTINGS, "getSWRC_SteeringwheelHeatIndStep2");
        a = a > 2 ? -1 : a; b = b > 2 ? -1 : b;
        return a < 0 && b < 0 ? UNKNOWN : a > 0 || b > 0 ? 1 : 0;
    }

    /** a camera is up, or was a moment ago */
    public boolean camera(long now) {
        boolean on = ask(Calls.CAMERAS, "isReverseStatus") == 1 || ask(Calls.CAMERAS, "isDrivingRearViewOn") == 1 || ask(Calls.CAMERAS, "isFrontViewOn") == 1;
        if (on) cameraAt = now;
        return camera = on || now - cameraAt < 1200;
    }

    /** false when the car wouldn't take it */
    public boolean set(int what, int level, long now) {
        if (asleep || fit == null || !fit.has(what)) return false;
        boolean ok;
        if (what == Heat.WHEEL) ok = setWheel(level != 0, now);
        else {
            boolean front = what < Heat.REAR_LEFT; int steps = front ? fit.steps : fit.rearSteps;
            if (level < 0 && !fit.cools(what) || Math.abs(level) > steps) return false;
            ok = calls.ask(Calls.SETTINGS, SEATS[what][2], Heat.seatCode(level, steps)) != null;
        }
        last = new Heat(what, 1).name() + " to " + level + (ok ? "" : ", not taken");
        return ok;
    }
    private boolean setWheel(boolean on, long now) {
        if (fit.wheel == Fit.HOLD) { // a command that stays; it says on or off
            wheelAsked = on ? 1 : 0;
            return calls.ask(Calls.VOICE, "set_StrgWhlHeated_Cmd_AVN", on ? 1 : 0) != null;
        }
        int is = wheel(now); // a button that turns it over, so only when it isn't already so
        if (is == UNKNOWN) return false;
        if (is == 1 == on) return true;
        boolean ok = false;
        try {
            ok = calls.ask(Calls.SETTINGS, "setSWRC_SteeringwheelWarmerSet", 1) != null;
            if (ok) { wheelAsked = on ? 1 : 0; pressedAt = now; }
            rest(PRESS);
        } finally { // never left down: the car would take that for a stuck button
            for (int i = 0; i < 3 && calls.ask(Calls.SETTINGS, "setSWRC_SteeringwheelWarmerSet", 0) == null; i++) rest(50);
        }
        return ok;
    }
    private static void rest(long ms) { try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } }

    public String[] check() {
        return new String[] { raw, "fit: " + (fit == null ? "none yet" : fit.key()) + (asleep ? ", asleep" : "") + (camera ? ", camera" : ""),
            "levels: " + java.util.Arrays.toString(levels).replace("" + UNKNOWN, "?") + ", wheel " + (wheelLive ? "listener works" : "listener says " + wheelSaid), "last command: " + last };
    }
}
