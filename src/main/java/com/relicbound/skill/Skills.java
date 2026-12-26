package com.relicbound.skill;

import com.relicbound.ability.Ability;
import com.relicbound.affix.Affix;
import com.relicbound.affix.AffixRoll;
import com.relicbound.affix.Affixes;
import com.relicbound.progression.PlayerProgress;
import com.relicbound.progression.PlayerStat;
import com.relicbound.rarity.GearCategory;
import com.relicbound.skill.Skill.AttributeBonus;
import com.relicbound.skill.Skill.Effect;
import com.relicbound.skill.ability.ArcaneStormAbility;
import com.relicbound.skill.ability.ArrowVolleyAbility;
import com.relicbound.skill.ability.ExcavateAbility;
import com.relicbound.skill.ability.GroundSlamAbility;
import com.relicbound.skill.ability.OreSenseAbility;
import com.relicbound.skill.ability.RestorationAbility;
import com.relicbound.skill.ability.ShadowCloakAbility;
import com.relicbound.skill.ability.WarlordsFuryAbility;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.relicbound.rarity.GearCategory.MELEE;
import static com.relicbound.rarity.GearCategory.RANGED;

/**
 * Every skill. Each tree has the same shape: a root, two paths beside an ability, and a mastery ability on top that either
 * path leads to.
 */
public final class Skills {
    private static final Map<String, Skill> ALL = new LinkedHashMap<>();

    /** Learned here, applied in {@link com.relicbound.ability.AbilityCooldowns}. */
    private static final float ATTUNEMENT_COOLDOWN = 0.08F;
    private static final float SWIFT_MIND_COOLDOWN = 0.12F;

    static {
        root(SkillTree.WARRIOR, "fighter", Items.IRON_SWORD, List.of(new Effect(Affixes.DAMAGE, 0.05F, MELEE)), List.of());
        path(SkillTree.WARRIOR, "toughened", 0, 1, "fighter", Items.IRON_CHESTPLATE, List.of(new Effect(Affixes.DAMAGE_REDUCTION, 0.05F, null)), List.of());
        path(SkillTree.WARRIOR, "bloodthirst", 2, 1, "fighter", Items.REDSTONE, List.of(new Effect(Affixes.LIFE_STEAL, 0.04F, MELEE)), List.of());
        path(SkillTree.WARRIOR, "unyielding", 0, 2, "toughened", Items.SHIELD, List.of(new Effect(Affixes.LAST_STAND, 0.2F, null)),
            List.of(bonus(Attributes.KNOCKBACK_RESISTANCE, 0.2, Operation.ADD_VALUE)));
        path(SkillTree.WARRIOR, "headsman", 2, 2, "bloodthirst", Items.NETHERITE_AXE, List.of(new Effect(Affixes.EXECUTIONER, 0.0F, MELEE)), List.of());
        abilities(SkillTree.WARRIOR, "fighter", new GroundSlamAbility(), "unyielding", "headsman", new WarlordsFuryAbility());

        root(SkillTree.RANGER, "marksman", Items.BOW, List.of(new Effect(Affixes.DAMAGE, 0.05F, RANGED)), List.of());
        path(SkillTree.RANGER, "fleet_footed", 0, 1, "marksman", Items.LEATHER_BOOTS, List.of(),
            List.of(bonus(Attributes.MOVEMENT_SPEED, 0.06, Operation.ADD_MULTIPLIED_BASE)));
        path(SkillTree.RANGER, "keen_eye", 2, 1, "marksman", Items.ENDER_EYE, List.of(new Effect(Affixes.CRIT_CHANCE, 0.1F, RANGED)), List.of());
        path(SkillTree.RANGER, "light_landing", 0, 2, "fleet_footed", Items.FEATHER, List.of(new Effect(Affixes.FEATHERSTEP, 0.0F, null)),
            List.of(bonus(Attributes.STEP_HEIGHT, 0.5, Operation.ADD_VALUE)));
        path(SkillTree.RANGER, "long_shot", 2, 2, "keen_eye", Items.SPYGLASS, List.of(new Effect(Affixes.SHARPSHOOTER, 0.0F, RANGED)), List.of());
        abilities(SkillTree.RANGER, "marksman", new ArrowVolleyAbility(), "light_landing", "long_shot", new ShadowCloakAbility());

        root(SkillTree.ARCANIST, "attunement", Items.AMETHYST_SHARD, List.of(), List.of());
        path(SkillTree.ARCANIST, "scholar", 0, 1, "attunement", Items.BOOK, List.of(new Effect(Affixes.EXPERIENCE, 0.15F, null)), List.of());
        path(SkillTree.ARCANIST, "frost_touched", 2, 1, "attunement", Items.PACKED_ICE, List.of(new Effect(Affixes.FROST, 0.12F, null)), List.of());
        path(SkillTree.ARCANIST, "swift_mind", 0, 2, "scholar", Items.CLOCK, List.of(), List.of());
        path(SkillTree.ARCANIST, "empowered", 2, 2, "frost_touched", Items.BLAZE_POWDER, List.of(), List.of());
        abilities(SkillTree.ARCANIST, "attunement", new RestorationAbility(), "swift_mind", "empowered", new ArcaneStormAbility());

        root(SkillTree.DELVER, "miner", Items.IRON_PICKAXE, List.of(), List.of(bonus(Attributes.BLOCK_BREAK_SPEED, 0.1, Operation.ADD_MULTIPLIED_BASE)));
        path(SkillTree.DELVER, "lodestone", 0, 1, "miner", Items.LODESTONE, List.of(new Effect(Affixes.MAGNETISM, 0.0F, null)), List.of());
        path(SkillTree.DELVER, "prospector", 2, 1, "miner", Items.EMERALD, List.of(new Effect(Affixes.TREASURE_HUNTER, 0.0F, null)), List.of());
        path(SkillTree.DELVER, "stone_skin", 0, 2, "lodestone", Items.DEEPSLATE, List.of(),
            List.of(bonus(Attributes.ARMOR, 2.0, Operation.ADD_VALUE), bonus(Attributes.MAX_HEALTH, 4.0, Operation.ADD_VALUE)));
        path(SkillTree.DELVER, "fortune_seeker", 2, 2, "prospector", Items.GOLD_INGOT, List.of(new Effect(Affixes.RARITY_FIND, 0.15F, null)),
            List.of(bonus(Attributes.LUCK, 1.0, Operation.ADD_VALUE)));
        abilities(SkillTree.DELVER, "miner", new OreSenseAbility(), "stone_skin", "fortune_seeker", new ExcavateAbility());
    }

