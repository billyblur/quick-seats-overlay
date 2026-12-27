package io.github.billyblur.quickseats;

import android.os.IBinder;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import ontop.car.Calls;

/** Asks the car's services through the interfaces the car itself brings, so by name, whatever their numbers are on this firmware. */
final class Binders implements Calls {
    private static final String[][] NAMES = { { "com.hkmc.micom.usm", "com.hkmc.usm.IUSMService" }, { "com.hkmc.micom.bcm", "com.hkmc.bcm.IBCMService" }, { "com.hkmc.vr", "com.hkmc.vr.IVRService" }, { "com.hkmc.micom.pgs", "com.hkmc.pgs.IPgsService" } };
    private final Object[] services = new Object[4];
    private final long[] rest = new long[4];
    private final Map<String, Method> methods = new HashMap<String, Method>();
    String trouble = "";

    private Method method(int s, String call, int with) {
        String key = s + call + with;
        if (methods.containsKey(key)) return methods.get(key);
        Method m = null;
        try {
            m = with == 0 ? Class.forName(NAMES[s][1]).getMethod(call) : Class.forName(NAMES[s][1]).getMethod(call, int.class);
            m.setAccessible(true);
        } catch (Throwable notHere) { }
        methods.put(key, m);
        return m;
    }
    @Override public boolean has(int s, String call) { return method(s, call, call.startsWith("set") ? 1 : 0) != null; }

    @Override public Integer ask(int s, String call, int... with) {
        Method m = method(s, call, with.length);
        long now = android.os.SystemClock.elapsedRealtime();
        if (m == null || now < rest[s]) return null;
        try {
            if (services[s] == null) {
                IBinder b = (IBinder) Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, NAMES[s][0]);
                if (b == null) { rest[s] = now + 3000; return null; } // not up yet
                services[s] = Class.forName(NAMES[s][1] + "$Stub").getMethod("asInterface", IBinder.class).invoke(null, b);
            }
            Object r = with.length == 0 ? m.invoke(services[s]) : m.invoke(services[s], with[0]);
            return r instanceof Boolean ? (Boolean) r ? 1 : 0 : r instanceof Number ? ((Number) r).intValue() : 0;
        } catch (Throwable e) {
            Throwable t = e instanceof InvocationTargetException && e.getCause() != null ? e.getCause() : e;
            trouble = call + ": " + t;
            services[s] = null;
            rest[s] = now + 3000;
            return null;
        }
    }
}
