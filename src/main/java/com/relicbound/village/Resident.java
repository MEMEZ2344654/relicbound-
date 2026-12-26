package com.relicbound.village;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.relicbound.npc.NpcNames;
import com.relicbound.npc.NpcProfession;
import com.relicbound.npc.Personality;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;

import java.util.Optional;
import java.util.UUID;

/** Someone who lives in a village. The village remembers them, so that they can come back if they get lost. */
public final class Resident {
    static final Codec<Resident> CODEC = RecordCodecBuilder.create(instance -> instance.group(
        UUIDUtil.CODEC.optionalFieldOf("entity").forGetter(resident -> Optional.ofNullable(resident.entity)),
        NpcProfession.CODEC.fieldOf("profession").forGetter(resident -> resident.profession),
        Personality.CODEC.fieldOf("personality").forGetter(resident -> resident.personality),
        Codec.STRING.fieldOf("name").forGetter(resident -> resident.name),
        Codec.INT.fieldOf("look").forGetter(resident -> resident.look),
        BlockPos.CODEC.fieldOf("place").forGetter(resident -> resident.place),
        Codec.LONG.fieldOf("returns_at").forGetter(resident -> resident.returnsAt)
    ).apply(instance, (entity, profession, personality, name, look, place, returnsAt) ->
        new Resident(entity.orElse(null), profession, personality, name, look, place, returnsAt)));

    private UUID entity;
    private final NpcProfession profession;
    private Personality personality;
    private String name;
    private int look;
    private BlockPos place;
    private long returnsAt;
    /** Ticks since their body was last seen. */
    int missing;

    private Resident(UUID entity, NpcProfession profession, Personality personality, String name, int look, BlockPos place, long returnsAt) {
        this.entity = entity;
        this.profession = profession;
        this.personality = personality;
        this.name = name;
        this.look = look;
        this.place = place;
        this.returnsAt = returnsAt;
    }

    static Resident create(NpcProfession profession, BlockPos place, RandomSource random) {
        return new Resident(null, profession, Util.getRandom(Personality.values(), random), NpcNames.person(random), random.nextInt(1000), place, 0L);
    }

    /** Someone new takes over. */
    void replace(long time, RandomSource random) {
        this.entity = null;
        this.personality = Util.getRandom(Personality.values(), random);
        this.name = NpcNames.person(random);
        this.look = random.nextInt(1000);
        this.returnsAt = time;
        this.missing = 0;
    }

    public UUID entity() {
        return this.entity;
    }

    void setEntity(UUID newEntity) {
        this.entity = newEntity;
        this.missing = 0;
    }

    public NpcProfession profession() {
        return this.profession;
    }

    public Personality personality() {
        return this.personality;
    }

    public String name() {
        return this.name;
    }

    public int look() {
        return this.look;
    }

    /** Where they work and sleep. */
    public BlockPos place() {
        return this.place;
    }

    void setPlace(BlockPos newPlace) {
        this.place = newPlace;
    }

    long returnsAt() {
        return this.returnsAt;
    }
}
