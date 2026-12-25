package fr.interactivegames.incomingnotifications.commands;

import fr.interactivegames.incomingnotifications.IncomingNotifications;
import fr.interactivegames.incomingnotifications.config.ConfigManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class MainCommand implements CommandExecutor, TabCompleter {

    public static final String ADMIN_PERMISSION = "incomingnotifications.admin";
    public static final String RELOAD_PERMISSION = "incomingnotifications.reload";

    private static final List<String> SUBCOMMANDS = List.of("reload", "info");

    private final IncomingNotifications plugin;

    public MainCommand(IncomingNotifications plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        ConfigManager config = plugin.getConfigManager();

        if (args.length == 0) {
            sender.sendMessage(config.message("usage"));
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                if (!sender.hasPermission(RELOAD_PERMISSION)) {
                    sender.sendMessage(config.message("no-permission"));
                    return true;
                }
                plugin.reloadPlugin();
                sender.sendMessage(plugin.getConfigManager().message("reloaded"));
            }
            case "info" -> {
                if (!sender.hasPermission(ADMIN_PERMISSION)) {
                    sender.sendMessage(config.message("no-permission"));
                    return true;
                }
                sendInfo(sender, config);
            }
            default -> sender.sendMessage(config.message("usage"));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> suggestions = new ArrayList<>();
        if (args.length != 1) {
            return suggestions;
        }

        String typed = args[0].toLowerCase(Locale.ROOT);
        for (String subcommand : SUBCOMMANDS) {
            if (!subcommand.startsWith(typed)) {
                continue;
            }
            String permission = subcommand.equals("reload") ? RELOAD_PERMISSION : ADMIN_PERMISSION;
            if (sender.hasPermission(permission)) {
                suggestions.add(subcommand);
            }
        }
        return suggestions;
    }

    private void sendInfo(CommandSender sender, ConfigManager config) {
        boolean placeholderApi = plugin.getServer().getPluginManager().isPluginEnabled("PlaceholderAPI");

        sender.sendMessage(config.message("info-title"));
        sender.sendMessage(config.message("info-version", "version", plugin.getDescription().getVersion()));
        sender.sendMessage(config.message("info-provider", "provider", plugin.getVaultHook().providerName()));
        sender.sendMessage(config.message("info-detection", "mode", plugin.getEconomyManager().getMode().name()));
        sender.sendMessage(config.message("info-placeholderapi", "status",
                config.message(placeholderApi ? "placeholderapi-enabled" : "placeholderapi-disabled")));
    }
}
