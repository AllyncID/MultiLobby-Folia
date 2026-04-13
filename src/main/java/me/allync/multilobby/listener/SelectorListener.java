package me.allync.multilobby.listener;

import me.allync.multilobby.config.ConfigManager;
import me.allync.multilobby.service.MenuService;
import me.allync.multilobby.service.SelectorService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public final class SelectorListener implements Listener {

    private final ConfigManager configManager;
    private final SelectorService selectorService;
    private final MenuService menuService;

    public SelectorListener(ConfigManager configManager, SelectorService selectorService, MenuService menuService) {
        this.configManager = configManager;
        this.selectorService = selectorService;
        this.menuService = menuService;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSelectorUse(PlayerInteractEvent event) {
        ItemStack item = event.getItem();
        if (!this.selectorService.isSelectorItem(item)) {
            return;
        }

        Action action = event.getAction();
        boolean openMenu =
                (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) && this.configManager.openMenuOnRightClick()
                        || (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) && this.configManager.openMenuOnLeftClick();

        if (!openMenu) {
            return;
        }

        event.setCancelled(true);
        this.menuService.openMenu(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!this.configManager.protectSelectorItem()) {
            return;
        }

        ItemStack current = event.getCurrentItem();
        ItemStack cursor = event.getCursor();
        if (this.selectorService.isSelectorItem(current) || this.selectorService.isSelectorItem(cursor)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (!this.configManager.protectSelectorItem()) {
            return;
        }

        if (this.selectorService.isSelectorItem(event.getOldCursor())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!this.configManager.protectSelectorItem()) {
            return;
        }

        if (this.selectorService.isSelectorItem(event.getItemDrop().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSwap(PlayerSwapHandItemsEvent event) {
        if (!this.configManager.protectSelectorItem()) {
            return;
        }

        if (this.selectorService.isSelectorItem(event.getMainHandItem()) || this.selectorService.isSelectorItem(event.getOffHandItem())) {
            event.setCancelled(true);
        }
    }
}
