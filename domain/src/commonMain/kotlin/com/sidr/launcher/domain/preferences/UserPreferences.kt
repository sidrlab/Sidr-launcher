package com.sidr.launcher.domain.preferences

data class UserPreferences(
    val themeName: String = "system",          // "system" | "light" | "dark"
    // Brand theme choice. "grey" is the soft-classic-grey default; "green"/"amber" are real,
    // user-selectable full themes (each resolves its own ground/surface/text/dim/faint/accent
    // palette — see sidrColorsFor in core/ui SidrColors.kt; the Shahada (sacred) and status colours
    // are never affected). Stored as a plain string so :domain stays free of the core/ui AccentColor
    // enum; the string → enum mapping lives in :app (LauncherActivity).
    // Key is denylist-clean ("accent"/"color" are not forbidden terms).
    val accentColor: String = "grey",          // "grey" | "green" | "amber"
    val commandInputEnabled: Boolean = true,
    // Deferred UI preferences.
    // Home "Favorites" size: how many places the pinned apps and the most-used ones share (`deriveFavorites`).
    // A stored value always beats the default, and
    // `UserPreferencesRepositoryImpl.updatePreferences` writes the whole object, so any install that ever wrote ANY
    // preference (setup hint, theme, accent, mic toggle…) has this count stored and keeps it. A changed default
    // therefore reaches only fresh installs (nothing stored for this key); there is no migration.
    val favoritesCount: Int = 12,
    // The apps the user pinned to Home, in the order they were pinned (first pinned stands first). They
    // always come before the automatic places and are never pushed out by them. Package names only.
    val pinnedFavorites: List<String> = emptyList(),
    // Apps the user removed from the automatic places. Their usage history is untouched; pinning one unhides it.
    val hiddenFavorites: Set<String> = emptySet(),
    // Whether the mic affordance / voice-input path is offered. Gated together with recognizer
    // availability (isVoiceInputAvailable && micInputEnabled). Key is denylist-clean ("mic", not "voice").
    val micInputEnabled: Boolean = true,
    // One-shot first-run nudge: once the user dismisses (or acts on) the "set as default launcher"
    // hint, it never resurfaces. Detection of "am I default" is a runtime Android check in the UI.
    val setupHintDismissed: Boolean = false,
    // Configurable web-search provider (default Google). A URL template with a `{q}`
    // placeholder for the URL-encoded query; if the placeholder is absent, the encoded query is
    // appended. No switcher UI ships. Persisted key is denylist-clean.
    val webProviderTemplate: String = "https://www.google.com/search?q={q}",
    // When true the bottom navigation
    // chrome auto-hides after ~5s of idle on each tab root and is summoned back via a thin handle;
    // when false (the default) it stays pinned.
    //
    // The flag is named after the opt-in behaviour and has its own key: flipping the *default* of an
    // inverse flag would not reach existing installs, because
    // `PreferencesMapper.writeUserPreferences` writes the whole object on every update, so anyone who
    // had ever changed any setting has the old value persisted, and a stored value always beats a
    // changed default. A NEW key means existing installs have nothing stored for it, so they read the
    // new default — pinned chrome — with no migration step.
    //
    // Presentation-only; key is denylist-clean ("auto"/"hide"/"nav"/"bar" are not forbidden terms).
    val autoHideNavBar: Boolean = false,
)
