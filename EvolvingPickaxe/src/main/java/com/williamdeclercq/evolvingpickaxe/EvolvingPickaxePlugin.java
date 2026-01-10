package com.williamdeclercq.evolvingpickaxe;

import org.bukkit.plugin.java.JavaPlugin;
import com.williamdeclercq.evolvingpickaxe.commands.PickaxeCommand;
import com.williamdeclercq.evolvingpickaxe.commands.GivePickaxeCommand;
import com.williamdeclercq.evolvingpickaxe.listeners.PickaxeListener;
import com.williamdeclercq.evolvingpickaxe.managers.PickaxeManager;

public class EvolvingPickaxePlugin extends JavaPlugin {
    
    private PickaxeManager pickaxeManager;
    
    @Override
    public void onEnable() {
        // Initialize managers
        this.pickaxeManager = new PickaxeManager(this);
        
        // Register commands
        getCommand("pickaxe").setExecutor(new PickaxeCommand(this, pickaxeManager));
        getCommand("givepickaxe").setExecutor(new GivePickaxeCommand(this, pickaxeManager));
        
        // Register listeners
        getServer().getPluginManager().registerEvents(new PickaxeListener(this, pickaxeManager), this);
        
        // Save default config
        saveDefaultConfig();
        
        getLogger().info("EvolvingPickaxe plugin enabled! Version 1.0.0");
    }
    
    @Override
    public void onDisable() {
        // Save all pickaxe data
        if (pickaxeManager != null) {
            pickaxeManager.saveAll();
        }
        
        getLogger().info("EvolvingPickaxe plugin disabled!");
    }
    
    public PickaxeManager getPickaxeManager() {
        return pickaxeManager;
    }
}
