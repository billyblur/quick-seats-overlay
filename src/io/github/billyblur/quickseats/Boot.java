package io.github.billyblur.quickseats;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Starts the button with the car's screen. */
public final class Boot extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) { c.startService(new Intent(c, Side.class)); }
}
