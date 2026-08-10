package net.momirealms.antigrieflib;

import fr.xyness.SCS.API.SimpleClaimSystemAPI_Provider;
import fr.xyness.SCS.Types.Claim;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class SimpleClaimSystemV1Compatibility extends AbstractMemberAntiGriefCompatibility {

    public SimpleClaimSystemV1Compatibility(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void init() {
    }

    @Override
    public boolean isMemberOrWild(Player player, Location location) {
        Claim claim = SimpleClaimSystemAPI_Provider.getAPI().getClaimAtChunk(location.getChunk());
        if (claim == null) return true;
        return claim.isMember(player.getUniqueId()) || player.getUniqueId().equals(claim.getUUID());
    }
}
