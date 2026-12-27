package com.example.mcserver;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.scheduler.BukkitRunnable;

public class JoinQuitListener implements Listener {
    private final AuthPlugin plugin;
    private final AuthStore store;

    public JoinQuitListener(AuthPlugin plugin, AuthStore store) {
        this.plugin = plugin;
        this.store = store;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        store.setLoggedIn(player.getUniqueId(), false);
        World auth = Bukkit.getWorld("authworld");
        if (auth != null) {
            player.teleport(auth.getSpawnLocation().add(0.5, 0, 0.5));
        }
        if (!store.isRegistered(player.getUniqueId())) {
            player.sendMessage(ChatColor.GOLD + "Welcome! Register to play:");
            player.sendMessage(ChatColor.GOLD + "/register <password> <confirm password>");
        } else {
            player.sendMessage(ChatColor.GOLD + "Welcome back! Please log in:");
            player.sendMessage(ChatColor.GOLD + "/login <password>");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        store.setLoggedIn(event.getPlayer().getUniqueId(), false);
    }

    public void sendToLobby(Player player) {
        World lobby = Bukkit.getWorld("lobby");
        if (lobby == null) {
            player.sendMessage(ChatColor.RED + "Lobby is not ready yet, try again in a moment.");
            return;
        }
        Location target = store.lobbySpawn(lobby);
        new BukkitRunnable() {
            @Override
            public void run() {
                player.teleport(target);
                player.sendMessage(ChatColor.AQUA + "You are in the Lobby. Step into the portal to reach the Creative world!");
            }
        }.runTaskLater(plugin, 10L);
    }

    // Block movement and building until logged in
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (store.isLoggedIn(player.getUniqueId())) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if (from.getX() != to.getX() || from.getZ() != to.getZ()) {
            event.setTo(from);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        if (!store.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        if (!store.isLoggedIn(event.getPlayer().getUniqueId())) {
            event.setCancelled(true);
        }
    }
}
