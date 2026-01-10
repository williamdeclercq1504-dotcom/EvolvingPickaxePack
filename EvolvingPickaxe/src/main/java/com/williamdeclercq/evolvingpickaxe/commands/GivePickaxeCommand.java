package com.williamdeclercq.evolvingpickaxe.commands;

import com.williamdeclercq.evolvingpickaxe.EvolvingPickaxePlugin;
import com.williamdeclercq.evolvingpickaxe.managers.PickaxeManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class GivePickaxeCommand implements CommandExecutor {
    
    private final EvolvingPickaxePlugin plugin;
    private final PickaxeManager pickaxeManager;
    
    public GivePickaxeCommand(EvolvingPickaxePlugin plugin, PickaxeManager pickaxeManager) {
        this.plugin = plugin;
        this.pickaxeManager = pickaxeManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("evolvingpickaxe.give")) {
            sender.sendMessage("§cYou don't have permission to use this command!");
            return true;
        }
        
        Player target;
        
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("§cYou must specify a player name from console!");
                return true;
            }
            target = (Player) sender;
        } else {
            target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                sender.sendMessage("§cPlayer not found: " + args[0]);
                return true;
            }
        }
        
        ItemStack pickaxe = pickaxeManager.createEvolvingPickaxe();
        target.getInventory().addItem(pickaxe);
        
        target.sendMessage("§6§l⛏ You received an Evolving Pickaxe!");
        target.sendMessage("§7Start mining to gain experience and unlock abilities!");
        
        if (!target.equals(sender)) {
            sender.sendMessage("§aGave an Evolving Pickaxe to " + target.getName());
        }
        
        return true;
    }
}
