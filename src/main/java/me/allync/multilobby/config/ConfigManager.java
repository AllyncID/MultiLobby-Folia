package me.allync.multilobby.config;

import me.allync.multilobby.MultiLobbyPlugin;
import me.allync.multilobby.model.HubDefinition;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemFlag;

import java.io.File;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public final class ConfigManager {

    private final MultiLobbyPlugin plugin;
    private File messagesFile;
    private FileConfiguration messagesConfig;
    private Map<String, HubDefinition> hubs = new LinkedHashMap<>();

    public ConfigManager(MultiLobbyPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        this.plugin.saveDefaultConfig();
        this.plugin.reloadConfig();

        this.messagesFile = new File(this.plugin.getDataFolder(), "messages.yml");
        if (!this.messagesFile.exists()) {
            this.plugin.saveResource("messages.yml", false);
        }

        this.messagesConfig = YamlConfiguration.loadConfiguration(this.messagesFile);
        this.loadHubs();
    }

    public void reload() {
        this.load();
    }

    public FileConfiguration messages() {
        return this.messagesConfig;
    }

    public Collection<HubDefinition> enabledHubs() {
        return this.hubs.values().stream().filter(HubDefinition::enabled).toList();
    }

    public Collection<HubDefinition> validHubs() {
        return this.hubs.values().stream().filter(HubDefinition::enabled).filter(HubDefinition::hasSpawn).toList();
    }

    public Map<String, HubDefinition> hubs() {
        return Collections.unmodifiableMap(this.hubs);
    }

    public HubDefinition hub(String hubId) {
        return this.hubs.get(hubId);
    }

    public boolean assignOnJoin() {
        return this.plugin.getConfig().getBoolean("settings.assign-on-join", true);
    }

    public boolean giveSelectorOnJoin() {
        return this.plugin.getConfig().getBoolean("settings.give-selector-on-join", true);
    }

    public int selectorSlot() {
        return Math.max(0, Math.min(8, this.plugin.getConfig().getInt("settings.selector-slot", 4)));
    }

    public boolean overwriteSelectorSlot() {
        return this.plugin.getConfig().getBoolean("settings.overwrite-selector-slot", true);
    }

    public boolean protectSelectorItem() {
        return this.plugin.getConfig().getBoolean("settings.protect-selector-item", true);
    }

    public boolean openMenuOnRightClick() {
        return this.plugin.getConfig().getBoolean("settings.open-menu-on-right-click", true);
    }

    public boolean openMenuOnLeftClick() {
        return this.plugin.getConfig().getBoolean("settings.open-menu-on-left-click", false);
    }

    public long joinSetupDelayTicks() {
        return Math.max(1L, this.plugin.getConfig().getLong("settings.join-setup-delay-ticks", 2L));
    }

    public boolean clearInventoryOnJoin() {
        return this.plugin.getConfig().getBoolean("settings.clear-inventory-on-join", false);
    }

    public boolean clearArmorOnJoin() {
        return this.plugin.getConfig().getBoolean("settings.clear-armor-on-join", false);
    }

    public boolean allowOverflowWhenAllFull() {
        return this.plugin.getConfig().getBoolean("settings.allow-overflow-when-all-full", true);
    }

    public boolean sendAutoJoinMessage() {
        return this.plugin.getConfig().getBoolean("settings.send-auto-join-message", true);
    }

    public int menuSize() {
        int configured = this.plugin.getConfig().getInt("menu.size", 27);
        int rounded = Math.max(9, Math.min(54, ((configured + 8) / 9) * 9));
        return rounded == 0 ? 27 : rounded;
    }

    public String menuTitle() {
        return this.plugin.getConfig().getString("menu.title", "<gold><bold>Hub Selector");
    }

    public boolean fillEmptyMenuSlots() {
        return this.plugin.getConfig().getBoolean("menu.fill-empty-slots", true);
    }

    public Material menuFillerMaterial() {
        return this.materialFromPath("menu.filler-material", Material.GRAY_STAINED_GLASS_PANE);
    }

    public String menuFillerName() {
        return this.plugin.getConfig().getString("menu.filler-name", " ");
    }

    public boolean currentHubGlow() {
        return this.plugin.getConfig().getBoolean("menu.current-hub-glow", true);
    }

    public String menuStatusPlayers() {
        return this.plugin.getConfig().getString("menu.status-lore.players", "<gray>Players: <white><online></white>/<white><max>");
    }

    public String menuStatusCurrent() {
        return this.plugin.getConfig().getString("menu.status-lore.current", "<green>You are already here.");
    }

    public String menuStatusAvailable() {
        return this.plugin.getConfig().getString("menu.status-lore.available", "<yellow>Click to move to this hub.");
    }

    public String menuStatusFull() {
        return this.plugin.getConfig().getString("menu.status-lore.full", "<red>This hub is currently full.");
    }

    public String menuStatusOverflow() {
        return this.plugin.getConfig().getString("menu.status-lore.overflow", "<gold>All hubs are full, but overflow mode is active.");
    }

    public String menuStatusUnconfigured() {
        return this.plugin.getConfig().getString("menu.status-lore.unconfigured", "<red>This hub does not have a valid spawn yet.");
    }

    public Material selectorMaterial() {
        return this.materialFromPath("selector-item.material", Material.COMPASS);
    }

    public int selectorAmount() {
        return Math.max(1, this.plugin.getConfig().getInt("selector-item.amount", 1));
    }

    public int selectorCustomModelData() {
        return Math.max(0, this.plugin.getConfig().getInt("selector-item.custom-model-data", 0));
    }

    public boolean selectorGlint() {
        return this.plugin.getConfig().getBoolean("selector-item.enchanted-glint", false);
    }

    public boolean selectorUnbreakable() {
        return this.plugin.getConfig().getBoolean("selector-item.unbreakable", true);
    }

    public String selectorName() {
        return this.plugin.getConfig().getString("selector-item.name", "<gold><bold>Hub Selector");
    }

    public List<String> selectorLore() {
        return this.plugin.getConfig().getStringList("selector-item.lore");
    }

    public ItemFlag[] hiddenFlags() {
        return new ItemFlag[]{ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ENCHANTS};
    }

    public boolean saveHubSpawn(String hubId, Location location) {
        if (!this.hubs.containsKey(hubId) || location == null || location.getWorld() == null) {
            return false;
        }

        String basePath = "hubs." + hubId + ".spawn";
        this.plugin.getConfig().set(basePath + ".world", location.getWorld().getName());
        this.plugin.getConfig().set(basePath + ".x", location.getX());
        this.plugin.getConfig().set(basePath + ".y", location.getY());
        this.plugin.getConfig().set(basePath + ".z", location.getZ());
        this.plugin.getConfig().set(basePath + ".yaw", location.getYaw());
        this.plugin.getConfig().set(basePath + ".pitch", location.getPitch());
        this.plugin.saveConfig();
        this.loadHubs();
        return true;
    }

    private void loadHubs() {
        Map<String, HubDefinition> loadedHubs = new LinkedHashMap<>();
        ConfigurationSection section = this.plugin.getConfig().getConfigurationSection("hubs");
        if (section == null) {
            this.hubs = loadedHubs;
            return;
        }

        for (String hubId : section.getKeys(false)) {
            ConfigurationSection hubSection = section.getConfigurationSection(hubId);
            if (hubSection == null) {
                continue;
            }

            boolean enabled = hubSection.getBoolean("enabled", true);
            String displayName = hubSection.getString("display-name", hubId);
            Material icon = this.materialValue(hubSection.getString("icon"), Material.PAPER);
            int slot = Math.max(0, Math.min(53, hubSection.getInt("menu-slot", 0)));
            int maxPlayers = Math.max(1, hubSection.getInt("max-players", 20));
            Location spawn = this.readLocation(hubId, hubSection.getConfigurationSection("spawn"));
            loadedHubs.put(hubId, new HubDefinition(hubId, enabled, displayName, icon, slot, maxPlayers, spawn));
        }

        this.hubs = loadedHubs;
    }

    private Location readLocation(String hubId, ConfigurationSection section) {
        if (section == null) {
            return null;
        }

        String worldName = section.getString("world");
        if (worldName == null || worldName.isBlank()) {
            return null;
        }

        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            this.plugin.getLogger().warning("Hub " + hubId + " references an unknown world: " + worldName);
            return null;
        }

        return new Location(
                world,
                section.getDouble("x"),
                section.getDouble("y"),
                section.getDouble("z"),
                (float) section.getDouble("yaw"),
                (float) section.getDouble("pitch")
        );
    }

    private Material materialFromPath(String path, Material fallback) {
        return this.materialValue(this.plugin.getConfig().getString(path), fallback);
    }

    private Material materialValue(String rawValue, Material fallback) {
        if (rawValue == null || rawValue.isBlank()) {
            return fallback;
        }

        Material material = Material.matchMaterial(rawValue);
        if (material != null) {
            return material;
        }

        this.plugin.getLogger().log(Level.WARNING, "Unknown material in configuration: {0}. Falling back to {1}", new Object[]{rawValue, fallback});
        return fallback;
    }
}
