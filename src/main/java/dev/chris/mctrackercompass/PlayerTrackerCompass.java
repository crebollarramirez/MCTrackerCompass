package dev.chris.mctrackercompass;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CompassMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.UUID;

public class PlayerTrackerCompass implements Listener {
    private final JavaPlugin plugin;
    private final NamespacedKey KEY;
    // single target that all hunters track
    private UUID globalTarget = null;

    public PlayerTrackerCompass(JavaPlugin plugin) {
        this.plugin = plugin;
        this.KEY = new NamespacedKey(plugin, "is_tracker_compass");
    }

    // === API used by App.java ===
    public Player getTargetPlayer(Player hunter) {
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
        Player target = getTargetPlayer(hunter);

        if (target == null) {
            hunter.sendMessage("§eNo target set. Use §f/track <player>§e first.");
            return;
        }

        // Overworld-only
        if (hunter.getWorld().getEnvironment() != World.Environment.NORMAL) {
            hunter.sendMessage("§7Tracking only works in the §eOverworld§7.");
            return;
        }
        if (target.getWorld().getEnvironment() != World.Environment.NORMAL) {
            hunter.sendMessage("§7Your target is not in the §eOverworld§7.");
            return;
        }

        // Update THIS compass to the target's current location
        Location loc = target.getLocation();
        meta.setLodestone(loc);
        meta.setLodestoneTracked(false);
        if (!"§6Player Tracker Compass".equals(meta.getDisplayName())) {
            meta.setDisplayName("§6Player Tracker Compass");
        }
        item.setItemMeta(meta);

        // Show distance feedback (horizontal distance only)
        double deltaX = hunter.getLocation().getX() - loc.getX();
        double deltaZ = hunter.getLocation().getZ() - loc.getZ();
        int distance = (int) Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        hunter.spigot().sendMessage(net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                net.md_5.bungee.api.chat.TextComponent
                        .fromLegacyText("§e" + target.getName() + " is " + distance + "m away"));
    }
}
