package com.moonlightpowered.selenium.configuration;

import com.moonlightpowered.selenium.configuration.serializer.CommentedYamlWriter;
import com.moonlightpowered.selenium.configuration.serializer.FloatSerializer;
import com.moonlightpowered.selenium.configuration.serializer.KeySerializer;
import io.papermc.paper.configuration.ConfigurationPart;
import io.papermc.paper.configuration.Configurations;
import io.papermc.paper.configuration.PaperConfigurations;
import io.papermc.paper.configuration.mapping.InnerClassFieldDiscoverer;
import io.papermc.paper.configuration.type.number.IntOr;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gamerules.GameRules;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.util.CheckedFunction;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import static io.leangen.geantyref.GenericTypeReflector.erase;

@NullMarked
public final class SeleniumConfigurations extends Configurations<SeleniumGlobalConfiguration, SeleniumWorldConfiguration> {

    static final String GLOBAL_CONFIG_FILE_NAME = "selenium-global.yml";
    static final String WORLD_DEFAULTS_CONFIG_FILE_NAME = "selenium-world-defaults.yml";
    static final String WORLD_CONFIG_FILE_NAME = "selenium-world.yml";

    private static final String GLOBAL_HEADER = """
        This is the global configuration file for Selenium.
        Configuration options in here apply to the whole server.""";

    private static final String WORLD_DEFAULTS_HEADER = """
        This is the world defaults configuration file for Selenium.
        Configuration options in here apply to all worlds, unless you specify overrides inside
        the world-specific config file inside each world folder.""";

    private static final Function<ContextMap, String> WORLD_HEADER = map -> String.format("""
        This is a world configuration file for Selenium.
        This file may start empty but can be filled with settings to override the ones in %s/%s

        World: %s""",
        PaperConfigurations.CONFIG_DIR,
        WORLD_DEFAULTS_CONFIG_FILE_NAME,
        map.require(WORLD_KEY)
    );

    private static @Nullable SeleniumConfigurations instance;

    private SeleniumConfigurations(final Path configDir) {
        super(configDir, SeleniumGlobalConfiguration.class, SeleniumWorldConfiguration.class, GLOBAL_CONFIG_FILE_NAME, WORLD_DEFAULTS_CONFIG_FILE_NAME, WORLD_CONFIG_FILE_NAME);
    }

    public static SeleniumConfigurations get() {
        final SeleniumConfigurations configurations = instance;
        if (configurations == null) {
            throw new IllegalStateException("Selenium configurations have not been set up yet");
        }
        return configurations;
    }

    public static SeleniumConfigurations setup(final Path configDir) {
        try {
            Files.createDirectories(configDir);
        } catch (final IOException e) {
            throw new RuntimeException("Could not create the configuration folder '" + configDir + "'", e);
        }
        final SeleniumConfigurations configurations = new SeleniumConfigurations(configDir);
        instance = configurations;
        return configurations;
    }

    public Path configDir() {
        return this.globalFolder;
    }

    @Override
    protected YamlConfigurationLoader.Builder createLoaderBuilder() {
        return YamlConfigurationLoader.builder()
            .indent(2)
            .nodeStyle(NodeStyle.BLOCK)
            .headerMode(HeaderMode.PRESET)
            .defaultOptions(options -> options.serializers(serializers -> serializers
                .register(KeySerializer.INSTANCE)
                .register(FloatSerializer.INSTANCE)
                .register(IntOr.Disabled.SERIALIZER)
            ));
    }

    @Override
    protected ObjectMapper.Factory.Builder createGlobalObjectMapperFactoryBuilder() {
        return super.createGlobalObjectMapperFactoryBuilder()
            .addDiscoverer(InnerClassFieldDiscoverer.globalConfig(List.of()));
    }

    @Override
    protected ObjectMapper.Factory.Builder createWorldObjectMapperFactoryBuilder(final ContextMap contextMap) {
        return super.createWorldObjectMapperFactoryBuilder(contextMap)
            .addDiscoverer(InnerClassFieldDiscoverer.globalConfig(List.of()));
    }

    @Override
    protected YamlConfigurationLoader.Builder createGlobalLoaderBuilder(final RegistryAccess registryAccess) {
        return super.createGlobalLoaderBuilder(registryAccess)
            .defaultOptions(options -> options.header(GLOBAL_HEADER));
    }

    @Override
    protected YamlConfigurationLoader.Builder createWorldConfigLoaderBuilder(final ContextMap contextMap) {
        return super.createWorldConfigLoaderBuilder(contextMap)
            .defaultOptions(options -> options.header(contextMap.require(WORLD_KEY).equals(WORLD_DEFAULTS_KEY) ? WORLD_DEFAULTS_HEADER : WORLD_HEADER.apply(contextMap)));
    }

    @Override
    protected boolean isConfigType(final Type type) {
        return ConfigurationPart.class.isAssignableFrom(erase(type));
    }

