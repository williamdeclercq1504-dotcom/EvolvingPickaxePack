package com.williamdeclercq.evolvingpickaxe.listeners;

import com.williamdeclercq.evolvingpickaxe.EvolvingPickaxePlugin;
import com.williamdeclercq.evolvingpickaxe.managers.PickaxeManager;
import com.williamdeclercq.evolvingpickaxe.models.EvolvingPickaxe;
import com.williamdeclercq.evolvingpickaxe.models.PickaxeAbility;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class PickaxeListener implements Listener {
    
    private final EvolvingPickaxePlugin plugin;
    private final PickaxeManager pickaxeManager;
    private final Map<UUID, Long> oreVisionCooldown;
    
    public PickaxeListener(EvolvingPickaxePlugin plugin, PickaxeManager pickaxeManager) {
        this.plugin = plugin;
        this.pickaxeManager = pickaxeManager;
        this.oreVisionCooldown = new HashMap<>();
        
        // Start ore vision task
        startOreVisionTask();
    }
    
    @EventHandler(priority = EventPriority.HIGH)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        if (!pickaxeManager.isEvolvingPickaxe(item)) {
            return;
        }
        
        EvolvingPickaxe pickaxe = pickaxeManager.getPickaxeData(item);
        if (pickaxe == null) return;
        
        Block block = event.getBlock();
        Material blockType = block.getType();
        
        // Calculate XP gain
        int xpGain = calculateXP(blockType);
        if (xpGain > 0) {
            pickaxeManager.addExperience(item, player, xpGain);
            pickaxe.incrementStat("blocks_mined", 1);
            
            // Visual feedback
            player.spawnParticle(Particle.HAPPY_VILLAGER, block.getLocation().add(0.5, 0.5, 0.5), 3, 0.2, 0.2, 0.2, 0);
        }
        
        // Handle abilities
        handleAutoSmelt(event, pickaxe, blockType);
        handleVeinMiner(event, pickaxe, block);
        handleTreasureHunter(event, pickaxe, player, block);
        handleExplosiveMining(event, pickaxe, player, block);
    }
    
    private int calculateXP(Material material) {
        // Different blocks give different XP
        if (material == Material.ANCIENT_DEBRIS) return 50;
        if (material == Material.DIAMOND_ORE || material == Material.DEEPSLATE_DIAMOND_ORE) return 25;
        if (material == Material.EMERALD_ORE || material == Material.DEEPSLATE_EMERALD_ORE) return 30;
        if (material == Material.GOLD_ORE || material == Material.DEEPSLATE_GOLD_ORE || material == Material.NETHER_GOLD_ORE) return 15;
        if (material == Material.LAPIS_ORE || material == Material.DEEPSLATE_LAPIS_ORE) return 10;
        if (material == Material.REDSTONE_ORE || material == Material.DEEPSLATE_REDSTONE_ORE) return 8;
        if (material == Material.IRON_ORE || material == Material.DEEPSLATE_IRON_ORE) return 12;
        if (material == Material.COPPER_ORE || material == Material.DEEPSLATE_COPPER_ORE) return 6;
        if (material == Material.COAL_ORE || material == Material.DEEPSLATE_COAL_ORE) return 5;
        if (material == Material.NETHER_QUARTZ_ORE) return 8;
        if (material == Material.STONE || material == Material.DEEPSLATE) return 1;
        if (material == Material.OBSIDIAN) return 10;
        return 0;
    }
    
    private void handleAutoSmelt(BlockBreakEvent event, EvolvingPickaxe pickaxe, Material blockType) {
        if (!pickaxe.hasAbility(PickaxeAbility.AUTO_SMELT)) return;
        
        Map<Material, Material> smeltMap = Map.of(
            Material.IRON_ORE, Material.IRON_INGOT,
            Material.DEEPSLATE_IRON_ORE, Material.IRON_INGOT,
            Material.GOLD_ORE, Material.GOLD_INGOT,
            Material.DEEPSLATE_GOLD_ORE, Material.GOLD_INGOT,
            Material.COPPER_ORE, Material.COPPER_INGOT,
            Material.DEEPSLATE_COPPER_ORE, Material.COPPER_INGOT,
            Material.ANCIENT_DEBRIS, Material.NETHERITE_SCRAP
        );
        
        if (smeltMap.containsKey(blockType)) {
            event.setDropItems(false);
            Block block = event.getBlock();
            block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(smeltMap.get(blockType)));
            block.getWorld().spawnParticle(Particle.FLAME, block.getLocation().add(0.5, 0.5, 0.5), 10, 0.2, 0.2, 0.2, 0.01);
            block.getWorld().playSound(block.getLocation(), Sound.BLOCK_FURNACE_FIRE_CRACKLE, 0.5f, 1.5f);
        }
    }
    
    private void handleVeinMiner(BlockBreakEvent event, EvolvingPickaxe pickaxe, Block block) {
        if (!pickaxe.hasAbility(PickaxeAbility.VEIN_MINER)) return;
        if (!isOre(block.getType())) return;
        
        Player player = event.getPlayer();
        if (!player.isSneaking()) return; // Only when sneaking
        
        Material targetType = block.getType();
        Set<Block> vein = findVein(block, targetType, new HashSet<>(), 32);
        
        if (vein.size() > 1) {
            player.playSound(player.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.5f, 1.5f);
            
            for (Block veinBlock : vein) {
                if (veinBlock.equals(block)) continue; // Already broken
                
                veinBlock.breakNaturally(player.getInventory().getItemInMainHand());
                veinBlock.getWorld().spawnParticle(Particle.CRIT, veinBlock.getLocation().add(0.5, 0.5, 0.5), 5, 0.2, 0.2, 0.2, 0);
            }
            
            player.sendMessage("§6⛏ Vein Miner: §e" + vein.size() + " blocks mined!");
        }
    }
    
    private Set<Block> findVein(Block start, Material type, Set<Block> found, int maxSize) {
        if (found.size() >= maxSize) return found;
        if (found.contains(start)) return found;
        if (start.getType() != type) return found;
        
        found.add(start);
        
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    Block relative = start.getRelative(x, y, z);
                    if (relative.getType() == type && !found.contains(relative)) {
                        findVein(relative, type, found, maxSize);
                    }
                }
            }
        }
        
        return found;
    }
    
    private void handleTreasureHunter(BlockBreakEvent event, EvolvingPickaxe pickaxe, Player player, Block block) {
        if (!pickaxe.hasAbility(PickaxeAbility.TREASURE_HUNTER)) return;
        
        // 5% chance to find treasure
        if (Math.random() > 0.05) return;
        
        Material[] treasures = {
            Material.DIAMOND, Material.EMERALD, Material.GOLD_INGOT, 
            Material.ENCHANTED_BOOK, Material.EXPERIENCE_BOTTLE,
            Material.NETHERITE_SCRAP, Material.ANCIENT_DEBRIS
        };
        
        Material treasure = treasures[new Random().nextInt(treasures.length)];
        block.getWorld().dropItemNaturally(block.getLocation(), new ItemStack(treasure));
        block.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, block.getLocation().add(0.5, 0.5, 0.5), 20, 0.3, 0.3, 0.3, 0.05);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 2.0f);
        player.sendMessage("§6✦ Treasure Found! §e" + formatMaterialName(treasure));
    }
    
    private void handleExplosiveMining(BlockBreakEvent event, EvolvingPickaxe pickaxe, Player player, Block block) {
        if (!pickaxe.hasAbility(PickaxeAbility.EXPLOSIVE_MINING)) return;
        if (!player.isSneaking() || isOre(block.getType())) return; // Don't waste ores
        
        // Mine 3x3x3 area
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    Block relative = block.getRelative(x, y, z);
                    if (relative.getType().isBlock() && relative.getType() != Material.BEDROCK) {
                        relative.breakNaturally(player.getInventory().getItemInMainHand());
                    }
                }
            }
        }
        
        block.getWorld().spawnParticle(Particle.EXPLOSION, block.getLocation().add(0.5, 0.5, 0.5), 1);
        block.getWorld().playSound(block.getLocation(), Sound.ENTITY_GENERIC_EXPLODE, 0.7f, 1.0f);
    }
    
    @EventHandler
    public void onItemHeld(PlayerItemHeldEvent event) {
        Player player = event.getPlayer();
        ItemStack newItem = player.getInventory().getItem(event.getNewSlot());
        ItemStack oldItem = player.getInventory().getItem(event.getPreviousSlot());
        
        // Remove effects from old item
        if (pickaxeManager.isEvolvingPickaxe(oldItem)) {
            player.removePotionEffect(PotionEffectType.HASTE);
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
        
        // Apply effects from new item
        if (pickaxeManager.isEvolvingPickaxe(newItem)) {
            EvolvingPickaxe pickaxe = pickaxeManager.getPickaxeData(newItem);
            if (pickaxe != null) {
                if (pickaxe.hasAbility(PickaxeAbility.HASTE)) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, Integer.MAX_VALUE, 1, false, false, true));
                }
                if (pickaxe.hasAbility(PickaxeAbility.NIGHT_VISION)) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false, true));
                }
            }
        }
    }
    
    private void startOreVisionTask() {
        plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                ItemStack item = player.getInventory().getItemInMainHand();
                if (!pickaxeManager.isEvolvingPickaxe(item)) continue;
                
                EvolvingPickaxe pickaxe = pickaxeManager.getPickaxeData(item);
                if (pickaxe != null && pickaxe.hasAbility(PickaxeAbility.ORE_VISION)) {
                    highlightNearbyOres(player);
                }
            }
        }, 0L, 20L); // Every second
    }
    
    private void highlightNearbyOres(Player player) {
        Location loc = player.getLocation();
        int radius = 16;
        
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    Block block = loc.getBlock().getRelative(x, y, z);
                    if (isOre(block.getType())) {
                        player.spawnParticle(Particle.END_ROD, block.getLocation().add(0.5, 0.5, 0.5), 1, 0.1, 0.1, 0.1, 0);
                    }
                }
            }
        }
    }
    
    private boolean isOre(Material material) {
        return material.name().contains("_ORE") || material == Material.ANCIENT_DEBRIS;
    }
    
    private String formatMaterialName(Material material) {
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
}
