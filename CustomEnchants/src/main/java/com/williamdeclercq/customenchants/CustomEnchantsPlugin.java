package com.williamdeclercq.customenchants;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CustomEnchantsPlugin extends JavaPlugin implements Listener {
    
    private Random random = new Random();
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("CustomEnchants plugin enabled!");
    }
    
    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        
        Player player = (Player) event.getDamager();
        ItemStack weapon = player.getInventory().getItemInMainHand();
        
        if (weapon == null || weapon.getType() == Material.AIR) return;
        if (!weapon.hasItemMeta()) return;
        
        ItemMeta meta = weapon.getItemMeta();
        if (!meta.hasLore()) return;
        
        List<String> lore = meta.getLore();
        
        // Vampire - Life steal
        if (hasEnchant(lore, "Vampire")) {
            int level = getEnchantLevel(lore, "Vampire");
            double healAmount = level * 0.5;
            player.setHealth(Math.min(player.getHealth() + healAmount, player.getMaxHealth()));
            player.sendMessage("§c❤ +" + healAmount + " HP");
        }
        
        // Lightning - Chance to strike lightning
        if (hasEnchant(lore, "Foudre") && random.nextDouble() < 0.15) {
            event.getEntity().getWorld().strikeLightningEffect(event.getEntity().getLocation());
            event.setDamage(event.getDamage() * 1.5);
            player.sendMessage("§e⚡ Foudre déclenchée!");
        }
        
        // Poison - Apply poison effect
        if (hasEnchant(lore, "Poison") && event.getEntity() instanceof LivingEntity) {
            int level = getEnchantLevel(lore, "Poison");
            ((LivingEntity) event.getEntity()).addPotionEffect(
                new PotionEffect(PotionEffectType.POISON, 100, level - 1)
            );
        }
        
        // Freeze - Slow effect
        if (hasEnchant(lore, "Gel") && event.getEntity() instanceof LivingEntity) {
            int level = getEnchantLevel(lore, "Gel");
            ((LivingEntity) event.getEntity()).addPotionEffect(
                new PotionEffect(PotionEffectType.SLOWNESS, 60, level)
            );
            ((LivingEntity) event.getEntity()).addPotionEffect(
                new PotionEffect(PotionEffectType.MINING_FATIGUE, 60, level - 1)
            );
        }
        
        // Execute - Extra damage to low HP enemies
        if (hasEnchant(lore, "Exécution") && event.getEntity() instanceof LivingEntity) {
            LivingEntity target = (LivingEntity) event.getEntity();
            double healthPercent = target.getHealth() / target.getMaxHealth();
            if (healthPercent < 0.3) {
                event.setDamage(event.getDamage() * 2.0);
                player.sendMessage("§4☠ EXÉCUTION!");
            }
        }
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack tool = player.getInventory().getItemInMainHand();
        
        if (tool == null || !tool.hasItemMeta()) return;
        
        ItemMeta meta = tool.getItemMeta();
        if (!meta.hasLore()) return;
        
        List<String> lore = meta.getLore();
        
        // Explosive - Break blocks in area
        if (hasEnchant(lore, "Explosif") && random.nextDouble() < 0.2) {
            event.getBlock().getWorld().createExplosion(
                event.getBlock().getLocation(), 2.0f, false, false
            );
            player.sendMessage("§c💥 Explosion déclenchée!");
        }
        
        // Auto-Smelt
        if (hasEnchant(lore, "Auto-Fonte")) {
            Material type = event.getBlock().getType();
            ItemStack drop = null;
            
            switch (type) {
                case IRON_ORE:
                case DEEPSLATE_IRON_ORE:
                    drop = new ItemStack(Material.IRON_INGOT);
                    break;
                case GOLD_ORE:
                case DEEPSLATE_GOLD_ORE:
                    drop = new ItemStack(Material.GOLD_INGOT);
                    break;
                case COPPER_ORE:
                case DEEPSLATE_COPPER_ORE:
                    drop = new ItemStack(Material.COPPER_INGOT);
                    break;
                case ANCIENT_DEBRIS:
                    drop = new ItemStack(Material.NETHERITE_SCRAP);
                    break;
            }
            
            if (drop != null) {
                event.setDropItems(false);
                event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), drop);
                player.sendMessage("§6🔥 Auto-Fonte activée!");
            }
        }
        
        // Vein Miner - Mine connected ores
        if (hasEnchant(lore, "Veine") && isOre(event.getBlock().getType())) {
            int level = getEnchantLevel(lore, "Veine");
            int maxBlocks = level * 3;
            veinMine(event.getBlock(), event.getBlock().getType(), player, maxBlocks, 0);
        }
    }
    
    private void veinMine(org.bukkit.block.Block block, Material type, Player player, int max, int count) {
        if (count >= max) return;
        
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    
                    org.bukkit.block.Block nearby = block.getRelative(x, y, z);
                    if (nearby.getType() == type) {
                        nearby.breakNaturally(player.getInventory().getItemInMainHand());
                        veinMine(nearby, type, player, max, count + 1);
                    }
                }
            }
        }
    }
    
    private boolean isOre(Material type) {
        return type.toString().contains("_ORE") || type == Material.ANCIENT_DEBRIS;
    }
    
    private boolean hasEnchant(List<String> lore, String enchantName) {
        for (String line : lore) {
            if (line.contains(enchantName)) return true;
        }
        return false;
    }
    
    private int getEnchantLevel(List<String> lore, String enchantName) {
        for (String line : lore) {
            if (line.contains(enchantName)) {
                if (line.contains("I")) return 1;
                if (line.contains("II")) return 2;
                if (line.contains("III")) return 3;
                if (line.contains("IV")) return 4;
                if (line.contains("V")) return 5;
            }
        }
        return 1;
    }
}
