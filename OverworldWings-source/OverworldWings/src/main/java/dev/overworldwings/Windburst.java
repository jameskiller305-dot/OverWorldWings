package dev.overworldwings;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/** The Windburst ability: cooldown handling, the launch, the gust and the effects. */
public final class Windburst {

    private static final TextColor LEAF_GREEN = TextColor.color(0x5ED65E);

    private final OverworldWingsPlugin plugin;
    private final Map<UUID, Long> readyAt = new HashMap<>();

    public Windburst(OverworldWingsPlugin plugin) {
        this.plugin = plugin;
    }

    public void forget(UUID id) {
        readyAt.remove(id);
    }

    /** @return true if the Windburst fired. */
    public boolean tryActivate(Player player) {
        long now = System.currentTimeMillis();
        long cooldownMs = (long) (plugin.getConfig().getDouble("cooldown-seconds", 8.0) * 1000.0);

        Long ready = readyAt.get(player.getUniqueId());
        if (ready != null && now < ready) {
            // Ignore the duplicate event from the second hand within the same click
            if (ready - now < cooldownMs - 150) {
                double left = (ready - now) / 1000.0;
                player.sendActionBar(Component.text(
                        String.format(Locale.ROOT, "Windburst recharging... %.1fs", left),
                        NamedTextColor.GRAY));
            }
            return false;
        }

        readyAt.put(player.getUniqueId(), now + cooldownMs);

        Effects.burst(player);
        gust(player);
        startBoost(player);

        // "Ready" ping when the cooldown is over
        long cooldownTicks = Math.max(1L, cooldownMs / 50L);
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline() && WingsItem.isWings(player.getInventory().getChestplate())) {
                player.sendActionBar(Component.text("Windburst ready", LEAF_GREEN));
            }
        }, cooldownTicks);

        return true;
    }

    /** A powerful gust of wind that shoves nearby creatures away from the player. */
    private void gust(Player player) {
        FileConfiguration cfg = plugin.getConfig();
        if (!cfg.getBoolean("gust.push-entities", true)) return;

        double radius = cfg.getDouble("gust.radius", 4.0);
        double push = cfg.getDouble("gust.push", 0.9);
        Location c = player.getLocation();

        for (Entity e : player.getNearbyEntities(radius, radius, radius)) {
            if (!(e instanceof LivingEntity) || e instanceof ArmorStand) continue;
            if (e instanceof Player other && other.getGameMode() == GameMode.SPECTATOR) continue;

            Vector away = e.getLocation().toVector().subtract(c.toVector());
            away.setY(0);
            if (away.lengthSquared() < 1.0e-4) {
                away = player.getLocation().getDirection();
                away.setY(0);
            }
            if (away.lengthSquared() < 1.0e-4) away = new Vector(1, 0, 0);

            away.normalize().multiply(push);
            away.setY(0.35);
            e.setVelocity(e.getVelocity().add(away));
        }
    }

    private void startBoost(Player player) {
        final double strength = plugin.getConfig().getDouble("boost-strength", 1.8);
        final int boostTicks = plugin.getConfig().getInt("boost-ticks", 15);

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                int now = tick++;
                if (!player.isOnline() || !player.isGliding() || now >= boostTicks) {
                    cancel();
                    return;
                }

                Vector dir = player.getLocation().getDirection().normalize();

                // Same acceleration formula a firework rocket uses, with a configurable target speed
                Vector cur = player.getVelocity();
                Vector accel = dir.clone().multiply(0.1)
                        .add(dir.clone().multiply(strength).subtract(cur).multiply(0.5));
                player.setVelocity(cur.add(accel));

                Effects.swirl(player, dir, now);
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }
}
