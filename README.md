# FlexyType

<p align="center">
  <img src="docs/images/flexytype_logo.webp" width="160" alt="FlexyType logo"/>
</p>

An open-source Android keyboard controlled with swipes, inspired by Fleksy and based on
[LeanType](https://github.com/LeanBitLab/LeanType).

FlexyType is an independent project. It is not affiliated with or endorsed by Fleksy or LeanBitLab.

## What it adds to LeanType

- **Swipes instead of keys**: right for space, left to delete a word, up and down to change the word. Each one can be turned off.
- **Invisible keyboard**: crystal, shadow and fully invisible modes, with the app visible behind the keys.
- **Chameleon theme**: the keyboard takes the color of the app you are using. There are more themes, and you can create your own.
- **Top bar with pages**: suggestions, saved phrases, numbers and tools. You choose which ones are shown.
- **AI correction you control**: accept, skip or copy each fix separately.
- **Look**: V-shaped or spread letters, key popup shapes and effects, and several fonts.

Everything else comes from LeanType, see its [feature guide](docs/FEATURES.md). Glide typing is not available, as it
needs the same swipes.

## Download

Get the APK from the [releases page](https://github.com/elecu/FlexyType/releases/latest).

## Build

```sh
./gradlew assembleStandardOptimized
```

## Support

FlexyType is free. If you like it, you can support either project, or both:

- **FlexyType**: [Buy Me a Coffee](https://buymeacoffee.com/cowboyedwin). These donations go to the developer of FlexyType.
- **LeanType**, the base of this keyboard: [GitHub Sponsors](https://github.com/sponsors/LeanBitLab) or
  [Open Collective](https://opencollective.com/leanbitlab-org). These donations go to LeanBitLab, not to FlexyType.

## Credits and license

Based on [LeanType](https://github.com/LeanBitLab/LeanType) by LeanBitLab, which is built on
[HeliBoard](https://github.com/Helium314/HeliBoard) by Helium314,
[OpenBoard](https://github.com/openboard-team/openboard) and
[AOSP LatinIME](https://android.googlesource.com/platform/packages/inputmethods/LatinIME/), with
[llama.cpp](https://github.com/ggerganov/llama.cpp),
[llamacpp-kotlin](https://github.com/ljcamargo/llamacpp-kotlin) and
[whisper.cpp](https://github.com/ggerganov/whisper.cpp). Thanks to all
[LeanType contributors](https://github.com/LeanBitLab/LeanType/graphs/contributors).

Licensed under [GPL-3.0](LICENSE).
