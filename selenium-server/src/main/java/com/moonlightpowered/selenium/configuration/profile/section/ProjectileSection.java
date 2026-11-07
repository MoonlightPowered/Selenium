package com.moonlightpowered.selenium.configuration.profile.section;

import com.moonlightpowered.selenium.combat.ProjectileSource;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Projectile settings per {@link ProjectileSource}.
 * <p>
 * Field defaults are the 1.8 values, modern profiles override them in their constructor.
 */
@NullMarked
public class ProjectileSection {

    @Comment("Should projectiles add the shooter's velocity to their own, this makes bow boosting easier")
    @Key("inherit-shooter-velocity")
    public boolean inheritShooterVelocity = false;

    @Section("arrow")
    public ProjectileSettings arrow = new ProjectileSettings(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F);

    @Section("spectral-arrow")
    public ProjectileSettings spectralArrow = new ProjectileSettings(3.0F, 0.05, 0.99F, 0.6F, 0.0F, 0.0F, 1.0F);

    @Section("trident")
    public ProjectileSettings trident = new ProjectileSettings(3.0F, 0.05, 0.99F, 0.99F, 0.0F, 0.0F, 1.0F);

    @Section("thrown-potion")
    public ProjectileSettings thrownPotion = new ProjectileSettings(0.5F, 0.05, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F);

    @Section("snowball")
    public ProjectileSettings snowball = new ProjectileSettings(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

    @Section("egg")
    public ProjectileSettings egg = new ProjectileSettings(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

    @Section("enderpearl")
    public ProjectileSettings enderpearl = new ProjectileSettings(1.5F, 0.03, 0.99F, 0.8F, 0.0F, 0.0F, 1.0F);

    @Section("experience-bottle")
    public ProjectileSettings experienceBottle = new ProjectileSettings(0.7F, 0.07, 0.99F, 0.8F, 0.0F, -20.0F, 1.0F);

    @Section("fishing-hook")
    public ProjectileSettings fishingHook = new ProjectileSettings(1.5F, 0.04, 0.98F, 0.3F, 0.16F, 0.10000000149011612F, 1.0F);

    public ProjectileSettings get(final ProjectileSource source) {
        return switch (source) {
            case ARROW -> this.arrow;
            case SPECTRAL_ARROW -> this.spectralArrow;
            case TRIDENT -> this.trident;
            case THROWN_POTION -> this.thrownPotion;
            case SNOWBALL -> this.snowball;
            case EGG -> this.egg;
            case ENDERPEARL -> this.enderpearl;
            case EXPERIENCE_BOTTLE -> this.experienceBottle;
            case FISHING_HOOK -> this.fishingHook;
        };
    }

    public void resolve() {
        for (final ProjectileSource source : ProjectileSource.values()) {
            this.get(source).resolve();
        }
    }

}
