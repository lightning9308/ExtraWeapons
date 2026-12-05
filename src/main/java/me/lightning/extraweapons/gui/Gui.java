package me.lightning.extraweapons.gui;

import me.lightning.extraweapons.ItemBuilder;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Consumer;

public class Gui implements InventoryHolder {

    private record GuiItem(ItemStack item, Consumer<InventoryClickEvent> action) {}

    private final Inventory inventory;
    private final ItemStack previousArrow = new ItemBuilder(Material.ARROW).itemName(Component.text("Previous")).clean().build();
    private final ItemStack backArrow = new ItemBuilder(Material.ARROW).itemName(Component.text("Go Back")).clean().build();
    private final ItemStack nextArrow = new ItemBuilder(Material.ARROW).itemName(Component.text("Next")).clean().build();
    private final ItemStack fillerGlass = new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).itemName(Component.empty()).hideTooltip(true).clean().build();
    private final GuiItem[] layout;
    private final Map<Integer, GuiItem> fixed = new HashMap<>();
    private final List<GuiItem> items = new ArrayList<>();
    private boolean cancelClicks;
    private int page;

    public Gui(Component title, int rows) {
        inventory = Bukkit.createInventory(this, rows * 9, title);
        layout = new GuiItem[rows * 9];
    }

    public Gui cancelClicks(boolean cancel) {
        cancelClicks = cancel;

        return this;
    }

    public Gui setItem(int slot, ItemStack item) {
        return setItem(slot, item, null);
    }

    public Gui setItem(int slot, ItemStack item, Consumer<InventoryClickEvent> action) {
        fixed.put(slot, new GuiItem(item, action));
        refresh();

        return this;
    }

    public Gui addItem(ItemStack item) {
        return addItem(item, null);
    }

    public Gui addItem(ItemStack item, Consumer<InventoryClickEvent> action) {
        items.add(new GuiItem(item, action));
        refresh();

        return this;
    }

    public ItemStack previousArrow() {
        return previousArrow;
    }

    public ItemStack nextArrow() {
        return nextArrow;
    }

    public ItemStack backArrow() {
        return backArrow;
    }

    public ItemStack fillerGlass() {
        return fillerGlass;
    }

    public void next() {
        setPage(page + 1);
    }

    public void previous() {
        setPage(page - 1);
    }

    public boolean canPrevious() {
        return page != 0;
    }

    public boolean canNext() {
        return page < pages() - 1;
    }

    public boolean clicksCancelled() {
        return cancelClicks;
    }

    public void setPage(int page) {
        this.page = Math.max(0, Math.min(page, pages() - 1));
        render();
    }

    public int getPage() {
        return page;
    }

    private int perPage() {
        return layout.length - fixed.size();
    }

    public int pages() {
        int perPage = perPage();

        if (perPage == 0) return 1;

        return Math.max(1, (items.size() + perPage - 1) / perPage);
    }

    public void open(Player player) {
        render();

        player.openInventory(inventory);
    }

    public void handleMenu(InventoryClickEvent e) {
        if (cancelClicks) e.setCancelled(true);
        if (e.getClickedInventory() != inventory) return;

        GuiItem item = layout[e.getSlot()];
        if (item == null || item.action == null) return;

        item.action.accept(e);
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }

    private void refresh() {
        if (inventory.getViewers().isEmpty()) return;
        render();
    }

    private void render() {
        inventory.clear();
        Arrays.fill(layout, null);

        for (Map.Entry<Integer, GuiItem> entry : fixed.entrySet()) {
            layout[entry.getKey()] = entry.getValue();
            inventory.setItem(entry.getKey(), entry.getValue().item);
        }

        int index = page * perPage();

        for (int slot = 0; slot < layout.length && index < items.size(); slot++) {
            if (layout[slot] != null) continue;

            GuiItem item = items.get(index);

            layout[slot] = item;
            inventory.setItem(slot, item.item);
            index++;
        }
    }
}
