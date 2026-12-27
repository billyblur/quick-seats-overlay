package io.github.billyblur.quickseats;

import android.content.Context;
import com.hkmc.bcm.BCMTeleHeatingStatusListener;
import ontop.car.Cabin;

/** Hears from the car, through its own classes, when the wheel heater goes on or off. Some cars tell it nowhere else. */
final class WheelEar extends BCMTeleHeatingStatusListener {
    private final Cabin cabin;
    private WheelEar(Cabin c) { cabin = c; }
    @Override public void onRemoteTeleHeatingStatusChanged(int wheel, int defogger) { cabin.wheelSays(wheel); }

    /** false when this car hasn't got it */
    static boolean listen(Context c, Cabin cabin) throws Exception {
        Class<?> m = Class.forName("com.hkmc.bcm.BCMManager");
        Object manager = m.getConstructor(Context.class).newInstance(c);
        m.getMethod("addTeleHeatingStatusListener", BCMTeleHeatingStatusListener.class).invoke(manager, new WheelEar(cabin));
        kept = manager;
        return true;
    }
    private static Object kept; // it only listens while someone holds on to it
}
