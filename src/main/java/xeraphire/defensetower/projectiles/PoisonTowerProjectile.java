package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.engine.registries.BuffRegistry;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.buffs.ActiveBuff;
import necesse.entity.particle.ParticleOption;
import necesse.entity.trails.Trail;
import necesse.level.maps.LevelObjectHit;

public class PoisonTowerProjectile extends TowerProjectile {
    @Override
    public void init() {
        super.init();
        this.givesLight = true;
    }

    @Override
    public Color getParticleColor() {
        return new Color(115, 146, 42);
    }

    @Override
    protected void modifySpinningParticle(ParticleOption particle) {
        particle.givesLight(75.0f, 0.5f).lifeTime(1000);
    }

    @Override
    public Trail getTrail() {
        return new Trail(this, this.getLevel(), new Color(71, 90, 26), 12.0f, 250, this.getHeight());
    }

    @Override
    public void doHitLogic(Mob mob, LevelObjectHit object, float x, float y) {
        super.doHitLogic(mob, object, x, y);
        if (this.isServer() && mob != null) {
            mob.addBuff(new ActiveBuff(BuffRegistry.Debuffs.SPIDER_VENOM, mob, 10.0f, null), true);
        }
    }
}
