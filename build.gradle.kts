plugins {
    id("java")
    id("dev.architectury.loom-no-remap") version "1.17.495" apply false
    id("architectury-plugin") version "3.5.170"
    id("com.gradleup.shadow") version "9.6.1" apply false
}

val MINECRAFT_VERSION = "26.4.1"
val MINECRAFT_MIN_VERSION = "26.4"
val MINECRAFT_MAX_VERSION_EXCLUSIVE = "26.5"
val NEOFORGE_VERSION = "26.4.1.0-beta"
val FABRIC_LOADER_VERSION = "0.20.1"
val FABRIC_API_VERSION = "0.169.5+26.4.1"
// Controlify has no published build for 26.4 yet.
val CONTROLIFY_VERSION = "4.0.0-beta.1+mc26.3"
val CONTROLIFY_ENABLED = providers.gradleProperty("rso.enableControlify")
    .map { it.toBoolean() }
    .orElse(false)
    .get()

// https://semver.org/
val MAVEN_GROUP = providers.gradleProperty("maven_group").get()
val ARCHIVE_NAME = providers.gradleProperty("archives_name").get()
val MOD_VERSION = "2.2.9"
val SODIUM_VERSION = "0.9.4+mc26.4"

extra["MINECRAFT_VERSION"] = MINECRAFT_VERSION
extra["FABRIC_MINECRAFT_VERSION_RANGE"] = ">=$MINECRAFT_MIN_VERSION <$MINECRAFT_MAX_VERSION_EXCLUSIVE"
extra["NEOFORGE_MINECRAFT_VERSION_RANGE"] = "[$MINECRAFT_MIN_VERSION,$MINECRAFT_MAX_VERSION_EXCLUSIVE)"
extra["NEOFORGE_VERSION"] = NEOFORGE_VERSION
extra["FABRIC_LOADER_VERSION"] = FABRIC_LOADER_VERSION
extra["FABRIC_API_VERSION"] = FABRIC_API_VERSION
extra["SODIUM_VERSION"] = SODIUM_VERSION
extra["CONTROLIFY_VERSION"] = CONTROLIFY_VERSION
extra["CONTROLIFY_ENABLED"] = CONTROLIFY_ENABLED

architectury {
    minecraft = MINECRAFT_VERSION
}

allprojects {
    group = MAVEN_GROUP
    version = createVersionString()
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "maven-publish")

    repositories {
        mavenCentral()
        maven("https://maven.quiltmc.org/repository/release")
        maven("https://maven.fabricmc.net/")
        maven("https://api.modrinth.com/maven")
        maven("https://libraries.minecraft.net/")
        maven("https://maven.caffeinemc.net/releases")
        maven("https://maven.caffeinemc.net/snapshots")
        maven("https://maven.isxander.dev/releases")
    }

    base {
        archivesName = "$ARCHIVE_NAME-${project.name}"
    }

    java.toolchain.languageVersion = JavaLanguageVersion.of(25)

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(25)
    }

    tasks.withType<GenerateModuleMetadata>().configureEach {
        enabled = false
    }
}

fun createVersionString(): String {
    val builder = StringBuilder()

    val isReleaseBuild = project.hasProperty("build.release")
    val buildId = System.getenv("GITHUB_RUN_NUMBER")

    if (isReleaseBuild) {
        builder.append(MOD_VERSION)
    } else {
        builder.append(MOD_VERSION.split('-')[0])
        builder.append("-snapshot")
    }

    builder.append("+mc").append(MINECRAFT_VERSION)

    if (!isReleaseBuild) {
        if (buildId != null) {
            builder.append("-build.$buildId")
        } else {
            builder.append("-local")
        }
    }

    return builder.toString()
}
