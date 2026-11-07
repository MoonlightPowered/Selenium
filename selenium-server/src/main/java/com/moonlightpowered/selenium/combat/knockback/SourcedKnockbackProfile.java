package com.moonlightpowered.selenium.combat.knockback;

import com.moonlightpowered.selenium.combat.KnockbackSource;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import java.util.function.Function;

@NullMarked
public final class SourcedKnockbackProfile<P> implements KnockbackProfile<P> {

    private final Function<KnockbackSource, P> lookup;
    private final KnockbackFormula<P> formula;

    public SourcedKnockbackProfile(final Function<KnockbackSource, P> lookup, final KnockbackFormula<P> formula) {
        this.lookup = lookup;
        this.formula = formula;
    }

    public P get(final KnockbackSource source) {
        return this.lookup.apply(source);
    }

    @Override
    public P getMelee() {
        return this.get(KnockbackSource.MELEE);
    }

    @Override
    public P getFishingHook() {
        return this.get(KnockbackSource.FISHING_HOOK);
    }

    @Override
    public P getSnowball() {
        return this.get(KnockbackSource.SNOWBALL);
    }

    @Override
    public P getEgg() {
        return this.get(KnockbackSource.EGG);
    }

    @Override
    public P getEnderpearl() {
        return this.get(KnockbackSource.ENDERPEARL);
    }

    @Override
    public P getArrow() {
        return this.get(KnockbackSource.ARROW);
    }

    @Override
    public P getSpectralArrow() {
        return this.get(KnockbackSource.SPECTRAL_ARROW);
    }

    @Override
    public P getTrident() {
        return this.get(KnockbackSource.TRIDENT);
    }

    @Override
    public P getOther() {
        return this.get(KnockbackSource.OTHER);
    }

    @Override
    public Vector calculateKnockback(final LivingEntity victim, final @Nullable Entity attacker, final P properties, final double power, final double directionX, final double directionZ, final DamageSource source, final float damage, final boolean comesFromEffect) {
        return this.formula.calculate(victim, attacker, properties, power, directionX, directionZ, source, damage, comesFromEffect);
    }

    @Override
    public void applyExtraKnockback(final Entity victim, final LivingEntity attacker, final P properties, final float power, final Vector oldMovement, final DamageSource source, final float damage, final boolean comesFromEffect) {
        this.formula.applyExtra(victim, attacker, properties, power, oldMovement, source, damage, comesFromEffect);
    }

}
