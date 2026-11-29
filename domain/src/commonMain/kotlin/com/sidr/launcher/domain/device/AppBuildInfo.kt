package com.sidr.launcher.domain.device

/**
 * What build this is. A port because `:domain` is `commonMain` and a version string is the
 * platform's to answer — the `DeviceProfileProvider` shape.
 *
 * It exists for one procedural reason: an acceptance that cannot name the build it ran on is an
 * acceptance of an unnamed build, and naming the artefact is the cheapest half of not accepting
 * the wrong one.
 */
interface AppBuildInfo {
    val versionName: String
}
