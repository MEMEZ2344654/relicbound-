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
    /** @param race null while the player has not chosen */
    private record Known(@Nullable Identifier race, int stage) {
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

    private ClientRaces() {
    }

    public static @Nullable ActiveRace of(Player player) {
        if (preview != null && player.isLocalPlayer()) {
            return preview;
        }
        return real(player);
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
        return known == null || known.race == null ? null : resolve(player.registryAccess(), known.race, known.stage);
    }

    public static @Nullable ActiveRace resolve(RegistryAccess registries, Identifier id, int stage) {
        Race race = registries.lookupOrThrow(Race.REGISTRY).getValue(id);
        return race == null ? null : new ActiveRace(id, race, Math.min(stage, race.lastStage()));
    }

    /** Shows the own player as another race. Only for menus. */
    public static void setPreview(@Nullable ActiveRace race) {
        preview = race;
    }

    public static void receive(UUID player, @Nullable Identifier race, int stage) {
        KNOWN.put(player, new Known(race, stage));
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
        KNOWN.clear();
        choices = List.of();
        requirements = List.of();
        mustChoose = false;
        menuRequested = false;
        preview = null;
    }
}
