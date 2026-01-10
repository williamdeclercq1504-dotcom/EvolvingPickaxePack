package com.williamdeclercq.economyboost;

import org.bukkit.Bukkit;
import org.bukkit.Material;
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
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EconomyBoostPlugin extends JavaPlugin implements Listener {
    
    private Map<UUID, Integer> playerMoney = new HashMap<>();
    private Map<UUID, String> playerJobs = new HashMap<>();
    private File dataFile;
    private FileConfiguration dataConfig;
    
    private final Map<String, Integer> jobPay = new HashMap<>();
    
    @Override
    public void onEnable() {
        setupDataFile();
        loadPlayerData();
        initializeJobs();
        
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("EconomyBoost plugin enabled!");
    }
    
    @Override
    public void onDisable() {
        savePlayerData();
        getLogger().info("EconomyBoost plugin disabled!");
    }
    
    private void setupDataFile() {
        dataFile = new File(getDataFolder(), "economy.yml");
        if (!dataFile.exists()) {
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("Could not create economy.yml!");
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }
    
    private void loadPlayerData() {
        for (String key : dataConfig.getKeys(false)) {
            try {
                UUID uuid = UUID.fromString(key);
                playerMoney.put(uuid, dataConfig.getInt(key + ".money", 0));
                String job = dataConfig.getString(key + ".job", "none");
                if (!job.equals("none")) {
                    playerJobs.put(uuid, job);
                }
            } catch (Exception e) {
                getLogger().warning("Failed to load data for " + key);
            }
        }
    }
    
    private void savePlayerData() {
        for (Map.Entry<UUID, Integer> entry : playerMoney.entrySet()) {
            String key = entry.getKey().toString();
            dataConfig.set(key + ".money", entry.getValue());
            dataConfig.set(key + ".job", playerJobs.getOrDefault(entry.getKey(), "none"));
        }
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("Could not save economy.yml!");
        }
    }
    
    private void initializeJobs() {
        jobPay.put("mineur", 5);
        jobPay.put("chasseur", 10);
        jobPay.put("bucheron", 3);
        jobPay.put("fermier", 2);
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        UUID uuid = player.getUniqueId();
        
        if (command.getName().equalsIgnoreCase("money")) {
            int money = playerMoney.getOrDefault(uuid, 0);
            player.sendMessage("§6§l[Économie] §7Tu as §e" + money + "$ §7en banque!");
            return true;
        } else if (command.getName().equalsIgnoreCase("job")) {
            if (args.length == 0) {
                showJobs(player);
                return true;
            }
            
            String job = args[0].toLowerCase();
            if (!jobPay.containsKey(job)) {
                player.sendMessage("§c§l[Jobs] §7Métier invalide!");
                return true;
            }
            
            playerJobs.put(uuid, job);
            player.sendMessage("§a§l[Jobs] §7Tu es maintenant §e" + job + "§7!");
            savePlayerData();
            return true;
        } else if (command.getName().equalsIgnoreCase("shop")) {
            openShop(player);
            return true;
        } else if (command.getName().equalsIgnoreCase("pay")) {
            if (args.length < 2) {
                player.sendMessage("§c§l[Économie] §7Utilise: /pay <joueur> <montant>");
                return true;
            }
            
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage("§c§l[Économie] §7Joueur introuvable!");
                return true;
            }
            
            int amount;
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§c§l[Économie] §7Montant invalide!");
                return true;
            }
            
            int playerMoneyAmount = playerMoney.getOrDefault(uuid, 0);
            if (playerMoneyAmount < amount) {
                player.sendMessage("§c§l[Économie] §7Tu n'as pas assez d'argent!");
                return true;
            }
            
            playerMoney.put(uuid, playerMoneyAmount - amount);
            playerMoney.put(target.getUniqueId(), playerMoney.getOrDefault(target.getUniqueId(), 0) + amount);
            
            player.sendMessage("§a§l[Économie] §7Tu as envoyé §e" + amount + "$ §7à §a" + target.getName() + "§7!");
            target.sendMessage("§a§l[Économie] §7Tu as reçu §e" + amount + "$ §7de §a" + player.getName() + "§7!");
            
            savePlayerData();
            return true;
        }
        
        return false;
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        String job = playerJobs.getOrDefault(uuid, "none");
        
        int earnings = 0;
        
        if (job.equals("mineur") && event.getBlock().getType().toString().contains("_ORE")) {
            earnings = jobPay.get("mineur");
        } else if (job.equals("bucheron") && event.getBlock().getType().toString().contains("LOG")) {
            earnings = jobPay.get("bucheron");
        } else if (job.equals("fermier") && event.getBlock().getType().toString().contains("WHEAT")) {
            earnings = jobPay.get("fermier");
        }
        
        if (earnings > 0) {
            addMoney(player, earnings);
        }
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player killer = event.getEntity().getKiller();
            String job = playerJobs.getOrDefault(killer.getUniqueId(), "none");
            
            if (job.equals("chasseur")) {
                addMoney(killer, jobPay.get("chasseur"));
            }
        }
    }
    
    private void addMoney(Player player, int amount) {
        UUID uuid = player.getUniqueId();
        int current = playerMoney.getOrDefault(uuid, 0);
        playerMoney.put(uuid, current + amount);
        
        player.sendActionBar("§6+§e" + amount + "$ §7(Total: §e" + (current + amount) + "$§7)");
    }
    
    private void showJobs(Player player) {
        String currentJob = playerJobs.getOrDefault(player.getUniqueId(), "Aucun");
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    MÉTIERS DISPONIBLES");
        player.sendMessage("");
        player.sendMessage("§7Métier actuel: §e" + currentJob);
        player.sendMessage("");
        player.sendMessage("§a⛏ Mineur §7- §e5$ §7par minerai");
        player.sendMessage("§c⚔ Chasseur §7- §e10$ §7par mob tué");
        player.sendMessage("§6🪓 Bûcheron §7- §e3$ §7par bûche");
        player.sendMessage("§2🌾 Fermier §7- §e2$ §7par récolte");
        player.sendMessage("");
        player.sendMessage("§7Utilise §e/job <métier> §7pour choisir!");
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    private void openShop(Player player) {
        UUID uuid = player.getUniqueId();
        int money = playerMoney.getOrDefault(uuid, 0);
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    BOUTIQUE");
        player.sendMessage("");
        player.sendMessage("§7Ton argent: §e" + money + "$");
        player.sendMessage("");
        player.sendMessage("§71. §bDiamant x5 §7- §e500$");
        player.sendMessage("§72. §aÉmeraude x3 §7- §e300$");
        player.sendMessage("§73. §6Pomme d'or x1 §7- §e200$");
        player.sendMessage("§74. §dPomme enchantée x1 §7- §e1000$");
        player.sendMessage("");
        player.sendMessage("§7Utilise §e/buy <numéro> §7pour acheter!");
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
    }
}
