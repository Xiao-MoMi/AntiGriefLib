package net.momirealms.antigrieflib;

import me.tayebyassine.homestead.flags.PlayerFlag;
import me.tayebyassine.homestead.flags.WildernessFlags;
import me.tayebyassine.homestead.listeners.util.RegionProtection;
import me.tayebyassine.homestead.managers.ChunkManager;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Painting;
import org.bukkit.entity.Player;
import org.bukkit.entity.Vehicle;
import org.bukkit.entity.Villager;
import org.bukkit.plugin.Plugin;

final class HomesteadCompatibility extends AbstractAntiGriefCompatibility {

    HomesteadCompatibility(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void init() {
        registerFlagTester(Flag.PLACE, (player, loc) -> allowed(player, loc, PlayerFlag.PLACE_BLOCKS));
        registerFlagTester(Flag.BREAK, (player, loc) -> allowed(player, loc, PlayerFlag.BREAK_BLOCKS));
        registerFlagTester(Flag.INTERACT, (player, loc) -> allowed(player, loc, PlayerFlag.GENERAL_INTERACTION));
        registerFlagTester(Flag.INTERACT_ENTITY, this::canInteractEntity);
        registerFlagTester(Flag.DAMAGE_ENTITY, this::canDamageEntity);
        registerFlagTester(Flag.OPEN_CONTAINER, (player, loc) -> allowed(player, loc, PlayerFlag.CONTAINERS));
        registerFlagTester(Flag.OPEN_DOOR, this::canOpenDoor);
        registerFlagTester(Flag.USE_BUTTON, (player, loc) -> allowed(player, loc, PlayerFlag.BUTTONS));
        registerFlagTester(Flag.USE_PRESSURE_PLATE, (player, loc) -> allowed(player, loc, PlayerFlag.PRESSURE_PLATES));
    }

    private boolean allowed(Player player, Location location, PlayerFlag flag) {
        Chunk chunk = location.getChunk();
        // Homestead applies world-specific wilderness flags before its region and subarea checks.
        if (!ChunkManager.isChunkClaimed(chunk) && !WildernessFlags.isPlayerFlagAllowed(chunk.getWorld(), flag)) {
            return false;
        }
        return RegionProtection.hasPermission(player, chunk, location, flag);
    }

    private boolean canOpenDoor(Player player, Location location) {
        Material type = location.getBlock().getType();
        if (Tag.TRAPDOORS.isTagged(type)) return allowed(player, location, PlayerFlag.TRAP_DOORS);
        if (Tag.FENCE_GATES.isTagged(type)) return allowed(player, location, PlayerFlag.FENCE_GATES);
        return allowed(player, location, PlayerFlag.DOORS);
    }

    private boolean canInteractEntity(Player player, Entity entity) {
        if (entity instanceof Player) return true;
        Location location = entity.getLocation();
        if (entity instanceof Villager) return allowed(player, location, PlayerFlag.TRADE_VILLAGERS);
        if (entity instanceof ArmorStand) return allowed(player, location, PlayerFlag.ARMOR_STANDS);
        if (entity instanceof ItemFrame) return allowed(player, location, PlayerFlag.ITEM_FRAME_INTERACTION);
        if (entity instanceof Vehicle || isCushion(entity)) return allowed(player, location, PlayerFlag.VEHICLES);
        return allowed(player, location, PlayerFlag.INTERACT_ENTITIES);
    }

    private boolean canDamageEntity(Player player, Entity entity) {
        Location location = entity.getLocation();
        if (entity instanceof Player) return allowed(player, location, PlayerFlag.PVP);
        if (entity instanceof ArmorStand || entity instanceof ItemFrame || entity instanceof Painting || isCushion(entity)) {
            return allowed(player, location, PlayerFlag.BREAK_BLOCKS);
        }
        if (entity instanceof Monster || entity instanceof IronGolem) return allowed(player, location, PlayerFlag.DAMAGE_HOSTILE_ENTITIES);
        if (entity instanceof Mob) return allowed(player, location, PlayerFlag.DAMAGE_PASSIVE_ENTITIES);
        if (entity instanceof Vehicle) return allowed(player, location, PlayerFlag.VEHICLES);
        return true;
    }

    private boolean isCushion(Entity entity) {
        return entity.getType().name().contains("CUSHION");
    }
}
