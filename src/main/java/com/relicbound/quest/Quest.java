package com.relicbound.quest;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.item.ModItems;
import com.relicbound.npc.NpcProfession;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Optional;
import java.util.UUID;

/**
 * A quest that is offered to a player or that they are working on. It holds everything it needs, so it can still be finished
 * after its template changed.
 *
 * @param id        different for every offer
 * @param recipient who gets the parcel, only for deliveries
 */
public record Quest(String id, Identifier template, QuestType type, String target, int count, int progress, QuestRewards rewards, Person giver,
                    Optional<Person> recipient, boolean story) {
    /** Someone in a village. People are found again by their profession, in case someone new took over. */
    public record Person(UUID village, String villageName, BlockPos villagePos, NpcProfession profession, String name) {
        static final Codec<Person> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("village").forGetter(Person::village),
            Codec.STRING.fieldOf("village_name").forGetter(Person::villageName),
            BlockPos.CODEC.fieldOf("village_pos").forGetter(Person::villagePos),
            NpcProfession.CODEC.fieldOf("profession").forGetter(Person::profession),
            Codec.STRING.fieldOf("name").forGetter(Person::name)
        ).apply(instance, Person::new));
    }

    public static final Codec<Quest> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        Codec.STRING.fieldOf("id").forGetter(Quest::id),
        Identifier.CODEC.fieldOf("template").forGetter(Quest::template),
        QuestType.CODEC.fieldOf("type").forGetter(Quest::type),
        Codec.STRING.fieldOf("target").forGetter(Quest::target),
        Codec.INT.fieldOf("count").forGetter(Quest::count),
        Codec.INT.optionalFieldOf("progress", 0).forGetter(Quest::progress),
        QuestRewards.CODEC.fieldOf("rewards").forGetter(Quest::rewards),
        Person.CODEC.fieldOf("giver").forGetter(Quest::giver),
        Person.CODEC.optionalFieldOf("recipient").forGetter(Quest::recipient),
        Codec.BOOL.optionalFieldOf("story", false).forGetter(Quest::story)
    ).apply(instance, Quest::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Quest> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

    Quest withProgress(int newProgress) {
        return new Quest(this.id, this.template, this.type, this.target, this.count, Math.min(newProgress, this.count), this.rewards, this.giver, this.recipient, this.story);
    }

    /** Who to talk to once it is done. */
    public Person turnIn() {
        return this.recipient.orElse(this.giver);
    }

    // --- Progress --------------------------------------------------------------------------------------------------

    /** Items are counted when asked, because players may use them up again. */
    public int progress(Player player) {
        return switch (this.type) {
            case GATHER -> Math.min(this.count, player.getInventory().clearOrCountMatchingItems(this::wants, 0, player.inventoryMenu.getCraftSlots()));
            case DELIVER -> player.getInventory().countItem(ModItems.SEALED_PARCEL.get()) > 0 ? 1 : 0;
            case SLAY, DUNGEON -> this.progress;
        };
    }

    public boolean isDone(Player player) {
        return this.progress(player) >= this.count;
    }

    public boolean wants(ItemStack stack) {
        if (this.target.startsWith("#")) {
            return stack.is(TagKey.create(Registries.ITEM, Identifier.parse(this.target.substring(1))));
        }
        return stack.is(this.item());
    }

    public boolean counts(EntityType<?> mob) {
        if (this.target.startsWith("#")) {
            return mob.is(TagKey.create(Registries.ENTITY_TYPE, Identifier.parse(this.target.substring(1))));
        }
        return EntityType.getKey(mob).toString().equals(this.target);
    }

    private Item item() {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(this.target));
    }

    /** Any item of the tag that is asked for. */
    private Item example() {
        return BuiltInRegistries.ITEM.get(TagKey.create(Registries.ITEM, Identifier.parse(this.target.substring(1))))
            .filter(items -> items.size() > 0).map(items -> items.get(0).value()).orElse(Items.CHEST);
    }

    // --- Text ------------------------------------------------------------------------------------------------------

    private String key(String part) {
        return "quest." + this.template.getNamespace() + "." + this.template.getPath().replace('/', '.') + "." + part;
    }

    public Component title() {
        return Component.translatable(this.key("title"));
    }

    public Component description() {
        return Component.translatable(this.key("description"), this.giver.villageName, this.turnIn().name, this.turnIn().villageName);
    }

    /** A short line such as "Defeat: Zombie". */
    public Component objective() {
        return Component.translatable("quest_type.relicbound." + this.type.getSerializedName(), this.targetName());
    }

    private Component targetName() {
        if (this.type == QuestType.DELIVER) {
            return Component.translatable("quest_type.relicbound.deliver.to", this.turnIn().name, this.turnIn().villageName);
        }
        if (this.type == QuestType.DUNGEON) {
            return Component.translatable(this.target.equals("any") ? "quest_target.relicbound.any_dungeon" : "dungeon.relicbound." + this.target);
        }
        if (this.target.startsWith("#")) {
            Identifier tag = Identifier.parse(this.target.substring(1));
            return Component.translatable("quest_target." + tag.getNamespace() + "." + tag.getPath().replace('/', '.'));
        }
        if (this.type == QuestType.GATHER) {
            return new ItemStack(this.item()).getHoverName();
        }
        return BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(this.target)).getDescription();
    }

    public ItemStack icon() {
        return switch (this.type) {
            case SLAY -> new ItemStack(Items.IRON_SWORD);
            case GATHER -> new ItemStack(this.target.startsWith("#") ? this.example() : this.item());
            case DUNGEON -> new ItemStack(ModItems.RUSTED_KEY.get());
            case DELIVER -> new ItemStack(ModItems.SEALED_PARCEL.get());
        };
    }
}
