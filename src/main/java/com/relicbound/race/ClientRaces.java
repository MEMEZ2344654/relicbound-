package com.relicbound.race;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** What this client knows about races: everyone's current form, and what the server says about the own one. */
public final class ClientRaces {
    private static final class Known {
        /** Null while the player has not chosen. */
        private final @Nullable Identifier race;
        private final int stage;
        private final String element;
        private @Nullable ActiveRace resolved;

        private Known(@Nullable Identifier race, int stage, String element) {
            this.race = race;
            this.stage = stage;
            this.element = element;
        }
    }

    /** A race in the selection menu. */
    public record Choice(Identifier id, boolean available, List<Requirements.Status> unlock) {
    }

    private static final Map<UUID, Known> KNOWN = new HashMap<>();
    private static List<Choice> choices = List.of();
    private static boolean menuRequested;
    private static boolean mustChoose;
    private static List<Requirements.Status> requirements = List.of();
    private static @Nullable ActiveRace preview;

    private static float flightShare = 1.0F;
    private static final Map<UUID, BeastForms.Form> BEAST_FORMS = new HashMap<>();
    private static RacePowers powers = RacePowers.NONE;
    private static int stamina;
    private static int maxStamina;

    private ClientRaces() {
    }

    public static @Nullable ActiveRace of(Player player) {
        if (preview != null && player.isLocalPlayer()) {
            return preview;
        }
        return real(player);
    }

    public static void receiveBeastForm(UUID player, int form) {
        BEAST_FORMS.put(player, BeastForms.Form.byIndex(form));
    }

    public static BeastForms.Form beastForm(Player player) {
        return BEAST_FORMS.getOrDefault(player.getUUID(), BeastForms.Form.NONE);
    }

    public static void receiveStamina(int newStamina, int newMax) {
        stamina = newStamina;
        maxStamina = newMax;
    }

    public static void receivePowers(RacePowers newPowers) {
        powers = newPowers;
    }

    /** What the own player has learned. */
    public static RacePowers powers() {
        return powers;
    }

    public static int stamina() {
        return stamina;
    }

    /** 0 if the own race has no stamina. */
    public static int maxStamina() {
        return maxStamina;
    }

    public static void receiveFlight(int energy, int max) {
        flightShare = max <= 0 ? 1.0F : (float) energy / max;
    }

    /** How rested the player's wings are. 1 for everyone without wings. */
    public static float flightShare() {
        return flightShare;
    }

    /** The own race, whatever a menu shows at the moment. */
    public static @Nullable ActiveRace resolveOwn(Player player) {
        return real(player);
    }

    private static @Nullable ActiveRace real(Player player) {
        Known known = KNOWN.get(player.getUUID());
        if (known == null || known.race == null) {
            return null;
        }
        if (known.resolved == null) {
            known.resolved = resolve(player.registryAccess(), known.race, known.stage, known.element);
        }
        return known.resolved;
    }

    /** @param element name of the variant, or empty */
    public static @Nullable ActiveRace resolve(RegistryAccess registries, Identifier id, int stage, String element) {
        Race race = registries.lookupOrThrow(Race.REGISTRY).getValue(id);
        return race == null ? null : ActiveRace.of(id, race, stage, element);
    }

    /** Shows the own player as another race. Only for menus. */
    public static void setPreview(@Nullable ActiveRace race) {
        preview = race;
    }

    public static void receive(UUID player, @Nullable Identifier race, int stage, String element) {
        KNOWN.put(player, new Known(race, stage, element));
    }

    public static void receiveMenu(boolean required, List<Choice> newChoices) {
        choices = List.copyOf(newChoices);
        mustChoose = required;
        menuRequested = true;
    }

    /** Whether the menu should be opened now. Answers yes only once. */
    public static boolean takeMenu() {
        boolean requested = menuRequested;
        menuRequested = false;
        return requested;
    }

    public static List<Choice> choices() {
        return choices;
    }

    public static boolean mustChoose() {
        return mustChoose;
    }

    public static void chosen() {
        mustChoose = false;
        menuRequested = false;
    }

    public static void receiveRequirements(List<Requirements.Status> newRequirements) {
        requirements = List.copyOf(newRequirements);
    }

    /** For the next evolution. Empty if there is none, or if the server has not answered yet. */
    public static List<Requirements.Status> requirements() {
        return requirements;
    }

    public static void clear() {
        flightShare = 1.0F;
        BEAST_FORMS.clear();
        powers = RacePowers.NONE;
        stamina = 0;
        maxStamina = 0;
        KNOWN.clear();
        choices = List.of();
        requirements = List.of();
        mustChoose = false;
        menuRequested = false;
        preview = null;
    }
}
