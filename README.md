# Defense Tower 3.0

Defense towers for **Necesse 1.4.1**. Works on both the stable build and the new renderer beta.

![All ten towers at tier 3, animated](docs/towers.gif)

Ten kinds of towers, each in three tiers, crafted at a Workstation. They shoot the closest hostile mob, over walls, fences and doors. Vortex aims at the biggest crowd instead, and its pull does not go through walls. Connect a wire to use a tower as a lighthouse. Hold the quick move key (Shift) over a tower to see its stats and range. Every kind has its own look, and the marks on its base show the tier. Tier 2 towers are animated, tier 3 towers even more, and they glow in the dark.

The mod also speeds up how the game updates light, for torches and lamps too. It is the same light engine as in Let there be Light!, and both mods work together.

| Tower | Effect |
|---|---|
| Frost | Short range, slows |
| Fire | Short range, burns |
| Poison | Poisons |
| Cannon | Slow, area damage |
| Magic | Slow, longest range, hits instantly |
| Bullet | Very fast, bleeds |
| Storm | Lightning that jumps to more enemies, weaker with each jump |
| Vortex | Pulls a crowd together, little damage |
| Web | Leaves webs that slow enemies and hurt each of them once |
| Sanctuary | Heals players and settlers, does not attack. Several do not heal faster |

Towers cannot be placed in incursions. Servers and clients both need the mod.

## Coming from Defense Tower 2.0

Disable the old mod first, the game stops with a message if both are enabled. Towers in existing worlds stay, because the object IDs are the same. The game warns that the mods changed the first time you load such a world: back up the world, then choose "Load anyway".

## Building

`./gradlew buildModJar` writes the jar to `build/jar`. `./gradlew copyMod` also copies it to the game's mods folder.

## Credits

Based on [Defense Tower 2.0](https://steamcommunity.com/sharedfiles/filedetails/?id=3714157364) by Wildwasabi, which continues the original Defense Tower by Chipmunks. The tower textures are new and made for this mod.
