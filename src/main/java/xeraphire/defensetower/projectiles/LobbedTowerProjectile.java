package xeraphire.defensetower.projectiles;

import necesse.entity.mobs.Mob;
import necesse.level.maps.LevelObjectHit;

/** A shot that flies over mobs and does something where it lands. */
public abstract class LobbedTowerProjectile extends TowerProjectile {
    private int effectAmount;

    @Override
    public void init() {
        super.init();
        this.setWidth(15.0f);
        this.canHitMobs = false;
        this.doesImpactDamage = false;
        this.trailOffset = 0.0f;
    }

    /** Lands on the point it was aimed at, only used on the server. */
    public void landAfter(float distance, int effectAmount) {
        this.setDistance(Math.max(1, Math.round(distance)));
        this.effectAmount = effectAmount;
    }

    @Override
    protected int getTextureCenterY() {
        return this.texture.getHeight() / 2;
    }

    @Override
    public float getAngle() {
        return this.getWorldEntity().getTime() - this.spawnTime;
    }

    @Override
    public void doHitLogic(Mob mob, LevelObjectHit object, float x, float y) {
        super.doHitLogic(mob, object, x, y);
        if (this.isServer()) {
            this.land(x, y, this.effectAmount);
        }
    }

    protected abstract void land(float x, float y, int effectAmount);
}
