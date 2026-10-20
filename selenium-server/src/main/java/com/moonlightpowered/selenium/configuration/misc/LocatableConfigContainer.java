package com.moonlightpowered.selenium.configuration.misc;

import com.moonlightpowered.selenium.configuration.IDialogEditable;
import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;

@NullMarked
public record LocatableConfigContainer<T extends ConfigurablePojo<T> & IDialogEditable>(
    Path location,
    ConfigurablePojo<T> config
) {
}
