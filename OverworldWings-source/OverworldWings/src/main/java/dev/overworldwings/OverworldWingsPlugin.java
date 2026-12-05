package dev.overworldwings;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;

public final class OverworldWingsPlugin extends JavaPlugin {

    private NamespacedKey recipeKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        WingsItem.init(this);

        Windburst windburst = new Windburst(this);
        getServer().getPluginManager().registerEvents(new WingsListener(this, windburst), this);

        WingsCommand cmd = new WingsCommand(this);
        PluginCommand pc = getCommand("overworldwings");
        if (pc != null) {
            pc.setExecutor(cmd);
            pc.setTabCompleter(cmd);
        }

        registerRecipe();

        // Natural Flight: green and white trail for everyone gliding in the Wings
        getServer().getScheduler().runTaskTimer(this, () -> {
            for (Player p : getServer().getOnlinePlayers()) {
                if (p.isGliding() && WingsItem.isWings(p.getInventory().getChestplate())) {
                    Effects.passiveTrail(p);
                }
            }
        }, 20L, 2L);
    }

    @Override
    public void onDisable() {
        if (recipeKey != null) {
            getServer().removeRecipe(recipeKey);
        }
    }

    private void registerRecipe() {
        if (!getConfig().getBoolean("recipe.enabled", true)) return;

        recipeKey = new NamespacedKey(this, "overworld_wings");
        ShapedRecipe recipe = new ShapedRecipe(recipeKey,
                WingsItem.create(getConfig().getBoolean("unbreakable", true)));
        recipe.shape(" B ", "LEL", "F F");
        recipe.setIngredient('B', Material.BREEZE_ROD);
        recipe.setIngredient('L', new RecipeChoice.MaterialChoice(Tag.LEAVES));
        recipe.setIngredient('E', Material.ELYTRA);
        recipe.setIngredient('F', Material.FEATHER);
        getServer().addRecipe(recipe);
    }
}
