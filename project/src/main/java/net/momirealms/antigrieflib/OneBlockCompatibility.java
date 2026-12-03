package net.momirealms.antigrieflib;

import oneblock.IslandOrigin;
import oneblock.OneBlock;
import oneblock.PlayerInfo;
import oneblock.worldguard.OBWorldGuard;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class OneBlockCompatibility extends AbstractMemberAntiGriefCompatibility {
    private final OneBlock oneBlock;

    OneBlockCompatibility(Plugin plugin) {
        super(plugin);
        this.oneBlock = (OneBlock) plugin;
    }

    @Override
    public void init() {
    }

    @Override
    public boolean isMemberOrWild(Player player, Location location) {
        if (!oneBlock.isEnabled() || OBWorldGuard.isEnabled()) return true;

        IslandOrigin origin = OneBlock.origin();
        if (origin.world() == null || !origin.world().equals(location.getWorld()) || origin.offset() == 0 || PlayerInfo.size() == 0) return true;

        // OneBlock returns the nearest island even when the target is in the wilderness.
        int islandId = oneBlock.findNearestRegionId(location);
        int[] center = oneBlock.getIslandCoordinates(islandId);
        if (!oneBlock.isWithinIslandBounds(location, center[0], center[1])) return true;

        return PlayerInfo.get(islandId).uuid == null || PlayerInfo.getId(player.getUniqueId()) == islandId;
    }
}
