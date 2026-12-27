import java.util.*; import ontop.car.*; import ontop.ui.*;
public class Cars {
  static int bad = 0; static void ok(String w, boolean b) { if (!b) { bad++; System.out.println("WRONG " + w); } }
  /** a car's services as a table; commands change it the way real ones were seen to */
  static class Car implements Calls {
    Map<String, Integer> v = new HashMap<>(); List<String> sent = new ArrayList<>(); boolean dead, off; boolean body, deaf, holdWheel; int down; Cabin c;
    Car(Object... a) { for (int i = 0; i < a.length; i += 2) v.put((String) a[i], (Integer) a[i + 1]); }
    public boolean has(int s, String call) { return v.containsKey(s + call); }
    public Integer ask(int s, String call, int... w) {
      if (dead || !v.containsKey(s + call)) return null;
      if (w.length == 0) { if (off && call.contains("SeatHeat")) return call.endsWith("Option") ? s == BODY ? 7 : -1 : s == BODY ? 15 : -1; return v.get(s + call); }
      sent.add(call + " " + w[0]); if (deaf) return 0;
      String p = body ? "1" : "0";
      if (call.equals("setFrontSeatHeatDrvStep")) v.put(p + (body ? "getDrvSeatHeatState" : "getFrontSeatHeat_DrvState"), w[0]);
      if (call.equals("setFrontSeatHeatAstStep")) v.put(p + (body ? "getAstSeatHeatState" : "getFrontSeatHeat_AstState"), w[0]);
      if (call.equals("setRearSeatHeatLeftStep")) v.put("0getRearSeatHeat_LeftState", w[0]);
      if (call.equals("set_StrgWhlHeated_Cmd_AVN") && holdWheel) c.wheelSays(w[0]);
      if (call.equals("setSWRC_SteeringwheelWarmerSet")) { if (w[0] == 1) { down++; v.put("0getSWRC_SteeringwheelHeatIndStep1", 1 - v.get("0getSWRC_SteeringwheelHeatIndStep1")); } else down--; }
      return 0;
    }
  }
  static Object[] join(Object[]... p) { List<Object> l = new ArrayList<>(); for (Object[] x : p) l.addAll(Arrays.asList(x)); return l.toArray(); }
  static Object[] set() { return new Object[] { "0setFrontSeatHeatDrvStep", 0, "0setFrontSeatHeatAstStep", 0, "0setRearSeatHeatLeftStep", 0, "0setRearSeatHeatRightStep", 0, "0setSWRC_SteeringwheelWarmerSet", 0, "2set_StrgWhlHeated_Cmd_AVN", 0, "3isReverseStatus", 0, "3isFrontViewOn", 0, "3isDrivingRearViewOn", 0 }; }
  static Object[] s(int opt, int st, int pass, int pst, int rl, int rls, int wheel, int w1) { return new Object[] { "0getFrontSeatHeat_DrvOption", opt, "0getFrontSeatHeat_DrvState", st, "0getFrontSeatHeat_AstOption", pass, "0getFrontSeatHeat_AstState", pst, "0getRearSeatHeat_LeftOption", rl, "0getRearSeatHeat_LeftState", rls, "0getRearSeatHeat_RightOption", rl, "0getRearSeatHeat_RightState", rls, "0getSWRC_SteeringwheelHeatingOpt", wheel, "0getSWRC_SteeringwheelHeatIndStep1", w1, "0getSWRC_SteeringwheelHeatIndStep2", w1 }; }
  static Object[] b(int opt, int st, int rl, int wheel) { return new Object[] { "1getDrvSeatHeatOption", opt, "1getDrvSeatHeatState", st, "1getAstSeatHeatOption", opt, "1getAstSeatHeatState", st, "1getRLSeatHeatOption", rl, "1getRLSeatHeatState", rl == 0 ? 0 : 2, "1getRRSeatHeatOption", rl, "1getRRSeatHeatState", rl == 0 ? 0 : 2, "1getStrgWhlHeatingOpt", wheel }; }
  static long t = 100000;
  static Cabin start(Car k) { Cabin c = new Cabin(k); k.c = c; for (int i = 0; i < 12; i++) c.read(t += 400); return c; }
  public static void main(String[] a) {
    // the Elantra, numbers from its own recordings
    Car k = new Car(join(set(), s(-1, -1, -1, -1, 0, 0, -1, -1), b(2, 2, 0, 1))); k.body = true; k.holdWheel = true; Cabin c = start(k);
    ok("elantra " + (c.fit == null ? null : c.fit.key()), c.fit != null && c.fit.key().equals("seats B3+ wheel hold")); ok("awake", !c.asleep); ok("elantra levels", c.levels[0] == 0 && c.levels[1] == 0 && c.levels[2] == 0);
    ok("high", c.set(0, 3, t)); ok("sent 8", k.sent.get(0).equals("setFrontSeatHeatDrvStep 8")); c.read(t += 400); ok("reads high", c.levels[0] == 3); c.set(2, 1, t); c.read(t += 400); ok("passenger low", c.levels[2] == 1 && c.levels[0] == 3); ok("no cooling on it", !c.set(0, -1, t));
    c.set(1, 1, t); c.read(t += 400); ok("wheel on", c.levels[1] == 1 && c.wheelTells() && k.sent.contains("set_StrgWhlHeated_Cmd_AVN 1")); c.wheelSays(0); c.read(t += 400); ok("the car's own wheel button", c.levels[1] == 0); c.wheelSays(7); c.read(t += 400); ok("nonsense is ignored", c.levels[1] == 0);
    k.off = true; for (int i = 0; i < 12; i++) c.read(t += 400); ok("ignition off sleeps", c.asleep); ok("still knows the car", c.fit.key().equals("seats B3+ wheel hold") && !c.fit.cools); ok("nothing sent while off", !c.set(0, 3, t));
    k.off = false; for (int i = 0; i < 3; i++) c.read(t += 400); ok("wakes", !c.asleep);
    Car cold = new Car(join(set(), s(-1, -1, -1, -1, 0, 0, -1, -1), b(2, 2, 0, 1))); cold.off = true; Cabin cc = start(cold); ok("started before the ignition: no seats, no cooling " + (cc.fit == null ? "none" : cc.fit.key()), cc.fit == null || cc.fit.seats == Fit.NOWHERE); cold.off = false; for (int i = 0; i < 14; i++) cc.read(t += 400); ok("then finds them " + cc.fit.key(), cc.fit.key().equals("seats B3+ wheel hold"));
    // a wheel that never tells
    Car q = new Car(join(set(), s(-1, -1, -1, -1, 0, 0, -1, -1), b(2, 2, 0, 1))); Cabin qc = start(q); qc.wheelSays(0); qc.set(1, 1, t); qc.read(t += 400); ok("taken at our word", qc.levels[1] == 1 && !qc.wheelTells());
    // like the IONIQ 6: all on the settings service, a wheel button that turns over
    Car i6 = new Car(join(set(), s(7, 2, 7, 2, 2, 2, 1, 0), b(-1, -1, -1, -1))); Cabin ic = start(i6); ok("ioniq " + ic.fit.key(), ic.fit.key().equals("seats S3c+c rear S3LR wheel press"));
    ok("cool high", ic.set(0, -3, t) && i6.sent.get(0).equals("setFrontSeatHeatDrvStep 5")); ic.read(t += 400); ok("reads cool", ic.levels[0] == -3); i6.sent.clear(); ic.set(1, 1, t); ok("pressed and let go", i6.sent.equals(Arrays.asList("setSWRC_SteeringwheelWarmerSet 1", "setSWRC_SteeringwheelWarmerSet 0")) && i6.down == 0); i6.sent.clear(); ic.set(1, 1, t += 100); ok("not pressed twice", i6.sent.isEmpty()); t += 9000; ic.read(t); ok("light says on", ic.levels[1] == 1); ic.set(1, 0, t); t += 9000; ic.read(t); ok("light says off", ic.levels[1] == 0);
    ok("rear", ic.set(3, 3, t) && i6.v.get("0getRearSeatHeat_LeftState") == 8); ok("rear doesn't cool", !ic.set(3, -1, t));
    // two levels, heat only, no passenger heat, no wheel
    Car two = new Car(join(set(), s(1, 2, 0, 0, 0, 0, 0, -1), b(-1, -1, -1, 0))); Cabin tc = start(two); ok("two " + tc.fit.key(), tc.fit.key().equals("seats S2")); tc.set(0, 2, t); ok("its high is 8", two.sent.get(0).equals("setFrontSeatHeatDrvStep 8")); tc.read(t += 400); ok("reads 2", tc.levels[0] == 2); ok("no third", !tc.set(0, 3, t)); ok("no passenger", !tc.set(2, 1, t));
    // rear seats on the body service
    Car rb = new Car(join(set(), s(-1, -1, -1, -1, -1, -1, -1, -1), b(2, 2, 1, 0))); Cabin rc = start(rb); ok("rear on body " + rc.fit.key(), rc.fit.key().equals("seats B3+ rear B2LR"));
    // only a wheel; nothing; no services at all; services that come late
    Cabin wc = start(new Car(join(set(), s(0, 0, 0, 0, 0, 0, 1, 0), b(0, 0, 0, 1)))); ok("only a wheel " + wc.fit.key(), wc.fit.key().equals("no seats wheel press") && !wc.asleep);
    Cabin nc = start(new Car(join(set(), s(0, 0, 0, 0, 0, 0, 0, -1), b(0, 0, 0, 0)))); ok("nothing", nc.fit == null && nc.asleep);
    Car none = new Car(); Cabin xc = start(none); ok("no services", xc.fit == null && xc.asleep && !xc.camera(t) && !xc.set(0, 1, t));
    Car late = new Car(join(set(), s(-1, -1, -1, -1, 0, 0, -1, -1), b(2, 2, 0, 1))); late.dead = true; Cabin lc = start(late); ok("not up yet", lc.asleep); late.dead = false; for (int i = 0; i < 12; i++) lc.read(t += 400); ok("found later", !lc.asleep); late.dead = true; for (int i = 0; i < 12; i++) lc.read(t += 400); ok("lost", lc.asleep); late.dead = false; for (int i = 0; i < 3; i++) lc.read(t += 400); ok("back", !lc.asleep);
    // the camera, and a moment after
    k.v.put("3isReverseStatus", 1); ok("reverse", c.camera(t)); k.v.put("3isReverseStatus", 0); ok("lingers", c.camera(t += 500)); ok("then gone", !c.camera(t += 1500));
    for (String l : c.check()) System.out.println("   " + l);
    System.out.println("cars: " + bad + " wrong"); System.exit(0);
  } }
