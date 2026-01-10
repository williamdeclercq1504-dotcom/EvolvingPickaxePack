package com.williamdeclercq.killstreak;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class KillStreakPlugin extends JavaPlugin implements Listener {
    
    private Map<UUID, Integer> killStreaks = new HashMap<>();
    private Map<UUID, Integer> highestStreaks = new HashMap<>();
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        
        // Clear streaks on server restart
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (killStreaks.getOrDefault(player.getUniqueId(), 0) > 0) {
                    showStreakStatus(player);
                }
            }
        }, 20L * 30, 20L * 30);
        
        getLogger().info("KillStreak plugin enabled!");
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        
        // Reset victim's streak
        UUID victimUUID = victim.getUniqueId();
        int lostStreak = killStreaks.getOrDefault(victimUUID, 0);
        
        if (lostStreak > 0) {
            killStreaks.put(victimUUID, 0);
            Bukkit.broadcastMessage("§c☠ " + victim.getName() + " §7a perdu sa série de §c" + lostStreak + " kills§7!");
        }
        
        // Increase killer's streak
        if (killer != null && killer != victim) {
            UUID killerUUID = killer.getUniqueId();
            int currentStreak = killStreaks.getOrDefault(killerUUID, 0) + 1;
            killStreaks.put(killerUUID, currentStreak);
            
            // Update highest streak
            int highest = highestStreaks.getOrDefault(killerUUID, 0);
            if (currentStreak > highest) {
                highestStreaks.put(killerUUID, currentStreak);
            }
            
            // Give rewards and broadcast
            giveStreakRewards(killer, currentStreak);
            announceStreak(killer, currentStreak);
        }
    }
    
    private void giveStreakRewards(Player player, int streak) {
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§e⚔ KILL STREAK: §c§l" + streak);
        
        // Every kill gives health
        player.setHealth(Math.min(player.getHealth() + 2, player.getMaxHealth()));
        player.sendMessage("§a+ 2 HP");
        
        // Milestone rewards
        if (streak == 3) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 20 * 60, 0));
            player.sendMessage("§7Bonus: §bVitesse I (1 min)");
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
        } else if (streak == 5) {
            player.getInventory().addItem(new ItemStack(Material.GOLDEN_APPLE, 2));
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 60, 0));
            player.sendMessage("§7Bonus: §6Force I §7+ §e2 Pommes d'or");
            player.playSound(player.getLocation(), Sound.ENTITY_ENDER_DRAGON_GROWL, 1.0f, 1.5f);
        } else if (streak == 7) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 20 * 120, 0));
            player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 20 * 60, 1));
            player.sendMessage("§7Bonus: §9Résistance I §7+ §dRégénération II");
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        } else if (streak == 10) {
            player.getInventory().addItem(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1));
            player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 20 * 180, 1));
            player.sendMessage("§7Bonus: §6§lPomme Enchantée §7+ §eAbsorption II");
            player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 0.8f);
        } else if (streak == 15) {
            player.getInventory().addItem(new ItemStack(Material.DIAMOND, 5));
            player.getInventory().addItem(new ItemStack(Material.EMERALD, 3));
            player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 20 * 180, 1));
            player.sendMessage("§7Bonus: §b5 Diamants §7+ §a3 Émeraudes §7+ §6Force II");
        } else if (streak >= 20) {
            player.getInventory().addItem(new ItemStack(Material.NETHERITE_SCRAP, 1));
            player.sendMessage("§7Bonus: §d§l1 Débris de Netherite!");
        }
        
        player.sendMessage("§6§l━━━━━━━━━━━━━━━━━━━━━━");
        
        // Particle effects
        player.getWorld().spawnParticle(org.bukkit.Particle.FLAME, player.getLocation().add(0, 1, 0), 30, 0.5, 0.5, 0.5, 0.05);
    }
    
    private void announceStreak(Player player, int streak) {
        String message = "";
        
        if (streak == 3) {
            message = "§e⚔ " + player.getName() + " §7est en série! §e[" + streak + " kills]";
        } else if (streak == 5) {
            message = "§6⚔ " + player.getName() + " §7domine! §6[" + streak + " kills]";
        } else if (streak == 7) {
            message = "§c⚔ " + player.getName() + " §7est §cINSTOPPABLE! §c[" + streak + " kills]";
        } else if (streak == 10) {
            message = "§4§l⚔ " + player.getName() + " §7est §4§lGODLIKE! §4§l[" + streak + " kills]";
        } else if (streak >= 15) {
            message = "§5§l⚔ " + player.getName() + " §7est §5§lLÉGENDAIRE! §5§l[" + streak + " kills]";
        }
        
        if (!message.isEmpty()) {
            Bukkit.broadcastMessage(message);
            
            // Play sound to all players
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.playSound(p.getLocation(), Sound.ENTITY_WITHER_SPAWN, 0.5f, 1.5f);
            }
        }
    }
    
    private void showStreakStatus(Player player) {
        int streak = killStreaks.getOrDefault(player.getUniqueId(), 0);
        if (streak > 0) {
            player.sendActionBar("§e⚔ Série: §c" + streak + " kills");
        }
    }
}
