package com.moonlightpowered.selenium.configuration.combat.pearl;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.bukkit.Registry;
import org.bukkit.block.BlockType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;

public class PearlConfiguration {

    private static final Logger LOGGER = LoggerFactory.getLogger(PearlConfiguration.class);

    @Comment("Should pearls spawn endermites when landing")
    @Key("can-spawn-endermite")
    public boolean canSpawnEndermite = true;

    @Comment("Should pearls allow the player to clip inside blocks")
    @Key("can-clip-inside-blocks")
    public boolean canClipInsideBlocks = true;

    @Comment("Damage to deal to the owner when landing")
    @Key("owner-damage")
    public float ownerDamage = 5.0F;

    @Comment("Damage to deal to the entity it hits")
    @Key("target-damage")
    public float targetDamage = 0.0F;

    @Comment("Max distance allowed to teleport when hitting an assisted block")
    @Key("teleport-leniency")
    public int teleportLeniency = 0;

    @Comment("Blocks that will not be interactable when holding a pearl")
    @Key("skip-interaction-on-use")
    private List<String> skipInteractionOnUseStrings = List.of();
    public transient List<BlockType> skipInteractionOnUse;

    @Comment("Blocks candidate to be teleport-assisted")
    @Key("assisted-blocks")
    private List<AssistedBlock> assistedBlocksConfigs = List.of(
        new AssistedBlock("minecraft:enchanting_table", true)
    );
    public transient List<PearlAssistedBlock> assistedBlocks;

    public static class AssistedBlock {

        @Comment("Block namespaced key")
        @Key("key")
        public String key;

        @Comment("Can the block be interacted while holding a pearl")
        @Key("can-interact")
        public boolean canInteract;

        private AssistedBlock() {
        }

        public AssistedBlock(final String key, final boolean canInteract) {
            this.key = key;
            this.canInteract = canInteract;
        }

    }

    public void convert() {
        this.skipInteractionOnUse = this.skipInteractionOnUseStrings.stream().map(net.kyori.adventure.key.Key::key).map(Registry.BLOCK::getOrThrow).toList();
        this.assistedBlocks = this.assistedBlocksConfigs.stream().map(assisted -> {
            final Identifier identifier = Identifier.tryParse(assisted.key);
            if (identifier == null) {
                LOGGER.error("The key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", assisted.key);
                return Optional.empty();
            }
            final Optional<Block> optionalBlock = BuiltInRegistries.BLOCK.getOptional(identifier);
            if (optionalBlock.isEmpty()) {
                LOGGER.warn("No block exists under the key '{}'", assisted.key);
                return Optional.empty();
            }
            return Optional.of(PearlAssistedBlock.of(
                PaperAdventure.asAdventure(identifier),
                assisted.canInteract
            ));
        }).filter(Optional::isPresent)
            .map(Optional::get)
            .map(PearlAssistedBlock.class::cast)
            .toList();
    }

}
