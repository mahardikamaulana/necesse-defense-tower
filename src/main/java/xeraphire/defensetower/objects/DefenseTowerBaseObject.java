package xeraphire.defensetower.objects;

import java.awt.Color;
import java.awt.Rectangle;
import java.util.List;
import necesse.engine.localization.Localization;
import necesse.engine.sound.SoundEffect;
import necesse.engine.sound.SoundManager;
import necesse.entity.mobs.PlayerMob;
import necesse.gfx.GameResources;
import necesse.gfx.gameFont.FontOptions;
import necesse.inventory.item.toolItem.ToolType;
import necesse.level.gameObject.DoorObject;
import necesse.level.gameObject.FenceObject;
import necesse.level.gameObject.GameObject;
import necesse.level.gameObject.ObjectHoverHitbox;
import necesse.level.gameObject.WallObject;
import necesse.level.maps.CollisionFilter;
import necesse.level.maps.Level;
import necesse.level.maps.hudManager.floatText.UniqueFloatText;

/** What both halves of a tower have in common. */
public abstract class DefenseTowerBaseObject extends GameObject {
    protected DefenseTowerBaseObject() {
        super(new Rectangle(32, 32));
        this.mapColor = new Color(107, 107, 107);
        this.displayMapTooltip = true;
        this.toolType = ToolType.PICKAXE;
        this.objectHealth = 100;
        this.isLightTransparent = true;
        this.hoverHitbox = new Rectangle(0, -32, 32, 64);
        this.lightLevel = 200;
        this.lightSat = 0.2f;
        this.lightHue = 60.0f;
        this.roomProperties.add("light");
    }

    /** Towers shoot over walls, fences, doors and other towers. */
    public static CollisionFilter addShootOverFilter(CollisionFilter filter) {
        return filter.addFilter(tp -> {
            GameObject object = tp.object().object;
            return !(object instanceof DefenseTowerBaseObject) && !(object instanceof WallObject) && !(object instanceof FenceObject) && !(object instanceof DoorObject);
        });
    }

    @Override
    public String canPlace(Level level, int layerID, int x, int y, int rotation, boolean byPlayer, boolean ignoreOtherLayers) {
        return level.isIncursionLevel ? "cantplaceinincursions" : super.canPlace(level, layerID, x, y, rotation, byPlayer, ignoreOtherLayers);
    }

    @Override
    public void attemptPlace(Level level, int x, int y, PlayerMob player, String error) {
        if (level.isClient() && error.equals("cantplaceinincursions")) {
            UniqueFloatText text = new UniqueFloatText(player.getX(), player.getY() - 20, Localization.translate("incursion", "cantplaceinincursions"), new FontOptions(16).outline().color(new Color(200, 100, 100))) {
                @Override
                public int getAnchorX() {
                    return player.getX();
                }

                @Override
                public int getAnchorY() {
                    return player.getY() - 20;
                }
            };
            text.riseTime = 500;
            text.fadeOutTime = 500;
            text.expandTime = 50;
            level.hudManager.addElement(text);
            SoundManager.playSound(GameResources.tick, SoundEffect.ui());
        }
    }

    @Override
    public boolean canInteract(Level level, int x, int y, PlayerMob player) {
        return false;
    }

    @Override
    public List<ObjectHoverHitbox> getHoverHitboxes(Level level, int layerID, int tileX, int tileY) {
        List<ObjectHoverHitbox> list = super.getHoverHitboxes(level, layerID, tileX, tileY);
        list.add(new ObjectHoverHitbox(layerID, tileX, tileY, 0, -32, 32, 32));
        return list;
    }

    @Override
    public int getLightLevel(Level level, int layerID, int tileX, int tileY) {
        return this.isLit(level, tileX, tileY) ? this.lightLevel : 0;
    }

    @Override
    public void onWireUpdate(Level level, int layerID, int tileX, int tileY, int wireID, boolean active) {
        Rectangle rect = this.getMultiTile(0).getTileRectangle(tileX, tileY);
        level.lightManager.updateStaticLight(rect.x, rect.y, rect.x + rect.width - 1, rect.y + rect.height - 1, true);
    }

    /** The lighthouse is on while either half has an active wire. */
    protected boolean isLit(Level level, int x, int y) {
        return level.wireManager.isWireActiveAny(x, y) || level.wireManager.isWireActiveAny(this.getOtherHalfX(x), y);
    }

    protected abstract int getOtherHalfX(int x);
}
