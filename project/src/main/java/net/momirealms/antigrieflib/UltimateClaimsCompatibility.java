package net.momirealms.antigrieflib;

import com.songoda.ultimateclaims.UltimateClaims;
import com.songoda.ultimateclaims.claim.Claim;
import com.songoda.ultimateclaims.member.ClaimPerm;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class UltimateClaimsCompatibility extends AbstractAntiGriefCompatibility {

    private final UltimateClaims ultimateClaims;

    public UltimateClaimsCompatibility(Plugin plugin) {
        super(plugin);
        this.ultimateClaims = (UltimateClaims) plugin;
    }

    @Override
    public void init() {
        registerFlagTester(Flag.PLACE, (player, location) -> canUse(player, location, ClaimPerm.PLACE));
        registerFlagTester(Flag.BREAK, (player, location) -> canUse(player, location, ClaimPerm.BREAK));
        registerFlagTester(Flag.INTERACT, (player, location) -> canUse(player, location, ClaimPerm.INTERACT));
        registerFlagTester(Flag.INTERACT_ENTITY, (player, entity) -> canUse(player, entity.getLocation(), entity.getType() == EntityType.VILLAGER ? ClaimPerm.TRADING : ClaimPerm.INTERACT));
        registerFlagTester(Flag.DAMAGE_ENTITY, (player, entity) -> canUse(player, entity.getLocation(), ClaimPerm.MOB_KILLING));
        registerFlagTester(Flag.OPEN_CONTAINER, (player, location) -> canUse(player, location, ClaimPerm.INTERACT));
        registerFlagTester(Flag.OPEN_DOOR, (player, location) -> canUse(player, location, ClaimPerm.DOORS));
        registerFlagTester(Flag.USE_BUTTON, (player, location) -> canUse(player, location, ClaimPerm.REDSTONE));
        registerFlagTester(Flag.USE_PRESSURE_PLATE, (player, location) -> canUse(player, location, ClaimPerm.REDSTONE));
    }

    private boolean canUse(Player player, Location location, ClaimPerm permission) {
        Claim claim = ultimateClaims.getClaimManager().getClaim(location.getChunk());
        return claim == null || claim.playerHasPerms(player, permission);
    }
}
