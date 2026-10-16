package com.moonlightpowered.selenium.combat.impl.modern.knockback;

import com.moonlightpowered.selenium.combat.impl.AbstractModernKnockbackProfile;
import org.jspecify.annotations.NullMarked;

@NullMarked
public class VanillaModernKnockbackProfile extends AbstractModernKnockbackProfile<VanillaModernKnockbackProperties> {

    private final VanillaModernKnockbackProperties melee;
    private final VanillaModernKnockbackProperties fishingHook;
    private final VanillaModernKnockbackProperties snowball;
    private final VanillaModernKnockbackProperties egg;
    private final VanillaModernKnockbackProperties enderpearl;
    private final VanillaModernKnockbackProperties arrow;
    private final VanillaModernKnockbackProperties spectralArrow;
    private final VanillaModernKnockbackProperties trident;
    private final VanillaModernKnockbackProperties fallback;

    public VanillaModernKnockbackProfile() {
        this(new VanillaModernKnockbackProperties());
    }

    protected VanillaModernKnockbackProfile(final VanillaModernKnockbackProperties global) {
        this(global, global, global, global, global, global, global, global, global);
    }

    protected VanillaModernKnockbackProfile(
        final VanillaModernKnockbackProperties melee,
        final VanillaModernKnockbackProperties fishingHook,
        final VanillaModernKnockbackProperties snowball,
        final VanillaModernKnockbackProperties egg,
        final VanillaModernKnockbackProperties enderpearl,
        final VanillaModernKnockbackProperties arrow,
        final VanillaModernKnockbackProperties spectralArrow,
        final VanillaModernKnockbackProperties trident,
        final VanillaModernKnockbackProperties fallback
    ) {
        this.melee = melee;
        this.fishingHook = fishingHook;
        this.snowball = snowball;
        this.egg = egg;
        this.enderpearl = enderpearl;
        this.arrow = arrow;
        this.spectralArrow = spectralArrow;
        this.trident = trident;
        this.fallback = fallback;
    }

    @Override
    public VanillaModernKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public VanillaModernKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public VanillaModernKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public VanillaModernKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public VanillaModernKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public VanillaModernKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public VanillaModernKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public VanillaModernKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public VanillaModernKnockbackProperties getFallback() {
        return this.fallback;
    }

}
