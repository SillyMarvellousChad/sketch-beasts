# Sketch Beasts

[![Build](https://github.com/SillyMarvellousChad/sketch-beasts/actions/workflows/build.yml/badge.svg)](https://github.com/SillyMarvellousChad/sketch-beasts/actions/workflows/build.yml)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

**Draw a creature. Watch it teach itself to walk. Then race it.**

Your drawing turns into a wobbly jelly creature. Nobody tells it how to move: it tries
different ways of wriggling, keeps what works, and gets better while you watch.

<p align="center"><img src="docs/images/learning.gif" width="480" alt="A drawn dog with googly eyes tumbling along as it learns to walk, under the bar with Back and Home, while the attempts count up and its best distance grows from 6.4 to 14.8 metres"></p>

Sketch Beasts runs on **Android, iOS, Desktop and Web**, and 95% of its Kotlin code is
shared between them.

**▶ [Play it in your browser](https://sillymarvellouschad.github.io/sketch-beasts/)** (nothing to install)

| The title | 1. Draw | 2. Learn |
|:---:|:---:|:---:|
| <img src="docs/images/title.png" width="240" alt="The title screen: Sketch Beasts, a bug with googly eyes walking along, a challenge card asking whether a triangle can finish Log Hop, and buttons to draw a beast, try a starter beast, see My beasts, the leaderboard and How to play"> | <img src="docs/images/draw.png" width="240" alt="The drawing page, with Back and Home at the top: a drawn dog with a box body, a round head, four legs and a tail"> | <img src="docs/images/learn.png" width="240" alt="Learning: a LEARNING header, a green NEW BEST 19.2 m stamp, and the dog tumbling along upside down"> |
| **3. Race** | **4. Results** | **5. My beasts** |
| <img src="docs/images/race.png" width="240" alt="The dog tumbling over the hills of Meadow Stroll, 5 seconds into the race with five hops left"> | <img src="docs/images/results.png" width="240" alt="The results: FINISHED IN 24.7 S on Meadow Stroll, a new best time, all three stars, a tiny cheering bug, and the beast's passport: Clumsy Dumpling, Leggy and speedy, best walk 27.7 metres, fastest course Meadow Stroll, no race wins yet"> | <img src="docs/images/gallery.png" width="240" alt="My beasts: Mighty Sprout, Chunky and steady, Sneaky Noodle, Leggy and steady, and Clumsy Dumpling, Leggy and speedy, each with its records and Rename and Forget buttons, above the Race beasts button"> |
| **6. Pick racers** | **7. Beast race** | **8. Finishing order** |
| <img src="docs/images/pick.png" width="240" alt="Picking racers in My beasts: Mighty Sprout in red, Sneaky Noodle in blue and Rocket in black, each card bordered in its racing ink"> | <img src="docs/images/beast-race.png" width="240" alt="A beast race on course 1, Meadow Stroll: the course header, a live list saying 1st Sneaky Noodle, 2nd Rocket and 3rd Mighty Sprout in their racing colours, and a track along the top"> | <img src="docs/images/finishing-order.png" width="240" alt="Mighty Sprout wins: 1st Mighty Sprout in 14.4 seconds, 2nd Rocket, which got 86% of the way, and 3rd Sneaky Noodle, which got 19% of the way"> |
| **9. Name your beast** | **10. Leaderboard** | **11. Shape tools** |
| <img src="docs/images/rename.png" width="240" alt="The Name your beast box over My beasts, with the old name, Clumsy Dumpling, selected ready to type over"> | <img src="docs/images/leaderboard.png" width="240" alt="The leaderboard: furthest walk, 1st Rocket 27.7 metres, 2nd Mighty Sprout, 3rd Sneaky Noodle, and fastest on course 1, 1st Mighty Sprout 14.4 seconds, 2nd Rocket 24.7 seconds"> | <img src="docs/images/shapes.png" width="240" alt="The drawing paper with the tool buttons above it, pen, line, box, oval and triangle, and a beast made of a box body, an oval head with a triangle hat, straight legs and a pen-drawn tail"> |
| **12. How to play** | **13. Log Hop** | **14. Ski Jump** |
| <img src="docs/images/how-to-play.png" width="240" alt="The How to play guide: numbered steps for drawing a beast, watching it learn to walk, racing it and earning three stars"> | <img src="docs/images/log-hop.png" width="240" alt="Course 2, Log Hop: a beast climbing over a half-buried log, with a faded tree and grass in the background"> | <img src="docs/images/ski-jump.png" width="240" alt="Course 7, Ski Jump: two beasts at the foot of a long snowy ramp, with pine trees and snowflakes"> |

## Try it in two minutes

New here? The app has a **How to play** guide on its title screen. Or follow these steps:

1. **Draw.** Press **Draw a beast**, draw a body, some legs and a tail, then press **Go**.
   (Or press **Starter beast** to try a ready-made dog first.)
   Draw freehand with the pen, or use the buttons above the paper to drag out straight
   lines, boxes, ovals and triangles. Every beast gets a pair of googly eyes.
2. **Watch it learn.** The top bar counts the attempts and shows the best distance so far.
   The creature on screen replays its best attempt. Learning stops after 60 attempts,
   which took about a minute on an Android emulator. On a phone, a little buzz marks each
   new best, and a longer one cheers when it's done.
3. **Race it.** Press **Race** at any time. It walks the way it learned, over one of ten
   courses, from *Meadow Stroll* to the *Grand Finale*, with logs, rocks, steps, walls, a
   hollow and a ski jump in the way. Tap the paper or press **Hop** to help it. You get five
   hops and 60 seconds. The results
   show its time and up to three stars: for finishing, for finishing in under 30 seconds,
   and for finishing without a single hop.
4. **Find your way around.** Every page has the same bar at the top: **‹ Back** returns to
   the page you came from, the page's name sits in the middle, and **Home** goes straight to
   the title. From the results, Back lets your beast learn some more. The phone's back
   gesture works too, and so does Esc on Desktop.
5. **Find it again.** Every beast you make is kept, with its best walk and race times.
   Press **Beasts** on the drawing screen to see them all, and tap one to bring it back.
   Each beast starts with a name like *Sneaky Bagel*; press **Rename** to give it your own.
   Its card also gives it a little title, like *Leggy & speedy* or *Race champion*.
6. **Race your beasts against each other.** In **My beasts**, press **Race beasts**, tap two
   to four beasts that have learned to walk, and press **Race!** Each runs in its own ink
   with its name above it. As each one crosses the line, a card shows its place, and
   **See results** skips the wait for the slowest. The same beasts always finish in the same
   order.
7. **Check the leaderboard.** Press **Leaderboard** on the title screen to see who walked
   furthest, and who's fastest on each course.
8. **Share it.** Press **Share** to send your beast to a friend as a link. The link opens
   it in the web demo, and in the apps you can paste it into **Beasts → Load code**. Your
   friend gets exactly the same beast, so it learns exactly the same way.

Things worth comparing:

- **A chunky body against a thin line.** Shape matters: thin worms find hills very hard.
- **Lines that don't touch.** They still hold together as one creature.
- **Racing early against racing late.** Press Race after a few attempts, then again once it
  has learned.

## Run it yourself

First, get the code:

```shell
git clone https://github.com/SillyMarvellousChad/sketch-beasts.git
cd sketch-beasts
```

You need a **Java Development Kit (JDK)**. Version 21 is the one the automatic builds use.
The first build downloads everything else it needs, so it can take several minutes.

On Windows, type `.\gradlew.bat` wherever these steps say `./gradlew`.

### Desktop

```shell
./gradlew :desktopApp:run
```

A window called *Sketch Beasts* opens. Draw with the mouse.

### Web

```shell
./gradlew :webApp:wasmJsBrowserDevelopmentRun
```

Then open <http://localhost:8080> in an up-to-date browser. Stop it with Ctrl+C.

### Android

You also need the Android SDK, which comes with
[Android Studio](https://developer.android.com/studio). Use the newest version, because
older ones can't open this project.

**With Android Studio:** open the project folder, wait for it to finish loading, choose
**androidApp** at the top, and press Run.

**With the command line:** tell Gradle where the SDK is, either by setting `ANDROID_HOME`
or by creating a file called `local.properties` containing `sdk.dir=/path/to/Android/sdk`.
Then start an emulator, or plug in a phone with USB debugging turned on, and run:

```shell
./gradlew :androidApp:installDebug
```

Open **Sketch Beasts** from the app list. It needs Android 7.0 or newer.

### iOS

You need a Mac with an Apple chip and [Xcode](https://developer.apple.com/xcode/).
The automatic builds use Xcode 26.

1. Open `iosApp/iosApp.xcodeproj` in Xcode.
2. Choose the **iosApp** scheme and an iPhone simulator (iOS 18.2 or newer).
3. Press Run.

To run on a real iPhone, also choose your team under *Signing & Capabilities*.

## How it works

```
your strokes → dots and springs → muscles → physics → learning → race
```

- **Creature.** Dots are spread evenly along your ink and joined by springs. A hidden core
  dot is joined to all of them, like the spokes of a wheel, so shapes hold up.
- **Muscles.** Every spring is a muscle. Muscles are grouped by which of eight directions
  they lie in. Each group stretches and squeezes in its own rhythm, and the eight rhythms
  together are called a *gait*.
- **Physics.** A small engine written for this game uses Verlet integration: each dot
  remembers where it was a moment ago, and that is its speed. It takes 120 steps a second.
- **Learning.** The game tries three starting gaits. After that it keeps making small
  random changes to the best one, and keeps any change that walks further. This is called
  *hill climbing*. Each attempt is 16 seconds of simulated walking, run in small slices so
  the screen stays smooth.
- **Racing.** There are ten courses, designed by hand, each with its own name, obstacles and
  scenery. The ground can't have overhangs, so obstacles are part of its shape: a log is a
  round bump, a wall is a bump with steep sides. The trees, clouds and snow are only drawn,
  so they can't get in the way. A test races the title bug over every course, hopping when
  it gets stuck, to check that every course can be finished.
- **The title screen.** The bug walking across it learned its walk with the same trainer
  as every beast. Its best gait is written into the code, so the title doesn't have to
  learn for a minute first, and a test checks on every platform that it still walks the
  right way up.
- **Googly eyes.** They sit just inside the top front of the drawing. Each pupil is a loose
  dot with its own gravity, so it rolls around as the beast tumbles. The eyes never push the
  creature, so they can't change how it walks or learns.
- **Sharing.** A drawing packs into a short code: its points on a grid from 0 to 255, one
  byte for each coordinate, written in Base64 so it fits in a link. Every creature is built
  from its code, even your own, so a shared beast is exactly the same as the original.
- **Saving.** Every beast is kept as its code, its records, the walk it learned and its
  name, one line of text each. A beast brought back from the gallery learns again from the start, and
  because learning always comes out the same, it gets exactly as good as before.
- **Personality.** A beast's title comes from its drawing (tall, long, leggy or chunky) and
  how well it walks, until it earns *Course explorer* or *Race champion*. After a race, its
  passport shows its best walk, fastest course and race wins.
- **Colours mean something.** Violet buttons move you forward, green celebrates, coral is
  for making and playing, blue is for help and sharing, and red throws things away. The
  paper and ink stay in charge.
- **Names.** A beast's first name comes from its code, mixed into a number with plain whole
  number sums that every platform does the same way, so a friend's copy has the same name.
  A test checks the name on every platform.
- **Shape tools.** A box, oval or triangle is made into points just like a pen line, so the
  rest of the game treats it like anything else you drew.
- **Beast races.** Each beast runs its own race in its own world, on the same hills, so
  they pass through each other instead of crashing: the race is about who learned to walk
  best, and nobody hops. A beast races exactly the same alone as with others, which a test
  checks, so the same beasts on the same course finish in the same order on every device.

### Some things that went wrong

- Muscles on the spokes alone barely moved anything. Making every spring a muscle fixed it.
- With 4-second attempts, creatures learned quick lunges. A square rolled 25 metres
  backwards. With 16-second attempts, all five test drawings kept walking for 40 seconds.
- With unlimited hops, every test creature won whatever it had learned. So there are five.

## How it uses Kotlin Multiplatform

| Code | Lines | Share |
|---|---:|---:|
| Shared by every platform (`shared/src/commonMain`) | 4,969 | **95%** |
| Platform code in `shared` (sharing, buzzing, saving, and the iOS entry point) | 231 | 4% |
| Android, Desktop and Web launchers | 54 | 1% |

Lines of Kotlin, not counting blank lines, comments or tests. The iOS launcher adds 24
lines of Swift.

The shared code holds the physics, muscles, learning, race rules **and all the screens**,
which are made with Compose Multiplatform.

**Each platform shares in its own way.** The shared code asks for a `Sharer` with
`expect fun rememberSharer()`, and each platform supplies the `actual` one: the system
share sheet on Android and iOS, and the clipboard on Desktop and in browsers. The web
launcher also reads `?beast=` from the page address, so a shared link opens the beast.
Buzzing works the same way with `expect fun rememberBuzzer()`: the vibration motor on
Android, the haptic engine on iOS, and the browser's vibrate call on the web. Desktops
have nothing to buzz, so there it does nothing. Saving uses `expect fun rememberStorage()`:
the app's settings on Android and iOS, a file called `.sketch-beasts/beasts.txt` in your
home folder on Desktop, and local storage in browsers.

**The same drawing learns the same way.** Platforms can disagree about the last digits of
`sin` or `atan2`, so the game avoids them. It uses `Double`, simple arithmetic, `sqrt` and
its own random numbers. Tests compare walking and learning with recorded results **to the
last digit**. They pass on the desktop JVM, Wasm, JavaScript and the iOS simulator, and
Android's tests run them on the computer's JVM.

### Where things are

| Folder | What's inside |
|---|---|
| `shared/src/commonMain/…/draw` | The drawing pad and its shape tools |
| `shared/src/commonMain/…/engine` | Physics: particles, springs, ground |
| `shared/src/commonMain/…/creature` | Drawings into creatures, muscles, gaits, googly eyes |
| `shared/src/commonMain/…/learning` | Random numbers and the gait trainer |
| `shared/src/commonMain/…/title` | The title screen, its walking bug, and the How to play guide |
| `shared/src/commonMain/…/race` | The ten courses, race rules, stars and beast races |
| `shared/src/commonMain/…/play` | The learning, race, results and beast race screens, and the courses' scenery |
| `shared/src/commonMain/…/share` | Creature codes, and the Share and Load buttons |
| `shared/src/commonMain/…/feel` | Buzzes |
| `shared/src/commonMain/…/save` | The book of kept beasts, their names, the leaderboard, and how it's all written as text |
| `shared/src/commonMain/…/gallery` | The *My beasts* and leaderboard screens |
| `shared/src/<platform>Main/…/share`, `…/feel`, `…/save` | How each platform shares, buzzes and saves |
| `androidApp`, `desktopApp`, `webApp`, `iosApp` | A small launcher for each platform |

## Tests and code style

```shell
./gradlew :shared:jvmTest              # Desktop
./gradlew :shared:testAndroidHostTest  # Android code, on your computer (needs the Android SDK)
./gradlew :shared:wasmJsTest           # Web, Wasm (needs Chrome)
./gradlew :shared:jsTest               # Web, JavaScript (needs Chrome)
./gradlew :shared:iosSimulatorArm64Test   # iOS simulator (Mac only)
```

The code follows the official Kotlin style. Two tools check it: **ktlint** checks the
layout, and **detekt** looks for problems such as unexplained numbers in the code. Their
settings are in `.editorconfig` and `config/detekt/detekt.yml`.

```shell
./gradlew ktlintCheck detekt   # Check the style (both should report nothing)
./gradlew ktlintFormat         # Fix the layout automatically
```

GitHub runs all of these, and builds every app, on
[every push](https://github.com/SillyMarvellousChad/sketch-beasts/actions).

## Known limits

- Parts of a creature can pass through each other.
- The gallery keeps the 40 newest beasts. Making another lets the oldest go.
- The iOS app is built and its tests run automatically, and every push opens it in an
  iPhone simulator to check that it starts. It hasn't been played by hand yet.

## How it was made

Sketch Beasts is my idea: a game where your own drawing comes to life, teaches itself to
walk, and then races. I decided what the game should do and what to add as it grew
(learning to walk, beast races, names, the leaderboard, shape tools, ten obstacle courses,
the how-to-play guide). I played it as it was built and reported what was broken or
confusing, for example when racing was hidden for older beasts and when the finishing
places weren't showing.

I built it with Claude, an AI coding assistant made by Anthropic. Claude wrote most of the
Kotlin code and tests, following my instructions, and explained how the parts work in
lesson files so I could learn Kotlin along the way. Claude also designed the app icon, a
beast with googly eyes.

## License

[MIT](LICENSE). Made for the Kotlin Student Coding Competition, KotlinConf 2027.
