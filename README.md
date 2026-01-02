# Tax Calculator App - Android Jetpack Compose

A modern Android tax calculator app built with Jetpack Compose and Material 3 design.

## 📱 Features

- **Live Tax Calculation** - Instant calculation as you type or slide
- **Visual Tax Breakdown** - Color-coded slabs with progress bars
- **Summary Cards** - Total Tax, Net Income, Effective Rate
- **Material 3 Design** - Modern dark theme with gradient background
- **Indian Currency Format** - ₹ formatting with Indian numbering system

## 🎨 Tax Slabs

| Income Range       | Rate | Color  |
|--------------------|------|--------|
| First ₹5,00,000    | 1%   | 🟢 Green  |
| Next ₹2,00,000     | 10%  | 🔵 Blue   |
| Next ₹3,00,000     | 20%  | 🟠 Orange |
| Above ₹10,00,000   | 30%  | 🔴 Red    |

## 📂 Project Structure

```
TaxCalculatorApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/taxcalculator/
│   │   │   ├── MainActivity.kt           # Entry point
│   │   │   ├── data/
│   │   │   │   └── TaxModels.kt          # Data classes
│   │   │   ├── viewmodel/
│   │   │   │   └── TaxViewModel.kt       # State management
│   │   │   └── ui/
│   │   │       ├── theme/
│   │   │       │   ├── Color.kt          # Color definitions
│   │   │       │   ├── Theme.kt          # App theme
│   │   │       │   └── Type.kt           # Typography
│   │   │       ├── components/
│   │   │       │   └── Components.kt     # Reusable UI components
│   │   │       └── screens/
│   │   │           └── TaxCalculatorScreen.kt  # Main screen
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── gradle/
│   └── libs.versions.toml                # Dependency versions
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 🛠️ Tech Stack

- **Kotlin** - Programming language
- **Jetpack Compose** - Modern UI toolkit
- **Material 3** - Design system
- **ViewModel** - State management
- **StateFlow** - Reactive data streams

## 🚀 Setup Instructions

1. **Extract** the zip file
2. **Open** the project in Android Studio (Arctic Fox or later)
3. **Sync** Gradle dependencies
4. **Run** on emulator or device (API 24+)

## 📋 Requirements

- Android Studio Arctic Fox (2020.3.1) or later
- Kotlin 2.0.0
- Android SDK 34
- Min SDK 24 (Android 7.0)

## 🎯 Example Calculation

**Income: ₹14,33,992**

| Slab               | Taxable      | Rate | Tax         |
|--------------------|--------------|------|-------------|
| First ₹5,00,000    | ₹5,00,000    | 1%   | ₹5,000      |
| Next ₹2,00,000     | ₹2,00,000    | 10%  | ₹20,000     |
| Next ₹3,00,000     | ₹3,00,000    | 20%  | ₹60,000     |
| Above ₹10,00,000   | ₹4,33,992    | 30%  | ₹1,30,198   |
| **TOTAL**          |              |      | **₹2,15,198** |

## 📸 Screenshots

The app features:
- Dark gradient background (Purple/Slate)
- Glassmorphism card effects
- Animated progress bars
- Color-coded tax slabs
- Responsive slider input

## 📄 License

MIT License - Feel free to use and modify!