    private Skills() {
    }

    public static @Nullable Skill get(String name) {
        return ALL.get(name);
    }

    public static Collection<Skill> all() {
        return Collections.unmodifiableCollection(ALL.values());
    }

    public static List<Skill> in(SkillTree tree) {
        return ALL.values().stream().filter(skill -> skill.tree() == tree).toList();
    }

    /** The ability on the skill key, or null. */
    public static @Nullable Ability equippedAbility(PlayerProgress progress) {
        Skill skill = progress.skills().contains(progress.equippedSkill()) ? get(progress.equippedSkill()) : null;
        return skill == null ? null : skill.ability();
    }

    // --- What stats and skills add up to ---------------------------------------------------------------------------

    /**
     * Everything stats and skills add to an attack or to defense, in the same form as affixes on gear.
     *
     * @param weapon kind of weapon used. Bare hands count as melee
     */
    public static List<AffixRoll> rolls(PlayerProgress progress, @Nullable GearCategory weapon) {
        GearCategory style = weapon == null ? MELEE : weapon;
        List<AffixRoll> rolls = new ArrayList<>();
        PlayerStat damageStat = style == MELEE ? PlayerStat.STRENGTH : style == RANGED ? PlayerStat.PRECISION : null;
        if (damageStat != null && progress.stat(damageStat) > 0) {
            rolls.add(new AffixRoll(Affixes.DAMAGE.name(), (float) (progress.stat(damageStat) * damageStat.perPoint())));
        }
        if (progress.stat(PlayerStat.PRECISION) > 0) {
            rolls.add(new AffixRoll(Affixes.CRIT_CHANCE.name(), progress.stat(PlayerStat.PRECISION) * PlayerStat.CRIT_CHANCE_PER_PRECISION));
        }
        for (String name : progress.skills()) {
            Skill skill = get(name);
            if (skill != null) {
                for (Effect effect : skill.effects()) {
                    if (effect.weapon() == null || effect.weapon() == style) {
                        rolls.add(effect.roll());
                    }
                }
            }
        }
        return rolls;
    }

    /** Adds up one affix over all learned skills. */
    public static float total(PlayerProgress progress, Affix affix) {
        float total = 0.0F;
        for (String name : progress.skills()) {
            Skill skill = get(name);
            if (skill != null) {
                for (Effect effect : skill.effects()) {
                    total += effect.affix() == affix ? effect.value() : 0.0F;
                }
            }
        }
        return total;
    }

    /** How much shorter ability cooldowns are, as a fraction. */
    public static float cooldownReduction(PlayerProgress progress) {
        return (float) (progress.stat(PlayerStat.WISDOM) * PlayerStat.WISDOM.perPoint())
            + (progress.skills().contains("attunement") ? ATTUNEMENT_COOLDOWN : 0.0F)
            + (progress.skills().contains("swift_mind") ? SWIFT_MIND_COOLDOWN : 0.0F);
    }

    /** Extra levels for every ability. */
    public static int abilityLevelBonus(PlayerProgress progress) {
        return progress.skills().contains("empowered") ? 1 : 0;
    }

    // --- Building blocks -------------------------------------------------------------------------------------------

    private static AttributeBonus bonus(Holder<Attribute> attribute, double amount, Operation operation) {
        return new AttributeBonus(attribute, amount, operation);
    }

    private static void root(SkillTree tree, String name, Item icon, List<Effect> effects, List<AttributeBonus> attributes) {
        add(new Skill(name, tree, 1, 0, 1, List.of(), icon, effects, attributes, null));
    }

    private static void path(SkillTree tree, String name, int column, int row, String from, Item icon, List<Effect> effects, List<AttributeBonus> attributes) {
        add(new Skill(name, tree, column, row, row, List.of(from), icon, effects, attributes, null));
    }

    private static void abilities(SkillTree tree, String root, Ability first, String left, String right, Ability mastery) {
        add(new Skill(first.name(), tree, 1, 1, 2, List.of(root), Items.AIR, List.of(), List.of(), first));
        add(new Skill(mastery.name(), tree, 1, Skill.TOP_ROW, 5, List.of(left, right), Items.AIR, List.of(), List.of(), mastery));
    }

    private static void add(Skill skill) {
        if (ALL.put(skill.name(), skill) != null) {
            throw new IllegalStateException("Two skills are named " + skill.name());
        }
    }
}
