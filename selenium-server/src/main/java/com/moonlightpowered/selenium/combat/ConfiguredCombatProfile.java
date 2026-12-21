package com.moonlightpowered.selenium.combat;

import com.moonlightpowered.selenium.combat.exhaustion.ExhaustionProfile;
import com.moonlightpowered.selenium.combat.knockback.KnockbackAttributes;
import com.moonlightpowered.selenium.combat.knockback.KnockbackProfile;
import com.moonlightpowered.selenium.combat.pearl.PearlProfile;
import com.moonlightpowered.selenium.combat.projectile.ProjectileProfile;
import com.moonlightpowered.selenium.configuration.profile.CombatProfileConfiguration;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import java.nio.file.Path;

@NullMarked
public final class ConfiguredCombatProfile implements CombatProfile {

    private final Key key;
    private final CombatType<?> type;
    private final Path file;
    private volatile SeleniumCombatProfile snapshot;
    private volatile CommentedConfigurationNode node;

    private ConfiguredCombatProfile(final Key key, final CombatType<?> type, final Path file, final Loaded loaded) {
        this.key = key;
        this.type = type;
        this.file = file;
        this.snapshot = loaded.snapshot();
        this.node = loaded.node();
    }

    public static ConfiguredCombatProfile load(final Key key, final CombatType<?> type, final Path file) throws ConfigurateException {
        return new ConfiguredCombatProfile(key, type, file, ConfiguredCombatProfile.parse(key, type, file));
    }

    private static <A extends KnockbackAttributes> Loaded parse(final Key key, final CombatType<A> type, final Path file) throws ConfigurateException {
        final CommentedConfigurationNode root = CombatProfileConfiguration.read(file);
        final CombatProfileConfiguration<A> configuration = CombatProfileConfiguration.load(type, key, root);
        CombatProfileConfiguration.write(root, file);
        return new Loaded(configuration.toProfile(key), root.copy());
    }

    public void reload() throws ConfigurateException {
        final Loaded loaded = ConfiguredCombatProfile.parse(this.key, this.type, this.file);
        this.node = loaded.node();
        this.snapshot = loaded.snapshot();
    }

    public CombatType<?> type() {
        return this.type;
    }

    public Path file() {
        return this.file;
    }

    /**
     * Immutable profile parsed from the file
     *
     * @return snapshot
     */
    public SeleniumCombatProfile snapshot() {
        return this.snapshot;
    }

    /**
     * Root node the snapshot was parsed from, as last loaded and with every value filled in
     *
     * @return copy of the node
     */
    public CommentedConfigurationNode node() {
        return this.node.copy();
    }

    @Override
    public Key key() {
        return this.key;
    }

    @Override
    public Component displayName() {
        return this.snapshot.displayName();
    }

    @Override
    public KnockbackProfile<?> knockback() {
        return this.snapshot.knockback();
    }

    @Override
    public ProjectileProfile projectile() {
        return this.snapshot.projectile();
    }

    @Override
    public PearlProfile pearl() {
        return this.snapshot.pearl();
    }

    @Override
    public ExhaustionProfile exhaustion() {
        return this.snapshot.exhaustion();
    }

    @Override
    public boolean allowsAttributeSwapping() {
        return this.snapshot.allowsAttributeSwapping();
    }

    @Override
    public boolean hasSaturationBoost() {
        return this.snapshot.hasSaturationBoost();
    }

    @Override
    public boolean allowsSprintCriticalHits() {
        return this.snapshot.allowsSprintCriticalHits();
    }

    @Override
    public boolean playsAttackSounds() {
        return this.snapshot.playsAttackSounds();
    }

    @Override
    public boolean allowsOffhand() {
        return this.snapshot.allowsOffhand();
    }

    @Override
    public boolean ignoresZeroDamageHits() {
        return this.snapshot.ignoresZeroDamageHits();
    }

    @Override
    public boolean jumpResetsVerticalVelocity() {
        return this.snapshot.jumpResetsVerticalVelocity();
    }

    @Override
    public boolean ascentResetsFallDistance() {
        return this.snapshot.ascentResetsFallDistance();
    }

    @Override
    public double negligibleMovementThreshold() {
        return this.snapshot.negligibleMovementThreshold();
    }

    @Override
    public float regenerationExhaustion() {
        return this.snapshot.regenerationExhaustion();
    }

    @Override
    public float criticalDamageMultiplier() {
        return this.snapshot.criticalDamageMultiplier();
    }

    @Override
    public int invulnerabilityTicks() {
        return this.snapshot.invulnerabilityTicks();
    }

    @Override
    public int maxFireTicksPerContact() {
        return this.snapshot.maxFireTicksPerContact();
    }

    private record Loaded(SeleniumCombatProfile snapshot, CommentedConfigurationNode node) {
    }

}
