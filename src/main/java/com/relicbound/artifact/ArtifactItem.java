package com.relicbound.artifact;

import com.relicbound.affix.AffixRoll;
import com.relicbound.armor.ModDataComponents;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/** An artifact as an item. Its level and upgrades are stored on the stack. */
public final class ArtifactItem extends Item {
    private final Artifact artifact;

    public ArtifactItem(Artifact artifact, Item.Properties properties) {
        super(properties.stacksTo(1).fireResistant());
        this.artifact = artifact;
    }

    public Artifact artifact() {
        return this.artifact;
    }

    public static ArtifactState state(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.ARTIFACT.get(), ArtifactState.NEW);
    }

    public static void setState(ItemStack stack, ArtifactState state) {
        stack.set(ModDataComponents.ARTIFACT.get(), state);
    }

    /** Puts the artifact into the pouch. */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            ItemStack stack = player.getItemInHand(hand);
            if (!ArtifactPouch.of(serverPlayer).store(stack)) {
                player.displayClientMessage(Component.translatable("gui.relicbound.artifact.full"), true);
                return InteractionResult.FAIL;
            }
            player.setItemInHand(hand, ItemStack.EMPTY);
            player.displayClientMessage(Component.translatable("gui.relicbound.artifact.stored", stack.getHoverName(),
                Component.keybind("key.relicbound.artifacts")), true);
            level.playSound(null, player.blockPosition(), ModSounds.ARTIFACT_WHISPER.get(), SoundSource.PLAYERS, 0.7F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public Component getName(ItemStack stack) {
        return super.getName(stack).copy().withColor(this.artifact.color());
    }

    /** Mojang marks this method as deprecated, but still uses it for its own items. */
    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        ArtifactState state = state(stack);
        lines.accept(this.artifact.lore().copy().withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        Component level = state.isMaxLevel() ? Component.translatable("tooltip.relicbound.artifact.max_level", state.level())
            : Component.translatable("tooltip.relicbound.artifact.level", state.level(), state.xp(), ArtifactState.xpForNext(state.level()));
        lines.accept(level.copy().withStyle(ChatFormatting.GRAY));
        if (state.upgrades() > 0) {
            lines.accept(Component.translatable("tooltip.relicbound.artifact.upgrades", state.empowered(), state.tempered()).withStyle(ChatFormatting.GRAY));
        }
        for (AffixRoll roll : this.artifact.powers(state)) {
            lines.accept(Component.literal("◆ ").append(roll.affix().describe(roll.value())).withStyle(ChatFormatting.DARK_AQUA));
        }
        lines.accept(Component.literal("◆ ").append(this.artifact.ability().displayName()).append(": ").append(this.artifact.ability().description())
            .withStyle(ChatFormatting.GOLD));
        for (AffixRoll roll : this.artifact.curses(state)) {
            lines.accept(Component.literal("◆ ").append(roll.affix().describe(roll.value())).withStyle(ChatFormatting.RED));
        }
        if (state.canUpgrade()) {
            lines.accept(Component.translatable("tooltip.relicbound.artifact.can_upgrade").withStyle(ChatFormatting.GREEN));
        }
    }
}
