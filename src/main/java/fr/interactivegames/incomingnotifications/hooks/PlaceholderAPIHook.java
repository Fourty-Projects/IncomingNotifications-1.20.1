package fr.interactivegames.incomingnotifications.hooks;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.entity.Player;

/**
 * Only instantiated when PlaceholderAPI is enabled, so the PlaceholderAPI classes are never loaded otherwise.
 */
public final class PlaceholderAPIHook {

    public String apply(Player player, String text) {
        return PlaceholderAPI.setPlaceholders(player, text);
    }
}
