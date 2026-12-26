package com.relicbound.armor;

import com.relicbound.armor.ability.SkyfallAbility;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import org.jspecify.annotations.Nullable;

/** Applies full-set bonuses. */
public final class ArmorEvents {
    private static final int TICKS_PER_CHECK = 20;

    private ArmorEvents() {
    }

    public static void register() {
        TickEvent.PlayerTickEvent.Post.BUS.addListener(ArmorEvents::onPlayerTick);
        LivingAttackEvent.BUS.addListener(ArmorEvents::shouldIgnoreAttack);
        LivingHurtEvent.BUS.addListener(ArmorEvents::onHurt);
    }

    private static void onPlayerTick(TickEvent.PlayerTickEvent.Post event) {
        if (event.player() instanceof ServerPlayer player) {
            SkyfallAbility.tick(player);
        }
        if (event.player() instanceof ServerPlayer player && player.tickCount % TICKS_PER_CHECK == 0) {
            WornArmor worn = WornArmor.of(player);
            updateAttributes(player, worn == null ? null : worn.set());
            if (worn != null) {
                worn.set().bonus().tick(player);
            }
        }
    }

    private static void updateAttributes(ServerPlayer player, @Nullable ArmorSet wornSet) {
        for (ArmorSet set : ArmorSets.ALL) {
            Identifier id = set.id().withPrefix("set_bonus/");
            for (ArmorSet.BonusAttribute bonus : set.bonusEffects()) {
                AttributeInstance attribute = player.getAttribute(bonus.attribute());
                if (attribute == null) {
                    continue;
                }
                if (set == wornSet) {
                    attribute.addOrUpdateTransientModifier(new AttributeModifier(id, bonus.amount(), bonus.operation()));
                } else {
                    attribute.removeModifier(id);
                }
            }
        }
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    /** Returning true cancels the attack. */
    private static boolean shouldIgnoreAttack(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WornArmor worn = WornArmor.of(player);
            return worn != null && worn.set().bonus().ignoresDamage(player, event.getSource());
        }
        return false;
    }

    private static void onHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            WornArmor worn = WornArmor.of(player);
            if (worn != null) {
                worn.set().bonus().onHurt(player, event.getSource());
            }
        }
    }
}
