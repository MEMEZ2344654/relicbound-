package com.relicbound.network;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.armor.WornArmor;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import com.relicbound.skill.Skills;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;

/** Tells the server that the player pressed an ability key. The server works out which ability, if any, that means. */
public record UseAbilityPacket(Source source) {
    public enum Source {
        ARMOR,
        HELD_ITEM,
        SKILL,
        ARTIFACT_1,
        ARTIFACT_2,
        ARTIFACT_3,
        RACE_1,
        RACE_2,
        RACE_3
    }

    /** Skill abilities grow with the player, up to 5 at level 50. */
    private static final int LEVELS_PER_ABILITY_LEVEL = 10;

    public static final StreamCodec<RegistryFriendlyByteBuf, UseAbilityPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> buffer.writeEnum(packet.source), buffer -> new UseAbilityPacket(buffer.readEnum(Source.class)));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator() || Races.isChoosing(player)) {
            return;
        }
        switch (this.source) {
            case ARMOR -> {
                WornArmor worn = WornArmor.of(player);
                if (worn != null) {
                    AbilityCooldowns.tryActivate(player, worn.set().ability(), worn.level());
                }
            }
            case HELD_ITEM -> {
                RolledGear gear = Gear.get(player.getMainHandItem());
                Ability ability = AbilityAffix.find(gear);
                if (ability != null) {
                    AbilityCooldowns.tryActivate(player, ability, gear.rarity().abilityLevel());
                }
            }
            case SKILL -> {
                PlayerProgress progress = Progression.get(player);
                Ability ability = Skills.equippedAbility(progress);
                if (ability != null) {
                    AbilityCooldowns.tryActivate(player, ability, progress.level() / LEVELS_PER_ABILITY_LEVEL);
                }
            }
            case RACE_1, RACE_2, RACE_3 -> {
                ActiveRace active = Races.of(player);
                int index = this.source.ordinal() - Source.RACE_1.ordinal();
                int level = Progression.get(player).level();
                if (active != null && index < active.race().abilities().size() && active.race().abilities().get(index).isUnlocked(active.stage(), level)) {
                    AbilityCooldowns.tryActivate(player, active.race().abilities().get(index).ability(), level / LEVELS_PER_ABILITY_LEVEL + active.stage());
                }
            }
            case ARTIFACT_1, ARTIFACT_2, ARTIFACT_3 -> {
                ItemStack stack = Artifacts.worn(player, this.source.ordinal() - Source.ARTIFACT_1.ordinal());
                if (stack.getItem() instanceof ArtifactItem item) {
                    AbilityCooldowns.tryActivate(player, item.artifact().ability(), ArtifactItem.state(stack).abilityLevel());
                }
            }
        }
    }
}
