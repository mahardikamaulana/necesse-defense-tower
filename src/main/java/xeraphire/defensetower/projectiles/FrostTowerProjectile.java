package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.engine.registries.BuffRegistry;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.buffs.ActiveBuff;
import necesse.entity.particle.ParticleOption;

public class FrostTowerProjectile extends SprayTowerProjectile {
    private static ParticleSprite sprite;

    @Override
    public void init() {
        super.init();
        this.height = 8.0f;
        if (this.isClient()) {
            if (sprite == null) {
                sprite = new ParticleSprite("bubbleParticle", 0, 0, 12);
            }
            this.spawnSprayParticles();
        }
    }

    @Override
    protected void styleParticle(ParticleOption particle, int lifeTime) {
        sprite.applyTo(particle.color(new Color(57, 180, 240))).lifeTime(750);
    }

    @Override
    protected ActiveBuff getHitBuff(Mob mob) {
        return new ActiveBuff(BuffRegistry.Debuffs.FROSTSLOW, mob, 5.0f, null);
    }
}
