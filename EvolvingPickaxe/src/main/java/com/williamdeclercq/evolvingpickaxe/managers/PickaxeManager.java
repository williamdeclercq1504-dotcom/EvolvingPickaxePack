package com.williamdeclercq.evolvingpickaxe.managers;

import com.williamdeclercq.evolvingpickaxe.EvolvingPickaxePlugin;
import com.williamdeclercq.evolvingpickaxe.models.EvolvingPickaxe;
import com.williamdeclercq.evolvingpickaxe.models.PickaxeAbility;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.*;

public class PickaxeManager {
    
    private final EvolvingPickaxePlugin plugin;
    private final Map<UUID, EvolvingPickaxe> pickaxeData;
    private final NamespacedKey pickaxeIdKey;
    
    public PickaxeManager(EvolvingPickaxePlugin plugin) {
        this.plugin = plugin;
        this.pickaxeData = new HashMap<>();
        this.pickaxeIdKey = new NamespacedKey(plugin, "pickaxe_id");
    }
    
    public ItemStack createEvolvingPickaxe() {
        ItemStack pickaxe = new ItemStack(Material.DIAMOND_PICKAXE);
        ItemMeta meta = pickaxe.getItemMeta();
        
        UUID pickaxeId = UUID.randomUUID();
        EvolvingPickaxe data = new EvolvingPickaxe(pickaxeId);
        pickaxeData.put(pickaxeId, data);
        
        // Set persistent data
        meta.getPersistentDataContainer().set(pickaxeIdKey, PersistentDataType.STRING, pickaxeId.toString());
        
        // Set custom model data
        meta.setCustomModelData(data.getCustomModelData());
        
        // Set initial enchantments
        meta.addEnchant(Enchantment.EFFICIENCY, 1, true);
        
        // Set lore
        updatePickaxeLore(meta, data);
        
        pickaxe.setItemMeta(meta);
        return pickaxe;
    }
    
    public boolean isEvolvingPickaxe(ItemStack item) {
        if (item == null || item.getType() != Material.DIAMOND_PICKAXE) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && meta.getPersistentDataContainer().has(pickaxeIdKey, PersistentDataType.STRING);
    }
    
    public EvolvingPickaxe getPickaxeData(ItemStack item) {
        if (!isEvolvingPickaxe(item)) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        String idString = meta.getPersistentDataContainer().get(pickaxeIdKey, PersistentDataType.STRING);
        UUID pickaxeId = UUID.fromString(idString);
        return pickaxeData.get(pickaxeId);
    }
    
    public void updatePickaxeItem(ItemStack item) {
        EvolvingPickaxe data = getPickaxeData(item);
        if (data == null) return;
        
        ItemMeta meta = item.getItemMeta();
        
        // Update custom model data
        meta.setCustomModelData(data.getCustomModelData());
        
        // Update enchantments based on level
        int efficiencyLevel = Math.min(5, 1 + (data.getLevel() / 5));
        meta.addEnchant(Enchantment.EFFICIENCY, efficiencyLevel, true);
        
        if (data.hasAbility(PickaxeAbility.FORTUNE_BOOST)) {
            int fortuneLevel = Math.min(3, 1 + (data.getLevel() / 15));
            meta.addEnchant(Enchantment.FORTUNE, fortuneLevel, true);
        }
        
        if (data.hasAbility(PickaxeAbility.UNBREAKING)) {
            meta.setUnbreakable(true);
        }
        
        // Update lore
        updatePickaxeLore(meta, data);
        
        item.setItemMeta(meta);
    }
    
    private void updatePickaxeLore(ItemMeta meta, EvolvingPickaxe data) {
        List<String> lore = new ArrayList<>();
        lore.add("§6✦ Evolving Pickaxe ✦");
        lore.add("");
        lore.add("§7Level: §e" + data.getLevel());
        lore.add("§7XP: §b" + data.getExperience() + "§7/§b" + data.getExperienceForNextLevel());
        
        // Progress bar
        int progress = (int) ((double) data.getExperience() / data.getExperienceForNextLevel() * 20);
        StringBuilder bar = new StringBuilder("§8[");
        for (int i = 0; i < 20; i++) {
            if (i < progress) {
                bar.append("§a■");
            } else {
                bar.append("§7■");
            }
        }
        bar.append("§8]");
        lore.add(bar.toString());
        
        lore.add("");
        lore.add("§7Blocks Mined: §e" + data.getStat("blocks_mined"));
        
        // Active abilities
        if (!data.getUnlockedAbilities().isEmpty()) {
            lore.add("");
            lore.add("§6Unlocked Abilities:");
            for (PickaxeAbility ability : data.getUnlockedAbilities()) {
                String activeMarker = ability == data.getActiveAbility() ? " §a✓" : "";
                lore.add("§8• §e" + ability.getName() + activeMarker);
            }
        }
        
        // Next ability
        for (PickaxeAbility ability : PickaxeAbility.values()) {
            if (!data.hasAbility(ability) && data.getLevel() < ability.getLevelRequired()) {
                lore.add("");
                lore.add("§7Next Ability (Lvl " + ability.getLevelRequired() + "):");
                lore.add("§8• §6" + ability.getName());
                lore.add("§8  " + ability.getDescription());
                break;
            }
        }
        
        meta.setDisplayName("§6⛏ §lEvolving Pickaxe §8[§e" + data.getLevel() + "§8]");
        meta.setLore(lore);
    }
    
    public void addExperience(ItemStack item, Player player, int amount) {
        EvolvingPickaxe data = getPickaxeData(item);
        if (data == null) return;
        
        int oldLevel = data.getLevel();
        data.addExperience(amount);
        
        // Check for level up
        if (data.getLevel() > oldLevel) {
            onLevelUp(player, data, oldLevel);
        }
        
        updatePickaxeItem(item);
    }
    
    private void onLevelUp(Player player, EvolvingPickaxe data, int oldLevel) {
        player.sendMessage("§6§l⛏ LEVEL UP! §r§7Your pickaxe is now level §e" + data.getLevel() + "§7!");
        player.playSound(player.getLocation(), org.bukkit.Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.5f);
        player.spawnParticle(org.bukkit.Particle.FIREWORK, player.getLocation().add(0, 1, 0), 50, 0.5, 0.5, 0.5, 0.1);
        
        // Check for new abilities
        for (PickaxeAbility ability : PickaxeAbility.values()) {
            if (data.getLevel() >= ability.getLevelRequired() && !data.hasAbility(ability)) {
                data.unlockAbility(ability);
                player.sendMessage("§6§l✦ NEW ABILITY UNLOCKED! §r§e" + ability.getName());
                player.sendMessage("§7" + ability.getDescription());
                player.playSound(player.getLocation(), ability.getSound(), 1.0f, 1.0f);
                player.spawnParticle(ability.getParticle(), player.getLocation().add(0, 1, 0), 30, 0.3, 0.3, 0.3, 0.1);
            }
        }
    }
    
    public void saveAll() {
        // In a real implementation, save to database or files
        plugin.getLogger().info("Saved " + pickaxeData.size() + " evolving pickaxes");
    }
}
