package com.relicbound.boss;

import com.relicbound.Relicbound;
import com.relicbound.block.CursedMonolithBlock;
import com.relicbound.entity.DungeonMobs;
import com.relicbound.loot.GearRoller;
import com.relicbound.progression.Progression;
import com.relicbound.realm.Echoes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jspecify.annotations.Nullable;

/** A boss that guards artifacts. It belongs to the monolith that woke it, and goes back to sleep when everyone runs away. */
public abstract class CursedBoss extends DungeonBoss {
    private static final double LEASH = 40.0;
    private static final int SLEEP_TICKS = 300;
    private static final double REWARD_DISTANCE = 48.0;

    private @Nullable BlockPos home;
    private int ticksAlone;
    private int echo;

    protected CursedBoss(EntityType<? extends CursedBoss> type, Level level) {
        super(type, level);
    }

    public void setHome(BlockPos monolith) {
        this.home = monolith.immutable();
    }

    /** Makes it a stronger memory of itself, with a better reward. 0 for the boss itself. */
    public void setEcho(int tier) {
        this.echo = tier;
        if (tier > 0) {
            this.setCustomName(Component.translatable("entity.relicbound.echo", this.getType().getDescription(), Component.translatable("enchantment.level." + tier)).withColor(this.color()));
            this.setGlowingTag(true);
        }
    }

    /** The monolith it belongs to, or null if it came from somewhere else. */
    public @Nullable BlockPos home() {
        return this.home;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.home == null) {
            return;
        }
        boolean alone = level.players().stream().noneMatch(player -> DangerZone.isVictim(player) && player.blockPosition().closerThan(this.home, LEASH));
        this.ticksAlone = alone ? this.ticksAlone + 1 : 0;
        if (this.ticksAlone > SLEEP_TICKS) {
            CursedMonolithBlock.release(level, this.home, false);
            DungeonMobs.puff(level, this);
            this.discard();
        } else if (this.tickCount % 20 == 0 && !this.blockPosition().closerThan(this.home, LEASH)) {
            this.teleportTo(this.home.getX() + 0.5, this.home.getY() + 2.5, this.home.getZ() + 0.5);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (!(this.level() instanceof ServerLevel level) || !this.dead) {
            return;
        }
        if (this.home != null) {
            CursedMonolithBlock.release(level, this.home, true);
        }
        for (ServerPlayer player : level.players()) {
            if (player.isAlive() && !player.isSpectator() && player.distanceTo(this) < REWARD_DISTANCE) {
                this.reward(level, player);
            }
        }
    }

    /** Everyone who was there gets a reward of their own, which only they can pick up. */
    private void reward(ServerLevel level, ServerPlayer player) {
        String name = EntityType.getKey(this.getType()).getPath();
        LootParams context = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.THIS_ENTITY, player).withLuck(GearRoller.luck(player) + this.echo).create(LootContextParamSets.CHEST);
        this.dropLoot(level, player, name, context);
        if (this.echo > 0) {
            for (int roll = 0; roll <= this.echo / 2; roll++) {
                this.dropLoot(level, player, "echo", context);
            }
            Echoes.record(player, name, this.echo);
        }
        Progression.award(player, "progression/" + name);
        player.sendSystemMessage(Component.translatable("gui.relicbound.artifact.boss_reward", this.getType().getDescription()));
    }

    private void dropLoot(ServerLevel level, ServerPlayer player, String name, LootParams context) {
        ResourceKey<LootTable> table = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "cursed/" + name));
        level.getServer().reloadableRegistries().getLootTable(table).getRandomItems(context, stack -> this.dropFor(level, player, stack));
    }

    private void dropFor(ServerLevel level, ServerPlayer player, ItemStack stack) {
        ItemEntity drop = new ItemEntity(level, this.getX(), this.getY(0.5), this.getZ(), stack);
        drop.setTarget(player.getUUID());
        drop.setGlowingTag(true);
        drop.setUnlimitedLifetime();
        drop.setInvulnerable(true);
        level.addFreshEntity(drop);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.storeNullable("home", BlockPos.CODEC, this.home);
        output.putInt("echo", this.echo);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.home = input.read("home", BlockPos.CODEC).orElse(null);
        this.echo = input.getIntOr("echo", 0);
    }
}
