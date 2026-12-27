package com.example.mcserver;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class AuthPlugin extends JavaPlugin {
    private AuthStore store;
    private PortalListener portals;
    private JoinQuitListener joins;

    @Override
    public void onEnable() {
        store = new AuthStore(getDataFolder());
        portals = new PortalListener(this, store);
        joins = new JoinQuitListener(this, store);
        getServer().getPluginManager().registerEvents(portals, this);
        getServer().getPluginManager().registerEvents(joins, this);
        new WorldSetup(this).setupAll();
        getLogger().info("AuthPlugin enabled - /register and /login active");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }
        Player player = (Player) sender;
        String name = cmd.getName().toLowerCase();

        if (name.equals("register")) {
            if (args.length != 2) {
                player.sendMessage(ChatColor.YELLOW + "Usage: /register <password> <confirm password>");
                return true;
            }
            if (!args[0].equals(args[1])) {
                player.sendMessage(ChatColor.RED + "Passwords do not match.");
                return true;
            }
            if (args[0].length() < 4) {
                player.sendMessage(ChatColor.RED + "Password must be at least 4 characters.");
                return true;
            }
            if (store.isRegistered(player.getUniqueId())) {
                player.sendMessage(ChatColor.RED + "You are already registered. Use /login <password>.");
                return true;
            }
            store.register(player.getUniqueId(), args[0]);
            store.setLoggedIn(player.getUniqueId(), true);
            player.sendMessage(ChatColor.GREEN + "Registered and logged in. Welcome!");
            joins.sendToLobby(player);
            return true;
        }

        if (name.equals("login")) {
            if (args.length != 1) {
                player.sendMessage(ChatColor.YELLOW + "Usage: /login <password>");
                return true;
            }
            if (!store.isRegistered(player.getUniqueId())) {
                player.sendMessage(ChatColor.RED + "You are not registered. Use /register <password> <confirm password> first.");
                return true;
            }
            if (store.isLoggedIn(player.getUniqueId())) {
                player.sendMessage(ChatColor.YELLOW + "You are already logged in.");
                return true;
            }
            if (!store.checkPassword(player.getUniqueId(), args[0])) {
                player.sendMessage(ChatColor.RED + "Wrong password.");
                return true;
            }
            store.setLoggedIn(player.getUniqueId(), true);
            player.sendMessage(ChatColor.GREEN + "Logged in. Welcome back!");
            joins.sendToLobby(player);
            return true;
        }
        return false;
    }
}
