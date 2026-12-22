package com.moonlightpowered.selenium.combat.pearl;

import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.ChainResult;
import com.moonlightpowered.selenium.event.player.PlayerTeleportEnderpearlEvent.CorrectionResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NullMarked;

@NullMarked
public record PearlLanding(Vec3 position, ChainResult chain, CorrectionResult correction) {

    public static PearlLanding unassisted(final Vec3 position) {
        return new PearlLanding(position, ChainResult.NONE, CorrectionResult.NONE);
    }

}
