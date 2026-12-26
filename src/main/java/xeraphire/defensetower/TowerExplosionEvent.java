package xeraphire.defensetower;

import java.util.stream.Stream;
import necesse.entity.levelEvent.explosionEvent.CannonBallExplosionEvent;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;

/** A cannonball explosion that only hurts hostile mobs. */
public class TowerExplosionEvent extends CannonBallExplosionEvent {
    public TowerExplosionEvent() {
    }

    public TowerExplosionEvent(float x, float y, GameDamage damage, Mob owner) {
        super(x, y, damage, owner);
    }

    @Override
    protected Stream<Mob> streamTargets() {
        return super.streamTargets().filter(target -> target.isHostile);
    }
}
