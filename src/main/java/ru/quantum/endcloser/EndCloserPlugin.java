package ru.quantum.endcloser;

import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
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

    public boolean isEndClosed() {
        return endClosed;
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
        return event.getTo() != null
                && event.getTo().getWorld() != null
                && event.getTo().getWorld().getEnvironment() == World.Environment.THE_END
                && (event.getFrom().getWorld() == null
                    || event.getFrom().getWorld().getEnvironment() != World.Environment.THE_END);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerTeleport(PlayerTeleportEvent event) {
        if (!endClosed || !isEnteringEnd(event)) {
            return;
        }

        event.setCancelled(true);
        if (event.getPlayer() != null) {
            sendMessage(event.getPlayer(), "player-blocked");
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerPortal(PlayerPortalEvent event) {
        // PlayerPortalEvent extends PlayerTeleportEvent. The general teleport handler
        // above covers portal travel as well as command/plugin teleports.
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!endClosed
                || event.getRespawnLocation().getWorld() == null
                || event.getRespawnLocation().getWorld().getEnvironment() != World.Environment.THE_END) {
            return;
        }

        World fallback = getServer().getWorlds().stream()
                .filter(world -> world.getEnvironment() == World.Environment.NORMAL)
                .findFirst()
                .orElse(null);

        if (fallback != null) {
            event.setRespawnLocation(fallback.getSpawnLocation());
            sendMessage(event.getPlayer(), "respawn-blocked");
        } else {
            getLogger().warning("A player would respawn in The End while it is closed, but no normal world is loaded.");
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
                if (endClosed) {
                    sendMessage(sender, "already-closed");
                    return true;
                }
                setEndClosed(true);
                sendMessage(sender, "closed");
            }
            case "open" -> {
                if (!endClosed) {
                    sendMessage(sender, "already-open");
                    return true;
                }
                setEndClosed(false);
                sendMessage(sender, "opened");
            }
            default -> sendMessage(sender, "usage");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            return List.of();
        }
        if (args.length == 1) {
            String prefix = args[0].toLowerCase(Locale.ROOT);
            return List.of("close", "open", "status").stream()
                    .filter(option -> option.startsWith(prefix))
                    .toList();
        }
        return List.of();
    }

    private void sendMessage(CommandSender recipient, String key) {
        String prefix = color(getConfig().getString("messages.prefix", "&5&lEndCloser &8» "));
        String message = color(getConfig().getString("messages." + key, "&cMessage not configured: " + key));
        recipient.sendMessage(prefix + message);
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input == null ? "" : input);
    }
}
