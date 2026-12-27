package com.relicbound.primordial;

import com.relicbound.armor.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** What is left of one of the elements the world was made of. It chooses its owner and always finds its way back. */
public final class PrimordialItem extends Item {
    private static final int VOID_DEPTH = 8;

    private final PrimordialElement element;

    public PrimordialItem(PrimordialElement element, Item.Properties properties) {
        super(properties.stacksTo(1).fireResistant().rarity(Rarity.EPIC)
            .component(DataComponents.TOOLTIP_STYLE, Identifier.fromNamespaceAndPath("relicbound", element.itemName()))
            .attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, element.attackDamage(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, element.attackSpeed(), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build()));
        this.element = element;
    }

    public PrimordialElement element() {
        return this.element;
    }

    public static @Nullable PrimordialBond bond(ItemStack stack) {
        return stack.get(ModDataComponents.PRIMORDIAL_BOND.get());
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(this.element.color());
    }

    /** The first power, or the second while sneaking. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            Primordials.usePower(serverPlayer, player.getItemInHand(hand), player.isSecondaryUseActive() ? 1 : 0);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, @Nullable EquipmentSlot slot) {
        if (holder instanceof ServerPlayer player) {
            Primordials.check(player, stack, this.element);
        }
    }

    /** On the ground nothing can destroy it, not even time. From the void it returns. */
    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        if (entity.level() instanceof ServerLevel level) {
            entity.setInvulnerable(true);
            entity.setUnlimitedLifetime();
            PrimordialBond bond = bond(stack);
            if (bond != null && entity.getY() < level.getMinY() - VOID_DEPTH) {
                PrimordialLedger.get(level.getServer()).sendHome(bond.owner(), stack);
                entity.discard();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }

    /** The data on the item never changes while it is held, so only a new item may play the animation. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(this);
    }
}
