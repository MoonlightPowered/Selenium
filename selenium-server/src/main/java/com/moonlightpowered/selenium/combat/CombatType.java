package com.moonlightpowered.selenium.combat;

import com.google.common.base.Preconditions;
import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.LegacyKnockbackFormula;
import com.moonlightpowered.selenium.combat.knockback.ModernKnockbackFormula;
import com.moonlightpowered.selenium.configuration.profile.DetailedKnockbackConfiguration;
import com.moonlightpowered.selenium.configuration.profile.KnockbackConfiguration;
import org.jspecify.annotations.NullMarked;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * A combat type is a knockback formula together with the profile new files are seeded from. Only
 * Selenium's own types exist, each one owns a folder under the combat directory and the files in it
 * are loaded with its formula, like {@code combat/legacy/example.yml}.
 *
 * @param <A> attributes the type's formula works with
 */
@NullMarked
public final class CombatType<A extends KnockbackAttributes> {

    private static final Map<String, CombatType<?>> BY_ID = new LinkedHashMap<>();

    public static final CombatType<KnockbackAttributes> LEGACY = CombatType.register("legacy", LegacyKnockbackFormula.INSTANCE, KnockbackConfiguration.class, KnockbackConfiguration::new, BuiltinCombatProfiles.LEGACY);
    public static final CombatType<KnockbackAttributes> MODERN = CombatType.register("modern", ModernKnockbackFormula.INSTANCE, KnockbackConfiguration.class, KnockbackConfiguration::new, BuiltinCombatProfiles.MODERN);
    public static final CombatType<DetailedKnockbackAttributes> DETAILED = CombatType.register("detailed", DetailedKnockbackFormula.INSTANCE, DetailedKnockbackConfiguration.class, DetailedKnockbackConfiguration::new, BuiltinCombatProfiles.DETAILED);

    private final String id;
    private final KnockbackFormula<A> formula;
    private final Class<? extends A> sectionType;
    private final Function<? super A, ? extends A> sectionFactory;
    private final CombatProfile defaults;

    private CombatType(final String id, final KnockbackFormula<A> formula, final Class<? extends A> sectionType, final Function<? super A, ? extends A> sectionFactory, final CombatProfile defaults) {
        this.id = id;
        this.formula = formula;
        this.sectionType = sectionType;
        this.sectionFactory = sectionFactory;
        this.defaults = defaults;
    }

    private static <A extends KnockbackAttributes> CombatType<A> register(final String id, final KnockbackFormula<A> formula, final Class<? extends A> sectionType, final Function<? super A, ? extends A> sectionFactory, final CombatProfile defaults) {
        Preconditions.checkState(defaults.knockback().formula() == formula, "The defaults of combat type '%s' don't use its formula", id);
        final CombatType<A> type = new CombatType<>(id, formula, sectionType, sectionFactory, defaults);
        BY_ID.put(id, type);
        return type;
    }

    public static List<CombatType<?>> values() {
        return List.copyOf(BY_ID.values());
    }

    public static Optional<CombatType<?>> byId(final String id) {
        return Optional.ofNullable(BY_ID.get(id));
    }

    /**
     * Type using the given formula, profiles with that formula use the type's attributes
     *
     * @param formula knockback formula
     * @return type, empty for formulas of no type, like the ones of plugins
     */
    public static Optional<CombatType<?>> byFormula(final KnockbackFormula<?> formula) {
        for (final CombatType<?> type : BY_ID.values()) {
            if (type.formula == formula) {
                return Optional.of(type);
            }
        }
        return Optional.empty();
    }

    /**
     * Lowercase identifier, used for folder names and command arguments
     *
     * @return identifier
     */
    public String id() {
        return this.id;
    }

    public KnockbackFormula<A> formula() {
        return this.formula;
    }

    /**
     * Class the knockback and impact sections of a profile file are mapped to
     *
     * @return section type
     */
    public Class<? extends A> sectionType() {
        return this.sectionType;
    }

    /**
     * Copies attributes into a mappable section instance, used to seed new files
     *
     * @param attributes attributes to copy
     * @return section
     */
    public A toSection(final A attributes) {
        return this.sectionFactory.apply(attributes);
    }

    /**
     * Profile new files of this type are seeded from
     *
     * @return defaults
     */
    public CombatProfile defaults() {
        return this.defaults;
    }

    /**
     * Knockback profile of the defaults, typed with this type's attributes
     *
     * @return default knockback profile
     */
    @SuppressWarnings("unchecked")
    public KnockbackProfile<A> defaultKnockback() {
        return (KnockbackProfile<A>) this.defaults.knockback(); // Checked at registration, the defaults use this type's formula
    }

    @Override
    public String toString() {
        return this.id;
    }

}
