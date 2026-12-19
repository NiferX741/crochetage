package com.niferx.crochetage;

import org.jetbrains.annotations.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

public enum LockDifficulty {
    EASY(2, 0.26f, 40, 4, 3, 2, 0xFF8FBF7A, "crochetage.difficulty.easy"),
    MEDIUM(3, 0.18f, 32, 3, 3, 3, 0xFFC8A56A, "crochetage.difficulty.medium"),
    HARD(3, 0.14f, 26, 2, 2, 4, 0xFFD4894A, "crochetage.difficulty.hard"),
    EXPERT(4, 0.12f, 22, 2, 2, 6, 0xFFD45A4A, "crochetage.difficulty.expert"),
    MASTER(5, 0.10f, 20, 2, 2, 8, 0xFFC46BD4, "crochetage.difficulty.master");

    private final int pins;
    private final float zone;
    private final int period;
    private final int grace;
    private final int maxMisses;
    private final int missDamage;
    private final int color;
    private final String translation;

    LockDifficulty(int pins, float zone, int period, int grace, int maxMisses, int missDamage, int color, String translation) {
        this.pins = pins;
        this.zone = zone;
        this.period = period;
        this.grace = grace;
        this.maxMisses = maxMisses;
        this.missDamage = missDamage;
        this.color = color;
        this.translation = translation;
    }

    public int pins() {
        return this.pins;
    }

    public float zone() {
        return this.zone;
    }

    public int period() {
        return this.period;
    }

    public int grace() {
        return this.grace;
    }

    public int maxMisses() {
        return this.maxMisses;
    }

    public int missDamage() {
        return this.missDamage;
    }

    public int color() {
        return this.color;
    }

    public String translation() {
        return this.translation;
    }

    public static LockDifficulty of(@Nullable ResourceKey<LootTable> table) {
        if (table == null) {
            return MEDIUM;
        }
        String path = table.identifier().getPath();
        if (master(path)) {
            return MASTER;
        }
        if (expert(path)) {
            return EXPERT;
        }
        if (hard(path)) {
            return HARD;
        }
        if (easy(path)) {
            return EASY;
        }
        return MEDIUM;
    }

    public static boolean isStarterChest(@Nullable ResourceKey<LootTable> table) {
        if (table == null) {
            return false;
        }
        String path = table.identifier().getPath();
        return path.contains("spawn_bonus") || path.contains("bonus_chest");
    }

    private static boolean master(String path) {
        return contains(path,
            "ancient_city",
            "end_city",
            "bastion_treasure",
            "trial_chambers/reward_unique",
            "trial_chambers/reward_ominous_unique",
            "trial_chambers/reward_ominous_rare");
    }

    private static boolean expert(String path) {
        if (contains(path, "reward_common", "reward_ominous_common")) {
            return false;
        }
        return contains(path,
            "woodland_mansion",
            "stronghold_library",
            "bastion_",
            "trial_chambers/reward");
    }

    private static boolean hard(String path) {
        return contains(path,
            "desert_pyramid",
            "jungle_temple",
            "pillager_outpost",
            "nether_bridge",
            "buried_treasure",
            "shipwreck_treasure",
            "stronghold_",
            "abandoned_camp_secret",
            "trial_chambers/reward_common",
            "trial_chambers/reward_ominous_common");
    }

    private static boolean easy(String path) {
        return contains(path,
            "village/",
            "igloo",
            "ruined_portal",
            "shipwreck_map",
            "shipwreck_supply",
            "underwater_ruin_small",
            "abandoned_camp_common");
    }

    private static boolean contains(String path, String... needles) {
        for (String needle : needles) {
            if (path.contains(needle)) {
                return true;
            }
        }
        return false;
    }
}
