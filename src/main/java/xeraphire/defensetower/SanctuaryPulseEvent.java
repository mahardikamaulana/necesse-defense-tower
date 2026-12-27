package xeraphire.defensetower;

import java.util.List;
import java.util.stream.Stream;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameRandom;
import necesse.entity.levelEvent.explosionEvent.splashEvent.HealSplashEvent;
import necesse.entity.levelEvent.mobAbilityLevelEvent.MobHealthChangeEvent;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.gfx.GameResources;

/** A wave that heals the players and settlers the tower chose. */
public class SanctuaryPulseEvent extends HealSplashEvent {
    private List<Mob> targets;
    private int permille;

    public SanctuaryPulseEvent() {
        this.isLiquid = false;
    }

    public SanctuaryPulseEvent(float x, float y, int range, List<Mob> targets, int permille) {
        super(x, y, range, new GameDamage(0.0f), 0.0f, null);
        this.isLiquid = false;
        this.targets = targets;
        this.permille = permille;
    }

    @Override
    protected Stream<Mob> streamTargets() {
        return this.targets.stream();
    }

    @Override
    protected boolean canHitMob(Mob target) {
        return DefenseTowerEntity.canHeal(target);
    }

    @Override
    protected void onMobWasHit(Mob target, float distance) {
        // Often less than one health, so the rest is a chance for one more.
        int heal = (int)(target.getMaxHealth() * this.permille / 1000.0f + GameRandom.globalRandom.nextFloat());
        if (heal > 0) {
            this.level.entityManager.events.add(new MobHealthChangeEvent(target, heal));
        }
    }

    @Override
    protected float getParticleRangeModifier() {
        return 1.0f;
    }

    @Override
    public float getParticleCount(float currentRange, float lastRange) {
        return super.getParticleCount(currentRange, lastRange) * 0.5f;
    }

    @Override
    protected void playExplosionEffects() {
        SoundManager.playSound(GameResources.splash, SoundEffect.effect(this.x, this.y).volume(0.1f).pitch(1.4f));
    }
}
