package fr.interactivegames.incomingnotifications;

import fr.interactivegames.incomingnotifications.commands.MainCommand;
import fr.interactivegames.incomingnotifications.config.ConfigManager;
import fr.interactivegames.incomingnotifications.economy.EconomyManager;
import fr.interactivegames.incomingnotifications.economy.TransactionDetector;
import fr.interactivegames.incomingnotifications.hooks.PlaceholderAPIHook;
import fr.interactivegames.incomingnotifications.hooks.VaultHook;
import fr.interactivegames.incomingnotifications.notification.ActionBarManager;
import fr.interactivegames.incomingnotifications.notification.NotificationService;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class IncomingNotifications extends JavaPlugin {

    private ConfigManager configManager;
    private VaultHook vaultHook;
    private ActionBarManager actionBarManager;
    private EconomyManager economyManager;

    @Override
    public void onEnable() {
        if (!getServer().getPluginManager().isPluginEnabled("Vault")) {
            getLogger().severe("Vault is required but is not enabled. Disabling IncomingNotifications.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        RegisteredServiceProvider<Economy> registration = getServer().getServicesManager().getRegistration(Economy.class);
        if (registration == null) {
            getLogger().severe("No Vault economy provider is registered. Disabling IncomingNotifications.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        configManager = new ConfigManager(this);
        configManager.load();

        vaultHook = new VaultHook(getLogger(), registration.getProvider());
        PlaceholderAPIHook placeholders = getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")
                ? new PlaceholderAPIHook()
                : null;

        actionBarManager = new ActionBarManager(this, configManager);
        NotificationService notificationService = new NotificationService(configManager, vaultHook, actionBarManager, placeholders);
        TransactionDetector detector = new TransactionDetector(this, configManager, notificationService);
        economyManager = new EconomyManager(this, configManager, vaultHook, detector);
        economyManager.start();

        MainCommand command = new MainCommand(this);
        getCommand("incomingnotifications").setExecutor(command);
        getCommand("incomingnotifications").setTabCompleter(command);

        getLogger().info("Enabled with economy provider " + vaultHook.providerName() + ".");
    }

    @Override
    public void onDisable() {
        if (economyManager != null) {
            economyManager.stop();
        }
        if (actionBarManager != null) {
            actionBarManager.clear();
        }
    }

    public void reloadPlugin() {
        configManager.reload();
        economyManager.reload();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public VaultHook getVaultHook() {
        return vaultHook;
    }

    public EconomyManager getEconomyManager() {
        return economyManager;
    }
}
