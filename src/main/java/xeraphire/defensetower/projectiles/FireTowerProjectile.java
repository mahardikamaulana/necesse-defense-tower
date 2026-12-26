package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.engine.util.GameRandom;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.buffs.ActiveBuff;
import necesse.entity.particle.ParticleOption;

public class FireTowerProjectile extends SprayTowerProjectile {
    private static ParticleSprite[] sprites;

    @Override
    public void init() {
        super.init();
        if (this.isClient()) {
            if (sprites == null) {
                ParticleSprite[] sparks = new ParticleSprite[4];
                for (int i = 0; i < sparks.length; ++i) {
                    sparks[i] = new ParticleSprite("magicSparkParticles", i, 0, 22);
                }
                sprites = sparks;
            }
            this.spawnSprayParticles();
        }
    }

    @Override
    protected void styleParticle(ParticleOption particle, int lifeTime) {
        GameRandom.globalRandom.getOneOf(sprites).applyTo(particle.color(new Color(255, 130, 28))).givesLight(40.0f, 0.7f).lifeTime(lifeTime);
    }

    @Override
    protected ActiveBuff getHitBuff(Mob mob) {
        return new ActiveBuff("onfire", mob, 5.0f, null);
    }
}
