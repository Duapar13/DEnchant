package com.duapar.denchant.listeners;

import com.duapar.denchant.manager.EnchantManager;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/**
 * Applique les effets des enchantements de combat portés par l'arme en main :
 * vampirisme (soin au pourcentage des dégâts infligés), combustion (feu),
 * gel (lenteur). Chaque effet est indépendant, un même coup peut en
 * déclencher plusieurs à la fois si l'arme cumule plusieurs enchantements.
 */
public class CombatEnchantListener implements Listener {

    private final EnchantManager enchantManager;

    public CombatEnchantListener(EnchantManager enchantManager) {
        this.enchantManager = enchantManager;
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player) || !(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        Player attacker = (Player) event.getDamager();
        LivingEntity victim = (LivingEntity) event.getEntity();
        ItemStack weapon = attacker.getInventory().getItemInMainHand();

        applyVampirism(attacker, weapon, event.getFinalDamage());
        applyCombustion(victim, weapon);
        applyGel(victim, weapon);
    }

    private void applyVampirism(Player attacker, ItemStack weapon, double damage) {
        int level = enchantManager.getLevel(weapon, "vampirisme");
        if (level <= 0) {
            return;
        }
        double percent = enchantManager.getOrThrow("vampirisme").getParam("heal-percent-per-level", 10) * level / 100.0;
        double maxHealth = attacker.getAttribute(Attribute.MAX_HEALTH) != null
                ? attacker.getAttribute(Attribute.MAX_HEALTH).getValue() : 20.0;
        double heal = Math.min(maxHealth - attacker.getHealth(), damage * percent);
        if (heal > 0) {
            attacker.setHealth(attacker.getHealth() + heal);
        }
    }

    private void applyCombustion(LivingEntity victim, ItemStack weapon) {
        int level = enchantManager.getLevel(weapon, "combustion");
        if (level <= 0) {
            return;
        }
        int ticksPerLevel = (int) enchantManager.getOrThrow("combustion").getParam("fire-ticks-per-level", 60);
        victim.setFireTicks(Math.max(victim.getFireTicks(), ticksPerLevel * level));
    }

    private void applyGel(LivingEntity victim, ItemStack weapon) {
        int level = enchantManager.getLevel(weapon, "gel");
        if (level <= 0) {
            return;
        }
        int durationTicks = (int) enchantManager.getOrThrow("gel").getParam("slow-duration-ticks", 60);
        int amplifierPerLevel = (int) enchantManager.getOrThrow("gel").getParam("slow-amplifier-per-level", 1);
        victim.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, durationTicks, amplifierPerLevel * level - 1));
    }
}
