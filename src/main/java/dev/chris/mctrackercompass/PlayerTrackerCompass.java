package dev.chris.mctrackercompass;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerPortalEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Listener class for the MCTrackerCompass plugin.
 * Handles player tracking, portal location storage, and compass updates.
 */
public class PlayerTrackerCompass implements Listener {

    /**
     * Reference to the main plugin instance.
     */
    private final JavaPlugin plugin;

    /**
     * Namespaced key used to identify tracker compasses.
     */
    private final NamespacedKey KEY;

    /**
     * UUID of the single target that all hunters track.
     */
    private UUID globalTarget = null;

    /**
     * Map storing portal locations for each player, organized by dimension.
     * Key: Player UUID
     * Value: Map of dimension name to portal location
     */
    private final Map<UUID, Map<String, Location>> playerPortalsByDimension = new HashMap<>();

    /**
     * Constructor for the PlayerTrackerCompass class.
     *
     * @param plugin The main plugin instance.
     */
    public PlayerTrackerCompass(JavaPlugin plugin) {
        this.plugin = plugin;
        this.KEY = new NamespacedKey(plugin, "is_tracker_compass");
    }

    /**
     * Gets the current target player being tracked.
     *
     * @return The Player object of the target, or null if no target is set.
     */
    public Player getTargetPlayer() {
        return globalTarget == null ? null : Bukkit.getPlayer(globalTarget);
    }

    /**
     * Creates a tracker compass for the given hunter to track the specified target.
     *
     * @param hunter The player who will use the tracker compass.
     * @param target The player to be tracked.
     * @return The ItemStack representing the tracker compass.
     */
    public ItemStack createTrackerCompass(Player hunter, Player target) {
        globalTarget = target.getUniqueId();
        ItemStack comp = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) comp.getItemMeta();
        meta.setDisplayName("§6Player Tracker Compass");
        meta.setLodestone(target.getLocation());
        meta.setLodestoneTracked(false);
        meta.getPersistentDataContainer().set(KEY, PersistentDataType.BYTE, (byte) 1);
        comp.setItemMeta(meta);
        return comp;
    }

    /**
     * Removes the tracker for the given hunter.
     *
     * @param hunter The player whose tracker should be removed.
     */
    public void removeTracker(Player hunter) {
        globalTarget = null;
    }

    /**
     * Event handler for when a player uses a portal.
     * Stores the portal location by the dimension it originated from.
     *
     * @param event The PlayerPortalEvent triggered when a player uses a portal.
     */
    @EventHandler
    public void onPlayerPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        Location fromLocation = event.getFrom();
        String fromDimension = fromLocation.getWorld().getEnvironment().name();

        playerPortalsByDimension
                .computeIfAbsent(player.getUniqueId(), k -> new HashMap<>())
                .put(fromDimension, fromLocation);
    }

    /**
     * Retrieves the last known portal location for the target player from the
     * hunter's dimension.
     *
     * @param target The player being tracked.
     * @param hunter The player doing the tracking.
     * @return The Location of the portal, or null if no portal is found.
     */
    private Location getLastPortalLocation(Player target, Player hunter) {
        String hunterDimension = hunter.getWorld().getEnvironment().name();
        Map<String, Location> targetPortals = playerPortalsByDimension.get(target.getUniqueId());

        if (targetPortals == null)
            return null;

        // Return the portal location that originated from the hunter's current
        // dimension
        return targetPortals.get(hunterDimension);
    }

    /**
     * Event handler for when a player right-clicks with an item.
     * Updates the tracker compass to point to the target or their portal.
     *
     * @param e The PlayerInteractEvent triggered when a player interacts.
     */
    @EventHandler
    public void onRightClick(PlayerInteractEvent e) {
        // avoid off-hand double firing
        if (e.getHand() != EquipmentSlot.HAND)
            return;

        Action a = e.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK)
            return;

        ItemStack item = e.getItem();
        if (item == null || item.getType() != Material.COMPASS || !item.hasItemMeta())
            return;

        CompassMeta meta = (CompassMeta) item.getItemMeta();
        if (!meta.getPersistentDataContainer().has(KEY, PersistentDataType.BYTE))
            return; // not our compass

        Player hunter = e.getPlayer();
        Player target = getTargetPlayer();

        if (target == null) {
            hunter.sendMessage("§eNo target set. Use §f/track <player>§e first.");
            return;
        }

        // Check if hunter and target are in the same dimension
        if (hunter.getWorld().getEnvironment() == target.getWorld().getEnvironment()) {
            // Same dimension: point directly to the target
            updateCompass(item, target.getLocation(), hunter);
        } else {
            // Different dimensions: point to the portal
            Location portalLocation = getLastPortalLocation(target, hunter);
            if (portalLocation == null) {
                hunter.sendMessage("§eTarget hasn't used a portal from your dimension yet.");
                return;
            }
            updateCompass(item, portalLocation, hunter);
        }
    }

    /**
     * Updates the tracker compass to point to the specified location.
     *
     * @param item     The tracker compass item.
     * @param location The location to point the compass to.
     * @param hunter   The player using the tracker compass.
     */
    private void updateCompass(ItemStack item, Location location, Player hunter) {
        CompassMeta meta = (CompassMeta) item.getItemMeta();
        meta.setLodestone(location);
        meta.setLodestoneTracked(false);
        meta.setDisplayName("§6Player Tracker Compass");
        item.setItemMeta(meta);

        // Show distance feedback (horizontal distance only)
        double deltaX = hunter.getLocation().getX() - location.getX();
        double deltaZ = hunter.getLocation().getZ() - location.getZ();
        int distance = (int) Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        hunter.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent
                        .fromLegacyText(
                                "§e" + Bukkit.getPlayer(globalTarget).getDisplayName() + " is " + distance + "m away"));
    }
}
