package com.duapar.denchant.manager;

import com.duapar.denchant.model.AppliesTo;
import com.duapar.denchant.model.CustomEnchant;
import com.duapar.denchant.util.MaterialCategory;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Catalogue en config.yml (comme DClass/DRank) : rien à persister côté
 * plugin, les niveaux appliqués vivent directement dans le
 * PersistentDataContainer des objets concernés (parchemin ou objet
 * enchanté), qui voyagent déjà avec le monde/joueur via la sauvegarde
 * standard de Bukkit.
 */
public class EnchantManager {

    private static final String[] ROMAN = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

    private final JavaPlugin plugin;
    private final Map<String, CustomEnchant> catalog = new HashMap<>();
    private final NamespacedKey scrollIdKey;
    private final NamespacedKey scrollLevelKey;

    public EnchantManager(JavaPlugin plugin) {
        this.plugin = plugin;
        this.scrollIdKey = new NamespacedKey(plugin, "scroll_id");
        this.scrollLevelKey = new NamespacedKey(plugin, "scroll_level");
    }

    public void loadCatalog(FileConfiguration cfg) {
        catalog.clear();
        ConfigurationSection section = cfg.getConfigurationSection("enchants");
        if (section == null) {
            return;
        }
        for (String id : section.getKeys(false)) {
            ConfigurationSection entry = section.getConfigurationSection(id);
            if (entry == null) {
                continue;
            }
            String displayName = ChatColor.translateAlternateColorCodes('&', entry.getString("display-name", id));
            int maxLevel = Math.max(1, entry.getInt("max-level", 1));
            AppliesTo appliesTo;
            try {
                appliesTo = AppliesTo.valueOf(entry.getString("applies-to", "ANY").toUpperCase());
            } catch (IllegalArgumentException e) {
                appliesTo = AppliesTo.ANY;
            }
            Map<String, Double> params = new HashMap<>();
            ConfigurationSection paramsSection = entry.getConfigurationSection("params");
            if (paramsSection != null) {
                for (String key : paramsSection.getKeys(false)) {
                    params.put(key, paramsSection.getDouble(key));
                }
            }
            catalog.put(id.toLowerCase(), new CustomEnchant(id, displayName, maxLevel, appliesTo, params));
        }
    }

    public CustomEnchant getOrThrow(String id) {
        CustomEnchant enchant = catalog.get(id.toLowerCase());
        if (enchant == null) {
            throw new EnchantException("Enchantement inconnu: " + id + ".");
        }
        return enchant;
    }

    public List<String> listIds() {
        return new ArrayList<>(new TreeSet<>(catalog.keySet()));
    }

    public Iterable<CustomEnchant> allEnchants() {
        return catalog.values();
    }

    private NamespacedKey levelKey(String enchantId) {
        return new NamespacedKey(plugin, "level_" + enchantId.toLowerCase());
    }

    public int getLevel(ItemStack item, String enchantId) {
        if (item == null || !item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().getOrDefault(levelKey(enchantId), PersistentDataType.INTEGER, 0);
    }

    // ---- Parchemins ----

    public ItemStack createScroll(CustomEnchant enchant, int level) {
        ItemStack scroll = new ItemStack(Material.PAPER);
        ItemMeta meta = scroll.getItemMeta();
        meta.setDisplayName(ChatColor.LIGHT_PURPLE + "Parchemin: " + enchant.getDisplayName() + " " + roman(level));
        meta.setLore(List.of(ChatColor.GRAY + "Utilise /enchant apply " + enchant.getId()
                + ChatColor.GRAY + " en tenant l'objet cible en main."));
        meta.getPersistentDataContainer().set(scrollIdKey, PersistentDataType.STRING, enchant.getId());
        meta.getPersistentDataContainer().set(scrollLevelKey, PersistentDataType.INTEGER, level);
        scroll.setItemMeta(meta);
        return scroll;
    }

    public boolean isScroll(ItemStack item, String enchantId) {
        if (item == null || item.getType() != Material.PAPER || !item.hasItemMeta()) {
            return false;
        }
        String id = item.getItemMeta().getPersistentDataContainer().get(scrollIdKey, PersistentDataType.STRING);
        return enchantId.equalsIgnoreCase(id);
    }

    public int getScrollLevel(ItemStack item) {
        return item.getItemMeta().getPersistentDataContainer().getOrDefault(scrollLevelKey, PersistentDataType.INTEGER, 1);
    }

    /** @return le niveau final appliqué. */
    public int applyScroll(Player player, String enchantId) {
        CustomEnchant enchant = getOrThrow(enchantId);
        ItemStack target = player.getInventory().getItemInMainHand();
        if (target == null || target.getType().isAir()) {
            throw new EnchantException("Tiens l'objet cible en main.");
        }
        if (!MaterialCategory.matches(target.getType(), enchant.getAppliesTo())) {
            throw new EnchantException(enchant.getDisplayName() + " ne peut pas s'appliquer à cet objet.");
        }
        int currentLevel = getLevel(target, enchantId);
        if (currentLevel >= enchant.getMaxLevel()) {
            throw new EnchantException("Cet objet a déjà le niveau maximum de " + enchant.getDisplayName() + ".");
        }

        int scrollSlot = findScrollSlot(player, enchantId);
        if (scrollSlot < 0) {
            throw new EnchantException("Tu n'as aucun parchemin de " + enchant.getDisplayName() + " dans ton inventaire.");
        }
        ItemStack scroll = player.getInventory().getItem(scrollSlot);
        int newLevel = currentLevel + getScrollLevel(scroll);
        newLevel = Math.min(newLevel, enchant.getMaxLevel());

        consumeOne(player, scrollSlot);
        setLevel(target, enchantId, newLevel);
        refreshLore(target);
        return newLevel;
    }

    private int findScrollSlot(Player player, String enchantId) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int i = 0; i < contents.length; i++) {
            if (isScroll(contents[i], enchantId)) {
                return i;
            }
        }
        return -1;
    }

    private void consumeOne(Player player, int slot) {
        ItemStack item = player.getInventory().getItem(slot);
        if (item.getAmount() <= 1) {
            player.getInventory().setItem(slot, null);
        } else {
            item.setAmount(item.getAmount() - 1);
        }
    }

    private void setLevel(ItemStack item, String enchantId, int level) {
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(levelKey(enchantId), PersistentDataType.INTEGER, level);
        item.setItemMeta(meta);
    }

    /** Reconstruit les lignes de lore correspondant aux enchantements DEnchant (identifiées par leur préfixe de nom). */
    private void refreshLore(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        List<String> oldLore = meta.hasLore() ? meta.getLore() : new ArrayList<>();
        List<String> keptLore = new ArrayList<>();
        for (String line : oldLore) {
            boolean isEnchantLine = false;
            for (CustomEnchant enchant : catalog.values()) {
                if (line.contains(ChatColor.stripColor(enchant.getDisplayName()))) {
                    isEnchantLine = true;
                    break;
                }
            }
            if (!isEnchantLine) {
                keptLore.add(line);
            }
        }
        List<String> newLore = new ArrayList<>();
        for (CustomEnchant enchant : catalog.values()) {
            int level = getLevel(item, enchant.getId());
            if (level > 0) {
                newLore.add(ChatColor.DARK_PURPLE + "" + enchant.getDisplayName() + " " + roman(level));
            }
        }
        newLore.addAll(keptLore);
        meta.setLore(newLore);
        item.setItemMeta(meta);
    }

    private String roman(int level) {
        return level >= 0 && level < ROMAN.length ? ROMAN[level] : String.valueOf(level);
    }
}
