package xeraphire.defensetower.projectiles;

import java.awt.Color;
import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.registries.BuffRegistry;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.buffs.ActiveBuff;
import necesse.entity.trails.Trail;
import necesse.gfx.GameResources;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameSprite;
import necesse.level.maps.Level;
import necesse.level.maps.LevelObjectHit;

public class BulletTowerProjectile extends TowerProjectile {
    private static final Color COLOR = new Color(150, 50, 0);

    @Override
    public void init() {
        super.init();
        this.givesLight = true;
        this.trailOffset = 0.0f;
    }

    @Override
    public Trail getTrail() {
        Trail trail = new Trail(this, this.getLevel(), COLOR, 22.0f, 100, this.getHeight());
        trail.sprite = new GameSprite(GameResources.chains, 7, 0, 32);
        return trail;
    }

    @Override
    public void doHitLogic(Mob mob, LevelObjectHit object, float x, float y) {
        super.doHitLogic(mob, object, x, y);
        if (this.isServer() && mob != null) {
            mob.addBuff(new ActiveBuff(BuffRegistry.Debuffs.BLEED, mob, 3.0f, null), true);
        }
    }

    @Override
    protected Color getWallHitColor() {
        return COLOR;
    }

    @Override
    public void refreshParticleLight() {
        this.getLevel().lightManager.refreshParticleLightFloat(this.x, this.y, 0.0f, this.lightSaturation);
    }

    @Override
    protected void playHitSound(float x, float y) {
        SoundManager.playSound(GameResources.gunhit, SoundEffect.effect(x, y));
    }

    /** Only the trail is visible. */
    @Override
    public void addDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, OrderableDrawables overlayList, Level level, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
    }
}
