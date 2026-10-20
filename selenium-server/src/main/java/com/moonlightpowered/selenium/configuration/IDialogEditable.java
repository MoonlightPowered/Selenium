package com.moonlightpowered.selenium.configuration;

import io.papermc.paper.registry.data.dialog.DialogBase;
import net.kyori.adventure.key.Key;
import net.minecraft.nbt.CompoundTag;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface IDialogEditable {

    DialogBase getEditDialogPrompt();

    void setFromEditDialogPayload(CompoundTag tag);

    Key getEditDialogConfirmationKey();

    Key getEditDialogCancellationKey();

}
