package com.williamdeclercq.challenges;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class ChallengesPlugin extends JavaPlugin implements Listener {
    
    private Map<UUID, Map<String, Integer>> playerProgress = new HashMap<>();
    private Map<UUID, Set<String>> completedChallenges = new HashMap<>();
    
    private final Map<String, ChallengeData> challenges = new HashMap<>();
    
    @Override
    public void onEnable() {
        initializeChallenges();
        Bukkit.getPluginManager().registerEvents(this, this);
        
        // Daily reset
        Bukkit.getScheduler().runTaskTimer(this, this::dailyReset, 20L * 60 * 60 * 24, 20L * 60 * 60 * 24);
        
        getLogger().info("ChallengesSystem plugin enabled!");
    }
    
    private void initializeChallenges() {
        challenges.put("miner", new ChallengeData("Mineur Dévoué", "Miner 100 blocs", 100, new ItemStack(Material.DIAMOND, 5)));
        challenges.put("hunter", new ChallengeData("Chasseur", "Tuer 50 monstres", 50, new ItemStack(Material.EMERALD, 10)));
        challenges.put("lumberjack", new ChallengeData("Bûcheron", "Couper 50 arbres", 50, new ItemStack(Material.GOLDEN_APPLE, 3)));
        challenges.put("warrior", new ChallengeData("Guerrier", "Tuer 10 joueurs", 10, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1)));
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("challenges")) {
            showChallenges(player);
            return true;
        }
        
        return false;
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        updateProgress(player, "miner", 1);
        
        if (event.getBlock().getType().toString().contains("LOG")) {
            updateProgress(player, "lumberjack", 1);
        }
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player killer = event.getEntity().getKiller();
            
            if (event.getEntity() instanceof Player) {
                updateProgress(killer, "warrior", 1);
            } else {
                updateProgress(killer, "hunter", 1);
            }
        }
    }
    
    private void updateProgress(Player player, String challengeId, int amount) {
        UUID uuid = player.getUniqueId();
        
        if (!playerProgress.containsKey(uuid)) {
            playerProgress.put(uuid, new HashMap<>());
        }
        if (!completedChallenges.containsKey(uuid)) {
            completedChallenges.put(uuid, new HashSet<>());
        }
        
        if (completedChallenges.get(uuid).contains(challengeId)) return;
        
        Map<String, Integer> progress = playerProgress.get(uuid);
        int current = progress.getOrDefault(challengeId, 0) + amount;
        progress.put(challengeId, current);
        
        ChallengeData challenge = challenges.get(challengeId);
        if (current >= challenge.target) {
            completeChallenge(player, challengeId, challenge);
        }
    }
    
    private void completeChallenge(Player player, String challengeId, ChallengeData challenge) {
        completedChallenges.get(player.getUniqueId()).add(challengeId);
        
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l  DÉFI TERMINÉ!");
        player.sendMessage("");
        player.sendMessage("§7Défi: §a" + challenge.name);
        player.sendMessage("§7Récompense reçue!");
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
        
        player.getInventory().addItem(challenge.reward);
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5);
        
        Bukkit.broadcastMessage("§a✦ " + player.getName() + " §7a terminé le défi §e" + challenge.name + "§7!");
    }
    
    private void showChallenges(Player player) {
        UUID uuid = player.getUniqueId();
        Map<String, Integer> progress = playerProgress.getOrDefault(uuid, new HashMap<>());
        Set<String> completed = completedChallenges.getOrDefault(uuid, new HashSet<>());
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    DÉFIS JOURNALIERS");
        player.sendMessage("");
        
        for (Map.Entry<String, ChallengeData> entry : challenges.entrySet()) {
            String id = entry.getKey();
            ChallengeData challenge = entry.getValue();
            
            if (completed.contains(id)) {
                player.sendMessage("§a✓ §7" + challenge.name + " §a(Terminé!)");
            } else {
                int current = progress.getOrDefault(id, 0);
                int percent = (current * 100) / challenge.target;
                player.sendMessage("§e○ §7" + challenge.name);
                player.sendMessage("  §7Progression: §b" + current + "§7/§b" + challenge.target + " §7[" + percent + "%]");
            }
        }
        
        player.sendMessage("");
        player.sendMessage("§7Les défis se réinitialisent chaque jour!");
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    private void dailyReset() {
        playerProgress.clear();
        completedChallenges.clear();
        Bukkit.broadcastMessage("§e§l[Défis] §7Les défis journaliers ont été réinitialisés!");
    }
    
    private static class ChallengeData {
        String name;
        String description;
        int target;
        ItemStack reward;
        
        ChallengeData(String name, String description, int target, ItemStack reward) {
            this.name = name;
            this.description = description;
            this.target = target;
            this.reward = reward;
        }
    }
}
