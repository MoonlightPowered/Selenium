package com.moonlightpowered.selenium.configuration.misc;

import de.bsommerfeld.jshepherd.core.ConfigurablePojo;
import org.jspecify.annotations.NullMarked;
import java.nio.file.Path;

@NullMarked
public record LocatableConfigContainer<T extends ConfigurablePojo<T>>(
    Path location,
    T config
) {
}
