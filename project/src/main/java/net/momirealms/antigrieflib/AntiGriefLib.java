package net.momirealms.antigrieflib;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.logging.Level;

public final class AntiGriefLib {
    private final JavaPlugin plugin;
    private final AntiGriefCompatibility[] providers;
    private final boolean ignoreOP;
    private final boolean silentLogs;
    private final boolean suppressErrors;
    private final String bypassPermission;

    /**
     * Inner constructor
     */
    private AntiGriefLib(JavaPlugin plugin,
                         AntiGriefCompatibility[] providers,
                         boolean ignoreOP,
                         boolean silentLogs,
                         boolean logErrors,
                         String bypassPermission) {
        this.plugin = plugin;
        this.providers = providers;
        this.ignoreOP = ignoreOP;
        this.silentLogs = silentLogs;
        this.suppressErrors = logErrors;
        this.bypassPermission = bypassPermission;
    }

    @NotNull
    public AntiGriefCompatibility[] providers() {
        return this.providers;
    }

    @Nullable
    public String bypassPermission() {
        return bypassPermission;
    }

    @NotNull
    public JavaPlugin plugin() {
        return plugin;
    }

    /**
     * Get a builder
     *
     * @param plugin plugin
     * @return builder
     */
    public static Builder builder(JavaPlugin plugin) {
        return new Builder(plugin);
    }

