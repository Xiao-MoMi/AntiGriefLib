repositories {
    ivy("https://github.com/SaberLLC/Saber-Factions/releases/download/") {
        patternLayout { artifact("[revision]/[artifact].[ext]") }
        metadataSources { artifact() }
        content { includeModule("com.github.SaberLLC", "SaberFactions") }
    }
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")                 // Paper
    maven("https://jitpack.io/")                                              // SimpleClaimSystem API
    maven("https://repo.codemc.org/repository/maven-public/")                 // NBTAPI
}

@Suppress
dependencies {
    implementation(project(":common"))
    compileOnly("io.papermc.paper:paper-api:1.20.4-R0.1-SNAPSHOT")                // Paper
    compileOnly("com.github.SaberLLC:SaberFactions:4.2.5-STABLE")                 // SaberFactions
    compileOnly("com.github.Xyness:SimpleClaimSystem-API:v2.7.1")                 // SimpleClaimSystemV2
    compileOnly(files("libs/PlotSquared-pruned.jar"))                    // PlotSquaredV5
}
