package me.lightning.extraweapons.Gui;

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
    private static final ItemStack armor = new ItemBuilder(Material.LEATHER_CHESTPLATE).itemName(Component.text("Armor").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).color(Color.fromRGB(85, 90, 100)).flags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ADDITIONAL_TOOLTIP, ItemFlag.HIDE_DYE).build();
    private static final ItemStack rangedItem = new ItemBuilder(Material.BOW).itemName(Component.text("Ranged").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack miscItem = new ItemBuilder(Material.ENDER_CHEST).itemName(Component.text("Miscellaneous").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack throwableItem = new ItemBuilder(Material.SNOWBALL).itemName(Component.text("Throwables").decoration(TextDecoration.BOLD, true).color(TextColor.color(174, 188, 195))).clean().build();
    private static final ItemStack closeItem = new ItemBuilder(Material.BARRIER).itemName(Component.text("Close").decoration(TextDecoration.BOLD,true).color(TextColor.color(220, 75, 75))).clean().build();

    public static Gui MainGui() {
        Gui mainGui = new Gui(Component.text("Extra Weapons"), 5);

        for (int i = 0; i < 45 ; i++) {
            mainGui.setItem(i, mainGui.fillerGlass(), e -> e.setCancelled(true));
        }

        mainGui.setItem(11, meleeItem, e -> {
            e.setCancelled(true);
            MeleeGui().open((Player) e.getWhoClicked());
        });
        mainGui.setItem(13, armor, e -> {
            e.setCancelled(true);
            ArmorGui().open((Player) e.getWhoClicked());
        });
        mainGui.setItem(15, armorSetItem, e -> {
            e.setCancelled(true);
            ArmorSetGui().open((Player) e.getWhoClicked());
        });
        mainGui.setItem(20, rangedItem, e -> {
            e.setCancelled(true);
            RangedGui().open((Player) e.getWhoClicked());
        });
        mainGui.setItem(22, miscItem, e -> {
            e.setCancelled(true);
            MiscGui().open((Player) e.getWhoClicked());
        });
        mainGui.setItem(24, throwableItem, e -> {
            e.setCancelled(true);
            ThrowablesGui().open((Player) e.getWhoClicked());
        });

        mainGui.setItem(40, closeItem, e -> {
            e.setCancelled(true);
            mainGui.getInventory().close();
        });

        return mainGui;
    }

    public static Gui MeleeGui() {
        Gui meleeGui = new Gui(Component.text("Melee"),3);

        int size = meleeGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            meleeGui.setItem(i, meleeGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomItem melee : ItemRegistry.getAll()) {

            if (melee.category() == Category.MELEE) {
                meleeGui.addItem(melee.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        meleeGui.setItem(previousSlot, meleeGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!meleeGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                meleeGui.previous();
            }
        });

        if (meleeGui.canNext()) {
            meleeGui.setItem(nextSlot, meleeGui.nextArrow(), e -> {
                e.setCancelled(true);
                meleeGui.next();
            });
        }

        return meleeGui;
    }

    public static Gui ArmorSetGui() {
        Gui armorSetGui = new Gui(Component.text("Armor Sets"),3);

        int size = armorSetGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            armorSetGui.setItem(i, armorSetGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomArmor armorSet : ArmorRegistry.getAll()) {
            if (armorSet.category() == Category.ARMOR_SET) {
                armorSetGui.addItem(armorSet.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        armorSetGui.setItem(previousSlot, armorSetGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!armorSetGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                armorSetGui.previous();
            }
        });

        if (armorSetGui.canNext()) {
            armorSetGui.setItem(nextSlot, armorSetGui.nextArrow(), e -> {
                e.setCancelled(true);
                armorSetGui.next();
            });
        }

        return armorSetGui;
    }

    public static Gui ArmorGui() {
        Gui armorGui = new Gui(Component.text("Armor"),3);

        int size = armorGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            armorGui.setItem(i, armorGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomArmor armorPiece : ArmorRegistry.getAll()) {
            if (armorPiece.category() == Category.ARMOR) {
                armorGui.addItem(armorPiece.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        armorGui.setItem(previousSlot, armorGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!armorGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                armorGui.previous();
            }
        });

        if (armorGui.canNext()) {
            armorGui.setItem(nextSlot, armorGui.nextArrow(), e -> {
                e.setCancelled(true);
                armorGui.next();
            });
        }

        return armorGui;
    }

    public static Gui ThrowablesGui() {
        Gui throwablesGui = new Gui(Component.text("Throwables"),3);

        int size = throwablesGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            throwablesGui.setItem(i, throwablesGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomItem throwable : ItemRegistry.getAll()) {
            if (throwable.category() == Category.THROWABLES) {
                throwablesGui.addItem(throwable.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        throwablesGui.setItem(previousSlot, throwablesGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!throwablesGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                throwablesGui.previous();
            }
        });

        if (throwablesGui.canNext()) {
            throwablesGui.setItem(nextSlot, throwablesGui.nextArrow(), e -> {
                e.setCancelled(true);
                throwablesGui.next();
            });
        }

        return throwablesGui;
    }

    public static Gui RangedGui() {
        Gui rangedGui = new Gui(Component.text("Ranged"),3);

        int size = rangedGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            rangedGui.setItem(i, rangedGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomItem ranged : ItemRegistry.getAll()) {
            if (ranged.category() == Category.RANGED) {
                rangedGui.addItem(ranged.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        rangedGui.setItem(previousSlot, rangedGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!rangedGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                rangedGui.previous();
            }
        });

        if (rangedGui.canNext()) {
            rangedGui.setItem(nextSlot, rangedGui.nextArrow(), e -> {
                e.setCancelled(true);
                rangedGui.next();
            });
        }

        return rangedGui;
    }

    public static Gui MiscGui() {
        Gui miscGui = new Gui(Component.text("Miscellaneous"),3);

        int size = miscGui.getInventory().getSize();
        for (int i = size - 9; i < size; i++) {
            miscGui.setItem(i, miscGui.fillerGlass(), e -> e.setCancelled(true));
        }

        for (CustomItem misc : ItemRegistry.getAll()) {
            if (misc.category() == Category.MISC) {
                miscGui.addItem(misc.getItem());
            }
        }

        int previousSlot = size - 9;
        int nextSlot = size - 1;

        miscGui.setItem(previousSlot, miscGui.previousArrow(), e -> {
            e.setCancelled(true);

            if (!miscGui.canPrevious()) {
                MainGui().open((Player) e.getWhoClicked());
            } else {
                miscGui.previous();
            }
        });

        if (miscGui.canNext()) {
            miscGui.setItem(nextSlot, miscGui.nextArrow(), e -> {
                e.setCancelled(true);
                miscGui.next();
            });
        }

        return miscGui;
    }

}
