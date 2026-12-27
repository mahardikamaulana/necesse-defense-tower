# Defense Tower 3.0

Ten kinds of defense towers in three tiers, for **Necesse 1.4.1** on the stable build and the new renderer beta.

![All ten towers at tier 3, animated](docs/towers.gif)

[Download](https://github.com/mahardikamaulana/necesse-defense-tower/releases/latest) | [For server owners](#for-server-owners) | [For developers](#for-developers)

## For server owners

> [!WARNING]
> **Use the stable build for a dedicated server.** On the new renderer beta, the dedicated server crashes while creating a world, even without any mods (checked on 27 December 2026). That is a bug in the game. Hosting a world from inside the game works on both builds.

### Install

1. Put the jar in the server's `mods` folder. New mods are enabled automatically.
   - Windows: `%APPDATA%\Necesse\mods\`
   - Linux: `~/.config/Necesse/mods/`
   - macOS: `~/Library/Application Support/Necesse/mods/`
   - With `-datadir <folder>`: `<folder>/mods/`
2. Restart the server. The log should say `Found mod: Defense Tower 3.0`.

**Every player needs the mod too, in the same version.** The game refuses players whose mods, versions or load order differ from the server's.

If you start the server with your own Java instead of the one that comes with it, and it stops with `Could not self-attach to current VM`, add `-Djdk.attach.allowAttachSelf=true` before `-jar`.

### Replacing Defense Tower 2.0

1. Stop the server and back up the world.
2. Remove the old mod's jar. The server does not start with both.
3. Add the new jar and start the server. Placed towers stay, because the object IDs are the same.

### What it changes on your server

- Towers only hurt hostile mobs, never players, settlers or animals.
- They shoot over walls, fences and doors. They cannot be placed in incursions.
- Towers are crafted at a Workstation. Tier 1 needs Demonic Bars, tier 2 any deep biome bar, tier 3 Nightsteel or Spiderite Bars, plus coins, stone, logs and a special material.
- A tower without a target only looks for one five times per second.
- Light updates are faster, for the game's own torches and lamps too. It works together with Let there be Light!, which has the same light engine.
- There are no settings. To change the balance, see [Changing the balance](#changing-the-balance).

### Balance

Values are for tier 1 / 2 / 3, as in the game's tooltips.

| Tower | Damage | Shots per second | Range in tiles | Effect |
|---|---|---|---|---|
| Frost | 10 / 25 / 50 | 3.3 / 5 / 10 | 11 | Slows |
| Fire | 10 / 25 / 50 | 3.3 / 5 / 10 | 11 | Burns |
| Poison | 15 / 45 / 135 | 0.8 / 1 / 1.3 | 14 | Poisons |
| Cannon | 30 / 60 / 180 | 0.5 / 0.67 / 0.83 | 14 | Area damage |
| Magic | 40 / 100 / 300 | 0.5 / 0.57 / 0.67 | 20 | Hits instantly |
| Bullet | 10 / 25 / 50 | 6.7 / 10 / 20 | 14 | Bleeds |
| Storm | 20 / 50 / 130 | 0.67 / 0.8 / 1 | 14 | Jumps to up to 3 / 5 / 7 enemies, weaker each time |
| Vortex | 10 / 20 / 60 | 0.25 / 0.29 / 0.33 | 14 | Pulls enemies from 4 / 6 / 8 tiles, not through walls |
| Web | 10 / 20 / 60 | 0.33 / 0.4 / 0.5 | 14 | 1 / 3 / 4 webs that slow, each hurts an enemy once |
| Sanctuary | none | every 5 seconds | 8 / 10 / 12 | Heals players and settlers by 0.4 / 0.6 / 1% of max health. Up to 5 add up |

## For developers

### Build

You need Necesse installed through Steam and JDK 17 or newer (tested with 17 and 25).

```sh
./gradlew buildModJar   # writes the jar to build/jar
./gradlew copyMod       # also copies it to the game's mods folder
./gradlew runDevClient  # starts the game with the mod and cheats
```

Game not found? Add `-PgameDirectory="<folder with Necesse.jar>"`.

### Where things are

Everything is in `src/main/java/xeraphire/defensetower`.

| File | What it does |
|---|---|
| `TowerType` | All stats: damage, cooldown, range, effect strength |
| `DefenseTowerMod` | Registration and recipes |
| `DefenseTowerEntity` | Finds targets, shoots and heals, on the server |
| `objects/` | Placing, drawing, tooltips, lighthouse |
| `projectiles/`, `*Event` | What each kind of shot does |
| `light/` | Replacement for the game's static light updates |

### Changing the balance

Edit `TowerType` or the recipes in `DefenseTowerMod`, and **raise `modVersion` in `build.gradle`**. The game only compares ID, version and load order, so players with a different jar of the same version could still join and see wrong values. Then give the same jar to the server and all players.

### Before you change something

- **Object IDs:** keep `defensetower<type>_t<tier>` and `defensetower<type>2_t<tier>`. Existing worlds depend on them.
- **Two game builds:** one jar has to run on both. Some classes differ although the code compiles, such as the particle sheets in `GameResources`. `ParticleSprite` shows how to handle that. Test on both.
- **Textures:** all towers share `objects/defensetowers.png`. The order of `TowerType` is the order in the sheet. Below the towers is one row of 8 animation frames for each tower, tier 2 first, then tier 3.
- **Light engine:** it patches `StaticLightUpdater.runUpdate`, so it can clash with other mods that change the same method. Switching a tower's lamp took 0.3 to 1.2 ms with the game's code and 0.1 to 0.15 ms with this one.

Bug reports and pull requests are welcome in [Issues](https://github.com/mahardikamaulana/necesse-defense-tower/issues). For a crash, please add the log and the list of your mods.

## Credits

Based on [Defense Tower 2.0](https://steamcommunity.com/sharedfiles/filedetails/?id=3714157364) by Wildwasabi, which continues the original [Defense Tower](https://steamcommunity.com/sharedfiles/filedetails/?id=2830717128) by Chipmunks. The idea and the first six kinds of towers come from their mods. The textures are new and made for this mod.

## License

[MIT](LICENSE). You can use, change and share this mod, also in your own mods, as long as you credit Xeraphire by keeping the copyright notice.

This covers the work done for Defense Tower 3.0. What comes from the earlier mods belongs to Wildwasabi and Chipmunks, so please credit them too.
