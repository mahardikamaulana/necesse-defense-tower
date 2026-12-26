package xeraphire.defensetower.projectiles;

import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.projectile.Projectile;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.EntityDrawable;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.level.maps.CollisionFilter;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;
import xeraphire.defensetower.objects.DefenseTowerBaseObject;

/** A shot from the top of a tower that flies over walls and only hits hostile mobs. */
public abstract class TowerProjectile extends Projectile {
    private CollisionFilter levelCollisionFilter;

    @Override
    public void init() {
        super.init();
        this.height = 64.0f;
        this.heightBasedOnDistance = true;
        this.setWidth(8.0f);
    }

    /** The point on the texture that sits on the projectile's position and that it rotates around. */
    protected int getTextureCenterY() {
        return 0;
    }

    @Override
    public void addDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, OrderableDrawables overlayList, Level level, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        if (this.removed()) {
            return;
        }
        GameLight light = level.getLightLevel(this);
        int centerY = this.getTextureCenterY();
        int drawX = camera.getDrawX(this.x) - this.texture.getWidth() / 2;
        int drawY = camera.getDrawY(this.y) - centerY;
        TextureDrawOptionsEnd options = this.texture.initDraw().light(light).rotate(this.getAngle(), this.texture.getWidth() / 2, centerY).pos(drawX, drawY - (int)this.getHeight());
        list.add(new EntityDrawable(this) {
            @Override
            public void draw(TickManager tickManager) {
                options.draw();
            }
        });
        this.addShadowDrawables(tileList, drawX, drawY, light, this.getAngle(), centerY);
    }

    @Override
    public boolean canHit(Mob mob) {
        return mob.isHostile && mob.canTakeDamage();
    }

    /** The game's own direction depends on where in the world the hit is, and can pull mobs towards the tower. */
    @Override
    public void applyDamage(Mob mob, float x, float y) {
        this.applyDamage(mob, x, y, this.dx, this.dy);
    }

    @Override
    protected CollisionFilter getLevelCollisionFilter() {
        // Asked for every few pixels. It only depends on the owner, and towers shoot without one.
        if (this.levelCollisionFilter == null) {
            this.levelCollisionFilter = DefenseTowerBaseObject.addShootOverFilter(super.getLevelCollisionFilter());
        }
        return this.levelCollisionFilter;
    }
}
