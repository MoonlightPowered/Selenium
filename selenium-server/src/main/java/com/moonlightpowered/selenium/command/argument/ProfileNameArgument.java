package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;


@NullMarked
public class ProfileNameArgument implements CustomArgumentType.Converted<String, String> {

    private static final DynamicCommandExceptionType ERROR_INVALID_NAME = new DynamicCommandExceptionType(name ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid name, only lowercase letters, numbers, '.', '-', '_' and '/' are allowed", name), NamedTextColor.RED))
    );
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(key ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("A combat profile named '%s' already exists", key), NamedTextColor.RED))
    );

    @Override
    public String convert(final String nativeType) throws CommandSyntaxException {
        final Optional<Key> key = SeleniumKey.tryParse(nativeType);
        if (key.isEmpty()) {
            throw ERROR_INVALID_NAME.create(nativeType);
        }
        if (CombatProfileLifecycle.contains(key.get())) {
            throw ERROR_ALREADY_EXISTS.create(key.get().asString());
        }
        return nativeType;
    }

    @Override
    public ArgumentType<String> getNativeType() {
        return StringArgumentType.greedyString(); // Names can contain '/', which the quotable string argument rejects
    }

}
