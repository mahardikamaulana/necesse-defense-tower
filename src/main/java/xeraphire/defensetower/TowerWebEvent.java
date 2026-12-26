package xeraphire.defensetower;

import java.util.HashSet;
import java.util.Set;
import necesse.engine.util.GameRandom;
import necesse.entity.levelEvent.mobAbilityLevelEvent.SmallGroundWebEvent;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;

/** A web on the ground that slows hostile mobs and hurts each of them once. */
public class TowerWebEvent extends SmallGroundWebEvent {
    private final Set<Integer> hurtMobs = new HashSet<>();
    private GameDamage damage;

    public TowerWebEvent() {
        this.allowNullOwner = true;
    }

    public TowerWebEvent(int x, int y, GameDamage damage) {
        super(null, x, y, GameRandom.globalRandom);
        this.allowNullOwner = true;
        this.damage = damage;
    }

    @Override
    public boolean canHit(Mob mob) {
        return mob.isHostile && mob.canTakeDamage() && this.hitCooldowns.canHit(mob);
    }

    @Override
    public void serverHit(Mob target, boolean clientSubmitted) {
        super.serverHit(target, clientSubmitted);
        if (this.hurtMobs.add(target.getUniqueID())) {
            target.isServerHit(this.damage, 0.0f, 0.0f, 0.0f, this);
        }
    }
}
