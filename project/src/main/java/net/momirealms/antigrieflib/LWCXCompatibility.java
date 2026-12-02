package net.momirealms.antigrieflib;

import com.griefcraft.lwc.LWC;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

final class LWCXCompatibility extends AbstractAntiGriefCompatibility {
    private LWC lwc;

    public LWCXCompatibility(Plugin plugin) {
        super(plugin);
    }

    @Override
    public void init() {
        lwc = LWC.getInstance();
        registerFlagTester(Flag.BREAK, this::canBreak);
        registerFlagTester(Flag.INTERACT, this::canAccess);
        registerFlagTester(Flag.OPEN_CONTAINER, this::canAccess);
        registerFlagTester(Flag.OPEN_DOOR, this::canAccess);
        registerFlagTester(Flag.USE_BUTTON, this::canAccess);
        registerFlagTester(Flag.USE_PRESSURE_PLATE, this::canAccess);
    }

    private boolean canBreak(Player player, Location location) {
        return lwc.canAdminProtection(player, lwc.findProtection(location));
    }

    private boolean canAccess(Player player, Location location) {
        return lwc.canAccessProtection(player, lwc.findProtection(location));
    }
}
