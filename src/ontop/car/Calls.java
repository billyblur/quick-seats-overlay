package ontop.car;

/** Asks one of the car's own services something. */
public interface Calls {
    int SETTINGS = 0, BODY = 1, VOICE = 2, CAMERAS = 3;
    /** the answer, 0 or 1 for a yes or no, 0 for a call without one; null when this car doesn't have the call or it failed */
    Integer ask(int service, String call, int... with);
    /** whether this car has the call at all */
    boolean has(int service, String call);
}
