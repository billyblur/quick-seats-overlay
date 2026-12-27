<img src="docs/logo.png" width="110" alt="Quick Seats Overlay's logo">

# Quick Seats Overlay

**One seat button that floats over CarPlay and every other screen.**

Turning on your seat shouldn't mean leaving your map. Tap the button, tap your seat, keep driving.

It's free and installs from a USB stick through [NEMESIS](https://github.com/xwtk/hmg_nemesis).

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

## Compatibility

| Car | |
|---|---|
| 2025 Elantra Hybrid, Canada | ✅ Tested. It's my own car |
| Other Elantra Hybrids with the Gen5W screen | Should work. Not confirmed yet |
| Other cars with the Gen5W screen | Want yours next? Open an [issue](../../issues) with your car and year |

Cooled seats, heated rear seats and seats with two levels are already built in. My car doesn't have them, so if yours does, I'd love to hear how it goes.

## Install

You need [NEMESIS](https://github.com/xwtk/hmg_nemesis) on your car.

1. Download `quick.seats-overlay-USB.zip` from [Releases](../../releases).
2. Unzip it onto a USB stick (FAT32).
3. With the car on and in Park, plug it in and confirm.
4. The button shows up after a few seconds. Open **Quick Seats** to change how it looks.

**To uninstall,** use NEMESIS Manager like for any other package. Updates keep your settings.

## Good to know

- **It works like the car's own seat buttons.** It uses the same controls as the car's own screen, and nothing turns on unless you tap it.
- **Nothing leaves your car.** The app has no internet access.

## How it works

It asks the car's own services which seats you have and what level they're on, and sends your taps the same way. NEMESIS starts it with a short script that runs with root access, and after that it's a normal app. It doesn't change any of the car's own files.

Want to build it yourself? See [BUILDING.md](BUILDING.md).

## Something not right?

Open the app, tap the version number at the top right, and put a photo of that page in an [issue](../../issues). It shows me what your car answers, so I can fix it.

## Credits

- [NEMESIS](https://github.com/xwtk/hmg_nemesis) by xwtk, which makes all of this possible
- Auto Seat and Cold-start Heat, for showing which numbers the car uses for the seats (see [NOTICE.txt](NOTICE.txt))

Built by [billyblur](https://github.com/billyblur) with Claude.

*Pictures show the real app. The CarPlay, radio and map screens behind the button are drawings.*

## Disclaimer

Quick Seats Overlay is a personal project and isn't affiliated with Hyundai or Apple. Changing your car's head unit is at your own risk. Set things up while parked.

[MIT licence](LICENSE)
