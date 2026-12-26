package com.relicbound.item;

import com.relicbound.realm.Realm;
import com.relicbound.realm.RiftFrame;
import com.relicbound.realm.RiftTravel;
import com.relicbound.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

import java.util.function.Consumer;

/** Opens a portal to one realm in a frame of rift stone. It is not used up. */
public final class SigilItem extends HintItem {
    private final Realm realm;

    public SigilItem(Realm realm, Item.Properties properties) {
        super(properties.stacksTo(1).fireResistant());
        this.realm = realm;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (!(context.getLevel() instanceof ServerLevel level) || !(context.getPlayer() instanceof ServerPlayer player)) {
            return InteractionResult.SUCCESS;
        }
        if (!RiftTravel.allowsPortals(level)) {
            return this.fail(player, "wrong_place");
        }
        RiftFrame frame = RiftFrame.near(level, context.getClickedPos());
        if (frame == null) {
            return this.fail(player, "no_frame");
        }
        if (frame.isLit(level)) {
            return InteractionResult.PASS;
        }
        frame.light(level, this.realm);
        level.playSound(null, frame.corner(), ModSounds.RIFT_OPEN.get(), SoundSource.BLOCKS, 1.5F, 1.0F);
        return InteractionResult.SUCCESS;
    }

    private InteractionResult fail(Player player, String reason) {
        player.displayClientMessage(Component.translatable("item.relicbound.sigil." + reason).withStyle(ChatFormatting.RED), true);
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.translatable("item.relicbound.sigil.hint", this.realm.displayName()).withStyle(ChatFormatting.GRAY));
        lines.accept(Component.translatable("item.relicbound.sigil.needs", this.realm.requiredLevel(), this.realm.requiredBoss().getDescription()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
