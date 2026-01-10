package com.williamdeclercq.playerprogression;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerProgressionPlugin extends JavaPlugin implements Listener {
    
    private final Map<UUID, PlayerSkills> playerSkills = new ConcurrentHashMap<>();
    
    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        saveDefaultConfig();
        getLogger().info("PlayerProgression plugin enabled! Version 1.0.0");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("PlayerProgression plugin disabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        PlayerSkills skills = playerSkills.computeIfAbsent(player.getUniqueId(), k -> new PlayerSkills());
        
        player.sendMessage("§6§m                                    ");
        player.sendMessage("§6§l⚔ Your Skills");
        player.sendMessage("");
        player.sendMessage("§e⛏ Mining: §7Level " + skills.miningLevel + " §8(§b" + skills.miningXP + "§7/§b" + skills.getXPNeeded(skills.miningLevel) + "§8)");
        player.sendMessage("§7  +§a" + (skills.miningLevel * 2) + "% §7mining speed");
        player.sendMessage("");
        player.sendMessage("§e⚔ Combat: §7Level " + skills.combatLevel + " §8(§b" + skills.combatXP + "§7/§b" + skills.getXPNeeded(skills.combatLevel) + "§8)");
        player.sendMessage("§7  +§a" + (skills.combatLevel * 5) + "% §7damage");
        player.sendMessage("");
        player.sendMessage("§e✈ Exploration: §7Level " + skills.explorationLevel + " §8(§b" + skills.explorationXP + "§7/§b" + skills.getXPNeeded(skills.explorationLevel) + "§8)");
        player.sendMessage("§7  +§a" + (skills.explorationLevel) + "% §7speed");
        player.sendMessage("§6§m                                    ");
        
        return true;
    }
    
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        PlayerSkills skills = playerSkills.computeIfAbsent(player.getUniqueId(), k -> new PlayerSkills());
        
        int xp = 1;
        if (event.getBlock().getType().name().contains("_ORE")) xp = 5;
        if (event.getBlock().getType() == Material.ANCIENT_DEBRIS) xp = 20;
        
        skills.addMiningXP(xp);
        checkLevelUp(player, skills, SkillType.MINING);
        
        // Apply mining speed bonus
        if (skills.miningLevel > 0) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE, 100, skills.miningLevel / 10, false, false, false));
        }
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        if (event.getEntity().getKiller() == null) return;
        
        Player player = event.getEntity().getKiller();
        PlayerSkills skills = playerSkills.computeIfAbsent(player.getUniqueId(), k -> new PlayerSkills());
        
        int xp = 5;
        switch (event.getEntityType()) {
            case ZOMBIE, SKELETON, SPIDER -> xp = 5;
            case CREEPER, ENDERMAN -> xp = 10;
            case BLAZE, WITHER_SKELETON -> xp = 15;
            case ENDER_DRAGON, WITHER -> xp = 100;
        }
        
        skills.addCombatXP(xp);
        checkLevelUp(player, skills, SkillType.COMBAT);
    }
    
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() &&
            event.getFrom().getBlockZ() == event.getTo().getBlockZ()) return;
        
        Player player = event.getPlayer();
        PlayerSkills skills = playerSkills.computeIfAbsent(player.getUniqueId(), k -> new PlayerSkills());
        
        skills.addExplorationXP(1);
        if (skills.explorationXP % 100 == 0) {
            checkLevelUp(player, skills, SkillType.EXPLORATION);
        }
        
        // Apply speed bonus
        if (skills.explorationLevel > 0 && !player.hasPotionEffect(PotionEffectType.SPEED)) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 200, skills.explorationLevel / 20, false, false, false));
        }
    }
    
    private void checkLevelUp(Player player, PlayerSkills skills, SkillType type) {
        boolean leveledUp = false;
        String skillName = "";
        int newLevel = 0;
        
        switch (type) {
            case MINING:
                while (skills.miningXP >= skills.getXPNeeded(skills.miningLevel)) {
                    skills.miningXP -= skills.getXPNeeded(skills.miningLevel);
                    skills.miningLevel++;
                    leveledUp = true;
                }
                skillName = "Mining";
                newLevel = skills.miningLevel;
                break;
            case COMBAT:
                while (skills.combatXP >= skills.getXPNeeded(skills.combatLevel)) {
                    skills.combatXP -= skills.getXPNeeded(skills.combatLevel);
                    skills.combatLevel++;
                    leveledUp = true;
                }
                skillName = "Combat";
                newLevel = skills.combatLevel;
                break;
            case EXPLORATION:
                while (skills.explorationXP >= skills.getXPNeeded(skills.explorationLevel)) {
                    skills.explorationXP -= skills.getXPNeeded(skills.explorationLevel);
                    skills.explorationLevel++;
                    leveledUp = true;
                }
                skillName = "Exploration";
                newLevel = skills.explorationLevel;
                break;
        }
        
        if (leveledUp) {
            player.sendMessage("§6§l✦ SKILL UP! §r§e" + skillName + " §7is now level §e" + newLevel + "§7!");
            player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
            player.spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER, player.getLocation().add(0, 1, 0), 20, 0.5, 0.5, 0.5, 0);
        }
    }
    
    enum SkillType {
        MINING, COMBAT, EXPLORATION
    }
    
    class PlayerSkills {
        int miningLevel = 1;
        int miningXP = 0;
        int combatLevel = 1;
        int combatXP = 0;
        int explorationLevel = 1;
        int explorationXP = 0;
        
        void addMiningXP(int amount) {
            miningXP += amount;
        }
        
        void addCombatXP(int amount) {
            combatXP += amount;
        }
        
        void addExplorationXP(int amount) {
            explorationXP += amount;
        }
        
        int getXPNeeded(int level) {
            return 100 + (level * 50);
        }
    }
}
