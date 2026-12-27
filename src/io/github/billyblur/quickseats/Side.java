package io.github.billyblur.quickseats;

import android.app.ActivityManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.os.PowerManager;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import java.util.List;
import ontop.ui.Dock;

/**
 * What floats over the other apps. Three small windows, each only as big as it has to be: the round button, the panel (or a few words) while there is one,
 * and an empty one that takes the touches, so the shadows never stand in anyone's way.
 */
public final class Side extends Service {
    private Core core;
    private Dock dock;
    private WindowManager windows;
    private float scale = 1;
    private Pane button, under;
    private View touch;
    private WindowManager.LayoutParams touchAt;
    private boolean refused, down, running;

    @Override public IBinder onBind(Intent i) { return null; }
    @Override public int onStartCommand(Intent i, int flags, int id) { return START_STICKY; }

    @Override public void onCreate() {
        super.onCreate();
        core = Core.get(this);
        dock = core.dock;
        windows = (WindowManager) getSystemService(WINDOW_SERVICE);
        android.util.DisplayMetrics m = new android.util.DisplayMetrics();
        windows.getDefaultDisplay().getRealMetrics(m);
        scale = Math.min(m.widthPixels / 1920f, m.heightPixels / 720f);
        core.news = new Core.News() { @Override public void read(boolean changed) { beat(changed); } };
    }
    @Override public void onDestroy() {
        core.news = null;
        core.main.removeCallbacks(frame);
        clear();
        super.onDestroy();
    }

    // ---- when to draw

    /** a few times a second, after every look at the car */
    private void beat(boolean changed) {
        long now = SystemClock.elapsedRealtime();
        boolean was = dock.hidden; int place = dock.place;
        dock.hidden = core.asleep || core.camera || MainActivity.front || !((PowerManager) getSystemService(POWER_SERVICE)).isScreenOn();
        if (!dock.hidden) dock.place = projection(now) ? 0 : 1;
        if (changed || was != dock.hidden || place != dock.place || MainActivity.changed) { MainActivity.changed = false; run(); }
        else if (!running) { dock.tick(now); if (dock.busy(now)) run(); }
    }
    private void run() { if (!running) { running = true; core.main.post(frame); } }

    private long measured, frames, longest, spent;
    private final Runnable frame = new Runnable() {
        @Override public void run() {
            long now = SystemClock.elapsedRealtime();
            dock.tick(now);
            lay();
            if (dock.dirty) { dock.dirty = false; core.save(); }
            if (measured > 0 && now - measured < 400) { long d = now - measured; frames++; spent += d; longest = Math.max(longest, d); if (frames % 50 == 0) core.speed = spent / frames + " ms a picture, longest " + longest + " ms"; }
            if (dock.busy(now)) { measured = now; core.main.postDelayed(this, 16); } else { measured = 0; running = false; }
        }
    };

    private long looked;
    private boolean there;
    /** CarPlay or Android Auto is in front */
    private boolean projection(long now) {
        if (now - looked < 900) return there;
        looked = now;
        try {
            List<ActivityManager.RunningTaskInfo> top = ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).getRunningTasks(1);
            String name = top.isEmpty() ? "" : top.get(0).topActivity.getPackageName();
            there = name.contains(".dipo") || name.equals("com.google.android.projection.sink");
        } catch (RuntimeException e) { there = false; }
        return there;
    }

    // ---- the windows

    private WindowManager.LayoutParams params(boolean touchable) {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(1, 1, WindowManager.LayoutParams.TYPE_SYSTEM_ALERT,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
                        | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED | (touchable ? WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH : WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE), PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        p.windowAnimations = 0;
        return p;
    }
    /** true when it has moved or changed its size */
    private boolean set(WindowManager.LayoutParams p, double[] a) {
        int x = (int) Math.floor(a[0] * scale), y = (int) Math.floor(a[1] * scale), w = (int) Math.ceil(a[2] * scale) + 1, h = (int) Math.ceil(a[3] * scale) + 1;
        if (p.x == x && p.y == y && p.width == w && p.height == h) return false;
        p.x = x; p.y = y; p.width = w; p.height = h;
        return true;
    }

    /** a window something is drawn in */
    private final class Pane extends View {
        final WindowManager.LayoutParams at = params(false);
        final boolean round;
        private final Brush brush = new Brush();
        Pane(Context c, boolean round) { super(c); this.round = round; }
        @Override protected void onDraw(Canvas c) {
            long now = SystemClock.elapsedRealtime();
            c.translate(-at.x, -at.y);
            c.scale(scale, scale);
            brush.canvas = c;
            brush.scale = scale;
            if (round) dock.button(brush, now); else dock.under(brush, now);
        }
    }
    private Pane pane(Pane p, double[] a, boolean round) {
        if (a == null) { if (p != null) gone(p); return null; }
        if (p == null) { p = new Pane(this, round); set(p.at, a); if (!add(p, p.at)) return null; }
        else if (set(p.at, a)) windows.updateViewLayout(p, p.at);
        p.invalidate();
        return p;
    }
    private boolean add(View v, WindowManager.LayoutParams p) {
        try { windows.addView(v, p); return true; }
        catch (RuntimeException e) { refused = true; Log.w(Core.TAG, "window: " + e); return false; } // not allowed here: don't try again and again
    }
    private void gone(View v) { try { windows.removeView(v); } catch (RuntimeException e) { } }
    private void clear() { under = pane(under, null, false); button = pane(button, null, true); if (touch != null) gone(touch); touch = null; }

    private void lay() {
        if (refused) return;
        if (!dock.visible()) { if (!down) clear(); return; }
        double r = dock.reach();
        under = pane(under, dock.underArea(), false);
        button = pane(button, new double[] { dock.middleX() - r, dock.middleY() - r, 2 * r, 2 * r }, true);
        if (down || refused) return; // under a finger the window stays, or the touch would be lost
        double[] a = dock.touchArea();
        if (touch == null) { touch = new Touch(this); touchAt = params(true); set(touchAt, a); if (!add(touch, touchAt)) touch = null; }
        else if (set(touchAt, a)) windows.updateViewLayout(touch, touchAt);
    }

    private final class Touch extends View {
        Touch(Context c) { super(c); }
        @Override public boolean onTouchEvent(MotionEvent e) {
            long now = SystemClock.elapsedRealtime();
            double x = e.getRawX() / scale, y = e.getRawY() / scale;
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: down = true; dock.down(x, y, now); break;
                case MotionEvent.ACTION_MOVE: dock.drag(x, y, now); break;
                case MotionEvent.ACTION_UP: down = false; dock.up(x, y, now); core.save(); break;
                case MotionEvent.ACTION_CANCEL: down = false; dock.cancel(now); break;
                case MotionEvent.ACTION_OUTSIDE: dock.outside(); break;
                default: return true;
            }
            run();
            return true;
        }
    }
}
