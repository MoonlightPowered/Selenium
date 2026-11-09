package com.moonlightpowered.selenium.combat.knockback;

import org.jspecify.annotations.NullMarked;
import java.util.function.Function;

@NullMarked
public final class SourcedKnockbackProfile implements KnockbackProfile {

    private final Function<KnockbackSource, ? extends KnockbackComponents> lookup;
    private final KnockbackFormula formula;

    public SourcedKnockbackProfile(final Function<KnockbackSource, ? extends KnockbackComponents> lookup, final KnockbackFormula formula) {
        this.lookup = lookup;
        this.formula = formula;
    }

    @Override
    public KnockbackFormula getFormula() {
        return this.formula;
    }

    @Override
    public KnockbackComponents getComponents(final KnockbackSource source) {
        return this.lookup.apply(source);
    }

}
