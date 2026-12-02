package com.moonlightpowered.selenium.permissions;

import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;

@NullMarked
public final class SeleniumPermission extends Permission {

    private static final String NODE_BASE_COMMAND = "bukkit.command.selenium";

    public static final SeleniumPermission COMMAND_BASE = SeleniumPermission.forCommand(null, "Selenium command", PermissionDefault.OP);
    public static final SeleniumPermission COMMAND_VERSION = SeleniumPermission.forCommand("version", "Check the server version", PermissionDefault.TRUE);
    public static final SeleniumPermission COMMAND_RELOAD = SeleniumPermission.forCommand("reload", "Reload configurations", PermissionDefault.OP);
    public static final SeleniumPermission COMMAND_PROFILE_VIEW = SeleniumPermission.forCommand("profile.view", "View combat profiles", PermissionDefault.TRUE);
    public static final SeleniumPermission COMMAND_PROFILE_MANAGE = SeleniumPermission.forCommand("profile.manage", "Create, edit, delete and reload combat profiles", PermissionDefault.OP);
    public static final SeleniumPermission COMMAND_PROFILE_ASSIGN = SeleniumPermission.forCommand("profile.assign", "Assign combat profiles to entities", PermissionDefault.OP);

    private SeleniumPermission(final String name, final String description, final PermissionDefault permissionDefault) {
        super(name, description, permissionDefault);
    }

    private static SeleniumPermission forCommand(final @Nullable String name, final String description, final PermissionDefault permissionDefault) {
        final String fullName = name == null || name.isBlank() ? NODE_BASE_COMMAND : (NODE_BASE_COMMAND + "." + name);
        return new SeleniumPermission(fullName, description, permissionDefault);
    }

}
