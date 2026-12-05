# Overworld Wings (Paper 1.21.11)

A standalone plugin: a nature and wind Elytra. Separate from the Celestial Wings plugin (golden celestial energy); both can run together.

## Build
Java 21 + Maven:

    mvn clean package

Drop `target/OverworldWings-1.0.0.jar` into `plugins/`.

## Use
    /overworldwings give [player]      (alias /owings)
    /overworldwings reload
Permission `overworldwings.admin` (op) for the command, `overworldwings.use` (everyone) for the ability.
Also craftable (see `config.yml`).

## Features
- **Natural Flight (passive):** glides like a normal Elytra, green and white particle trail while flying.
- **Windburst (ability):** while gliding with the Wings equipped, right-click or press the swap-hands key (F).
  Launches you forward like a firework rocket, 8 second cooldown. Burst of green and white particles, an expanding
  gust that shoves nearby creatures away, a swirling wind trail behind you, and a powerful gust-of-wind sound.
- Right-click is ignored while holding a firework rocket, so rockets still work normally.
- Right-clicking with both hands completely empty is not sent to the server by Minecraft, so use the swap key in that case.
