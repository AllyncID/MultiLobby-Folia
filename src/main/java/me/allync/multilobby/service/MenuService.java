package me.allync.multilobby.service;

import me.allync.multilobby.MultiLobbyPlugin;
import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.gui.HubMenuHolder;
import me.allync.multilobby.model.HubDefinition;
import me.allync.multilobby.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class MenuService {

    private final MultiLobbyPlugin plugin;
    private final ConfigManager configManager;
    private final HubService hubService;

    public MenuService(MultiLobbyPlugin plugin, ConfigManager configManager, HubService hubService) {
        this.plugin = plugin;
        this.configManager = configManager;
        this.hubService = hubService;
    }

    public void openMenu(Player player) {
        player.getScheduler().execute(this.plugin, () -> player.openInventory(this.createMenu(player)), null, 1L);
    }

    public Inventory createMenu(Player player) {
        HubMenuHolder holder = new HubMenuHolder();
        Inventory inventory = Bukkit.createInventory(holder, this.configManager.menuSize(), TextUtil.parse(this.configManager.menuTitle()));
        holder.setInventory(inventory);

        if (this.configManager.fillEmptyMenuSlots()) {
            ItemStack filler = this.createFillerItem();
            for (int slot = 0; slot < inventory.getSize(); slot++) {
                inventory.setItem(slot, filler);
            }
        }

        boolean allFull = this.hubService.allHubsAtCapacity();
        String currentHubId = this.hubService.currentHubId(player.getUniqueId());
        for (HubDefinition hub : this.configManager.enabledHubs()) {
            ItemStack item = this.createHubItem(hub, currentHubId, allFull);
            inventory.setItem(hub.menuSlot(), item);
            holder.registerHubSlot(hub.menuSlot(), hub.id());
        }

        return inventory;
    }

    private ItemStack createHubItem(HubDefinition hub, String currentHubId, boolean allFull) {
        Material material = hub.hasSpawn() ? hub.icon() : Material.BARRIER;
        ItemStack itemStack = new ItemStack(material);
        ItemMeta itemMeta = itemStack.getItemMeta();

        itemMeta.displayName(TextUtil.parse(hub.displayName()));

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("online", String.valueOf(this.hubService.playerCount(hub.id())));
        placeholders.put("max", String.valueOf(hub.maxPlayers()));

        List<String> loreLines = new ArrayList<>();
        loreLines.add(this.configManager.menuStatusPlayers());

        if (!hub.hasSpawn()) {
            loreLines.add(this.configManager.menuStatusUnconfigured());
        } else if (hub.id().equalsIgnoreCase(currentHubId)) {
            loreLines.add(this.configManager.menuStatusCurrent());
            if (this.configManager.currentHubGlow()) {
                itemMeta.setEnchantmentGlintOverride(true);
            }
        } else if (this.hubService.playerCount(hub.id()) < hub.maxPlayers()) {
            loreLines.add(this.configManager.menuStatusAvailable());
        } else if (allFull && this.configManager.allowOverflowWhenAllFull()) {
            loreLines.add(this.configManager.menuStatusOverflow());
        } else {
            loreLines.add(this.configManager.menuStatusFull());
        }

        itemMeta.lore(TextUtil.parseList(loreLines, placeholders));
        itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private ItemStack createFillerItem() {
        ItemStack itemStack = new ItemStack(this.configManager.menuFillerMaterial());
        ItemMeta itemMeta = itemStack.getItemMeta();
        itemMeta.displayName(TextUtil.parse(this.configManager.menuFillerName()));
        itemMeta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES);
        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }
}
