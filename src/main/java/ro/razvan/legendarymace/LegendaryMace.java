package ro.razvan.legendarymace;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

public final class LegendaryMace extends JavaPlugin implements Listener, TabExecutor {
    private NamespacedKey maceKey;
    private String selectedEffect = "RANDOM";
    private boolean effectsEnabled = true;
    private final Random random = new Random();
    private static final String MENU_TITLE = ChatColor.DARK_GRAY + "LegendaryMace Effects";

    @Override
    public void onEnable() {
        saveDefaultConfig();
        maceKey = new NamespacedKey(this, "legendary_mace");
        selectedEffect = getConfig().getString("default-effect", "RANDOM").toUpperCase(Locale.ROOT);
        effectsEnabled = getConfig().getBoolean("enabled", true);
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("mace") != null) getCommand("mace").setExecutor(this);
        getLogger().info("LegendaryMace enabled!");
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private boolean isLegendary(ItemStack item) {
        if (item == null || item.getType() != Material.MACE || !item.hasItemMeta()) return false;
        Byte tag = item.getItemMeta().getPersistentDataContainer().get(maceKey, PersistentDataType.BYTE);
        return tag != null && tag == (byte) 1;
    }

    private ItemStack createMace() {
        ItemStack item = new ItemStack(Material.MACE);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color("&6&lLEGENDARY MACE"));
        meta.setLore(List.of(
            color("&7O arma straveche cu puteri legendare."),
            color("&c✦ &7Loveste pentru a declansa efecte!"),
            color("&8&oLegendaryMace")
        ));
        meta.getPersistentDataContainer().set(maceKey, PersistentDataType.BYTE, (byte) 1);
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player) || !(event.getEntity() instanceof LivingEntity target)) return;
        if (!isLegendary(player.getInventory().getItemInMainHand())) return;
        if (!effectsEnabled || !player.hasPermission("legendarymace.effects")) return;
        String effect = selectedEffect.equals("RANDOM")
            ? List.of("SONIC", "LIGHTNING", "SOUL").get(random.nextInt(3))
            : selectedEffect;
        switch (effect) {
            case "SONIC" -> {
                target.getWorld().spawnParticle(Particle.SONIC_BOOM, target.getLocation().add(0, 1, 0), 1);
                target.getWorld().playSound(target.getLocation(), Sound.ENTITY_WARDEN_SONIC_BOOM, 1.2f, 1.0f);
                target.damage(2.0, player);
            }
            case "LIGHTNING" -> {
                target.getWorld().strikeLightningEffect(target.getLocation());
                target.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, target.getLocation().add(0, 1, 0), 35, .6, .8, .6, .08);
                target.getWorld().playSound(target.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, .8f, 1.3f);
            }
            case "SOUL" -> {
                target.getWorld().spawnParticle(Particle.SOUL, target.getLocation().add(0, 1, 0), 45, .6, .8, .6, .04);
                target.getWorld().spawnParticle(Particle.SCULK_SOUL, target.getLocation().add(0, 1, 0), 20, .5, .5, .5, .03);
                target.getWorld().playSound(target.getLocation(), Sound.PARTICLE_SOUL_ESCAPE, 1f, .7f);
                Vector push = target.getLocation().toVector().subtract(player.getLocation().toVector()).normalize().multiply(.7).setY(.35);
                target.setVelocity(push);
            }
            default -> { }
        }
        player.getWorld().spawnParticle(Particle.CRIT, target.getLocation().add(0, 1, 0), 12, .35, .4, .35, .15);
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (!isLegendary(event.getItem())) return;
        if (event.getPlayer().isSneaking() && event.getAction().isRightClick()) {
            if (!event.getPlayer().hasPermission("legendarymace.gui")) {
                event.getPlayer().sendMessage(color("&cNu ai acces la meniu."));
                return;
            }
            openEffectsMenu(event.getPlayer());
        }
    }

    private void openEffectsMenu(Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, MENU_TITLE);
        inv.setItem(11, menuItem(Material.ECHO_SHARD, "&b&lSONIC BOOM", "&7Explozie de energie Warden"));
        inv.setItem(13, menuItem(Material.LIGHTNING_ROD, "&e&lTHUNDER", "&7Fulger si particule electrice"));
        inv.setItem(15, menuItem(Material.SOUL_LANTERN, "&5&lDARK SOUL", "&7Suflete si recul magic"));
        inv.setItem(22, menuItem(Material.NETHER_STAR, "&6&lRANDOM", "&7Efect aleator la fiecare lovitura"));
        player.openInventory(inv);
    }

    private ItemStack menuItem(Material material, String name, String lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(color(name));
        meta.setLore(List.of(color(lore), color("&8Click pentru selectare")));
        item.setItemMeta(meta);
        return item;
    }

    @EventHandler
    public void onMenuClick(InventoryClickEvent event) {
        if (!MENU_TITLE.equals(event.getView().getTitle())) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player) || event.getCurrentItem() == null) return;
        String effect = switch (event.getRawSlot()) {
            case 11 -> "SONIC";
            case 13 -> "LIGHTNING";
            case 15 -> "SOUL";
            case 22 -> "RANDOM";
            default -> null;
        };
        if (effect != null) {
            selectedEffect = effect;
            player.sendMessage(color("&6[LegendaryMace] &aEfect selectat: &e" + effect));
            player.closeInventory();
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(color("&6&lLegendaryMace &7- Comenzi"));
            sender.sendMessage(color("&e/mace give <player> &7- ofera arma"));
            sender.sendMessage(color("&e/mace effects &7- deschide meniul"));
            sender.sendMessage(color("&e/mace seteffect <sonic|lightning|soul|random>"));
            sender.sendMessage(color("&e/mace toggle &7- activeaza/dezactiveaza efectele"));
            sender.sendMessage(color("&e/mace reload &7- reincarca configuratia"));
            return true;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "give" -> {
                if (!sender.hasPermission("legendarymace.give")) return noPermission(sender);
                if (args.length < 2) { sender.sendMessage(color("&cFolosire: /mace give <player>")); return true; }
                Player target = Bukkit.getPlayerExact(args[1]);
                if (target == null) { sender.sendMessage(color("&cJucatorul nu este online.")); return true; }
                target.getInventory().addItem(createMace());
                target.sendMessage(color("&6Ai primit &lLEGENDARY MACE&6!"));
                sender.sendMessage(color("&aMace oferit lui " + target.getName()));
            }
            case "effects" -> {
                if (!(sender instanceof Player player)) { sender.sendMessage("Doar jucatorii pot folosi meniul."); return true; }
                if (!player.hasPermission("legendarymace.gui")) return noPermission(sender);
                openEffectsMenu(player);
            }
            case "seteffect" -> {
                if (!sender.hasPermission("legendarymace.admin")) return noPermission(sender);
                if (args.length < 2) { sender.sendMessage(color("&cFolosire: /mace seteffect <sonic|lightning|soul|random>")); return true; }
                String effect = args[1].toUpperCase(Locale.ROOT);
                if (!List.of("SONIC", "LIGHTNING", "SOUL", "RANDOM").contains(effect)) { sender.sendMessage(color("&cEfect invalid.")); return true; }
                selectedEffect = effect;
                sender.sendMessage(color("&aEfect setat: &e" + effect));
            }
            case "random" -> {
                if (!sender.hasPermission("legendarymace.admin")) return noPermission(sender);
                selectedEffect = "RANDOM";
                sender.sendMessage(color("&aEfectele sunt acum aleatorii."));
            }
            case "toggle" -> {
                if (!sender.hasPermission("legendarymace.admin")) return noPermission(sender);
                effectsEnabled = !effectsEnabled;
                sender.sendMessage(color("&aEfecte: " + (effectsEnabled ? "&aACTIVATE" : "&cDEZACTIVATE")));
            }
            case "reload" -> {
                if (!sender.hasPermission("legendarymace.reload")) return noPermission(sender);
                reloadConfig();
                effectsEnabled = getConfig().getBoolean("enabled", true);
                selectedEffect = getConfig().getString("default-effect", "RANDOM").toUpperCase(Locale.ROOT);
                sender.sendMessage(color("&aConfiguratia a fost reincarcata."));
            }
            case "preview" -> sender.sendMessage(color("&ePreview: echipeaza mace-ul si loveste o tinta pentru a vedea efectul."));
            default -> sender.sendMessage(color("&cComanda necunoscuta. Foloseste /mace help"));
        }
        return true;
    }

    private boolean noPermission(CommandSender sender) {
        sender.sendMessage(color("&cNu ai permisiunea necesara."));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) return List.of("help", "give", "effects", "seteffect", "random", "toggle", "reload", "preview");
        if (args.length == 2 && args[0].equalsIgnoreCase("seteffect")) return List.of("sonic", "lightning", "soul", "random");
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) return null;
        return List.of();
    }
}