package com.relicbound.affix;

import com.relicbound.Relicbound;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RarityTraits;
import com.relicbound.rarity.RolledGear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent;

import java.util.List;

/** Runs affixes when something happens to their owner. */
public final class AffixEvents {
    /** Attacks that count as using a weapon. Magic, thorns and explosions do not, so affixes cannot set each other off. */
    private static final TagKey<DamageType> WEAPON_ATTACKS =
        TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "weapon_attacks"));
    private static final ResourceKey<LootTable> TREASURE =
        ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "gameplay/treasure_hunter"));

    private static final float BASE_CRIT_DAMAGE = 0.5F;
    private static final float MAX_REDUCTION = 0.6F;
    private static final float TREASURE_CHANCE = 0.02F;
    private static final int TICKS_PER_UPDATE = 5;

    private AffixEvents() {
    }

    public static void register() {
        LivingHurtEvent.BUS.addListener(AffixEvents::onHurt);
        LivingDamageEvent.BUS.addListener(AffixEvents::onDamage);
        LivingExperienceDropEvent.BUS.addListener(AffixEvents::onExperienceDrop);
        TickEvent.PlayerTickEvent.Post.BUS.addListener(AffixEvents::onPlayerTick);
        BlockEvent.BreakEvent.BUS.addListener(AffixEvents::onBlockBroken);
    }

    private static boolean isWeaponAttack(DamageSource source, LivingEntity target) {
        return source.is(WEAPON_ATTACKS) && source.getEntity() instanceof LivingEntity attacker && attacker != target;
    }

    /** Before armor: changes how much damage is dealt. */
    private static void onHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (!(target.level() instanceof ServerLevel level) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        Hit hit = new Hit(level, attacker, target, source);
        float amount = event.getAmount();

        if (isWeaponAttack(source, target)) {
            List<RolledGear> gear = Gear.active(attacker, source.getWeaponItem());
            float bonus = RarityTraits.damageBonus(gear);
            for (RolledGear item : gear) {
                for (AffixRoll roll : item.affixes()) {
                    Affix affix = roll.affix();
                    bonus += affix == null ? 0.0F : affix.damageBonus(hit, roll.value());
                }
            }
            amount *= 1.0F + bonus;

            float critChance = Gear.total(gear, Affixes.CRIT_CHANCE) + RarityTraits.critChance(gear);
            if (critChance > 0.0F && level.getRandom().nextFloat() < critChance) {
                amount *= 1.0F + BASE_CRIT_DAMAGE + Gear.total(gear, Affixes.CRIT_DAMAGE);
                level.sendParticles(ParticleTypes.ENCHANTED_HIT, target.getX(), target.getY(0.6), target.getZ(), 16, 0.3, 0.4, 0.3, 0.3);
                level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.8F, 1.3F);
            }
        }

        List<RolledGear> protection = Gear.active(target, target.getMainHandItem());
        float reduction = 0.0F;
        for (RolledGear item : protection) {
            for (AffixRoll roll : item.affixes()) {
                Affix affix = roll.affix();
                reduction += affix == null ? 0.0F : affix.damageReduction(hit, roll.value());
            }
        }
        event.setAmount(amount * (1.0F - Math.min(reduction, MAX_REDUCTION)) * (1.0F + RarityTraits.extraDamageTaken(protection)));
    }

    /** After armor: reacts to damage that really happened. */
    private static void onDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getSource();
        if (event.getAmount() <= 0.0F || !(target.level() instanceof ServerLevel level) || !isWeaponAttack(source, target)) {
            return;
        }
        LivingEntity attacker = (LivingEntity) source.getEntity();
        Hit hit = new Hit(level, attacker, target, source);
        for (RolledGear item : Gear.active(attacker, source.getWeaponItem())) {
            for (AffixRoll roll : item.affixes()) {
                Affix affix = roll.affix();
                if (affix != null) {
                    affix.onHit(hit, roll.value(), event.getAmount());
                }
            }
        }
        for (RolledGear item : Gear.active(target, null)) {
            for (AffixRoll roll : item.affixes()) {
                Affix affix = roll.affix();
                if (affix != null) {
                    affix.onHurt(hit, roll.value());
                }
            }
        }
    }

    private static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (event.getAttackingPlayer() != null) {
            List<RolledGear> gear = Gear.active(event.getAttackingPlayer(), event.getAttackingPlayer().getMainHandItem());
            float bonus = Gear.total(gear, Affixes.EXPERIENCE) + RarityTraits.experienceBonus(gear);
            event.setDroppedExperience(Math.round(event.getDroppedExperience() * (1.0F + bonus)));
        }
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.player() instanceof ServerPlayer player && player.tickCount % TICKS_PER_UPDATE == 0) {
            for (RolledGear item : Gear.active(player, player.getMainHandItem())) {
                for (AffixRoll roll : item.affixes()) {
                    Affix affix = roll.affix();
                    if (affix != null) {
                        affix.tick(player, roll.value());
                    }
                }
            }
        }
    }

    private static void onBlockBroken(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.hasInfiniteMaterials()
            || !(event.getState().is(BlockTags.BASE_STONE_OVERWORLD) || event.getState().is(BlockTags.BASE_STONE_NETHER))) {
            return;
        }
        ServerLevel level = player.level();
        List<RolledGear> gear = Gear.active(player, player.getMainHandItem());
        RarityTraits.onStoneMined(level, event.getPos(), gear);
        if (hasAffix(gear, Affixes.TREASURE_HUNTER) && level.getRandom().nextFloat() < TREASURE_CHANCE) {
            dropTreasure(level, event.getPos(), player);
        }
    }

    private static boolean hasAffix(List<RolledGear> gear, Affix affix) {
        return gear.stream().flatMap(item -> item.affixes().stream()).anyMatch(roll -> roll.affix() == affix);
    }

    private static void dropTreasure(ServerLevel level, BlockPos pos, ServerPlayer player) {
        LootParams params = new LootParams.Builder(level)
            .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
            .withParameter(LootContextParams.THIS_ENTITY, player)
            .withLuck(player.getLuck())
            .create(LootContextParamSets.CHEST);
        level.getServer().reloadableRegistries().getLootTable(TREASURE).getRandomItems(params)
            .forEach(stack -> Block.popResource(level, pos, stack));
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
    }
}
