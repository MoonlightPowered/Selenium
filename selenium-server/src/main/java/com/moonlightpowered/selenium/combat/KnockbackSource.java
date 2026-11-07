package com.moonlightpowered.selenium.combat;

import net.kyori.adventure.text.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.entity.projectile.arrow.SpectralArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEgg;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import org.jspecify.annotations.NullMarked;

/**
 * Sources which can knockback an entity
 */
@NullMarked
public enum KnockbackSource {
    MELEE(Component.text("Melee Knockback")),
    FISHING_HOOK(Component.text("Fishing Hook Knockback")),
    SNOWBALL(Component.text("Snowball Knockback")),
    EGG(Component.text("Egg Knockback")),
    ENDERPEARL(Component.text("Enderpearl Knockback")),
    ARROW(Component.text("Arrow Knockback")),
    SPECTRAL_ARROW(Component.text("Spectral Arrow Knockback")),
    TRIDENT(Component.text("Trident Knockback")),
    OTHER(Component.text("Other Knockback")),
    ;

    private final Component display;

    KnockbackSource(final Component display) {
        this.display = display;
    }

    public Component getDisplay() {
        return this.display;
    }

    /**
     * Resolves which knockback source a damage source belongs to, based on its direct entity
     *
     * @param source damage source
     * @return knockback source, {@link #OTHER} when it can't be determined
     */
    public static KnockbackSource of(final DamageSource source) {
        return switch (source.getDirectEntity()) {
            case Player _ -> MELEE;
            case FishingHook _ -> FISHING_HOOK;
            case Snowball _ -> SNOWBALL;
            case ThrownEgg _ -> EGG;
            case ThrownEnderpearl _ -> ENDERPEARL;
            case Arrow _ -> ARROW;
            case SpectralArrow _ -> SPECTRAL_ARROW;
            case ThrownTrident _ -> TRIDENT;
            case null, default -> OTHER;
        };
    }

}
