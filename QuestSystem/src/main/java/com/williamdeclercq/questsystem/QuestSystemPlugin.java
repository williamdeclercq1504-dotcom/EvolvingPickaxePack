package com.williamdeclercq.questsystem;

import com.williamdeclercq.questsystem.commands.QuestsCommand;
import com.williamdeclercq.questsystem.commands.QuestAdminCommand;
import com.williamdeclercq.questsystem.listeners.QuestListener;
import com.williamdeclercq.questsystem.managers.QuestManager;
import org.bukkit.plugin.java.JavaPlugin;

public class QuestSystemPlugin extends JavaPlugin {
    
    private QuestManager questManager;
    
    @Override
    public void onEnable() {
        // Initialize managers
        this.questManager = new QuestManager(this);
        
        // Register commands
        getCommand("quests").setExecutor(new QuestsCommand(this, questManager));
        getCommand("questadmin").setExecutor(new QuestAdminCommand(this, questManager));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new QuestListener(this, questManager), this);
        
        // Save default config
        saveDefaultConfig();
        
        // Start daily quest reset task
        questManager.startDailyResetTask();
        
        getLogger().info("QuestSystem plugin enabled! Version 1.0.0");
    }
    
    @Override
    public void onDisable() {
        if (questManager != null) {
            questManager.saveAll();
        }
        getLogger().info("QuestSystem plugin disabled!");
    }
    
    public QuestManager getQuestManager() {
        return questManager;
    }
}
