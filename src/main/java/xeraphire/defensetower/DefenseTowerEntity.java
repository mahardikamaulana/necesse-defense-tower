package xeraphire.defensetower;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.localization.Localization;
import necesse.engine.registries.ProjectileRegistry;
import necesse.engine.util.GameUtils;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.buffs.BuffModifiers;
import necesse.entity.objectEntity.ObjectEntity;
import necesse.entity.projectile.Projectile;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.SharedTextureDrawOptions;
import necesse.gfx.drawables.SortedDrawable;
import necesse.gfx.gameTooltips.GameTooltipManager;
import necesse.gfx.gameTooltips.StringTooltips;
import necesse.gfx.gameTooltips.TooltipLocation;
import necesse.level.maps.Level;
import necesse.level.maps.hudManager.HudDrawElement;
import xeraphire.defensetower.objects.DefenseTowerObject;
import xeraphire.defensetower.projectiles.LobbedTowerProjectile;
import xeraphire.defensetower.projectiles.SprayTowerProjectile;

public class DefenseTowerEntity extends ObjectEntity {
    /** How often a tower without a target looks for one, in milliseconds. */
    private static final int IDLE_SEARCH_INTERVAL = 200;
    private static final int RANGE_HOVER_LINGER = 100;
    private static final float PROJECTILE_SPEED = 200.0f;
    private static final int PROJECTILE_START_OFFSET = 10;

    private final DefenseTowerObject tower;
    private final int searchDistance;
    private long nextActionTime;
    private long rangeHoverTime;
    private HudDrawElement rangeElement;

    public DefenseTowerEntity(Level level, DefenseTowerObject tower, int x, int y) {
        super(level, "defensetowerentity_" + tower.type.id + "_t" + tower.tier, x, y);
        this.tower = tower;
        this.searchDistance = tower.type.getAttackDistance(tower.tier) - 32;
    }

    @Override
    public void init() {
        super.init();
        if (this.isClient()) {
            this.rangeElement = new HudDrawElement() {
                @Override
                public void addDrawables(List<SortedDrawable> list, GameCamera camera, PlayerMob perspective) {
                    if (System.currentTimeMillis() - DefenseTowerEntity.this.rangeHoverTime > RANGE_HOVER_LINGER) {
                        return;
                    }
                    SharedTextureDrawOptions options = DefenseTowerEntity.this.tower.getRange().getDrawOptions(new Color(255, 255, 255, 120), new Color(255, 255, 255, 50), DefenseTowerEntity.this.tileX, DefenseTowerEntity.this.tileY, camera);
                    list.add(new SortedDrawable() {
                        @Override
                        public int getPriority() {
                            return -1000000;
                        }

                        @Override
                        public void draw(TickManager tickManager) {
                            options.draw();
                        }
                    });
                }
            };
            this.getLevel().hudManager.addElement(this.rangeElement);
        }
    }

    @Override
    public void serverTick() {
        super.serverTick();
        long time = this.getWorldEntity().getTime();
        if (time < this.nextActionTime) {
            return;
        }
        boolean acted = this.tower.type == TowerType.SANCTUARY ? this.heal() : this.attack();
        this.nextActionTime = time + (acted ? this.tower.type.getCooldown(this.tower.tier) : IDLE_SEARCH_INTERVAL);
    }

    private boolean attack() {
        Mob target = this.tower.type == TowerType.VORTEX ? this.findMostCrowdedTarget() : this.findTarget();
        if (target == null) {
            return false;
        }
        if (this.tower.type == TowerType.STORM) {
            GameDamage damage = new GameDamage(this.tower.type.getDamage(this.tower.tier));
            this.getLevel().entityManager.events.add(new StormLightningEvent(this.getShootX(), this.getShootY(), target, damage, this.tower.type.getEffectAmount(this.tower.tier)));
        } else {
            this.shoot(target);
        }
        return true;
    }

    private Mob findTarget() {
        float x = this.getShootX();
        float y = this.getShootY();
        Mob closest = null;
        float closestDistance = this.searchDistance;
        for (Mob mob : (Iterable<Mob>)this.getLevel().entityManager.mobs.streamInRegionsInRange(x, y, this.searchDistance)::iterator) {
            float distance = mob.getDistance(x, y);
            if (distance <= closestDistance && canTarget(mob)) {
                closest = mob;
                closestDistance = distance;
            }
        }
        return closest;
    }

    /** The mob with the most others in reach of the vortex, or the closest one of those. */
    private Mob findMostCrowdedTarget() {
        float x = this.getShootX();
        float y = this.getShootY();
        List<Mob> mobs = new ArrayList<>();
        for (Mob mob : (Iterable<Mob>)this.getLevel().entityManager.mobs.streamInRegionsInRange(x, y, this.searchDistance)::iterator) {
            if (mob.getDistance(x, y) <= this.searchDistance && canTarget(mob)) {
                mobs.add(mob);
            }
        }
        int pullDistance = this.tower.type.getEffectAmount(this.tower.tier) * 32;
        Mob best = null;
        int bestCount = 0;
        float bestDistance = 0.0f;
        for (Mob mob : mobs) {
            int count = 0;
            for (Mob other : mobs) {
                if (mob.getDistance(other) <= pullDistance) {
                    ++count;
                }
            }
            float distance = mob.getDistance(x, y);
            if (count > bestCount || count == bestCount && distance < bestDistance) {
                best = mob;
                bestCount = count;
                bestDistance = distance;
            }
        }
        return best;
    }

