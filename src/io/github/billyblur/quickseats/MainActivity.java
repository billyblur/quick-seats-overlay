package io.github.billyblur.quickseats;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import ontop.ui.Setup;

/** The app: where everything is chosen. */
public final class MainActivity extends Activity {
    /** the button that floats stays away while this is in front; and something was chosen here */
    static volatile boolean front, changed;
    private Page page;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        page = new Page(this);
        setContentView(page);
        startService(new Intent(this, Side.class));
    }
    @Override protected void onResume() { super.onResume(); front = true; page.invalidate(); }
    @Override protected void onPause() { super.onPause(); front = false; changed = true; }

    private static final class Page extends View {
        private final Core core;
        private final Setup setup;
        private final Brush brush = new Brush();
        Page(Context c) {
            super(c);
            core = Core.get(c);
            setup = new Setup(core.dock, "Version " + Core.VERSION, new Runnable() { @Override public void run() { changed = true; core.save(); } });
            setup.check = new Setup.Check() { @Override public String[] lines() { return core.check(); } };
        }
        private float scale() { return Math.min(getWidth() / 1920f, getHeight() / (float) Setup.LOW); }
        private float left() { return (getWidth() - 1920 * scale()) / 2; }
        @Override protected void onDraw(Canvas c) {
            float k = scale();
            if (k <= 0) return;
            long now = SystemClock.elapsedRealtime();
            setup.tick(now);
            c.drawColor(0xff07090c);
            setup.high(getHeight() / k);
            c.translate(left(), 0);
            c.scale(k, k);
            brush.canvas = c;
            brush.scale = k;
            setup.draw(brush, now);
            if (front) postInvalidateDelayed(16);
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = (e.getX() - left()) / scale(), y = e.getY() / scale();
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) setup.down(x, y);
            else if (e.getActionMasked() == MotionEvent.ACTION_UP) setup.up(x, y, SystemClock.elapsedRealtime());
            invalidate();
            return true;
        }
    }
}
