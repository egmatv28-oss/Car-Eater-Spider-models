# Car Eater Spider

![Car Eater Spider](src/main/resources/logo.png)

**Car Eater Spider** is a NeoForge mod for Minecraft 26.4 that adds **30 vehicle-themed "devourer" mobs** — 15 creature types plus their giant 4x variants — to the world. They are procedurally animated, multi-legged predators that roam the world hunting players, villagers and other creatures, each with its own silhouette, special attack and abilities.

## The Devourers

- **Car Eater Spider** — the classic many-legged car devourer
- **Tow Truck Spider** — throws a boom hook that reels victims in for a bite
- **Lightning Racer Spider**
- **Rival Racer Beetle**
- **Hippie Van Centipede**
- **Forklift Crab** — raises its forks and discharges lightning in a frontal cone
- **Harvester Combine** — attacks with a spinning reel
- **Kamaz Devourer** — turns its dump bed toward the target and pours choking sand; the giant variant buries the area under a real sand mound
- **PAZik Devourer**
- **Excavator Devourer** — digs dirt and sand blocks and drops them nearby
- **Lighthouse Devourer** — charges up and fires a burning laser beam
- **iPhone Devourer**
- **Cola Can Devourer**
- **Burger Devourer**
- **Poop Devourer**

Every devourer also has a **giant 4x variant** — bigger, tougher and far more destructive.

## Features

- **30 mobs** — 15 devourer types plus their giant variants
- **Real legged locomotion** — a server-side walking simulation keeps the body supported by planted foot contacts, with weight shift and body tilt; clients only solve two-bone IK from those contacts, so every leg steps naturally over terrain instead of sliding
- **Unique attacks and abilities** — reeling hooks, lightning cones, sand-dumping beds, digging and dropping blocks, a burning laser beam, spinning reels and more
- **Spawn eggs** for every devourer in a dedicated creative tab
- **Vanilla sound effects** and block step sounds — no custom audio required
- Works in singleplayer and on dedicated servers (install on both client and server)

## How the mobs move

All movement is simulated on the server (`WalkerSim`): the body is a point mass carried by planted foot contacts (spring/damper + balance), and feet are chosen ahead of the body. The resulting foot contacts, body shift and tilt are synced to clients; `DevourerModel` only solves two-bone IK from those contacts, so the client never invents its own gait.

## Requirements

- **Minecraft 26.4**
- **NeoForge 26.4** (built against NeoForge 26.4.0.0-beta; the jar also runs on NeoForge 26.4.0.34-beta)
- **Java 25**

## Building from source

Requires JDK 25 on `JAVA_HOME` / `PATH` (Minecraft 26.x uses Java 25).

```cmd
:: Windows
gradlew.bat build
gradlew.bat runClient
gradlew.bat runServer
```

```bash
# Linux / macOS
./gradlew build
./gradlew runClient
./gradlew runServer
```

The built jar is written to `build/libs/car-eater-spider-1.0.0.jar`.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/com/devourers/Devourers.java` | Registry: entity types, spawn eggs, attributes, creative tab |
| `src/main/java/com/devourers/entity/Devourer.java` | Base mob: movement dispatch, combat, sync data, peaceful handling |
| `src/main/java/com/devourers/entity/WalkerSim.java` | Server-side legged locomotion simulation |
| `src/main/java/com/devourers/entity/*Devourer.java`, etc. | Per-mob attributes, leg layout, special attacks |
| `src/main/java/com/devourers/client/DevourerModel.java` | Shared model base + two-bone IK |
| `src/main/java/com/devourers/client/*Model.java`, `*Renderer.java` | Per-mob models and overlays (beam, hook) |
| `src/main/resources/` | Textures, item models, language file, damage types and mod logo |
| `models/` | Blockbench source models (`.bbmodel`) and reference renders |

## Models

The `models/` folder contains the original Blockbench `.bbmodel` sources and reference preview renders. Some files keep their pre-rename names:

| Model file | Mob |
| --- | --- |
| `car_eater_devourer.bbmodel` | Car Eater Spider |
| `mater.bbmodel` | Tow Truck Spider |
| `lightning_mcqueen_spider.bbmodel` | Lightning Racer Spider |
| `guido_crab.bbmodel` | Forklift Crab |
| `frank_combine.bbmodel` | Harvester Combine |
| `fillmore_centipede.bbmodel` | Hippie Van Centipede |
| `chick_hicks_beetle.bbmodel` | Rival Racer Beetle |

The remaining models match their current mob names.

## Credits

- Dedicated to my daughter, who inspired this mod.
- Author: egmatv28@gmail.com
- Models and code were created with OpenCode Go (DeepSeek V4.1 Flash 1214).

## License

Mod code and assets are licensed under the MIT License (see `LICENSE`). Files originating from the NeoForged MDK template remain under their own MIT license (see `TEMPLATE_LICENSE.txt`).
