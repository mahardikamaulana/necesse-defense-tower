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
import necesse.gfx.drawOptions.texture.SharedTextureDrawOptions;
import necesse.gfx.drawables.LevelSortedDrawable;
import necesse.gfx.drawables.OrderableDrawables;
import necesse.gfx.gameTexture.GameSprite;
import necesse.gfx.gameTexture.GameTexture;
import necesse.gfx.gameTooltips.ListGameTooltips;
import necesse.inventory.InventoryItem;
import necesse.inventory.item.Item;
import necesse.inventory.item.placeableItem.objectItem.ObjectItem;
import necesse.level.maps.Level;
import necesse.level.maps.light.GameLight;
import necesse.level.maps.multiTile.MultiTile;
import necesse.level.maps.multiTile.StaticMultiTile;
import xeraphire.defensetower.DefenseTowerEntity;
import xeraphire.defensetower.TowerType;

/** The left half of a tower, which holds the tower's entity. */
public class DefenseTowerObject extends DefenseTowerBaseObject {
    /** All towers share one sheet: 5 x 2 towers, then a row with the lit lanterns and the marks of the three tiers. */
    private static final int SPRITE_WIDTH = 64;
    private static final int SPRITE_HEIGHT = 128;
    private static final int SHEET_COLUMNS = 5;
    private static final int BASE_HEIGHT = 32;
    private static final int BASE_ROW = 8;
    /**
     * Below that are the looping effects: a row of frames for each tower of tier 2, then of tier 3.
     * They are stored at half size and reach 8 pixels left and right of the tower and 16 above it.
     */
    private static final int EFFECTS_Y = 288;
    private static final int EFFECT_SIZE = 40;
    private static final int EFFECT_FRAMES = 8;
    private static final int EFFECT_FRAME_TIME = 110;
    /** Effects glow in the dark, brighter for tier 3. Only the bullet tower's do not, they are mostly metal. */
    private static final float[] EFFECT_MIN_LIGHT = {0.0f, 60.0f, 110.0f};

    public final TowerType type;
    public final int tier;
    private int rightID;
    private GameTexture texture;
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
        this.texture = GameTexture.fromFile("objects/defensetowers");
    }

    @Override
    public GameTexture generateItemTexture() {
        return GameTexture.fromFile("items/defensetowers");
    }

    @Override
    public Item generateNewObjectItem() {
        return new ObjectItem(this) {
            @Override
            public GameSprite getItemSprite(InventoryItem item, PlayerMob perspective) {
                return new GameSprite(this.itemTexture, DefenseTowerObject.this.type.ordinal(), DefenseTowerObject.this.tier - 1, 32);
            }
        };
    }

    @Override
    public void addDrawables(List<LevelSortedDrawable> list, OrderableDrawables tileList, Level level, int tileX, int tileY, TickManager tickManager, GameCamera camera, PlayerMob perspective) {
        GameLight light = level.getLightLevel(tileX, tileY);
        int drawX = camera.getTileDrawX(tileX);
        int drawY = camera.getTileDrawY(tileY);
        SharedTextureDrawOptions options = new SharedTextureDrawOptions(this.texture).addObjectDamageOverlay(this, level, tileX, tileY);
        this.addSprites(options, this.isLit(level, tileX, tileY), drawX, drawY);
        options.forEachDraw(sprite -> sprite.light(light));
        SharedTextureDrawOptions effect = this.tier == 1 ? null : this.getEffect(level, tileX, tileY, light, drawX, drawY);
        list.add(new LevelSortedDrawable(this, tileX, tileY) {
            @Override
            public int getSortY() {
                return 16;
            }

            @Override
            public void draw(TickManager tickManager) {
                options.draw();
                if (effect != null) {
                    effect.draw();
                }
            }
        });
    }

    @Override
    public void drawPreview(Level level, int tileX, int tileY, int rotation, float alpha, PlayerMob player, GameCamera camera) {
        SharedTextureDrawOptions options = new SharedTextureDrawOptions(this.texture);
        this.addSprites(options, false, camera.getTileDrawX(tileX), camera.getTileDrawY(tileY));
        options.forEachDraw(sprite -> sprite.alpha(alpha)).draw();
    }

    /** One more sprite from the same sheet. It is separate from the tower because damage cracks should not cover it. */
    private SharedTextureDrawOptions getEffect(Level level, int tileX, int tileY, GameLight light, int drawX, int drawY) {
        // Neighbours start at different frames.
        int frame = (int)Math.floorMod(level.getWorldEntity().getTime() / EFFECT_FRAME_TIME + tileX * 3L + tileY * 5L, (long)EFFECT_FRAMES);
        int x = frame * EFFECT_SIZE;
        int y = EFFECTS_Y + ((this.tier - 2) * TowerType.COUNT + this.type.ordinal()) * EFFECT_SIZE;
        SharedTextureDrawOptions options = new SharedTextureDrawOptions(this.texture);
        options.addSection(x, x + EFFECT_SIZE, y, y + EFFECT_SIZE)
                .size(EFFECT_SIZE * 2, EFFECT_SIZE * 2)
                .light(this.type == TowerType.BULLET ? light : light.minLevelCopy(EFFECT_MIN_LIGHT[this.tier - 1]))
                .pos(drawX - 8, drawY - SPRITE_HEIGHT + BASE_HEIGHT - 16);
        return options;
    }

    private void addSprites(SharedTextureDrawOptions options, boolean lit, int drawX, int drawY) {
        int index = this.type.ordinal();
        options.addSprite(index % SHEET_COLUMNS, index / SHEET_COLUMNS, SPRITE_WIDTH, SPRITE_HEIGHT).pos(drawX, drawY - SPRITE_HEIGHT + BASE_HEIGHT);
        if (lit) {
            options.addSprite(0, BASE_ROW, SPRITE_WIDTH, BASE_HEIGHT).pos(drawX, drawY);
        }
        options.addSprite(this.tier, BASE_ROW, SPRITE_WIDTH, BASE_HEIGHT).pos(drawX, drawY);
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
            lines.add(Localization.translate("defensetower", "healstats", "percent", String.format("%.1f", this.type.getEffectAmount(this.tier) / 10.0f), "seconds", this.type.getCooldown(this.tier) / 1000));
            lines.add(Localization.translate("defensetower", "healrange", "range", this.getRangeTiles()));
            lines.add(Localization.translate("defensetower", "healstack", "amount", TowerType.MAX_SANCTUARIES));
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
