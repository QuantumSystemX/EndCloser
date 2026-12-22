package ru.quantum.endcloser;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Locale;

public final class EndCloserPlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    private static final String ADMIN_PERMISSION = "endcloser.admin";
    private boolean endClosed;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        endClosed = getConfig().getBoolean("end-closed", false);

        if (getCommand("endclose") == null) {
            getLogger().severe("Command 'endclose' is missing from plugin.yml. Disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getCommand("endclose").setExecutor(this);
        getCommand("endclose").setTabCompleter(this);
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("EndCloser enabled. The End is " + (endClosed ? "CLOSED" : "OPEN") + ".");
    }

    @Override
    public void onDisable() {
        persistState();
    }

    private void setEndClosed(boolean closed) {
        endClosed = closed;
        persistState();
    }

    private void persistState() {
        getConfig().set("end-closed", endClosed);
        saveConfig();
    }

    private boolean isEnteringEnd(PlayerTeleportEvent event) {
        World from = event.getFrom().getWorld();
        World to = event.getTo() == null ? null : event.getTo().getWorld();
        return to != null
                && to.getEnvironment() == World.Environment.THE_END
                && (from == null || from.getEnvironment() != World.Environment.THE_END);
    }

    private void blockEntry(PlayerTeleportEvent event) {
        if (!endClosed || !isEnteringEnd(event)) return;
        event.setCancelled(true);
        sendMessage(event.getPlayer(), "player-blocked");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        blockEntry(event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        blockEntry(event);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        World target = event.getRespawnLocation().getWorld();
        if (!endClosed || target == null || target.getEnvironment() != World.Environment.THE_END) return;

        World fallback = getServer().getWorlds().stream()
                .filter(world -> world.getEnvironment() == World.Environment.NORMAL)
                .findFirst()
                .orElse(null);

        if (fallback != null) {
            event.setRespawnLocation(fallback.getSpawnLocation());
            sendMessage(event.getPlayer(), "respawn-blocked");
        } else {
            getLogger().warning("Cannot redirect a respawn from The End: no normal world is loaded.");
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sendMessage(sender, "no-permission");
            return true;
        }

        if (args.length == 0 || args[0].equalsIgnoreCase("status")) {
            sendMessage(sender, endClosed ? "status-closed" : "status-open");
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "close" -> {
                if (endClosed) sendMessage(sender, "already-closed");
                else {
                    setEndClosed(true);
                    sendMessage(sender, "closed");
                }
            }
            case "open" -> {
                if (!endClosed) sendMessage(sender, "already-open");
                else {
                    setEndClosed(false);
                    sendMessage(sender, "opened");
                }
            }
            default -> sendMessage(sender, "usage");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION) || args.length != 1) return List.of();
        String prefix = args[0].toLowerCase(Locale.ROOT);
        return List.of("close", "open", "status").stream()
                .filter(option -> option.startsWith(prefix))
                .toList();
    }

    private void sendMessage(CommandSender recipient, String key) {
        String prefix = color(getConfig().getString("messages.prefix", "&5&lEndCloser &8» "));
        String message = color(getConfig().getString("messages." + key, "&cMissing message: " + key));
        recipient.sendMessage(prefix + message);
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }
}
