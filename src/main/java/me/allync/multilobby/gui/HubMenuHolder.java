package me.allync.multilobby.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.HashMap;
import java.util.Map;

public final class HubMenuHolder implements InventoryHolder {

    private final Map<Integer, String> slotToHub = new HashMap<>();
    private Inventory inventory;

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public void registerHubSlot(int slot, String hubId) {
        this.slotToHub.put(slot, hubId);
    }

    public String getHubId(int slot) {
        return this.slotToHub.get(slot);
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }
}
