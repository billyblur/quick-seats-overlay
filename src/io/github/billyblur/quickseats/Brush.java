package io.github.billyblur.quickseats;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import coach.ui.Pen;
import java.util.LinkedHashMap;
import java.util.Map;

/** Draws the pages on an Android canvas. */
final class Brush implements Pen {
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG), type = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
    private final Typeface[] faces = { Typeface.create("sans-serif-light", Typeface.NORMAL), Typeface.create("sans-serif", Typeface.NORMAL), Typeface.create("sans-serif", Typeface.BOLD), Typeface.create("sans-serif", Typeface.BOLD) };
    private final RectF rect = new RectF();
    Canvas canvas;
    float scale = 1; // pixels for each point: how sharp a kept picture has to be

    Brush() {
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        fill.setDither(true);
    }

    public void box(double x, double y, double w, double h, double r, int color) {
        fill.setColor(color);
        rect.set((float) x, (float) y, (float) (x + w), (float) (y + h));
        float q = (float) Math.min(r, Math.min(w, h) / 2);
        if (q > 0) canvas.drawRoundRect(rect, q, q, fill); else canvas.drawRect(rect, fill);
    }
    public void arc(double cx, double cy, double r, double thick, double start, double sweep, int color) {
        stroke.setColor(color);
        stroke.setStrokeWidth((float) thick);
        rect.set((float) (cx - r), (float) (cy - r), (float) (cx + r), (float) (cy + r));
        canvas.drawArc(rect, (float) start, (float) sweep, false, stroke);
    }
    public void line(double x1, double y1, double x2, double y2, double thick, int color) {
        stroke.setColor(color);
        stroke.setStrokeWidth((float) thick);
        canvas.drawLine((float) x1, (float) y1, (float) x2, (float) y2, stroke);
    }
    public double width(String s, double size, int weight) {
        type.setTypeface(faces[weight]);
        type.setTextSize((float) size);
        type.setTextSkewX(weight == SLANT ? -0.14f : 0);
        return type.measureText(s);
    }
    public void text(String s, double x, double baseline, double size, int weight, int align, int color) {
        type.setTypeface(faces[weight]);
        type.setTextSize((float) size);
        type.setTextSkewX(weight == SLANT ? -0.14f : 0);
        type.setColor(color);
        type.setTextAlign(align == CENTER ? Paint.Align.CENTER : align == RIGHT ? Paint.Align.RIGHT : Paint.Align.LEFT);
        canvas.drawText(s, (float) x, (float) baseline, type);
    }

    // ---- for the themes

    private static Shader down(double y0, double y1, int top, int bottom) { return new LinearGradient(0, (float) y0, 0, (float) y1, top, bottom, Shader.TileMode.CLAMP); }

    public void fade(double x, double y, double w, double h, double r, int top, int bottom) {
        fill.setShader(down(y, y + h, top, bottom));
        box(x, y, w, h, r, 0xff000000);
        fill.setShader(null);
    }
    public void rim(double x, double y, double w, double h, double r, double thick, int from, int to) {
        stroke.setColor(0xff000000);
        stroke.setStrokeWidth((float) thick);
        stroke.setShader(new LinearGradient((float) x, (float) y, (float) (x + w * 0.7), (float) (y + h), from, to, Shader.TileMode.CLAMP));
        rect.set((float) x, (float) y, (float) (x + w), (float) (y + h));
        float q = (float) Math.min(r, Math.min(w, h) / 2);
        canvas.drawRoundRect(rect, q, q, stroke);
        stroke.setShader(null);
    }
    public void disc(double cx, double cy, double r, double gx, double gy, double gr, float[] at, int[] colors) {
        fill.setColor(0xff000000);
        fill.setShader(new RadialGradient((float) gx, (float) gy, (float) gr, colors, at, Shader.TileMode.CLAMP));
        canvas.drawCircle((float) cx, (float) cy, (float) r, fill);
        fill.setShader(null);
    }
    /** the same outline again is the same Path again: the graphics chip then keeps its picture of it */
    private static final class Way { double[] v; boolean closed; Path p; }
    private final Map<Integer, Way> ways = new LinkedHashMap<Integer, Way>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Integer, Way> e) { return size() > 160; }
    };
    private Path way(double[] v, boolean closed) {
        int key = java.util.Arrays.hashCode(v) * 2 + (closed ? 1 : 0);
        Way w = ways.get(key);
        if (w != null && w.closed == closed && java.util.Arrays.equals(w.v, v)) return w.p;
        w = new Way(); w.v = v.clone(); w.closed = closed; w.p = new Path();
        for (int i = 0; i + 1 < v.length; i += 2) if (i == 0) w.p.moveTo((float) v[0], (float) v[1]); else w.p.lineTo((float) v[i], (float) v[i + 1]);
        if (closed) w.p.close();
        ways.put(key, w);
        return w.p;
    }
    public void shape(double[] v, int top, int bottom) {
        double least = v[1], most = v[1];
        for (int i = 3; i < v.length; i += 2) { least = Math.min(least, v[i]); most = Math.max(most, v[i]); }
        fill.setColor(top);
        if (top != bottom) { fill.setColor(0xff000000); fill.setShader(down(least, most, top, bottom)); }
        canvas.drawPath(way(v, true), fill);
        fill.setShader(null);
    }
    public void path(double[] v, boolean closed, double thick, int color) {
        stroke.setColor(color);
        stroke.setStrokeWidth((float) thick);
        canvas.drawPath(way(v, closed), stroke);
    }
    public void neon(String s, double cx, double base, double size, int top, int bottom, int glow) {
        type.setShadowLayer((float) (size * 0.13), 0, 0, glow);
        text(s, cx, base, size, BOLD, CENTER, glow);
        type.clearShadowLayer();
        type.setShader(down(base - size * 0.72, base, top, bottom));
        text(s, cx, base, size, BOLD, CENTER, 0xff000000);
        type.setShader(null);
    }

    public void slope(String s, double cx, double base, double size, int color, double up) {
        int save = canvas.save();
        canvas.translate((float) cx, (float) base);
        canvas.skew(0, (float) -up);
        text(s, 0, 0, size, BOLD, CENTER, color);
        canvas.restoreToCount(save);
    }

    public void turned(String s, double x, double y, double angle, double size, int weight, int color) {
        int save = canvas.save();
        canvas.rotate((float) angle, (float) x, (float) y);
        text(s, x, y, size, weight, CENTER, color);
        canvas.restoreToCount(save);
    }

    private final Map<String, Bitmap> pictures = new LinkedHashMap<String, Bitmap>(8, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<String, Bitmap> e) { return size() > 24; }
    };
    private final Paint copy = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);

    public void layer(String key, double see, double x, double y, double w, double h, Drawing d) {
        int pw = Math.max(1, (int) Math.ceil(w * scale)), ph = Math.max(1, (int) Math.ceil(h * scale));
        String name = key + " " + pw + " " + ph;
        Bitmap b = pictures.get(name);
        if (b == null) {
            try {
                b = Bitmap.createBitmap(pw, ph, Bitmap.Config.ARGB_8888);
            } catch (OutOfMemoryError e) { // straight onto the screen then
                pictures.clear();
                int save = canvas.save();
                canvas.translate((float) x, (float) y);
                d.on(this);
                canvas.restoreToCount(save);
                return;
            }
            Brush q = new Brush();
            q.canvas = new Canvas(b);
            q.canvas.scale(scale, scale);
            q.scale = scale;
            d.on(q);
            pictures.put(name, b);
            int all = 0;
            for (Bitmap k : pictures.values()) all += 4 * k.getWidth() * k.getHeight();
            java.util.Iterator<Bitmap> old = pictures.values().iterator(); // the one used longest ago comes first
            while (all > 20000000 && pictures.size() > 1) { Bitmap k = old.next(); all -= 4 * k.getWidth() * k.getHeight(); old.remove(); } // three pages at most
        }
        rect.set((float) x, (float) y, (float) (x + pw / scale), (float) (y + ph / scale));
        copy.setAlpha((int) Math.round(255 * see));
        canvas.drawBitmap(b, null, rect, copy);
    }
}
