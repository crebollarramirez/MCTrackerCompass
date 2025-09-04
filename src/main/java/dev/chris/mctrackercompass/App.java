package dev.chris.mctrackercompass;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main class for the MCTrackerCompass plugin.
 * <p>
 * This class serves as the entry point for the plugin, handling initialization,
 * command registration, and event registration.
 * </p>
 */
public class App extends JavaPlugin implements Listener {

    /**
     * Instance of the PlayerTrackerCompass class, responsible for tracking logic.
     */
    private PlayerTrackerCompass trackerCompass;

    /**
     * Called when the plugin is enabled.
     * <p>
     * This method initializes the tracker compass and registers events and
     * commands.
     * </p>
     */
    @Override
    public void onEnable() {
        getLogger().info("MCTrackerCompass plugin has been enabled!");

        // Initialize the tracker compass
        trackerCompass = new PlayerTrackerCompass(this);

        // Register events and commands
        getServer().getPluginManager().registerEvents(this, this);
        getServer().getPluginManager().registerEvents(trackerCompass, this);
    }

    /**
     * Called when the plugin is disabled.
     * <p>
     * This method is used to perform any necessary cleanup when the plugin is
     * disabled.
     * </p>
     */
    @Override
    public void onDisable() {
        getLogger().info("MCTrackerCompass plugin has been disabled!");
    }

    /**
     * Handles commands issued to the plugin.
     *
     * @param sender  The source of the command.
     * @param command The command that was issued.
     * @param label   The alias of the command used.
     * @param args    The arguments passed with the command.
     * @return True if the command was handled successfully, false otherwise.
     */
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }

        Player player = (Player) sender;

        switch (command.getName().toLowerCase()) {
            case "track":
                return handleTrackCommand(player, args);
            case "untrack":
                return handleUntrackCommand(player);
            case "trackinfo":
                return handleTrackInfoCommand(player);
            default:
                return false;
        }
    }

    /**
     * Handles the /track command.
     * <p>
     * This command allows a player to start tracking another player using a tracker
     * compass.
     * </p>
     *
     * @param player The player issuing the command.
     * @param args   The arguments passed with the command.
     * @return True if the command was handled successfully, false otherwise.
     */
    private boolean handleTrackCommand(Player player, String[] args) {
        if (args.length == 0) {
            player.sendMessage("§cUsage: /track <player>");
            return true;
        }

        String targetName = args[0];
        Player target = Bukkit.getPlayer(targetName);

        if (target == null) {
            player.sendMessage("§cPlayer '" + targetName + "' not found or is not online!");
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage("§cYou cannot track yourself!");
            return true;
        }

        // Create the tracker compass using the existing method
        ItemStack compass = trackerCompass.createTrackerCompass(player, target);
        player.getInventory().addItem(compass);
        player.sendMessage(
                "§aYou are now tracking " + target.getName() + "! Right-click the compass to update its direction.");

        return true;
    }

    /**
     * Handles the /untrack command.
     * <p>
     * This command allows a player to stop tracking any player.
     * </p>
     *
     * @param player The player issuing the command.
     * @return True if the command was handled successfully, false otherwise.
     */
    private boolean handleUntrackCommand(Player player) {
        trackerCompass.removeTracker(player);
        player.sendMessage("§eYou are no longer tracking any player.");
        return true;
    }

    /**
     * Handles the /trackinfo command.
     * <p>
     * This command provides information about the player currently being tracked.
     * </p>
     *
     * @param player The player issuing the command.
     * @return True if the command was handled successfully, false otherwise.
     */
    private boolean handleTrackInfoCommand(Player player) {
        Player target = trackerCompass.getTargetPlayer();
        if (target == null) {
            player.sendMessage("§eYou are not tracking anyone. Use §f/track <player>§e to start tracking.");
        } else {
            player.sendMessage("§eYou are currently tracking: §f" + target.getName());
        }
        return true;
    }
}
