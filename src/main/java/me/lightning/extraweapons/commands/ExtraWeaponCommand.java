package me.lightning.extraweapons.commands;

import me.lightning.extraweapons.*;
import me.lightning.extraweapons.armor.CustomArmor;
import me.lightning.extraweapons.gui.CraftingGui;
import me.lightning.extraweapons.gui.ItemsGui;
import me.lightning.extraweapons.items.CustomItem;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.StringUtil;
import org.codehaus.plexus.util.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class ExtraWeaponCommand implements CommandExecutor, TabCompleter {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {

        if (!(sender instanceof Player player)) return true;

        String helpMsg = """
                §8§m§l----------------§6§lExtraWeapons§8§m§l----------------
                §5
                §8§l» §6/extraweapons get <item> §7- §fGet a custom item
                §8§l» §6/extraweapons reload     §7- §fReload configuration
                §8§l» §6/extraweapons menu       §7- §fOpen the custom items menu
                §8§l» §6/extraweapons recipe edit <item> §7- §fEdit a recipe
                §8§l» §6/extraweapons recipe menu §7- §fOpen recipe menu
                §8§l» §6/extraweapons recipe enable/disable <item> §7- §fToggle recipe
                §8§m§l--------------------------------------------
                """;

        if (args.length == 0) {
            player.sendMessage(helpMsg);
            return true;
        }

        String subCommand = args[0];

        if (subCommand.equalsIgnoreCase("get")) {
            if (args.length < 2) {
                player.sendMessage("§8[§6ExtraWeapons§8] §cUsage: /extraweapons get <item>");
                return true;
            }

            String itemName = args[1];

            ItemStack item = Utils.getCustom(itemName);

            if (item != null) {
                player.getInventory().addItem(item);
                return true;
            }

            player.sendMessage("§8[§6ExtraWeapons§8] §cItem doesn't exist.");
            return true;
        }

        if (subCommand.equalsIgnoreCase("menu")) {
            ItemsGui.mainGui().open(player);
            return true;
        }

        if (subCommand.equalsIgnoreCase("reload")) {
            ExtraWeapons.getPlugin().reloadConfig();
            Utils.reloadCooldownMsg();
            ItemRegistry.load();
            ArmorRegistry.load();
            player.sendMessage("§8[§6ExtraWeapons§8] §aConfiguration reloaded!");

            return true;
        }

        if (subCommand.equalsIgnoreCase("recipe")) {
            if (args.length < 2) {
                player.sendMessage(helpMsg);
                return true;
            }

            String recipeSubCommand = args[1];

            if (recipeSubCommand.equalsIgnoreCase("enable") || recipeSubCommand.equalsIgnoreCase("disable")) {
                if (args.length < 3) {
                    player.sendMessage("§8[§6ExtraWeapons§8] §cUsage: /extraweapons recipe " + recipeSubCommand.toLowerCase() + " <item>");
                    return true;
                }
                String itemID = args[2].toLowerCase();

                if (CraftingManager.hasRecipe(itemID)) {
                    CraftingManager.setEnabled(itemID, recipeSubCommand.equalsIgnoreCase("enable"));
                    player.sendMessage("§8[§6ExtraWeapons§8] §a" + StringUtils.capitaliseAllWords(itemID.replace("_", " ")) + "'s recipe has been " + recipeSubCommand.toLowerCase() + "d.");
                    return true;
                }

                player.sendMessage("§8[§6ExtraWeapons§8] §cItem doesn't exist or doesn't have a recipe yet.");
                return true;
            }

            if (recipeSubCommand.equalsIgnoreCase("edit")) {
                if (args.length < 3) {
                    player.sendMessage("§8[§6ExtraWeapons§8] §cUsage: /extraweapons recipe edit <item>");
                    return true;
                }

                String itemID = args[2].toLowerCase();
                ItemStack item = Utils.getCustom(itemID);

                if (item != null) {
                    CraftingGui.recipeGui(item, CraftingGui.mainGui()).open(player);
                    return true;
                }

                player.sendMessage("§8[§6ExtraWeapons§8] §cItem doesn't exist.");
                return true;
            }

            if (recipeSubCommand.equalsIgnoreCase("menu")) {
                CraftingGui.mainGui().open(player);
                return true;
            }
        }

        player.sendMessage(helpMsg);

        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String s, @NotNull String[] args) {
        final List<String> SUBCOMMANDS = List.of("get", "reload", "menu", "recipe");
        final List<String> matchingArgs = new ArrayList<>();

        if (args.length == 1) {
            return StringUtil.copyPartialMatches(args[0],SUBCOMMANDS, matchingArgs);
        }

        List<String> allItems = Stream.concat(
                ItemRegistry.getAll().stream().map(CustomItem::getID),
                ArmorRegistry.getAll().stream().map(CustomArmor::getID)
        ).toList();

        final List<String> validArgs = new ArrayList<>();

        if (args[0].equalsIgnoreCase("get")) {
            return StringUtil.copyPartialMatches(args[1], allItems, validArgs);
        }

        if (args[0].equalsIgnoreCase("recipe")) {
            final List<String> RECIPE_SUBCOMMANDS = List.of("enable", "disable", "edit", "menu");

            if (args.length == 2) {
                return StringUtil.copyPartialMatches(args[1], RECIPE_SUBCOMMANDS, validArgs);
            }

            if (args.length == 3 && (args[1].equalsIgnoreCase("enable") ||
                            args[1].equalsIgnoreCase("disable") ||
                            args[1].equalsIgnoreCase("edit"))) {

                return StringUtil.copyPartialMatches(args[2], allItems, validArgs);
            }
        }

        return List.of();
    }
}
