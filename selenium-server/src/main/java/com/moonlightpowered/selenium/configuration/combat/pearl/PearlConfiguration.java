package com.moonlightpowered.selenium.configuration.combat.pearl;

import com.mojang.datafixers.util.Pair;
import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.Collection;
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

    @Comment("Should players preserve their velocity after being teleported")
    @Key("can-preserve-velocity")
    public boolean canPreserveVelocity = false;

    @Comment("Damage to deal to the owner when landing")
    @Key("owner-damage")
    public float ownerDamage = 5.0F;

    @Comment("Damage to deal to the entity it hits")
    @Key("target-damage")
    public float targetDamage = 0.0F;

    @Comment("Max distance allowed to teleport when hitting an assisted block")
    @Key("teleport-leniency")
    public int teleportLeniency = 0;

    @Comment("Blocks candidate to be teleport-assisted")
    @Key("assisted-blocks")
    private List<AssistedBlock> assistedBlocksConfigs = List.of(
        new AssistedBlock("minecraft:enchanting_table", true)
    );
    public transient List<PearlAssistedBlock> assistedBlocks;
    public transient List<PearlAssistedBlock> assistedTags;

    @Comment("Blocks that will allow clipping when hit diagonally")
    @Key("diagonal-clip-assisted-blocks")
    private List<AssistedBlock> diagonalClipAssistedBlocksConfigs = List.of(
        new AssistedBlock("minecraft:enchanting_table", true),
        new AssistedBlock("minecraft:glass", true)
    );
    public transient List<PearlAssistedBlock> diagonalClipAssistedBlocks;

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
        Pair<List<PearlAssistedBlock>, List<PearlAssistedBlock>> pair = this.parseIdentifierAssistedConfigs(this.assistedBlocksConfigs);
        this.assistedBlocks = pair.getFirst();
        this.assistedTags = pair.getSecond();
        this.diagonalClipAssistedBlocks = this.parseBlockAssistedConfigs(this.diagonalClipAssistedBlocksConfigs);
    }

    private Pair<List<PearlAssistedBlock>, List<PearlAssistedBlock>> parseIdentifierAssistedConfigs(final Iterable<AssistedBlock> assistedConfigs) {
        List<PearlAssistedBlock> blocks = new ArrayList<>();
        List<PearlAssistedBlock> tags = new ArrayList<>();
        for (final AssistedBlock assisted : assistedConfigs) {
            final Identifier identifier = Identifier.tryParse(assisted.key);
            if (identifier == null) {
                LOGGER.error("The key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", assisted.key);
                continue;
            }
            final ResourceKey<Block> resourceKey = ResourceKey.create(Registries.BLOCK, identifier);
            if (BuiltInRegistries.BLOCK.get(resourceKey).isPresent()) {
                blocks.add(PearlAssistedBlock.of(
                    PaperAdventure.asAdventure(identifier),
                    assisted.canInteract
                ));
                continue;
            }
            final TagKey<Block> tagKey = TagKey.create(Registries.BLOCK, identifier);
            if (BuiltInRegistries.BLOCK.get(tagKey).isPresent()) {
                tags.add(PearlAssistedBlock.of(
                    PaperAdventure.asAdventure(identifier),
                    assisted.canInteract
                ));
                continue;
            }
            LOGGER.warn("No block or tag exists under the key '{}'", assisted.key);
        }
        return Pair.of(blocks, tags);
    }

    private List<PearlAssistedBlock> parseBlockAssistedConfigs(final Collection<AssistedBlock> assistedConfigs) {
        return assistedConfigs.stream().map(assisted -> {
                final Identifier identifier = Identifier.tryParse(assisted.key);
                if (identifier == null) {
                    LOGGER.error("The resource key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", assisted.key);
                    return Optional.empty();
                }
                final ResourceKey<Block> resourceKey = ResourceKey.create(Registries.BLOCK, identifier);
                final Optional<Holder.Reference<Block>> optionalBlock = BuiltInRegistries.BLOCK.get(resourceKey);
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
