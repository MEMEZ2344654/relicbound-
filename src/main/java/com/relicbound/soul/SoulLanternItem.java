package com.relicbound.soul;

import com.relicbound.dungeon.DungeonManager;
import com.relicbound.item.HintItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Shows the way to a lost soul, frees those of friends, and lets its owner go on as a ghost for a while. */
public final class SoulLanternItem extends HintItem {
    private static final int GHOST_SECONDS = 45;
    private static final int COOLDOWN_TICKS = 20 * 60 * 8;
    private static final int TRACK_TICKS = 10;

    public SoulLanternItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        if (slot == null || slot.getType() != EquipmentSlot.Type.HAND || !(entity instanceof ServerPlayer player) || player.tickCount % TRACK_TICKS != 0 || Ghosts.isGhost(player) && player.tickCount % (4 * TRACK_TICKS) != 0) {
            return;
        }
        SoulLedger.Soul soul = SoulLedger.get(level.getServer()).latest(player.getUUID());
        if (soul == null) {
            return;
        }
        if (soul.dimension() != level.dimension()) {
            player.displayClientMessage(Component.translatable("gui.relicbound.soul.other_world", soul.dimension().identifier().toString()).withStyle(ChatFormatting.AQUA), true);
            return;
        }
        Vec3 way = soul.place().add(0.0, 0.6, 0.0).subtract(player.getEyePosition());
        player.displayClientMessage(Component.translatable("gui.relicbound.soul.distance", Math.round(way.length())).withStyle(ChatFormatting.AQUA), true);
        // Only the owner sees the trail.
        for (double step = 1.5; step < Math.min(6.0, way.length()); step += 0.6) {
            Vec3 point = player.getEyePosition().add(0.0, -0.5, 0.0).add(way.normalize().scale(step));
            level.sendParticles(player, ParticleTypes.SOUL_FIRE_FLAME, false, false, point.x, point.y, point.z, 1, 0.03, 0.03, 0.03, 0.0);
        }
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner) {
            String problem = DungeonManager.isDungeon(level) ? "dungeon" : SoulLedger.get(owner.level().getServer()).latest(owner.getUUID()) == null ? "none" : null;
            if (problem != null) {
                owner.displayClientMessage(Component.translatable("gui.relicbound.soul." + problem).withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            owner.getCooldowns().addCooldown(player.getItemInHand(hand), COOLDOWN_TICKS);
            Ghosts.start(owner, GHOST_SECONDS, ghost -> {
            });
        }
        return InteractionResult.SUCCESS;
    }
}
