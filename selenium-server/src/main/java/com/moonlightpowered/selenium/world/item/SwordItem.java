package com.moonlightpowered.selenium.world.item;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.UseCooldown;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NullMarked;
import java.util.List;
import java.util.Optional;

@NullMarked
public class SwordItem extends Item {

    /**
     * This has to be handled in the ItemStack constructor, otherwise the client won't be notified this is component is available.
     * Handling this in the ItemProperties (SwordItem constructor) causes the server to never notify of this component,
     *   as it thinks the component doesn't exist. Otherwise, the component works, but it doesn't trigger the blocking
     *   animation in the client.
     * <p>
     * See {@link net.minecraft.world.item.Items#SHIELD}
     */
    public static final BlocksAttacks SWORD_BLOCKING_COMPONENT = new BlocksAttacks(
        0.0F, 0.0F,
        List.of(new BlocksAttacks.DamageReduction(360.0F, Optional.empty(), 0.0F, 0.5F)),
        new BlocksAttacks.ItemDamageFunction(Integer.MAX_VALUE, 0.0F, 1.0F),
        Optional.empty(),
        Optional.empty(),
        Optional.empty()
    );

    /**
     * Creates an instance of Sword item.
     * This custom sword uses data components and attributes.
     *
     * @param material Tool material
     * @param attackDamageBaseline Attack damage
     * @param attackSpeedBaseline Attack speed
     * @param properties Item properties
     */
    public SwordItem(final ToolMaterial material, final float attackDamageBaseline, final float attackSpeedBaseline, final Item.Properties properties) {
        super(properties.sword(material, attackDamageBaseline, attackSpeedBaseline));
    }

    /**
     * Uses sword blocking.
     * This prevents using the offhand when holding a sword.
     * <p>
     * See {@link net.minecraft.world.item.Item#use(Level, Player, InteractionHand)}
     *
     * @param level Level
     * @param player Player
     * @param hand Hand
     *
     * @return Result of the interaction
     */
    @Override
    public InteractionResult use(final Level level, final Player player, final InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        Consumable consumable = stack.get(DataComponents.CONSUMABLE);
        if (consumable != null) {
            return consumable.startConsuming(player, stack, hand);
        } else {
            Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
            if (equippable != null && equippable.swappable()) {
                return equippable.swapWithEquipmentSlot(stack, player);
            } else if (stack.has(DataComponents.BLOCKS_ATTACKS)) {
                player.startUsingItem(hand);
                return InteractionResult.SUCCESS; // Prevent using offhand
            } else {
                KineticWeapon kineticWeapon = stack.get(DataComponents.KINETIC_WEAPON);
                if (kineticWeapon != null) {
                    player.startUsingItem(hand);
                    kineticWeapon.makeSound(player);
                    return InteractionResult.CONSUME;
                } else {
                    return InteractionResult.PASS;
                }
            }
        }
    }

    @Override
    public net.minecraft.core.component.PatchedDataComponentMap selenium$mergeExtraComponents(final net.minecraft.core.component.PatchedDataComponentMap components) {
        if (!components.hasNonDefault(DataComponents.BLOCKS_ATTACKS)) {
            components.set(DataComponents.BLOCKS_ATTACKS, SwordItem.SWORD_BLOCKING_COMPONENT);
        }
        return super.selenium$mergeExtraComponents(components);
    }

}
