package xeraphire.defensetower;

/** The order is also the order of the sprites in both texture sheets. */
public enum TowerType {
    FROST("frost", 420, 25, new float[]{10, 25, 50}, new int[]{300, 200, 100}),
    FIRE("fire", 420, 25, new float[]{10, 25, 50}, new int[]{300, 200, 100}),
    POISON("poison", 512, 25, new float[]{15, 45, 135}, new int[]{1250, 1000, 750}),
    CANNONBALL("cannonball", 512, 50, new float[]{30, 60, 180}, new int[]{2000, 1500, 1200}),
    MAGIC("magic", 704, 25, new float[]{40, 100, 300}, new int[]{2000, 1750, 1500}),
    BULLET("bullet", 540, 25, new float[]{10, 25, 50}, new int[]{150, 100, 50}),
    STORM("storm", 512, 0, new float[]{20, 50, 130}, new int[]{1500, 1250, 1000}, new int[]{3, 5, 7}),
    VORTEX("vortex", 512, 0, new float[]{10, 20, 60}, new int[]{4000, 3500, 3000}, new int[]{4, 6, 8}),
    WEB("web", 512, 0, new float[]{10, 20, 60}, new int[]{3000, 2500, 2000}, new int[]{1, 3, 4}),
    SANCTUARY("sanctuary", new int[]{320, 384, 448}, 0, new float[]{0, 0, 0}, new int[]{5000, 5000, 5000}, new int[]{4, 6, 10});

    public static final int TIERS = 3;
    /** This many Sanctuaries add up on one mob. Below 250 health, five of tier 3 heal less than a basic Health Potion every 30 seconds. */
    public static final int MAX_SANCTUARIES = 5;
    public static final int COUNT = values().length;

    public final String id;
    public final String projectileStringID;
    public final int knockback;
    private final int[] attackDistance;
    private final float[] damage;
    private final int[] cooldown;
    private final int[] effectAmount;

    TowerType(String id, int attackDistance, int knockback, float[] damage, int[] cooldown) {
        this(id, attackDistance, knockback, damage, cooldown, null);
    }

    TowerType(String id, int attackDistance, int knockback, float[] damage, int[] cooldown, int[] effectAmount) {
        this(id, new int[]{attackDistance, attackDistance, attackDistance}, knockback, damage, cooldown, effectAmount);
    }

    TowerType(String id, int[] attackDistance, int knockback, float[] damage, int[] cooldown, int[] effectAmount) {
        this.id = id;
        this.projectileStringID = "dtprojectile_" + id;
        this.attackDistance = attackDistance;
        this.knockback = knockback;
        this.damage = damage;
        this.cooldown = cooldown;
        this.effectAmount = effectAmount;
    }

    /** In level pixels, 32 per tile. */
    public int getAttackDistance(int tier) {
        return this.attackDistance[tier - 1];
    }

    public float getDamage(int tier) {
        return this.damage[tier - 1];
    }

    /** Milliseconds between shots. */
    public int getCooldown(int tier) {
        return this.cooldown[tier - 1];
    }

    public boolean hasEffectAmount() {
        return this.effectAmount != null;
    }

    /** Storm: mobs hit. Vortex: tiles it pulls from. Web: webs per shot. Sanctuary: tenths of a percent of max health. */
    public int getEffectAmount(int tier) {
        return this.effectAmount == null ? 0 : this.effectAmount[tier - 1];
    }

    public String getObjectStringID(int tier) {
        return "defensetower" + this.id + "_t" + tier;
    }

    public String getRightObjectStringID(int tier) {
        return "defensetower" + this.id + "2_t" + tier;
    }
}
