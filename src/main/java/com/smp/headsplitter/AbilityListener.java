package com.smp.headsplitter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Transformation;
import org.bukkit.util.Vector;
import org.joml.AxisAngle4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class AbilityListener implements Listener {

    private static final long SHIELD_BREAK_CD_MS = 30_000L;
    private static final long VENOM_STRIKE_CD_MS = 25_000L;
    private static final long GRAVITY_PULL_CD_MS = 35_000L;

    private static final Particle.DustOptions DARK_GREEN_DUST =
            new Particle.DustOptions(Color.fromRGB(10, 110, 45), 1.6f);
    private static final Particle.DustOptions BRIGHT_GREEN_DUST =
            new Particle.DustOptions(Color.fromRGB(26, 215, 111), 1.25f);

    private final HeadSplitterPlugin plugin;
    private final Map<UUID, Long> shieldBreakCd = new HashMap<>();
    private final Map<UUID, Long> venomStrikeCd = new HashMap<>();
    private final Map<UUID, Long> gravityPullCd = new HashMap<>();

    public AbilityListener(HeadSplitterPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onShieldBreak(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof Player victim)) return;
        if (!HeadSplitterItem.isHeadSplitter(plugin, attacker.getInventory().getItemInMainHand())) return;
        if (!victim.isBlocking()) return;

        if (isOnCooldown(attacker, shieldBreakCd, "Shield Breaker")) return;

        victim.setCooldown(Material.SHIELD, 300);
        setCooldown(attacker, shieldBreakCd, SHIELD_BREAK_CD_MS);

        Location center = victim.getLocation().add(0, 1.15, 0);
        World world = victim.getWorld();

        world.playSound(center, Sound.ITEM_SHIELD_BREAK, 1.5f, 0.55f);
        world.playSound(center, Sound.ENTITY_WITHER_BREAK_BLOCK, 0.8f, 0.6f);

        playShieldBreakAnimation(world, center);

        attacker.sendActionBar(Component.text("SHIELD SHATTERED (15s)!", NamedTextColor.GREEN));
        victim.sendActionBar(Component.text("Your shield was disabled for 15s!", NamedTextColor.DARK_GREEN));
    }

    private void playShieldBreakAnimation(World world, Location center) {
        BlockDisplay ring = world.spawn(center, BlockDisplay.class, d -> {
            d.setBlock(Material.EMERALD_BLOCK.createBlockData());
            d.setBillboard(Display.Billboard.FIXED);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setInterpolationDuration(2);
            d.setTransformation(new Transformation(
                    new Vector3f(-0.25f, -0.25f, -0.25f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.5f, 0.5f, 0.5f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });

        ItemDisplay shard = world.spawn(center, ItemDisplay.class, d -> {
            d.setItemStack(new ItemStack(Material.SHIELD));
            d.setBillboard(Display.Billboard.CENTER);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setInterpolationDuration(2);
            d.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1.2f, 1.2f, 1.2f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });

        new BukkitRunnable() {
            int tick = 0;

            @Override
            public void run() {
                if (tick >= 12) {
                    ring.remove();
                    shard.remove();
                    cancel();
                    return;
                }
                float progress = tick / 12f;
                float scale = 0.5f + progress * 3.4f;
                float half = scale * 0.5f;

                ring.setInterpolationDelay(0);
                ring.setInterpolationDuration(2);
                ring.setTransformation(new Transformation(
                        new Vector3f(-half, -half, -half),
                        new AxisAngle4f(progress * 2.5f, 0.5f, 1f, 0.2f),
                        new Vector3f(scale, 0.12f, scale),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));

                float shardScale = Math.max(0.05f, 1.2f * (1f - progress));
                shard.setInterpolationDelay(0);
                shard.setInterpolationDuration(2);
                shard.setTransformation(new Transformation(
                        new Vector3f(0f, progress * 0.6f, 0f),
                        new AxisAngle4f(progress * 6.28f, 0f, 1f, 0f),
                        new Vector3f(shardScale, shardScale, shardScale),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));

                world.spawnParticle(Particle.DUST, center, 10, progress * 1.4, 0.25, progress * 1.4, DARK_GREEN_DUST);
                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        if (!HeadSplitterItem.isHeadSplitter(plugin, player.getInventory().getItemInMainHand())) return;

        if (player.isSneaking()) {
            triggerGravitationalPull(player);
        } else {
            triggerVenomStrike(player);
        }
    }

    private void triggerVenomStrike(Player attacker) {
        if (isOnCooldown(attacker, venomStrikeCd, "Venom Strike")) return;

        World world = attacker.getWorld();
        Location eye = attacker.getEyeLocation();
        Vector direction = eye.getDirection().normalize();

        RayTraceResult result = world.rayTraceEntities(
                eye, direction, 6.0, 0.65,
                entity -> entity instanceof LivingEntity && !entity.getUniqueId().equals(attacker.getUniqueId())
        );

        if (result == null || !(result.getHitEntity() instanceof LivingEntity target)) {
            attacker.sendActionBar(Component.text("No target in range for Venom Strike.", NamedTextColor.GRAY));
            return;
        }

        setCooldown(attacker, venomStrikeCd, VENOM_STRIKE_CD_MS);

        Location start = eye.clone().add(direction.clone().multiply(0.9));
        Location end = target.getLocation().add(0, 1.0, 0);

        playVenomSlashAnimation(world, start, end, () -> {
            if (!target.isValid() || target.isDead()) return;

            double newHealth = Math.max(0.0, target.getHealth() - 10.0);
            if (newHealth <= 0.0) {
                target.damage(1000.0, attacker);
            } else {
                target.setHealth(newHealth);
                target.playHurtAnimation(0f);
            }

            target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 120, 1, false, true, true));

            world.spawnParticle(Particle.DUST, end, 45, 0.45, 0.6, 0.45, DARK_GREEN_DUST);
            world.spawnParticle(Particle.DUST, end, 25, 0.3, 0.4, 0.3, BRIGHT_GREEN_DUST);
            world.playSound(end, Sound.ENTITY_SPIDER_DEATH, 1.2f, 0.5f);
            world.playSound(end, Sound.ENTITY_PLAYER_ATTACK_CRIT, 1.0f, 0.65f);

            attacker.sendActionBar(Component.text("VENOM STRIKE landed (-5♥ True Damage)!", NamedTextColor.GREEN));
            if (target instanceof Player victim) {
                victim.sendActionBar(Component.text("Struck by Venom Strike!", NamedTextColor.DARK_GREEN));
            }
        });
    }

    private void playVenomSlashAnimation(World world, Location start, Location end, Runnable onImpact) {
        ItemStack axeDisplayItem = HeadSplitterItem.create(plugin);

        ItemDisplay blade = world.spawn(start, ItemDisplay.class, d -> {
            d.setItemStack(axeDisplayItem);
            d.setBillboard(Display.Billboard.FIXED);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setInterpolationDuration(1);
            d.setTransformation(new Transformation(
                    new Vector3f(0f, 0f, 0f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(1.35f, 1.35f, 1.35f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });

        BlockDisplay venomCore = world.spawn(start, BlockDisplay.class, d -> {
            d.setBlock(Material.LIME_STAINED_GLASS.createBlockData());
            d.setBillboard(Display.Billboard.CENTER);
            d.setBrightness(new Display.Brightness(15, 15));
            d.setInterpolationDuration(1);
            d.setTransformation(new Transformation(
                    new Vector3f(-0.2f, -0.2f, -0.2f),
                    new AxisAngle4f(0f, 0f, 1f, 0f),
                    new Vector3f(0.4f, 0.4f, 0.4f),
                    new AxisAngle4f(0f, 0f, 1f, 0f)
            ));
        });

        world.playSound(start, Sound.ENTITY_PLAYER_ATTACK_SWEEP, 1.3f, 0.55f);

        new BukkitRunnable() {
            int tick = 0;
            final int totalTicks = 8;

            @Override
            public void run() {
                if (tick >= totalTicks) {
                    blade.remove();
                    venomCore.remove();
                    onImpact.run();
                    cancel();
                    return;
                }
                float t = (float) tick / totalTicks;
                Location current = start.clone().lerp(end, t);
                blade.teleport(current);
                venomCore.teleport(current);

                float spin = t * 12.56f;
                blade.setInterpolationDelay(0);
                blade.setInterpolationDuration(1);
                blade.setTransformation(new Transformation(
                        new Vector3f(0f, 0f, 0f),
                        new AxisAngle4f(spin, 0.2f, 0.4f, 1f),
                        new Vector3f(1.45f, 1.45f, 1.45f),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));

                world.spawnParticle(Particle.DUST, current, 6, 0.15, 0.15, 0.15, BRIGHT_GREEN_DUST);
                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private void triggerGravitationalPull(Player caster) {
        if (isOnCooldown(caster, gravityPullCd, "Gravitational Pull")) return;

        double radius = 10.0;
        Location center = caster.getLocation().add(0, 1.0, 0);
        World world = caster.getWorld();

        int pulledCount = 0;
        for (Entity entity : world.getNearbyEntities(center, radius, radius, radius)) {
            if (!(entity instanceof Player target)) continue;
            if (target.getUniqueId().equals(caster.getUniqueId())) continue;

            Vector pull = center.toVector().subtract(target.getLocation().toVector());
            double distance = pull.length();
            if (distance < 0.5) continue;

            pull.normalize().multiply(Math.min(1.6, distance * 0.25)).setY(0.32);
            target.setVelocity(pull);

            target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 1, false, true, true));
            target.sendActionBar(Component.text("Pulled by HEAD SPLITTER!", NamedTextColor.DARK_GREEN));
            pulledCount++;
        }

        if (pulledCount == 0) {
            caster.sendActionBar(Component.text("No nearby players to pull.", NamedTextColor.GRAY));
            return;
        }

        setCooldown(caster, gravityPullCd, GRAVITY_PULL_CD_MS);
        world.playSound(center, Sound.ENTITY_ENDERMAN_TELEPORT, 1.3f, 0.45f);
        world.playSound(center, Sound.BLOCK_BEACON_DEACTIVATE, 1.0f, 0.6f);

        playGravityVortexAnimation(world, caster, radius);
        caster.sendActionBar(Component.text("GRAVITATIONAL PULL (" + pulledCount + " hit)!", NamedTextColor.GREEN));
    }

    private void playGravityVortexAnimation(World world, Player caster, double radius) {
        BlockDisplay[] orbiters = new BlockDisplay[4];
        Location base = caster.getLocation().add(0, 1.1, 0);

        for (int i = 0; i < orbiters.length; i++) {
            orbiters[i] = world.spawn(base, BlockDisplay.class, d -> {
                d.setBlock(Material.EMERALD_BLOCK.createBlockData());
                d.setBillboard(Display.Billboard.FIXED);
                d.setBrightness(new Display.Brightness(15, 15));
                d.setInterpolationDuration(1);
                d.setTransformation(new Transformation(
                        new Vector3f(-0.22f, -0.22f, -0.22f),
                        new AxisAngle4f(0f, 0f, 1f, 0f),
                        new Vector3f(0.45f, 0.45f, 0.45f),
                        new AxisAngle4f(0f, 0f, 1f, 0f)
                ));
            });
        }

        new BukkitRunnable() {
            int tick = 0;
            final int totalTicks = 16;

            @Override
            public void run() {
                if (tick >= totalTicks || !caster.isOnline()) {
                    for (BlockDisplay orb : orbiters) {
                        if (orb != null && orb.isValid()) orb.remove();
                    }
                    cancel();
                    return;
                }

                float progress = (float) tick / totalTicks;
                double currentRadius = radius * (1.0 - progress * 0.85);
                double angleBase = tick * 0.55;
                Location center = caster.getLocation().add(0, 1.1, 0);

                for (int i = 0; i < orbiters.length; i++) {
                    double angle = angleBase + (i * Math.PI / 2.0);
                    double ox = Math.cos(angle) * currentRadius;
                    double oz = Math.sin(angle) * currentRadius;
                    double oy = Math.sin(tick * 0.4 + i) * 0.5;

                    Location orbLoc = center.clone().add(ox, oy, oz);
                    orbiters[i].teleport(orbLoc);

                    float scale = Math.max(0.15f, 0.55f * (1.0f - progress * 0.5f));
                    orbiters[i].setInterpolationDelay(0);
                    orbiters[i].setInterpolationDuration(1);
                    orbiters[i].setTransformation(new Transformation(
                            new Vector3f(-scale * 0.5f, -scale * 0.5f, -scale * 0.5f),
                            new AxisAngle4f((float) angle, 0f, 1f, 0f),
                            new Vector3f(scale, scale, scale),
                            new AxisAngle4f(0f, 0f, 1f, 0f)
                    ));

                    world.spawnParticle(Particle.DUST, orbLoc, 2, 0.05, 0.05, 0.05, DARK_GREEN_DUST);
                }

                tick++;
            }
        }.runTaskTimer(plugin, 0L, 1L);
    }

    private boolean isOnCooldown(Player player, Map<UUID, Long> map, String abilityName) {
        long now = System.currentTimeMillis();
        long expires = map.getOrDefault(player.getUniqueId(), 0L);
        if (now < expires) {
            long secondsLeft = (expires - now + 999) / 1000;
            player.sendActionBar(Component.text(abilityName + " on cooldown: " + secondsLeft + "s", NamedTextColor.RED));
            return true;
        }
        return false;
    }

    private void setCooldown(Player player, Map<UUID, Long> map, long durationMs) {
        map.put(player.getUniqueId(), System.currentTimeMillis() + durationMs);
    }
}
