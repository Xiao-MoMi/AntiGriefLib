repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")                 // Paper, PlotSquared
    maven("https://maven.enginehub.org/repo/")                                // WorldGuard
    maven("https://jitpack.io/")                                              // Lands, GriefPrevention, NoBuildPlus
    maven("https://nexus.iridiumdevelopment.net/repository/maven-releases/")  // IridiumSkyBlock
    maven("https://repo.codemc.org/repository/maven-public/")                 // BentoBox, LWCX
    maven("https://repo.glaremasters.me/repository/bloodshot/")               // GriefDefender
    maven("https://repo.william278.net/releases/")                            // HuskTowns, HuskClaims
    maven("https://repo.bg-software.com/repository/api/")                     // SuperiorSkyBlock
    maven("https://repo.glaremasters.me/repository/towny/")                   // Towny
    maven("https://repo.songoda.com/repository/minecraft-plugins/")           // FabledSkyBlock, UltimateClaims
    maven("https://ci.ender.zone/plugin/repository/everything/")              // FactionsUUID
    maven("https://s01.oss.sonatype.org/content/repositories/snapshots/")     // RedProtect
    maven("https://eldonexus.de/repository/maven-releases/")                  // Landlord
    maven("https://www.uskyblock.ovh/maven/uskyblock/")                       // uSkyBlock
}

@Suppress
dependencies {
    implementation(project(":common"))
    implementation(project(":conflict-packages"))                     // SaberFactions

    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")                // Paper
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.9")                   // WorldGuard
    compileOnly("com.github.angeschossen:LandsAPI:7.17.2")                        // Lands
    compileOnly("com.iridium:IridiumSkyblock:4.1.5")                              // IridiumSkyBlock
    compileOnly("world.bentobox:bentobox:2.1.0-SNAPSHOT")                         // BentoBox
    compileOnly("com.griefdefender:api:2.1.0-SNAPSHOT")                           // GriefDefender
    compileOnly("net.william278.husktowns:husktowns-bukkit:3.1.4")                // HuskTowns
    compileOnly("net.william278.huskclaims:huskclaims-bukkit:1.5.10")             // HuskClaims
    compileOnly("com.intellectualsites.plotsquared:plotsquared-bukkit:7.3.5")     // PlotSquared
    compileOnly("com.bgsoftware:SuperiorSkyblockAPI:2026.1")                      // SuperiorSkyBlock2 - API
    compileOnly("com.palmergames.bukkit.towny:towny:0.101.2.5")                   // Towny
    compileOnly("com.craftaro:FabledSkyBlock:3.0.4")                              // FabledSkyBlock
    compileOnly("com.craftaro:UltimateClaims:2.2.1")                              // UltimateClaims
    compileOnly("com.github.TechFortress:GriefPrevention:16.18.2")                // GriefPrevention
    compileOnly("com.massivecraft:Factions:1.6.9.5-U0.6.40")                      // FactionsUUID
    compileOnly("biz.princeps:landlord-core:4.365")                               // Landlord
    compileOnly("io.github.ulrichbr:UltimateClans:9.1.3-BETA-2.0-RELEASE")         // UltimateClans
    compileOnly("cn.lunadeer:DominionAPI:4.6.0")                                  // UltimateClans
    compileOnly("com.github.Ez4p1xEL:NoBuildPlus:1.7.0")                         // NoBuildPlus
    compileOnly("com.github.Xyness:SimpleClaimSystem:1.13")                       // SimpleClaimSystemV1
    compileOnly("com.griefcraft:lwc:2.4.2") { isTransitive = false }             // LWCX

    compileOnly(files("libs/Residence-pruned.jar"))                        // Residence
    compileOnly(files("libs/KingdomsX-pruned.jar"))                        // KingdomsX
    compileOnly(files("libs/CrashClaim-pruned.jar"))                       // CrashClaim
    compileOnly(files("libs/XClaim.jar"))                                  // XClaim
    compileOnly(files("libs/SuperiorSkyblock2-2026.1.jar"))                // SuperiorSkyBlock2 - Plugin
    compileOnly(files("libs/uSkyBlock-3.0.0.jar"))                         // uSkyBlock
    compileOnly(files("libs/PreciousStones-1.17.1.2.jar"))                 // PreciousStones
    compileOnly(files("libs/hClaims-pruned.jar"))                          // hClaims
    compileOnly(files("libs/protect-3.4.1.jar"))                           // Protect
    compileOnly(files("libs/BellClaims-0.5.1.jar"))                        // BellClaims
    compileOnly(files("libs/LandClaimPlugin-2.5.0.jar"))                   // LandClaimPlugin

    compileOnly("io.github.fabiozumbi12.RedProtect:RedProtect-Core:8.1.1") { exclude(group = "*") }        // RedProtect
    compileOnly("io.github.fabiozumbi12.RedProtect:RedProtect-Spigot:8.1.1") { exclude(group = "*") }      // RedProtect
}

java {
    withSourcesJar()
}

artifacts {
    archives(tasks.shadowJar)
}

tasks {
    shadowJar {
        archiveClassifier = ""
        archiveFileName = "AntiGriefLib-${rootProject.properties["project_version"]}.jar"
    }
}

publishing {
    repositories {
        maven {
            name = "XiaoMoMi"
            url = uri("https://repo.momirealms.net/releases")
            credentials(PasswordCredentials::class)
        }
    }
    publications {
        create<MavenPublication>("mavenJava") {
            groupId = "net.momirealms"
            artifactId = "antigrieflib"
            version = rootProject.properties["project_version"].toString()
            artifact(tasks["sourcesJar"])
            from(components["shadow"])
        }
    }
}