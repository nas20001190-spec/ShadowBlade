# Shadow Blade

A top-down stealth game written in Java with **libGDX**, made for the *Java Advanced* short-burst project.

You are an assassin inside a criminal hideout. Sneak past the guards, stab them, steal their loot and get out alive.

---

## How to run

Requirements: **JDK 17 or newer**. Gradle is included as a wrapper, so you don't need to install it.

```bash
# Windows
.\gradlew.bat lwjgl3:run

# macOS / Linux
./gradlew lwjgl3:run
```

To build a runnable jar: `.\gradlew.bat lwjgl3:jar`. The jar is written to `lwjgl3/build/libs`.

---

## How to play

| Action | Input |
|---|---|
| Walk to a tile | Left-click the tile (A* finds the path) |
| Chase and stab a guard | Click a visible guard |
| Smash a crate or the fuse box | Click it. From far away you walk next to it, then click again |
| Break a floor lamp | Walk over it |

### Goal

1. Pick one of the **5 hideouts** on the level select screen. The preview shows the layout, your spawn (red) and the exit (green).
2. Open the exit. It is locked (red, with a padlock) until you have **killed every guard** OR **collected all the loot lying on the floor**.
3. When the exit turns **green**, walk out through it to win.

You have **5 lives**. Each gunshot slows you down (70 % speed after 1 hit, 35 % after 4 hits), and you start leaving a **blood trail**.

### Loot and score

| Loot | Value |
|---|---|
| Coin | 25 |
| Gold bar | 50 |
| Diamond | 200 |

Guards carry loot too, and drop it when they die. Crates can hide a coin or, 30 % of the time, a gold bar. The HUD shows your score and `collected / discovered` loot.

---

## Features

### Guards (finite state machine)

Every guard has four states, each with its own vision cone colour:

| State | Cone | Behaviour |
|---|---|---|
| `PATROL` | yellow | Walks its waypoint round (70°, 6 tiles of vision) |
| `SUSPICIOUS` | orange | Wider and longer vision (110°, 8 tiles), keeps patrolling |
| `INVESTIGATE` | orange | Walks to a noise, a blood drop or the last place it saw you, then looks around |
| `ALERT` | red | Stops, faces you, reacts after 0.5 s, then shoots once per second |

- **Vision**: raycasting against the walls, so guards cannot see through them.
- **Noise system**: footsteps are silent, but actions make noise. Guards within the radius investigate:
  gunshot 10 tiles, crate 8, fuse box 10, floor lamp 5, knife kill 4.
- **Bodies**: a guard who sees a dead colleague raises the **alarm**. The screen flashes red and every guard becomes suspicious.
- **Buddy checks**: guards check on a colleague at a point of their round. If the colleague is gone, they walk his round once.
- **Smart search**: after losing you, a guard walks up to 8 tiles in the direction he thinks you went. He guesses right 70 % of the time.
- **Blood trail**: guards who see a drop of your blood follow the trail.

### World

- **5 hand-picked hideouts** (Warehouse, Motel, Crossroads, Apartments, Mansion). Corridors and rooms each have at least 2 doors.
- **Fog of war**: you only see what is in your vision cone (110°, 8 tiles) plus a small aura. Explored areas stay as a dark memory, and a whole room is revealed when you enter it.
- **Dynamic lighting and shadows**: your vision cone, the guards' torches and the room lamps cast real shadows on the walls.
- **Floor lamps** light their room once you have discovered it. Walk over a lamp to break it. Smash the **fuse box** to switch every lamp off.
- **Crates** block the way until you smash them.
- **Hearing radius**: moving guards within 5 tiles show up through walls as blue rings.

---

## Libraries

| Library | What it is used for | Where |
|---|---|---|
| **libGDX 1.14.2** | Game loop, screens, `ShapeRenderer`, `SpriteBatch`, cameras and `FitViewport`, input | everywhere |
| **gdx-ai 1.8.2** | **A\* pathfinding** (`IndexedAStarPathFinder`, `IndexedGraph`, a Manhattan `Heuristic`) for the player and the guards | `pathfinding/` |
| | **Finite state machine** (`DefaultStateMachine`, `State<Guard>`, `getPreviousState()`) for the guard AI | `ai/GuardState`, `entity/Guard` |
| **box2dlights** (+ gdx-box2d) | `RayHandler`, `ConeLight` and `PointLight` for the lights. Static Box2D bodies on the walls make the shadows | `world/LightingSystem` |
| **gdx-freetype** | Generates the Sigmar One and Bebas Neue fonts at runtime for the menus and the HUD | `screen/` |
| **FrameBuffer** (libGDX) | Off-screen texture that remembers what the player has already seen (fog of war) | `world/FogOfWar` |

---

## Java Advanced concepts

- **Streams**: noise propagation (`NoiseSystem.emit`), win conditions, clicking a guard or an object, the HUD counters.
- **Lambdas and method references**: `Guard::isAlive`, `Loot::isCollected`, `Guard::raiseAlarm`, `this::startGame` for the screens.
- **Enums with behaviour**: `GuardState` (each constant overrides `enter` and `update`), `LootType` and `BreakableType` (symbol, value, noise radius, `fromSymbol`).
- **Records**: `Level` and the nested `Level.GuardPlan` hold the map data.
- **Generics**: `State<Guard>`, `StateMachine<Guard, GuardState>`, `GraphPath<Tile>`, `IndexedGraph<Tile>`.
- **Inheritance and polymorphism**: `Entity` → `Player` / `Guard`, and screens that extend `ScreenAdapter`.
- **Varargs**: guard waypoints (`new Guard(paths, GridPoint2... waypoints)`) and the `Levels.guard(...)` helper.
- **Algorithms**: A*, raycasting, flood fill (room detection for the fog of war).

---

## Project structure

```
core/src/main/java/be/nassim/shadowblade/
├── ShadowBladeGame.java      entry point, screen switching
├── ai/                       GuardState (FSM), VisionSystem, CombatSystem, NoiseSystem
├── entity/                   Entity, Player, Guard
├── pathfinding/              Tile, GridGraph, ManhattanHeuristic, PathService (A*)
├── screen/                   MessageScreen, LevelSelectScreen, GameScreen
└── world/                    Maze, Level, Levels, FogOfWar, LightingSystem,
                              Loot, Breakable, Lamp, BloodTrail
lwjgl3/                       desktop launcher
assets/fonts/                 Sigmar One, Bebas Neue
```

### Map format

The maps are text grids in `world/Levels.java`:

| Symbol | Meaning |
|---|---|
| `#` | wall |
| `.` | floor |
| `D` | door |
| `$` `G` `*` | coin, gold bar, diamond |
| `C` | crate |
| `F` | fuse box |
| `L` | floor lamp |

---

## Credits

- Fonts: [Sigmar One](https://fonts.google.com/specimen/Sigmar+One) and [Bebas Neue](https://fonts.google.com/specimen/Bebas+Neue), SIL Open Font License.
- Built with [libGDX](https://libgdx.com/), generated with [gdx-liftoff](https://github.com/libgdx/gdx-liftoff).

Author: Nassim El Ghzaoui
