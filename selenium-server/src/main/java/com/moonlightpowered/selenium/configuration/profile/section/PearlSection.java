package com.moonlightpowered.selenium.configuration.profile.section;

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
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;

@NullMarked
public class PearlSection {

    private static final Logger LOGGER = LoggerFactory.getLogger(PearlSection.class);

    @Comment("Should pearls have a chance to spawn an endermite when landing")
    @Key("spawn-endermites")
    public boolean spawnEndermites = true;

    @Comment("Should pearls be able to teleport players partially inside blocks")
    @Key("allow-clipping-into-blocks")
    public boolean allowClippingIntoBlocks = true;

    @Comment("Should players keep their velocity after being teleported")
    @Key("keep-velocity-after-teleport")
    public boolean keepVelocityAfterTeleport = false;

    @Comment("Damage dealt to the thrower when the pearl lands")
    @Key("thrower-damage")
    public float throwerDamage = 5.0F;

    @Comment("Damage dealt to the entity hit by the pearl")
    @Key("hit-entity-damage")
    public float hitEntityDamage = 0.0F;

    @Comment("Maximum distance a teleport can be chained when hitting an assisted block")
    @Key("chain-teleport-max-distance")
    public int chainTeleportMaxDistance = 0;

    @Comment({
        "Blocks that can assist pearl teleports",
        "Use '<namespace>:<block>' for blocks and '#<namespace>:<tag>' for block tags"
    })
    @Key("assisted-blocks")
    public List<AssistedBlockEntry> assistedBlocks = List.of(
        new AssistedBlockEntry("minecraft:enchanting_table", false, false, false),
        new AssistedBlockEntry("minecraft:chest", false, false, false),
        new AssistedBlockEntry("#minecraft:stairs", false, false, false),
        new AssistedBlockEntry("#minecraft:slabs", false, false, false),
        new AssistedBlockEntry("#selenium:glass", false, false, false)
    );

    private transient List<PearlAssistedBlock> resolvedBlocks = List.of();
    private transient List<PearlAssistedBlock> resolvedTags = List.of();

    public static class AssistedBlockEntry {

        @Comment("Block or block tag")
        @Key("block")
        public String block = "";

        @Comment("Can the block be interacted with while holding a pearl")
        @Key("interactable-while-holding-pearl")
        public boolean interactableWhileHoldingPearl;

        @Comment("Can the block pass the teleport destination to its opposite side when hit")
        @Key("chain-teleport")
        public boolean chainTeleport;

        @Comment("Should the block be excluded from clipping prevention when teleporting diagonally")
        @Key("allow-diagonal-clipping")
        public boolean allowDiagonalClipping;

        @SuppressWarnings("unused")
        private AssistedBlockEntry() {
        }

        public AssistedBlockEntry(final String block, final boolean interactableWhileHoldingPearl, final boolean chainTeleport, final boolean allowDiagonalClipping) {
            this.block = block;
            this.interactableWhileHoldingPearl = interactableWhileHoldingPearl;
            this.chainTeleport = chainTeleport;
            this.allowDiagonalClipping = allowDiagonalClipping;
        }

    }

    public List<PearlAssistedBlock> getResolvedBlocks() {
        return this.resolvedBlocks;
    }

    public List<PearlAssistedBlock> getResolvedTags() {
        return this.resolvedTags;
    }

    public void resolve() {
        final List<PearlAssistedBlock> blocks = new ArrayList<>();
        final List<PearlAssistedBlock> tags = new ArrayList<>();
        for (final AssistedBlockEntry entry : this.assistedBlocks) {
            final boolean isTag = entry.block.startsWith("#");
            final String keyString = isTag ? entry.block.substring(1) : entry.block;

            final Identifier identifier = Identifier.tryParse(keyString);
            if (identifier == null) {
                LOGGER.error("The key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", entry.block);
                continue;
            }

            final boolean exists = isTag
                ? BuiltInRegistries.BLOCK.get(TagKey.create(Registries.BLOCK, identifier)).isPresent()
                : BuiltInRegistries.BLOCK.get(ResourceKey.create(Registries.BLOCK, identifier)).isPresent();
            if (!exists) {
                LOGGER.warn("No {} exists under the key '{}'", isTag ? "tag" : "block", entry.block);
                continue;
            }

            (isTag ? tags : blocks).add(PearlAssistedBlock.of(
                PaperAdventure.asAdventure(identifier),
                entry.interactableWhileHoldingPearl,
                entry.chainTeleport,
                entry.allowDiagonalClipping
            ));
        }
        this.resolvedBlocks = List.copyOf(blocks);
        this.resolvedTags = List.copyOf(tags);
    }

}
