package me.allync.multilobby.service;

import me.allync.multilobby.MultiLobbyPlugin;
import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.model.HubDefinition;
import me.allync.multilobby.util.TextUtil;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SelectorService {

    private final ConfigManager configManager;
    private final MessageService messageService;
    private final NamespacedKey selectorKey;
    private HubService hubService;

    public SelectorService(MultiLobbyPlugin plugin, ConfigManager configManager, MessageService messageService) {
        this.configManager = configManager;
        this.messageService = messageService;
        this.selectorKey = new NamespacedKey(plugin, "hub_selector");
    }

    public void setHubService(HubService hubService) {
        this.hubService = hubService;
    }

    public boolean giveOrRefreshSelector(Player player) {
        PlayerInventory inventory = player.getInventory();
        this.removeSelectorItems(inventory);

        ItemStack selector = this.buildSelectorItem(player);
        int slot = this.configManager.selectorSlot();
        ItemStack current = inventory.getItem(slot);

        if (current != null && current.getType() != Material.AIR) {
            if (!this.configManager.overwriteSelectorSlot()) {
                this.messageService.send(player, "general.selector-slot-blocked");
                return false;
            }

            ItemStack displaced = current.clone();
            inventory.setItem(slot, null);
            Map<Integer, ItemStack> leftovers = inventory.addItem(displaced);
            if (!leftovers.isEmpty()) {
                inventory.setItem(slot, current);
                this.messageService.send(player, "general.selector-slot-blocked");
                return false;
            }
        }

        inventory.setItem(slot, selector);
        return true;
    }

    public boolean isSelectorItem(ItemStack itemStack) {
        if (itemStack == null || itemStack.getType() == Material.AIR || !itemStack.hasItemMeta()) {
            return false;
        }

        ItemMeta itemMeta = itemStack.getItemMeta();
        return itemMeta.getPersistentDataContainer().has(this.selectorKey, PersistentDataType.BYTE);
    }

    private ItemStack buildSelectorItem(Player player) {
        ItemStack itemStack = new ItemStack(this.configManager.selectorMaterial(), this.configManager.selectorAmount());
        ItemMeta itemMeta = itemStack.getItemMeta();

        HubDefinition currentHub = this.hubService == null ? null : this.hubService.currentHub(player.getUniqueId());
        String currentHubName = currentHub == null ? "None" : currentHub.displayName();

        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("current_hub", currentHubName);

        itemMeta.displayName(TextUtil.parse(TextUtil.replace(this.configManager.selectorName(), placeholders)));

        List<Component> lore = this.messageService.components(this.configManager.selectorLore(), placeholders);
        if (!lore.isEmpty()) {
            itemMeta.lore(lore);
        }

        itemMeta.setUnbreakable(this.configManager.selectorUnbreakable());
        itemMeta.getPersistentDataContainer().set(this.selectorKey, PersistentDataType.BYTE, (byte) 1);
        for (var flag : this.configManager.hiddenFlags()) {
            itemMeta.addItemFlags(flag);
        }

        if (this.configManager.selectorCustomModelData() > 0) {
            itemMeta.setCustomModelData(this.configManager.selectorCustomModelData());
        }

        if (this.configManager.selectorGlint()) {
            itemMeta.setEnchantmentGlintOverride(true);
        }

        itemStack.setItemMeta(itemMeta);
        return itemStack;
    }

    private void removeSelectorItems(PlayerInventory inventory) {
        for (int slot = 0; slot < inventory.getSize(); slot++) {
            ItemStack item = inventory.getItem(slot);
            if (this.isSelectorItem(item)) {
                inventory.setItem(slot, null);
            }
        }
    }
}
