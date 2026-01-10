package com.williamdeclercq.questsystem.models;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import java.util.*;

public class Quest {
    
    private final String id;
    private final QuestType type;
    private final QuestCategory category;
    private final String name;
    private final String description;
    private final int targetAmount;
    private final QuestReward reward;
    private final QuestDifficulty difficulty;
    
    public Quest(String id, QuestType type, QuestCategory category, String name, 
                 String description, int targetAmount, QuestReward reward, QuestDifficulty difficulty) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.name = name;
        this.description = description;
        this.targetAmount = targetAmount;
        this.reward = reward;
        this.difficulty = difficulty;
    }
    
    public String getId() {
        return id;
    }
    
    public QuestType getType() {
        return type;
    }
    
    public QuestCategory getCategory() {
        return category;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getTargetAmount() {
        return targetAmount;
    }
    
    public QuestReward getReward() {
        return reward;
    }
    
    public QuestDifficulty getDifficulty() {
        return difficulty;
    }
    
    public enum QuestType {
        DAILY,
        WEEKLY,
        ACHIEVEMENT
    }
    
    public enum QuestCategory {
        MINING,
        COMBAT,
        EXPLORATION,
        BUILDING,
        FARMING
    }
    
    public enum QuestDifficulty {
        EASY(1, "§a"),
        MEDIUM(2, "§e"),
        HARD(3, "§6"),
        EXTREME(4, "§c");
        
        private final int level;
        private final String color;
        
        QuestDifficulty(int level, String color) {
            this.level = level;
            this.color = color;
        }
        
        public int getLevel() {
            return level;
        }
        
        public String getColor() {
            return color;
        }
    }
}
