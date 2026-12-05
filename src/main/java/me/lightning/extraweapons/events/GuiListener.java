package me.lightning.extraweapons.events;

import me.lightning.extraweapons.gui.Gui;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

public class GuiListener implements Listener {

    @EventHandler
    public void onGuiClicks(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof Gui menu)) return;

        menu.handleMenu(e);
    }

    @EventHandler
    public void onGuiDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof Gui gui) {
            if (gui.clicksCancelled()) {
                e.setCancelled(true);
            }
        }
    }
}
