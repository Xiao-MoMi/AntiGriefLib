### Supported Plugins

[BentoBox](https://github.com/BentoBoxWorld/BentoBox) \
[CrashClaim](https://github.com/WhipDevelopment/CrashClaim) \
[Dominion](https://github.com/LunaDeerMC/Dominion) \
[FactionsUUID](https://factions.support/) \
[GriefDefender](https://docs.griefdefender.com/) \
[GriefPrevention](https://github.com/GriefPrevention/GriefPrevention) \
[Homestead](https://tayebyassine.github.io/Homestead/) \
[HuskClaims](https://github.com/WiIIiam278/HuskClaims) \
[HuskTowns](https://github.com/WiIIiam278/HuskTowns) \
[IridiumSkyBlock](https://github.com/Iridium-Development/IridiumSkyblock) \
[KingdomsX](https://github.com/CryptoMorin/KingdomsX) \
[LandClaimPlugin](https://github.com/synkfr/LandClaimPlugin) \
[Landlord](https://github.com/LandlordPlugin/LandLord) \
[Lands](https://wiki.incredibleplugins.com/lands) \
[LWCX](https://github.com/pop4959/LWCX) \
[NoBuildPlus](https://modrinth.com/plugin/nobuildplus) \
[OneBlock](https://github.com/MrMarL/OneBlock) \
[PlotSquared](https://github.com/IntellectualSites/PlotSquared) \
[PreciousStones](https://www.spigotmc.org/resources/preciousstones.5270/) \
[Protect](https://github.com/TheNextLvl-net/protect) \
[ProtectionStones](https://github.com/espidev/ProtectionStones) \
[RedProtect](https://github.com/FabioZumbi12/RedProtect) \
[Residence](https://www.zrips.net/residence/) \
[SaberFactions](https://github.com/SaberLLC/Saber-Factions) \
[SimpleClaimSystem](https://modrinth.com/plugin/simpleclaimsystem) \
[SuperiorSkyBlock](https://github.com/BG-Software-LLC/SuperiorSkyblock2) \
[Towny](https://github.com/TownyAdvanced/Towny) \
[UltimateClaims](https://songoda-reborn.com/plugins/ultimateclaims) \
[UltimateClans](https://builtbybit.com/resources/ultimate-clans.40390/) \
[vane-regions](https://github.com/oddlama/vane/blob/main/vane-regions/Module.md) \
[WorldGuard](https://enginehub.org/worldguard) \
[XClaim](https://github.com/WasabiThumb/xclaim)

### Use this project as dependency
Gradle (kts)
```kotlin
repositories {
    maven("https://repo.momirealms.net/releases/")
}
```
```kotlin
dependencies {
    implementation("net.momirealms:antigrieflib:{VERSION}") // check the version in gradle.properties
}
```

### API Guide

```kotlin
// Create a lib instance on plugin enable
val antiGrief: AntiGriefLib = AntiGriefLib.builder(javaPlugin)
    .ignoreOP(true)
    .silentLogs(false)
    .bypassPermission("myplugin.bypass")
    .suppressErrors(false)
    // remove the default WorldGuard compatibility implementation
    .exclude(java.util.function.Predicate {p: org.bukkit.plugin.Plugin -> p.name == "WorldGuard"})
    // register your own custom WorldGuard implementation, so you can use custom flags
    .register(MyCustomWorldGuardCompatibility())
    .build()

// use the api to check permissions
if (!antiGrief.test(player, Flag.PLACE, location)) {
    player.sendMessage(Component.text("You can't place it here!"))
}
```
