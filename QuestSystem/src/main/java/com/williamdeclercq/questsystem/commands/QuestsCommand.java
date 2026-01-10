package com.williamdeclercq.questsystem.commands;

import com.williamdeclercq.questsystem.QuestSystemPlugin;
import com.williamdeclercq.questsystem.managers.QuestManager;
import com.williamdeclercq.questsystem.models.PlayerQuest;
import com.williamdeclercq.questsystem.models.Quest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

public class QuestsCommand implements CommandExecutor {
    
    private final QuestSystemPlugin plugin;
    private final QuestManager questManager;
    
    public QuestsCommand(QuestSystemPlugin plugin, QuestManager questManager) {
        this.plugin = plugin;
        this.questManager = questManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        List<PlayerQuest> quests = questManager.getPlayerQuests(player.getUniqueId());
        
        if (quests.isEmpty()) {
            player.sendMessage("§cYou don't have any active quests!");
            questManager.assignDailyQuests(player);
            player.sendMessage("§aNew daily quests have been assigned!");
            return true;
        }
        
        player.sendMessage("§6§m                                    ");
        player.sendMessage("§6§l✦ Your Active Quests");
        player.sendMessage("");
        
        for (PlayerQuest pq : quests) {
            Quest quest = pq.getQuest();
            String status = pq.isCompleted() ? "§a✓ Completed" : 
                           pq.canComplete() ? "§e! Ready to claim" : 
                           "§7" + pq.getProgress() + "/" + quest.getTargetAmount();
            
            String difficultyColor = quest.getDifficulty().getColor();
            player.sendMessage(difficultyColor + "§l" + quest.getName() + " §r" + status);
            player.sendMessage("§7" + quest.getDescription());
            
            // Progress bar
            if (!pq.isCompleted()) {
                int progress = pq.getProgressPercentage() / 5;
                StringBuilder bar = new StringBuilder("§8[");
                for (int i = 0; i < 20; i++) {
                    if (i < progress) {
                        bar.append("§a■");
                    } else {
                        bar.append("§7■");
                    }
                }
                bar.append("§8] §e").append(pq.getProgressPercentage()).append("%");
                player.sendMessage(bar.toString());
            }
            
            // Show rewards if can complete
            if (pq.canComplete() && !pq.isCompleted()) {
                player.sendMessage("§7Click to claim rewards!");
                questManager.completeQuest(player, pq);
            }
            
            player.sendMessage("");
        }
        
        player.sendMessage("§6§m                                    ");
        
        return true;
    }
}
