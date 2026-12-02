package com.moonlightpowered.selenium.command.argument;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.moonlightpowered.selenium.combat.CombatProfileLifecycle;
import com.moonlightpowered.selenium.command.SeleniumMessages;
import com.moonlightpowered.selenium.key.SeleniumKey;
import io.papermc.paper.command.brigadier.MessageComponentSerializer;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.CustomArgumentType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import java.util.Optional;


@NullMarked
public class ProfileNameArgument implements CustomArgumentType.Converted<String, Key> {

    private static final DynamicCommandExceptionType ERROR_INVALID_NAME = new DynamicCommandExceptionType(name ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' is not a valid name, only lowercase letters, numbers, '.', '-', '_' and '/' are allowed", name), SeleniumMessages.ERROR))
    );
    private static final DynamicCommandExceptionType ERROR_NAMESPACE = new DynamicCommandExceptionType(name ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("'%s' can't use a namespace, configured profiles always use '%s'", name, SeleniumKey.NAMESPACE), SeleniumMessages.ERROR))
    );
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(key ->
        MessageComponentSerializer.message().serialize(Component.text(String.format("A combat profile named '%s' already exists", key), SeleniumMessages.ERROR))
    );

    @Override
    public String convert(final Key nativeType) throws CommandSyntaxException {
        if (!nativeType.namespace().equals(Key.MINECRAFT_NAMESPACE) && !SeleniumKey.is(nativeType)) {
            throw ERROR_NAMESPACE.create(nativeType.asString());
        }
        final String name = nativeType.value();
        final Optional<Key> key = SeleniumKey.tryParse(name);
        if (key.isEmpty()) {
            throw ERROR_INVALID_NAME.create(name);
        }
        if (CombatProfileLifecycle.contains(key.get())) {
            throw ERROR_ALREADY_EXISTS.create(key.get().asString());
        }
        return name;
    }

    @Override
    public ArgumentType<Key> getNativeType() {
        return ArgumentTypes.key();
    }

}
