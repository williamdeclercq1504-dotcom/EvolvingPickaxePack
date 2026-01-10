package com.williamdeclercq.evolvingpickaxe.commands;

import com.williamdeclercq.evolvingpickaxe.EvolvingPickaxePlugin;
import com.williamdeclercq.evolvingpickaxe.managers.PickaxeManager;
import com.williamdeclercq.evolvingpickaxe.models.EvolvingPickaxe;
import com.williamdeclercq.evolvingpickaxe.models.PickaxeAbility;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class PickaxeCommand implements CommandExecutor {
    
    private final EvolvingPickaxePlugin plugin;
    private final PickaxeManager pickaxeManager;
    
    public PickaxeCommand(EvolvingPickaxePlugin plugin, PickaxeManager pickaxeManager) {
        this.plugin = plugin;
        this.pickaxeManager = pickaxeManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cThis command can only be used by players!");
            return true;
        }
        
        Player player = (Player) sender;
        ItemStack item = player.getInventory().getItemInMainHand();
        
        if (!pickaxeManager.isEvolvingPickaxe(item)) {
            player.sendMessage("§cYou must be holding an Evolving Pickaxe!");
            return true;
        }
        
        EvolvingPickaxe pickaxe = pickaxeManager.getPickaxeData(item);
        if (pickaxe == null) {
            player.sendMessage("§cError: Invalid pickaxe data!");
            return true;
        }
        
        // Display pickaxe stats
        player.sendMessage("§6§m                                    ");
        player.sendMessage("§6§l⛏ Evolving Pickaxe Stats");
        player.sendMessage("");
        player.sendMessage("§7Level: §e" + pickaxe.getLevel());
        player.sendMessage("§7Experience: §b" + pickaxe.getExperience() + "§7/§b" + pickaxe.getExperienceForNextLevel());
        player.sendMessage("");
        player.sendMessage("§7Total Blocks Mined: §e" + pickaxe.getStat("blocks_mined"));
        player.sendMessage("");
        
        if (pickaxe.getUnlockedAbilities().isEmpty()) {
            player.sendMessage("§7No abilities unlocked yet.");
            player.sendMessage("§7Keep mining to level up!");
        } else {
            player.sendMessage("§6Unlocked Abilities:");
            for (PickaxeAbility ability : pickaxe.getUnlockedAbilities()) {
                String active = ability == pickaxe.getActiveAbility() ? " §a(Active)" : "";
                player.sendMessage("§8• §e" + ability.getName() + active);
                player.sendMessage("§8  §7" + ability.getDescription());
            }
        }
        
        player.sendMessage("");
        
        // Show next ability
        for (PickaxeAbility ability : PickaxeAbility.values()) {
            if (!pickaxe.hasAbility(ability)) {
                int levelsNeeded = ability.getLevelRequired() - pickaxe.getLevel();
                if (levelsNeeded > 0) {
                    player.sendMessage("§7Next Ability: §6" + ability.getName() + " §8(Level " + ability.getLevelRequired() + ")");
                    player.sendMessage("§8  §7" + ability.getDescription());
                    player.sendMessage("§8  §7" + levelsNeeded + " more levels needed");
                } else {
                    player.sendMessage("§a✓ Ready to unlock: §6" + ability.getName());
                    player.sendMessage("§8  §7Mine any block to unlock!");
                }
                break;
            }
        }
        
        player.sendMessage("§6§m                                    ");
        
        return true;
    }
}
