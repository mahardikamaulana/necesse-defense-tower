package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.entity.mobs.Mob;
import necesse.entity.trails.Trail;
import necesse.level.maps.LevelObjectHit;
import xeraphire.defensetower.TowerExplosionEvent;

public class CannonTowerProjectile extends TowerProjectile {
    @Override
    public void init() {
        super.init();
        this.setWidth(15.0f);
        this.doesImpactDamage = false;
        this.trailOffset = 0.0f;
    }

    @Override
    public Trail getTrail() {
        return new Trail(this, this.getLevel(), new Color(30, 30, 30), 14.0f, 250, this.getHeight());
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
            this.getLevel().entityManager.events.add(new TowerExplosionEvent(x, y, this.getDamage(), this.getOwner()));
        }
    }
}
