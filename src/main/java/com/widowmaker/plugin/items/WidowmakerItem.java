package com.widowmaker.plugin.items;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.CrossbowMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import com.widowmaker.plugin.WidowmakerPlugin;

import java.util.List;

public class WidowmakerItem {

    public static final String WIDOWMAKER_KEY = "widowmaker";

    private final NamespacedKey itemKey;

    public WidowmakerItem() {
        this.itemKey = new NamespacedKey(WidowmakerPlugin.getInstance(), WIDOWMAKER_KEY);
    }

    public NamespacedKey getItemKey() {
        return itemKey;
    }

    public ItemStack create() {
        ItemStack item = new ItemStack(Material.CROSSBOW);

        item.editMeta(CrossbowMeta.class, meta -> {

            // ── Name ──────────────────────────────────────────────────────────
            meta.displayName(
                Component.text("\u2620 ")
                    .color(NamedTextColor.WHITE)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false)
                    .append(
                        Component.text("W I D O W M A K E R")
                            .color(NamedTextColor.WHITE)
                            .decoration(TextDecoration.BOLD, true)
                            .decoration(TextDecoration.ITALIC, false)
                    )
                    .append(
                        Component.text(" \u2620")
                            .color(NamedTextColor.WHITE)
                            .decoration(TextDecoration.BOLD, true)
                            .decoration(TextDecoration.ITALIC, false)
                    )
            );

            // ── Lore ──────────────────────────────────────────────────────────
            meta.lore(List.of(

                // Divider
                Component.text("\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                // Origin label
                Component.text("  \u00bb  ORIGIN")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false),

                // Lore line 1
                Component.text("  Once bathed in the blood of thousands,")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, true),

                // Lore line 2
                Component.text("  this crossbow was the chosen weapon of")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, true),

                // Skelerot name highlight
                Component.text("  \u25cf  S K E L E R O T  \u25cf")
                    .color(NamedTextColor.WHITE)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false),

                Component.text("  Greatest archer the Nether has ever known.")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, true),

                // Divider
                Component.text("\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                // Ability header
                Component.text("  \u2746 ARM DECAYING HEXSHOT")
                    .color(NamedTextColor.WHITE)
                    .decoration(TextDecoration.BOLD, true)
                    .decoration(TextDecoration.ITALIC, false),

                // Keybind
                Component.text("  \u25b8 Sneak + Offhand")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                Component.empty(),

                // Effect description
                Component.text("  Fires a cursed bolt that strips the target")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                Component.text("  of all weight, leaving them helplessly adrift.")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                Component.empty(),

                // Effect stat
                Component.text("  \u25cf Effect: ")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false)
                    .append(
                        Component.text("Slow Falling I")
                            .color(NamedTextColor.WHITE)
                            .decoration(TextDecoration.BOLD, false)
                            .decoration(TextDecoration.ITALIC, false)
                    )
                    .append(
                        Component.text("  \u00b7  8s")
                            .color(NamedTextColor.DARK_GRAY)
                            .decoration(TextDecoration.ITALIC, false)
                    ),

                // Cooldown stat
                Component.text("  \u25cf Cooldown: ")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false)
                    .append(
                        Component.text("35s")
                            .color(NamedTextColor.WHITE)
                            .decoration(TextDecoration.ITALIC, false)
                    ),

                // Divider
                Component.text("\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, false),

                // Flavour quote
                Component.text("  \u201cRivers of blood, shrieks of agony\u2026\u201d")
                    .color(NamedTextColor.DARK_GRAY)
                    .decoration(TextDecoration.ITALIC, true),

                // Unique tag
                Component.text("  \u2605 UNIQUE  \u00b7  One owner. Forever.")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.BOLD, false)
                    .decoration(TextDecoration.ITALIC, false)

            ));

            // ── Enchantments ──────────────────────────────────────────────────
            meta.addEnchant(Enchantment.QUICK_CHARGE, 4, true);
            meta.addEnchant(Enchantment.PIERCING, 4, true);

            // ── Flags ─────────────────────────────────────────────────────────
            meta.setUnbreakable(true);
            meta.addItemFlags(
                ItemFlag.HIDE_ENCHANTS,
                ItemFlag.HIDE_UNBREAKABLE,
                ItemFlag.HIDE_ATTRIBUTES
            );

            // ── PDC tag ───────────────────────────────────────────────────────
            meta.getPersistentDataContainer().set(itemKey, PersistentDataType.BYTE, (byte) 1);
        });

        return item;
    }

    public boolean isWidowmaker(ItemStack item) {
        if (item == null || item.getType() != Material.CROSSBOW) return false;
        var meta = item.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(itemKey, PersistentDataType.BYTE);
    }
}
