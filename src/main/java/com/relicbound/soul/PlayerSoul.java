package com.relicbound.soul;

import com.relicbound.item.ModItems;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/** Shows where a player died. It carries nothing itself, see {@link SoulLedger}. */
public final class PlayerSoul extends Entity implements ItemSupplier {
    private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(PlayerSoul.class, EntityDataSerializers.STRING);
    private static final double CLAIM_DISTANCE = 1.8;

    private @Nullable UUID soul;

    public PlayerSoul(EntityType<? extends PlayerSoul> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    void setSoul(SoulLedger.Soul lost) {
        this.soul = lost.id();
        this.entityData.set(OWNER, lost.name());
        this.setPos(lost.place().x, lost.place().y + 0.6, lost.place().z);
    }

    SoulLedger.@Nullable Soul find() {
        return this.soul == null || !(this.level() instanceof ServerLevel level) ? null : SoulLedger.get(level.getServer()).find(this.soul);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER, "");
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            if (this.random.nextInt(3) == 0) {
                this.level().addParticle(ParticleTypes.SCULK_SOUL, this.getRandomX(0.8), this.getY(0.4), this.getRandomZ(0.8), 0.0, 0.035, 0.0);
            }
            return;
        }
        if (this.tickCount % 5 != 0) {
            return;
        }
        SoulLedger.Soul lost = this.find();
        if (lost == null) {
            this.discard();
            return;
        }
        ServerPlayer owner = level.getServer().getPlayerList().getPlayer(lost.owner());
        if (owner != null && owner.level() == level && owner.isAlive() && !Downed.isDowned(owner) && !Ghosts.isGhost(owner) && !owner.isSpectator() && owner.distanceTo(this) < CLAIM_DISTANCE) {
            Souls.claim(owner, lost.id());
            this.discard();
        }
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (!(player instanceof ServerPlayer helper)) {
            return InteractionResult.SUCCESS;
        }
        SoulLedger.Soul lost = this.find();
        if (lost == null) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.getItem() instanceof ResurrectionItem item) {
            return item.useOnSoul(helper, stack, lost) ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
        }
        if (stack.is(ModItems.SOUL_LANTERN.get())) {
            return Souls.sendBack(helper, lost) ? InteractionResult.SUCCESS_SERVER : InteractionResult.FAIL;
        }
        if (hand == InteractionHand.MAIN_HAND) {
            player.displayClientMessage(Component.translatable("gui.relicbound.soul.whose", lost.name()), true);
        }
        return InteractionResult.PASS;
    }

    @Override
    public ItemStack getItem() {
        return new ItemStack(ModItems.SOUL_FRAGMENT.get());
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("entity.relicbound.player_soul.of", this.entityData.get(OWNER));
    }

    @Override
    public boolean shouldShowName() {
        return true;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isIgnoringBlockTriggers() {
        return true;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.soul = input.read("soul", UUIDUtil.CODEC).orElse(null);
        this.entityData.set(OWNER, input.getStringOr("owner", ""));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        output.storeNullable("soul", UUIDUtil.CODEC, this.soul);
        output.putString("owner", this.entityData.get(OWNER));
    }
}
