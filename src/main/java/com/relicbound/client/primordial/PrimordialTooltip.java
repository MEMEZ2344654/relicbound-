package com.relicbound.client.primordial;

import com.relicbound.client.ModKeys;
import com.relicbound.primordial.PrimordialAbility;
import com.relicbound.primordial.PrimordialBond;
import com.relicbound.primordial.PrimordialElement;
import com.relicbound.primordial.PrimordialItem;
import com.relicbound.primordial.PrimordialPowers;
import com.relicbound.primordial.Primordials;
import com.relicbound.progression.Progression;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/** The tooltip of primordial items. Name and rarity move like the element itself. */
public final class PrimordialTooltip {
    private static final int LINE_WIDTH = 200;
    private static final int PASSIVES = 3;

    private PrimordialTooltip() {
    }

    public static void add(ItemTooltipEvent event) {
        if (!(event.getItemStack().getItem() instanceof PrimordialItem item) || event.getToolTip().isEmpty()) {
            return;
        }
        PrimordialElement element = item.element();
        Player player = event.getEntity();
        boolean details = Minecraft.getInstance().hasShiftDown();
        List<Component> lines = new ArrayList<>();
        lines.add(flowing(Component.translatable("primordial.relicbound.rarity", element.displayName().getString()).getString(), 0xFFFFFF, element.color(), 0.6F).withStyle(ChatFormatting.BOLD));
        if (!details) {
            // Both together would not fit on small screens.
            wrap(lines, element.text("lore"), ChatFormatting.GRAY, true);
            lines.add(Component.empty());
        }

        List<PrimordialAbility> powers = PrimordialPowers.of(element);
        for (int power = 0; power < powers.size(); power++) {
            int level = player == null ? 0 : Primordials.requiredLevel(player, element, power);
            boolean awake = player == null || Progression.meetsLevel(player, level);
            MutableComponent line = Component.literal(power == 2 ? "✦ " : "◆ ").append(powers.get(power).displayName()).withColor(awake ? element.color() : 0x777777)
                .append(Component.literal(" [").append(keyName(power)).append("]").withStyle(ChatFormatting.GRAY));
            lines.add(awake ? line : line.append(Component.literal(" ").append(Component.translatable("gui.relicbound.gate.level", level)).withStyle(ChatFormatting.RED)));
            if (details) {
                wrap(lines, powers.get(power).description(), ChatFormatting.DARK_GRAY, false);
            }
        }
        wrap(lines, Component.translatable("primordial.relicbound.special", element.text("special")), ChatFormatting.WHITE, false);
        if (details) {
            for (int passive = 1; passive <= PASSIVES; passive++) {
                lines.add(Component.literal("• ").append(element.text("passive." + passive)).withStyle(ChatFormatting.GREEN));
            }
            lines.add(Component.translatable("primordial.relicbound.strong", element.beats().displayName(), element.beatenBy().displayName()).withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("primordial.relicbound.place", element.text("home"), element.text("fades")).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("tooltip.relicbound.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
        }
        if (player != null) {
            PrimordialElement blood = PrimordialElement.ofBlood(player);
            if (blood == element) {
                wrap(lines, element.text("dragon"), ChatFormatting.GOLD, false);
            } else if (blood != null && element.beats() == blood) {
                wrap(lines, Component.translatable("primordial.relicbound.dragon_resists"), ChatFormatting.RED, false);
            }
        }
        PrimordialBond bond = PrimordialItem.bond(event.getItemStack());
        if (bond != null) {
            boolean own = player == null || Primordials.isOwner(player, event.getItemStack());
            lines.add(Component.translatable("primordial.relicbound.bound", bond.ownerName(), bond.day()).withStyle(own ? ChatFormatting.DARK_AQUA : ChatFormatting.RED));
        }
        event.getToolTip().set(0, flowing(event.getItemStack().getHoverName().getString(), element.color(), element.lightColor(), 1.0F));
        event.getToolTip().addAll(1, lines);
    }

    /** How to use a power, short enough for a tooltip. */
    public static Component keyName(int power) {
        return power == 2 ? ModKeys.ITEM_ABILITY.getTranslatedKeyMessage() : Component.translatable(power == 0 ? "primordial.relicbound.use" : "primordial.relicbound.sneak_use");
    }

    /** Long texts go on in the next line. */
    private static void wrap(List<Component> lines, Component text, ChatFormatting style, boolean italic) {
        Minecraft.getInstance().font.getSplitter().splitLines(text, LINE_WIDTH, Style.EMPTY).forEach(line -> {
            MutableComponent part = Component.literal(line.getString()).withStyle(style);
            lines.add(italic ? part.withStyle(ChatFormatting.ITALIC) : part);
        });
    }

    /** Two colors that run through the letters like waves. */
    public static MutableComponent flowing(String text, int first, int second, float speed) {
        MutableComponent name = Component.empty();
        float time = Util.getMillis() / 1500.0F * speed;
        for (int index = 0; index < text.length(); index++) {
            float wave = 0.5F + 0.5F * Mth.sin((time - index / 11.0F) * Mth.TWO_PI);
            name.append(Component.literal(String.valueOf(text.charAt(index))).withColor(ARGB.srgbLerp(wave * wave, ARGB.opaque(first), ARGB.opaque(second)) & 0xFFFFFF));
        }
        return name;
    }
}
