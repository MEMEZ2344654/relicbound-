package com.relicbound.entity;

import com.relicbound.armor.ArmorSet;
import com.relicbound.item.ArmorBoxItem;
import com.relicbound.sound.ModSounds;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * The stand that an armor box turns into. Single pieces are taken and placed like on a normal armor stand. Sneaking with
 * an empty hand swaps the whole set, and breaking the stand packs everything back into a box.
 */
public final class ArmorDisplay extends ArmorStand {
    private static final int BREAK_WINDOW_TICKS = 5;

    public ArmorDisplay(EntityType<? extends ArmorDisplay> type, Level level) {
        super(type, level);
    }

    /** Puts on pieces ordered from head to feet. */
    public void wear(List<ItemStack> pieces) {
        for (int index = 0; index < ArmorSet.PIECES.size(); index++) {
            this.setItemSlot(ArmorSet.PIECES.get(index).getSlot(), pieces.get(index));
        }
    }

    private List<ItemStack> wornPieces() {
        return ArmorSet.PIECES.stream().map(type -> this.getItemBySlot(type.getSlot())).toList();
    }

    private ItemStack packed() {
        ItemStack box = ArmorBoxItem.pack(this.wornPieces().stream().map(ItemStack::copy).toList());
        box.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        return box;
    }

    @Override
    public InteractionResult interactAt(Player player, Vec3 hit, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && player.isSecondaryUseActive() && player.getMainHandItem().isEmpty() && !player.isSpectator()) {
            if (!player.level().isClientSide()) {
                this.swapWith(player);
            }
            return InteractionResult.SUCCESS;
        }
        return super.interactAt(player, hit, hand);
    }

    private void swapWith(Player player) {
        for (ArmorType type : ArmorSet.PIECES) {
            EquipmentSlot slot = type.getSlot();
            ItemStack worn = player.getItemBySlot(slot);
            if (!player.isCreative() && EnchantmentHelper.has(worn, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                continue;
            }
            ItemStack displayed = this.getItemBySlot(slot);
            this.setItemSlot(slot, worn);
            player.setItemSlot(slot, displayed);
        }
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (this.isRemoved()) {
            return false;
        }
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.kill(level);
            return false;
        }
        if (this.isInvulnerableTo(level, source) || source.getEntity() instanceof Mob && !level.getGameRules().get(GameRules.MOB_GRIEFING)) {
            return false;
        }
        if (source.is(DamageTypeTags.IS_EXPLOSION)) {
            this.breakIntoBox(level);
            return true;
        }
        boolean breaksAtOnce = source.is(DamageTypeTags.ALWAYS_KILLS_ARMOR_STANDS) || source.isCreativePlayer();
        if (!breaksAtOnce && !source.is(DamageTypeTags.CAN_BREAK_ARMOR_STAND)
            || source.getEntity() instanceof Player player && !player.getAbilities().mayBuild) {
            return false;
        }

        long now = level.getGameTime();
        if (breaksAtOnce || now - this.lastHit <= BREAK_WINDOW_TICKS) {
            this.breakIntoBox(level);
        } else {
            level.broadcastEntityEvent(this, (byte) 32);
            this.gameEvent(GameEvent.ENTITY_DAMAGE, source.getEntity());
            this.lastHit = now;
        }
        return true;
    }

    private void breakIntoBox(ServerLevel level) {
        Block.popResource(level, this.blockPosition(), this.packed());
        this.wear(ArmorSet.PIECES.stream().map(type -> ItemStack.EMPTY).toList());
        level.playSound(null, this.blockPosition(), ModSounds.ARMOR_BOX_CLOSE.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.playSound(null, this.blockPosition(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.BLOCKS, 0.6F, 1.0F);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.POLISHED_DEEPSLATE.defaultBlockState()),
            this.getX(), this.getY(0.6), this.getZ(), 10, 0.12, 0.5, 0.12, 0.05);
        this.kill(level);
    }

    @Override
    public ItemStack getPickResult() {
        return this.packed();
    }
}
