package com.moonlightpowered.selenium.command.view;

import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileEditor;
import com.moonlightpowered.selenium.key.SeleniumKey;
import net.kyori.adventure.key.Key;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class ProfileClickCommands {
    private ProfileClickCommands() {
        throw new IllegalStateException();
    }

    private static final String PROFILE = "/selenium profile ";

    /**
     * Shortest form of a profile key the profile arguments resolve back to the same profile
     *
     * @param key profile key
     * @return argument
     */
    @SuppressWarnings("PatternValidation")
    public static String profile(final Key key) {
        // Values typed without a namespace are tried as minecraft:<value> first
        if (SeleniumKey.is(key) && !CombatProfileLifecycle.contains(Key.key(Key.MINECRAFT_NAMESPACE, key.value()))) {
            return key.value();
        }
        return key.asString();
    }

    public static String info(final Key key) {
        return ProfileClickCommands.PROFILE + "info " + ProfileClickCommands.profile(key);
    }

    public static String info(final Key key, final @Nullable String section) {
        return section == null ? ProfileClickCommands.info(key) : ProfileClickCommands.info(key) + " " + section;
    }

    public static String edit(final Key key, final String path) {
        return ProfileClickCommands.PROFILE + "edit " + ProfileClickCommands.profile(key) + " " + path;
    }

    public static String create() {
        return ProfileClickCommands.PROFILE + "create ";
    }

    public static String editBlockAdd(final Key key) {
        return ProfileClickCommands.edit(key, "blocks add ");
    }

    public static String editBlockRemove(final Key key, final String block) {
        return ProfileClickCommands.edit(key, "blocks " + AssistedBlocks.shortForm(block) + " remove");
    }

    public static String editBlockFlag(final Key key, final String block, final CombatProfileEditor.AssistedFlag flag) {
        return ProfileClickCommands.edit(key, "blocks " + AssistedBlocks.shortForm(block) + " " + AssistedBlocks.flagId(flag));
    }

}
