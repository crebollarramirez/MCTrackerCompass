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

public class PlayerTrackerCompass implements Listener {
    private final JavaPlugin plugin;
    private final NamespacedKey KEY;
    // single target that all hunters track
    private UUID globalTarget = null;
    // track portal locations for cross-dimensional tracking
    private final Map<UUID, Location> lastPortalLocations = new HashMap<>();

    public PlayerTrackerCompass(JavaPlugin plugin) {
        this.plugin = plugin;
        this.KEY = new NamespacedKey(plugin, "is_tracker_compass");
    }

    // === API used by App.java ===
    public Player getTargetPlayer() {
        return globalTarget == null ? null : Bukkit.getPlayer(globalTarget);
    }

    public ItemStack createTrackerCompass(Player hunter, Player target) {
        globalTarget = target.getUniqueId();
        ItemStack comp = new ItemStack(Material.COMPASS);
        CompassMeta meta = (CompassMeta) comp.getItemMeta();
        meta.setDisplayName("§6Player Tracker Compass");
        // set compass to immediately point to the target's current location
        meta.setLodestone(target.getLocation());
        meta.setLodestoneTracked(false);
        meta.getPersistentDataContainer().set(KEY, PersistentDataType.BYTE, (byte) 1);
        comp.setItemMeta(meta);
        return comp;
    }

    public void removeTracker(Player hunter) {
        globalTarget = null;
    }

    // === Portal tracking ===
    @EventHandler
    private void onPlayerPortal(PlayerPortalEvent event) {
        Player player = event.getPlayer();
        Location portalLocation = event.getFrom(); // Location where the player entered the portal
        lastPortalLocations.put(player.getUniqueId(), portalLocation);
    }

    private Location getLastPortalLocation(Player player) {
        return lastPortalLocations.get(player.getUniqueId());
    }

    // === Right-click to update ===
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
            Location portalLocation = getLastPortalLocation(target);
            if (portalLocation == null) {
                hunter.sendMessage("§eTarget's portal location is unknown.");
                return;
            }
            updateCompass(item, portalLocation, hunter);
        }
    }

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
                        .fromLegacyText("§e" + Bukkit.getPlayer(globalTarget).getDisplayName() + " is " + distance + "m away"));
    }
}
