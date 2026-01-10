package com.williamdeclercq.customevents;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.Particle;
import org.bukkit.Sound;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class CustomEventsPlugin extends JavaPlugin {
    
    private final List<ServerEvent> activeEvents = new ArrayList<>();
    private Random random = new Random();
    
    @Override
    public void onEnable() {
        saveDefaultConfig();
        startEventScheduler();
        getLogger().info("CustomEvents plugin enabled! Version 1.0.0");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("CustomEvents plugin disabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("events")) {
            if (activeEvents.isEmpty()) {
                sender.sendMessage("§7No active events right now.");
            } else {
                sender.sendMessage("§6§l⚡ Active Events:");
                for (ServerEvent event : activeEvents) {
                    sender.sendMessage("§8• §e" + event.getName());
                }
            }
            return true;
        }
        
        if (command.getName().equalsIgnoreCase("triggerevent")) {
            if (!sender.hasPermission("customevents.admin")) {
                sender.sendMessage("§cYou don't have permission!");
                return true;
            }
            
            if (args.length == 0) {
                sender.sendMessage("§cUsage: /triggerevent <meteorite|goblin|mining_rush>");
                return true;
            }
            
            switch (args[0].toLowerCase()) {
                case "meteorite":
                    triggerMeteoriteEvent();
                    sender.sendMessage("§aTriggered Meteorite event!");
                    break;
                case "goblin":
                    triggerTreasureGoblinEvent();
                    sender.sendMessage("§aTriggered Treasure Goblin event!");
                    break;
                case "mining_rush":
                    triggerMiningRushEvent();
                    sender.sendMessage("§aTriggered Mining Rush event!");
                    break;
                default:
                    sender.sendMessage("§cUnknown event: " + args[0]);
            }
            
            return true;
        }
        
        return false;
    }
    
    private void startEventScheduler() {
        // Random events every 10-30 minutes
        getServer().getScheduler().runTaskTimer(this, () -> {
            if (random.nextDouble() < 0.3) { // 30% chance
                triggerRandomEvent();
            }
        }, 12000L, 12000L); // Every 10 minutes
    }
    
    private void triggerRandomEvent() {
        int eventType = random.nextInt(3);
        switch (eventType) {
            case 0:
                triggerMeteoriteEvent();
                break;
            case 1:
                triggerTreasureGoblinEvent();
                break;
            case 2:
                triggerMiningRushEvent();
                break;
        }
    }
    
    private void triggerMeteoriteEvent() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            World world = player.getWorld();
            Location loc = player.getLocation().add(
                ThreadLocalRandom.current().nextInt(-50, 50),
                50,
                ThreadLocalRandom.current().nextInt(-50, 50)
            );
            
            // Broadcast
            Bukkit.broadcastMessage("§6§l⚡ METEORITE STRIKE! §r§7A meteorite has fallen near " + player.getName() + "!");
            
            // Spawn meteorite
            getServer().getScheduler().runTaskLater(this, () -> {
                createMeteorite(loc);
            }, 60L);
            
            // Visual effects
            player.playSound(player.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 0.5f);
            
            activeEvents.add(new ServerEvent("Meteorite Strike", 300));
            break; // Only one meteorite
        }
    }
    
    private void createMeteorite(Location loc) {
        Location ground = loc.getWorld().getHighestBlockAt(loc).getLocation();
        
        // Create crater with rare ores
        for (int x = -3; x <= 3; x++) {
            for (int y = -2; y <= 0; y++) {
                for (int z = -3; z <= 3; z++) {
                    if (x*x + y*y + z*z <= 9) { // Sphere
                        Location blockLoc = ground.clone().add(x, y, z);
                        
                        // Place rare materials
                        double chance = random.nextDouble();
                        if (chance < 0.1) {
                            blockLoc.getBlock().setType(Material.ANCIENT_DEBRIS);
                        } else if (chance < 0.3) {
                            blockLoc.getBlock().setType(Material.DIAMOND_ORE);
                        } else if (chance < 0.5) {
                            blockLoc.getBlock().setType(Material.EMERALD_ORE);
                        } else {
                            blockLoc.getBlock().setType(Material.NETHERRACK);
                        }
                    }
                }
            }
        }
        
        // Effects
        ground.getWorld().spawnParticle(Particle.EXPLOSION, ground, 10, 2, 2, 2);
        ground.getWorld().playSound(ground, Sound.ENTITY_GENERIC_EXPLODE, 2.0f, 0.5f);
    }
    
    private void triggerTreasureGoblinEvent() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            Location spawnLoc = player.getLocation().add(
                ThreadLocalRandom.current().nextInt(-10, 10),
                0,
                ThreadLocalRandom.current().nextInt(-10, 10)
            );
            
            Zombie goblin = (Zombie) player.getWorld().spawnEntity(spawnLoc, EntityType.ZOMBIE);
            goblin.setCustomName("§6§l✦ Treasure Goblin");
            goblin.setCustomNameVisible(true);
            goblin.getEquipment().setHelmet(new ItemStack(Material.GOLDEN_HELMET));
            goblin.getEquipment().setChestplate(new ItemStack(Material.GOLDEN_CHESTPLATE));
            goblin.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 999999, 2));
            goblin.setHealth(10);
            
            player.sendMessage("§6§l✦ A Treasure Goblin appeared nearby!");
            player.sendMessage("§7Kill it quickly for valuable loot!");
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_YES, 1.0f, 0.5f);
            
            // Make goblin drop good loot
            getServer().getScheduler().runTaskLater(this, () -> {
                if (!goblin.isDead()) {
                    goblin.getWorld().dropItemNaturally(goblin.getLocation(), new ItemStack(Material.DIAMOND, 5));
                    goblin.getWorld().dropItemNaturally(goblin.getLocation(), new ItemStack(Material.EMERALD, 8));
                    goblin.getWorld().dropItemNaturally(goblin.getLocation(), new ItemStack(Material.GOLD_INGOT, 10));
                    goblin.getWorld().dropItemNaturally(goblin.getLocation(), new ItemStack(Material.EXPERIENCE_BOTTLE, 10));
                }
            }, 1L);
            
            activeEvents.add(new ServerEvent("Treasure Goblin", 180));
            break; // One goblin per trigger
        }
    }
    
    private void triggerMiningRushEvent() {
        Bukkit.broadcastMessage("§6§l⚡ MINING RUSH! §r§7Double mining rewards for 5 minutes!");
        Bukkit.broadcastMessage("§7All players gain Haste III!");
        
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 6000, 2));
            player.playSound(player.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.5f);
            player.spawnParticle(Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 50, 0.5, 1, 0.5);
        }
        
        activeEvents.add(new ServerEvent("Mining Rush", 300));
        
        // End event after 5 minutes
        getServer().getScheduler().runTaskLater(this, () -> {
            Bukkit.broadcastMessage("§6§l⚡ §7Mining Rush has ended!");
        }, 6000L);
    }
    
    class ServerEvent {
        private final String name;
        private final int duration;
        
        ServerEvent(String name, int duration) {
            this.name = name;
            this.duration = duration;
        }
        
        String getName() {
            return name;
        }
    }
}
