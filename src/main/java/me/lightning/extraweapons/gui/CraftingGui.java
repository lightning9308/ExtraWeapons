package me.lightning.extraweapons.gui;

import me.lightning.extraweapons.*;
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
import org.codehaus.plexus.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class CraftingGui {
    private static final ItemStack meleeItem = new ItemBuilder(Material.DIAMOND_SWORD).itemName(Component.text("Melee").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP).build();
    private static final ItemStack armorSetItem = new ItemBuilder(Material.ARMOR_STAND).itemName(Component.text("Armor Sets").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack armorItem = new ItemBuilder(Material.LEATHER_CHESTPLATE).itemName(Component.text("Armor").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).color(Color.fromRGB(85, 90, 100)).flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_DYE).build();
    private static final ItemStack rangedItem = new ItemBuilder(Material.BOW).itemName(Component.text("Ranged").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack miscItem = new ItemBuilder(Material.ENDER_CHEST).itemName(Component.text("Miscellaneous").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack throwableItem = new ItemBuilder(Material.SNOWBALL).itemName(Component.text("Throwables").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack closeItem = new ItemBuilder(Material.BARRIER).itemName(Component.text("Close").decoration(TextDecoration.BOLD,true).color(TextColor.color(220, 75, 75))).clean().build();
    private static final ItemStack typeShapedItem = new ItemBuilder(Material.CRAFTING_TABLE)
            .itemName(Component.text("Recipe Type")
                    .color(TextColor.color(235, 167, 29))
                    .decoration(TextDecoration.BOLD,true))
            .lore(
                    Component.text("§7────────"),
                    Component.text("§2● Shaped"),
                    Component.text("§8○ Shapeless"))
            .clean().build();

    private static final ItemStack typeShapelessItem = new ItemBuilder(Material.CRAFTING_TABLE)
            .itemName(Component.text("Recipe Type")
                    .color(TextColor.color(235, 167, 29))
                    .decoration(TextDecoration.BOLD,true))
            .lore(
                    Component.text("§7────────"),
                    Component.text("§8○ Shaped"),
                    Component.text("§2● Shapeless"))
            .clean().build();
    private static final ItemStack confirmItem = new ItemBuilder(Material.LIME_DYE).itemName(Component.text("Confirm Recipe").decoration(TextDecoration.BOLD,true).color(TextColor.color(100, 250, 100))).clean().build();
    private static final ItemStack enabledItem = new ItemBuilder(Material.LIME_CONCRETE).itemName(Component.text("Enabled").decoration(TextDecoration.BOLD,true).color(TextColor.color(100, 250, 100))).clean().build();
    private static final ItemStack disabledItem = new ItemBuilder(Material.RED_CONCRETE).itemName(Component.text("Disabled").decoration(TextDecoration.BOLD,true).color(TextColor.color(220, 75, 75))).clean().build();

    public static Gui mainGui() {
        Gui mainGui = new Gui(Component.text("Extra Weapons Recipes"), 5);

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

        categoryGui.cancelClicks(true);

        int size = categoryGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            categoryGui.setItem(i, categoryGui.fillerGlass());
        }

        if (category != Category.ARMOR && category != Category.ARMOR_SET) {
            for (CustomItem customItem : ItemRegistry.getAll()) {

                if (customItem.category() == category) {
                    categoryGui.addItem(new ItemBuilder(customItem.getItem())
                            .clean()
                            .appendLore(Component.text("§7§l──────────"))
                            .appendLore(Component.text("§aClick to edit recipe"))
                            .build(), e -> recipeGui(customItem.getItem(), categoryGui(category)).open((Player) e.getWhoClicked()));
                }
            }
        } else {
            for (CustomArmor armor : ArmorRegistry.getAll()) {

                if (armor.category() == category) {
                    categoryGui.addItem(new ItemBuilder(armor.getItem())
                            .clean()
                            .appendLore(Component.text("§7§l──────────"))
                            .appendLore(Component.text("§aClick to edit recipe"))
                            .build(), e -> recipeGui(armor.getItem(), categoryGui(category)).open((Player) e.getWhoClicked()));
                }
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        categoryGui.setItem(previousSlot, categoryGui.previousArrow(), e -> {
            if (!categoryGui.canPrevious()) {
                mainGui().open((Player) e.getWhoClicked());
            } else {
                categoryGui.previous();
            }
        });

        if (categoryGui.canNext()) {
            categoryGui.setItem(nextSlot, categoryGui.nextArrow(), e -> categoryGui.next());
        }

        return categoryGui;
    }

    public static Gui recipeGui(ItemStack result, Gui prevGui) {
        List<Integer> craftingSlots = List.of(
                10, 11, 12,
                19, 20, 21,
                28, 29, 30
        );

        String itemName = StringUtils.capitaliseAllWords(Utils.getItemID(result).replace("_", " "));
        
        Gui recipeGui = new Gui(Component.text(itemName + " Recipe"), 6);
        AtomicBoolean shaped = new AtomicBoolean(CraftingManager.isShaped(Utils.getItemID(result)));
        AtomicBoolean enabled = new AtomicBoolean(CraftingManager.isEnabled(Utils.getItemID(result)));


        for (int i = 0; i < 54; i++) {
            if (craftingSlots.contains(i)) continue;

            recipeGui.setItem(i, recipeGui.fillerGlass(), e -> e.setCancelled(true));
        }

        recipeGui.setItem(25, result, e -> e.setCancelled(true));
        recipeGui.setItem(23, shaped.get() ? typeShapedItem : typeShapelessItem, e -> {
            e.setCancelled(true);
            shaped.set(!shaped.get());

            recipeGui.getInventory().setItem(23, shaped.get() ? typeShapedItem : typeShapelessItem);
        });

        if (CraftingManager.hasRecipe(Utils.getItemID(result))) {
            recipeGui.setItem(8, enabled.get() ? enabledItem : disabledItem, e -> {
                e.setCancelled(true);

                enabled.set(!enabled.get());

                CraftingManager.setEnabled(Utils.getItemID(result), enabled.get());

                recipeGui.getInventory().setItem(8, enabled.get() ? enabledItem : disabledItem);
            });
        }

        recipeGui.setItem(48, recipeGui.backArrow(), e -> {
            e.setCancelled(true);
            prevGui.open((Player) e.getWhoClicked());
        });

        recipeGui.setItem(49, closeItem, e -> {
            e.setCancelled(true);
            recipeGui.getInventory().close();
        });

        recipeGui.setItem(50, confirmItem, e -> {
            e.setCancelled(true);

            List<ItemStack> recipe = new ArrayList<>();
            List<Integer> amounts = new ArrayList<>();

            boolean empty = true;

            for (int i : craftingSlots) {
                ItemStack item = recipeGui.getInventory().getItem(i);

                if (item != null && !item.getType().isAir()) {
                    empty = false;
                }

                recipe.add(item);
                amounts.add(item == null ? null : item.getAmount());
            }

            if (empty) {
                CraftingManager.setEnabled(Utils.getItemID(result), false);
                e.getWhoClicked().sendMessage("§8[§6ExtraWeapons§8] §cRecipe disabled.");
                prevGui.open((Player) e.getWhoClicked());
                return;
            }

            CraftingManager.addRecipe(recipe, amounts, result, shaped.get(), enabled.get());
            CraftingManager.saveRecipe(recipe, amounts, result, shaped.get(), enabled.get());

            e.getWhoClicked().sendMessage("§8[§6ExtraWeapons§8] §aRecipe saved.");
            prevGui.open((Player) e.getWhoClicked());
        });

        List<ItemStack> ingredients = CraftingManager.getIngredients(Utils.getItemID(result), true);

        for (int i = 0; i < craftingSlots.size(); i++) {

            ItemStack item = ingredients.get(i);

            recipeGui.setItem(craftingSlots.get(i), item);
        }


        return recipeGui;
    }

}
