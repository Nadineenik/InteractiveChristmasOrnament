# Christmas Ornament Studio

[English](README.md) | [Русский](README.ru.md)

![Christmas Ornament Studio Banner](docs/screenshots/banner.png)

An interactive Android app for designing, spinning, glowing, and saving custom digital Christmas ornaments. Built with Kotlin, Jetpack Compose, custom 2.5D `Canvas` graphics, and Room persistence for **Day 22 / 30** of the Christmas Coding Challenge.

**Package:** `com.nadinee.interactivechristmasornament`

---

## Screenshots

| Studio | My Ornaments |
| :---: | :---: |
| <img src="docs/screenshots/studio.png" alt="Christmas Ornament Studio screen" width="280" /> | <img src="docs/screenshots/my-ornaments.png" alt="My Ornaments collection screen" width="280" /> |

---

## Features

### Ornament Customization
- **3 Shapes:** Sphere, Teardrop, and Bell (with golden clapper on Bell and bottom crystal drop on Sphere/Teardrop in Luxury mode)
- **6 Colors:** Red, Green, Gold, Silver, Blue, and White — each with tuned highlight, midtone, shadow, and accent stops
- **4 Finishes:** Glossy (translucent blown-glass with refraction), Matte, Frosted, and Glitter (animated twinkling specks)
- **5 Patterns:** Snowflake, Stars, Swirls, Stripes, and None — projected around a rotating cylinder with perspective scaling
- **3 Decoration Levels:** Minimal (clean cap), Classic (fluted crown cap, velvet bow, gold band & swag garland), and Luxury (jeweled cabochon bow, double pearl/gold swags, orbiting equatorial medallions, and bottom crystal drop)

### Interactive 2.5D Canvas Engine
Rendered procedurally on Jetpack Compose `Canvas` in `OrnamentCanvas.kt`:
- Blown-glass specular highlights, internal warm light bounce, and back-wall pattern refraction visible through Glossy and Frosted finishes
- Horizontal **drag-to-spin** with momentum and exponential inertia damping
- Pendulum **wobble animation** pivoting from the hanging cord
- **Tap-for-glow** burst with pulsing warm golden aura and floating gold/cream sparks
- Optional **falling snowfall** toggle and ambient pulsing emerald/gold bokeh backdrop

### Collections & Studio Actions
- **Random** generator with celebratory spin boost and sparkle burst
- **Reset** back to the classic emerald bauble
- **Signature Collections (Presets)** bottom sheet with live ornament thumbnails: *Emerald Heritage*, *Royal Burgundy*, *Midnight Star*, and *Champagne Frost*
- **Save Ornament** dialog with editable smart-suggested names
- **My Ornaments** collection stored locally with **Room**, pre-seeded with 4 starter designs, live Canvas thumbnails, one-tap **Open** back into the studio, and **Delete** with **Undo** snackbar

### Adaptive & Accessible UI
- Edge-to-edge layout with transparent system bars
- **Compact/Medium screens:** smooth animated transitions between Studio and My Ornaments with system back handling
- **Expanded screens (`>= 840.dp`):** side-by-side two-panel layout showing Studio and My Ornaments together
- Minimum `48.dp` touch targets, `contentDescription` semantics, and `testTag` identifiers on primary controls
- Custom adaptive launcher icon matching the dark emerald and gold workshop theme

---

## State & Rendering Architecture

State is split to keep interactions smooth at 60fps:
- **`StudioViewModel`** (`StateFlow<StudioUiState>`) holds durable configuration state (shape, color, finish, pattern, decoration), active tab, snowfall toggle, Room-backed saved ornaments, dialog/sheet visibility, and lightweight one-shot pulse triggers (`pulseToken`, `pulseStrength`, `spinBoost`).
- **`OrnamentCanvas.kt`** drives high-frequency animation locally inside a remembered `OrnamentPhysicsState` object updated via `LaunchedEffect` + `withFrameNanos` with clamped delta time. Rotation, inertia damping, pendulum wobble, glow decay, sparkles, and snowflakes redraw via a lightweight `frameTick` without pushing 60fps updates through the ViewModel.
- **`OrnamentRepository`** coordinates Room CRUD operations, one-time starter seeding, and `SharedPreferences` persistence for the active ornament configuration and snowfall preference.

---

## Project Structure

```text
app/src/main/
├── java/com/nadinee/interactivechristmasornament/
│   ├── MainActivity.kt              # Edge-to-edge setup & adaptive layout shell
│   ├── data/
│   │   ├── OrnamentDao.kt           # Room DAO (reactive Flow queries & suspend writes)
│   │   ├── OrnamentDatabase.kt      # Singleton Room database (ornament_studio.db)
│   │   ├── OrnamentEntity.kt        # Entity & domain mappers
│   │   └── OrnamentRepository.kt    # Room repository, seeding & active config prefs
│   ├── model/
│   │   └── OrnamentModels.kt        # Enums, OrnamentConfig, presets & SavedOrnament
│   └── ui/
│       ├── OrnamentCanvas.kt        # Interactive 2.5D Canvas engine & thumbnails
│       ├── StudioScreen.kt          # Studio stage, actions, tabs, presets & save dialog
│       ├── MyOrnamentsScreen.kt     # Saved collection list, empty state & undo snackbar
│       ├── StudioViewModel.kt       # MVVM state & actions
│       └── theme/
│           ├── Color.kt             # Dark emerald workshop & gold accent tokens
│           ├── Theme.kt             # Material 3 color schemes & shapes
│           └── Type.kt              # Bundled Playfair Display, Raleway & Red Hat Mono
└── res/
    ├── drawable/                    # Adaptive launcher icon foreground & background
    ├── font/                        # playfair_display.ttf, raleway.ttf, red_hat_mono.ttf
    └── values/                      # strings.xml, colors.xml, themes.xml
```

---

## Tech Stack & Design System

- **Language:** Kotlin
- **UI:** Jetpack Compose & Material 3
- **Graphics & Animation:** Compose `Canvas`, `withFrameNanos`, `pointerInput`, spring & fade animations
- **Local Persistence:** Room (via KSP) & `SharedPreferences`
- **Concurrency:** Kotlin Coroutines & `Flow` / `StateFlow`
- **Icons:** Material Icons Extended
- **Typography** (bundled locally in `res/font/`):
  - Display & Headlines: *Playfair Display*
  - Body & Labels: *Raleway*
  - Metadata & Counters: *Red Hat Mono*
- **Palette:** Deep emerald background (`#041610`), elevated pine surfaces (`#0D2B20` / `#14372A`), warm gold accents (`#D4AF37` / `#E9C349`), and cream ink (`#F5EDE0`)

---

## Build & Run

1. Open the project in Android Studio.
2. Let Gradle sync (minimum SDK `24`).
3. Run the `app` configuration on an emulator or physical Android device.

> **Version note:** This workspace is configured for **Gradle 9.3.1 / AGP 9.1.1 / compileSdk 37**. If you open the source files inside an older Android Studio release (for example, Narwhal 3 / 2025.1.3), keep your local **Gradle 8.13 / AGP 8.13.2 / Kotlin 2.0.21 / KSP 2.0.21-1.0.28 / compileSdk 36** configuration with `material-icons-extended`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`, and Room `2.7.0`.

---

## License

Built as a personal Christmas Coding Challenge project.
