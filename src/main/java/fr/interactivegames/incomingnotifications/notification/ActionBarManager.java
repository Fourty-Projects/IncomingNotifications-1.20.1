package fr.interactivegames.incomingnotifications.notification;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.config.ConfigManager;
import fr.interactivegames.incomingnotifications.config.StackingMode;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Shows ActionBar notifications per player.
 * <p>
 * A player has a display only while notifications are waiting or on screen. Its task runs every
 * {@link #REFRESH_TICKS} ticks and cancels itself once the queue is empty, so nothing runs permanently.
 * An ActionBar is only sent while a notification is active, so other plugins' ActionBars are not overwritten
 * outside those moments.
 */
public final class ActionBarManager {

    private static final long REFRESH_TICKS = 10L;
    private static final long MILLIS_PER_TICK = 50L;

    private final IncomingNotifications plugin;
    private final ConfigManager config;
    private final Map<UUID, Display> displays = new HashMap<>();

    public ActionBarManager(IncomingNotifications plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
    }

    public void show(Player player, String text, long durationTicks) {
        displays.computeIfAbsent(player.getUniqueId(), Display::new).enqueue(new Entry(text, durationTicks));
    }

    public void clear() {
        for (Display display : displays.values()) {
            display.cancel();
        }
        displays.clear();
    }

    private record Entry(String text, long durationTicks) {
    }

    private final class Display {

        private final UUID playerId;
        private final Deque<Entry> queue = new ArrayDeque<>();
        private Entry current;
        private long endsAtMillis;
        private BukkitTask task;

        private Display(UUID playerId) {
            this.playerId = playerId;
        }

        private void enqueue(Entry entry) {
            if (config.getStackingMode() == StackingMode.REPLACE) {
                queue.clear();
                current = null;
            }
            while (queue.size() >= config.getMaxQueueSize()) {
                queue.pollFirst();
            }
            queue.addLast(entry);

            if (task == null) {
                task = plugin.getServer().getScheduler().runTaskTimer(plugin, this::tick, 0L, REFRESH_TICKS);
            }
            tick();
        }

        private void tick() {
            Player player = plugin.getServer().getPlayer(playerId);
            if (player == null) {
                dispose();
                return;
            }

            long now = System.currentTimeMillis();
            if (current == null || now >= endsAtMillis) {
                current = queue.pollFirst();
                if (current == null) {
                    dispose();
                    return;
                }
                long ticks = queue.isEmpty()
                        ? current.durationTicks()
                        : Math.min(current.durationTicks(), config.getQueueDisplayTicks());
                endsAtMillis = now + ticks * MILLIS_PER_TICK;
            }

            player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(current.text()));
        }

        private void cancel() {
            if (task != null) {
                task.cancel();
                task = null;
            }
        }

        private void dispose() {
            cancel();
            displays.remove(playerId, this);
        }
    }
}
