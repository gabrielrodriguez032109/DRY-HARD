# DRY HARD: Tactical Paint-Watching Simulator

One wall. One security deposit. One coat of **Mildly Depressing Beige**. Dry the paint to 100% while you swat flies, brush out drips, and keep your roommate's fingerprints off the finish.

[![DRY HARD gameplay trailer](trailer-preview.png)](DRY-HARD-Trailer.mp4)

[Watch or download the gameplay trailer](DRY-HARD-Trailer.mp4)

## Play

With **Java 17 or later** installed, download [DRY-HARD.jar](DRY-HARD.jar) and open it, or run:

```sh
java -jar DRY-HARD.jar
```

Choose **Start** for the opening and three-step tutorial. The narrator will explain your questionable life choices.

## Controls

| Input | Action |
| --- | --- |
| Left-click | Swat bugs, shoo hands, and buy upgrades |
| Click and drag | Brush out drips and scrub humidity clouds |
| Space | Advance dialogue or activate Hairdryer Overdrive while playing |
| P / Esc | Pause or resume |
| M | Toggle sound |
| R | Restart the current coat |

## Gameplay

- Spend **Patience** on five workbench upgrades, from a desk fan to a bug zapper.
- Aim **Hairdryer Overdrive** to dry a patch faster and clear nearby humidity.
- Fend off **Kevin** and **Barnaby the Horsefly** before they ruin the finish.
- Unlock six trophies, try a **Fresh Coat** with a new palette, and discover three endings.

## Build from source

Use **JDK 17 or later**. Run these commands from the repository root:

```sh
javac -d out src/*.java
java -cp out Main
```

The game uses Swing for its 320×180 pixel canvas, scaled up 4× with nearest-neighbor rendering. All game sprites and sound effects are generated in Java. The trailer was edited from scripted gameplay captured in the game engine.
