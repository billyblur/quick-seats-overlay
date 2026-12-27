#!/bin/sh
# Builds the package and a ready USB folder into dist/. See BUILDING.md for what it needs.
set -e
cd "$(dirname "$0")"
: "${ANDROID_JAR:?the path of android-30/android.jar}" "${D8_JAR:?the path of d8.jar}"
V=$(sed -n 's/^package-version=//p' package/NEMESIS.data)
B=build; O=$B/pkg
[ ! -e "$B" ] || { echo "move the old build folder away first"; exit 1; }
mkdir -p $B/stub $B/app $B/dex $B/gen $O/app $B/usb/packages dist
cp -r package/. $O/; cp NOTICE.txt res/drawable/icon.png $O/
chmod 755 $O/scripts/*.sh $O/svc/*.sh
javac -encoding UTF-8 --release 8 -nowarn -Xlint:-options -cp "$ANDROID_JAR" -d $B/stub $(find stub -name '*.java')
aapt package -f -M AndroidManifest.xml -S res -I "$ANDROID_JAR" -J $B/gen -F $B/u.apk
javac -encoding UTF-8 --release 8 -nowarn -Xlint:-options -cp "$ANDROID_JAR:$B/stub" -d $B/app $(find src $B/gen -name '*.java')
java -cp "$D8_JAR" com.android.tools.r8.D8 --release --min-api 19 --lib "$ANDROID_JAR" --classpath $B/stub --output $B/dex $(find $B/app -name '*.class')
(cd $B/dex && zip -q -X ../u.apk classes.dex)
if [ -z "$KEYSTORE" ]; then
  KEYSTORE=$B/throwaway.keystore; KEY_ALIAS=test; KEY_PASS=throwaway
  keytool -genkeypair -keystore $KEYSTORE -storetype JKS -storepass $KEY_PASS -keypass $KEY_PASS -alias $KEY_ALIAS -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Quick Seats test"
fi
jarsigner -keystore "$KEYSTORE" -storepass "$KEY_PASS" -sigalg SHA256withRSA -digestalg SHA-256 -signedjar $B/s.apk $B/u.apk "$KEY_ALIAS" > $B/sign.log
zipalign -f 4 $B/s.apk $O/app/QuickSeats.apk
(cd $O && zip -q -X -r ../usb/packages/quick.seats-overlay-$V.zip .)
printf '[nemesis]\nversion=1.0\ntype=install\npath=packages/quick.seats-overlay-%s.zip\n' "$V" > $B/usb/NEMESIS.data
cp $B/usb/packages/quick.seats-overlay-$V.zip dist/
(cd $B/usb && zip -q -X -r ../../dist/quick.seats-overlay-USB.zip .)
echo "made dist/quick.seats-overlay-$V.zip and dist/quick.seats-overlay-USB.zip"
