package com.williamdeclercq.customcrates;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Arrays;
import java.util.Random;

public class CustomCratesPlugin extends JavaPlugin implements Listener {
    
    private Random random = new Random();
    
    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("CustomCrates plugin enabled!");
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cSeuls les joueurs peuvent utiliser cette commande!");
            return true;
        }
        
        Player player = (Player) sender;
        
        if (command.getName().equalsIgnoreCase("crate")) {
            if (args.length == 0) {
                player.sendMessage("§c§l[Crates] §7Utilise: /crate <common|rare|epic|legendary>");
                return true;
            }
            
            ItemStack crate = null;
            String type = args[0].toLowerCase();
            
            switch (type) {
                case "common":
                    crate = createCrate("§fCaisse Commune", Material.CHEST, "§7Contient des objets communs");
                    break;
                case "rare":
                    crate = createCrate("§9Caisse Rare", Material.ENDER_CHEST, "§7Contient des objets rares");
                    break;
                case "epic":
                    crate = createCrate("§5Caisse Épique", Material.BARREL, "§7Contient des objets épiques");
                    break;
                case "legendary":
                    crate = createCrate("§6Caisse Légendaire", Material.SHULKER_BOX, "§7Contient des objets légendaires");
                    break;
                default:
                    player.sendMessage("§c§l[Crates] §7Type invalide!");
                    return true;
            }
            
            player.getInventory().addItem(crate);
            player.sendMessage("§a§l[Crates] §7Tu as reçu une caisse!");
            return true;
        } else if (command.getName().equalsIgnoreCase("key")) {
            ItemStack key = createKey();
            player.getInventory().addItem(key);
            player.sendMessage("§a§l[Crates] §7Tu as reçu une clé!");
            return true;
        }
        
        return false;
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        
        ItemStack item = event.getItem();
        if (item == null || !item.hasItemMeta()) return;
        
        ItemMeta meta = item.getItemMeta();
        if (!meta.hasDisplayName()) return;
        
        String name = meta.getDisplayName();
        
        if (name.contains("Caisse")) {
            event.setCancelled(true);
            
            // Check for key
            if (!hasKey(player)) {
                player.sendMessage("§c§l[Crates] §7Tu as besoin d'une §e§lClé §7pour ouvrir cette caisse!");
                return;
            }
            
            // Remove key
            removeKey(player);
            
            // Remove crate
            item.setAmount(item.getAmount() - 1);
            
            // Open crate
            if (name.contains("Commune")) {
                openCommonCrate(player);
            } else if (name.contains("Rare")) {
                openRareCrate(player);
            } else if (name.contains("Épique")) {
                openEpicCrate(player);
            } else if (name.contains("Légendaire")) {
                openLegendaryCrate(player);
            }
        }
    }
    
    private ItemStack createCrate(String name, Material material, String lore) {
        ItemStack crate = new ItemStack(material);
        ItemMeta meta = crate.getItemMeta();
        meta.setDisplayName(name);
        meta.setLore(Arrays.asList(
            lore,
            "",
            "§eClique droit avec une clé pour ouvrir!"
        ));
        crate.setItemMeta(meta);
        return crate;
    }
    
    private ItemStack createKey() {
        ItemStack key = new ItemStack(Material.TRIPWIRE_HOOK);
        ItemMeta meta = key.getItemMeta();
        meta.setDisplayName("§e§lClé de Caisse");
        meta.setLore(Arrays.asList(
            "§7Utilise cette clé pour ouvrir",
            "§7n'importe quelle caisse!"
        ));
        key.setItemMeta(meta);
        return key;
    }
    
    private boolean hasKey(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                if (item.getItemMeta().getDisplayName().contains("Clé")) {
                    return true;
                }
            }
        }
        return false;
    }
    
    private void removeKey(Player player) {
        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                if (item.getItemMeta().getDisplayName().contains("Clé")) {
                    item.setAmount(item.getAmount() - 1);
                    return;
                }
            }
        }
    }
    
    private void openCommonCrate(Player player) {
        player.sendMessage("§f§l✦ CAISSE COMMUNE OUVERTE! ✦");
        player.playSound(player.getLocation(), Sound.BLOCK_CHEST_OPEN, 1.0f, 1.0f);
        
        player.getInventory().addItem(new ItemStack(Material.IRON_INGOT, 5 + random.nextInt(10)));
        player.getInventory().addItem(new ItemStack(Material.GOLD_INGOT, 2 + random.nextInt(5)));
        
        player.sendMessage("§7Tu as reçu: §fFer & Or");
    }
    
    private void openRareCrate(Player player) {
        player.sendMessage("§9§l✦ CAISSE RARE OUVERTE! ✦");
        player.playSound(player.getLocation(), Sound.BLOCK_ENDER_CHEST_OPEN, 1.0f, 1.0f);
        
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 3 + random.nextInt(5)));
        player.getInventory().addItem(new ItemStack(Material.EMERALD, 2 + random.nextInt(4)));
        player.getInventory().addItem(new ItemStack(Material.EXPERIENCE_BOTTLE, 10));
        
        player.sendMessage("§7Tu as reçu: §bDiamants, Émeraudes & XP");
    }
    
    private void openEpicCrate(Player player) {
        player.sendMessage("§5§l✦ CAISSE ÉPIQUE OUVERTE! ✦");
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.0f);
        
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 8));
        player.getInventory().addItem(new ItemStack(Material.ENCHANTED_GOLDEN_APPLE, 1));
        player.getInventory().addItem(new ItemStack(Material.ENCHANTED_BOOK, 2));
        
        player.sendMessage("§7Tu as reçu: §bDiamants, §6Pomme Enchantée §7& §dLivres Enchantés");
        player.getWorld().spawnParticle(org.bukkit.Particle.ENCHANT, player.getLocation(), 50, 0.5, 0.5, 0.5);
    }
    
    private void openLegendaryCrate(Player player) {
        player.sendMessage("§6§l✦✦✦ CAISSE LÉGENDAIRE OUVERTE! ✦✦✦");
        Bukkit.broadcastMessage("§6§l✦ " + player.getName() + " §7a ouvert une §6§lCaisse Légendaire§7!");
        
        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 1.0f);
        
        player.getInventory().addItem(new ItemStack(Material.NETHERITE_INGOT, 2));
        player.getInventory().addItem(new ItemStack(Material.DIAMOND, 16));
        player.getInventory().addItem(new ItemStack(Material.EMERALD, 12));
        player.getInventory().addItem(new ItemStack(Material.ELYTRA, 1));
        
        player.sendMessage("§7Tu as reçu: §dNetherite, §bDiamants, §aÉmeraudes §7& §5Élytres!");
        
        player.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, player.getLocation(), 100, 1, 1, 1);
    }
}
