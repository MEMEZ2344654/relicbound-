package com.relicbound.artifact;

import com.relicbound.Relicbound;
import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.AttributeAffix;
import com.relicbound.network.ArtifactsPacket;
import com.relicbound.network.ModNetwork;
import com.relicbound.progression.Progression;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * A player's own inventory for artifacts: the worn ones first, then some space to keep more. Artifacts are bound to their
 * owner, so nothing in it is dropped on death.
 */
public final class ArtifactPouch extends SimpleContainer {
    public static final int STORAGE = 12;
    public static final int SIZE = Artifacts.SLOTS + STORAGE;

    private static final String SAVE_KEY = "relicbound:artifacts";
    /** Pouches of players who are online. */
    private static final Map<UUID, ArtifactPouch> LOADED = new HashMap<>();

    /** Attributes that some artifact changes. */
    private static final Set<Holder<Attribute>> ATTRIBUTES = new HashSet<>();

    static {
        for (Artifact artifact : Artifacts.ALL) {
            for (List<Artifact.Effect> effects : List.of(artifact.powers(), artifact.curses())) {
                effects.forEach(effect -> {
                    if (effect.affix() instanceof AttributeAffix affix) {
                        ATTRIBUTES.add(affix.attribute());
                    }
                });
            }
        }
    }

    private final ServerPlayer owner;
    private boolean loading;

    private ArtifactPouch(ServerPlayer owner) {
        super(SIZE);
        this.owner = owner;
        this.load();
    }

    public static ArtifactPouch of(ServerPlayer player) {
        ArtifactPouch pouch = LOADED.get(player.getUUID());
        // Respawning makes a new player object, which brings the saved artifacts along.
        if (pouch == null || pouch.owner != player) {
            pouch = new ArtifactPouch(player);
            LOADED.put(player.getUUID(), pouch);
        }
        return pouch;
    }

    static void unload(Player player) {
        LOADED.remove(player.getUUID());
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    /** Puts an artifact into the first free worn slot, or into storage. Returns false if there is no space. */
    boolean store(ItemStack stack) {
        for (int slot = 0; slot < SIZE; slot++) {
            if (this.getItem(slot).isEmpty() && this.accepts(slot, stack)) {
                this.setItem(slot, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    /** Two of the same kind can not be worn together. */
    public boolean accepts(int slot, ItemStack stack) {
        if (!(stack.getItem() instanceof ArtifactItem)) {
            return false;
        }
        if (slot >= Artifacts.SLOTS) {
            return true;
        }
        for (int other = 0; other < Artifacts.SLOTS; other++) {
            if (other != slot && this.getItem(other).is(stack.getItem())) {
                return false;
            }
        }
        return Artifacts.isSlotOpen(this.owner, slot);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (!this.loading) {
            this.save();
            this.refresh();
        }
    }

    /** Brings attributes and the client in line with what is worn. */
    void refresh() {
        List<ItemStack> worn = new ArrayList<>();
        int count = 0;
        for (int slot = 0; slot < Artifacts.SLOTS; slot++) {
            ItemStack stack = Artifacts.worn(this.owner, slot);
            worn.add(this.getItem(slot).copy());
            count += stack.isEmpty() ? 0 : 1;
            Identifier id = Identifier.fromNamespaceAndPath(Relicbound.MOD_ID, "artifact/" + slot);
            Map<Holder<Attribute>, AttributeModifier> wanted = new HashMap<>();
            if (stack.getItem() instanceof ArtifactItem item) {
                ArtifactState state = ArtifactItem.state(stack);
                for (List<AffixRoll> rolls : List.of(item.artifact().powers(state), item.artifact().curses(state))) {
                    for (AffixRoll roll : rolls) {
                        if (roll.affix() instanceof AttributeAffix affix) {
                            wanted.put(affix.attribute(), new AttributeModifier(id, roll.value(), affix.operation()));
                        }
                    }
                }
            }
            for (Holder<Attribute> attribute : ATTRIBUTES) {
                AttributeInstance instance = this.owner.getAttribute(attribute);
                if (instance == null) {
                    continue;
                }
                AttributeModifier modifier = wanted.get(attribute);
                if (modifier == null) {
                    instance.removeModifier(id);
                } else if (!modifier.equals(instance.getModifier(id))) {
                    // Saved with the player, so that health is not cut while joining.
                    instance.addOrReplacePermanentModifier(modifier);
                }
            }
        }
        if (this.owner.getHealth() > this.owner.getMaxHealth()) {
            this.owner.setHealth(this.owner.getMaxHealth());
        }
        ModNetwork.sendToPlayer(this.owner, new ArtifactsPacket(worn, ArtifactEvents.souls(this.owner)));
        if (count > 0) {
            Progression.award(this.owner, "progression/first_artifact");
        }
        if (count == Artifacts.SLOTS) {
            Progression.award(this.owner, "progression/three_artifacts");
        }
    }

    // --- Saving ----------------------------------------------------------------------------------------------------

    /** Kept in the part of a player's data that Forge carries over when they respawn. */
    private void save() {
        ItemStack.OPTIONAL_CODEC.listOf().encodeStart(this.owner.registryAccess().createSerializationContext(NbtOps.INSTANCE), List.copyOf(this.getItems()))
            .ifSuccess(tag -> {
                CompoundTag persisted = this.owner.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
                persisted.put(SAVE_KEY, tag);
                this.owner.getPersistentData().put(ServerPlayer.PERSISTED_NBT_TAG, persisted);
            });
    }

    private void load() {
        Tag tag = this.owner.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG).get(SAVE_KEY);
        if (tag == null) {
            return;
        }
        this.loading = true;
        List<ItemStack> saved = ItemStack.OPTIONAL_CODEC.listOf().parse(this.owner.registryAccess().createSerializationContext(NbtOps.INSTANCE), tag)
            .resultOrPartial().orElse(List.of());
        for (int slot = 0; slot < Math.min(SIZE, saved.size()); slot++) {
            this.setItem(slot, saved.get(slot).copy());
        }
        this.loading = false;
    }
}
