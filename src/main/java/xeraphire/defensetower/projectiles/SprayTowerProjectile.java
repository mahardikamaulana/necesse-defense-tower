package xeraphire.defensetower.projectiles;

import java.awt.Color;
import java.awt.geom.Point2D;
import java.util.List;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.util.GameMath;
import necesse.engine.util.GameRandom;
import necesse.entity.ParticleTypeSwitcher;
import necesse.entity.mobs.Mob;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.mobs.buffs.ActiveBuff;
import necesse.entity.particle.Particle;
import necesse.entity.particle.ParticleOption;
import necesse.entity.trails.Trail;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.level.maps.CollisionFilter;
import necesse.level.maps.Level;
import necesse.level.maps.LevelObjectHit;

/** An invisible projectile inside a cloud of particles, like the sprinkler and sparkler staffs. */
public abstract class SprayTowerProjectile extends TowerProjectile {
    private static final float END_SPEED = 5.0f;

    private int particleCount;
    private boolean hitMob;

    public void setParticleCount(int particleCount) {
        this.particleCount = particleCount;
    }

    @Override
    public void setupSpawnPacket(PacketWriter writer) {
        super.setupSpawnPacket(writer);
        writer.putNextShortUnsigned(this.particleCount);
    }

    @Override
    public void applySpawnPacket(PacketReader reader) {
        super.applySpawnPacket(reader);
        this.particleCount = reader.getNextShortUnsigned();
    }

    @Override
    public void init() {
        super.init();
        this.setWidth(25.0f);
        this.canBounce = false;
    }

    private static float getStartSpeed(int range) {
        return range * 1.1f;
    }

    /** The constant speed that takes as long to travel the distance as a spray that slows down over its range. */
    public static float getAverageSpeed(float distance, int range) {
        float startSpeed = getStartSpeed(range);
        float traveled = GameMath.limit(distance, 1.0f, range);
        float slowdown = (startSpeed - END_SPEED) / range;
        return traveled * slowdown / (float)Math.log(startSpeed / (startSpeed - slowdown * traveled));
    }

    @Override
    public void onMoveTick(Point2D.Float startPos, double movedDist) {
        super.onMoveTick(startPos, movedDist);
        this.speed = GameMath.lerp(this.traveledDistance / this.distance, getStartSpeed(this.distance), END_SPEED);
    }

    protected abstract void styleParticle(ParticleOption particle, int lifeTime);

    protected abstract ActiveBuff getHitBuff(Mob mob);

    protected void spawnSprayParticles() {
        ParticleTypeSwitcher types = new ParticleTypeSwitcher(Particle.GType.CRITICAL, Particle.GType.IMPORTANT_COSMETIC, Particle.GType.COSMETIC);
        GameRandom random = GameRandom.globalRandom;
        // The same filter as the projectile, otherwise the particles stop at walls that the spray flies over.
        CollisionFilter collisionFilter = this.getLevelCollisionFilter();
        for (int i = 0; i < this.particleCount; ++i) {
            float posX = this.x + random.floatGaussian() * 4.0f;
            float posY = this.y + random.floatGaussian() * 4.0f;
            ParticleOption particle = this.getLevel().entityManager.addParticle(posX, posY, types.next());
            if (particle.isRemoved()) {
                // Too far from the screen, or fewer particles in the settings.
                continue;
            }
            float height = this.getHeight();
            float endHeight = random.getFloatBetween(-10.0f, -5.0f);
            float strength = random.getFloatBetween(0.2f, 1.0f);
            float power = strength * (this.distance - this.traveledDistance + 50.0f);
            int extraLife = (int)(250.0f * strength);
            int fadeOutTime = random.getIntBetween(500, 1000);
            int lifeTime = random.getIntBetween(250 + extraLife, 750 + extraLife) + fadeOutTime;
            ParticleOption.HeightMover heightMover = new ParticleOption.HeightMover(random.getFloatBetween(height - 2.0f, height + 4.0f), random.getFloatBetween(0.0f, 60.0f), random.getFloatBetween(8.0f, 20.0f), 2.0f, endHeight, 0.0f);
            SprayParticleMover mover = new SprayParticleMover(this.getLevel(), collisionFilter, posX, posY, this.dx * power, this.dy * power);
            particle.fadesAlphaTime(0, fadeOutTime).sizeFadesInAndOut(15, 20, 100, 0).height(heightMover).rotates().moves((pos, delta, life, timeAlive, lifePercent) -> {
                if (heightMover.currentHeight > endHeight && !(this.removed() && this.hitMob)) {
                    mover.tick(pos, delta, life, timeAlive, lifePercent);
                }
            });
            this.styleParticle(particle, lifeTime);
        }
    }

    @Override
    public void doHitLogic(Mob mob, LevelObjectHit object, float x, float y) {
        super.doHitLogic(mob, object, x, y);
        this.hitMob = mob != null;
        if (this.isServer() && mob != null) {
            mob.addBuff(this.getHitBuff(mob), true);
        }
    }

    @Override
    public Trail getTrail() {
        return null;
    }

    @Override
    protected Color getWallHitColor() {
        return null;
    }

    @Override
    public void addDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, OrderableDrawables topList, OrderableDrawables overlayList, Level level, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
    }
}
