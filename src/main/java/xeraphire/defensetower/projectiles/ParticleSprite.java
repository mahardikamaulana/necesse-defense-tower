package xeraphire.defensetower.projectiles;

import java.lang.reflect.Method;
import necesse.entity.particle.ParticleOption;
import necesse.gfx.GameResources;

/**
 * A sprite from one of the game's particle sheets.
 * The sheets are a GameTextureSection in the stable 1.4.1 build and a GameSprite in the new renderer build,
 * so a direct reference to them only works in one of the two.
 */
class ParticleSprite {
    private final Method setSprite;
    private final Object sprite;

    ParticleSprite(String sheetField, int spriteX, int spriteY, int spriteResolution) {
        try {
            Class<?> sheetClass = GameResources.class.getField(sheetField).getType();
            Object sheet = GameResources.class.getField(sheetField).get(null);
            String getSprite = sheetClass.getSimpleName().equals("GameSprite") ? "subSprite" : "sprite";
            this.sprite = sheetClass.getMethod(getSprite, int.class, int.class, int.class).invoke(sheet, spriteX, spriteY, spriteResolution);
            this.setSprite = ParticleOption.class.getMethod("sprite", sheetClass);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not load particle sprite from " + sheetField, e);
        }
    }

    ParticleOption applyTo(ParticleOption particle) {
        try {
            return (ParticleOption)this.setSprite.invoke(particle, this.sprite);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not set particle sprite", e);
        }
    }
}
