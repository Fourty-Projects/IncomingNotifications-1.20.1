package fr.interactivegames.incomingnotifications.config;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.economy.TransactionSource;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class ConfigManager {

    private final IncomingNotifications plugin;

    private boolean debug;
    private String currencySymbol;
    private String unknownPlayerName;
    private DecimalFormat numberFormat;
    private NotificationTemplate incoming;
    private NotificationTemplate outgoing;
    private NotificationTemplate receivedFromPlayer;
    private BigDecimal minimumAmount;
    private boolean sourceEcoCommand;
    private boolean sourcePay;
    private boolean sourceSell;
    private boolean sourceApi;
    private boolean sourceOther;
    private StackingMode stackingMode;
    private int maxQueueSize;
    private long queueDisplayTicks;
    private boolean fallbackPolling;
    private long pollIntervalTicks;
    private String prefix;

    public ConfigManager(IncomingNotifications plugin) {
        this.plugin = plugin;
    }

    public void load() {
        FileConfiguration config = plugin.getConfig();

        debug = config.getBoolean("settings.debug", false);
        currencySymbol = config.getString("settings.currency-symbol", "$");
        unknownPlayerName = config.getString("settings.unknown-player-name", "Server");
        numberFormat = createNumberFormat(
                config.getString("settings.number-format", "#,##0.##"),
                config.getString("settings.locale", "en_US")
        );

        incoming = readTemplate(config, "notifications.incoming",
                "&a+{amount} {currency} &7Vous avez reçu de l'argent !");
        outgoing = readTemplate(config, "notifications.outgoing",
                "&c-{amount} {currency} &7Vous avez envoyé de l'argent !");
        receivedFromPlayer = readTemplate(config, "notifications.received-from-player",
                "&a+{amount} {currency} &7Reçu de &f{player}");

        minimumAmount = BigDecimal.valueOf(config.getDouble("notifications.minimum-amount", 0.0)).max(BigDecimal.ZERO);

        sourceEcoCommand = config.getBoolean("notifications.sources.eco-command", true);
        sourcePay = config.getBoolean("notifications.sources.pay", true);
        sourceSell = config.getBoolean("notifications.sources.sell", true);
        sourceApi = config.getBoolean("notifications.sources.api", true);
        sourceOther = config.getBoolean("notifications.sources.other", true);

        stackingMode = parseEnum(StackingMode.class, config.getString("display.stacking-mode"),
                StackingMode.QUEUE, "display.stacking-mode");
        maxQueueSize = Math.max(1, config.getInt("display.max-queue-size", 5));
        queueDisplayTicks = Math.max(1L, config.getLong("display.queue-display-ticks", 40L));

        fallbackPolling = config.getBoolean("detection.fallback-polling", true);
        pollIntervalTicks = Math.max(5L, config.getLong("detection.poll-interval-ticks", 40L));

        prefix = config.getString("messages.prefix", "");
    }

    public void reload() {
        plugin.reloadConfig();
        load();
    }

    public String message(String key, String... replacements) {
        String text = plugin.getConfig().getString("messages." + key, "&cMissing message: " + key);
        text = text.replace("{prefix}", prefix);
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            text = text.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public void debug(String message) {
        if (debug) {
            plugin.getLogger().info("[debug] " + message);
        }
    }

    public boolean isDebug() {
        return debug;
    }

    public String getCurrencySymbol() {
        return currencySymbol;
    }

    public String getUnknownPlayerName() {
        return unknownPlayerName;
    }

    public String formatNumber(BigDecimal value) {
        return numberFormat.format(value);
    }

    public NotificationTemplate getIncoming() {
        return incoming;
    }

    public NotificationTemplate getOutgoing() {
        return outgoing;
    }

    public NotificationTemplate getReceivedFromPlayer() {
        return receivedFromPlayer;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public boolean isSourceEnabled(TransactionSource source) {
        return switch (source) {
            case ECO_COMMAND -> sourceEcoCommand;
            case PAY -> sourcePay;
            case SELL -> sourceSell;
            case API -> sourceApi;
            case OTHER -> sourceOther;
            case POLLING -> true;
        };
    }

    public StackingMode getStackingMode() {
        return stackingMode;
    }

    public int getMaxQueueSize() {
        return maxQueueSize;
    }

    public long getQueueDisplayTicks() {
        return queueDisplayTicks;
    }

    public boolean isFallbackPollingEnabled() {
        return fallbackPolling;
    }

    public long getPollIntervalTicks() {
        return pollIntervalTicks;
    }

    private NotificationTemplate readTemplate(FileConfiguration config, String path, String defaultMessage) {
        boolean enabled = config.getBoolean(path + ".enabled", true);
        NotificationType type = parseEnum(NotificationType.class, config.getString(path + ".type"),
                NotificationType.ACTIONBAR, path + ".type");
        long duration = Math.max(1L, config.getLong(path + ".duration", 60L));
        String message = config.getString(path + ".message", defaultMessage);
        return new NotificationTemplate(enabled, type, duration, message);
    }

    private DecimalFormat createNumberFormat(String pattern, String localeTag) {
        Locale locale = Locale.forLanguageTag(localeTag == null ? "" : localeTag.replace('_', '-'));
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(locale);
        DecimalFormat format;
        try {
            format = new DecimalFormat(pattern, symbols);
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("Invalid settings.number-format '" + pattern + "', using #,##0.##.");
            format = new DecimalFormat("#,##0.##", symbols);
        }
        format.setRoundingMode(RoundingMode.HALF_UP);
        return format;
    }

    private <E extends Enum<E>> E parseEnum(Class<E> type, String value, E fallback, String path) {
        if (value == null) {
            return fallback;
        }
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            plugin.getLogger().warning("Invalid value '" + value + "' for " + path + ", using " + fallback + ".");
            return fallback;
        }
    }
}
