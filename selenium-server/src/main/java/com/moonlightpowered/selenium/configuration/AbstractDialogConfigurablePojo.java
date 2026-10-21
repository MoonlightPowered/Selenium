package com.moonlightpowered.selenium.configuration;

import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.key.Key;
import net.minecraft.nbt.CompoundTag;

public abstract class AbstractDialogConfigurablePojo<SELF extends AbstractDialogConfigurablePojo<SELF>> extends ConfigurablePojo<SELF> {

    public abstract DialogBase getEditDialogPrompt();

    public abstract void setFromEditDialogPayload(CompoundTag tag);

    public abstract Key getEditDialogConfirmationKey();

    public abstract Key getEditDialogCancellationKey();

}
