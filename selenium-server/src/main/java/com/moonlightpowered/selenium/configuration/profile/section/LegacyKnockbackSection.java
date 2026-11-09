package com.moonlightpowered.selenium.configuration.profile.section;

import com.moonlightpowered.selenium.combat.knockback.KnockbackSource;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Legacy knockback settings per {@link KnockbackSource}
 */
@NullMarked
public class LegacyKnockbackSection {

    @Section("melee")
    public LegacyKnockbackSettings melee = new LegacyKnockbackSettings();

    @Section("fishing-hook")
    public LegacyKnockbackSettings fishingHook = new LegacyKnockbackSettings();

    @Section("snowball")
    public LegacyKnockbackSettings snowball = new LegacyKnockbackSettings();

    @Section("egg")
    public LegacyKnockbackSettings egg = new LegacyKnockbackSettings();

    @Section("enderpearl")
    public LegacyKnockbackSettings enderpearl = new LegacyKnockbackSettings();

    @Section("arrow")
    public LegacyKnockbackSettings arrow = new LegacyKnockbackSettings();

    @Section("spectral-arrow")
    public LegacyKnockbackSettings spectralArrow = new LegacyKnockbackSettings();

    @Section("trident")
    public LegacyKnockbackSettings trident = new LegacyKnockbackSettings();

    @Comment("Used when the knockback source isn't any of the above")
    @Section("other")
    public LegacyKnockbackSettings other = new LegacyKnockbackSettings();

    public LegacyKnockbackSettings get(final KnockbackSource source) {
        return switch (source) {
            case MELEE -> this.melee;
            case FISHING_HOOK -> this.fishingHook;
            case SNOWBALL -> this.snowball;
            case EGG -> this.egg;
            case ENDERPEARL -> this.enderpearl;
            case ARROW -> this.arrow;
            case SPECTRAL_ARROW -> this.spectralArrow;
            case TRIDENT -> this.trident;
            case OTHER -> this.other;
        };
    }

}
