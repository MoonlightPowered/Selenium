package com.moonlightpowered.selenium.configuration;

import com.moonlightpowered.selenium.configuration.misc.KnockbackSource;
import com.moonlightpowered.selenium.configuration.misc.ProjectileSource;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.key.Key;
import net.minecraft.nbt.CompoundTag;

public abstract class AbstractDialogConfigurablePojo<SELF extends AbstractDialogConfigurablePojo<SELF>> extends ConfigurablePojo<SELF> {

    public abstract DialogBase getEditDialogPromptGlobal();
    public abstract DialogBase getEditDialogPromptKnockback(final KnockbackSource source);
    public abstract DialogBase getEditDialogPromptProjectile(final ProjectileSource source);
    public abstract DialogBase getEditDialogPromptPearl();

    public abstract void setFromEditDialogPayload(CompoundTag tag);

    public abstract Key getEditDialogConfirmationKey();

    public abstract Key getEditDialogCancellationKey();

}
