package com.relicbound.client.screen;

import com.relicbound.ability.Ability;
import com.relicbound.ability.AbilityCooldowns;
import com.relicbound.affix.AbilityAffix;
import com.relicbound.Relicbound;
import com.relicbound.armor.WornArmor;
import com.relicbound.artifact.ArtifactItem;
import com.relicbound.artifact.Artifacts;
import com.relicbound.artifact.ClientArtifacts;
import com.relicbound.client.ModKeys;
import com.relicbound.client.primordial.PrimordialTooltip;
import com.relicbound.mastery.Masteries;
import com.relicbound.primordial.PrimordialAbility;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialPowers;
import com.relicbound.primordial.Primordials;
import com.relicbound.progression.Progression;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.ClientRaces;
import com.relicbound.race.Race;
import com.relicbound.race.RacePowers;
import com.relicbound.race.Races;
import com.relicbound.race.ability.RacialAbility;
import com.relicbound.rarity.Gear;
import com.relicbound.skill.Skills;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.stream.IntStream;

/** Shows the abilities of the worn armor, the held item, the chosen skill and worn artifacts next to the hotbar: the key when ready, or the seconds left. */
public final class AbilityOverlay {
    private static final int SIZE = 20;
    private static final int ICON_SIZE = 16;
    /** Distance from the middle of the screen, clear of the hotbar, the off hand and the attack indicator. */
    private static final int OFFSET_X = 122;
    /** Their labels are longer. */
    private static final int PRIMORDIAL_SPACING = 28;
    /** Racial abilities next to each other. */
    private static final int RACE_ROW = 3;

