package com.smp.headsplitter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public final class HeadSplitterItem {

    private static final TextColor DARK_GREEN_GLOW = TextColor.fromHexString("#0F9D58");

    private HeadSplitterItem() {}

    public static ItemStack create(HeadSplitterPlugin plugin) {
        ItemStack axe = new ItemStack(Material.NETHERITE_AXE);
        ItemMeta meta = axe.getItemMeta();

        Component displayName = Component.text("⚔ ", DARK_GREEN_GLOW)
                .decoration(TextDecoration.ITALIC, false)
                .append(Component.text("HEAD SPLITTER", NamedTextColor.DARK_GREEN, TextDecoration.BOLD))
                .append(Component.text(" ⚔", DARK_GREEN_GLOW));
        meta.displayName(displayName);

        meta.lore(List.of(
                Component.text("A matte-black war axe etched with", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("glowing emerald fractures.", DARK_GREEN_GLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("▸ ", DARK_GREEN_GLOW).decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Shield Breaker ", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .append(Component.text("(Hit Blocking · 30s CD)", NamedTextColor.GRAY)),
                Component.text("  Shatters shield + animated crack ring.", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("▸ ", DARK_GREEN_GLOW).decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Venom Strike ", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .append(Component.text("(Right-Click · 25s CD)", NamedTextColor.GRAY)),
                Component.text("  Animated slash + 5♥ true dmg + Poison II.", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("▸ ", DARK_GREEN_GLOW).decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Gravitational Pull ", NamedTextColor.GREEN, TextDecoration.BOLD))
                        .append(Component.text("(Shift + Right-Click · 35s CD)", NamedTextColor.GRAY)),
                Component.text("  Collapsing vortex + pull + Slowness II.", NamedTextColor.DARK_GRAY)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.setUnbreakable(true);
        meta.setCustomModelData(7771);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE, ItemFlag.HIDE_ATTRIBUTES);

        meta.getPersistentDataContainer().set(plugin.getItemKey(), PersistentDataType.BYTE, (byte) 1);
        axe.setItemMeta(meta);
        return axe;
    }

    public static boolean isHeadSplitter(HeadSplitterPlugin plugin, ItemStack item) {
        if (item == null || item.getType() != Material.NETHERITE_AXE || !item.hasItemMeta()) {
            return false;
        }
        return item.getItemMeta()
                .getPersistentDataContainer()
                .has(plugin.getItemKey(), PersistentDataType.BYTE);
    }
}
