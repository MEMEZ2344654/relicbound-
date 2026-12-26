package com.relicbound.item;

import com.relicbound.realm.Realm;
import com.relicbound.worldgen.ModStructures;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.Optional;
import java.util.function.Consumer;

/** Points to the nearest cursed shrine after being used. */
public final class WhisperingCompassItem extends Item {
    /** Counted in squares of 24 chunks, in each of which at most one shrine stands. */
    private static final int SEARCH_SQUARES = 12;
    private static final int COOLDOWN_TICKS = 200;

    public WhisperingCompassItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (level instanceof ServerLevel serverLevel) {
            ItemStack stack = player.getItemInHand(hand);
            // Searching takes the server some time, so it is not allowed all the time.
            player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
            boolean inRealm = Realm.of(level) != null;
            BlockPos shrine = serverLevel.findNearestMapStructure(inRealm ? ModStructures.REALM_ARENAS : ModStructures.SHRINES, player.blockPosition(), SEARCH_SQUARES, false);
            if (shrine == null) {
                player.displayClientMessage(Component.translatable("item.relicbound.whispering_compass.nothing" + (inRealm ? ".realm" : "")).withStyle(ChatFormatting.RED), true);
                return InteractionResult.SUCCESS;
            }
            stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(GlobalPos.of(level.dimension(), shrine)), false));
            int distance = (int) Math.sqrt(Math.pow(shrine.getX() - player.getX(), 2.0) + Math.pow(shrine.getZ() - player.getZ(), 2.0));
            player.displayClientMessage(Component.translatable("item.relicbound.whispering_compass.found" + (inRealm ? ".realm" : ""), distance).withStyle(ChatFormatting.LIGHT_PURPLE), true);
            level.playSound(null, player.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.PLAYERS, 2.0F, 0.8F);
        }
        return InteractionResult.SUCCESS;
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.relicbound.whispering_compass.hint").withStyle(ChatFormatting.GRAY));
    }
}
