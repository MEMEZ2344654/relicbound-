package com.relicbound.client.model;

import com.relicbound.boss.BossAnimation;
import com.relicbound.npc.NpcProfession;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/** What the models of dungeon mobs need to know about the mob they draw. */
public final class DungeonMobRenderState extends LivingEntityRenderState {
    /** From 0 to 1 while the mob strikes. */
    public float attackTime;
    /** Whether the mob is about to throw magic. */
    public boolean casting;
    /** Only bosses have one of these. */
    public BossAnimation animation = BossAnimation.NONE;
    /** Ticks since the animation started. */
    public float animationTime;
    /** Only people have these two. */
    public NpcProfession profession = NpcProfession.WANDERER;
    public int look;
}
