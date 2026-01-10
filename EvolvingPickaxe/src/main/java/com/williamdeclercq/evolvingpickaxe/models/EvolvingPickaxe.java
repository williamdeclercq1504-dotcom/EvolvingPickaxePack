package com.williamdeclercq.evolvingpickaxe.models;

import java.util.*;

public class EvolvingPickaxe {
    
    private final UUID uniqueId;
    private int level;
    private int experience;
    private final Set<PickaxeAbility> unlockedAbilities;
    private PickaxeAbility activeAbility;
    private final Map<String, Integer> stats; // blocks mined, durability used, etc.
    
    public EvolvingPickaxe(UUID uniqueId) {
        this.uniqueId = uniqueId;
        this.level = 1;
        this.experience = 0;
        this.unlockedAbilities = new HashSet<>();
        this.activeAbility = null;
        this.stats = new HashMap<>();
        this.stats.put("blocks_mined", 0);
        this.stats.put("durability_saved", 0);
    }
    
    public UUID getUniqueId() {
        return uniqueId;
    }
    
    public int getLevel() {
        return level;
    }
    
    public void setLevel(int level) {
        this.level = level;
    }
    
    public int getExperience() {
        return experience;
    }
    
    public void addExperience(int amount) {
        this.experience += amount;
        checkLevelUp();
    }
    
    public int getExperienceForNextLevel() {
        return level * 100 + (level * level * 50);
    }
    
    private void checkLevelUp() {
        while (experience >= getExperienceForNextLevel()) {
            experience -= getExperienceForNextLevel();
            level++;
        }
    }
    
    public Set<PickaxeAbility> getUnlockedAbilities() {
        return new HashSet<>(unlockedAbilities);
    }
    
    public void unlockAbility(PickaxeAbility ability) {
        unlockedAbilities.add(ability);
    }
    
    public boolean hasAbility(PickaxeAbility ability) {
        return unlockedAbilities.contains(ability);
    }
    
    public PickaxeAbility getActiveAbility() {
        return activeAbility;
    }
    
    public void setActiveAbility(PickaxeAbility ability) {
        if (hasAbility(ability)) {
            this.activeAbility = ability;
        }
    }
    
    public void incrementStat(String stat, int amount) {
        stats.put(stat, stats.getOrDefault(stat, 0) + amount);
    }
    
    public int getStat(String stat) {
        return stats.getOrDefault(stat, 0);
    }
    
    public Map<String, Integer> getStats() {
        return new HashMap<>(stats);
    }
    
    public int getCustomModelData() {
        // Returns custom model data based on level tiers
        if (level >= 50) return 5; // Legendary
        if (level >= 30) return 4; // Epic
        if (level >= 20) return 3; // Rare
        if (level >= 10) return 2; // Uncommon
        return 1; // Common
    }
}
