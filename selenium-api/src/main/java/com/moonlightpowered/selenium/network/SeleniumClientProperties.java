package com.moonlightpowered.selenium.network;

public interface SeleniumClientProperties {

    boolean enabled();

    static SeleniumClientProperties of(final boolean enabled) {
        record Impl(boolean enabled) implements SeleniumClientProperties {
        }
        return new Impl(enabled);
    }

}
