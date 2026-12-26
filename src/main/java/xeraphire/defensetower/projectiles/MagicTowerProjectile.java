package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.entity.mobs.Mob;
import necesse.entity.projectile.laserProjectile.LaserProjectile;
import necesse.entity.trails.Trail;
import necesse.level.maps.CollisionFilter;
import xeraphire.defensetower.objects.DefenseTowerBaseObject;

public class MagicTowerProjectile extends LaserProjectile {
    private static final Color COLOR = new Color(75, 0, 25);

    private CollisionFilter levelCollisionFilter;

    @Override
    public void init() {
        super.init();
        this.givesLight = true;
        this.height = 64.0f;
        this.heightBasedOnDistance = true;
        this.bouncing = 1000;
        this.piercing = 1;
    }

    @Override
    protected int getExtraSpinningParticles() {
        return super.getExtraSpinningParticles() + 3;
    }

    @Override
    public boolean canHit(Mob mob) {
        return mob.isHostile && mob.canTakeDamage();
    }

    /** The game's own direction depends on where in the world the hit is, and can pull mobs towards the tower. */
    @Override
    public void applyDamage(Mob mob, float x, float y) {
        this.applyDamage(mob, x, y, this.dx, this.dy);
    }

    @Override
    protected CollisionFilter getLevelCollisionFilter() {
        // Asked for every few pixels. It only depends on the owner, and towers shoot without one.
        if (this.levelCollisionFilter == null) {
            this.levelCollisionFilter = DefenseTowerBaseObject.addShootOverFilter(super.getLevelCollisionFilter());
        }
        return this.levelCollisionFilter;
    }

    @Override
    public Color getParticleColor() {
        return COLOR;
    }

    @Override
    public Trail getTrail() {
        return new Trail(this, this.getLevel(), COLOR, 12.0f, 500, 18.0f);
    }
}
