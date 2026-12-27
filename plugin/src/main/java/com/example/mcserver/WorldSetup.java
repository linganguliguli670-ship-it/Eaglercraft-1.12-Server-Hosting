package com.example.mcserver;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.WorldType;
import org.bukkit.block.Block;
import org.bukkit.scheduler.BukkitRunnable;

public class WorldSetup {
    private final AuthPlugin plugin;

    public WorldSetup(AuthPlugin plugin) {
        this.plugin = plugin;
    }

    public void setupAll() {
        World auth = getOrCreateVoidWorld("authworld");
        buildAuthRoom(auth);
        World lobby = getOrCreateVoidWorld("lobby");
        buildLobbyIsland(lobby);
    }

    private World getOrCreateVoidWorld(String name) {
        World existing = Bukkit.getWorld(name);
        if (existing != null) return existing;
        World world = Bukkit.createWorld(new WorldCreator(name)
                .type(WorldType.FLAT)
                .generateStructures(false)
                .environment(World.Environment.NORMAL));
        if (world != null) {
            world.setSpawnFlags(false, false);
            world.setKeepSpawnInMemory(true);
        }
        return world;
    }

    private void buildAuthRoom(World world) {
        Location spawn = world.getSpawnLocation();
        int bx = spawn.getBlockX(), by = spawn.getBlockY(), bz = spawn.getBlockZ();
        // Floor platform 9x9 of stone so players stand somewhere visible in the void
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                world.getBlockAt(bx + x, by - 1, bz + z).setType(Material.STONE);
            }
        }
    }

    private void buildLobbyIsland(World world) {
        Location spawn = world.getSpawnLocation();
        int cx = spawn.getBlockX(), cy = spawn.getBlockY(), cz = spawn.getBlockZ();

        // Grass island: 11x11 at spawn level, with a dirt layer below for shape
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                world.getBlockAt(cx + x, cy - 1, cz + z).setType(Material.GRASS);
                world.getBlockAt(cx + x, cy - 2, cz + z).setType(Material.DIRT);
            }
        }
        // A few decorative touches: welcome sign area (beacon-style light via glowstone)
        world.getBlockAt(cx, cy - 1, cz).setType(Material.GLOWSTONE);

        // Portal frame: 4 wide x 5 tall obsidian frame at the island edge, filled with portal blocks
        int px = cx + 4; // east edge of island
        int py = cy;     // standing level
        int pz = cz;

        for (int y = 0; y < 5; y++) {
            for (int z = -1; z <= 2; z++) {
                boolean isFrame = (y == 0 || y == 4 || z == -1 || z == 2);
                Block b = world.getBlockAt(px, py + y, pz + z);
                if (isFrame) {
                    b.setType(Material.OBSIDIAN);
                } else {
                    b.setType(Material.PORTAL);
                }
            }
        }
        plugin.getLogger().info("Lobby island and portal built at " + cx + "," + cy + "," + cz);
    }
}
