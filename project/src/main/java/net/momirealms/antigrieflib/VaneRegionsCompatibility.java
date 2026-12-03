package net.momirealms.antigrieflib;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.oddlama.vane.regions.Regions;
import org.oddlama.vane.regions.region.EnvironmentSetting;
import org.oddlama.vane.regions.region.Region;
import org.oddlama.vane.regions.region.RegionGroup;
import org.oddlama.vane.regions.region.Role;
import org.oddlama.vane.regions.region.RoleSetting;

final class VaneRegionsCompatibility extends AbstractAntiGriefCompatibility {
    private final Regions regions;

    VaneRegionsCompatibility(Plugin plugin) {
        super(plugin);
        this.regions = (Regions) plugin;
    }

    @Override
    public void init() {
        registerFlagTester(Flag.PLACE, (player, location) -> allowed(player, location, RoleSetting.BUILD));
        registerFlagTester(Flag.BREAK, (player, location) -> allowed(player, location, RoleSetting.BUILD));
        registerFlagTester(Flag.INTERACT, (player, location) -> allowed(player, location, RoleSetting.USE));
        registerFlagTester(Flag.INTERACT_ENTITY, this::canInteractEntity);
        registerFlagTester(Flag.DAMAGE_ENTITY, this::canDamageEntity);
        registerFlagTester(Flag.OPEN_CONTAINER, this::canOpenContainer);
        registerFlagTester(Flag.OPEN_DOOR, (player, location) -> allowed(player, location, RoleSetting.USE));
        registerFlagTester(Flag.USE_BUTTON, (player, location) -> allowed(player, location, RoleSetting.USE));
        registerFlagTester(Flag.USE_PRESSURE_PLATE, (player, location) -> allowed(player, location, RoleSetting.USE));
    }

    private RegionGroup groupAt(Location location) {
        if (!regions.isEnabled() || !regions.enabled()) return null;
        Region region = regions.regionAt(location);
        return region == null ? null : region.regionGroup(regions);
    }

    private Role roleAt(Player player, Location location) {
        RegionGroup group = groupAt(location);
        return group == null ? null : group.getRole(player.getUniqueId());
    }

    private boolean allowed(Player player, Location location, RoleSetting setting) {
        Role role = roleAt(player, location);
        return role == null || role.getSetting(setting);
    }

    private boolean canOpenContainer(Player player, Location location) {
        Role role = roleAt(player, location);
        // Opening a block container requires USE. Vane can separately restrict viewing its inventory.
        return role == null || (role.getSetting(RoleSetting.USE)
                && (!regions.getConfigProhibitViewingContainers() || role.getSetting(RoleSetting.CONTAINER)));
    }

    private boolean canInteractEntity(Player player, Entity entity) {
        if (entity instanceof ArmorStand) return allowed(player, entity.getLocation(), RoleSetting.BUILD);
        if (entity.getType() == EntityType.ITEM_FRAME) return allowed(player, entity.getLocation(), RoleSetting.CONTAINER);
        return true;
    }

    private boolean canDamageEntity(Player player, Entity entity) {
        if (entity instanceof Player victim) {
            return player.equals(victim) || (allowsPvp(player.getLocation()) && allowsPvp(victim.getLocation()));
        }
        if (entity instanceof ItemFrame frame && frame.getItem().getType() != Material.AIR) {
            // A hit removes the displayed item; vane 1.23.0 checks CONTAINER only for regular frames.
            return frame.getType() != EntityType.ITEM_FRAME || allowed(player, frame.getLocation(), RoleSetting.CONTAINER);
        }
        if (entity instanceof Hanging || entity instanceof ArmorStand) return allowed(player, entity.getLocation(), RoleSetting.BUILD);
        return true;
    }

    private boolean allowsPvp(Location location) {
        RegionGroup group = groupAt(location);
        return group == null || group.getSetting(EnvironmentSetting.PVP);
    }
}
