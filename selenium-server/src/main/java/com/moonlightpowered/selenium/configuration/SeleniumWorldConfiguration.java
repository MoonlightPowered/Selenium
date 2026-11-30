package com.moonlightpowered.selenium.configuration;

import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.ConfigurationPart;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.Setting;

@SuppressWarnings({"CanBeFinal", "FieldCanBeLocal", "FieldMayBeFinal", "NotNullFieldNotInitialized", "InnerClassMayBeStatic"})
public class SeleniumWorldConfiguration extends ConfigurationPart {

    static final int CURRENT_VERSION = 1;

    @Setting(Configuration.VERSION_FIELD)
    public int version = CURRENT_VERSION;

    public Entities entities;

    public class Entities extends ConfigurationPart {

        @Comment("Should items float in water (introduced in 1.13)")
        public boolean canItemsFloatInWater = true;

        @Comment("Should items float in lava (introduced in 1.16)")
        public boolean canItemsFloatInLava = true;

    }

}
