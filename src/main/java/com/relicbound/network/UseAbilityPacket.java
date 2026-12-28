package com.relicbound.network;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.armor.WornArmor;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.mastery.Masteries;
import com.relicbound.primordial.PrimordialItem;
import com.relicbound.primordial.Primordials;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.BeastForms;
import com.relicbound.race.Race;
import com.relicbound.race.RaceNode;
import com.relicbound.race.Races;
import com.relicbound.race.ability.Breaths;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import com.relicbound.skill.Skills;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent;
import com.relicbound.soul.Downed;
import com.relicbound.soul.Ghosts;

/** Tells the server that the player pressed an ability key, or let go of one that has to be held. The server works out which ability, if any, that means. */
public record UseAbilityPacket(Source source, boolean released) {
    public UseAbilityPacket(Source source) {
        this(source, false);
    }

    public enum Source {
        ARMOR,
        HELD_ITEM,
        SKILL,
        ARTIFACT_1,
        ARTIFACT_2,
        ARTIFACT_3,
        RACE_1,
        RACE_2,
        RACE_3,
        RACE_4,
        RACE_5,
        MASTERY,
        /** Not an ability: a player who is down does not want to wait any longer. */
        GIVE_UP
    }

    /** Skill abilities grow with the player, up to 15 at level 150. */
    private static final int LEVELS_PER_ABILITY_LEVEL = 10;

    /** How much stronger the abilities of dragonborn are while they hold the item of their own element. */
    private static final int RESONANCE = 3;

    public static final StreamCodec<RegistryFriendlyByteBuf, UseAbilityPacket> STREAM_CODEC = StreamCodec.ofMember(
        (packet, buffer) -> buffer.writeEnum(packet.source).writeBoolean(packet.released), buffer -> new UseAbilityPacket(buffer.readEnum(Source.class), buffer.readBoolean()));

    void handle(CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null || !player.isAlive() || player.isSpectator() || Races.isChoosing(player)) {
            return;
        }
        if (Downed.isDowned(player)) {
            if (this.source == Source.GIVE_UP) {
                Downed.giveUp(player);
            } else if (this.source == Source.HELD_ITEM && !this.released) {
                Downed.useItem(player);
            }
            return;
        }
        if (Ghosts.isGhost(player)) {
            return;
        }
        if (this.released) {
            Breaths.release(player);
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
                // The greatest power of a primordial item, in either hand.
                for (ItemStack stack : List.of(player.getMainHandItem(), player.getOffhandItem())) {
                    if (stack.getItem() instanceof PrimordialItem) {
                        Primordials.usePower(player, stack, 2);
                        return;
                    }
                }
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
            case RACE_1, RACE_2, RACE_3, RACE_4, RACE_5 -> {
                ActiveRace active = Races.of(player);
                Race.AbilityUnlock unlock = active == null ? null : Races.powers(player).onKey(active.race(), this.source.ordinal() - Source.RACE_1.ordinal());
                if (unlock != null) {
                    useRacial(player, active, unlock);
                }
            }
            case MASTERY -> Masteries.useKey(player);
            case GIVE_UP -> {
            }
            case ARTIFACT_1, ARTIFACT_2, ARTIFACT_3 -> {
                ItemStack stack = Artifacts.worn(player, this.source.ordinal() - Source.ARTIFACT_1.ordinal());
                if (stack.getItem() instanceof ArtifactItem item) {
                    AbilityCooldowns.tryActivate(player, item.artifact().ability(), ArtifactItem.state(stack).abilityLevel());
                }
            }
        }
    }

    private static void useRacial(ServerPlayer player, ActiveRace race, Race.AbilityUnlock unlock) {
        int level = Progression.get(player).level();
        if (!unlock.isUnlocked(race.stage(), level)) {
            AbilityCooldowns.tell(player, race.stage() < unlock.stage()
                ? Component.translatable("gui.relicbound.race.needs_form", race.race().formName(race.id(), unlock.stage()))
                : Component.translatable("gui.relicbound.race.needs_level", unlock.level()));
            return;
        }
        if (Breaths.isActive(player)) {
            return;
        }
        BeastForms.Form form = BeastForms.form(player);
        RaceNode.Upgrade upgrade = Races.upgrade(player, unlock.ability());
        // Changing back is free.
        int cost = unlock.ability().endsForm(form) ? 0 : unlock.cost(upgrade);
        if (!BeastForms.canSpend(player, cost)) {
            AbilityCooldowns.tell(player, BeastForms.stamina(player) >= cost ? Component.translatable("gui.relicbound.stamina.exhausted")
                : Component.translatable("gui.relicbound.stamina.not_enough", unlock.ability().displayName()));
        } else if (AbilityCooldowns.tryActivate(player, unlock.ability(), level / LEVELS_PER_ABILITY_LEVEL + upgrade.power() + race.stage() + form.ordinal()
                + (Primordials.isResonating(player) ? RESONANCE : 0))) {
            BeastForms.spend(player, cost);
        }
    }
}