    private AbilityOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui || player.isSpectator()) {
            return;
        }
        int x = graphics.guiWidth() / 2 + OFFSET_X;
        float partialTick = delta.getGameTimeDeltaPartialTick(false);
        WornArmor worn = WornArmor.of(player);
        if (worn != null) {
            renderAbility(graphics, player, worn.set().ability(), ModKeys.ARMOR_ABILITY, x, partialTick);
        }
        Ability held = AbilityAffix.find(Gear.get(player.getMainHandItem()));
        if (held != null) {
            renderAbility(graphics, player, held, ModKeys.ITEM_ABILITY, x + SIZE + 3, partialTick);
        }
        Ability skill = Skills.equippedAbility(Progression.get(player));
        if (skill != null) {
            renderAbility(graphics, player, skill, ModKeys.SKILL_ABILITY, x + 2 * (SIZE + 3), partialTick);
        }
        renderRace(graphics, player, x, partialTick);
        renderTechnique(graphics, player, x, partialTick);
        renderPrimordial(graphics, player, graphics.guiWidth() / 2 - OFFSET_X - 3 * PRIMORDIAL_SPACING + PRIMORDIAL_SPACING - SIZE, partialTick);
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            ItemStack stack = Artifacts.worn(player, slot);
            if (stack.getItem() instanceof ArtifactItem item) {
                renderArtifact(graphics, player, stack, item, slot, x + slot * (SIZE + 3), partialTick);
            }
        }
    }

    /** The powers of a held primordial item are on the other side of the hotbar. */
    private static void renderPrimordial(GuiGraphics graphics, Player player, int x, float partialTick) {
        PrimordialElement element = Primordials.held(player);
        if (element == null) {
            return;
        }
        int y = graphics.guiHeight() - 2 * SIZE - 13;
        for (int power = 0; power < PrimordialPowers.of(element).size(); power++) {
            if (Progression.meetsLevel(player, Primordials.requiredLevel(player, element, power))) {
                Ability ability = PrimordialPowers.of(element).get(power);
                int left = x + power * PRIMORDIAL_SPACING;
                Component key = power == 1 ? Component.translatable("primordial.relicbound.sneak") : PrimordialTooltip.keyName(power);
                renderFrame(graphics, player, ability, key, left, y, partialTick,
                    () -> graphics.blit(RenderPipelines.GUI_TEXTURED, icon(ability), left + 2, y + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE));
            }
        }
    }

    /** What the held weapon can do is next to the last racial abilities. While sneaking, that is something else. */
    private static void renderTechnique(GuiGraphics graphics, Player player, int x, float partialTick) {
        Ability technique = Masteries.onKey(player, player.isShiftKeyDown());
        if (technique != null) {
            int left = x + 2 * (SIZE + 3);
            int top = graphics.guiHeight() - 4 * SIZE - 37 + (hasArtifacts(player) ? 0 : SIZE + 12);
            // The full name of the usual key is too long.
            Component key = ModKeys.MASTERY.isDefault() ? Component.translatable("key.relicbound.mastery.alt") : ModKeys.MASTERY.getTranslatedKeyMessage();
            renderFrame(graphics, player, technique, key, left, top, partialTick,
                () -> graphics.blit(RenderPipelines.GUI_TEXTURED, icon(technique), left + 2, top + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE));
        }
    }

    private static boolean hasArtifacts(Player player) {
        return IntStream.range(0, Artifacts.SLOTS).anyMatch(slot -> !Artifacts.worn(player, slot).isEmpty());
    }

    /** Racial abilities have the row above the artifacts, and one more if there are many. Locked ones are not shown. */
    private static void renderRace(GuiGraphics graphics, Player player, int x, float partialTick) {
        ActiveRace race = Races.of(player);
        if (race == null) {
            return;
        }
        int level = Progression.get(player).level();
        int y = graphics.guiHeight() - (hasArtifacts(player) ? 3 * SIZE + 25 : 2 * SIZE + 13);
        RacePowers powers = Races.powers(player);
        for (int index = 0; index < RacePowers.SLOTS; index++) {
            Race.AbilityUnlock unlock = powers.onKey(race.race(), index);
            if (unlock != null && unlock.isUnlocked(race.stage(), level)) {
                int left = x + index % RACE_ROW * (SIZE + 3);
                int top = y - index / RACE_ROW * (SIZE + 12);
                renderFrame(graphics, player, unlock.ability(), ModKeys.raceKey(index), left, top, partialTick,
                    () -> graphics.blit(RenderPipelines.GUI_TEXTURED, icon(unlock.ability()), left + 2, top + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE));
                if (ClientRaces.maxStamina() > 0 && ClientRaces.stamina() < unlock.cost(powers.upgrade(race.race(), unlock.ability()))) {
                    // Not enough stamina yet.
                    graphics.fill(left + 1, top + 1, left + SIZE - 1, top + SIZE - 1, 0x98400A14);
                }
            }
        }
    }

    /** Artifacts have a row of their own above the other abilities. */
    private static void renderArtifact(GuiGraphics graphics, Player player, ItemStack stack, ArtifactItem item, int slot, int x, float partialTick) {
        int y = graphics.guiHeight() - 2 * SIZE - 13;
        renderFrame(graphics, player, item.artifact().ability(), ModKeys.artifactKey(slot), x, y, partialTick, () -> graphics.renderFakeItem(stack, x + 2, y + 2));
        if (item.artifact() == Artifacts.GRAVE_LANTERN && ClientArtifacts.souls() > 0) {
            String souls = Integer.toString(ClientArtifacts.souls());
            Font font = Minecraft.getInstance().font;
            graphics.drawString(font, souls, x + SIZE - font.width(souls), y + SIZE - 8, 0xFFA8FFD0);
        }
    }

    private static void renderAbility(GuiGraphics graphics, Player player, Ability ability, KeyMapping key, int x, float partialTick) {
        int y = graphics.guiHeight() - SIZE - 1;
        renderFrame(graphics, player, ability, key, x, y, partialTick,
            () -> graphics.blit(RenderPipelines.GUI_TEXTURED, icon(ability), x + 2, y + 2, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE));
    }

    private static void renderFrame(GuiGraphics graphics, Player player, Ability ability, KeyMapping key, int x, int y, float partialTick, Runnable icon) {
        renderFrame(graphics, player, ability, key.getTranslatedKeyMessage(), x, y, partialTick, icon);
    }

    private static void renderFrame(GuiGraphics graphics, Player player, Ability ability, Component key, int x, int y, float partialTick, Runnable icon) {
        Font font = Minecraft.getInstance().font;
        float cooldown = AbilityCooldowns.remaining(player, ability, partialTick);

        if (ability instanceof PrimordialAbility power && cooldown <= 0) {
            PanelStyle.draw(graphics, "ability_primordial", x - 1, y - 1, SIZE + 2, SIZE + 2, ARGB.opaque(power.element().color()));
        } else {
            PanelStyle.draw(graphics, cooldown > 0 ? "ability_wait" : ability instanceof RacialAbility ? "ability_race" : "ability", x - 1, y - 1, SIZE + 2, SIZE + 2);
        }
        icon.run();

        if (cooldown > 0) {
            int covered = Mth.ceil(ICON_SIZE * cooldown);
            graphics.fill(x + 2, y + 2 + ICON_SIZE - covered, x + 2 + ICON_SIZE, y + 2 + ICON_SIZE, 0xB0000000);
            int seconds = Mth.ceil(cooldown * AbilityCooldowns.totalTicks(player, ability) / 20.0F);
            graphics.drawCenteredString(font, Integer.toString(seconds), x + SIZE / 2, y + 6, 0xFFFFFFFF);
        } else {
            int width = font.width(key) + 5;
            PanelStyle.draw(graphics, "key", x + SIZE / 2 - width / 2, y - 11, width, 11);
            graphics.drawString(font, key, x + SIZE / 2 - width / 2 + 3, y - 9, PanelStyle.TITLE, false);
        }
    }

    static Identifier icon(Ability ability) {
        return Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "textures/gui/ability/" + ability.name() + ".png");
    }
}
