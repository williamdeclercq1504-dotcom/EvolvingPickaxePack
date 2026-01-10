package com.williamdeclercq.evolvingpickaxe.models;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;

public enum PickaxeAbility {
    
    AUTO_SMELT(5, "Auto-Smelt", "Automatically smelts ores when mined", Particle.FLAME, Sound.BLOCK_FURNACE_FIRE_CRACKLE),
    VEIN_MINER(10, "Vein Miner", "Mines entire ore veins at once (max 32 blocks)", Particle.CRIT, Sound.BLOCK_STONE_BREAK),
    FORTUNE_BOOST(15, "Fortune Boost", "Increases fortune level by 1", Particle.ENCHANT, Sound.BLOCK_ENCHANTMENT_TABLE_USE),
    HASTE(20, "Eternal Haste", "Grants permanent Haste II while holding", Particle.HAPPY_VILLAGER, Sound.ENTITY_PLAYER_LEVELUP),
    NIGHT_VISION(25, "Cave Vision", "Grants Night Vision while holding", Particle.GLOW, Sound.ENTITY_GLOW_SQUID_AMBIENT),
    TREASURE_HUNTER(30, "Treasure Hunter", "Chance to find rare items when mining", Particle.TOTEM_OF_UNDYING, Sound.ENTITY_PLAYER_LEVELUP),
    UNBREAKING(35, "Reinforced", "Pickaxe never loses durability", Particle.ENCHANTED_HIT, Sound.BLOCK_ANVIL_USE),
    EXPLOSIVE_MINING(40, "Explosive Mining", "3x3x3 area mining (costs more durability)", Particle.EXPLOSION, Sound.ENTITY_GENERIC_EXPLODE),
    EFFICIENCY_MASTER(45, "Efficiency Master", "Mines instantly (Efficiency X equivalent)", Particle.FLASH, Sound.ENTITY_LIGHTNING_BOLT_THUNDER),
    ORE_VISION(50, "Ore Vision", "Highlights nearby ores through walls", Particle.END_ROD, Sound.BLOCK_BEACON_ACTIVATE);
    
    private final int levelRequired;
    private final String name;
    private final String description;
    private final Particle particle;
    private final Sound sound;
    
    PickaxeAbility(int levelRequired, String name, String description, Particle particle, Sound sound) {
        this.levelRequired = levelRequired;
        this.name = name;
        this.description = description;
        this.particle = particle;
        this.sound = sound;
    }
    
    public int getLevelRequired() {
        return levelRequired;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public Particle getParticle() {
        return particle;
    }
    
    public Sound getSound() {
        return sound;
    }
    
    public boolean isOre(Material material) {
        return material.name().contains("_ORE") || 
               material == Material.ANCIENT_DEBRIS ||
               material == Material.NETHER_QUARTZ_ORE;
    }
}
