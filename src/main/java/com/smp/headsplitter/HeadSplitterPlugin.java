package com.smp.headsplitter;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class HeadSplitterPlugin extends JavaPlugin {

    private NamespacedKey itemKey;

    @Override
    public void onEnable() {
        this.itemKey = new NamespacedKey(this, "head_splitter");

        Objects.requireNonNull(getCommand("headsplitter"))
                .setExecutor(new HeadSplitterCommand(this));

        getServer().getPluginManager().registerEvents(new AbilityListener(this), this);

        getLogger().info("HEAD SPLITTER v1.1.0 (animated) enabled.");
    }

    public NamespacedKey getItemKey() {
        return itemKey;
    }
}
