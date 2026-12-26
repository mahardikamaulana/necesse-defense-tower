package xeraphire.defensetower;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import necesse.engine.localization.message.GameMessage;
import necesse.engine.localization.message.LocalMessage;
import necesse.engine.network.PacketReader;
import necesse.engine.network.PacketWriter;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.engine.util.GameUtils;
import necesse.entity.LightningEffectHandler;
import necesse.entity.levelEvent.LevelEvent;
import necesse.entity.mobs.Attacker;
import necesse.entity.mobs.DeathMessageTable;
import necesse.entity.mobs.GameDamage;
import necesse.entity.mobs.Mob;
import necesse.gfx.GameResources;

/** Lightning that jumps between hostile mobs. The game's own chain lightning needs a mob that shoots it. */
public class StormLightningEvent extends LevelEvent implements Attacker {
    public static final int JUMP_RANGE = 6 * 32;
    private static final int TIME_PER_JUMP = 60;
    private static final int TRAILS = 3;
    /** How far above its position on the ground the lightning leaves the tower. */
    private static final int START_HEIGHT = 58;

    private float x;
    private float y;
    /** On clients this can have null entries, for mobs they do not know. */
    private final List<Mob> targets = new ArrayList<>();
    private GameDamage damage;
    private int maxTargets;
    private LightningEffectHandler handler;
    private int targetsPassed;

    public StormLightningEvent() {
    }

    public StormLightningEvent(float x, float y, Mob firstTarget, GameDamage damage, int maxTargets) {
        this.x = x;
        this.y = y;
        this.damage = damage;
        this.maxTargets = maxTargets;
        this.findTargets(firstTarget);
    }

    private void findTargets(Mob target) {
        while (target != null) {
            this.targets.add(target);
            target = this.targets.size() < this.maxTargets ? this.findNextTarget(target) : null;
        }
    }

    private Mob findNextTarget(Mob from) {
        Mob closest = null;
        float closestDistance = JUMP_RANGE;
        for (Mob mob : (Iterable<Mob>)from.getLevel().entityManager.mobs.streamInRegionsInRange(from.x, from.y, JUMP_RANGE)::iterator) {
            float distance = mob.getDistance(from);
            if (distance <= closestDistance && DefenseTowerEntity.canTarget(mob) && !this.targets.contains(mob)) {
                closest = mob;
                closestDistance = distance;
            }
        }
        return closest;
    }

    @Override
    public void setupSpawnPacket(PacketWriter writer) {
        super.setupSpawnPacket(writer);
        writer.putNextFloat(this.x);
        writer.putNextFloat(this.y);
        writer.putNextByteUnsigned(this.targets.size());
        for (Mob target : this.targets) {
            writer.putNextInt(target.getUniqueID());
        }
    }

    @Override
    public void applySpawnPacket(PacketReader reader) {
        super.applySpawnPacket(reader);
        this.x = reader.getNextFloat();
        this.y = reader.getNextFloat();
        int count = reader.getNextByteUnsigned();
        for (int i = 0; i < count; ++i) {
            this.targets.add(GameUtils.getLevelMob(reader.getNextInt(), this.level));
        }
    }

    @Override
    public void init() {
        super.init();
        this.handler = new LightningEffectHandler(this.level, TRAILS);
        this.handler.addNextPoint(this.x, this.y - START_HEIGHT, 0, true, null);
        for (int i = 0; i < this.targets.size(); ++i) {
            int index = i;
            Mob target = this.targets.get(i);
            if (target != null) {
                this.handler.addNextPoint(() -> new java.awt.geom.Point2D.Float(target.x, target.y), TIME_PER_JUMP, true, () -> this.onReached(target, index));
            }
        }
    }

    private void onReached(Mob target, int index) {
        ++this.targetsPassed;
        if (this.isServer()) {
            if (!target.removed()) {
                // Every jump loses the same amount, a full chain ends with the smallest hit.
                float modifier = (float)(this.maxTargets - index) / this.maxTargets;
                target.isServerHit(this.damage.modDamage(modifier), 0.0f, 0.0f, 0.0f, this);
            }
        } else if (index == 0) {
            SoundManager.playSound(GameResources.zap2, SoundEffect.effect(target).volume(0.6f));
        }
    }

    @Override
    public void tickMovement(float delta) {
        super.tickMovement(delta);
        if (this.isOver()) {
            return;
        }
        this.handler.tickMovement(delta);
        if (this.targetsPassed >= this.targets.stream().filter(target -> target != null).count()) {
            this.over();
        }
    }

    @Override
    public void over() {
        super.over();
        if (this.handler != null) {
            this.handler.dispose();
        }
    }

    @Override
    public Point getSaveToRegionPos() {
        return new Point(
                this.level.regionManager.getRegionCoordByTile(getTileCoordinate(this.x)),
                this.level.regionManager.getRegionCoordByTile(getTileCoordinate(this.y))
        );
    }

    @Override
    public GameMessage getAttackerName() {
        return new LocalMessage("object", TowerType.STORM.getObjectStringID(1));
    }

    @Override
    public DeathMessageTable getDeathMessages() {
        return this.getDeathMessages("explosion", 3);
    }

    @Override
    public Mob getFirstAttackOwner() {
        return null;
    }
}
