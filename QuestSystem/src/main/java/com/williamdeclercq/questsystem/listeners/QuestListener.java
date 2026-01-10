package com.williamdeclercq.questsystem.listeners;

import com.williamdeclercq.questsystem.QuestSystemPlugin;
import com.williamdeclercq.questsystem.managers.QuestManager;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class QuestListener implements Listener {
    
    private final QuestSystemPlugin plugin;
    private final QuestManager questManager;
    
    public QuestListener(QuestSystemPlugin plugin, QuestManager questManager) {
        this.plugin = plugin;
        this.questManager = questManager;
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        // Assign daily quests if player doesn't have any
        if (questManager.getPlayerQuests(event.getPlayer().getUniqueId()).isEmpty()) {
            questManager.assignDailyQuests(event.getPlayer());
            event.getPlayer().sendMessage("§6§l✦ New daily quests available! §r§7Use §e/quests §7to view them.");
        }
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Material type = event.getBlock().getType();
        
        // Track stone mining
        if (type == Material.STONE || type == Material.DEEPSLATE) {
            questManager.addProgress(event.getPlayer().getUniqueId(), "mine_stone_1", 1);
        }
        
        // Track diamond mining
        if (type == Material.DIAMOND_ORE || type == Material.DEEPSLATE_DIAMOND_ORE) {
            questManager.addProgress(event.getPlayer().getUniqueId(), "mine_diamonds_1", 1);
        }
        
        // Track ancient debris
        if (type == Material.ANCIENT_DEBRIS) {
            questManager.addProgress(event.getPlayer().getUniqueId(), "mine_ancient_debris", 1);
        }
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;
        
        switch (event.getEntityType()) {
            case ZOMBIE:
                questManager.addProgress(event.getEntity().getKiller().getUniqueId(), "kill_zombies_1", 1);
                break;
            case ENDERMAN:
                questManager.addProgress(event.getEntity().getKiller().getUniqueId(), "kill_endermen_1", 1);
                break;
            case WITHER:
                questManager.addProgress(event.getEntity().getKiller().getUniqueId(), "kill_wither_1", 1);
                break;
        }
    }
}
