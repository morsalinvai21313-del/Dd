<div align="center">

# ⚡ Android Modding Tools

### The all-in-one modding toolkit for Android developers

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Package](https://img.shields.io/badge/package-com.android.modding.tools-blue?style=for-the-badge)

**🎨 Dialog Maker · 🍞 Toast Maker · 🔄 Converters · 🔐 Encrypt · 📝 Editors · 🔳 QR Tools**

📢 **Telegram Channel:** [anonymous_modder_king](https://t.me/anonymous_modder_king)
👥 **Telegram Group:** [Join the group](https://t.me/+XFqcVyz9T78yYjg1)

</div>

---

## 📸 Screenshots

### Home — every tool in one place
![Home](screenshots/preview-home.svg)

### Converter Suite
![Converters](screenshots/preview-converters.svg)

### Design Tools
![Design](screenshots/preview-design.svg)

## ✨ Features

### 🔄 Converter Suite
- ☕ **Java → Kotlin** and **Kotlin → Java** with quality post-processing
- ⚙️ **Java → Smali** via the real pipeline: ECJ compiler → D8 → Baksmali
- 📦 **Dex → Java** decompiler with Smali output and ZIP export
- 🧩 **Class → Smali** processor with recent-files history
- 🛡️ **Smali Obfuscator** and **Smali Preview**
- 📜 Conversion history, presets and one-tap export

### 🎨 Dialog & Toast Makers
- Custom, colorful, notice, profile and advanced dialog generators
- Animated, image, colorful and Base64-Smali toast generators
- Live preview with Dex/Smali code generation

### 🔐 Encrypt / Decrypt
- Text, file and image encryption tools
- Hash calculator

### 📝 Editors & Designers
- Code editor with syntax highlighting
- Layout XML editor with visual renderer
- Gradient editor, animation maker (100+ animations), text animation
- Notification designer and 3D editor

### 🔳 QR Tools
- QR scanner, generator and history

---

## 🚀 Build & Run

### 📱 Android (Android Studio)

1. Clone the repository:
   ```bash
   git clone https://github.com/morsalinvai21313-del/Dd.git
   ```
2. Open the project in **Android Studio** (Hedgehog or newer).
3. Let Gradle sync finish, then press **▶ Run** on your device/emulator.

### 🪟 Windows

1. Install [Android Studio](https://developer.android.com/studio) and [Git for Windows](https://git-scm.com/download/win).
2. Clone in PowerShell / Git Bash:
   ```powershell
   git clone https://github.com/morsalinvai21313-del/Dd.git
   cd Dd
   ```
3. Open the folder in **Android Studio**, wait for Gradle sync, then **Build → Build APK(s)**.
4. APK output: `app\build\outputs\apk\debug\app-debug.apk`

> Note: the Gradle wrapper scripts (`gradlew` / `gradlew.bat`) are not committed yet — Android Studio will offer to generate them on first sync.

### 🐧 Linux / macOS

```bash
git clone https://github.com/morsalinvai21313-del/Dd.git
cd Dd
# Open in Android Studio, then Build → Build APK(s)
# (wrapper scripts are generated on first sync)
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## 📁 Project Structure

```text
Dd/
├── app/src/main/java/com/android/modding/tools/
│   ├── activities/     # 46 screens
│   ├── generators/     # Converter engines (Java/Kotlin/Dex/Smali/XML)
│   ├── helpers/        # Smali/Dex generators, renderers, exporters
│   ├── dialogmaker/    # Dialog generation + preview
│   └── toastmaker/     # Toast generation + preview
├── app/src/main/res/   # 67 layouts, ~100 animations
├── screenshots/        # Preview images
└── README.md
```

## 📢 Community

- Telegram Channel: https://t.me/anonymous_modder_king
- Telegram Group: https://t.me/+XFqcVyz9T78yYjg1

<div align="center">

**⭐ Star this repo if you like it!**

</div>
