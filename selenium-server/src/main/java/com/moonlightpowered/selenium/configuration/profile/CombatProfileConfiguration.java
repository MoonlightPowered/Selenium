package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.SeleniumCombatProfile;
import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.DetailedKnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackSource;
import com.moonlightpowered.selenium.combat.knockback.SeleniumKnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileType;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.serializer.FloatSerializer;
import io.papermc.paper.configuration.type.number.DoubleOr;
import io.papermc.paper.configuration.type.number.IntOr;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.geysermc.configurate.yaml.BlankLineStyle;
import org.geysermc.configurate.yaml.NodeStyle;
import org.geysermc.configurate.yaml.YamlConfigurationLoader;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.ConfigurationOptions;
import org.spongepowered.configurate.loader.HeaderMode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.PostProcess;
import org.spongepowered.configurate.serialize.SerializationException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@NullMarked
public final class CombatProfileConfiguration<A extends KnockbackAttributes> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileConfiguration.class);
    private static final ObjectMapper.Factory MAPPER = ObjectMapper.factory();
    private static final YamlConfigurationLoader NODES = CombatProfileConfiguration.loader().build();

    public static final int CURRENT_VERSION = 1;

    private static final String HEADER = """
        This is a combat profile configuration file for Selenium.
        There's a lot to configure which gives you full control about how combat will behave for players using this profile.""";

    private final CombatType<A> type;

    public int version = CURRENT_VERSION;
    public final Details details = new Details();
    public final General general = new General();
    public final A knockback;
    public final Knockback rules = new Knockback();
    public final Map<KnockbackSource, Impact> impact = new EnumMap<>(KnockbackSource.class);
    public final Map<KnockbackSource, A> impactAttributes = new EnumMap<>(KnockbackSource.class);
    public final Projectiles projectiles = new Projectiles();
    public final Pearls pearls = new Pearls();
    public final Exhaustion exhaustion = new Exhaustion();

    private CombatProfileConfiguration(final CombatType<A> type, final CombatProfile seed, final KnockbackProfile<? extends A> knockback, final String displayName) {
        this.type = type;

        this.details.displayName = displayName;

        final A melee = knockback.attributes(KnockbackSource.MELEE);
        this.knockback = type.toSection(melee);
        this.rules.resetSprint = knockback.resetsSprint();
        this.rules.attackSlowdown = knockback.attackSlowdown();
        this.rules.sprintExtraPower = knockback.sprintExtraPower();
        this.rules.enchantmentFriction = knockback.enchantmentFriction();
        for (final KnockbackSource source : KnockbackSource.values()) {
            if (source == KnockbackSource.MELEE) {
                continue;
            }
            final A attributes = knockback.attributes(source);
            final Impact impact = new Impact();
            impact.enabled = !CombatProfileConfiguration.sameAttributes(melee, attributes);
            this.impact.put(source, impact);
            this.impactAttributes.put(source, type.toSection(attributes));
        }

        this.projectiles.inheritShooterVelocity = seed.projectile().inheritShooterVelocity();
        for (final ProjectileType projectileType : ProjectileType.values()) {
            this.projectiles.get(projectileType).set(seed.projectile().attributes(projectileType));
        }

        final PearlProfile pearl = seed.pearl();
        this.pearls.spawnEndermites = pearl.spawnsEndermites();
        this.pearls.allowClippingIntoBlocks = pearl.allowsClippingIntoBlocks();
        this.pearls.allowCrawlLandings = pearl.allowsCrawlLandings();
        this.pearls.keepVelocityAfterTeleport = pearl.keepsVelocityAfterTeleport();
        this.pearls.throwerDamage = pearl.throwerDamage();
        this.pearls.hitEntityDamage = pearl.hitEntityDamage();
        this.pearls.chainTeleport.enabled = pearl.allowsChainTeleport();
        this.pearls.chainTeleport.maxDistance = pearl.chainTeleportMaxDistance();
        this.pearls.chainTeleport.maxDrop = new IntOr.Disabled(pearl.chainTeleportMaxDrop());
        this.pearls.chainTeleport.maxThrowerDistance = new DoubleOr.Disabled(pearl.chainTeleportMaxThrowerDistance());
        this.pearls.chainTeleport.landing = pearl.chainTeleportLanding();
        if (!pearl.assistedBlocks().isEmpty() || !pearl.assistedTags().isEmpty()) {
            final List<AssistedBlock> entries = new ArrayList<>();
            pearl.assistedBlocks().forEach(block -> entries.add(new AssistedBlock(block.key().asString(), block)));
            pearl.assistedTags().forEach(tag -> entries.add(new AssistedBlock("#" + tag.key().asString(), tag)));
            this.pearls.assistedBlocks = entries;
        }

        final ExhaustionProfile exhaustion = seed.exhaustion();
        this.exhaustion.attack = exhaustion.attack();
        this.exhaustion.damage = exhaustion.damage();
        this.exhaustion.jump = exhaustion.jump();
        this.exhaustion.sprintJump = exhaustion.sprintJump();
        this.exhaustion.sprint = exhaustion.sprint();
        this.exhaustion.walk = exhaustion.walk();
        this.exhaustion.swim = exhaustion.swim();
        this.exhaustion.hunger = exhaustion.hunger();

        this.general.criticalDamageMultiplier = seed.criticalDamageMultiplier();
        this.general.allowSprintCriticalHits = seed.allowsSprintCriticalHits();
        this.general.playAttackSounds = seed.playsAttackSounds();
        this.general.invulnerabilityTicks = seed.invulnerabilityTicks();
        this.general.ignoreZeroDamageHits = seed.ignoresZeroDamageHits();
        this.general.maxFireTicksPerContact = seed.maxFireTicksPerContact();
        this.general.movement.jumpResetsVerticalVelocity = seed.jumpResetsVerticalVelocity();
        this.general.movement.ascentResetsFallDistance = seed.ascentResetsFallDistance();
        this.general.movement.negligibleMovementThreshold = seed.negligibleMovementThreshold();
        this.general.regeneration.saturationBoost = seed.hasSaturationBoost();
        this.general.regeneration.exhaustion = seed.regenerationExhaustion();
        this.general.items.allowOffhand = seed.allowsOffhand();
        this.general.items.allowAttributeSwapping = seed.allowsAttributeSwapping();
    }

    /**
     * Configuration a fresh file of the given type is seeded with
     *
     * @param type combat type
     * @param displayName display name to write into the details section
     * @param <A> attributes of the type
     * @return configuration
     */
    public static <A extends KnockbackAttributes> CombatProfileConfiguration<A> defaults(final CombatType<A> type, final String displayName) {
        return new CombatProfileConfiguration<>(type, type.defaults(), type.defaultKnockback(), displayName);
    }

    public static CombatProfileConfiguration<?> of(final CombatProfile profile) {
        final String displayName = MiniMessage.miniMessage().serialize(profile.displayName());
        final Optional<CombatType<?>> type = CombatType.byFormula(profile.knockback().formula());
        final CombatProfileConfiguration<?> configuration;
        if (type.isPresent()) {
            configuration = CombatProfileConfiguration.seeded(type.get(), profile, displayName);
        } else {
            final KnockbackProfile<? extends KnockbackAttributes> knockback = profile.knockback();
            configuration = new CombatProfileConfiguration<>(CombatType.LEGACY, profile, knockback, displayName);
        }
        if (profile.pearl().assistedBlocks().isEmpty() && profile.pearl().assistedTags().isEmpty()) {
            configuration.pearls.assistedBlocks = new ArrayList<>();
        }
        return configuration;
    }

    @SuppressWarnings("unchecked")
    private static <A extends KnockbackAttributes> CombatProfileConfiguration<A> seeded(final CombatType<A> type, final CombatProfile profile, final String displayName) {
        final KnockbackProfile<A> knockback = (KnockbackProfile<A>) profile.knockback(); // Picked by formula, the profile uses this type's attributes
        return new CombatProfileConfiguration<>(type, profile, knockback, displayName);
    }

    private static boolean sameAttributes(final KnockbackAttributes first, final KnockbackAttributes second) {
        if (first == second || first.equals(second)) {
            return true;
        }
        final boolean sameBase = first.horizontal() == second.horizontal()
            && first.vertical() == second.vertical()
            && first.verticalLimit() == second.verticalLimit()
            && first.horizontalFriction() == second.horizontalFriction()
            && first.verticalFriction() == second.verticalFriction()
            && first.extraHorizontal() == second.extraHorizontal()
            && first.extraVertical() == second.extraVertical();
        if (sameBase && first instanceof final DetailedKnockbackAttributes firstDetailed && second instanceof final DetailedKnockbackAttributes secondDetailed) {
            return firstDetailed.groundHorizontal() == secondDetailed.groundHorizontal()
                && firstDetailed.groundVertical() == secondDetailed.groundVertical()
                && firstDetailed.sprintHorizontal() == secondDetailed.sprintHorizontal()
                && firstDetailed.sprintVertical() == secondDetailed.sprintVertical();
        }
        return sameBase;
    }

    private static ConfigurationOptions options(final ConfigurationOptions options) {
        return options.header(HEADER).serializers(serializers -> serializers
            .register(FloatSerializer.INSTANCE)
            .register(IntOr.Disabled.SERIALIZER)
            .register(DoubleOr.Disabled.SERIALIZER)
            .registerAnnotatedObjects(MAPPER));
    }

    public static CommentedConfigurationNode read(final Path file) throws ConfigurateException {
        return CombatProfileConfiguration.loader().path(file).build().load();
    }

    private static YamlConfigurationLoader.Builder loader() {
        return YamlConfigurationLoader.builder()
            .indent(2)
            .nodeStyle(NodeStyle.BLOCK)
            .headerMode(HeaderMode.PRESET)
            .commentsEnabled(true)
            .blankLineStyle(BlankLineStyle.ROOT_CHILDREN)
            .defaultOptions(CombatProfileConfiguration::options);
    }

    public static <A extends KnockbackAttributes> CombatProfileConfiguration<A> load(final CombatType<A> type, final Key key, final ConfigurationNode root) throws SerializationException {
        final CombatProfileConfiguration<A> configuration = CombatProfileConfiguration.fromNode(type, key, root);
        if (configuration.version != CURRENT_VERSION) {
            LOGGER.warn("Combat profile '{}' uses format version {}, but the current version is {}", key.asString(), configuration.version, CURRENT_VERSION);
        }
        return configuration;
    }

    /**
     * Same as {@link #load(CombatType, Key, ConfigurationNode)} without the version warning
     */
    static <A extends KnockbackAttributes> CombatProfileConfiguration<A> fromNode(final CombatType<A> type, final Key key, final ConfigurationNode root) throws SerializationException {
        final CombatProfileConfiguration<A> configuration = CombatProfileConfiguration.defaults(type, key.value());
        configuration.load(root);
        return configuration;
    }

    public static void write(final ConfigurationNode root, final Path file) throws ConfigurateException {
        try {
            Files.createDirectories(file.getParent());
        } catch (final IOException e) {
            throw new ConfigurateException(root, "Could not write '" + file + "'", e);
        }
        for (final ConfigurationNode child : root.childrenMap().values()) {
            if (child instanceof final CommentedConfigurationNode commented && HEADER.equals(commented.comment())) {
                commented.comment(null);
            }
            break;
        }
        CombatProfileConfiguration.loader().path(file).build().save(root);
    }

    public CommentedConfigurationNode save() throws SerializationException {
        final CommentedConfigurationNode root = NODES.createNode();
        this.mapSections(root);
        return root;
    }

    private void load(final ConfigurationNode root) throws SerializationException {
        final ConfigurationNode version = root.node(Configuration.VERSION_FIELD);
        if (version.virtual()) {
            version.set(CURRENT_VERSION);
        }
        this.version = version.getInt(CURRENT_VERSION);
        this.mapSections(root);
    }

    private void mapSections(final ConfigurationNode root) throws SerializationException {
        CombatProfileConfiguration.map(this.details, root.node("details"));
        CombatProfileConfiguration.map(this.general, root.node("general"));
        CombatProfileConfiguration.map(this.exhaustion, root.node("exhaustion"));

        final ConfigurationNode knockback = root.node("knockback");
        CombatProfileConfiguration.map(this.knockback, knockback);
        CombatProfileConfiguration.map(this.rules, knockback);

        final ConfigurationNode impact = root.node("impact");
        for (final Map.Entry<KnockbackSource, Impact> entry : this.impact.entrySet()) {
            final ConfigurationNode node = impact.node(CombatProfileConfiguration.id(entry.getKey()));
            CombatProfileConfiguration.map(entry.getValue(), node);
            CombatProfileConfiguration.map(this.impactAttributes.get(entry.getKey()), node);
        }

        CombatProfileConfiguration.map(this.projectiles, root.node("projectiles"));
        CombatProfileConfiguration.map(this.pearls, root.node("pearls"));
    }

    @SuppressWarnings("unchecked")
    private static <T> void map(final T instance, final ConfigurationNode node) throws SerializationException {
        final ObjectMapper.Mutable<T> mapper = (ObjectMapper.Mutable<T>) MAPPER.get((Class<T>) instance.getClass());
        mapper.load(instance, node);
        mapper.save(instance, node);
    }

    static String id(final Enum<?> constant) {
        return constant.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }

    public SeleniumCombatProfile toProfile(final Key key) {
        final SeleniumKnockbackProfile.Builder<A> knockback = new SeleniumKnockbackProfile.Builder<>(this.type.formula())
            .attributes(this.knockback)
            .resetsSprint(this.rules.resetSprint)
            .attackSlowdown(this.rules.attackSlowdown)
            .sprintExtraPower(this.rules.sprintExtraPower)
            .enchantmentFriction(this.rules.enchantmentFriction);
        this.impact.forEach((source, impact) -> {
            if (impact.enabled) {
                knockback.attributes(source, this.impactAttributes.get(source));
            }
        });

        final SeleniumCombatProfile.Builder builder = new SeleniumCombatProfile.Builder(key)
            .displayName(this.details.displayName.isBlank() ? Component.text(key.asString()) : MiniMessage.miniMessage().deserialize(this.details.displayName))
            .knockback(knockback.build())
            .inheritShooterVelocity(this.projectiles.inheritShooterVelocity)
            .pearl(this.pearls::apply)
            .exhaustion(this.exhaustion::apply)
            .criticalDamageMultiplier(this.general.criticalDamageMultiplier)
            .allowsSprintCriticalHits(this.general.allowSprintCriticalHits)
            .playsAttackSounds(this.general.playAttackSounds)
            .invulnerabilityTicks(this.general.invulnerabilityTicks)
            .ignoresZeroDamageHits(this.general.ignoreZeroDamageHits)
            .maxFireTicksPerContact(this.general.maxFireTicksPerContact)
            .jumpResetsVerticalVelocity(this.general.movement.jumpResetsVerticalVelocity)
            .ascentResetsFallDistance(this.general.movement.ascentResetsFallDistance)
            .negligibleMovementThreshold(this.general.movement.negligibleMovementThreshold)
            .hasSaturationBoost(this.general.regeneration.saturationBoost)
            .regenerationExhaustion(this.general.regeneration.exhaustion)
            .allowsOffhand(this.general.items.allowOffhand)
            .allowsAttributeSwapping(this.general.items.allowAttributeSwapping);
        for (final ProjectileType projectileType : ProjectileType.values()) {
            builder.projectile(projectileType, this.projectiles.get(projectileType).toAttributes());
        }
        return builder.build();
    }

    @ConfigSerializable
    public static final class Details {

        @Comment("Name shown in menus and commands, supports MiniMessage formatting")
        public String displayName = "Unnamed";

    }

    @ConfigSerializable
    public static final class General {

        @Comment("Damage multiplier applied when landing a critical hit")
        public float criticalDamageMultiplier = 1.5F;

        @Comment("Should players be able to land critical hits while sprinting")
        public boolean allowSprintCriticalHits = true;

        @Comment("Should attacks play the sweep, crit, strong and weak attack sounds")
        public boolean playAttackSounds = false;

        @Comment("Ticks an entity can't be damaged again after being hit")
        public int invulnerabilityTicks = 20;

        @Comment("Should hits that deal no damage be ignored completely, without hurt animation or knockback")
        public boolean ignoreZeroDamageHits = false;

        @Comment("Fire ticks added when in contact with fire, randomly between 1 and this value")
        public int maxFireTicksPerContact = 1;

        public Movement movement = new Movement();

        public Regeneration regeneration = new Regeneration();

        public Items items = new Items();

        @PostProcess
        private void postProcess() {
            if (this.maxFireTicksPerContact < 1) {
                LOGGER.error("The config entry 'general.max-fire-ticks-per-contact' is {}, but it must be at least 1. Using 1...", this.maxFireTicksPerContact);
                this.maxFireTicksPerContact = 1;
            }
        }

    }

    @ConfigSerializable
    public static final class Exhaustion {

        @Comment("Exhaustion players get when attacking an entity")
        public float attack = 0.3F;

        @Comment("""
            Multiplier applied to the exhaustion of a damage type when taking damage
            Damage sources use 0.1 for every source that damages armor""")
        public float damage = 3.0F;

        @Comment("Exhaustion players get when jumping without sprinting")
        public float jump = 0.2F;

        @Comment("Exhaustion players get when jumping while sprinting")
        public float sprintJump = 0.8F;

        @Comment("Exhaustion players get while sprinting")
        public float sprint = 0.099999994F;

        @Comment("Exhaustion players get while walking or crouching")
        public float walk = 0.01F;

        @Comment("Exhaustion players get while swimming")
        public float swim = 0.015F;

        @Comment("Exhaustion players get per level of the hunger effect")
        public float hunger = 0.025F;

        void apply(final ExhaustionProfile.Builder builder) {
            builder.attack(this.attack)
                .damage(this.damage)
                .jump(this.jump)
                .sprintJump(this.sprintJump)
                .sprint(this.sprint)
                .walk(this.walk)
                .swim(this.swim)
                .hunger(this.hunger);
        }

    }

    @ConfigSerializable
    public static final class Knockback {

        @Comment("Should the attacker stop sprinting after landing a hit")
        public boolean resetSprint = true;

        @Comment("""
            Multiplier applied to the attacker's horizontal velocity after landing a hit with extra knockback
            Use 1 to keep the velocity as it was""")
        public double attackSlowdown = 0.6;

        @Comment("""
            Extra knockback power added when landing a hit while sprinting
            It's added on top of the extra knockback power of the Knockback enchantment""")
        public double sprintExtraPower = 1.0;

        @Comment("Divisor applied to the extra knockback power of the Knockback enchantment")
        public double enchantmentFriction = 1.0;

    }

    @ConfigSerializable
    public static final class Impact {

        @Comment("When disabled, hits from this source use the values of the knockback section")
        public boolean enabled = false;

    }

    @ConfigSerializable
    public static final class Projectiles {

        @Comment("Should projectiles add the shooter's velocity to their own, this makes bow boosting easier")
        public boolean inheritShooterVelocity = false;

        public Projectile arrow = new Projectile();
        public Projectile spectralArrow = new Projectile();
        public Projectile trident = new Projectile();
        public Projectile thrownPotion = new Projectile();
        public Projectile snowball = new Projectile();
        public Projectile egg = new Projectile();
        public Projectile enderpearl = new Projectile();
        public Projectile experienceBottle = new Projectile();
        public Projectile fishingHook = new Projectile();

        public Projectile get(final ProjectileType type) {
            return switch (type) {
                case ARROW -> this.arrow;
                case SPECTRAL_ARROW -> this.spectralArrow;
                case TRIDENT -> this.trident;
                case THROWN_POTION -> this.thrownPotion;
                case SNOWBALL -> this.snowball;
                case EGG -> this.egg;
                case ENDERPEARL -> this.enderpearl;
                case EXPERIENCE_BOTTLE -> this.experienceBottle;
                case FISHING_HOOK -> this.fishingHook;
            };
        }

    }

    @ConfigSerializable
    public static final class Projectile {

        @Comment("Launch speed, for bows this is multiplied by how far the bow was drawn")
        public float launchSpeed;

        @Comment("Downward velocity added every tick")
        public double gravity;

        @Comment("Velocity multiplier applied every tick while in the air")
        public float airInertia;

        @Comment("Velocity multiplier applied every tick while in water")
        public float waterInertia;

        @Comment("""
            Horizontal offset applied when launching
            Fishing hooks use it as a spawn position offset, other projectiles as a rotation offset in degrees""")
        public float horizontalOffset;

        @Comment("""
            Vertical offset applied when launching
            Fishing hooks use it as a spawn position offset, other projectiles as a pitch offset in degrees""")
        public float verticalOffset;

        @Comment("Random spread applied to the launch direction, 0 is perfectly accurate")
        public float uncertainty;

        void set(final ProjectileAttributes attributes) {
            this.launchSpeed = attributes.launchSpeed();
            this.gravity = attributes.gravity();
            this.airInertia = attributes.airInertia();
            this.waterInertia = attributes.waterInertia();
            this.horizontalOffset = attributes.horizontalOffset();
            this.verticalOffset = attributes.verticalOffset();
            this.uncertainty = attributes.uncertainty();
        }

        ProjectileAttributes toAttributes() {
            return ProjectileAttributes.of(this.launchSpeed, this.gravity, this.airInertia, this.waterInertia, this.horizontalOffset, this.verticalOffset, this.uncertainty);
        }

    }

    @ConfigSerializable
    public static final class Pearls {

        @Comment("Should pearls have a chance to spawn an endermite when landing")
        public boolean spawnEndermites = true;

        @Comment("Should pearls be able to teleport players partially inside blocks")
        public boolean allowClippingIntoBlocks = true;

        @Comment("Should pearls be able to teleport players into spaces where they only fit crouching or crawling")
        public boolean allowCrawlLandings = false;

        @Comment("Should players keep their velocity after being teleported")
        public boolean keepVelocityAfterTeleport = false;

        @Comment("Damage dealt to the thrower when the pearl lands")
        public float throwerDamage = 5.0F;

        @Comment("Damage dealt to the entity hit by the pearl")
        public float hitEntityDamage = 0.0F;

        public ChainTeleport chainTeleport = new ChainTeleport();

        @Comment("""
            Blocks that can assist pearl teleports
            Use '<namespace>:<block>' for blocks and '#<namespace>:<tag>' for block tags""")
        public List<AssistedBlock> assistedBlocks = List.of(
            new AssistedBlock("minecraft:enchanting_table", false, false, false),
            new AssistedBlock("minecraft:chest", false, false, false),
            new AssistedBlock("#minecraft:stairs", false, false, false),
            new AssistedBlock("#minecraft:slabs", false, false, false),
            new AssistedBlock("#selenium:glass", false, false, false)
        );

        void apply(final PearlProfile.Builder builder) {
            final List<PearlAssistedBlock> blocks = new ArrayList<>();
            final List<PearlAssistedBlock> tags = new ArrayList<>();
            for (final AssistedBlock entry : this.assistedBlocks) {
                final boolean isTag = AssistedBlock.isTag(entry.block);
                final Optional<Identifier> parsed = AssistedBlock.identifier(entry.block);
                if (parsed.isEmpty()) {
                    LOGGER.error("The key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", entry.block);
                    continue;
                }
                final Identifier identifier = parsed.get();

                if (!AssistedBlock.exists(identifier, isTag)) {
                    LOGGER.warn("No {} exists under the key '{}'", isTag ? "tag" : "block", entry.block);
                    continue;
                }

                (isTag ? tags : blocks).add(PearlAssistedBlock.of(
                    PaperAdventure.asAdventure(identifier),
                    entry.interactableWhileHoldingPearl,
                    entry.chainTeleport,
                    entry.allowDiagonalClipping
                ));
            }

            builder.spawnsEndermites(this.spawnEndermites)
                .allowsClippingIntoBlocks(this.allowClippingIntoBlocks)
                .allowsCrawlLandings(this.allowCrawlLandings)
                .keepsVelocityAfterTeleport(this.keepVelocityAfterTeleport)
                .throwerDamage(this.throwerDamage)
                .hitEntityDamage(this.hitEntityDamage)
                .allowsChainTeleport(this.chainTeleport.enabled)
                .chainTeleportMaxDistance(this.chainTeleport.maxDistance)
                .chainTeleportLanding(this.chainTeleport.landing)
                .assistedBlocks(blocks)
                .assistedTags(tags);
            this.chainTeleport.maxDrop.value().ifPresentOrElse(builder::chainTeleportMaxDrop, builder::chainTeleportRequiresFloor);
            this.chainTeleport.maxThrowerDistance.value().ifPresentOrElse(builder::chainTeleportMaxThrowerDistance, builder::chainTeleportIgnoresThrowerDistance);
        }

    }

    @ConfigSerializable
    public static final class ChainTeleport {

        @Comment("Should teleports be chained when hitting an assisted block")
        public boolean enabled = false;

        @Comment("Maximum distance in blocks a teleport can be chained")
        public int maxDistance = 3;

        @Comment("Maximum distance in blocks a teleport is lowered to reach a floor, requires a floor when disabled")
        public IntOr.Disabled maxDrop = IntOr.Disabled.DISABLED;

        @Comment("Maximum distance in blocks between the thrower and the assisted block, ignores the distance when disabled")
        public DoubleOr.Disabled maxThrowerDistance = DoubleOr.Disabled.DISABLED;

        @Comment("""
            Where a chained teleport places the player
            INSIDE_BLOCK: inside the last assisted block of the chain, clipping into blocks
            BEYOND_BLOCK: past the last assisted block, clipping into blocks
            BEYOND_BLOCK_UNOBSTRUCTED: past the last assisted block, only if the player fits there""")
        public PearlProfile.ChainLanding landing = PearlProfile.ChainLanding.BEYOND_BLOCK_UNOBSTRUCTED;

        @PostProcess
        private void postProcess() {
            if (this.maxDistance < 1) {
                LOGGER.error("The config entry 'pearls.chain-teleport.max-distance' is {}, but it must be at least 1. Using 1...", this.maxDistance);
                this.maxDistance = 1;
            }
        }

    }

    @ConfigSerializable
    public static final class AssistedBlock {

        @Comment("Block or block tag")
        public String block = "";

        @Comment("Can the block be interacted with while holding a pearl")
        public boolean interactableWhileHoldingPearl;

        @Comment("Can the block pass the teleport destination to its opposite side when hit")
        public boolean chainTeleport;

        @Comment("Should the block be excluded from clipping prevention when teleporting diagonally")
        public boolean allowDiagonalClipping;

        @SuppressWarnings("unused")
        private AssistedBlock() {
        }

        AssistedBlock(final String block, final boolean interactableWhileHoldingPearl, final boolean chainTeleport, final boolean allowDiagonalClipping) {
            this.block = block;
            this.interactableWhileHoldingPearl = interactableWhileHoldingPearl;
            this.chainTeleport = chainTeleport;
            this.allowDiagonalClipping = allowDiagonalClipping;
        }

        AssistedBlock(final String block, final PearlAssistedBlock assisted) {
            this(block, assisted.allowsInteraction(), assisted.allowsChainTeleport(), assisted.allowsClipDiagonally());
        }

        public static boolean isTag(final String block) {
            return block.startsWith("#");
        }

        public static Optional<Identifier> identifier(final String block) {
            return Optional.ofNullable(Identifier.tryParse(AssistedBlock.isTag(block) ? block.substring(1) : block));
        }

        public static boolean exists(final Identifier identifier, final boolean tag) {
            return tag
                ? BuiltInRegistries.BLOCK.get(TagKey.create(Registries.BLOCK, identifier)).isPresent()
                : BuiltInRegistries.BLOCK.get(ResourceKey.create(Registries.BLOCK, identifier)).isPresent();
        }

    }

    @ConfigSerializable
    public static final class Movement {

        @Comment("""
            Should jumping set the vertical velocity to the jump velocity, even if it was higher before
            When disabled, jumping right after being knocked back keeps the higher velocity""")
        public boolean jumpResetsVerticalVelocity = true;

        @Comment("""
            Should moving upwards reset the fall distance
            When disabled, fall damage counts from the highest point reached, even after being lifted back up mid-fall""")
        public boolean ascentResetsFallDistance = false;

        @Comment("Velocity per axis below which movement is considered negligible and gets reset to 0")
        public double negligibleMovementThreshold = 0.005;

    }

    @ConfigSerializable
    public static final class Regeneration {

        @Comment("Should players regenerate health faster while their hunger bar is full and they have saturation")
        public boolean saturationBoost = false;

        @Comment("Exhaustion players get when naturally regenerating health")
        public float exhaustion = 3.0F;

    }

    @ConfigSerializable
    public static final class Items {

        @Comment("Should players be able to use their offhand")
        public boolean allowOffhand = false;

        @Comment("""
            Should players be able to swap attributes between items
            Hitting right after switching items uses the attributes of the previous item (MC-28289)""")
        public boolean allowAttributeSwapping = true;

    }

}
