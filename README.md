# YALE (Yet Another Lemu Emulator)

YALE is a retro game emulator for Android. It is a modified version of [Lemuroid](https://github.com/Swordfish90/Lemuroid) by Filippo Scognamiglio, changed in 2026, and is built on [Libretro](https://www.libretro.com/) cores.

<p>
  <img src="docs/screenshots/konsol.jpg" width="200" alt="Console list with Game Boy, Game Boy Color, Java ME, Nintendo DS and PlayStation">
  <img src="docs/screenshots/skin.jpg" width="200" alt="Console skin picker for Game Boy Color and Nintendo DS">
  <img src="docs/screenshots/j2me.jpg" width="200" alt="A J2ME test program running inside the built-in phone frame">
  <img src="docs/screenshots/about.jpg" width="200" alt="About page with the YALE icon and credits">
</p>

## What YALE adds to Lemuroid

- **Java ME (J2ME) games**, run by YALE's own engine on a phone frame with a keypad. No other app is needed.
- **Console skins**: device shells for Game Boy, Game Boy Color and Nintendo DS in portrait.
- **Core manager** to download or remove emulator cores ahead of time.
- **CHD support** and stronger automatic cover art.
- A redesigned Material 3 interface with light and dark themes.
- Indonesian translation.

### J2ME status

The engine is new and covers only a small part of MIDP.

- Games can fail to start if they use classes that are not implemented yet.
- Saves (RMS) and sound (tones, MIDI, WAV, MP3, AMR) are implemented but have not been tested with many games.
- The screen is fixed at 240x320.
- Android 8 or newer is required.

## Supported systems

Atari 2600, Atari 7800, Atari Lynx, NES, Super Nintendo, Game Boy, Game Boy Color, Game Boy Advance, Nintendo DS, Nintendo 3DS, Nintendo 64, Sega Master System, Sega Genesis (Mega Drive), Sega CD, Sega Game Gear, PlayStation, PlayStation Portable, PC Engine, Neo Geo Pocket, Neo Geo Pocket Color, WonderSwan, WonderSwan Color, FinalBurn Neo (arcade) and Java ME.

YALE ships no games. Use files you have the right to use.

## Features from Lemuroid

- Automatic save and restore of game states, and quick save/load
- ROM scanning and indexing, including zipped ROMs
- Customizable touch controls, gamepads and local multiplayer
- LCD/CRT display filters and HD mode
- Tilt input
- Android TV interface

## Building

You need JDK 17 and the Android SDK.

```sh
git clone --recurse-submodules https://github.com/andikatuluspangestu/yale-emulator.git
cd yale-emulator
./gradlew :lemuroid-app:assembleFreeDynamicDebug
```

A release build also needs your own `release.jks` in the project root, matching the `release` signing config in `lemuroid-app/build.gradle.kts`.

If the build runs out of memory, check whether `~/.gradle/gradle.properties` sets a smaller `org.gradle.jvmargs` than this project does, because it takes priority.

The Android application id is `id.yale.emulator`. Module and package names still use `lemuroid`.

## License and credits

YALE is free software under the [GNU General Public License v3.0](COPYING), the same license as Lemuroid.

- [Lemuroid](https://github.com/Swordfish90/Lemuroid) by Filippo Scognamiglio, which grew out of [Retrograde](https://github.com/retrograde/retrograde-android)
- [LibretroDroid](https://github.com/Swordfish90/LibretroDroid) and the Libretro cores, each under its own license
- R8/D8, used to run Java games, BSD 3-Clause License
- Console logos from [Simple Icons](https://simpleicons.org/) (CC0 1.0)

Console names and logos are trademarks of their owners and are used only to identify compatible systems. YALE is not affiliated with or endorsed by them.
