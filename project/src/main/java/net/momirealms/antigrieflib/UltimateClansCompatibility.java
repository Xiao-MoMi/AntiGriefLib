package net.momirealms.antigrieflib;

import me.ulrich.clans.Clans;
import me.ulrich.clans.interfaces.ClaimImplement;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Optional;

final class UltimateClansCompatibility extends AbstractMemberAntiGriefCompatibility {

    private Clans clans;

    public UltimateClansCompatibility(Plugin plugin) {
        super(plugin);
    }

    @SuppressWarnings("DuplicatedCode")
    @Override
    public void init() {
        this.clans = (Clans) Bukkit.getPluginManager().getPlugin("UltimateClans");
    }

    @Override
    public boolean isMemberOrWild(Player player, Location location) {
        Optional<ClaimImplement> claim = this.clans.getIntegrationAPI().getClaimAPI();
        if (claim.isEmpty()) {
            return true;
        }
        ClaimImplement implement = claim.get();
        return !implement.hasClaimLocation(location)
                || implement.canDestroyClaimLocation(player, location)
                || implement.isOwnerClaimLocation(player, location)
                || implement.isMemberClaimLocation(player, location);
    }
}
