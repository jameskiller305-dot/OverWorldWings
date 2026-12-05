package dev.overworldwings;

import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

/** All particle and sound effects for the Overworld Wings. */
public final class Effects {

    private static final Vector UP = new Vector(0, 1, 0);
    private static final Particle.DustOptions GREEN = new Particle.DustOptions(Color.fromRGB(80, 200, 70), 1.3f);
    private static final Particle.DustOptions GREEN_BIG = new Particle.DustOptions(Color.fromRGB(60, 180, 60), 2.0f);
    private static final Particle.DustOptions LIGHT_GREEN = new Particle.DustOptions(Color.fromRGB(150, 230, 110), 1.2f);
    private static final Particle.DustOptions WHITE = new Particle.DustOptions(Color.fromRGB(255, 255, 255), 1.5f);

    private Effects() {}

    /** Passive Natural Flight: green and white particles trailing behind. */
    public static void passiveTrail(Player p) {
        World w = p.getWorld();
        Vector d = p.getLocation().getDirection().normalize();
        Location l = p.getLocation().add(0, 0.7, 0).subtract(d.clone().multiply(0.8));
        w.spawnParticle(Particle.DUST, l, 2, 0.15, 0.15, 0.15, 0, GREEN);
        w.spawnParticle(Particle.DUST, l, 2, 0.15, 0.15, 0.15, 0, WHITE);
        w.spawnParticle(Particle.CLOUD, l, 1, 0.1, 0.1, 0.1, 0.0);
    }

    /** Burst of green and white particles, an expanding gust ring and the wind sound. */
    public static void burst(Player p) {
        World w = p.getWorld();
        Location c = p.getLocation().add(0, 1.0, 0);

        w.spawnParticle(Particle.DUST, c, 90, 0.7, 0.7, 0.7, 0, GREEN_BIG);
        w.spawnParticle(Particle.DUST, c, 60, 0.7, 0.7, 0.7, 0, WHITE);
        w.spawnParticle(Particle.DUST, c, 40, 0.6, 0.6, 0.6, 0, LIGHT_GREEN);
        w.spawnParticle(Particle.CLOUD, c, 40, 0.5, 0.5, 0.5, 0.2);
        w.spawnParticle(Particle.HAPPY_VILLAGER, c, 25, 0.8, 0.8, 0.8, 0);

        // Expanding rings of wind around the player
        for (int i = 0; i < 32; i++) {
            double a = (Math.PI * 2 * i) / 32.0;
            double x = Math.cos(a);
            double z = Math.sin(a);
            w.spawnParticle(Particle.CLOUD, c, 0, x, 0.05, z, 0.6);
            if (i % 2 == 0) {
                w.spawnParticle(Particle.END_ROD, c, 0, x, 0.0, z, 0.35);
            }
        }

        // Powerful gust-of-wind sound (string ids: a missing sound simply stays silent)
        w.playSound(c, "entity.wind_charge.wind_burst", SoundCategory.PLAYERS, 1.5f, 1.0f);
        w.playSound(c, "entity.breeze.wind_burst", SoundCategory.PLAYERS, 1.2f, 0.9f);
        w.playSound(c, "entity.ender_dragon.flap", SoundCategory.PLAYERS, 0.8f, 1.2f);
        w.playSound(c, "entity.firework_rocket.launch", SoundCategory.PLAYERS, 0.8f, 1.0f);
    }

    /**
     * Swirling wind trail: two spiral strands of green and white particles that corkscrew
     * around the flight path behind the player.
     */
    public static void swirl(Player p, Vector dir, int phase) {
        World w = p.getWorld();
        Vector d = dir.clone().normalize();

        Vector right = d.clone().crossProduct(UP);
        if (right.lengthSquared() < 1.0e-4) right = new Vector(1, 0, 0);
        right.normalize();
        Vector up = right.clone().crossProduct(d).normalize();

        Location base = p.getLocation().add(0, 0.9, 0);

        for (int strand = 0; strand < 2; strand++) {
            for (int j = 0; j < 8; j++) {
                double a = phase * 0.8 + strand * Math.PI + j * 0.6;
                double r = 0.8 + 0.05 * j;
                double back = 0.8 + j * 0.45;

                Vector off = right.clone().multiply(Math.cos(a) * r)
                        .add(up.clone().multiply(Math.sin(a) * r))
                        .subtract(d.clone().multiply(back));
                Location pt = base.clone().add(off);

                if (j % 2 == 0) {
                    w.spawnParticle(Particle.CLOUD, pt, 1, 0, 0, 0, 0);
                }
                w.spawnParticle(Particle.DUST, pt, 1, 0, 0, 0, 0, (j + strand) % 2 == 0 ? GREEN : WHITE);
            }
        }

        // Dense core of the trail
        Location core = base.clone().subtract(d.clone().multiply(0.9));
        w.spawnParticle(Particle.DUST, core, 6, 0.3, 0.3, 0.3, 0, GREEN_BIG);
        w.spawnParticle(Particle.DUST, core, 3, 0.25, 0.25, 0.25, 0, WHITE);
        w.spawnParticle(Particle.CLOUD, core, 3, 0.2, 0.2, 0.2, 0.02);
    }
}
