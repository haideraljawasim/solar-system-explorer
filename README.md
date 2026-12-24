# Solar System Explorer

An Android app built with Jetpack Compose to practise gesture-driven animation. You start on Earth, swipe up, and Earth grows as the screen turns into a stack of cards for the other planets in our solar system.

<p align="center">
  <img src="docs/demo.gif" alt="Swiping from Earth into the planet cards" width="280">
</p>

<p align="center">
  <img src="docs/earth.png" alt="Start screen showing Earth" width="240">
  &nbsp;&nbsp;
  <img src="docs/planets.png" alt="A planet card" width="240">
</p>

## Features

- **Earth start screen** with a blinking "Swipe up to explore" hint.
- **Swipe up to change scene:** Earth scales up, the "Earth" header fades out and "Our Solar System" fades in, and the background gradient changes with your finger.
- **Planet cards** for Saturn, Mars, Mercury, Venus, Jupiter, Uranus and Neptune, in a vertical pager. Each card shows:
  - what a 70 kg person would weigh there
  - the length of one day
  - the temperature, sometimes with a short note
  - a fun fact
- **Smooth handoff between gestures:** at the first card, pulling down again takes you back to Earth in one continuous motion.
- **Bouncy, physical feel:** a low-bounce spring settles the scene, fast flings decide the direction, and the cards squish a little when you pull past the end.

## How the animation works

All of the animation is driven by one value, `scrollFraction`, which goes from `0` (Earth) to `1` (planets). Every element reads it and works out its own size, position and opacity.

| Technique | Where it is used |
|---|---|
| `Animatable` with `snapTo` and `animateTo` | `DragScrollState` follows your finger, then settles to the nearest scene with a spring |
| `detectVerticalDragGestures` | Dragging on the Earth scene |
| `NestedScrollConnection` | Hands the gesture from the pager back to the Earth scene when you pull down at the first card |
| `VerticalPager` | The planet cards, with a stacked offset between pages |
| `graphicsLayer` | Scale, translation and alpha for Earth, the headers and the cards, without recomposition |
| `rememberInfiniteTransition` + `keyframes` | The blinking arrows of the swipe hint |
| `spring(DampingRatioLowBouncy)` | The settle animation after you let go |

## Tech stack

- Kotlin 2.4
- Jetpack Compose (BOM 2026.06.00) with Material 3
- Compose Foundation pager and gestures
- Fonts: Rubik and Lily Script One
- Min SDK 24, target SDK 37

## Project structure

The whole app is one file, `app/src/main/java/com/haider/app/MainActivity.kt`. It is split into these parts:

- `SolarExplorationScreen`: the root screen that layers the background, headers, Earth, pager and hint
- `EarthContainer`, `HeadersContainer` and `SwipeUpHint`: the Earth scene
- `PlanetsVerticalPager` and `PlanetCard`: the planet cards
- `DragScrollState` and `rememberPagerHandoffNestedScrollConnection`: the gesture and animation state
- `Planet` and `defaultPlanets`: the planet data

## Run it

1. Clone the repo and open it in Android Studio.
2. Run the `app` configuration on a device or emulator (Android 7.0 or newer).

Or from the terminal:

```bash
./gradlew installDebug
```
