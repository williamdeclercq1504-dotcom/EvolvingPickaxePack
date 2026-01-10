package com.williamdeclercq.questsystem.commands;

import com.williamdeclercq.questsystem.QuestSystemPlugin;
import com.williamdeclercq.questsystem.managers.QuestManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class QuestAdminCommand implements CommandExecutor {
    
    private final QuestSystemPlugin plugin;
    private final QuestManager questManager;
    
    public QuestAdminCommand(QuestSystemPlugin plugin, QuestManager questManager) {
        this.plugin = plugin;
        this.questManager = questManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("questsystem.admin")) {
            sender.sendMessage("§cYou don't have permission to use this command!");
            return true;
        }
        
        if (args.length == 0) {
            sender.sendMessage("§cUsage: /questadmin <reload|reset>");
            return true;
        }
        
        switch (args[0].toLowerCase()) {
            case "reload":
                plugin.reloadConfig();
                sender.sendMessage("§aQuest system configuration reloaded!");
                break;
            case "reset":
                sender.sendMessage("§aDaily quests will be reset on next cycle!");
                break;
            default:
                sender.sendMessage("§cUnknown subcommand: " + args[0]);
                break;
        }
        
        return true;
    }
}