    private boolean heal() {
        List<Mob> targets = new ArrayList<>();
        GameUtils.streamServerClients(this.getLevel()).map(client -> client.playerMob).filter(this::shouldHeal).forEach(targets::add);
        this.getLevel().entityManager.mobs.streamInRegionsInRange(this.getShootX(), this.getShootY(), this.searchDistance).filter(mob -> mob.isHuman && this.shouldHeal(mob)).forEach(targets::add);
        if (targets.isEmpty()) {
            return false;
        }
        this.getLevel().entityManager.events.add(new SanctuaryPulseEvent(this.getShootX(), this.getShootY(), this.searchDistance, targets, this.tower.type.getEffectAmount(this.tower.tier)));
        return true;
    }

    private boolean shouldHeal(Mob mob) {
        return this.reaches(mob) && canHeal(mob) && !this.isHealedByEnoughOthers(mob);
    }

    private boolean reaches(Mob mob) {
        return mob.getDistance(this.getShootX(), this.getShootY()) <= this.searchDistance;
    }

    public static boolean canHeal(Mob mob) {
        return !mob.isHostile && !mob.removed() && mob.getHealth() > 0 && mob.getHealth() < mob.getMaxHealth();
    }

    /** Of all Sanctuaries that reach a mob, only the best few heal it. */
    private boolean isHealedByEnoughOthers(Mob mob) {
        int maxRange = TowerType.SANCTUARY.getAttackDistance(TowerType.TIERS) / 32 + 2;
        // The position is in level pixels, whatever the name says.
        return this.getLevel().entityManager.objectEntities.streamInRegionsInTileRange(mob.getX(), mob.getY(), maxRange)
                .filter(entity -> entity != this && entity instanceof DefenseTowerEntity && !entity.removed())
                .map(entity -> (DefenseTowerEntity)entity)
                .filter(other -> other.tower.type == TowerType.SANCTUARY && other.goesBefore(this) && other.reaches(mob))
                .limit(TowerType.MAX_SANCTUARIES)
                .count() == TowerType.MAX_SANCTUARIES;
    }

    private boolean goesBefore(DefenseTowerEntity other) {
        if (this.tower.tier != other.tower.tier) {
            return this.tower.tier > other.tower.tier;
        }
        return this.tileX != other.tileX ? this.tileX < other.tileX : this.tileY < other.tileY;
    }

    static boolean canTarget(Mob mob) {
        return mob.isHostile && !mob.removed() && mob.isVisible() && mob.canTakeDamage() && !mob.buffManager.getModifier(BuffModifiers.UNTARGETABLE);
    }

    private void shoot(Mob target) {
        TowerType type = this.tower.type;
        float x = this.getShootX();
        float y = this.getShootY();
        int distance = type.getAttackDistance(this.tower.tier) + 96;
        GameDamage damage = new GameDamage(type.getDamage(this.tower.tier));
        Projectile projectile = ProjectileRegistry.getProjectile(type.projectileStringID, this.getLevel(), x, y, target.x, target.y, PROJECTILE_SPEED, distance, damage, type.knockback, null);
        if (projectile instanceof SprayTowerProjectile) {
            // Sprays slow down on the way, so the lead depends on how far away the target is.
            projectile.speed = SprayTowerProjectile.getAverageSpeed(target.getDistance(x, y), distance);
            // Higher tiers shoot faster, so they need fewer particles per shot. In total they still have more.
            ((SprayTowerProjectile)projectile).setParticleCount(distance / 8 * (type.getCooldown(this.tower.tier) + 100) / 400);
        }
        // The magic laser hits instantly, leading the target would make it miss.
        if (type != TowerType.MAGIC) {
            projectile.setTargetPrediction(target, -PROJECTILE_START_OFFSET);
        }
        if (projectile instanceof LobbedTowerProjectile) {
            float landDistance = (float)Point2D.distance(x, y, projectile.targetX, projectile.targetY);
            ((LobbedTowerProjectile)projectile).landAfter(Math.min(landDistance, distance), type.getEffectAmount(this.tower.tier));
        }
        projectile.moveDist(PROJECTILE_START_OFFSET);
        this.getLevel().entityManager.projectiles.add(projectile);
    }

    private float getShootX() {
        return this.tileX * 32 + 32;
    }

    private float getShootY() {
        return this.tileY * 32 - 16;
    }

    @Override
    public void onMouseHover(PlayerMob perspective, boolean debug) {
        super.onMouseHover(perspective, debug);
        StringTooltips tooltips = new StringTooltips(this.tower.getDisplayName());
        if (DefenseTowerObject.isShowingDetails()) {
            this.rangeHoverTime = System.currentTimeMillis();
            this.tower.getStatLines().forEach(tooltips::add);
        } else {
            tooltips.add(Localization.translate("defensetower", "pressshift"));
        }
        GameTooltipManager.addTooltip(tooltips, TooltipLocation.INTERACT_FOCUS);
    }

    @Override
    public void dispose() {
        super.dispose();
        if (this.rangeElement != null) {
            this.rangeElement.remove();
        }
    }
}
