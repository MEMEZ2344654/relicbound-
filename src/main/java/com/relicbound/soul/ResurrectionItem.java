package com.relicbound.soul;

import com.relicbound.item.HintItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;

/** Brings players back: those who are down, and some of them even those who died. */
public final class ResurrectionItem extends HintItem {
    public enum Kind {
        LESSER_SCROLL(0.25F, false, false, 0),
        SCROLL(0.6F, false, true, 0),
        PHOENIX_FEATHER(0.6F, true, false, 0),
        /** Is not used up. */
        ETERNAL_SOULSTONE(1.0F, true, true, 15 * 60),
        /** For everyone around. */
        DIVINE_TOTEM(1.0F, true, true, 0);

        private final float health;
        private final boolean self;
        private final boolean raises;
        private final int cooldownSeconds;

        Kind(float health, boolean self, boolean raises, int cooldownSeconds) {
            this.health = health;
            this.self = self;
            this.raises = raises;
            this.cooldownSeconds = cooldownSeconds;
        }
    }

    private static final double TOTEM_RANGE = 32.0;

    private final Kind kind;

    public ResurrectionItem(Kind kind, Item.Properties properties) {
        super(properties);
        this.kind = kind;
    }

    /** The best thing a fallen player carries that they can use on themselves, or an empty stack. */
    static ItemStack findForSelf(ServerPlayer player) {
        ItemStack best = ItemStack.EMPTY;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.getItem() instanceof ResurrectionItem item && item.kind.self && !player.getCooldowns().isOnCooldown(stack)
                && (best.isEmpty() || rank(item) < rank((ResurrectionItem) best.getItem()))) {
                best = stack;
            }
        }
        return best;
    }

    /** What costs nothing goes first, and what helps everyone last. */
    private static int rank(ResurrectionItem item) {
        return item.kind == Kind.ETERNAL_SOULSTONE ? 0 : item.kind == Kind.PHOENIX_FEATHER ? 1 : 2;
    }

    private void spend(ServerPlayer user, ItemStack stack) {
        if (this.kind.cooldownSeconds > 0) {
            user.getCooldowns().addCooldown(stack, this.kind.cooldownSeconds * 20);
        } else {
            stack.consume(1, user);
        }
    }

    /** @param target may be the user */
    boolean useOnDowned(ServerPlayer user, ItemStack stack, ServerPlayer target) {
        if (user == target && !this.kind.self || user.getCooldowns().isOnCooldown(stack) || !Downed.isDowned(target)) {
            return false;
        }
        if (this.kind == Kind.DIVINE_TOTEM) {
            return this.useTotem(user, stack);
        }
        this.spend(user, stack);
        Downed.standUp(target, this.kind.health, user);
        if (this.kind == Kind.PHOENIX_FEATHER) {
            DeathGift.INFERNAL_RITUAL.celebrate(target);
        }
        return true;
    }

    boolean useOnSoul(ServerPlayer user, ItemStack stack, SoulLedger.Soul soul) {
        if (!this.kind.raises || user.getCooldowns().isOnCooldown(stack)) {
            user.displayClientMessage(Component.translatable("gui.relicbound.soul.too_weak").withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (this.kind == Kind.DIVINE_TOTEM) {
            return this.useTotem(user, stack);
        }
        if (!Souls.raise(user, soul, this.kind.health)) {
            user.displayClientMessage(Component.translatable("gui.relicbound.soul.not_dead", soul.name()).withStyle(ChatFormatting.RED), true);
            return false;
        }
        this.spend(user, stack);
        return true;
    }

    private boolean useTotem(ServerPlayer user, ItemStack stack) {
        int helped = 0;
        for (ServerPlayer player : List.copyOf(user.level().players())) {
            if (Downed.isDowned(player) && player.distanceTo(user) < TOTEM_RANGE) {
                Downed.standUp(player, this.kind.health, user);
                helped++;
            }
        }
        for (PlayerSoul entity : user.level().getEntitiesOfClass(PlayerSoul.class, user.getBoundingBox().inflate(TOTEM_RANGE))) {
            SoulLedger.Soul soul = entity.find();
            if (soul != null && Souls.raise(user, soul, this.kind.health)) {
                helped++;
            }
        }
        if (helped > 0) {
            this.spend(user, stack);
            Downed.shineUp(user, true);
        }
        return helped > 0;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (this.kind != Kind.DIVINE_TOTEM) {
            return InteractionResult.PASS;
        }
        if (player instanceof ServerPlayer user && !this.useTotem(user, player.getItemInHand(hand))) {
            user.displayClientMessage(Component.translatable("gui.relicbound.soul.nobody").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        return InteractionResult.SUCCESS;
    }
}
