package me.lightning.extraweapons.gui;

import me.lightning.extraweapons.ArmorRegistry;
import me.lightning.extraweapons.Category;
import me.lightning.extraweapons.ItemBuilder;
import me.lightning.extraweapons.ItemRegistry;
import me.lightning.extraweapons.armor.CustomArmor;
import me.lightning.extraweapons.items.CustomItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class ItemsGui {
    private static final ItemStack meleeItem = new ItemBuilder(Material.DIAMOND_SWORD).itemName(Component.text("Melee").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).build();
    private static final ItemStack armorSetItem = new ItemBuilder(Material.ARMOR_STAND).itemName(Component.text("Armor Sets").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack armorItem = new ItemBuilder(Material.LEATHER_CHESTPLATE).itemName(Component.text("Armor").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).color(Color.fromRGB(85, 90, 100)).flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_DYE).build();
    private static final ItemStack rangedItem = new ItemBuilder(Material.BOW).itemName(Component.text("Ranged").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack miscItem = new ItemBuilder(Material.ENDER_CHEST).itemName(Component.text("Miscellaneous").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack throwableItem = new ItemBuilder(Material.SNOWBALL).itemName(Component.text("Throwables").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack closeItem = new ItemBuilder(Material.BARRIER).itemName(Component.text("Close").decoration(TextDecoration.BOLD,true).color(TextColor.color(220, 75, 75))).clean().build();

    public static Gui mainGui() {
        Gui mainGui = new Gui(Component.text("Extra Weapons"), 5);

        mainGui.cancelClicks(true);

        for (int i = 0; i < 45 ; i++) mainGui.setItem(i, mainGui.fillerGlass());

        mainGui.setItem(11, meleeItem, e -> categoryGui(Category.MELEE).open((Player) e.getWhoClicked()));
        mainGui.setItem(13, armorItem, e -> categoryGui(Category.ARMOR).open((Player) e.getWhoClicked()));
        mainGui.setItem(15, armorSetItem, e -> categoryGui(Category.ARMOR_SET).open((Player) e.getWhoClicked()));
        mainGui.setItem(20, rangedItem, e -> categoryGui(Category.RANGED).open((Player) e.getWhoClicked()));
        mainGui.setItem(22, miscItem, e -> categoryGui(Category.MISC).open((Player) e.getWhoClicked()));
        mainGui.setItem(24, throwableItem, e -> categoryGui(Category.THROWABLES).open((Player) e.getWhoClicked()));
        mainGui.setItem(40, closeItem, e -> mainGui.getInventory().close());

        return mainGui;
    }

    public static Gui categoryGui(Category category) {
        String title = category.getGuiTitle();

        Gui categoryGui = new Gui(Component.text(title),3);

        int size = categoryGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            categoryGui.setItem(i, categoryGui.fillerGlass(), e -> e.setCancelled(true));
        }

        if (category != Category.ARMOR && category != Category.ARMOR_SET) {
            for (CustomItem item : ItemRegistry.getAll()) {

                if (item.category() == category) {
                    categoryGui.addItem(item.getItem());
                }
            }
        } else {
            for (CustomArmor armor : ArmorRegistry.getAll()) {

                if (armor.category() == category) {
                    categoryGui.addItem(armor.getItem());
                }
            }
        }


        int previousSlot = size - 9;
        int nextSlot = size - 1;

        categoryGui.setItem(previousSlot, categoryGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!categoryGui.canPrevious()) {
                mainGui().open((Player) e.getWhoClicked());
            } else {
                categoryGui.previous();
            }
        });

        if (categoryGui.canNext()) {
            categoryGui.setItem(nextSlot, categoryGui.nextArrow(), e -> {
                e.setCancelled(true);
                categoryGui.next();
            });
        }

        return categoryGui;
    }

}
