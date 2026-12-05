package dev.overworldwings;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/** The Overworld Wings item: an Elytra tagged with a persistent data marker. */
public final class WingsItem {

    private static final TextColor LEAF_GREEN = TextColor.color(0x5ED65E);

    private static NamespacedKey key;

    private WingsItem() {}

    public static void init(OverworldWingsPlugin plugin) {
        key = new NamespacedKey(plugin, "overworld_wings");
    }

    public static NamespacedKey key() {
        return key;
    }

    public static ItemStack create(boolean unbreakable) {
        ItemStack item = new ItemStack(Material.ELYTRA);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Overworld Wings", LEAF_GREEN, TextDecoration.BOLD)
                .decoration(TextDecoration.ITALIC, false));

        List<Component> lore = new ArrayList<>();
        lore.add(line("\"The sky belongs to those brave enough to take flight.\"", NamedTextColor.GRAY, true));
        lore.add(Component.empty());
        lore.add(line("Passive - Natural Flight", LEAF_GREEN, false));
        lore.add(line("Glide like a normal Elytra,", NamedTextColor.GRAY, false));
        lore.add(line("leaving green and white leaves of wind behind you.", NamedTextColor.GRAY, false));
        lore.add(Component.empty());
        lore.add(line("Ability - Windburst", LEAF_GREEN, false));
        lore.add(line("While gliding, right-click (or press the", NamedTextColor.GRAY, false));
        lore.add(line("swap-hands key) to launch forward in a", NamedTextColor.GRAY, false));
        lore.add(line("powerful gust of wind.", NamedTextColor.GRAY, false));
        lore.add(line("Cooldown: 8 seconds", NamedTextColor.DARK_GRAY, false));
        meta.lore(lore);

        meta.setEnchantmentGlintOverride(true);
        meta.setUnbreakable(unbreakable);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);

        item.setItemMeta(meta);
        return item;
    }

    public static boolean isWings(ItemStack item) {
        if (item == null || item.getType() != Material.ELYTRA || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    private static Component line(String text, TextColor color, boolean italic) {
        return Component.text(text, color).decoration(TextDecoration.ITALIC, italic);
    }
}
