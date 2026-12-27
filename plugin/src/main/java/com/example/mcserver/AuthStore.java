package com.example.mcserver;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class AuthStore {
    private final File file;
    private YamlConfiguration data;
    private final SecureRandom random = new SecureRandom();
    private final Set<UUID> loggedIn = new HashSet<>();

    public AuthStore(File dataFolder) {
        file = new File(dataFolder, "players.yml");
        data = YamlConfiguration.loadConfiguration(file);
    }

    public boolean isRegistered(UUID id) {
        return data.contains(id.toString());
    }

    public boolean isLoggedIn(UUID id) {
        return loggedIn.contains(id);
    }

    public void setLoggedIn(UUID id, boolean value) {
        if (value) loggedIn.add(id); else loggedIn.remove(id);
    }

    public void register(UUID id, String password) {
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        data.set(id.toString() + ".salt", Base64.getEncoder().encodeToString(salt));
        data.set(id.toString() + ".hash", hash(password, salt));
        save();
    }

    public boolean checkPassword(UUID id, String password) {
        String saltB64 = data.getString(id.toString() + ".salt");
        String hash = data.getString(id.toString() + ".hash");
        if (saltB64 == null || hash == null) return false;
        byte[] salt = Base64.getDecoder().decode(saltB64);
        return MessageDigest.isEqual(hash.getBytes(), hash(password, salt).getBytes());
    }

    private String hash(String password, byte[] salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            byte[] out = md.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : out) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void save() {
        try {
            data.save(file);
        } catch (Exception e) {
            Bukkit.getLogger().severe("[AuthPlugin] Could not save player data: " + e.getMessage());
        }
    }

    public Location lobbySpawn(World lobby) {
        return lobby.getSpawnLocation().add(0.5, 0, 0.5);
    }

    public Location creativeSpawn(World creative) {
        return creative.getSpawnLocation().add(0.5, 0, 0.5);
    }
}
