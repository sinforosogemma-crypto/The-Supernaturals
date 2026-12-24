# Supernatural: Blood & Moon

A Fabric 1.20.1 Java mod starter for Minecraft. Original 3D cuboid models, animated wings, cinematic transformation camera, RPG bloodline progression and medieval structures.

## Requirements

- Minecraft Java Edition 1.20.1
- Java JDK 17
- Gradle 8.6 (or a compatible Gradle version)
- Fabric Loader 0.15.11
- Fabric API 0.92.2+1.20.1

## Run in a development client

1. Install JDK 17 and Gradle.
2. Open a terminal in this folder.
3. Run `gradle runClient`.
4. Create a creative world to test.
5. Press K to open the bloodline menu.
6. Choose Vampire or Werewolf. To test Hybrid immediately, enable cheats and use `/supernatural grantxp @s 10000` before choosing a bloodline.
7. Press V to transform. The orbit camera and awakening overlay last four seconds.
8. Press K to unlock skills. Kill mobs or use Blood Shards and Moon Fangs to gain XP.
9. For gliding: unlock Blood Drain, then Night Wings. Transform, jump from a safe height and hold sneak while falling.

## Build a distributable JAR

Run `gradle build`. The mod JAR should appear in `build/libs/`. Copy the non-sources JAR and Fabric API into your 1.20.1 Fabric profile's `mods` folder.

This source archive has no Gradle wrapper. If you have Gradle installed, run `gradle wrapper --gradle-version 8.6` to generate one.

## Commands

- `/supernatural choose vampire`
- `/supernatural choose werewolf`
- `/supernatural choose hybrid` (human players level 10 or higher)
- `/supernatural transform`
- `/supernatural grantxp @s 1000` (operator)
- `/supernatural reset` (operator; resets your bloodline)
- `/place template supernatural:castle` (test the ruined castle)
- `/place template supernatural:crypt` (test the crypt)

## Features implemented

- Persistent per-player bloodline, XP, levels, skill points and skills.
- Vampire, werewolf and late-game hybrid bloodlines.
- Four-second orbiting cinematic camera and transformation HUD.
- Animated 3D vampire wings, werewolf snout, ears, tail and claws.
- Skill tree: blood drain (healing), night wings (gliding), feral claws (speed), moon rage (strength).
- Two naturally generated medieval ruins with randomized chest loot.
- Blood Shards and Moon Fangs grant 60 XP each when right-clicked.
- Multiplayer state synchronization, using a simple broadcast suitable for small servers.

## Known limitations

This is an uncompiled starter project, not a tested release. It uses a basic camera cutscene rather than a separate animated cinematic scene; players can still move during the cutscene. The models are custom blocky geometry, not GeckoLib models. There are no custom enemy mobs, boss AI, custom armor, sounds, or dedicated transformation animation keyframes. Wings glide rather than provide unrestricted flight. The castle and crypt are single-room templates with no custom monster spawners. Multiplayer synchronization is intentionally simple and should be optimized for large servers. No external art assets are required.

## Suggested roadmap

- Blood moon and lunar phase bonuses.
- Vampire hunters, ancient vampire lord and werewolf alpha bosses.
- Hunter camps, abandoned cathedral, ruined manor, moon shrine.
- Animated vampire bite and werewolf pounce abilities.
- Sunlight weakness, garlic wards, silver weapons and holy relics.
- Vampire blood meter, werewolf rage meter and hunger integration.
- Branching hybrid skill tree and ultimate transformation.
- Reputation with supernatural factions.
- Rare relics and crafting recipes from structure loot.
- Custom sounds, particles, ambient music and transformation poses.
- Server configuration for XP, cooldowns and worldgen frequency.
