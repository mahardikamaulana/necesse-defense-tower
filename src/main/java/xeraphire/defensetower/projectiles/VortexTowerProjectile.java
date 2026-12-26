package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.entity.trails.Trail;
import xeraphire.defensetower.VortexEvent;

public class VortexTowerProjectile extends LobbedTowerProjectile {
    private static final Color COLOR = new Color(43, 166, 163);

    @Override
    public void init() {
        super.init();
        this.givesLight = true;
    }

    @Override
    public Color getParticleColor() {
        return COLOR;
    }

    @Override
    public Trail getTrail() {
        return new Trail(this, this.getLevel(), COLOR, 14.0f, 250, this.getHeight());
    }

    @Override
    public void refreshParticleLight() {
        this.getLevel().lightManager.refreshParticleLightFloat(this.x, this.y, 180.0f, this.lightSaturation);
    }

    @Override
    protected void land(float x, float y, int pullTiles) {
        this.getLevel().entityManager.events.add(new VortexEvent(x, y, pullTiles * 32, this.getDamage()));
    }
}
