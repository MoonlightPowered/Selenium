package com.moonlightpowered.selenium.configuration.misc;

import com.moonlightpowered.selenium.configuration.AbstractDialogConfigurablePojo;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;

@NullMarked
public record LocatableConfigContainer<T extends AbstractDialogConfigurablePojo<T>>(
    Path location,
    AbstractDialogConfigurablePojo<T> config
) {
}
