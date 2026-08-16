package net.momirealms.antigrieflib;

import fr.xyness.SCS.API.SimpleClaimSystemAPI_Provider;
import fr.xyness.SCS.SimpleClaimSystem;
import fr.xyness.SCS.Types.Claim;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class SimpleClaimSystemV1Compatibility extends AbstractMemberAntiGriefCompatibility {

    public SimpleClaimSystemV1Compatibility(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void init() {
        SimpleClaimSystem simpleClaimSystem = (SimpleClaimSystem) Bukkit.getPluginManager().getPlugin("SimpleClaimSystem");
        SimpleClaimSystemAPI_Provider.initialize(simpleClaimSystem);
    }

    @Override
    public boolean isMemberOrWild(Player player, Location location) {
        try {
            Claim claim = SimpleClaimSystemAPI_Provider.getAPI().getClaimAtChunk(location.getChunk());
            if (claim == null) return true;
            return claim.isMember(player.getUniqueId()) || player.getUniqueId().equals(claim.getUUID());
        } catch (Throwable t) {
            return true;
        }
    }
}
