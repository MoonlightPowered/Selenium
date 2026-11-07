package com.moonlightpowered.selenium.configuration.profile.section;

import com.moonlightpowered.selenium.combat.projectile.VanillaProjectileProperties;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import org.jspecify.annotations.NullMarked;

/**
 * Launch and physics settings of a single projectile
 */
@NullMarked
public class ProjectileSettings {

    @Comment("Launch speed, for bows this is multiplied by how far the bow was drawn")
    @Key("speed")
    public float speed;

    @Comment("Downward velocity added every tick")
    @Key("gravity")
    public double gravity;

    @Comment("Velocity multiplier applied every tick while in the air")
    @Key("air-inertia")
    public float airInertia;

    @Comment("Velocity multiplier applied every tick while in water")
    @Key("water-inertia")
    public float waterInertia;

    @Comment({
        "Horizontal offset applied when launching",
        "Fishing hooks use it as a spawn position offset, other projectiles as a rotation offset in degrees"
    })
    @Key("horizontal-offset")
    public float horizontalOffset;

    @Comment({
        "Vertical offset applied when launching",
        "Fishing hooks use it as a spawn position offset, other projectiles as a pitch offset in degrees"
    })
    @Key("vertical-offset")
    public float verticalOffset;

    @Comment("Random spread applied to the launch direction, 0 is perfectly accurate")
    @Key("inaccuracy")
    public float inaccuracy;

    private transient VanillaProjectileProperties properties = this.toProperties();

    @SuppressWarnings("unused")
    private ProjectileSettings() {
    }

    public ProjectileSettings(
        final float speed,
        final double gravity,
        final float airInertia,
        final float waterInertia,
        final float horizontalOffset,
        final float verticalOffset,
        final float inaccuracy
    ) {
        this.speed = speed;
        this.gravity = gravity;
        this.airInertia = airInertia;
        this.waterInertia = waterInertia;
        this.horizontalOffset = horizontalOffset;
        this.verticalOffset = verticalOffset;
        this.inaccuracy = inaccuracy;
        this.resolve();
    }

    public VanillaProjectileProperties getProperties() {
        return this.properties;
    }

    public void resolve() {
        this.properties = this.toProperties();
    }

    private VanillaProjectileProperties toProperties() {
        return new VanillaProjectileProperties(
            this.speed,
            this.gravity,
            this.airInertia,
            this.waterInertia,
            this.horizontalOffset,
            this.verticalOffset,
            this.inaccuracy
        );
    }

}
