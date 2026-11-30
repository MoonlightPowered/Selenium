package com.moonlightpowered.selenium.configuration.profile;

import com.moonlightpowered.selenium.combat.CombatProfile;
import com.moonlightpowered.selenium.combat.CombatType;
import com.moonlightpowered.selenium.combat.SeleniumCombatProfile;
import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackSource;
import com.moonlightpowered.selenium.combat.knockback.SeleniumKnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlAssistedBlock;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileAttributes;
import com.moonlightpowered.selenium.combat.projectile.ProjectileType;
import com.moonlightpowered.selenium.configuration.serializer.CommentedYamlWriter;
import com.moonlightpowered.selenium.configuration.serializer.FloatSerializer;
import io.papermc.paper.adventure.PaperAdventure;
import io.papermc.paper.configuration.Configuration;
import io.papermc.paper.configuration.type.number.IntOr;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import org.jspecify.annotations.NullMarked;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.ObjectMapper;
import org.spongepowered.configurate.objectmapping.meta.Comment;
import org.spongepowered.configurate.objectmapping.meta.PostProcess;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.OptionalInt;

@NullMarked
public final class CombatProfileConfiguration<A extends KnockbackAttributes> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CombatProfileConfiguration.class);
    private static final ObjectMapper.Factory MAPPER = ObjectMapper.factory();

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

    private CombatProfileConfiguration(final CombatType<A> type, final String displayName) {
        this.type = type;
        final CombatProfile defaults = type.defaults();
        final KnockbackProfile<A> knockback = type.defaultKnockback();

        this.details.displayName = displayName;

        this.knockback = type.toSection(knockback.attributes(KnockbackSource.MELEE));
        this.rules.resetSprint = knockback.resetsSprint();
        this.rules.attackerSlowdown = knockback.attackerSlowdown();
        this.rules.sprintExtraPower = knockback.sprintExtraPower();
        this.rules.enchantmentFriction = knockback.enchantmentFriction();
        for (final KnockbackSource source : KnockbackSource.values()) {
            if (source == KnockbackSource.MELEE) {
                continue;
            }
            this.impact.put(source, new Impact());
            this.impactAttributes.put(source, type.toSection(knockback.attributes(source)));
        }

        this.projectiles.inheritShooterVelocity = defaults.projectile().inheritShooterVelocity();
        for (final ProjectileType projectileType : ProjectileType.values()) {
            this.projectiles.get(projectileType).set(defaults.projectile().attributes(projectileType));
        }

        final PearlProfile pearl = defaults.pearl();
        this.pearls.spawnEndermites = pearl.spawnsEndermites();
        this.pearls.allowClippingIntoBlocks = pearl.allowsClippingIntoBlocks();
        this.pearls.keepVelocityAfterTeleport = pearl.keepsVelocityAfterTeleport();
        this.pearls.throwerDamage = pearl.throwerDamage();
        this.pearls.hitEntityDamage = pearl.hitEntityDamage();
        this.pearls.chainTeleportMaxDistance = Pearls.chainDistance(pearl.chainTeleportMaxDistance());
        if (!pearl.assistedBlocks().isEmpty() || !pearl.assistedTags().isEmpty()) {
            final List<AssistedBlock> entries = new ArrayList<>();
            pearl.assistedBlocks().forEach(block -> entries.add(new AssistedBlock(block.key().asString(), block)));
            pearl.assistedTags().forEach(tag -> entries.add(new AssistedBlock("#" + tag.key().asString(), tag)));
            this.pearls.assistedBlocks = entries;
        }

        this.exhaustion.attack = defaults.exhaustion().attack();
        this.exhaustion.damage = defaults.exhaustion().damage();
        this.exhaustion.jump = defaults.exhaustion().jump();
        this.exhaustion.sprintJump = defaults.exhaustion().sprintJump();
        this.exhaustion.sprint = defaults.exhaustion().sprint();
        this.exhaustion.walk = defaults.exhaustion().walk();
        this.exhaustion.swim = defaults.exhaustion().swim();
        this.exhaustion.hunger = defaults.exhaustion().hunger();

        this.general.criticalDamageMultiplier = defaults.criticalDamageMultiplier();
        this.general.allowSprintCriticalHits = defaults.allowsSprintCriticalHits();
        this.general.playAttackSounds = defaults.playsAttackSounds();
        this.general.invulnerabilityTicks = defaults.invulnerabilityTicks();
        this.general.ignoreZeroDamageHits = defaults.ignoresZeroDamageHits();
        this.general.maxFireTicksPerContact = defaults.maxFireTicksPerContact();
        this.general.movement.jumpResetsVerticalVelocity = defaults.jumpResetsVerticalVelocity();
        this.general.movement.negligibleMovementThreshold = defaults.negligibleMovementThreshold();
        this.general.regeneration.saturationBoost = defaults.hasSaturationBoost();
        this.general.regeneration.exhaustion = defaults.regenerationExhaustion();
        this.general.items.allowOffhand = defaults.allowsOffhand();
        this.general.items.allowAttributeSwapping = defaults.allowsAttributeSwapping();
    }

    public static <A extends KnockbackAttributes> CombatProfileConfiguration<A> load(final CombatType<A> type, final Key key, final Path file) throws ConfigurateException {
        final YamlConfigurationLoader loader = YamlConfigurationLoader.builder()
            .path(file)
            .indent(2)
            .nodeStyle(NodeStyle.BLOCK)
            .defaultOptions(options -> options.serializers(serializers -> serializers
                .register(FloatSerializer.INSTANCE)
                .register(IntOr.Disabled.SERIALIZER)
                .registerAnnotatedObjects(MAPPER)))
            .build();

        final CommentedConfigurationNode root = loader.load();
        final CombatProfileConfiguration<A> configuration = new CombatProfileConfiguration<>(type, key.value());
        configuration.load(root);
        try {
            Files.createDirectories(file.getParent());
            CommentedYamlWriter.write(root, file, HEADER);
        } catch (final IOException e) {
            throw new ConfigurateException(root, "Could not write '" + file + "'", e);
        }

        if (configuration.version != CURRENT_VERSION) {
            LOGGER.warn("Combat profile '{}' uses format version {}, but the current version is {}", key.asString(), configuration.version, CURRENT_VERSION);
        }
        return configuration;
    }

    private void load(final ConfigurationNode root) throws SerializationException {
        final ConfigurationNode version = root.node(Configuration.VERSION_FIELD);
        if (version.virtual()) {
            version.set(CURRENT_VERSION);
        }
        this.version = version.getInt(CURRENT_VERSION);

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
            .attackerSlowdown(this.rules.attackerSlowdown)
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
                .walk(this.walk)
                .swim(this.swim)
                .hunger(this.hunger);
        }

    }

    @ConfigSerializable
    public static final class Knockback {

        @Comment("Should the attacker stop sprinting after landing a hit")
        public boolean resetSprint = true;

        @Comment("Multiplier applied to the attacker's horizontal velocity after landing a hit while sprinting")
        public double attackerSlowdown = 0.6;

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

        @Comment("Should players keep their velocity after being teleported")
        public boolean keepVelocityAfterTeleport = false;

        @Comment("Damage dealt to the thrower when the pearl lands")
        public float throwerDamage = 5.0F;

        @Comment("Damage dealt to the entity hit by the pearl")
        public float hitEntityDamage = 0.0F;

        @Comment("Maximum distance in blocks a teleport can be chained when hitting an assisted block")
        public IntOr.Disabled chainTeleportMaxDistance = IntOr.Disabled.DISABLED;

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

        @PostProcess
        private void postProcess() {
            if (this.chainTeleportMaxDistance.test(distance -> distance < 1)) {
                LOGGER.error("The config entry 'pearls.chain-teleport-max-distance' is {}, but it must be at least 1. Disabling chained teleports...", this.chainTeleportMaxDistance.intValue());
                this.chainTeleportMaxDistance = IntOr.Disabled.DISABLED;
            }
        }

        static IntOr.Disabled chainDistance(final int value) {
            return value > 0 ? new IntOr.Disabled(OptionalInt.of(value)) : IntOr.Disabled.DISABLED;
        }

        void apply(final PearlProfile.Builder builder) {
            final List<PearlAssistedBlock> blocks = new ArrayList<>();
            final List<PearlAssistedBlock> tags = new ArrayList<>();
            for (final AssistedBlock entry : this.assistedBlocks) {
                final boolean isTag = entry.block.startsWith("#");
                final String keyString = isTag ? entry.block.substring(1) : entry.block;

                final Identifier identifier = Identifier.tryParse(keyString);
                if (identifier == null) {
                    LOGGER.error("The key '{}' uses an invalid format, be sure to follow '<namespace>:<value>'", entry.block);
                    continue;
                }

                final boolean exists = isTag
                    ? BuiltInRegistries.BLOCK.get(TagKey.create(Registries.BLOCK, identifier)).isPresent()
                    : BuiltInRegistries.BLOCK.get(ResourceKey.create(Registries.BLOCK, identifier)).isPresent();
                if (!exists) {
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
                .keepsVelocityAfterTeleport(this.keepVelocityAfterTeleport)
                .throwerDamage(this.throwerDamage)
                .hitEntityDamage(this.hitEntityDamage)
                .chainTeleportMaxDistance(this.chainTeleportMaxDistance.or(0))
                .assistedBlocks(blocks)
                .assistedTags(tags);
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

    }

    @ConfigSerializable
    public static final class Movement {

        @Comment("""
            Should jumping set the vertical velocity to the jump velocity, even if it was higher before
            When disabled, jumping right after being knocked back keeps the higher velocity""")
        public boolean jumpResetsVerticalVelocity = true;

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
