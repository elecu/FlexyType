<p align="center">
  <img src="docs/images/flexytype_logo.webp" width="150" alt="FlexyType logo"/>
</p>

<h1 align="center">FlexyType</h1>

<p align="center">
  <b>An open-source Android keyboard you control with swipes.</b><br/>
  A fork of <a href="https://github.com/LeanBitLab/LeanType">LeanType</a>, inspired by Fleksy.
</p>

<p align="center">
  <a href="https://github.com/elecu/FlexyType/releases/latest"><img src="https://img.shields.io/github/v/release/elecu/FlexyType?label=download&color=6cc5b9" alt="Latest release"/></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-GPL--3.0-6cc5b9" alt="Licence: GPL-3.0"/></a>
  <img src="https://img.shields.io/badge/Android-6.0%2B-6cc5b9" alt="Android 6.0 or later"/>
</p>

<p align="center">
  <img src="docs/images/flexytype/keyboard.webp" width="400" alt="The keyboard in the Jet Black theme"/>
</p>

FlexyType takes the engine of LeanType, with its dictionaries, autocorrection, clipboard and AI tools, and gives it
the quick swipes and the clean look that made Fleksy a favourite.

> FlexyType is an independent project. It is not affiliated with, or endorsed by, Fleksy or LeanBitLab, and it
> contains no Fleksy code or artwork.

## The essential gestures

| Swipe | What it does |
| :---: | --- |
| **→** | Adds a space and corrects the word |
| **←** | Deletes the last word |
| **↑ ↓** | Moves through the suggestions for the word |
| **Two fingers ← →** | Switches language |
| **Two fingers ↑ ↓** | Resizes the keyboard or makes it invisible |

Each one-finger swipe can be turned off separately, and a tutorial in the settings lets you practise.

## What FlexyType adds to LeanType

### A keyboard that gets out of the way

Crystal, shadow and fully invisible modes let the app show through the keys, and the app keeps its full size.

<p align="center">
  <img src="docs/images/flexytype/crystal.webp" width="380" alt="Crystal mode: glass keys over the app"/>
  <img src="docs/images/flexytype/shadow.webp" width="380" alt="Shadow mode: only a hint of the letters"/>
</p>

### Colours and character

- **Chameleon** takes its colour from the app you are using.
- **More than 30 themes**, plus a builder for your own, with colours or a photograph.
- **Key pop-ups** in several shapes, including hearts, with rainbow and firework effects.
- **Layout and fonts**: letters in a V shape or spread out, bundled fonts and seven keyboard heights.

<p align="center">
  <img src="docs/images/flexytype/themes.webp" width="300" alt="Theme picker"/>
  <img src="docs/images/flexytype/popups.webp" width="380" alt="Heart-shaped key pop-ups in rainbow colours"/>
</p>

### A top bar with pages

Swipe the bar sideways to move between suggestions, saved phrases, numbers, tools, text editing and app shortcuts.
You choose which pages and icons appear.

<p align="center">
  <img src="docs/images/flexytype/bar_phrases.webp" width="560" alt="Top bar with saved phrases"/>
</p>

### AI corrections on your terms

LeanType replaces your text with the corrected version. FlexyType shows each correction first, so you can accept it,
copy it or ignore it.

<p align="center">
  <img src="docs/images/flexytype/bar_review.webp" width="560" alt="Top bar with individual corrections to accept"/>
</p>

### And also

- A configurable **magic button** next to the space bar: emoji, voice, comma, language, settings or autocorrection.
- **Updates from within the app**: it finds, downloads and verifies new versions, and Android asks before installing.
- **Faster opening**: the toolbar is no longer rebuilt every time the keyboard appears.

## What FlexyType removes or changes

| In LeanType | In FlexyType |
| --- | --- |
| Glide typing and its gesture library | Removed: it needs the same swipes |
| Flick typing | Hidden, for the same reason |
| Long settings menu | Short menu with the essentials; search still finds the other options |
| Update checks for LeanType | Checks for FlexyType instead |
| LeanType Voice Plugin | [FlexyType Voice](https://github.com/elecu/FlexyType-Voice), the same engine built to work with FlexyType |
| Standard, offline and lite editions | Only the standard edition is published |

Everything else comes from LeanType and is described in its [feature guide](docs/FEATURES.md).

## Installation

1. Download `FlexyType.apk` from the [latest release](https://github.com/elecu/FlexyType/releases/latest) and open it.
2. Follow the set-up wizard to enable the keyboard.
3. For offline voice typing, open **Voice (Whisper Offline)** in the settings and install the voice plugin from there.

FlexyType installs alongside LeanType, so you can try it without losing anything.

<details>
<summary><b>Moving from build 9 or earlier</b></summary>

From build 10, FlexyType is signed with a private key and has a new package name, so Android treats it as a separate
app. Search the settings of the old version for "backup" and save one, restore it in the new version, and then
uninstall the old version.

</details>

## Privacy

What you type stays on your device unless you use an online feature, such as AI correction or cloud voice typing,
with a provider you have set up. By default, FlexyType asks GitHub about new versions once a week; you can turn this
off in **Updates**.

## Building

```sh
./gradlew assembleStandardOptimized
```

Without the private signing key, the result is signed with the development key and installs as a separate app.

## Supporting the project

FlexyType is free. If you enjoy it, you can support either project, or both:

- **FlexyType**: [Buy Me a Coffee](https://buymeacoffee.com/cowboyedwin). These donations go to the developer of FlexyType.
- **LeanType**, on which it is based: [GitHub Sponsors](https://github.com/sponsors/LeanBitLab) or
  [Open Collective](https://opencollective.com/leanbitlab-org). These donations go to LeanBitLab.

## Credits and licence

FlexyType is based on [LeanType](https://github.com/LeanBitLab/LeanType) by LeanBitLab, which builds on
[HeliBoard](https://github.com/Helium314/HeliBoard) by Helium314,
[OpenBoard](https://github.com/openboard-team/openboard) and
[AOSP LatinIME](https://android.googlesource.com/platform/packages/inputmethods/LatinIME/), with
[llama.cpp](https://github.com/ggerganov/llama.cpp),
[llamacpp-kotlin](https://github.com/ljcamargo/llamacpp-kotlin) and
[whisper.cpp](https://github.com/ggerganov/whisper.cpp). Thank you to all the
[LeanType contributors](https://github.com/LeanBitLab/LeanType/graphs/contributors).

Licensed under the [GNU General Public Licence v3.0](LICENSE).
