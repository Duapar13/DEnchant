package com.duapar.denchant.integration;

import com.duapar.dapi.DAPI;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * DEnchant ne fournit aucun service DAPI et n'en consomme aucun (les
 * parchemins peuvent être vendus via le catalogue admin de DShop sans
 * aucun code de liaison, DShop sait déjà vendre n'importe quel objet) -
 * il se contente de s'enregistrer pour apparaître dans /dapi list.
 */
public final class DAPIHook {

    private DAPIHook() {
    }

    public static void registerPlugin(JavaPlugin plugin) {
        DAPI.registerPlugin(plugin);
    }
}
