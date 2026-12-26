package com.relicbound.item;

import net.minecraft.world.item.Item;

/** A weapon that only one boss drops. Whatever rarity it rolls, it always comes with its own ability. */
public final class BossWeaponItem extends Item {
    private final String abilityName;

    /** @param abilityName name of an ability affix */
    public BossWeaponItem(String abilityName, Item.Properties properties) {
        super(properties);
        this.abilityName = abilityName;
    }

    public String abilityName() {
        return this.abilityName;
    }
}
