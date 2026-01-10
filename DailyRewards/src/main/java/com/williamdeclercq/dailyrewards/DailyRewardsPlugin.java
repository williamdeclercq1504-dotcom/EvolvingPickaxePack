package com.williamdeclercq.dailyrewards;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class DailyRewardsPlugin extends JavaPlugin implements Listener {
    
    private File dataFile;
    private FileConfiguration dataConfig;
    private Map<UUID, LocalDate> lastClaim = new HashMap<>();
    private Map<UUID, Integer> streakCount = new HashMap<>();
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        setupDataFile();
        loadPlayerData();
        
        Bukkit.getPluginManager().registerEvents(this, this);
        
        // Start daily reset task
        Bukkit.getScheduler().runTaskTimer(this, this::checkDailyReset, 20L * 60, 20L * 60 * 10);
        
        getLogger().info("DailyRewards plugin enabled!");
    }
    
    @Override
    public void onDisable() {
        savePlayerData();
        getLogger().info("DailyRewards plugin disabled!");
    }
    
    private void setupDataFile() {
        dataFile = new File(getDataFolder(), "playerdata.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Could not create playerdata.yml!");
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }
    
    private void loadPlayerData() {
        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                String dateStr = dataConfig.getString(key + ".lastClaim");
                int streak = dataConfig.getInt(key + ".streak", 0);
                
                if (dateStr != null) {
                    lastClaim.put(uuid, LocalDate.parse(dateStr));
                    streakCount.put(uuid, streak);
                }
            } catch (Exception e) {
                getLogger().warning("Failed to load data for " + key);
            }
        }
    }
    
    private void savePlayerData() {
        for (Map.Entry<UUID, LocalDate> entry : lastClaim.entrySet()) {
            String key = entry.getKey().toString();
            dataConfig.set(key + ".lastClaim", entry.getValue().toString());
            dataConfig.set(key + ".streak", streakCount.getOrDefault(entry.getKey(), 0));
        }
        
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save playerdata.yml!");
        }
    }
    
    private void checkDailyReset() {
        LocalDate today = LocalDate.now();
        for (Map.Entry<UUID, LocalDate> entry : lastClaim.entrySet()) {
            LocalDate lastDate = entry.getValue();
            long daysBetween = ChronoUnit.DAYS.between(lastDate, today);
            
            if (daysBetween > 1) {
                // Reset streak if missed more than 1 day
                streakCount.put(entry.getKey(), 0);
            }
        }
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        
        if (canClaimReward(uuid)) {
            player.sendMessage("§a§l[DailyRewards] §eTu as une récompense journalière disponible!");
            player.sendMessage("§7Utilise §e/daily §7pour la réclamer!");
        } else {
            int streak = streakCount.getOrDefault(uuid, 0);
            if (streak > 0) {
                player.sendMessage("§a§l[DailyRewards] §7Série actuelle: §e" + streak + " jours §7⚡");
            }
        }
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();
        
        if (command.getName().equalsIgnoreCase("daily")) {
            if (!canClaimReward(uuid)) {
                player.sendMessage("§c§l[DailyRewards] §7Tu as déjà réclamé ta récompense aujourd'hui!");
                player.sendMessage("§7Reviens demain pour continuer ta série!");
                return true;
            }
            
            // Update streak
            LocalDate lastDate = lastClaim.get(uuid);
            LocalDate today = LocalDate.now();
            int currentStreak = streakCount.getOrDefault(uuid, 0);
            
            if (lastDate != null) {
                long daysBetween = ChronoUnit.DAYS.between(lastDate, today);
                if (daysBetween == 1) {
                    currentStreak++;
                } else {
                    currentStreak = 1;
                }
            } else {
                currentStreak = 1;
            }
            
            lastClaim.put(uuid, today);
            streakCount.put(uuid, currentStreak);
            
            // Give rewards based on streak
            giveReward(player, currentStreak);
            
            savePlayerData();
            return true;
        }
        
        return false;
    }
    
    private boolean canClaimReward(UUID uuid) {
        LocalDate lastDate = lastClaim.get(uuid);
        LocalDate today = LocalDate.now();
        
        return lastDate == null || !lastDate.equals(today);
    }
    
    private void giveReward(Player player, int streak) {
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§a§l    RÉCOMPENSE JOURNALIÈRE");
        player.sendMessage("");
        player.sendMessage("§7Série actuelle: §e" + streak + " jours §7⚡");
        player.sendMessage("");
        
        // Base rewards
        int diamonds = 3 + (streak - 1);
        int emeralds = streak >= 3 ? 1 : 0;
        int money = 100 * streak;
        
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, Math.min(diamonds, 10)));
        player.sendMessage("§7• §b" + Math.min(diamonds, 10) + " Diamants");
        
        if (emeralds > 0) {
            player.getInventory().addItem(new ItemStack(Material.EMERALD, Math.min(emeralds, 5)));
            player.sendMessage("§7• §a" + Math.min(emeralds, 5) + " Émeraudes");
        }
        
        player.sendMessage("§7• §6" + money + "$ §7(argent)");
        
        // Milestone rewards
        if (streak == 7) {
            player.getInventory().addItem(new ItemStack(Material.NETHERITE_SCRAP, 1));
            player.sendMessage("§7• §d§l1 Débris de Netherite §7(Bonus 7 jours!)");
        } else if (streak == 14) {
            player.getInventory().addItem(new ItemStack(Material.NETHERITE_INGOT, 1));
            player.sendMessage("§7• §d§l1 Lingot de Netherite §7(Bonus 14 jours!)");
        } else if (streak == 30) {
            player.getInventory().addItem(new ItemStack(Material.ELYTRA, 1));
            player.sendMessage("§7• §5§lÉlytres §7(Bonus 30 jours!)");
        }
        
        player.sendMessage("");
        player.sendMessage("§7Reviens demain pour continuer ta série!");
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        
        // Play sound effect
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        
        // Firework effect for milestones
        if (streak % 7 == 0) {
            player.getWorld().spawnParticle(org.bukkit.Particle.FIREWORK, player.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.1);
        }
    }
}
