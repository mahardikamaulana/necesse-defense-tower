package xeraphire.defensetower.projectiles;

import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import necesse.engine.util.GameMath;
import necesse.engine.util.GameRandom;
import necesse.engine.util.IntersectionPoint;
import necesse.entity.particle.ParticleOption;
import necesse.level.maps.CollisionFilter;
import necesse.level.maps.Level;
import necesse.level.maps.LevelObjectHit;

/**
 * Moves like the game's CollisionMover with a FrictionMover, but looks for obstacles once every few pixels instead of every
 * frame. Sprays have thousands of particles, and most of them barely move.
 */
class SprayParticleMover implements ParticleOption.Mover {
    private static final float CHECK_DISTANCE = 8.0f;
    private static final float MAX_STOP_OFFSET = 10.0f;

    private final Level level;
    private final CollisionFilter collisionFilter;
    private float dx;
    private float dy;
    private float checkedX;
    private float checkedY;
    private boolean stopped;

    SprayParticleMover(Level level, CollisionFilter collisionFilter, float x, float y, float dx, float dy) {
        this.level = level;
        this.collisionFilter = collisionFilter;
        this.checkedX = x;
        this.checkedY = y;
        this.dx = dx;
        this.dy = dy;
    }

    @Override
    public void tick(Point2D.Float pos, float delta, int lifeTime, int timeAlive, float lifePercent) {
        if (this.stopped) {
            return;
        }
        float deltaSpeed = delta / 250.0f;
        this.dx -= this.dx * deltaSpeed;
        this.dy -= this.dy * deltaSpeed;
        pos.x += this.dx * deltaSpeed;
        pos.y += this.dy * deltaSpeed;

        float movedX = pos.x - this.checkedX;
        float movedY = pos.y - this.checkedY;
        if (movedX * movedX + movedY * movedY < CHECK_DISTANCE * CHECK_DISTANCE) {
            return;
        }
        Line2D.Float line = new Line2D.Float(this.checkedX, this.checkedY, pos.x, pos.y);
        ArrayList<LevelObjectHit> collisions = this.level.getCollisions(line, this.collisionFilter);
        IntersectionPoint<LevelObjectHit> collision = collisions.isEmpty() ? null : this.level.getCollisionPoint(collisions, line, false);
        if (collision != null) {
            float offset = GameRandom.globalRandom.getFloatBetween(-MAX_STOP_OFFSET, MAX_STOP_OFFSET);
            Point2D.Float direction = GameMath.normalize(movedX, movedY);
            pos.x = (float)collision.x + direction.x * offset;
            pos.y = (float)collision.y + direction.y * offset;
            this.stopped = true;
        }
        this.checkedX = pos.x;
        this.checkedY = pos.y;
    }
}
