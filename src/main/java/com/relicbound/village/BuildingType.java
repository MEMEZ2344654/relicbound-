package com.relicbound.village;

import com.relicbound.npc.NpcProfession;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

import java.util.List;
import java.util.Locale;

/** Buildings that villages add as they grow, and who moves in once they stand. */
public enum BuildingType implements StringRepresentable {
    STALL(2, 3, 2, List.of()),
    SMITHY(2, 4, 3, List.of(NpcProfession.BLACKSMITH)),
    COTTAGE(3, 4, 3, List.of(NpcProfession.FARMER)),
    WATCHTOWER(3, 3, 3, List.of(NpcProfession.HUNTER, NpcProfession.GUARD)),
    ARCHIVE(4, 5, 4, List.of(NpcProfession.SAGE)),
    BARRACKS(4, 4, 3, List.of(NpcProfession.GUARD, NpcProfession.GUARD)),
    MONUMENT(5, 4, 4, List.of());

    private final int villageLevel;
    private final int halfX;
    private final int halfZ;
    private final List<NpcProfession> residents;

    BuildingType(int villageLevel, int halfX, int halfZ, List<NpcProfession> residents) {
        this.villageLevel = villageLevel;
        this.halfX = halfX;
        this.halfZ = halfZ;
        this.residents = residents;
    }

    /** The village level that brings it. */
    public int villageLevel() {
        return this.villageLevel;
    }

    /** Half the size of the ground it needs, before it is turned. The front faces positive Z. */
    int halfX() {
        return this.halfX;
    }

    int halfZ() {
        return this.halfZ;
    }

    public List<NpcProfession> residents() {
        return this.residents;
    }

    public Component displayName() {
        return Component.translatable("building.relicbound." + this.getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
