package com.relicbound.boss;

/** How a boss moves during an attack. The server picks it, the model plays it. */
public enum BossAnimation {
    NONE,
    /** Raises the right arm over the shoulder and strikes. */
    CLEAVE,
    /** Swings one arm after the other, three times. */
    CLAWS,
    /** Raises both arms and slams them down. */
    SLAM,
    /** Stretches both arms forward. */
    CAST,
    /** Lifts both arms to the sky and holds them there. */
    INVOKE,
    /** Leans forward and runs. */
    CHARGE,
    /** Leans back and breathes out. */
    BREATH,
    STUNNED,
    ROAR
}
