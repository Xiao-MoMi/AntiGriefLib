package net.momirealms.antigrieflib;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.bukkit.util.Entities;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class WorldGuardCompatibility extends AbstractAntiGriefCompatibility {
    private RegionContainer container;

    public WorldGuardCompatibility(Plugin plugin) {
        super(plugin);
    }

    @SuppressWarnings("DuplicatedCode")
    @Override
    public void init() {
        container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        registerFlagTester(Flag.PLACE, this::canPlace);
        registerFlagTester(Flag.BREAK, this::canBreak);
        registerFlagTester(Flag.INTERACT, this::canInteract);
        registerFlagTester(Flag.INTERACT_ENTITY, this::canInteractEntity);
        registerFlagTester(Flag.DAMAGE_ENTITY, this::canDamageEntity);
        registerFlagTester(Flag.OPEN_CONTAINER, this::canOpenContainer);
        registerFlagTester(Flag.OPEN_DOOR, this::canOpenDoor);
        registerFlagTester(Flag.USE_BUTTON, this::canUseButton);
        registerFlagTester(Flag.USE_PRESSURE_PLATE, this::canUsePressurePlate);
    }

    private boolean canPlace(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.BLOCK_PLACE
                );
    }

    private boolean canBreak(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.BLOCK_BREAK
                );
    }

    private boolean canInteract(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.INTERACT
                );
    }

    private boolean canInteractEntity(Player player, Entity entity) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(entity.getLocation()),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.INTERACT
                );
    }

    private boolean canDamageEntity(Player player, Entity entity) {
        final StateFlag flag;
        if (Entities.isHostile(entity)) flag = Flags.MOB_DAMAGE;
        else if (Entities.isNonHostile(entity)) flag = Flags.DAMAGE_ANIMALS;
        else flag = Flags.INTERACT;
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(entity.getLocation()),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        entity instanceof Player ? Flags.PVP : flag
                );
    }

    private boolean canOpenContainer(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.CHEST_ACCESS
                );
    }

    private boolean canOpenDoor(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.INTERACT
                );
    }

    private boolean canUseButton(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.INTERACT
                );
    }

    private boolean canUsePressurePlate(Player player, Location location) {
        return container.createQuery()
                .testBuild(
                        BukkitAdapter.adapt(location),
                        WorldGuardPlugin.inst().wrapPlayer(player),
                        Flags.INTERACT
                );
    }
}
