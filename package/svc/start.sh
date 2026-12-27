#!/system/bin/sh
# Quick Seats Overlay: starts the button once the screen is up, then ends. Nothing here stays running, and nothing here talks to the car.
export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin
APP=io.github.billyblur.quickseats
KEEP=/data/nemesis/quickseats
N=0
while [ "$(getprop sys.boot_completed)" != 1 ] && [ $N -lt 120 ]; do sleep 2; N=$((N+1)); done
# a folder of the app's own for its settings, so an update of the package doesn't lose them. Uninstalling takes it away
mkdir -p $KEEP
set -- $(ls -l -d /data/data/$APP)
case "$2" in
 u0_a*) chown $2 $KEEP; [ -f $KEEP/settings.txt ] && chown $2 $KEEP/settings.txt; rm -f $KEEP/settings.txt.new ;;
esac
chmod 700 $KEEP
N=0
while [ $N -lt 5 ]; do
 am startservice --user 0 -n $APP/.Side 2>&1 | grep -q Error || exit 0
 sleep 5; N=$((N+1))
done
exit 0
