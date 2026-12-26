package xeraphire.defensetower.objects;

import java.awt.Rectangle;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.objectEntity.ObjectEntity;
import necesse.gfx.camera.GameCamera;
import necesse.level.maps.Level;
import necesse.level.maps.multiTile.MultiTile;
import necesse.level.maps.multiTile.StaticMultiTile;

/** The right half, everything is drawn and handled by the left half. */
public class DefenseTowerRightObject extends DefenseTowerBaseObject {
    int leftID;

    @Override
    protected Rectangle getCollision(Level level, int x, int y, int rotation) {
        return new Rectangle(x * 32, y * 32, 29, 32);
    }

    @Override
    protected int getOtherHalfX(int x) {
        return x - 1;
    }

    @Override
    public MultiTile getMultiTile(int rotation) {
        return new StaticMultiTile(1, 0, 2, 1, 0, false, this.leftID, this.getID());
    }

    @Override
    public void onMouseHover(Level level, int x, int y, GameCamera camera, PlayerMob perspective, boolean debug) {
        ObjectEntity entity = level.entityManager.getObjectEntity(x - 1, y);
        if (entity != null) {
            entity.onMouseHover(perspective, debug);
        }
    }
}
