#!/system/bin/sh
# Quick Seats Overlay changes nothing on the car, so there's nothing to put back: only the button has to go.
export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin
am force-stop io.github.billyblur.quickseats
exit 0
