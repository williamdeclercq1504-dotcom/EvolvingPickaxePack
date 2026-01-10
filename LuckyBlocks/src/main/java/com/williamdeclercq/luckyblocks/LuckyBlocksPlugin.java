package com.williamdeclercq.luckyblocks;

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
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.Arrays;
import java.util.Random;

public class LuckyBlocksPlugin extends JavaPlugin implements Listener {
    
    private Random random = new Random();
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("LuckyBlocks plugin enabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("luckyblock")) {
            ItemStack luckyBlock = new ItemStack(Material.SPONGE);
            ItemMeta meta = luckyBlock.getItemMeta();
            meta.setDisplayName("§6§l✦ Lucky Block ✦");
            meta.setLore(Arrays.asList(
                "§7Place ce bloc pour obtenir",
                "§7une récompense aléatoire!",
                "§e§oBonne chance..."
            ));
            luckyBlock.setItemMeta(meta);
            
            player.getInventory().addItem(luckyBlock);
            player.sendMessage("§a§l[Lucky Block] §eTu as reçu un Lucky Block!");
            return true;
        }
        
        return false;
    }
    
    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
            if (item.getItemMeta().getDisplayName().contains("Lucky Block")) {
                // Mark the block location
                event.getBlock().setType(Material.SPONGE);
            }
        }
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.getBlock().getType() != Material.SPONGE) return;
        
        Location loc = event.getBlock().getLocation();
        Player player = event.getPlayer();
        
        // Only trigger if it's a placed lucky block (simple check)
        event.setDropItems(false);
        
        // Visual effects
        loc.getWorld().spawnParticle(org.bukkit.Particle.FIREWORK, loc.add(0.5, 0.5, 0.5), 50, 0.5, 0.5, 0.5, 0.1);
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        
        // Random reward/punishment
        int roll = random.nextInt(100);
        
        if (roll < 5) {
            // 5% - Very Bad Luck
            triggerVeryBadLuck(player, loc);
        } else if (roll < 15) {
            // 10% - Bad Luck
            triggerBadLuck(player, loc);
        } else if (roll < 40) {
            // 25% - Small Reward
            triggerSmallReward(player, loc);
        } else if (roll < 70) {
            // 30% - Medium Reward
            triggerMediumReward(player, loc);
        } else if (roll < 90) {
            // 20% - Good Reward
            triggerGoodReward(player, loc);
        } else {
            // 10% - Jackpot!
            triggerJackpot(player, loc);
        }
    }
    
    private void triggerVeryBadLuck(Player player, Location loc) {
        player.sendMessage("§4§l✦ TRÈS MALCHANCEUX! ✦");
        loc.getWorld().createExplosion(loc, 3.0f, false, false);
        loc.getWorld().spawnEntity(loc, EntityType.WITHER);
        player.addPotionEffect(new PotionEffect(PotionEffectType.WITHER, 100, 1));
    }
    
    private void triggerBadLuck(Player player, Location loc) {
        player.sendMessage("§c§l✦ Malchanceux... ✦");
        int roll = random.nextInt(3);
        
        if (roll == 0) {
            loc.getWorld().createExplosion(loc, 2.0f, false, true);
        } else if (roll == 1) {
            loc.getWorld().spawnEntity(loc, EntityType.CREEPER);
            loc.getWorld().spawnEntity(loc, EntityType.CREEPER);
        } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 200, 0));
            player.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 200, 1));
        }
    }
    
    private void triggerSmallReward(Player player, Location loc) {
        player.sendMessage("§e§l✦ Petite récompense! ✦");
        int roll = random.nextInt(5);
        
        switch (roll) {
            case 0:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.IRON_INGOT, 5));
                break;
            case 1:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.GOLD_INGOT, 3));
                break;
            case 2:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.COAL, 16));
                break;
            case 3:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.EXPERIENCE_BOTTLE, 5));
                break;
            case 4:
                player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 600, 1));
                break;
        }
    }
    
    private void triggerMediumReward(Player player, Location loc) {
        player.sendMessage("§a§l✦ Bonne récompense! ✦");
        int roll = random.nextInt(4);
        
        switch (roll) {
            case 0:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.DIAMOND, 3));
                break;
            case 1:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.EMERALD, 5));
                break;
            case 2:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.GOLDEN_APPLE, 2));
                break;
            case 3:
                loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.ENCHANTED_BOOK, 1));
                player.addPotionEffect(new PotionEffect(PotionEffectType.LUCK, 1200, 2));
                break;
        }
    }
    
    private void triggerGoodReward(Player player, Location loc) {
        player.sendMessage("§b§l✦ Excellente récompense! ✦");
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.DIAMOND, 5));
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.EMERALD, 3));
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.EXPERIENCE_BOTTLE, 10));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 600, 2));
    }
    
    private void triggerJackpot(Player player, Location loc) {
        player.sendMessage("§6§l✦✦✦ JACKPOT! ✦✦✦");
        Bukkit.broadcastMessage("§6§l✦ " + player.getName() + " §7a gagné le §6§lJACKPOT §7d'un Lucky Block!");
        
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.DIAMOND, 10));
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.NETHERITE_SCRAP, 2));
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1));
        loc.getWorld().dropItemNaturally(loc, new ItemStack(Material.ELYTRA, 1));
        
        player.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 1200, 3));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 1200, 1));
        
        // Massive firework effect
        for (int i = 0; i < 5; i++) {
            final int delay = i * 10;
            Bukkit.getScheduler().runTaskLater(this, () -> {
                loc.getWorld().spawnParticle(org.bukkit.Particle.FIREWORK, loc.add(0, 2, 0), 100, 1, 1, 1, 0.2);
                loc.getWorld().playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_BLAST, 1.0f, 1.0f);
            }, delay);
        }
    }
}
