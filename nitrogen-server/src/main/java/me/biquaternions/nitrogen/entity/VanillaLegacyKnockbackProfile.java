package me.biquaternions.nitrogen.entity;

import io.papermc.paper.event.entity.EntityKnockbackEvent;
import me.biquaternions.nitrogen.entity.knockback.KnockbackVelocitySummary;
import me.biquaternions.nitrogen.entity.knockback.VanillaLegacyKnockbackProperties;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.bukkit.craftbukkit.entity.CraftEntity;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.util.CraftVector;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public class VanillaLegacyKnockbackProfile extends AbstractLegacyKnockbackProfile {

    private final VanillaLegacyKnockbackProperties melee;
    private final VanillaLegacyKnockbackProperties fishingHook;
    private final VanillaLegacyKnockbackProperties snowball;
    private final VanillaLegacyKnockbackProperties egg;
    private final VanillaLegacyKnockbackProperties enderpearl;
    private final VanillaLegacyKnockbackProperties arrow;
    private final VanillaLegacyKnockbackProperties spectralArrow;
    private final VanillaLegacyKnockbackProperties trident;
    private final VanillaLegacyKnockbackProperties fallback;

    public VanillaLegacyKnockbackProfile() {
        this(new VanillaLegacyKnockbackProperties());
    }

    protected VanillaLegacyKnockbackProfile(final VanillaLegacyKnockbackProperties global) {
        this(global, global, global, global, global, global, global, global, global);
    }

    protected VanillaLegacyKnockbackProfile(
        final VanillaLegacyKnockbackProperties melee,
        final VanillaLegacyKnockbackProperties fishingHook,
        final VanillaLegacyKnockbackProperties snowball,
        final VanillaLegacyKnockbackProperties egg,
        final VanillaLegacyKnockbackProperties enderpearl,
        final VanillaLegacyKnockbackProperties arrow,
        final VanillaLegacyKnockbackProperties spectralArrow,
        final VanillaLegacyKnockbackProperties trident,
        final VanillaLegacyKnockbackProperties fallback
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
    public VanillaLegacyKnockbackProperties getMelee() {
        return this.melee;
    }

    @Override
    public VanillaLegacyKnockbackProperties getFishingHook() {
        return this.fishingHook;
    }

    @Override
    public VanillaLegacyKnockbackProperties getSnowball() {
        return this.snowball;
    }

    @Override
    public VanillaLegacyKnockbackProperties getEgg() {
        return this.egg;
    }

    @Override
    public VanillaLegacyKnockbackProperties getEnderpearl() {
        return this.enderpearl;
    }

    @Override
    public VanillaLegacyKnockbackProperties getArrow() {
        return this.arrow;
    }

    @Override
    public VanillaLegacyKnockbackProperties getSpectralArrow() {
        return this.spectralArrow;
    }

    @Override
    public VanillaLegacyKnockbackProperties getTrident() {
        return this.trident;
    }

    @Override
    public VanillaLegacyKnockbackProperties getFallback() {
        return this.fallback;
    }

}
