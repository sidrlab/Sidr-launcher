package com.sidr.launcher.domain.action

/**
 * Opaque, stable identifier for a registered launcher action family (e.g. "launch_app",
 * "web_search").
 *
 * Deliberately a value class over a raw [String], NOT an enum: the string is the wire identity used
 * as the [LauncherAction] family key. Keeping it a value class means adding an action requires no
 * change to a central enum, while still giving callers a distinct type instead of a bare `String`.
 *
 * Canonical values live in [ActionIds]; construct new ones only when registering a new family.
 */
@JvmInline
value class ActionId(val value: String)
