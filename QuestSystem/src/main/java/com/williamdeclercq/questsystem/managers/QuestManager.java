package com.williamdeclercq.questsystem.managers;

import com.williamdeclercq.questsystem.QuestSystemPlugin;
import com.williamdeclercq.questsystem.models.*;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class QuestManager {
    
    private final QuestSystemPlugin plugin;
    private final Map<UUID, List<PlayerQuest>> playerQuests;
    private final List<Quest> availableQuests;
    
    public QuestManager(QuestSystemPlugin plugin) {
        this.plugin = plugin;
        this.playerQuests = new ConcurrentHashMap<>();
        this.availableQuests = new ArrayList<>();
        initializeQuests();
    }
    
    private void initializeQuests() {
        // Mining quests
        availableQuests.add(new Quest("mine_stone_1", Quest.QuestType.DAILY, Quest.QuestCategory.MINING,
            "Stone Collector", "Mine 100 stone blocks", 100, 
            QuestReward.easy(), Quest.QuestDifficulty.EASY));
        
        availableQuests.add(new Quest("mine_diamonds_1", Quest.QuestType.DAILY, Quest.QuestCategory.MINING,
            "Diamond Hunter", "Mine 10 diamond ore", 10, 
            QuestReward.medium(), Quest.QuestDifficulty.MEDIUM));
        
        availableQuests.add(new Quest("mine_ancient_debris", Quest.QuestType.WEEKLY, Quest.QuestCategory.MINING,
            "Ancient Treasure", "Mine 16 ancient debris", 16, 
            QuestReward.hard(), Quest.QuestDifficulty.HARD));
        
        // Combat quests
        availableQuests.add(new Quest("kill_zombies_1", Quest.QuestType.DAILY, Quest.QuestCategory.COMBAT,
            "Zombie Slayer", "Kill 25 zombies", 25, 
            QuestReward.easy(), Quest.QuestDifficulty.EASY));
        
        availableQuests.add(new Quest("kill_endermen_1", Quest.QuestType.DAILY, Quest.QuestCategory.COMBAT,
            "Enderman Hunter", "Kill 10 endermen", 10, 
            QuestReward.medium(), Quest.QuestDifficulty.MEDIUM));
        
        availableQuests.add(new Quest("kill_wither_1", Quest.QuestType.WEEKLY, Quest.QuestCategory.COMBAT,
            "Wither Conqueror", "Kill the Wither boss", 1, 
            QuestReward.extreme(), Quest.QuestDifficulty.EXTREME));
        
        // Exploration quests
        availableQuests.add(new Quest("travel_distance_1", Quest.QuestType.DAILY, Quest.QuestCategory.EXPLORATION,
            "Explorer", "Travel 5000 blocks", 5000, 
            QuestReward.easy(), Quest.QuestDifficulty.EASY));
        
        availableQuests.add(new Quest("find_structures_1", Quest.QuestType.WEEKLY, Quest.QuestCategory.EXPLORATION,
            "Structure Finder", "Discover 5 different structures", 5, 
            QuestReward.hard(), Quest.QuestDifficulty.HARD));
    }
    
    public void assignDailyQuests(Player player) {
        List<Quest> dailyQuests = new ArrayList<>();
        Random random = new Random();
        
        // Assign 3 random daily quests
        List<Quest> dailyPool = availableQuests.stream()
            .filter(q -> q.getType() == Quest.QuestType.DAILY)
            .toList();
        
        for (int i = 0; i < Math.min(3, dailyPool.size()); i++) {
            Quest quest = dailyPool.get(random.nextInt(dailyPool.size()));
            if (!dailyQuests.contains(quest)) {
                dailyQuests.add(quest);
                addQuestToPlayer(player.getUniqueId(), quest);
            }
        }
    }
    
    public void addQuestToPlayer(UUID playerId, Quest quest) {
        playerQuests.computeIfAbsent(playerId, k -> new ArrayList<>()).add(new PlayerQuest(playerId, quest));
    }
    
    public List<PlayerQuest> getPlayerQuests(UUID playerId) {
        return playerQuests.getOrDefault(playerId, new ArrayList<>());
    }
    
    public void addProgress(UUID playerId, String questId, int amount) {
        List<PlayerQuest> quests = getPlayerQuests(playerId);
        for (PlayerQuest pq : quests) {
            if (pq.getQuest().getId().equals(questId) && !pq.isCompleted()) {
                pq.addProgress(amount);
            }
        }
    }
    
    public void completeQuest(Player player, PlayerQuest playerQuest) {
        if (!playerQuest.canComplete()) return;
        
        playerQuest.setCompleted(true);
        Quest quest = playerQuest.getQuest();
        QuestReward reward = quest.getReward();
        
        // Give rewards
        player.giveExp(reward.getExperience());
        for (ItemStack item : reward.getItems()) {
            player.getInventory().addItem(item);
        }
        
        // Notifications
        player.sendMessage("§6§l✦ QUEST COMPLETED! §r§e" + quest.getName());
        player.sendMessage("§7Rewards:");
        player.sendMessage("§8• §b" + reward.getExperience() + " XP");
        player.sendMessage("§8• §e$" + reward.getMoney());
        for (ItemStack item : reward.getItems()) {
            player.sendMessage("§8• §a" + item.getAmount() + "x " + formatMaterial(item.getType()));
        }
        
        player.playSound(player.getLocation(), org.bukkit.Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.1);
    }
    
    public void startDailyResetTask() {
        // Reset daily quests every 24 hours (1728000 ticks)
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (UUID playerId : playerQuests.keySet()) {
                List<PlayerQuest> quests = playerQuests.get(playerId);
                quests.removeIf(pq -> pq.getQuest().getType() == Quest.QuestType.DAILY);
            }
            plugin.getLogger().info("Daily quests have been reset!");
        }, 1728000L, 1728000L);
    }
    
    private String formatMaterial(Material material) {
        String name = material.name().replace("_", " ").toLowerCase();
        String[] words = name.split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            result.append(Character.toUpperCase(word.charAt(0)))
                  .append(word.substring(1))
                  .append(" ");
        }
        return result.toString().trim();
    }
    
    public void saveAll() {
        plugin.getLogger().info("Saved quest data for " + playerQuests.size() + " players");
    }
}
