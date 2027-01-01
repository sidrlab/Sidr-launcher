pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Tinfoil's enclave verifier is published only as a file of its GitHub release. Its SHA-256 is pinned in
        // gradle/verification-metadata.xml: another file under the same version fails the build.
        exclusiveContent {
            forRepository {
                ivy("https://github.com/tinfoilsh/tinfoil-go/releases/download") {
                    patternLayout { artifact("v[revision]/[module].[ext]") }
                    metadataSources { artifact() }
                }
            }
            filter { includeModule("sh.tinfoil", "TinfoilGo") }
        }
        // One dependency of Kadb (the phone's own `adb`) is published only on JitPack; pinned in the same file.
        exclusiveContent {
            forRepository { maven("https://jitpack.io") }
            filter { includeModule("com.github.Flyfish233", "spake2-java") }
        }
    }
}

rootProject.name = "SidrLauncher"

include(":app")
include(":core:common")
include(":core:ui")
include(":core:android")
include(":domain")
include(":data:ai-cloud")
include(":data:repository")
include(":data:prayer")
include(":data:hidden-screen")
include(":core:testing")
include(":feature:launcher")
include(":feature:assistant")
include(":feature:suggestions")
include(":feature:permission_education")
include(":feature:settings")
include(":feature:prayer")
include(":baselineprofile")

// A0.5 — the second consumer of the portable core (Master Plan §2 criterion 10, §3.1a).
// A headless JVM harness: depends on :domain and nothing else, and nothing depends on it.
include(":consumer:jvm")
