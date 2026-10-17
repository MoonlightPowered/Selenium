<div align="center">

<a href="https://moonlightpowered.com">
  <img src="assets/selenium_banner.png" alt="Selenium">
</a>

## 💎 Selenium 💎
Selenium is a [Paper](https://github.com/PaperMC/Paper)/[Pufferfish](https://github.com/pufferfish-gg/Pufferfish/) fork that restores legacy 1.8 combat in modern versions.


</div>

> [!WARNING]
> This project is in its early stages and I do not recommend using it. \
> At the time of writing this, it DOES NOT match a 1.8 combat behavior 1:1. 
>

> [!CAUTION]
> Any plugin that expects modern combat mechanics is considered incompatible. \
> Any plugin that attempts to restore 1.8 behavior is also considered fundamentally incompatible,
> as it does the exact same thing this project attempts to achieve. \
> Entity tracking has been moved after ticking entities, any plugin relying on this behavior
> will also be considered incompatible.
>

> [!CAUTION]
> Migration from Paper or other forks to Selenium is possible, however
> migration from Selenium to Paper or other forks is not supported. \
> Selenium modifies, some items data components **permanently**, these will
> persist after migration. \
> For example, all exiting swords will still be able to block attacks after migrating
> to other software. Selenium has no reliable way to undo these changes for migration.
>

Design
------
Given Minecraft is headed to be fully data-driven and is already very customizable, anything that can be achieved via
data components, will only have the default values changed to match legacy combat.

Anything that cannot be achieved with components, will instead have its own dedicated patch, trying to keep plugin compatibility
whenever possible.

This project can be considered a pseudo-fork of [PandaSpigot](https://github.com/hpfxd/pandaspigot). Selenium doesn't take patches
directly from PandaSpigot, but I use their setup to have access to 1.8 source code.

Limitations
------
Legacy combat will not be toggleable for the foreseeable future. This means all players will experience legacy combat
when playing in servers running Selenium with no way to use modern combat.

This also means that plugin compatibility is limited in terms of combat mechanics, as it breaks expectations over how often can
players attack, how the default knockback is going to be, etc. \
I also expect plugins that attempt to mimic legacy combat, such as OldCombatMechanics, will be fundamentally incompatible
with Selenium, as both do the same thing.

Goals and Non-goals
------
### Goals
1. Selenium will restore al the required server-side changes for players to experience 1.8 combat
  in modern versions. This means players running 1.8 clients will experience 1:1 1.8 combat when the server
  runs ViaRewind
2. Support the latest version of Minecraft on the server, and both 1.8 and the latest version of any client.
3. Provide features common to legacy 1.8 forks in terms of combat. This includes: configurable knockback, 
  API for knockback behaviors, custom pearl behavior.

### Non-goals
1. Selenium will not use server-side tricks to re-create 1.8 combat on modern clients. This means, for example,
  that players connecting through a modern client will not experience the inflated hitboxes 1.8 used to have.
2. Selenium will not support older server versions, or other version in between 1.8 and the latest on the 
  client (e.g. 1.16, 1.19, etc.).
3. Selenium will not provide optimizations or features from other forks such as Purpur, Leaf, Canvas, etc. It
  will also not restore legacy world generation, biomes or any non-combat related features.

Use cases
------
The main use cases for Selenium are game modes that require an exact replica of 1.8, modes such as:
1. Practice
2. Survival Games
3. HCF

However, Selenium is also useful in other modes that don't require high fidelity, such as:
1. Bedwars
2. Skywars
3. Factions
4. Annihilation
5. And other any fast-phased combat minigame!

You can also start creating new fast-phased combat minigames, without giving up on modern features!

License
------
All patches are licensed under the MIT license. \
All code specific to Selenium is also licensed under the MIT license. \
As a fork of [Paper](https://github.com/PaperMC/Paper)/[Pufferfish](https://github.com/pufferfish-gg/Pufferfish), 
the upstream code and patches follow [Paper's License](https://github.com/PaperMC/Paper/blob/main/LICENSE.md) and [Pufferfish's License](https://github.com/pufferfish-gg/Pufferfish).

See [PaperMC/Paper](https://github.com/PaperMC/Paper), and [PaperMC/Paperweight](https://github.com/PaperMC/paperweight) for the license of material used by this project.

When contributing to Selenium, code and patches will be considered as released under the MIT license. \
When forking Selenium, you get all the freedom granted by the MIT license. \
When taking substantial code or patches from Selenium (without forking), we do ask the following: 

1. Do not omit, relocate or rename the packages or classes of this project.
2. If your project includes a grand part of Selenium, consider forking instead.
3. If your project has included the entirety of Selenium, be sure to include your fork as brand-compatible with `moonlight:selenium` in `ServerBuildInfoImpl#isBrandCompatible`.

The goal of Selenium is to give server owners that are stuck in 1.8 an alternative Bukkit/Paper sub-ecosystem to migrate to, while preserving
the server-side changes that make 1.8 PvP possible, without sacrificing modern features for modern players. \
For this to be possible, plugins made with 1.8 combat in mind need a standard to follow, a consistent API that can
work in any platform that implements these server-side combat changes and features.

How To (Plugin Developers)
------
* See our API [here](selenium-api)
##### Gradle
```kotlin
repositories {
    maven {
        url = uri("https://repo.moonlightpowered.com/releases/")
    }
}

dependencies {
    compileOnly("com.moonlightpowered.selenium:selenium-api:26.3.build.+")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}
```
##### Maven

```xml
<repository>
    <id>moonlight</id>
    <url>https://repo.moonlightpowered.com/releases/</url>
</repository>
```

```xml
<dependency>
    <groupId>com.moonlightpowered.selenium</groupId>
    <artifactId>selenium-api</artifactId>
    <version>[26.3.build,)</version>
    <scope>provided</scope>
</dependency>
```

How To (Compiling Jar From Source)
------
To compile Paper, you need JDK 25 and an internet connection.

Clone this repo, run `./gradlew applyAllPatches`, then `./gradlew createPaperclipJar` from your terminal. You can find the compiled jar in the `paper-server/build/libs` directory.

To get a full list of tasks, run `./gradlew tasks`.

How To (Pull Request)
------
See [Contributing](CONTRIBUTING.md)

Credits
------

1. PaperMC Team.
2. Pufferfish Host.
3. PandaSpigot Team.
4. Winds-Studio, for their auto release script.
