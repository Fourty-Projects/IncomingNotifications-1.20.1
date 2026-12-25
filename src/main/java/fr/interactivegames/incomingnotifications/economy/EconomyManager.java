package fr.interactivegames.incomingnotifications.economy;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.config.ConfigManager;
import fr.interactivegames.incomingnotifications.hooks.EssentialsListener;
import fr.interactivegames.incomingnotifications.hooks.VaultHook;

/**
 * Chooses how transactions are detected and owns the related resources.
 * <p>
 * If EssentialsX is the Vault provider, its events are used. Otherwise, balance polling is used when enabled.
 * IncomingNotifications never registers an economy provider and never changes a balance.
 */
public final class EconomyManager {

    private final IncomingNotifications plugin;
    private final ConfigManager config;
    private final VaultHook vault;
    private final TransactionDetector detector;
    private boolean essentialsListening;
    private BalancePoller poller;
    private DetectionMode mode = DetectionMode.DISABLED;

    public EconomyManager(IncomingNotifications plugin, ConfigManager config, VaultHook vault, TransactionDetector detector) {
        this.plugin = plugin;
        this.config = config;
        this.vault = vault;
        this.detector = detector;
    }

    public void start() {
        essentialsListening = registerEssentialsListener();
        applyDetectionMode();
    }

    public void reload() {
        applyDetectionMode();
    }

    public void stop() {
        if (poller != null) {
            poller.stop();
            poller = null;
        }
    }

    public DetectionMode getMode() {
        return mode;
    }

    private boolean registerEssentialsListener() {
        if (!vault.isEssentialsProvider()) {
            return false;
        }
        try {
            plugin.getServer().getPluginManager().registerEvents(new EssentialsListener(detector), plugin);
            return true;
        } catch (LinkageError error) {
            plugin.getLogger().warning("EssentialsX economy events could not be loaded: " + error);
            return false;
        }
    }

    private void applyDetectionMode() {
        stop();

        if (essentialsListening) {
            mode = DetectionMode.ESSENTIALS_EVENTS;
        } else if (config.isFallbackPollingEnabled()) {
            poller = new BalancePoller(plugin, vault, detector);
            poller.start(config.getPollIntervalTicks());
            mode = DetectionMode.BALANCE_POLLING;
        } else {
            mode = DetectionMode.DISABLED;
        }

        switch (mode) {
            case ESSENTIALS_EVENTS -> plugin.getLogger().info("Detection: EssentialsX events (EssentialsX is the Vault provider).");
            case BALANCE_POLLING -> plugin.getLogger().warning("Detection: balance polling every " + config.getPollIntervalTicks()
                    + " ticks. The sender of a transaction cannot be identified in this mode.");
            case DISABLED -> plugin.getLogger().warning("No detection is active. Enable detection.fallback-polling or use EssentialsX as the Vault provider.");
        }
    }
}
