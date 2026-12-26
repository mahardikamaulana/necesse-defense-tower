package xeraphire.defensetower;

import java.awt.Color;
import java.awt.geom.Line2D;
import java.util.stream.Stream;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.levelEvent.explosionEvent.ExplosionEvent;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.entity.particle.Particle;
import necesse.gfx.GameResources;

/** An explosion that pulls hostile mobs to its center. */
public class VortexEvent extends ExplosionEvent {
    private static final Color[] COLORS = {new Color(15, 90, 99), new Color(43, 166, 163), new Color(134, 227, 214)};
    private static final int PARTICLE_LIFE_TIME = 500;

    public VortexEvent() {
        this(0.0f, 0.0f, 0, new GameDamage(0.0f));
    }

    public VortexEvent(float x, float y, int range, GameDamage damage) {
        super(x, y, range, damage, false, 0.0f);
    }

    @Override
    protected Stream<Mob> streamTargets() {
        return super.streamTargets().filter(target -> target.isHostile);
    }

    @Override
    protected boolean canHitMob(Mob target) {
        return target.canTakeDamage();
    }

    @Override
    protected void onMobWasHit(Mob mob, float distance) {
        GameDamage damage = this.getTotalMobDamage(this.getDistanceMod(distance));
        mob.isServerHit(damage, this.x - mob.x, this.y - mob.y, this.getPull(mob, distance), this);
    }

    /** Just enough to slide to the center: a mob slides its speed divided by its friction. */
    private float getPull(Mob mob, float distance) {
        Mob mount = mob.getMount();
        Mob moving = mount == null ? mob : mount;
        // Otherwise a fast pull could take a mob through a wall, into the base.
        if (this.level.collides(new Line2D.Float(moving.x, moving.y, this.x, this.y), moving.getLevelCollisionFilter())) {
            return 0.0f;
        }
        float friction = moving.getFriction();
        return friction <= 0.0f ? distance : distance * friction;
    }

    @Override
    protected void playExplosionEffects() {
        SoundManager.playSound(GameResources.teleport, SoundEffect.effect(this.x, this.y).volume(0.5f).pitch(0.6f));
    }

    @Override
    public float getParticleCount(float currentRange, float lastRange) {
        return super.getParticleCount(currentRange, lastRange) * 0.35f;
    }

    @Override
    public void spawnExplosionParticle(float x, float y, float dirX, float dirY, int lifeTime, float range) {
        float inwards = 250.0f / PARTICLE_LIFE_TIME;
        float toCenterX = (this.x - x) * inwards;
        float toCenterY = (this.y - y) * inwards;
        // A bit of sideways movement makes it swirl.
        this.level.entityManager.addParticle(x, y, Particle.GType.IMPORTANT_COSMETIC)
                .movesConstant(toCenterX - toCenterY * 0.4f, toCenterY + toCenterX * 0.4f)
                .color(GameRandom.globalRandom.getOneOf(COLORS))
                .height(10.0f)
                .sizeFades(10, 18)
                .givesLight(180.0f, 0.4f)
                .lifeTime(PARTICLE_LIFE_TIME);
    }
}
