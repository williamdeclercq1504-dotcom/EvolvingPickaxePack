package com.williamdeclercq.mobarena;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class MobArenaPlugin extends JavaPlugin implements Listener {
    
    private Set<UUID> activePlayers = new HashSet<>();
    private Map<UUID, Integer> playerWaves = new HashMap<>();
    private Map<UUID, Integer> playerKills = new HashMap<>();
    private Location arenaCenter;
    private boolean arenaActive = false;
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("MobArena plugin enabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("arena")) {
            if (args.length == 0 || args[0].equalsIgnoreCase("join")) {
                joinArena(player);
                return true;
            } else if (args[0].equalsIgnoreCase("leave")) {
                leaveArena(player);
                return true;
            } else if (args[0].equalsIgnoreCase("start") && player.isOp()) {
                startArena();
                return true;
            }
        }
        
        return false;
    }
    
    private void joinArena(Player player) {
        if (activePlayers.contains(player.getUniqueId())) {
            player.sendMessage("§c§l[Arena] §7Tu es déjà dans l'arène!");
            return;
        }
        
        activePlayers.add(player.getUniqueId());
        playerWaves.put(player.getUniqueId(), 1);
        playerKills.put(player.getUniqueId(), 0);
        arenaCenter = player.getLocation();
        
        player.sendMessage("§a§l[Arena] §7Tu as rejoint l'arène!");
        player.sendMessage("§7Prépare-toi à combattre des vagues de monstres!");
        
        // Start first wave
        Bukkit.getScheduler().runTaskLater(this, () -> startWave(player), 60L);
    }
    
    private void leaveArena(Player player) {
        if (!activePlayers.contains(player.getUniqueId())) {
            player.sendMessage("§c§l[Arena] §7Tu n'es pas dans l'arène!");
            return;
        }
        
        endArena(player);
    }
    
    private void startArena() {
        arenaActive = true;
        Bukkit.broadcastMessage("§6§l[Arena] §7L'arène est maintenant ouverte! Utilise §e/arena join §7pour participer!");
    }
    
    private void startWave(Player player) {
        if (!activePlayers.contains(player.getUniqueId())) return;
        
        UUID uuid = player.getUniqueId();
        int wave = playerWaves.get(uuid);
        
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l    VAGUE " + wave);
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━");
        
        player.playSound(player.getLocation(), Sound.EVENT_RAID_HORN, 1.0f, 1.0f);
        
        // Spawn mobs based on wave
        int mobCount = 5 + (wave * 3);
        Location spawnLoc = player.getLocation();
        
        for (int i = 0; i < mobCount; i++) {
            EntityType mobType = getRandomMob(wave);
            
            Bukkit.getScheduler().runTaskLater(this, () -> {
                Location randomLoc = spawnLoc.clone().add(
                    (Math.random() - 0.5) * 20,
                    0,
                    (Math.random() - 0.5) * 20
                );
                spawnLoc.getWorld().spawnEntity(randomLoc, mobType);
            }, i * 10L);
        }
    }
    
    private EntityType getRandomMob(int wave) {
        List<EntityType> mobs = new ArrayList<>();
        
        mobs.add(EntityType.ZOMBIE);
        mobs.add(EntityType.SKELETON);
        
        if (wave >= 3) {
            mobs.add(EntityType.CREEPER);
            mobs.add(EntityType.SPIDER);
        }
        
        if (wave >= 5) {
            mobs.add(EntityType.ENDERMAN);
            mobs.add(EntityType.WITCH);
        }
        
        if (wave >= 7) {
            mobs.add(EntityType.BLAZE);
            mobs.add(EntityType.WITHER_SKELETON);
        }
        
        if (wave >= 10) {
            mobs.add(EntityType.RAVAGER);
        }
        
        return mobs.get(new Random().nextInt(mobs.size()));
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() instanceof Player) {
            Player killer = event.getEntity().getKiller();
            UUID uuid = killer.getUniqueId();
            
            if (!activePlayers.contains(uuid)) return;
            
            int kills = playerKills.get(uuid) + 1;
            playerKills.put(uuid, kills);
            
            killer.sendActionBar("§7Kills: §c" + kills);
            
            // Check if wave is complete
            int wave = playerWaves.get(uuid);
            int mobsNeeded = 5 + (wave * 3);
            
            if (kills >= mobsNeeded) {
                completeWave(killer);
            }
        }
    }
    
    private void completeWave(Player player) {
        UUID uuid = player.getUniqueId();
        int wave = playerWaves.get(uuid);
        
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l  VAGUE " + wave + " TERMINÉE!");
        player.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
        
        // Give rewards
        int diamonds = wave;
        int emeralds = wave / 2;
        
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, diamonds));
        if (emeralds > 0) {
            player.getInventory().addItem(new ItemStack(Material.EMERALD, emeralds));
        }
        
        player.sendMessage("§7Récompenses: §b" + diamonds + " Diamants" + (emeralds > 0 ? " §7+ §a" + emeralds + " Émeraudes" : ""));
        
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        
        // Prepare next wave
        playerWaves.put(uuid, wave + 1);
        playerKills.put(uuid, 0);
        
        player.sendMessage("§7La prochaine vague commence dans §e5 secondes§7...");
        Bukkit.getScheduler().runTaskLater(this, () -> startWave(player), 100L);
    }
    
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (activePlayers.contains(event.getPlayer().getUniqueId())) {
            endArena(event.getPlayer());
        }
    }
    
    private void endArena(Player player) {
        UUID uuid = player.getUniqueId();
        int wave = playerWaves.getOrDefault(uuid, 1);
        int kills = playerKills.getOrDefault(uuid, 0);
        
        activePlayers.remove(uuid);
        playerWaves.remove(uuid);
        playerKills.remove(uuid);
        
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e§l  ARÈNE TERMINÉE!");
        player.sendMessage("");
        player.sendMessage("§7Vague atteinte: §e" + wave);
        player.sendMessage("§7Kills total: §c" + kills);
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━");
        
        if (wave >= 10) {
            Bukkit.broadcastMessage("§6§l[Arena] " + player.getName() + " §7a atteint la vague §e" + wave + "§7!");
        }
    }
}
