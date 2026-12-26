package xeraphire.defensetower.objects;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import necesse.engine.GameTileRange;
import necesse.engine.gameLoop.tickManager.TickManager;
import necesse.engine.input.Control;
import necesse.engine.localization.Localization;
import necesse.engine.registries.ObjectRegistry;
import necesse.entity.mobs.PlayerMob;
import necesse.entity.objectEntity.ObjectEntity;
import necesse.gfx.camera.GameCamera;
import necesse.gfx.drawOptions.texture.TextureDrawOptionsEnd;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.level.gameObject.ObjectDamagedTextureArray;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;
import necesse.level.maps.multiTile.MultiTile;
import necesse.level.maps.multiTile.StaticMultiTile;
import xeraphire.defensetower.DefenseTowerEntity;
import xeraphire.defensetower.TowerType;

/** The left half of a tower, which holds the tower's entity. */
public class DefenseTowerObject extends DefenseTowerBaseObject {
    public final TowerType type;
    public final int tier;
    private int rightID;
    private ObjectDamagedTextureArray texture;
    private GameTileRange range;

    protected DefenseTowerObject(TowerType type, int tier) {
        this.type = type;
        this.tier = tier;
    }

    public static void register(TowerType type, int tier) {
        DefenseTowerObject left = new DefenseTowerObject(type, tier);
        DefenseTowerRightObject right = new DefenseTowerRightObject();
        right.leftID = ObjectRegistry.registerObject(type.getObjectStringID(tier), left, 100.0f, true);
        left.rightID = ObjectRegistry.registerObject(type.getRightObjectStringID(tier), right, 0.0f, false);
    }

    @Override
    protected Rectangle getCollision(Level level, int x, int y, int rotation) {
        return new Rectangle(x * 32 + 6, y * 32, 22, 32);
    }

    @Override
    protected int getOtherHalfX(int x) {
        return x + 1;
    }

    @Override
    public MultiTile getMultiTile(int rotation) {
        return new StaticMultiTile(0, 0, 2, 1, 0, true, this.getID(), this.rightID);
    }

    @Override
    public ObjectEntity getNewObjectEntity(Level level, int x, int y) {
        return new DefenseTowerEntity(level, this, x, y);
    }

    @Override
    public void loadTextures() {
        super.loadTextures();
        this.texture = ObjectDamagedTextureArray.loadAndApplyOverlay(this, "objects/defensetower_" + this.type.id);
    }

    @Override
    public GameTexture generateItemTexture() {
        return GameTexture.fromFile("items/defensetower_" + this.type.id);
    }

    @Override
    public void addDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, Level level, int tileX, int tileY, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        GameLight light = level.getLightLevel(tileX, tileY);
        int drawX = camera.getTileDrawX(tileX);
        int drawY = camera.getTileDrawY(tileY);
        GameTexture texture = this.texture.getDamagedTexture(this, level, tileX, tileY);
        TextureDrawOptionsEnd options = texture.initDraw().sprite(this.isLit(level, tileX, tileY) ? 1 : 0, 0, 64, texture.getHeight()).light(light).pos(drawX, drawY - texture.getHeight() + 32);
        list.add(new LevelSortedDrawable(this, tileX, tileY) {
            @Override
            public int getSortY() {
                return 16;
            }

            @Override
            public void draw(TickManager tickManager) {
                options.draw();
            }
        });
    }

    @Override
    public void drawPreview(Level level, int tileX, int tileY, int rotation, float alpha, PlayerMob player, GameCamera camera) {
        GameTexture texture = this.texture.getDamagedTexture(0.0f);
        texture.initDraw().sprite(0, 0, 64, texture.getHeight()).alpha(alpha).draw(camera.getTileDrawX(tileX), camera.getTileDrawY(tileY) - texture.getHeight() + 32);
    }

    @Override
    public ListGameTooltips getItemTooltips(InventoryItem item, PlayerMob perspective) {
        ListGameTooltips tooltips = super.getItemTooltips(item, perspective);
        tooltips.add(Localization.translate("itemtooltip", "defensetowertip"));
        if (isShowingDetails()) {
            this.getStatLines().forEach(tooltips::add);
        } else {
            tooltips.add(Localization.translate("defensetower", "pressshift"));
        }
        return tooltips;
    }

    public static boolean isShowingDetails() {
        return Control.INV_QUICK_MOVE.isDown();
    }

    public List<String> getStatLines() {
        List<String> lines = new ArrayList<>();
        if (this.type == TowerType.SANCTUARY) {
            lines.add(Localization.translate("defensetower", "healstats", "percent", this.type.getEffectAmount(this.tier), "seconds", this.type.getCooldown(this.tier) / 1000));
            lines.add(Localization.translate("defensetower", "healrange", "range", this.getRangeTiles()));
            lines.add(Localization.translate("defensetower", "healnostack"));
            return lines;
        }
        lines.add(Localization.translate("defensetower", "attackstats", "damage", (int)this.type.getDamage(this.tier)));
        lines.add(Localization.translate("defensetower", "attacktype", "type", Localization.translate("defensetower", "type_" + this.type.id)));
        if (this.type.hasEffectAmount()) {
            lines.add(Localization.translate("defensetower", "effect_" + this.type.id, "amount", this.type.getEffectAmount(this.tier)));
        }
        lines.add(Localization.translate("defensetower", "attackspeed", "speed", String.format("%.2f", 1000.0f / this.type.getCooldown(this.tier))));
        lines.add(Localization.translate("defensetower", "rangestats", "range", this.getRangeTiles()));
        return lines;
    }

    private int getRangeTiles() {
        return this.type.getAttackDistance(this.tier) / 32 - 2;
    }

    /** The tiles shown while hovering, only needed on clients. */
    public GameTileRange getRange() {
        if (this.range == null) {
            this.range = new GameTileRange(this.getRangeTiles(), this.getMultiTile(0).getTileRectangle(0, 0));
        }
        return this.range;
    }
}
