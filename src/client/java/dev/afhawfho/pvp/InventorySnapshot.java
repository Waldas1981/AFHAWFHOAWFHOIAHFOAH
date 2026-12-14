package dev.afhawfho.pvp;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** A lightweight, client-visible inventory summary; it never reads server-hidden data. */
public record InventorySnapshot(Map<String, Integer> itemCounts, boolean sword, boolean axe,
                                boolean shield, boolean bow, boolean crossbow,
                                boolean healing, boolean cobweb, boolean blocks,
                                boolean mace, boolean pearls, String summary) {
    public static InventorySnapshot scan(Player player) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Inventory inventory = player.getInventory();
        inventory.getNonEquipmentItems().forEach(stack -> add(counts, stack));
        add(counts, player.getItemBySlot(EquipmentSlot.HEAD));
        add(counts, player.getItemBySlot(EquipmentSlot.CHEST));
        add(counts, player.getItemBySlot(EquipmentSlot.LEGS));
        add(counts, player.getItemBySlot(EquipmentSlot.FEET));
        add(counts, player.getItemBySlot(EquipmentSlot.OFFHAND));

        boolean sword = has(counts, "sword");
        boolean axe = has(counts, "axe");
        boolean shield = has(counts, "shield");
        boolean bow = has(counts, "bow") && !has(counts, "crossbow");
        boolean crossbow = has(counts, "crossbow");
        boolean healing = has(counts, "apple") || has(counts, "potion") || has(counts, "stew")
                || has(counts, "golden_carrot") || has(counts, "honey_bottle");
        boolean cobweb = has(counts, "cobweb");
        boolean blocks = has(counts, "block") || has(counts, "planks") || has(counts, "obsidian")
                || has(counts, "cobblestone") || has(counts, "dirt") || has(counts, "stone");
        boolean mace = has(counts, "mace");
        boolean pearls = has(counts, "ender_pearl");

        StringBuilder summary = new StringBuilder();
        if (counts.isEmpty()) summary.append("No items detected");
        else counts.entrySet().stream().limit(5).forEach(entry -> {
            if (!summary.isEmpty()) summary.append(" · ");
            summary.append(entry.getKey()).append(" ×").append(entry.getValue());
        });
        if (counts.size() > 5) summary.append(" · +").append(counts.size() - 5).append(" types");
        return new InventorySnapshot(Map.copyOf(counts), sword, axe, shield, bow, crossbow,
                healing, cobweb, blocks, mace, pearls, summary.toString());
    }

    private static void add(Map<String, Integer> counts, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        String label = stack.getHoverName().getString();
        if (label == null || label.isBlank()) label = "item";
        label = label.toLowerCase(Locale.ROOT).replaceAll("§.", "").trim();
        counts.merge(label, stack.getCount(), Integer::sum);
    }

    private static boolean has(Map<String, Integer> counts, String token) {
        return counts.keySet().stream().anyMatch(name -> name.contains(token));
    }
}
