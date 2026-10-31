package com.moonlightpowered.selenium.configuration.combat.pearl;

import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import io.papermc.paper.adventure.PaperAdventure;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        this.assistedBlocks = this.parseBlockAssistedConfigs(this.assistedBlocksConfigs);
        this.diagonalClipAssistedBlocks = this.parseBlockAssistedConfigs(this.diagonalClipAssistedBlocksConfigs);
    }

    private List<PearlAssistedBlock> parseBlockAssistedConfigs(final Collection<AssistedBlock> assistedConfigs) {
        return assistedConfigs.stream().map(assisted -> {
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
