package com.duapar.denchant.util;

import com.duapar.denchant.model.AppliesTo;
import org.bukkit.Material;

public final class MaterialCategory {

    private MaterialCategory() {
    }

    public static boolean matches(Material material, AppliesTo appliesTo) {
        if (appliesTo == AppliesTo.ANY) {
            return true;
        }
        String name = material.name();
        switch (appliesTo) {
            case WEAPON:
                return name.endsWith("_SWORD") || name.endsWith("_AXE") || name.equals("TRIDENT") || name.equals("BOW") || name.equals("CROSSBOW");
            case TOOL:
                return name.endsWith("_PICKAXE") || name.endsWith("_SHOVEL") || name.endsWith("_HOE") || name.endsWith("_AXE");
            case ARMOR:
                return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
            default:
                return false;
        }
    }
}
