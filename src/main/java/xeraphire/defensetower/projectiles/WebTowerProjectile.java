package xeraphire.defensetower.projectiles;

import java.awt.Color;
import necesse.engine.util.GameRandom;
import necesse.entity.trails.Trail;
import xeraphire.defensetower.TowerWebEvent;

public class WebTowerProjectile extends LobbedTowerProjectile {
    private static final Color COLOR = new Color(220, 215, 210);
    /** Close enough together that a mob in the middle touches all of them. */
    private static final float WEB_SPREAD = 20.0f;

    @Override
    public Color getParticleColor() {
        return COLOR;
    }

    @Override
    public Trail getTrail() {
        return new Trail(this, this.getLevel(), COLOR, 8.0f, 250, this.getHeight());
    }

    @Override
    protected void land(float x, float y, int webs) {
        double angle = GameRandom.globalRandom.nextFloat() * Math.PI * 2.0;
        float spread = webs == 1 ? 0.0f : WEB_SPREAD;
        for (int i = 0; i < webs; ++i) {
            int webX = Math.round(x + (float)Math.cos(angle) * spread);
            int webY = Math.round(y + (float)Math.sin(angle) * spread);
            this.getLevel().entityManager.events.add(new TowerWebEvent(webX, webY, this.getDamage()));
            angle += Math.PI * 2.0 / webs;
        }
    }
}
