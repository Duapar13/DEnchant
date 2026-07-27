package com.duapar.denchant.listeners;

import com.duapar.denchant.manager.EnchantManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Random;

public class FortuneEnchantListener implements Listener {

    private final EnchantManager enchantManager;
    private final Random random = new Random();

    public FortuneEnchantListener(EnchantManager enchantManager) {
        this.enchantManager = enchantManager;
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        int level = enchantManager.getLevel(tool, "fortune-rpg");
        if (level <= 0) {
            return;
        }
        List<ItemStack> drops = List.copyOf(event.getBlock().getDrops(tool));
        if (drops.isEmpty()) {
            return;
        }
        double chancePerLevel = enchantManager.getOrThrow("fortune-rpg").getParam("extra-drop-chance-per-level", 0.1);
        int extra = 0;
        for (int i = 0; i < level; i++) {
            if (random.nextDouble() < chancePerLevel) {
                extra++;
            }
        }
        for (int i = 0; i < extra; i++) {
            event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), drops.get(0).clone());
        }
    }
}
