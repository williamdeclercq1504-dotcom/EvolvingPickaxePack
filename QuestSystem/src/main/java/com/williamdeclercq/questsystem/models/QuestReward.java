package com.williamdeclercq.questsystem.models;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import java.util.*;

public class QuestReward {
    
    private final int experience;
    private final int money;
    private final List<ItemStack> items;
    
    public QuestReward(int experience, int money, List<ItemStack> items) {
        this.experience = experience;
        this.money = money;
        this.items = items != null ? items : new ArrayList<>();
    }
    
    public int getExperience() {
        return experience;
    }
    
    public int getMoney() {
        return money;
    }
    
    public List<ItemStack> getItems() {
        return new ArrayList<>(items);
    }
    
    public static QuestReward easy() {
        List<ItemStack> items = Arrays.asList(
            new ItemStack(Material.DIAMOND, 2),
            new ItemStack(Material.EXPERIENCE_BOTTLE, 5)
        );
        return new QuestReward(100, 50, items);
    }
    
    public static QuestReward medium() {
        List<ItemStack> items = Arrays.asList(
            new ItemStack(Material.DIAMOND, 5),
            new ItemStack(Material.EMERALD, 3),
            new ItemStack(Material.EXPERIENCE_BOTTLE, 10)
        );
        return new QuestReward(250, 150, items);
    }
    
    public static QuestReward hard() {
        List<ItemStack> items = Arrays.asList(
            new ItemStack(Material.DIAMOND, 10),
            new ItemStack(Material.EMERALD, 8),
            new ItemStack(Material.NETHERITE_SCRAP, 2),
            new ItemStack(Material.EXPERIENCE_BOTTLE, 20)
        );
        return new QuestReward(500, 300, items);
    }
    
    public static QuestReward extreme() {
        List<ItemStack> items = Arrays.asList(
            new ItemStack(Material.DIAMOND_BLOCK, 3),
            new ItemStack(Material.EMERALD_BLOCK, 2),
            new ItemStack(Material.NETHERITE_INGOT, 1),
            new ItemStack(Material.EXPERIENCE_BOTTLE, 64)
        );
        return new QuestReward(1000, 600, items);
    }
}
