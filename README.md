<img src="docs/logo.png" width="110" alt="Quick Seats Overlay's logo">

# Quick Seats Overlay

**One seat button that floats over CarPlay and every other screen.**

Turning on your seat shouldn't mean leaving your map. Tap the button, tap your seat, keep driving.

It's free and installs through [NEMESIS](https://github.com/xwtk/hmg_nemesis).

![The popup over CarPlay](docs/1-overlay.png)

![On CarPlay, the radio and the car's own map](docs/2-everywhere.png)

## What it does

- **Floats over everything:** CarPlay and the car's own screens. It gets out of the way for the reverse camera.
- **Drag it anywhere.** CarPlay and the car's own screens each remember their own spot.
- **Hold for your favourite:** one long press turns on the levels you picked. Hold again and it's all off.
- **Follows the car:** press the real seat button and it changes too. When the car turns a seat down by itself, you see it.
- **Only shows what your car has.** It asks the car, so there's nothing to set up.

## Make it yours

A solid button, a see-through one, only the seat, or a thin line at the edge that hardly shows:

![Four kinds of button](docs/4-buttons.png)

Five looks, and ten themes that work on all of them:

![Five looks](docs/3-looks.png)

![The app](docs/5-app.png)

![Favourite and extras](docs/6-favourite.png)

There's a switch for right-hand drive too.

## Which cars

| Car | State |
|---|---|
| Elantra Hybrid 2025, Canada (`CN7HEVPE.CAN`, software 260903) | Made for and tested on this one |
| Other Gen5W cars | Not tested yet. NEMESIS doesn't show them as compatible for now |

It has code for cooled seats, heated rear seats and seats with two levels, but nobody has tried those in a real car yet. If your car has them and you'd like to help, please open an issue.

## Install

You need NEMESIS on the head unit (made with 1.18.0).

1. Download `quick.seats-overlay-USB.zip` from [Releases](../../releases).
2. Unzip it onto a FAT32 USB stick, so `NEMESIS.data` is at the top.
3. With the car on and in Park, plug it in and confirm.
4. The button shows up after a few seconds. Open **Quick Seats** to change how it looks.

## What it does to your car

- It sets the seats and the wheel heater through the head unit's own services, the same ones its own screens use.
- It reads their levels, and whether a camera is showing.
- It doesn't write to `/system` and uses no LivePatch.
- A short script starts it as root when the screen comes on, and then ends. The app itself runs as a normal app.
- It has no internet permission. Nothing leaves the car.

Set it up while parked, and keep your eyes on the road.

## Something doesn't work?

Open the app, tap the version number at the top right, and put a photo of that page in an [issue](../../issues).

## Remove

Uninstall it in NEMESIS Manager. That deletes its settings too. Updates keep them.

## Build

You need JDK 17, the Android SDK (platform 30, `aapt`, `zipalign`) and [D8](https://developer.android.com/tools/d8).

```sh
ANDROID_JAR=/path/to/android-30/android.jar D8_JAR=/path/to/d8.jar ./build.sh
```

Without `KEYSTORE`, `KEY_ALIAS` and `KEY_PASS` it signs with a throwaway key.

## Thanks

- [xwtk](https://github.com/xwtk) for NEMESIS.
- Auto Seat and Cold-start Heat, for showing which numbers the car uses for the seats (see [NOTICE.txt](NOTICE.txt)).

Built by [billyblur](https://github.com/billyblur) with Claude. Not affiliated with Hyundai or Apple. You use it at your own risk.

[MIT licence](LICENSE)

*Pictures show the real app. The CarPlay, radio and map screens behind the button are drawings.*
