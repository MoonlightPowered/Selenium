package com.moonlightpowered.selenium.configuration.combat.pearl;

import de.bsommerfeld.jshepherd.annotation.Comment;
import de.bsommerfeld.jshepherd.annotation.Key;
import org.bukkit.Registry;
import org.bukkit.block.BlockType;
import java.util.List;

public class PearlConfiguration {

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

    @Comment("Max distance allowed to teleport from the hit location when inside blocks")
    @Key("teleport-leniency")
    public int teleportLeniency = 0;

    @Comment("Blocks that will not be interactable when holding a pearl")
    @Key("skip-interaction-on-use")
    private List<String> skipInteractionOnUseStrings = List.of();
    public transient List<BlockType> skipInteractionOnUse;

    public void convert() {
        this.skipInteractionOnUse = this.skipInteractionOnUseStrings.stream().map(net.kyori.adventure.key.Key::key).map(Registry.BLOCK::getOrThrow).toList();
    }

}
