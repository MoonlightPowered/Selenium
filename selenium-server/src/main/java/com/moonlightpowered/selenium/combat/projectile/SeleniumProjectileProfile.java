package com.moonlightpowered.selenium.combat.projectile;

import com.google.common.base.Preconditions;
import org.jspecify.annotations.NullMarked;
import java.util.EnumMap;
import java.util.Map;

@NullMarked
public final class SeleniumProjectileProfile implements ProjectileProfile {

    private final Map<ProjectileType, ProjectileAttributes> attributes;
    private final boolean inheritShooterVelocity;

    private SeleniumProjectileProfile(final Map<ProjectileType, ProjectileAttributes> attributes, final boolean inheritShooterVelocity) {
        this.attributes = new EnumMap<>(attributes);
        this.inheritShooterVelocity = inheritShooterVelocity;
    }

    public static SeleniumProjectileProfile of(final Map<ProjectileType, ProjectileAttributes> attributes, final boolean inheritShooterVelocity) {
        for (final ProjectileType type : ProjectileType.values()) {
            Preconditions.checkArgument(attributes.containsKey(type), "Missing attributes for projectile type %s", type);
        }
        return new SeleniumProjectileProfile(attributes, inheritShooterVelocity);
    }

    public static SeleniumProjectileProfile copyOf(final ProjectileProfile other) {
        if (other instanceof final SeleniumProjectileProfile selenium) {
            return selenium;
        }
        final Map<ProjectileType, ProjectileAttributes> attributes = new EnumMap<>(ProjectileType.class);
        for (final ProjectileType type : ProjectileType.values()) {
            attributes.put(type, other.attributes(type));
        }
        return new SeleniumProjectileProfile(attributes, other.inheritShooterVelocity());
    }

    @Override
    public ProjectileAttributes attributes(final ProjectileType type) {
        return this.attributes.get(type);
    }

    @Override
    public boolean inheritShooterVelocity() {
        return this.inheritShooterVelocity;
    }

    public Map<ProjectileType, ProjectileAttributes> attributes() {
        return new EnumMap<>(this.attributes);
    }

}
