package com.moonlightpowered.selenium.configuration;

import com.moonlightpowered.selenium.combat.CombatProfileKeys;
import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.ConfigurationPart;
import net.kyori.adventure.key.Key;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@SuppressWarnings({"CanBeFinal", "FieldCanBeLocal", "FieldMayBeFinal", "NotNullFieldNotInitialized", "InnerClassMayBeStatic"})
public class SeleniumWorldConfiguration extends ConfigurationPart {

    static final int CURRENT_VERSION = 1;

    @Setting(Configuration.VERSION_FIELD)
    public int version = CURRENT_VERSION;

    public Combat combat;

    public class Combat extends ConfigurationPart {

        @Comment("""
            Combat profile that entities spawn with in this world when no profile has been assigned to them yet
            This does not apply to already existing entities""")
        public Key defaultProfile = CombatProfileKeys.LEGACY;

    }

    public Entities entities;

    public class Entities extends ConfigurationPart {

        @Comment("Should items float in water (introduced in 1.13)")
        public boolean canItemsFloatInWater = true;

        @Comment("Should items float in lava (introduced in 1.16)")
        public boolean canItemsFloatInLava = true;

    }

}
