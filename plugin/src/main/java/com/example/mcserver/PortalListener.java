package com.example.mcserver;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PortalListener implements Listener {
    private final AuthPlugin plugin;
    private final AuthStore store;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public PortalListener(AuthPlugin plugin, AuthStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!player.getWorld().getName().equals("lobby")) return;
        if (!store.isLoggedIn(player.getUniqueId())) return;

        Block block = player.getLocation().getBlock();
        if (block.getType() != Material.PORTAL) return;

        long now = System.currentTimeMillis();
        Long last = cooldowns.get(player.getUniqueId());
        if (last != null && now - last < 4000) return;
        cooldowns.put(player.getUniqueId(), now);

        World creative = plugin.getServer().getWorld("world");
        if (creative == null) return;

        Location target = store.creativeSpawn(creative);
        player.sendMessage(org.bukkit.ChatColor.AQUA + "Entering the Creative world...");
        // Small delay so the player sees the message before switching worlds
        new BukkitRunnable() {
            @Override
            public void run() {
                player.teleport(target);
            }
        }.runTaskLater(plugin, 10L);
    }
}
