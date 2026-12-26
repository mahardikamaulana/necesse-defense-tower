package xeraphire.defensetower;

import java.util.List;
import java.util.stream.Stream;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.entity.levelEvent.explosionEvent.splashEvent.HealSplashEvent;
import necesse.entity.levelEvent.mobAbilityLevelEvent.MobHealthChangeEvent;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.gfx.GameResources;

/** A wave that heals the players and settlers the tower chose. */
public class SanctuaryPulseEvent extends HealSplashEvent {
    private List<Mob> targets;
    private int percent;

    public SanctuaryPulseEvent() {
        this.isLiquid = false;
    }

    public SanctuaryPulseEvent(float x, float y, int range, List<Mob> targets, int percent) {
        super(x, y, range, new GameDamage(0.0f), 0.0f, null);
        this.isLiquid = false;
        this.targets = targets;
        this.percent = percent;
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
        int heal = Math.max(1, Math.round(target.getMaxHealth() * this.percent / 100.0f));
        this.level.entityManager.events.add(new MobHealthChangeEvent(target, heal));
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
