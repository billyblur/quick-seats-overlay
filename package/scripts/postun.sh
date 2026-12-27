#!/system/bin/sh
# An update takes the old version off first, too, and must not lose the settings. NEMESIS runs this from a copy called postun-<id>.sh
# when it's really uninstalled, and from the package's own folder when it's an update. That's how the two are told apart.
export PATH=/sbin:/vendor/bin:/system/sbin:/system/bin:/system/xbin
case "$0" in
 */postun-quick.seats-overlay.sh)
  [ -d /data/nemesis/quickseats ] && rm -r /data/nemesis/quickseats
  exit 0 ;;
esac
# should another NEMESIS do it differently: the settings go when the app hasn't come back two minutes later
(
 trap '' HUP
 sleep 120
 [ -d /data/data/io.github.billyblur.quickseats ] || rm -r /data/nemesis/quickseats
) </dev/null >/dev/null 2>&1 &
exit 0
