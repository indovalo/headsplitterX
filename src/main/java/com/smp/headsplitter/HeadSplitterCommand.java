package com.smp.headsplitter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class HeadSplitterCommand implements CommandExecutor {

    private final HeadSplitterPlugin plugin;

    public HeadSplitterCommand(HeadSplitterPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender,
                             @NotNull Command command,
                             @NotNull String label,
                             @NotNull String[] args) {
        Player target;
        if (args.length >= 1) {
            target = Bukkit.getPlayerExact(args[0]);
            if (target == null) {
                sender.sendMessage(Component.text("Player not found.", NamedTextColor.RED));
                return true;
            }
        } else if (sender instanceof Player player) {
            target = player;
        } else {
            sender.sendMessage(Component.text("Usage: /headsplitter <player>", NamedTextColor.RED));
            return true;
        }

        target.getInventory().addItem(HeadSplitterItem.create(plugin));
        target.sendMessage(Component.text("You have received the ", NamedTextColor.GRAY)
                .append(Component.text("HEAD SPLITTER", NamedTextColor.DARK_GREEN)));
        return true;
    }
}
