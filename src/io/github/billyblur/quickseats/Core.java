package io.github.billyblur.quickseats;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import ontop.car.Cabin;
import ontop.ui.Dock;
import ontop.ui.Heat;
import ontop.ui.Keep;

/** The one button there is, shared by the app and by what floats over the others, and the thread that talks to the car. */
final class Core {
    static final String TAG = "QuickSeats", VERSION = "1.0.0";
    private static Core one;
    static synchronized Core get(Context c) { if (one == null) one = new Core(c.getApplicationContext()); return one; }

    /** outside the app, so an update of the package doesn't lose it; made by the package's start script */
    private static final File FILE = new File("/data/nemesis/quickseats/settings.txt");

    final Dock dock;
    final Handler main = new Handler(Looper.getMainLooper());
    private final Context context;
    private final Handler car;
    private final Binders calls = new Binders();
    final Cabin cabin = new Cabin(calls);
    private final SharedPreferences prefs;
    private String kept = "";
    /** told on the main thread after every look at the car; changed: something is different now */
    interface News { void read(boolean changed); }
    News news;
    volatile boolean camera, asleep = true;
    private boolean ear, earRefused;
    private String fitted = "";
    String speed = "";

    private Core(Context c) {
        context = c;
        prefs = c.getSharedPreferences("settings", Context.MODE_PRIVATE);
        HandlerThread t = new HandlerThread("car");
        t.start();
        car = new Handler(t.getLooper());
        dock = new Dock(new Dock.Car() {
            @Override public void heat(final int what, final int level) {
                car.post(new Runnable() { @Override public void run() {
                    boolean ok = cabin.set(what, level, SystemClock.elapsedRealtime());
                    Log.i(TAG, cabin.last + (ok ? "" : " " + calls.trouble));
                    look.run();
                } });
            }
        });
        dock.calm = true;
        for (Heat h : dock.heats) h.here = false; // until the car has said so
        kept = load();
        Keep.read(dock, kept);
        car.post(look);
    }

    private final Runnable look = new Runnable() {
        @Override public void run() {
            car.removeCallbacks(this);
            long now = SystemClock.elapsedRealtime();
            try {
                cabin.read(now);
                camera = cabin.camera(now);
            } catch (Throwable e) { // one odd answer must not end it
                Log.w(TAG, "look: " + e);
            }
            final int[] levels = cabin.levels.clone();
            final boolean sleeps = cabin.asleep, cam = camera;
            final ontop.ui.Fit fit = cabin.fit;
            main.post(new Runnable() { @Override public void run() { heard(levels, sleeps, cam, fit); } });
            car.postDelayed(this, sleeps ? 1500 : 400);
        }
    };
    private boolean cameraWas;
    private void heard(int[] levels, boolean sleeps, boolean cam, ontop.ui.Fit fit) {
        long now = SystemClock.elapsedRealtime();
        boolean changed = sleeps != asleep || cam != cameraWas;
        if (fit != null && !fit.key().equals(fitted)) { fitted = fit.key(); fit.onto(dock.heats); changed = true; Log.i(TAG, "this car: " + fitted); }
        for (int i = 0; i < 5; i++) if (dock.heats[i].here && levels[i] != Cabin.UNKNOWN && dock.heats[i].says != levels[i] | dock.heats[i].waiting()) { dock.heats[i].heard(levels[i], now); changed = true; }
        if (asleep && !sleeps) dock.fresh(now);
        asleep = sleeps; cameraWas = cam;
        if (!ear && !earRefused && cabin.listens()) try {
            ear = WheelEar.listen(context, cabin);
        } catch (Throwable e) { // then what was asked for has to do
            earRefused = true;
            Log.w(TAG, "wheel: " + e);
        }
        if (news != null) news.read(changed);
    }

    String[] check() {
        String[] c = cabin.check(), all = java.util.Arrays.copyOf(c, c.length + 3);
        all[c.length] = "wheel listener " + (ear ? "on" : earRefused ? "refused" : "not needed") + ", trouble: " + (calls.trouble.length() == 0 ? "none" : calls.trouble);
        all[c.length + 1] = "drawing: " + (speed.length() == 0 ? "not measured yet" : speed);
        all[c.length + 2] = "Quick Seats Overlay " + VERSION + ", " + android.os.Build.DISPLAY;
        return all;
    }

    // ---- what its owner chose

    private String load() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream(FILE), "UTF-8"));
            try { String l = in.readLine(); if (l != null && l.length() > 4) return l; } finally { in.close(); }
        } catch (Exception none) { }
        return prefs.getString("all", "");
    }
    void save() {
        final String s = Keep.text(dock);
        if (s.equals(kept)) return;
        kept = s;
        prefs.edit().putString("all", s).apply();
        car.post(new Runnable() { @Override public void run() {
            try {
                File next = new File(FILE.getPath() + ".new");
                FileOutputStream out = new FileOutputStream(next);
                try { out.write((s + "\n").getBytes("UTF-8")); out.getFD().sync(); } finally { out.close(); }
                if (!next.renameTo(FILE)) Log.w(TAG, "settings not kept");
            } catch (Exception e) { Log.w(TAG, "settings: " + e); }
        } });
    }
}
