package com.williamdeclercq.bountyhunter;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BountyHunterPlugin extends JavaPlugin implements Listener {
    
    private Map<UUID, Integer> bounties = new HashMap<>();
    private Map<UUID, UUID> bountyIssuers = new HashMap<>();
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("BountyHunter plugin enabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("bounty")) {
            if (args.length == 0) {
                showBounties(player);
                return true;
            }
            
            if (args.length < 2) {
                player.sendMessage("§c§l[Bounty] §7Utilise: /bounty <joueur> <montant>");
                return true;
            }
            
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                player.sendMessage("§c§l[Bounty] §7Joueur introuvable!");
                return true;
            }
            
            if (target.equals(player)) {
                player.sendMessage("§c§l[Bounty] §7Tu ne peux pas mettre une prime sur toi-même!");
                return true;
            }
            
            int amount;
            try {
                amount = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage("§c§l[Bounty] §7Montant invalide!");
                return true;
            }
            
            if (amount < 100) {
                player.sendMessage("§c§l[Bounty] §7Le montant minimum est 100$!");
                return true;
            }
            
            // Check if player has enough diamonds (simulate economy)
            if (!hasEnoughDiamonds(player, amount / 100)) {
                player.sendMessage("§c§l[Bounty] §7Tu n'as pas assez de diamants! (" + (amount/100) + " requis)");
                return true;
            }
            
            // Take diamonds
            removeDiamonds(player, amount / 100);
            
            // Add bounty
            UUID targetUUID = target.getUniqueId();
            int currentBounty = bounties.getOrDefault(targetUUID, 0);
            bounties.put(targetUUID, currentBounty + amount);
            bountyIssuers.put(targetUUID, player.getUniqueId());
            
            player.sendMessage("§a§l[Bounty] §7Prime de §e" + amount + "$ §7placée sur §c" + target.getName() + "§7!");
            Bukkit.broadcastMessage("§c§l[Bounty] §6" + player.getName() + " §7a placé une prime de §e" + amount + "$ §7sur §c" + target.getName() + "§7!");
            
            target.sendMessage("§c§l⚠ ATTENTION! Une prime a été placée sur ta tête!");
            return true;
        }
        
        return false;
    }
    
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        
        UUID victimUUID = victim.getUniqueId();
        
        if (killer != null && bounties.containsKey(victimUUID)) {
            int bountyAmount = bounties.get(victimUUID);
            bounties.remove(victimUUID);
            bountyIssuers.remove(victimUUID);
            
            // Give reward
            int diamondReward = bountyAmount / 100;
            killer.getInventory().addItem(new ItemStack(Material.DIAMOND, diamondReward));
            killer.getInventory().addItem(new ItemStack(Material.EMERALD, diamondReward / 2));
            
            killer.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
            killer.sendMessage("§6§l  PRIME RÉCLAMÉE!");
            killer.sendMessage("");
            killer.sendMessage("§7Tu as tué §c" + victim.getName());
            killer.sendMessage("§7Récompense: §b" + diamondReward + " Diamants §7+ §a" + (diamondReward/2) + " Émeraudes");
            killer.sendMessage("§a§l━━━━━━━━━━━━━━━━━━━━━━");
            
            killer.playSound(killer.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
            killer.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, killer.getLocation(), 50, 0.5, 0.5, 0.5);
            
            Bukkit.broadcastMessage("§6§l[Bounty] " + killer.getName() + " §7a réclamé la prime de §e" + bountyAmount + "$ §7sur §c" + victim.getName() + "§7!");
        }
    }
    
    private void showBounties(Player player) {
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━━━");
        player.sendMessage("§6§l    PRIMES ACTIVES");
        player.sendMessage("");
        
        if (bounties.isEmpty()) {
            player.sendMessage("§7Aucune prime active actuellement!");
        } else {
            for (Map.Entry<UUID, Integer> entry : bounties.entrySet()) {
                Player target = Bukkit.getPlayer(entry.getKey());
                if (target != null) {
                    player.sendMessage("§c☠ " + target.getName() + " §7- §e" + entry.getValue() + "$");
                }
            }
        }
        
        player.sendMessage("");
        player.sendMessage("§7Utilise §e/bounty <joueur> <montant> §7pour placer une prime");
        player.sendMessage("§c§l━━━━━━━━━━━━━━━━━━━━━━━━");
    }
    
    private boolean hasEnoughDiamonds(Player player, int amount) {
        int count = 0;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.DIAMOND) {
                count += item.getAmount();
            }
        }
        return count >= amount;
    }
    
    private void removeDiamonds(Player player, int amount) {
        int remaining = amount;
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.DIAMOND) {
                int itemAmount = item.getAmount();
                if (itemAmount <= remaining) {
                    remaining -= itemAmount;
                    item.setAmount(0);
                } else {
                    item.setAmount(itemAmount - remaining);
                    remaining = 0;
                }
                if (remaining == 0) break;
            }
        }
    }
}
