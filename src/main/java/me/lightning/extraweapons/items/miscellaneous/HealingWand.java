package me.lightning.extraweapons.items.miscellaneous;

import me.lightning.extraweapons.Category;
import me.lightning.extraweapons.Cooldown;
import me.lightning.extraweapons.ItemBuilder;
import me.lightning.extraweapons.items.CustomItem;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

public class HealingWand extends CustomItem {

    Cooldown cooldown = new Cooldown();

    double duration = config.getDouble("items.healing_wand.cooldown", 7);
    double healAmount = config.getDouble("items.healing_wand.heal", 10);
    String cooldownMsg = config.getString("messages.cooldown");

    @Override
    public String getID() {
        return "healing_wand";
    }

    @Override
    public Category category() {
        return Category.MISC;
    }

    @Override
    public ItemStack createItem() {
        return new ItemBuilder(Material.BLAZE_ROD)
                .itemName(Component.text("Healing Wand")
                        .color(TextColor.color(255, 193, 7))
                        .decoration(TextDecoration.BOLD,true))
                .flags(ItemFlag.HIDE_ATTRIBUTES)
                .maxStackSize(1)
                .lore(
                Component.text("§6§lABILITY: RIGHT CLICK"),
                Component.text("§7Restores §c%s ❤ §7on use.".formatted(healAmount /2).replace(".0","")),
                Component.text("§8Cooldown: %ss".formatted(duration).replace(".0","")))
                .build();
    }

    @Override
    public void rightClick(PlayerInteractEvent e) {
        e.setCancelled(true);
        Player player = e.getPlayer();
        if (player.getHealth() >= player.getMaxHealth()) return;

        if (cooldownMsg != null) {
            cooldownMsg = ChatColor.translateAlternateColorCodes('&',cooldownMsg);
        }
        if (!cooldown.isOver(player)) {
            player.sendMessage(cooldownMsg.replace("%time%",String.valueOf(cooldown.getRemaining(player))));
            return;
        }

        player.heal(healAmount);

        player.playSound(player, Sound.BLOCK_NOTE_BLOCK_CHIME, 1f, 1f);
        Particle.HEART.
                builder().
                count(5).
                offset(0.4,0.2,0.4).
                location(player.getLocation().add(0,0.5,0)).
                spawn();

        cooldown.start(player,duration);

    }

}