    /**
     * Detects if a player has permission to perform a flag
     *
     * @param player player
     * @param flag flag
     * @param value value
     * @return has perm or not
     * @param <T> flag value type
     */
    public <T> boolean test(Player player, @NotNull Flag<T> flag, T value) {
        if (this.ignoreOP && player.isOp()) return true;
        if (this.bypassPermission != null && player.hasPermission(this.bypassPermission)) return true;
        try {
            for (AntiGriefCompatibility antiGrief : this.providers) {
                if (!antiGrief.test(player, flag, value)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            if (!this.suppressErrors) {
                throw new AntiGriefException(e);
            }
            return false;
        }
    }

    public static class Builder {
        private final Map<String, AntiGriefCompatibility> byId = new HashMap<>();
        private final JavaPlugin plugin;
        private boolean ignoreOP = false;
        private boolean silentLogs = false;
        private boolean suppressErrors = false;
        private String bypassPermission = null;
        private Predicate<Plugin> exclude = (p) -> false;

        public Builder(JavaPlugin plugin) {
            this.plugin = plugin;
        }

        public Builder ignoreOP(boolean ignoreOP) {
            this.ignoreOP = ignoreOP;
            return this;
        }

        public Builder bypassPermission(String bypassPermission) {
            this.bypassPermission = bypassPermission;
            return this;
        }

        public Builder silentLogs(boolean silent) {
            this.silentLogs = silent;
            return this;
        }
        
        public Builder suppressErrors(boolean suppress) {
            this.suppressErrors = suppress;
            return this;
        }
        
        public Builder exclude(@NotNull Predicate<Plugin> exclude) {
            this.exclude = exclude;
            return this;
        }

        public Builder register(@NotNull AntiGriefCompatibility antiGrief) {
            AntiGriefCompatibility previous = this.byId.get(antiGrief.id());
            if (previous != null && previous != antiGrief) {
                throw new IllegalStateException("AntiGriefCompatibility '" + antiGrief.id() + "' has already been registered");
            }
            antiGrief.init();
            this.byId.put(antiGrief.id(), antiGrief);
            this.logHookInternal(antiGrief);
            return this;
        }

        @Nullable
        public Builder removeById(String id) {
            this.byId.remove(id);
            return this;
        }

        public AntiGriefLib build() {
            this.detectSupportedPlugins(s -> {
                try {
                    AntiGriefCompatibility compatibility = s.get();
                    this.register(compatibility);
                } catch (Throwable t) {
                    if (!this.suppressErrors) {
                        this.plugin.getLogger().log(Level.SEVERE, "Please report this error on https://github.com/Xiao-MoMi/AntiGriefLib/issues", t);
                    }
                }
            });
            return new AntiGriefLib(
                    this.plugin,
                    this.byId.values().toArray(new AntiGriefCompatibility[0]),
                    this.ignoreOP,
                    this.silentLogs,
                    this.suppressErrors,
                    this.bypassPermission
            );
        }
        
        private boolean isIncluded(Plugin plugin) {
            return !this.exclude.test(plugin);
        }

        private void logHookInternal(AntiGriefCompatibility plugin) {
            if (this.silentLogs) return;
            this.plugin.getLogger().info("[AntiGriefLib] Enabled " + plugin.plugin().getName() + " compatibility.");
        }
        
        private Optional<Plugin> getOptionalPlugin(String name) {
            return Optional.ofNullable(Bukkit.getPluginManager().getPlugin(name)).filter(this::isIncluded);
        }

        private boolean classExists(@NotNull final String clazz) {
            try {
                Class.forName(clazz.replace("{}", "."));
                return true;
            } catch (Throwable e) {
                return false;
            }
        }

        @SuppressWarnings("deprecation")
        private void detectSupportedPlugins(Consumer<Supplier<AntiGriefCompatibility>> consumer) {
            getOptionalPlugin("vane-regions").ifPresent(plugin -> {
                if (classExists("org{}oddlama{}vane{}regions{}Regions")) {
                    consumer.accept(() -> new VaneRegionsCompatibility(plugin));
                }
            });
            getOptionalPlugin("WorldGuard").ifPresent(plugin -> {
                if (classExists("com{}sk89q{}worldguard{}WorldGuard")) {
                    consumer.accept(() -> new WorldGuardCompatibility(plugin));
                }
            });
            getOptionalPlugin("Kingdoms").ifPresent(plugin -> {
                if (classExists("org{}kingdoms{}constants{}land{}Land")) {
                    consumer.accept(() -> new KingdomsCompatibility(plugin));
                }
            });
            getOptionalPlugin("Lands").ifPresent(plugin -> {
                if (classExists("me{}angeschossen{}lands{}api{}LandsIntegration")) {
                    consumer.accept(() -> new LandsCompatibility(plugin, this.plugin));
                }
            });
            getOptionalPlugin("IridiumSkyblock").ifPresent(plugin -> {
                if (classExists("com{}iridium{}iridiumskyblock{}api{}IridiumSkyblockAPI")) {
                    if (plugin.getDescription().getVersion().startsWith("4")) {
                        consumer.accept(() -> new IridiumSkyblockCompatibility(plugin));
                    }
                }
            });
            getOptionalPlugin("Oneblock").ifPresent(plugin -> {
                if (classExists("oneblock{}IslandCoordinateCalculator")) {
                    consumer.accept(() -> new OneBlockCompatibility(plugin));
                }
            });
            getOptionalPlugin("CrashClaim").ifPresent(plugin -> {
                if (classExists("net{}crashcraft{}crashclaim{}CrashClaim")) {
                    consumer.accept(() -> new CrashClaimCompatibility(plugin));
                }
            });
            getOptionalPlugin("GriefDefender").ifPresent(plugin -> {
                if (classExists("com{}griefdefender{}api{}GriefDefender")) {
                    consumer.accept(() -> new GriefDefenderCompatibility(plugin));
                }
            });
            getOptionalPlugin("Homestead").ifPresent(plugin -> {
                if (classExists("me{}tayebyassine{}homestead{}listeners{}util{}RegionProtection")) {
                    consumer.accept(() -> new HomesteadCompatibility(plugin));
                }
            });
            getOptionalPlugin("HuskClaims").ifPresent(plugin -> {
                if (classExists("net{}william278{}huskclaims{}api{}BukkitHuskClaimsAPI")) {
                    consumer.accept(() -> new HuskClaimsCompatibility(plugin));
                }
            });
            getOptionalPlugin("BentoBox").ifPresent(plugin -> {
                if (classExists("world{}bentobox{}bentobox{}BentoBox")) {
                    consumer.accept(() -> new BentoBoxCompatibility(plugin));
                }
            });
            getOptionalPlugin("HuskTowns").ifPresent(plugin -> {
                if (classExists("net{}william278{}husktowns{}api{}BukkitHuskTownsAPI")) {
                    consumer.accept(() -> new HuskTownsCompatibility(plugin));
                }
            });
            getOptionalPlugin("PlotSquared").ifPresent(plugin -> {
                if (classExists("com{}plotsquared{}bukkit{}util{}BukkitUtil")) {
                    switch (plugin.getDescription().getVersion().charAt(0)) {
                        case '5' -> consumer.accept(() -> new PlotSquaredV5Compatibility(plugin));
                        case '6', '7' -> consumer.accept(() -> new PlotSquaredV6V7Compatibility(plugin));
                    }
                }
            });
            getOptionalPlugin("Residence").ifPresent(plugin -> {
                if (classExists("com{}bekvon{}bukkit{}residence{}Residence")) {
                    consumer.accept(() -> new ResidenceCompatibility(plugin));
                }
            });
            getOptionalPlugin("SuperiorSkyblock2").ifPresent(plugin -> {
                if (classExists("com{}bgsoftware{}superiorskyblock{}SuperiorSkyblockPlugin")) {
                    consumer.accept(() -> new SuperiorSkyblockCompatibility(plugin));
                }
            });
            getOptionalPlugin("Towny").ifPresent(plugin -> {
                if (classExists("com{}palmergames{}bukkit{}towny{}TownyAPI")) {
                    consumer.accept(() -> new TownyCompatibility(plugin));
                }
            });
            /* FabledSkyBlock API currently unavailable.
            getOptionalPlugin("FabledSkyBlock").ifPresent(plugin -> {
                if (classExists("com{}craftaro{}skyblock{}api{}SkyBlockAPI")) {
                    consumer.accept(() -> new FabledSkyBlockCompatibility(plugin));
                }
            });
            */
            getOptionalPlugin("GriefPrevention").ifPresent(plugin -> {
                if (classExists("me{}ryanhamshire{}GriefPrevention{}Claim")) {
                    consumer.accept(() -> new GriefPreventionCompatibility(plugin));
                }
            });
            getOptionalPlugin("RedProtect").ifPresent(plugin -> {
                if (classExists("br{}net{}fabiozumbi12{}RedProtect{}Bukkit{}API{}RedProtectAPI")) {
                    consumer.accept(() -> new RedProtectCompatibility(plugin));
                }
            });
            getOptionalPlugin("Landlord").ifPresent(plugin -> {
                if (classExists("biz{}princeps{}landlord{}api{}ILandLord")) {
                    consumer.accept(() -> new LandlordCompatibility(plugin));
                }
            });
            getOptionalPlugin("LWC").ifPresent(plugin -> {
                if (classExists("com{}griefcraft{}lwc{}LWC")) {
                    consumer.accept(() -> new LWCXCompatibility(plugin));
                }
            });
            getOptionalPlugin("uSkyBlock").ifPresent(plugin -> {
                if (classExists("us{}talabrek{}ultimateskyblock{}api{}uSkyBlockAPI")) {
                    consumer.accept(() -> new USkyBlockCompatibility(plugin));
                }
            });
            getOptionalPlugin("XClaim").ifPresent(plugin -> {
                if (classExists("codes{}wasabi{}xclaim{}api{}Claim")) {
                    consumer.accept(() -> new XClaimCompatibility(plugin));
                }
            });
            getOptionalPlugin("UltimateClaims").ifPresent(plugin -> {
                if (classExists("com{}songoda{}ultimateclaims{}member{}ClaimPerm")) {
                    consumer.accept(() -> new UltimateClaimsCompatibility(plugin));
                }
            });
            getOptionalPlugin("UltimateClans").ifPresent(plugin -> {
                if (classExists("me{}ulrich{}clans{}Clans")) {
                    consumer.accept(() -> new UltimateClansCompatibility(plugin));
                }
            });
            getOptionalPlugin("PreciousStones").ifPresent(plugin -> {
                if (classExists("net{}sacredlabyrinth{}Phaed{}PreciousStones{}api{}Api")) {
                    consumer.accept(() -> new PreciousStonesCompatibility(plugin));
                }
            });
            getOptionalPlugin("Dominion").ifPresent(plugin -> {
                if (classExists("cn{}lunadeer{}dominion{}api{}DominionAPI")) {
                    consumer.accept(() -> new DominionCompatibility(plugin));
                }
            });
            getOptionalPlugin("FactionsUUID").ifPresent(plugin -> {
                if (classExists("dev{}kitteh{}factions{}protection{}Protection")) {
                    consumer.accept(() -> new FactionsUUIDV4Compatibility(plugin));
                }
            });
            getOptionalPlugin("Factions").ifPresent(plugin -> {
                if (classExists("com{}massivecraft{}factions{}zcore{}fperms{}PermissableAction")) {
                    consumer.accept(() -> new SaberFactionsCompatibility(plugin));
                }
                if (classExists("com{}massivecraft{}factions{}perms{}PermissibleActions")) {
                    consumer.accept(() -> new FactionsUUIDCompatibility(plugin));
                }
            });
            getOptionalPlugin("NoBuildPlus").ifPresent(plugin -> {
                if (classExists("p1xel{}nobuildplus{}NoBuildPlus")) {
                    consumer.accept(() -> new NoBuildPlusCompatibility(plugin));
                }
            });
            getOptionalPlugin("Protect").ifPresent(plugin -> {
                if (classExists("net{}thenextlvl{}protect{}ProtectPlugin")) {
                    consumer.accept(() -> new ProtectCompatibility(plugin));
                }
            });
            getOptionalPlugin("SimpleClaimSystem").ifPresent(plugin -> {
                if (classExists("fr{}xyness{}SimpleClaimSystem{}API{}SCS_API")) {
                    consumer.accept(() -> new SimpleClaimSystemV2Compatibility(plugin));
                } else if (classExists("fr{}xyness{}SCS{}API{}SimpleClaimSystemAPI")) {
                    consumer.accept(() -> new SimpleClaimSystemV1Compatibility(plugin));
                }
            });
            getOptionalPlugin("LandClaimPlugin").ifPresent(plugin -> {
                if (classExists("org{}ayosynk{}landClaimPlugin{}api{}LandClaimAPI")) {
                    consumer.accept(() -> new LandClaimPluginCompatibility(plugin));
                }
            });
        }
    }
}
