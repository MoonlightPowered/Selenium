package com.moonlightpowered.selenium.configuration.profile.section;

import com.moonlightpowered.selenium.combat.knockback.KnockbackSource;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Section;
import org.jspecify.annotations.NullMarked;

/**
 * Modern knockback settings per {@link KnockbackSource}
 */
@NullMarked
public class ModernKnockbackSection {

    @Section("melee")
    public ModernKnockbackSettings melee = new ModernKnockbackSettings();

    @Section("fishing-hook")
    public ModernKnockbackSettings fishingHook = new ModernKnockbackSettings();

    @Section("snowball")
    public ModernKnockbackSettings snowball = new ModernKnockbackSettings();

    @Section("egg")
    public ModernKnockbackSettings egg = new ModernKnockbackSettings();

    @Section("enderpearl")
    public ModernKnockbackSettings enderpearl = new ModernKnockbackSettings();

    @Section("arrow")
    public ModernKnockbackSettings arrow = new ModernKnockbackSettings();

    @Section("spectral-arrow")
    public ModernKnockbackSettings spectralArrow = new ModernKnockbackSettings();

    @Section("trident")
    public ModernKnockbackSettings trident = new ModernKnockbackSettings();

    @Comment("Used when the knockback source isn't any of the above")
    @Section("other")
    public ModernKnockbackSettings other = new ModernKnockbackSettings();

    public ModernKnockbackSettings get(final KnockbackSource source) {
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
