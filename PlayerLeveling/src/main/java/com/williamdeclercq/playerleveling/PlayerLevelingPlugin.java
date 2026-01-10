package com.williamdeclercq.playerleveling;

import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerLevelingPlugin extends JavaPlugin implements Listener {
    
    private Map<UUID, Integer> playerLevels = new HashMap<>();
    private Map<UUID, Integer> playerXP = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;
    
    @Override
    public void onEnable() {
        setupDataFile();
        loadPlayerData();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("PlayerLeveling plugin enabled!");
    }
    
    @Override
    public void onDisable() {
        savePlayerData();
        getLogger().info("PlayerLeveling plugin disabled!");
    }
    
    private void setupDataFile() {
        dataFile = new File(getDataFolder(), "levels.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Could not create levels.yml!");
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }
    
    private void loadPlayerData() {
        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                playerLevels.put(uuid, dataConfig.getInt(key + ".level", 1));
                playerXP.put(uuid, dataConfig.getInt(key + ".xp", 0));
            } catch (Exception e) {
                getLogger().warning("Failed to load data for " + key);
            }
        }
    }
    
    private void savePlayerData() {
        for (Map.Entry<UUID, Integer> entry : playerLevels.entrySet()) {
            String key = entry.getKey().toString();
            dataConfig.set(key + ".level", entry.getValue());
            dataConfig.set(key + ".xp", playerXP.getOrDefault(entry.getKey(), 0));
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save levels.yml!");
        }
    }
    
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        
        if (!playerLevels.containsKey(uuid)) {
            playerLevels.put(uuid, 1);
            playerXP.put(uuid, 0);
        }
        
        showLevel(player);
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player player = event.getEntity().getKiller();
            addXP(player, 10 + (event.getEntity().getType().toString().contains("BOSS") ? 50 : 0));
        }
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        String blockType = event.getBlock().getType().toString();
        
        int xp = 1;
        if (blockType.contains("_ORE")) xp = 3;
        if (blockType.equals("ANCIENT_DEBRIS")) xp = 10;
        
        addXP(player, xp);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("level")) {
            showLevel(player);
            return true;
        } else if (command.getName().equalsIgnoreCase("skills")) {
            showSkills(player);
            return true;
        }
        
        return false;
    }
    
    private void addXP(Player player, int amount) {
        UUID uuid = player.getUniqueId();
        int currentXP = playerXP.getOrDefault(uuid, 0);
        int currentLevel = playerLevels.getOrDefault(uuid, 1);
        
        currentXP += amount;
        int xpNeeded = getXPForLevel(currentLevel);
        
        if (currentXP >= xpNeeded) {
            // Level up!
            currentXP -= xpNeeded;
            currentLevel++;
            
            playerLevels.put(uuid, currentLevel);
            playerXP.put(uuid, currentXP);
            
            levelUp(player, currentLevel);
        } else {
            playerXP.put(uuid, currentXP);
        }
        
        // Show XP bar
        int progress = (currentXP * 100) / xpNeeded;
        player.sendActionBar("§7Niveau §e" + currentLevel + " §7| §b" + currentXP + "§7/§b" + xpNeeded + " XP §7[" + getProgressBar(progress) + "§7]");
    }
    
    private void levelUp(Player player, int newLevel) {
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    NIVEAU SUPÉRIEUR!");
        player.sendMessage("");
        player.sendMessage("§7Nouveau niveau: §a§l" + newLevel);
        player.sendMessage("");
        
        // Give rewards based on level
        player.setMaxHealth(20 + (newLevel * 0.5));
        player.sendMessage("§7• §c+" + (0.5) + " PV max");
        
        if (newLevel % 5 == 0) {
            player.sendMessage("§7• §6+1 Point de compétence disponible!");
        }
        
        if (newLevel == 10) {
            player.sendMessage("§7• §dDéblocage: Compétence §e'Mineur Expert'");
        } else if (newLevel == 20) {
            player.sendMessage("§7• §dDéblocage: Compétence §e'Guerrier Expérimenté'");
        } else if (newLevel == 30) {
            player.sendMessage("§7• §dDéblocage: Compétence §e'Maître Artisan'");
        }
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        player.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, player.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.1);
        
        Bukkit.broadcastMessage("§a✦ " + player.getName() + " §7est passé niveau §e" + newLevel + "§7!");
        
        savePlayerData();
    }
    
    private int getXPForLevel(int level) {
        return 100 + (level * 50);
    }
    
    private String getProgressBar(int percent) {
        int bars = percent / 10;
        StringBuilder sb = new StringBuilder("§a");
        for (int i = 0; i < 10; i++) {
            if (i < bars) sb.append("█");
            else sb.append("§7█");
        }
        return sb.toString();
    }
    
    private void showLevel(Player player) {
        UUID uuid = player.getUniqueId();
        int level = playerLevels.getOrDefault(uuid, 1);
        int xp = playerXP.getOrDefault(uuid, 0);
        int xpNeeded = getXPForLevel(level);
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    STATISTIQUES RPG");
        player.sendMessage("");
        player.sendMessage("§7Niveau: §a§l" + level);
        player.sendMessage("§7XP: §b" + xp + "§7/§b" + xpNeeded);
        player.sendMessage("§7PV Max: §c" + player.getMaxHealth());
        player.sendMessage("");
        player.sendMessage("§7Utilise §e/skills §7pour voir tes compétences!");
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    private void showSkills(Player player) {
        int level = playerLevels.getOrDefault(player.getUniqueId(), 1);
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    COMPÉTENCES");
        player.sendMessage("");
        player.sendMessage("§7Niveau §e" + level + " §7- PV Max: §c+" + (level * 0.5));
        
        if (level >= 10) player.sendMessage("§a✓ §7Mineur Expert §7(Niveau 10)");
        else player.sendMessage("§c✗ §7Mineur Expert §7(Niveau 10)");
        
        if (level >= 20) player.sendMessage("§a✓ §7Guerrier Expérimenté §7(Niveau 20)");
        else player.sendMessage("§c✗ §7Guerrier Expérimenté §7(Niveau 20)");
        
        if (level >= 30) player.sendMessage("§a✓ §7Maître Artisan §7(Niveau 30)");
        else player.sendMessage("§c✗ §7Maître Artisan §7(Niveau 30)");
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━━━");
    }
}
