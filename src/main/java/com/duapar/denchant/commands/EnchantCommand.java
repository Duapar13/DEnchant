package com.duapar.denchant.commands;

import com.duapar.denchant.manager.EnchantException;
import com.duapar.denchant.manager.EnchantManager;
import com.duapar.denchant.model.CustomEnchant;
import com.duapar.denchant.util.Msg;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class EnchantCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("apply", "list", "give", "help");

    private final EnchantManager enchantManager;

    public EnchantCommand(EnchantManager enchantManager) {
        this.enchantManager = enchantManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        try {
            if (args.length == 0) {
                sendHelp(sender);
                return true;
            }
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "apply":
                    handleApply(sender, args);
                    break;
                case "list":
                    handleList(sender);
                    break;
                case "give":
                    handleGive(sender, args);
                    break;
                default:
                    sendHelp(sender);
                    break;
            }
        } catch (EnchantException e) {
            Msg.error(sender, e.getMessage());
        }
        return true;
    }

    private void handleApply(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            throw new EnchantException("Seul un joueur peut utiliser cette commande.");
        }
        if (args.length < 2) {
            throw new EnchantException("Utilisation: /enchant apply <enchantement>");
        }
        Player player = (Player) sender;
        int newLevel = enchantManager.applyScroll(player, args[1]);
        CustomEnchant enchant = enchantManager.getOrThrow(args[1]);
        Msg.success(player, "Ton objet porte maintenant " + enchant.getDisplayName() + ChatColor.GREEN + " niveau " + newLevel + ".");
    }

    private void handleList(CommandSender sender) {
        List<String> ids = enchantManager.listIds();
        if (ids.isEmpty()) {
            Msg.send(sender, "Aucun enchantement configuré pour le moment.");
            return;
        }
        sender.sendMessage(ChatColor.DARK_GRAY + "==== " + ChatColor.DARK_PURPLE + "Enchantements DEnchant" + ChatColor.DARK_GRAY + " ====");
        for (String id : ids) {
            CustomEnchant enchant = enchantManager.getOrThrow(id);
            sender.sendMessage(ChatColor.WHITE + id + ChatColor.GRAY + " - " + enchant.getDisplayName()
                    + ChatColor.GRAY + " (max " + enchant.getMaxLevel() + ", " + enchant.getAppliesTo() + ")");
        }
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (!sender.hasPermission("denchant.admin")) {
            throw new EnchantException("Tu n'as pas la permission de donner des parchemins.");
        }
        if (args.length < 3) {
            throw new EnchantException("Utilisation: /enchant give <joueur> <enchantement> [niveau]");
        }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) {
            throw new EnchantException("Joueur introuvable ou hors-ligne: " + args[1]);
        }
        CustomEnchant enchant = enchantManager.getOrThrow(args[2]);
        int level = args.length > 3 ? parseInt(args[3]) : 1;
        ItemStack scroll = enchantManager.createScroll(enchant, level);
        Map<Integer, ItemStack> leftover = target.getInventory().addItem(scroll);
        leftover.values().forEach(extra -> target.getWorld().dropItem(target.getLocation(), extra));
        Msg.success(sender, "Parchemin de " + enchant.getDisplayName() + " niveau " + level + " donné à " + target.getName() + ".");
    }

    private int parseInt(String s) {
        try {
            return Math.max(1, Integer.parseInt(s));
        } catch (NumberFormatException e) {
            throw new EnchantException("Nombre invalide: " + s);
        }
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(ChatColor.DARK_GRAY + "==== " + ChatColor.DARK_PURPLE + "DEnchant" + ChatColor.DARK_GRAY + " ====");
        sender.sendMessage(ChatColor.GOLD + "/enchant apply <enchantement>" + ChatColor.GRAY + " - Applique un parchemin à l'objet en main.");
        sender.sendMessage(ChatColor.GOLD + "/enchant list" + ChatColor.GRAY + " - Liste les enchantements disponibles.");
        sender.sendMessage(ChatColor.GOLD + "/enchant give <joueur> <enchantement> [niveau]" + ChatColor.GRAY + " - Donne un parchemin (admin).");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            String partial = args[0].toLowerCase(Locale.ROOT);
            return SUBCOMMANDS.stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        if (args.length == 2 && "apply".equalsIgnoreCase(args[0])) {
            String partial = args[1].toLowerCase(Locale.ROOT);
            return enchantManager.listIds().stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        if (args.length == 3 && "give".equalsIgnoreCase(args[0])) {
            String partial = args[2].toLowerCase(Locale.ROOT);
            return enchantManager.listIds().stream().filter(s -> s.startsWith(partial)).collect(Collectors.toList());
        }
        return new ArrayList<>();
    }
}
