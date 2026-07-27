package com.duapar.denchant;

import com.duapar.denchant.commands.EnchantCommand;
import com.duapar.denchant.integration.DAPIHook;
import com.duapar.denchant.listeners.CombatEnchantListener;
import com.duapar.denchant.listeners.FortuneEnchantListener;
import com.duapar.denchant.manager.EnchantManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public class DEnchant extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        EnchantManager enchantManager = new EnchantManager(this);
        enchantManager.loadCatalog(getConfig());

        EnchantCommand enchantCommand = new EnchantCommand(enchantManager);
        PluginCommand enchant = getCommand("enchant");
        if (enchant != null) {
            enchant.setExecutor(enchantCommand);
            enchant.setTabCompleter(enchantCommand);
        }

        getServer().getPluginManager().registerEvents(new CombatEnchantListener(enchantManager), this);
        getServer().getPluginManager().registerEvents(new FortuneEnchantListener(enchantManager), this);

        if (getServer().getPluginManager().isPluginEnabled("DAPI")) {
            DAPIHook.registerPlugin(this);
        }

        getLogger().info("DEnchant activé (" + enchantManager.listIds().size() + " enchantement(s)).");
    }
}
