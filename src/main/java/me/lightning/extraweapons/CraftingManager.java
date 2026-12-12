package me.lightning.extraweapons;

import dev.piotrulla.craftinglib.bukkit.BukkitCraftingLib;
import dev.piotrulla.craftinglib.bukkit.BukkitRecipes;
import dev.piotrulla.craftinglib.bukkit.CraftingLibSettings;
import dev.piotrulla.craftinglib.bukkit.builder.BukkitShapedRecipeBuilder;
import dev.piotrulla.craftinglib.bukkit.builder.BukkitShapelessRecipeBuilder;
import dev.piotrulla.craftinglib.item.MatchMode;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CraftingManager {

    private static final FileConfiguration recipes = YamlConfiguration.loadConfiguration(new File(ExtraWeapons.getPlugin().getDataFolder(), "recipes.yml"));

    private static final BukkitCraftingLib craftingLib = BukkitCraftingLib.create(ExtraWeapons.getPlugin(), CraftingLibSettings.builder().metrics(false).build());

    public static void addRecipe(List<ItemStack> recipe, List<Integer> amounts, ItemStack result, boolean shaped, boolean enabled) {
        String id = Utils.getItemID(result);

        if (!enabled) {
            craftingLib.getRecipeManager().unregisterRecipe(id);
            return;
        }

        List<ItemStack> ingredients = new ArrayList<>();

        for (int i = 0; i < recipe.size(); i++) {
            ItemStack item = recipe.get(i);

            if (item == null || item.getType().isAir()) {
                ingredients.add(null);
                continue;
            }

            String customID = Utils.getItemID(item);

            if (customID != null) {
                ItemStack customItem = Utils.getCustom(customID).clone();

                customItem.setAmount(amounts.get(i));
                ingredients.add(customItem);
                continue;

            }

            ingredients.add(ItemStack.of(item.getType(), amounts.get(i)));
        }

        if (shaped) {
            String charPattern = "ABCDEFGHI";
            char[] symbols = charPattern.toCharArray();

            for (int i = 0; i < 9; i++) {
                charPattern = charPattern.replace(symbols[i] ,ingredients.get(i) == null ? ' ' : symbols[i]);
            }

            String[] pattern = {
                    charPattern.substring(0, 3), charPattern.substring(3, 6), charPattern.substring(6, 9)
            };

            BukkitShapedRecipeBuilder shapedRecipe = BukkitRecipes.shaped(id)
                    .withPattern(pattern)
                    .withResult(result)
                    .withMatchMode(MatchMode.PERSISTENT_DATA);

            for (int i = 0; i < 9; i++) {
                ItemStack item = ingredients.get(i);

                if (item == null) continue;

                shapedRecipe.withIngredient(symbols[i], item);
            }

            craftingLib.getRecipeManager().registerRecipe(shapedRecipe.build());
        }
        else {
            BukkitShapelessRecipeBuilder shapelessRecipe = BukkitRecipes.shapeless(id)
                    .withResult(result)
                    .withMatchMode(MatchMode.PERSISTENT_DATA);

            for (ItemStack item : ingredients) {
                if (item == null) continue;
                shapelessRecipe.withIngredient(item);
            }

            craftingLib.getRecipeManager().registerRecipe(shapelessRecipe.build());
        }
    }

    public static void saveRecipe(List<ItemStack> recipe, List<Integer> amounts, ItemStack result, boolean shaped, boolean enabled) {
        String id = Utils.getItemID(result);
        if (id == null) return;

        recipes.set(id, null);
        recipes.set(id + ".enabled", enabled);
        recipes.set(id + ".shaped", shaped);

        for (int i = 0; i < 9; i++) {
            ItemStack item = recipe.get(i);

            if (item == null || item.getType().isAir()) continue;

            String customID = Utils.getItemID(item);

            if (Utils.getCustom(customID) != null) {
                recipes.set(id + ".ingredients." + i + ".custom", customID);
            } else {
                recipes.set(id + ".ingredients." + i + ".material", item.getType().name());
            }
            recipes.set(id + ".ingredients." + i + ".amount", amounts.get(i));

        }

        try {
            recipes.save(new File(ExtraWeapons.getPlugin().getDataFolder(), "recipes.yml"));
        } catch (IOException e) {
            ExtraWeapons.getPlugin().getLogger().warning("Unable to save recipes");
        }
    }

    public static void loadRecipes() {
        YamlConfiguration defaults = YamlConfiguration.loadConfiguration(new InputStreamReader(ExtraWeapons.getPlugin().getResource("recipes.yml"), StandardCharsets.UTF_8));

        boolean changed = false;

        for (String id : defaults.getKeys(false)) {
            if (recipes.contains(id)) continue;

            for (String path : defaults.getKeys(true)) {
                if (!path.startsWith(id + ".")) continue;
                if (defaults.isConfigurationSection(path)) continue;

                recipes.set(path, defaults.get(path));
            }

            changed = true;
        }

        if (changed) {
            try {
                recipes.save(new File(ExtraWeapons.getPlugin().getDataFolder(), "recipes.yml"));
            } catch (IOException e) {
                ExtraWeapons.getPlugin().getLogger().warning("Unable to save recipes");
            }
        }

        for (String id : recipes.getKeys(false)) {
            List<ItemStack> recipe = getIngredients(id, false);

            ItemStack result = Utils.getCustom(id);
            if (result == null) continue;

            addRecipe(recipe, getIngredientsAmounts(id), result, isShaped(id), isEnabled(id));
        }
    }

    public static boolean hasRecipe(String id) {
        return recipes.contains(id);
    }

    public static List<ItemStack> getIngredients(String id, boolean amounts) {
        List<ItemStack> recipe = new ArrayList<>();
        List<Integer> ingredientAmounts = amounts ? getIngredientsAmounts(id) : null;

        for (int i = 0; i < 9; i++) {

            ItemStack item = null;

            String customID = recipes.getString(id + ".ingredients." + i + ".custom");

            if (customID != null) {
                ItemStack custom = Utils.getCustom(customID);
                if (custom != null) {
                    item = custom.clone();
                }
            } else {
                String materialName = recipes.getString(id + ".ingredients." + i + ".material");

                if (materialName != null) {
                    Material material = Material.matchMaterial(materialName);

                    if (material != null) {
                        item = ItemStack.of(material);
                    }
                }
            }

            if (amounts) {
                if (item != null) {
                    item.setAmount(ingredientAmounts.get(i));
                }
                recipe.add(item);
            } else {
                recipe.add(item);
            }
        }

        return recipe;
    }

    public static List<Integer> getIngredientsAmounts(String id) {
        List<Integer> amounts = new ArrayList<>();

        for (int i = 0; i < 9; i++) {
            String path = id + ".ingredients." + i + ".amount";
            amounts.add(recipes.isInt(path) ? recipes.getInt(path) : null);
        }

        return amounts;
    }

    public static boolean isShaped(String id) {
        return recipes.getBoolean(id + ".shaped", true);
    }

    public static boolean isEnabled(String id) {
        return recipes.getBoolean(id + ".enabled", true);
    }

    public static void setEnabled(String id, boolean enabled) {
        if (!hasRecipe(id)) return;

        ItemStack result = Utils.getCustom(id);

        if (result == null) return;

        List<ItemStack> recipe = getIngredients(id, false);

        recipes.set(id + ".enabled", enabled);
        addRecipe(recipe, getIngredientsAmounts(id), result, isShaped(id), enabled);

        try {
            recipes.save(new File(ExtraWeapons.getPlugin().getDataFolder(), "recipes.yml"));
        } catch (IOException e) {
            ExtraWeapons.getPlugin().getLogger().warning("Unable to save recipes");
        }
    }

    public static void setAllEnabled(boolean enabled) {
        for (String id : recipes.getKeys(false)) {
            recipes.set(id + ".enabled", enabled);

            ItemStack result = Utils.getCustom(id);
            if (result == null) continue;

            addRecipe(
                    getIngredients(id, false),
                    getIngredientsAmounts(id),
                    result,
                    isShaped(id),
                    enabled
            );
        }

        try {
            recipes.save(new File(ExtraWeapons.getPlugin().getDataFolder(), "recipes.yml"));
        } catch (IOException e) {
            ExtraWeapons.getPlugin().getLogger().warning("Unable to save recipes");
        }
    }

    public static void unregisterRecipes() {
        craftingLib.getRecipeManager().unregisterAll();
    }

}