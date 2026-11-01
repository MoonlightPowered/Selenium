package com.moonlightpowered.selenium.tags;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class SeleniumBlockTags {
    private SeleniumBlockTags() {
        throw new RuntimeException();
    }

    // FIXME: Handle this with a built-in datapack instead
    public static final TagKey<Block> GLASS = create("glass");
    public static final TagKey<Block> GLASS_STAINED = create("glass_stained");
    public static final TagKey<Block> GLASS_ALLOWS_LIGHT = create("glass_allows_light");
    public static final TagKey<Block> GLASS_BLOCKS_LIGHT = create("glass_blocks_light");

    private static TagKey<Block> create(final String name) {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath("selenium", name));
    }

}