    @Override
    protected int globalConfigVersion() {
        return SeleniumGlobalConfiguration.CURRENT_VERSION;
    }

    @Override
    protected int worldConfigVersion() {
        return SeleniumWorldConfiguration.CURRENT_VERSION;
    }

    @Override
    public SeleniumGlobalConfiguration initializeGlobalConfiguration(final RegistryAccess registryAccess) throws ConfigurateException {
        final SeleniumGlobalConfiguration configuration = super.initializeGlobalConfiguration(registryAccess);
        SeleniumGlobalConfiguration.set(configuration);
        return configuration;
    }

    @Override
    protected SeleniumGlobalConfiguration initializeGlobalConfiguration(final RegistryAccess registryAccess, final CheckedFunction<ConfigurationNode, SeleniumGlobalConfiguration, SerializationException> creator) throws ConfigurateException {
        final SeleniumGlobalConfiguration configuration = super.initializeGlobalConfiguration(registryAccess, creator);
        this.rewriteWithComments(
            this.createGlobalLoaderBuilder(registryAccess).defaultOptions(this.applyFactory(this.createGlobalObjectMapperFactoryBuilder().build())),
            this.globalFolder.resolve(this.globalConfigFileName),
            this.globalConfigClass,
            GLOBAL_HEADER
        );
        return configuration;
    }

    @Override
    public void initializeWorldDefaultsConfiguration(final RegistryAccess registryAccess) throws ConfigurateException {
        super.initializeWorldDefaultsConfiguration(registryAccess);
        final ContextMap contextMap = this.createDefaultContextMap(registryAccess).put(FIRST_DEFAULT).build();
        this.rewriteWithComments(
            this.createWorldConfigLoaderBuilder(contextMap).defaultOptions(this.applyFactory(this.createWorldObjectMapperFactoryBuilder(contextMap).build())),
            this.globalFolder.resolve(this.defaultWorldConfigFileName),
            this.worldConfigClass,
            WORLD_DEFAULTS_HEADER
        );
    }

    // Workaround for configurate dropping node comments
    private <T> void rewriteWithComments(final YamlConfigurationLoader.Builder builder, final Path file, final Class<T> type, final String header) throws ConfigurateException {
        final YamlConfigurationLoader loader = builder.path(file).build();
        final CommentedConfigurationNode node = loader.load();
        node.set(type, node.require(type));
        try {
            CommentedYamlWriter.write(node, file, header);
        } catch (final IOException e) {
            throw new ConfigurateException(node, "Could not write '" + file + "'", e);
        }
    }

    private UnaryOperator<ConfigurationOptions> applyFactory(final ObjectMapper.Factory factory) {
        return options -> options.serializers(builder -> builder
            .register(this::isConfigType, factory.asTypeSerializer())
            .registerAnnotatedObjects(factory));
    }

    @Override
    public SeleniumWorldConfiguration createWorldConfig(final ContextMap contextMap) {
        final String levelKey = contextMap.require(WORLD_KEY).toString();
        try {
            return super.createWorldConfig(contextMap);
        } catch (final IOException exception) {
            throw new RuntimeException("Could not create the Selenium world config for " + levelKey, exception);
        }
    }

    public void reloadConfigs(final MinecraftServer server) {
        try {
            this.initializeGlobalConfiguration(server.registryAccess(), SeleniumConfigurations.reloader(this.globalConfigClass, SeleniumGlobalConfiguration.get()));
            this.initializeWorldDefaultsConfiguration(server.registryAccess());
            for (final ServerLevel level : server.getAllLevels()) {
                this.createWorldConfig(SeleniumConfigurations.createWorldContextMap(level), SeleniumConfigurations.reloader(this.worldConfigClass, level.seleniumConfig()));
            }
        } catch (final Exception ex) {
            throw new RuntimeException("Could not reload the Selenium configuration files", ex);
        }
    }

    private static <T> CheckedFunction<ConfigurationNode, T, SerializationException> reloader(final Class<T> type, final T instance) {
        return node -> {
            final ObjectMapper.Factory factory = (ObjectMapper.Factory) Objects.requireNonNull(node.options().serializers().get(type));
            final ObjectMapper.Mutable<T> mutable = (ObjectMapper.Mutable<T>) factory.get(type);
            mutable.load(instance, node);
            return instance;
        };
    }

    public static ContextMap createWorldContextMap(final ServerLevel level) {
        return SeleniumConfigurations.createWorldContextMap(level.getServer().storageSource.getDimensionPath(level.dimension()), level.dimension().identifier(), level.registryAccess(), level.getGameRules());
    }

    public static ContextMap createWorldContextMap(final Path dir, final Identifier worldKey, final RegistryAccess registryAccess, final GameRules gameRules) {
        return ContextMap.builder()
            .put(WORLD_DIRECTORY, dir)
            .put(WORLD_KEY, worldKey)
            .put(REGISTRY_ACCESS, registryAccess)
            .put(GAME_RULES, gameRules)
            .build();
    }

}
