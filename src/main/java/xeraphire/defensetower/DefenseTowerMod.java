package xeraphire.defensetower;

import necesse.engine.modLoader.LoadedMod;
import necesse.engine.modLoader.ModLoader;
import necesse.engine.modLoader.annotations.ModEntry;
import necesse.engine.registries.ItemRegistry;
import necesse.engine.registries.LevelEventRegistry;
import necesse.engine.registries.ProjectileRegistry;
import necesse.engine.registries.RecipeTechRegistry;
import necesse.inventory.recipe.Ingredient;
import necesse.inventory.recipe.Recipe;
import necesse.inventory.recipe.Recipes;
import xeraphire.defensetower.objects.DefenseTowerObject;
import xeraphire.defensetower.projectiles.BulletTowerProjectile;
import xeraphire.defensetower.projectiles.CannonTowerProjectile;
import xeraphire.defensetower.projectiles.FireTowerProjectile;
import xeraphire.defensetower.projectiles.FrostTowerProjectile;
import xeraphire.defensetower.projectiles.MagicTowerProjectile;
import xeraphire.defensetower.projectiles.PoisonTowerProjectile;
import xeraphire.defensetower.projectiles.VortexTowerProjectile;
import xeraphire.defensetower.projectiles.WebTowerProjectile;

@ModEntry
public class DefenseTowerMod {
    private static final String PREVIOUS_MOD_ID = "wasabi.defensetower";

    public void init() {
        // Both mods register the same object IDs, so that existing worlds keep their towers.
        for (LoadedMod mod : ModLoader.getEnabledMods()) {
            if (mod.id.equals(PREVIOUS_MOD_ID)) {
                // Shown in the game's mod crash window, which does not wrap lines.
                throw new IllegalStateException("two Defense Tower mods are enabled.\n\n"
                        + "Defense Tower 3.0 replaces the old one, please keep only one:\n"
                        + "1. Click \"Disable the mods\" and start the game again.\n"
                        + "2. In the Mods menu, disable \"" + mod.name + "\" by " + mod.author + ".\n"
                        + "3. Enable \"Defense Tower 3.0\" and restart.\n");
            }
        }

        for (TowerType type : TowerType.values()) {
            for (int tier = 1; tier <= TowerType.TIERS; ++tier) {
                DefenseTowerObject.register(type, tier);
            }
        }

        ProjectileRegistry.registerProjectile(TowerType.FROST.projectileStringID, FrostTowerProjectile.class, "sprinkler", "sprinkler_shadow");
        ProjectileRegistry.registerProjectile(TowerType.FIRE.projectileStringID, FireTowerProjectile.class, "sparkler", "sparkler_shadow");
        ProjectileRegistry.registerProjectile(TowerType.POISON.projectileStringID, PoisonTowerProjectile.class, "poisonarrow", "arrow_shadow");
        ProjectileRegistry.registerProjectile(TowerType.CANNONBALL.projectileStringID, CannonTowerProjectile.class, "cannonball", "cannonball_shadow");
        ProjectileRegistry.registerProjectile(TowerType.MAGIC.projectileStringID, MagicTowerProjectile.class, "voidlaser", "ascendedbolt_shadow");
        ProjectileRegistry.registerProjectile(TowerType.BULLET.projectileStringID, BulletTowerProjectile.class, "simplebullet", "simplebullet_shadow");
        ProjectileRegistry.registerProjectile(TowerType.VORTEX.projectileStringID, VortexTowerProjectile.class, "ascendedorb", "ascendedorb_shadow");
        ProjectileRegistry.registerProjectile(TowerType.WEB.projectileStringID, WebTowerProjectile.class, "webball", "webball_shadow");
        LevelEventRegistry.registerEvent("defensetowerevent_explosion", TowerExplosionEvent.class);
        LevelEventRegistry.registerEvent("defensetowerevent_storm", StormLightningEvent.class);
        LevelEventRegistry.registerEvent("defensetowerevent_vortex", VortexEvent.class);
        LevelEventRegistry.registerEvent("defensetowerevent_web", TowerWebEvent.class);
        LevelEventRegistry.registerEvent("defensetowerevent_sanctuary", SanctuaryPulseEvent.class);

        for (String bar : new String[]{"spideritebar", "nightsteelbar"}) {
            ItemRegistry.getItem(bar).addGlobalIngredient("anyincursionbar");
        }
        for (String bar : new String[]{"ancientfossilbar", "tungstenbar", "glacialbar", "myceliumbar"}) {
            ItemRegistry.getItem(bar).addGlobalIngredient("anydeepbar");
        }
    }

    public void postInit() {
        registerRecipes(TowerType.FROST, new int[]{500, 2500, 5000}, new int[]{250, 500, 1000}, new int[]{50, 150, 400}, new String[]{"frostarrow", "frostarrow", "frostarrow"}, new int[]{250, 1000, 2000});
        registerRecipes(TowerType.FIRE, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"firearrow", "firearrow", "firearrow"}, new int[]{400, 800, 1600});
        registerRecipes(TowerType.POISON, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"poisonarrow", "poisonarrow", "poisonarrow"}, new int[]{400, 800, 1600});
        registerRecipes(TowerType.CANNONBALL, new int[]{1500, 5000, 10000}, new int[]{500, 1000, 2000}, new int[]{125, 250, 500}, new String[]{"cannonball", "cannonball", "cannonball"}, new int[]{20, 30, 40});
        registerRecipes(TowerType.MAGIC, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"frostshard", "voidshard", "voidshard"}, new int[]{50, 20, 30});
        registerRecipes(TowerType.BULLET, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"simplebullet", "simplebullet", "simplebullet"}, new int[]{400, 800, 1600});
        registerRecipes(TowerType.STORM, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"quartz", "quartz", "alchemyshard"}, new int[]{30, 60, 30});
        registerRecipes(TowerType.VORTEX, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"runestone", "ectoplasm", "phantomdust"}, new int[]{50, 20, 30});
        registerRecipes(TowerType.WEB, new int[]{750, 4000, 10000}, new int[]{400, 800, 1200}, new int[]{75, 150, 400}, new String[]{"cavespidergland", "silk", "spidervenom"}, new int[]{20, 20, 30});
        registerRecipes(TowerType.SANCTUARY, new int[]{1500, 5000, 10000}, new int[]{500, 1000, 2000}, new int[]{125, 250, 500}, new String[]{"healthpotion", "lifequartz", "superiorhealthpotion"}, new int[]{25, 20, 30});
    }

    private static void registerRecipes(TowerType type, int[] coins, int[] stone, int[] logs, String[] items, int[] itemAmounts) {
        String[] bars = {"demonicbar", "anydeepbar", "anyincursionbar"};
        int[] barAmount = {30, 20, 20};
        for (int i = 0; i < TowerType.TIERS; ++i) {
            Recipes.registerModRecipe(new Recipe(type.getObjectStringID(i + 1), 1, RecipeTechRegistry.WORKSTATION, new Ingredient[]{
                    new Ingredient(bars[i], barAmount[i]),
                    new Ingredient("coin", coins[i]),
                    new Ingredient("anystone", stone[i]),
                    new Ingredient("anylog", logs[i]),
                    new Ingredient(items[i], itemAmounts[i])
            }));
        }
    }
}
