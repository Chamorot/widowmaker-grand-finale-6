package com.widowmaker.plugin.listeners;

import com.widowmaker.plugin.WidowmakerPlugin;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Vector;

import java.time.Duration;

public class HexshotListener implements Listener {

    private static final String HEXSHOT_ARROW_META  = "widowmaker_hexshot";
    private static final long   COOLDOWN_MS         = 35_000L;
    private static final String CONFIG_COOLDOWN_KEY = "cooldown-expiry-ms";
    private static final long   BOSSBAR_TICK_INTERVAL = 20L;

    private final WidowmakerPlugin plugin;

    private long       cooldownExpiryMs = 0L;
    private BossBar    bossBar          = null;
    private BukkitTask bossBarTask      = null;

    public HexshotListener(WidowmakerPlugin plugin) {
        this.plugin = plugin;
        cooldownExpiryMs = plugin.getConfig().getLong(CONFIG_COOLDOWN_KEY, 0L);
    }

    // -------------------------------------------------------------------------
    // Boss bar helpers
    // -------------------------------------------------------------------------

    private BossBar getOrCreateBossBar() {
        if (bossBar == null) {
            bossBar = BossBar.bossBar(
                Component.text("\u2746 Hexshot Cooldown")
                    .color(NamedTextColor.DARK_AQUA)
                    .decoration(TextDecoration.BOLD, true),
                1.0f,
                BossBar.Color.BLUE,
                BossBar.Overlay.NOTCHED_10
            );
        }
        return bossBar;
    }

    private void startBossBar(Player player) {
        if (bossBarTask != null && !bossBarTask.isCancelled()) {
            bossBarTask.cancel();
        }

        BossBar bar = getOrCreateBossBar();
        player.showBossBar(bar);

        bossBarTask = plugin.getServer().getScheduler().runTaskTimer(plugin, () -> {
            long now       = System.currentTimeMillis();
            long remaining = cooldownExpiryMs - now;

            if (remaining <= 0) {
                player.hideBossBar(bar);
                bossBarTask.cancel();
                bossBarTask = null;
                player.sendActionBar(
                    Component.text("\u2746 Hexshot ready!")
                        .color(NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
                );
                player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_PLING, 1.0f, 1.5f);
                return;
            }

            long seconds  = (remaining + 999) / 1000;
            float progress = Math.min(1.0f, (float) remaining / COOLDOWN_MS);

            bar.name(
                Component.text("\u2746 Hexshot Cooldown \u2014 " + seconds + "s")
                    .color(NamedTextColor.DARK_AQUA)
                    .decoration(TextDecoration.BOLD, true)
            );
            bar.progress(progress);
            bar.color(progress > 0.4f ? BossBar.Color.BLUE : BossBar.Color.RED);

        }, 0L, BOSSBAR_TICK_INTERVAL);
    }

    private void hideBossBar(Player player) {
        if (bossBar != null) player.hideBossBar(bossBar);
        if (bossBarTask != null && !bossBarTask.isCancelled()) {
            bossBarTask.cancel();
            bossBarTask = null;
        }
    }

    // -------------------------------------------------------------------------
    // Join / Quit
    // -------------------------------------------------------------------------

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onJoin(PlayerJoinEvent event) {
        cooldownExpiryMs = plugin.getConfig().getLong(CONFIG_COOLDOWN_KEY, 0L);
        Player player = event.getPlayer();
        if (plugin.getOwnerStorage().isClaimed()
                && player.getUniqueId().equals(plugin.getOwnerStorage().getOwnerUuid())
                && cooldownExpiryMs > System.currentTimeMillis()) {
            startBossBar(player);
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        hideBossBar(event.getPlayer());
    }

    // -------------------------------------------------------------------------
    // Hexshot: Sneak + Right-click Offhand
    // -------------------------------------------------------------------------

    @EventHandler(priority = EventPriority.NORMAL)
    public void onOffhandInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.OFF_HAND) return;

        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!player.isSneaking()) return;

        var mainHand = player.getInventory().getItemInMainHand();
        if (!plugin.getWidowmakerItem().isWidowmaker(mainHand)) return;

        event.setCancelled(true);

        long now       = System.currentTimeMillis();
        long remaining = cooldownExpiryMs - now;

        if (remaining > 0) {
            long seconds = (remaining + 999) / 1000;
            player.sendActionBar(
                Component.text("\u2746 Hexshot on cooldown \u2014 " + seconds + "s remaining")
                    .color(NamedTextColor.RED)
                    .decoration(TextDecoration.ITALIC, false)
            );
            return;
        }

        fireHexshot(player);

        cooldownExpiryMs = now + COOLDOWN_MS;
        plugin.getConfig().set(CONFIG_COOLDOWN_KEY, cooldownExpiryMs);
        plugin.saveConfig();

        startBossBar(player);
    }

    private void fireHexshot(Player player) {
        Arrow arrow = player.launchProjectile(Arrow.class,
            player.getLocation().getDirection().multiply(3.5));
        arrow.setShooter(player);
        arrow.setPierceLevel(2);
        arrow.setMetadata(HEXSHOT_ARROW_META, new FixedMetadataValue(plugin, true));

        // White circle around the caster (2-block radius, at foot level)
        spawnCircle(player.getLocation().add(0, 0.1, 0), 2.0, 32);

        player.showTitle(Title.title(
            Component.text("\u2746 HEXSHOT")
                .color(NamedTextColor.WHITE)
                .decoration(TextDecoration.BOLD, true),
            Component.text("Arm Decaying Hexshot unleashed!")
                .color(NamedTextColor.GRAY)
                .decoration(TextDecoration.ITALIC, false),
            Title.Times.times(
                Duration.ofMillis(100),
                Duration.ofMillis(1200),
                Duration.ofMillis(400)
            )
        ));
    }

    // -------------------------------------------------------------------------
    // On hit — Slow Falling I for 8 seconds
    // -------------------------------------------------------------------------

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onArrowHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Arrow arrow)) return;
        if (!(event.getEntity() instanceof LivingEntity target)) return;
        if (!arrow.hasMetadata(HEXSHOT_ARROW_META)) return;

        // Slow Falling I for 8 seconds (160 ticks)
        target.addPotionEffect(new PotionEffect(
            PotionEffectType.SLOW_FALLING, 160, 0, false, true, true
        ));

        // White halo circle around the hit target (at head level)
        Location haloLoc = target.getLocation().add(0, target.getHeight() + 0.3, 0);
        spawnCircle(haloLoc, 0.7, 24);

        if (arrow.getShooter() instanceof Player shooter) {
            shooter.sendActionBar(
                Component.text("\u2746 Hexshot struck! Slow Falling applied.")
                    .color(NamedTextColor.WHITE)
                    .decoration(TextDecoration.ITALIC, false)
            );
        }

        arrow.remove();
    }

    // -------------------------------------------------------------------------
    // Shared: spawn a flat circle of white END_ROD particles
    // center  — world location for the centre of the circle
    // radius  — radius in blocks
    // points  — number of particle points along the ring
    // -------------------------------------------------------------------------

    private void spawnCircle(Location center, double radius, int points) {
        var world = center.getWorld();
        if (world == null) return;

        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            world.spawnParticle(Particle.END_ROD,
                center.clone().add(x, 0, z),
                1, 0, 0, 0, 0);
        }
    }
}
