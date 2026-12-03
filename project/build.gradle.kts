repositories {
    ivy("https://github.com/FabioZumbi12/RedProtect/releases/download/") {
        patternLayout { artifact("v[revision]/[artifact]-[revision]-[classifier].[ext]") }
        metadataSources { artifact() }
        content { includeModule("io.github.fabiozumbi12.RedProtect", "RedProtect") }
    }
    maven("https://repo.incredibleplugins.com/releases/") { content { includeGroup("com.incredibleplugins") } }
    maven("https://repo.codemc.org/repository/bentoboxworld/") { content { includeGroup("world.bentobox") } }
    maven("https://dependency.download/releases/") { content { includeGroup("dev.kitteh") } }
    maven("https://api.modrinth.com/maven/") { content { includeGroup("maven.modrinth") } }
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")                 // Paper, PlotSquared
    maven("https://maven.enginehub.org/repo/")                                // WorldGuard
    maven("https://jitpack.io/")                                              // Towny, GriefPrevention
    maven("https://nexus.iridiumdevelopment.net/repository/maven-releases/")  // IridiumSkyBlock
    maven("https://repo.codemc.org/repository/maven-public/")                 // LWCX
    maven("https://repo.glaremasters.me/repository/bloodshot/")               // GriefDefender
    maven("https://repo.william278.net/releases/")                            // HuskTowns, HuskClaims
    maven("https://repo.bg-software.com/repository/api/")                     // SuperiorSkyBlock
    maven("https://eldonexus.de/repository/maven-releases/")                  // Landlord
    maven("https://www.uskyblock.ovh/maven/uskyblock/")                       // uSkyBlock
}

@Suppress
dependencies {
    implementation(project(":common"))
    implementation(project(":conflict-packages"))                     // SaberFactions

    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")                // Paper
    compileOnly("com.sk89q.worldguard:worldguard-bukkit:7.0.21")                   // WorldGuard
    compileOnly("com.incredibleplugins:lands-api:9.4.0")                          // Lands
    compileOnly("com.iridium:IridiumSkyblock:4.1.5")                              // IridiumSkyBlock
    compileOnly("world.bentobox:bentobox:3.25.0")                                 // BentoBox
    compileOnly("com.griefdefender:api:2.1.1-SNAPSHOT")                           // GriefDefender
    compileOnly("net.william278.husktowns:husktowns-bukkit:3.1.4")                // HuskTowns
    compileOnly("net.william278.huskclaims:huskclaims-bukkit:1.5.10")             // HuskClaims
    compileOnly("com.intellectualsites.plotsquared:plotsquared-bukkit:7.3.5")     // PlotSquared
    compileOnly("com.bgsoftware:SuperiorSkyblockAPI:2026.3")                      // SuperiorSkyBlock2 - API
    compileOnly("com.github.TownyAdvanced.Towny:towny:0.103.3.0")                 // Towny
    compileOnly("com.github.TechFortress:GriefPrevention:16.18.8")                // GriefPrevention
    compileOnly("dev.kitteh:factions:4.6.0") { isTransitive = false }             // FactionsUUID 4
    compileOnly("dev.kitteh:factionsuuid:0.7.0") { isTransitive = false }         // FactionsUUID legacy
    compileOnly("biz.princeps:landlord-core:4.365")                               // Landlord
    compileOnly("io.github.ulrichbr:UltimateClans:9.3.0-REV-1.0-RELEASE")         // UltimateClans
    compileOnly("cn.lunadeer:DominionAPI:4.9.7")                                  // Dominion
    compileOnly("maven.modrinth:nobuildplus:1.7.40")                              // NoBuildPlus
    compileOnly("maven.modrinth:simpleclaimsystem:1.13.1")                        // SimpleClaimSystemV1
    compileOnly("com.griefcraft:lwc:2.5.0") { isTransitive = false }             // LWCX

    compileOnly(files("libs/Residence-pruned.jar"))                        // Residence
    // compileOnly(files("libs/FabledSkyBlock-3.0.4.jar"))
    compileOnly(files("libs/UltimateClaims-3.10.1.jar"))                   // UltimateClaims
    compileOnly(files("libs/homestead-6.1.0.0.jar"))                       // Homestead
    compileOnly(files("libs/OneBlock-1.6.4.jar"))                          // OneBlock (MrMarL)
    compileOnly(files("libs/vane-core-1.23.0.jar", "libs/vane-regions-1.23.0.jar"))
    compileOnly(files("libs/KingdomsX-pruned.jar"))                        // KingdomsX
    compileOnly(files("libs/CrashClaim-pruned.jar"))                       // CrashClaim
    compileOnly(files("libs/XClaim.jar"))                                  // XClaim
    compileOnly(files("libs/SuperiorSkyblock2-2026.3.jar"))                // SuperiorSkyBlock2 - Plugin
    compileOnly(files("libs/uSkyBlock-3.0.0.jar"))                         // uSkyBlock
    compileOnly(files("libs/PreciousStones-1.17.1.2.jar"))                 // PreciousStones
    compileOnly(files("libs/hClaims-pruned.jar"))                          // hClaims
    compileOnly(files("libs/protect-3.4.1.jar"))                           // Protect
    compileOnly(files("libs/BellClaims-0.5.1.jar"))                        // BellClaims
    compileOnly(files("libs/LandClaimPlugin-2.5.0.jar"))                   // LandClaimPlugin

    compileOnly("io.github.fabiozumbi12.RedProtect:RedProtect:8.1.4:b11-release") // RedProtect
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
