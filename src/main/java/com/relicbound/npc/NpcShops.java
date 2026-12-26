package com.relicbound.npc;

import com.relicbound.Relicbound;
import com.relicbound.config.ServerConfig;
import com.relicbound.item.ModItems;
import com.relicbound.loot.GearRoller;
import com.relicbound.race.ActiveRace;
import com.relicbound.race.Races;
import com.relicbound.rarity.Gear;
import com.relicbound.rarity.RolledGear;
import com.relicbound.village.Settlement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ItemLike;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Decides what shops have in stock, and what it costs a certain player. */
public final class NpcShops {
    private static final TagKey<Item> COMMON_GEAR = tag("loot/common");
    private static final TagKey<Item> FINE_GEAR = tag("loot/fine");
    private static final TagKey<Item> ARTIFACTS = tag("artifacts");

    private static final int GEAR_PRICE = 8;
    private static final int GEAR_PRICE_PER_RANK = 7;
    private static final float FESTIVAL_DISCOUNT = 0.2F;
    private static final float COIN_DISCOUNT = 0.1F;
    private static final int MAX_PRICE = 64;

    private NpcShops() {
    }

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, name));
    }

    // --- Stock -----------------------------------------------------------------------------------------------------

    /** @param level level of the village. Better ones have better shops */
    static MerchantOffers stock(NpcProfession profession, int level, RandomSource random) {
        List<MerchantOffer> always = new ArrayList<>();
        List<MerchantOffer> sometimes = new ArrayList<>();
        int extra = 3;
        switch (profession) {
            case MERCHANT -> {
                always.add(buys(Items.PAPER, 24, 1));
                always.add(buys(Items.LEATHER, 8, 1));
                always.add(sells(Items.TORCH, 16, 1, 12));
                always.add(sells(Items.ENDER_PEARL, 1, 4, 4));
                sometimes.add(sells(Items.NAME_TAG, 1, 10, 1));
                sometimes.add(sells(Items.SADDLE, 1, 8, 1));
                sometimes.add(sells(Items.EXPERIENCE_BOTTLE, 2, 5, 6));
                sometimes.add(sells(Items.SLIME_BALL, 3, 3, 6));
                sometimes.add(sells(Items.GLOWSTONE, 4, 3, 6));
                sometimes.add(sells(Items.QUARTZ, 12, 3, 6));
                sometimes.add(buys(Items.GLASS, 16, 1));
                sometimes.add(buys(Items.STRING, 14, 1));
                sometimes.add(buys(Items.COPPER_INGOT, 16, 1));
                if (level >= 2) {
                    always.add(sells(ModItems.RUSTED_KEY.get(), 1, 9, 2));
                    sometimes.add(sells(ModItems.HOMEWARD_BELL.get(), 1, 48, 1));
                }
                extra = 4;
            }
            case FARMER -> {
                always.add(sells(Items.BREAD, 6, 1, 12));
                always.add(buys(Items.WHEAT, 20, 1));
                always.add(buys(Items.CARROT, 22, 1));
                always.add(buys(Items.POTATO, 26, 1));
                sometimes.add(sells(Items.GOLDEN_CARROT, 3, 3, 8));
                sometimes.add(sells(Items.COOKED_BEEF, 6, 3, 8));
                sometimes.add(sells(Items.PUMPKIN_PIE, 4, 1, 8));
                sometimes.add(sells(Items.HONEY_BOTTLE, 2, 2, 6));
                sometimes.add(sells(Items.BONE_MEAL, 16, 2, 8));
                sometimes.add(sells(Items.GOLDEN_APPLE, 1, 10, 2));
                sometimes.add(buys(Items.MELON_SLICE, 32, 1));
                sometimes.add(buys(Items.EGG, 16, 1));
            }
            case BLACKSMITH -> {
                always.add(buys(Items.COAL, 16, 1));
                always.add(buys(Items.IRON_INGOT, 6, 1));
                always.add(sells(ModItems.RUNESTEEL_INGOT.get(), 1, 3, 12));
                for (int piece = 0; piece < 2 + level / 2; piece++) {
                    always.add(gear(level >= 3 && piece == 0 ? FINE_GEAR : COMMON_GEAR, level >= 4 ? 2 : level >= 3 ? 1 : 0, random));
                }
                sometimes.add(sells(ModItems.RUNE_PLATE.get(), 1, 9, 4));
                sometimes.add(sells(ModItems.EMBER_CORE.get(), 1, 16, 2));
                sometimes.add(sells(ModItems.STORM_SHARD.get(), 1, 16, 2));
                sometimes.add(buys(Items.LAVA_BUCKET, 1, 2));
                if (level >= 4) {
                    sometimes.add(sells(ModItems.HONING_STONE.get(), 1, 32, 1));
                    sometimes.add(sells(ModItems.TIDE_PEARL.get(), 1, 18, 2));
                }
                extra = 2;
            }
            case HUNTER -> {
                always.add(sells(Items.ARROW, 16, 1, 12));
                always.add(buys(Items.ROTTEN_FLESH, 24, 1));
                always.add(buys(Items.BONE, 16, 1));
                always.add(gear(COMMON_GEAR, 1, random));
                sometimes.add(sells(Items.SPECTRAL_ARROW, 8, 2, 8));
                sometimes.add(sells(Items.SHIELD, 1, 5, 2));
                sometimes.add(buys(Items.GUNPOWDER, 10, 1));
                sometimes.add(buys(Items.SPIDER_EYE, 10, 1));
                sometimes.add(buys(Items.ENDER_PEARL, 4, 2));
                sometimes.add(sells(ModItems.RUSTED_KEY.get(), 1, 8, 2));
            }
            case SAGE -> {
                always.add(buys(Items.LAPIS_LAZULI, 14, 1));
                always.add(buys(Items.AMETHYST_SHARD, 12, 1));
                always.add(sells(ModItems.CURSED_SHARD.get(), 1, 6, 6));
                always.add(sells(Items.EXPERIENCE_BOTTLE, 3, 6, 8));
                always.add(sells(ModItems.RUNED_KEY.get(), 1, 26, 1));
                sometimes.add(sells(ModItems.WHISPERING_COMPASS.get(), 1, 24, 1));
                sometimes.add(sells(ModItems.FATE_RUNE.get(), 1, 28, 1));
                sometimes.add(sells(ModItems.VOID_ESSENCE.get(), 1, 22, 2));
                sometimes.add(sells(ModItems.SCROLL_OF_INSIGHT.get(), 1, 36, 1));
                if (level >= Settlement.MAX_LEVEL) {
                    always.add(sells(ModItems.NIGHTMARE_KEY.get(), 1, 56, 1));
                    sometimes.add(artifact(random));
                }
            }
            case WANDERER -> {
                for (int piece = 0; piece < 2; piece++) {
                    always.add(gear(FINE_GEAR, 2, random));
                }
                sometimes.add(artifact(random));
                sometimes.add(sells(ModItems.CURSED_SHARD.get(), 2, 10, 4));
                sometimes.add(sells(ModItems.FATE_RUNE.get(), 1, 24, 1));
                sometimes.add(sells(ModItems.RUNED_KEY.get(), 1, 22, 1));
                sometimes.add(sells(ModItems.SETTLEMENT_CHARTER.get(), 1, 40, 1));
                sometimes.add(sells(ModItems.VOID_ESSENCE.get(), 1, 18, 2));
                sometimes.add(sells(ModItems.STORM_SHARD.get(), 1, 14, 2));
                sometimes.add(sells(Items.DIAMOND, 1, 12, 4));
                sometimes.add(buys(Items.GOLD_INGOT, 4, 1));
                sometimes.add(buys(Items.EMERALD_BLOCK, 1, 9));
                extra = 5;
            }
            case STEWARD, GUARD -> {
            }
        }
        MerchantOffers offers = new MerchantOffers();
        offers.addAll(always);
        for (int index = 0; index < extra && !sometimes.isEmpty(); index++) {
            offers.add(sometimes.remove(random.nextInt(sometimes.size())));
        }
        return offers;
    }

    private static MerchantOffer sells(ItemLike item, int count, int price, int times) {
        return new MerchantOffer(new ItemCost(Items.EMERALD, price), new ItemStack(item, count), times, 0, 0.0F);
    }

    private static MerchantOffer buys(ItemLike item, int count, int pay) {
        return new MerchantOffer(new ItemCost(item, count), new ItemStack(Items.EMERALD, pay), 12, 0, 0.0F);
    }

    private static MerchantOffer gear(TagKey<Item> tag, int minRank, RandomSource random) {
        Item item = BuiltInRegistries.ITEM.get(tag).flatMap(gear -> gear.getRandomElement(random)).map(holder -> holder.value()).orElse(Items.IRON_SWORD);
        ItemStack stack = new ItemStack(item);
        GearRoller.roll(stack, GearRoller.Source.CRAFTED, 0.0F, minRank, random);
        RolledGear rolled = Gear.get(stack);
        int rank = rolled == null ? 0 : rolled.rarity().rank();
        int price = GEAR_PRICE + GEAR_PRICE_PER_RANK * rank + (tag == FINE_GEAR ? 8 : 0);
        return new MerchantOffer(new ItemCost(Items.EMERALD, Math.min(MAX_PRICE, price)), stack, 1, 0, 0.0F);
    }

    /** Artifacts also cost a heart, so the shop can not replace the bosses. */
    private static MerchantOffer artifact(RandomSource random) {
        Item item = BuiltInRegistries.ITEM.get(ARTIFACTS).flatMap(artifacts -> artifacts.getRandomElement(random)).map(holder -> holder.value()).orElse(Items.DIAMOND);
        return new MerchantOffer(new ItemCost(Items.EMERALD, 48), Optional.of(new ItemCost(ModItems.CURSED_HEART.get())), new ItemStack(item), 1, 0, 0.0F);
    }

    // --- Prices ----------------------------------------------------------------------------------------------------

    /** Share taken off everything that costs emeralds. Can be negative. */
    static float discount(ServerPlayer player, Personality personality, @Nullable Settlement village) {
        float discount = -personality.markup();
        if (village != null) {
            discount += village.standing(player).discount() + (village.isFestive() ? FESTIVAL_DISCOUNT : 0.0F);
        }
        ActiveRace race = Races.of(player);
        if (race != null) {
            discount -= race.race().prices();
        }
        if (player.getInventory().countItem(ModItems.LUCKY_COIN.get()) > 0) {
            discount += COIN_DISCOUNT;
        }
        return discount;
    }

    static void setPrices(MerchantOffers offers, float discount) {
        double factor = (1.0 - discount) * ServerConfig.SHOP_PRICES.get();
        for (MerchantOffer offer : offers) {
            offer.resetSpecialPriceDiff();
            int base = offer.getBaseCostA().getCount();
            if (offer.getBaseCostA().is(Items.EMERALD)) {
                offer.setSpecialPriceDiff(Math.clamp(Math.round(base * factor), 1, MAX_PRICE) - base);
            }
        }
    }
}
