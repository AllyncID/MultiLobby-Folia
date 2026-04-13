package me.allync.multilobby.model;

import org.bukkit.Location;
import org.bukkit.Material;

public final class HubDefinition {

    private final String id;
    private final boolean enabled;
    private final String displayName;
    private final Material icon;
    private final int menuSlot;
    private final int maxPlayers;
    private final Location spawn;

    public HubDefinition(String id, boolean enabled, String displayName, Material icon, int menuSlot, int maxPlayers, Location spawn) {
        this.id = id;
        this.enabled = enabled;
        this.displayName = displayName;
        this.icon = icon;
        this.menuSlot = menuSlot;
        this.maxPlayers = maxPlayers;
        this.spawn = spawn == null ? null : spawn.clone();
    }

    public String id() {
        return this.id;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public String displayName() {
        return this.displayName;
    }

    public Material icon() {
        return this.icon;
    }

    public int menuSlot() {
        return this.menuSlot;
    }

    public int maxPlayers() {
        return this.maxPlayers;
    }

    public Location spawn() {
        return this.spawn == null ? null : this.spawn.clone();
    }

    public boolean hasSpawn() {
        return this.spawn != null;
    }
}
