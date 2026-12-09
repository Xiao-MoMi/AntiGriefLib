package net.momirealms.antigrieflib;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.service.region.InteractionResult;
import com.bgsoftware.superiorskyblock.api.service.region.RegionManagerService;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

final class SuperiorSkyblockCompatibility extends AbstractAntiGriefCompatibility {

    private RegionManagerService regionManager;

    public SuperiorSkyblockCompatibility(Plugin plugin) {
        super(plugin);
    }

    @SuppressWarnings("DuplicatedCode")
    @Override
    public void init() {
        regionManager = Objects.requireNonNull(plugin.getServer().getServicesManager().load(RegionManagerService.class), "SuperiorSkyblock2 region manager is unavailable");
        registerFlagTester(Flag.PLACE, this::canPlace);
        registerFlagTester(Flag.BREAK, this::canBreak);
        registerFlagTester(Flag.INTERACT, this::canInteract);
        registerFlagTester(Flag.INTERACT_ENTITY, this::canInteractEntity);
        registerFlagTester(Flag.DAMAGE_ENTITY, this::canDamageEntity);
        registerFlagTester(Flag.OPEN_CONTAINER, this::canInteract);
        registerFlagTester(Flag.OPEN_DOOR, this::canInteract);
        registerFlagTester(Flag.USE_BUTTON, this::canInteract);
        registerFlagTester(Flag.USE_PRESSURE_PLATE, this::canUsePressurePlate);
    }

    private boolean canPlace(Player player, Location location) {
        return SuperiorSkyblockAPI.getIslandAt(location) == null
                || regionManager.handleBlockPlace(SuperiorSkyblockAPI.getPlayer(player), location.getBlock()) == InteractionResult.SUCCESS;
    }

    private boolean canBreak(Player player, Location location) {
        return SuperiorSkyblockAPI.getIslandAt(location) == null
                || regionManager.handleBlockBreak(SuperiorSkyblockAPI.getPlayer(player), location.getBlock()) == InteractionResult.SUCCESS;
    }

    private boolean canInteract(Player player, Location location) {
        return canInteract(player, location, Action.RIGHT_CLICK_BLOCK);
    }

    private boolean canUsePressurePlate(Player player, Location location) {
        return canInteract(player, location, Action.PHYSICAL);
    }

    private boolean canInteract(Player player, Location location, Action action) {
        return SuperiorSkyblockAPI.getIslandAt(location) == null
                || regionManager.handleBlockInteract(SuperiorSkyblockAPI.getPlayer(player), location.getBlock(), action, null) == InteractionResult.SUCCESS;
    }

    private boolean canInteractEntity(Player player, Entity entity) {
        return SuperiorSkyblockAPI.getIslandAt(entity.getLocation()) == null
                || regionManager.handleEntityInteract(SuperiorSkyblockAPI.getPlayer(player), entity, null) == InteractionResult.SUCCESS;
    }

    private boolean canDamageEntity(Player player, Entity entity) {
        return SuperiorSkyblockAPI.getIslandAt(entity.getLocation()) == null
                || regionManager.handleEntityDamage(player, entity) == InteractionResult.SUCCESS;
    }
}
