package net.momirealms.antigrieflib;

import dev.kitteh.factions.permissible.PermissibleActions;
import dev.kitteh.factions.protection.Protection;
import dev.kitteh.factions.util.WorldUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class FactionsUUIDV4Compatibility extends AbstractAntiGriefCompatibility {

    FactionsUUIDV4Compatibility(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void init() {
        registerFlagTester(Flag.PLACE, (player, location) -> allowed(player, location, PermissibleActions.BUILD));
        registerFlagTester(Flag.BREAK, (player, location) -> allowed(player, location, PermissibleActions.DESTROY));
        registerFlagTester(Flag.INTERACT, (player, location) -> !WorldUtil.isEnabled(location) || !Protection.denyInteract(player, location, false));
        registerFlagTester(Flag.INTERACT_ENTITY, (player, entity) -> allowed(player, entity.getLocation(), PermissibleActions.CONTAINER));
        registerFlagTester(Flag.DAMAGE_ENTITY, (player, entity) -> !WorldUtil.isEnabled(entity) || !Protection.denyDamage(player, entity, false));
        registerFlagTester(Flag.OPEN_CONTAINER, (player, location) -> allowed(player, location, PermissibleActions.CONTAINER));
        registerFlagTester(Flag.OPEN_DOOR, (player, location) -> allowed(player, location, PermissibleActions.DOOR));
        registerFlagTester(Flag.USE_BUTTON, (player, location) -> allowed(player, location, PermissibleActions.BUTTON));
        registerFlagTester(Flag.USE_PRESSURE_PLATE, (player, location) -> allowed(player, location, PermissibleActions.PLATE));
    }

    private boolean allowed(Player player, Location location, PermissibleActions action) {
        return !WorldUtil.isEnabled(location) || !Protection.denyBuildOrDestroyBlock(player, location, action, false);
    }
}
