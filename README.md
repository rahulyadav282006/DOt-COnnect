# DOt COnnect 📓✏️

[![Platform](https://img.shields.io/badge/Platform-Android%20%7C%20Web-brightgreen.svg)](#)
[![Language](https://img.shields.io/badge/Language-Kotlin%20%7C%20JavaScript-blue.svg)](#)
[![UI Theme](https://img.shields.io/badge/Theme-Notebook%20Sketch%20(Style%20B)-amber.svg)](#)
[![Mechanics](https://img.shields.io/badge/Mechanic-Raycast%20Collision%20%26%20Sudden%20Death-red.svg)](#)
[![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)](#)

> **DOt COnnect** is an original high-intensity spatial cipher puzzle game. Connect target characters across an open field of decoy dots using straight ink lines. **If your line touches ANY other character in between, it is instant Sudden Death!**

## 📸 Game Preview

![DOt COnnect Gameplay Preview](screenshots/game_preview.png)

---

## 🎮 Game Concept & Originality

Unlike traditional word searches (which use rigid letter grids or wheels) or classic connect-the-dots (which have no obstacles), **DOt COnnect** introduces **real-time geometric raycast collision**:

1. **Scatter Canvas:** Letters, numbers (1–10), and special symbols (`#`, `@`, `$`, `*`, `+`, `!`, `%`, `&`, `?`) are scattered across an authentic graph paper field.
2. **Sequential Target Cipher:** The top status bar reveals a target word/cipher (e.g., `S - T - A - R - 4`). You must locate and connect the dots in exact order.
3. **⚠️ The Sudden Death Rule:** Drawing a straight line segment between two target dots triggers real-time point-to-line segment distance calculation:
   $$\text{dist}(P, \overline{AB}) < R_{\text{collision}}$$
   If **any** distractor dot falls within the collision corridor of your connecting ink stroke, you trigger **Instant Game Over** with a red ballpoint scratch and strikeout `❌`!
4. **No Undo, No Hints, No Second Chances:** Pure skill, spatial awareness, and speed.

---

## ⚡ Key Features

- **100,000+ Procedural Puzzles:** Uses deterministic seed hashing (`abs(level * 7 + 13 + attempt * 19)`) over 50+ root words, dual-digit numbers, and symbols. You never get the exact same puzzle twice.
- **Infinite Level Progression:** No artificial level cap. Progress from Level 1 to Level 500+ seamlessly.
- **Fair Sudden Death Logic:** If you get out on Level 1 (or any level), your level number **does not increase**. You stay on the same level and receive a fresh, non-repeating word. You only advance when you cleanly clear the cipher.
- **3 Difficulty Tiers & Timers:**
  - 🟢 **Easy:** 3 Minutes (180s) — 3 to 4 character ciphers with spacious noise placement.
  - 🟡 **Medium:** 2 Minutes (120s) — 4 to 5 character ciphers with symbols and tighter paths.
  - 🔴 **Hard:** 1 Minute (60s) — 5 to 7 character ciphers with dense distractor clutter.
- **📱 Dual Orientation (Vertical & Horizontal):** Play smoothly in portrait or landscape. The custom rendering engine dynamically scales dot coordinates proportionally without resetting your game.
- **Notebook Sketch Theme (Style B):** Real math graph paper grid, red margin line, blue highlighter ink strokes, and red pen cross-outs.
- **Auto-Save & High Scores:** Progress and high scores are automatically saved locally.

---

## 🏗️ Architecture & Tech Stack

This repository contains **both** the native Android production game and a standalone cross-platform Web version:

```
DotCipherGame/
├── app/
│   ├── src/main/
│   │   ├── java/com/puzzle/dotcipher/
│   │   │   ├── MainActivity.kt        # Game loop, countdown timers, score, vibration
│   │   │   ├── GameView.kt            # Custom 2D Canvas: graph paper, ink lines, collisions
│   │   │   └── GameEngine.kt          # Procedural cipher & obstacle-free path generation
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml  # Adaptive portrait/landscape UI with custom GameView
│   │   │   └── values/                # Strings, colors, styles
│   │   └── AndroidManifest.xml        # Orientation & vibration permissions
│   └── build.gradle.kts
├── .gitignore
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

### Core Technologies
- **Android App:** Kotlin, Android View System, 2D Canvas API, ViewBinding, SharedPreferences.
- **Web Version:** HTML5, Modern Vanilla JavaScript, SVG rendering, Responsive CSS.
- **Math / Physics:** 2D Euclidean geometry & segment projection distance algorithms.

---

## 🚀 How to Run the Project

### Option A: Run in Android Studio (Recommended)
1. Open **Android Studio**.
2. Select **File > Open...** and choose this project directory (`D:\DotCipherGame`).
3. Allow Gradle to sync dependencies.
4. Select an emulator or connect a physical Android device with USB Debugging enabled.
5. Click the green **Run (▶)** button or press `Shift + F10`.

### Option B: Build APK via Command Line
```bash
./gradlew assembleDebug
```
The output APK will be generated at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Option C: Run the Web Version
Simply open the `index.html` file in any modern web browser (Google Chrome, Safari, Edge, Firefox).

---

## 📤 Pushing to GitHub

To push this project to your GitHub repository:

```bash
# 1. Initialize git (if not already done)
git init

# 2. Add all files (.gitignore automatically excludes cache & build files)
git add .

# 3. Create initial commit
git commit -m "feat: initial commit of DOt COnnect game"

# 4. Set main branch
git branch -M main

# 5. Link your GitHub remote repository
git remote add origin https://github.com/<YOUR_USERNAME>/<YOUR_REPOSITORY_NAME>.git

# 6. Push to GitHub
git push -u origin main
```

---

## 📄 License

This project is licensed under the [MIT License](LICENSE) — free to modify, distribute, and publish.
