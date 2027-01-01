package com.sidr.launcher.core.common.navigation

/**
 * Type-safe route constants for navigation destinations.
 * These are plain strings/objects that can be used by both
 * app-level NavHost and feature ViewModels for NavigationEvent.
 */
sealed class Routes {
    object Launcher : Routes() {
        const val ROUTE = "launcher"
    }
    
    object Assistant : Routes() {
        const val ROUTE = "assistant"

        /** Optional nav arg carrying a question: it opens a new chat, typed into the input. */
        const val ARG_PROMPT = "prompt"

        /** Optional nav arg: `true` sends the question at once. Only for text the user typed and asked to send. */
        const val ARG_SEND = "send"

        /** Full pattern registered in the NavHost; the args are optional (bare `assistant` still matches). */
        const val ROUTE_WITH_ARG = "$ROUTE?$ARG_PROMPT={$ARG_PROMPT}&$ARG_SEND={$ARG_SEND}"

        /**
         * Build a concrete route carrying an initial prompt. [encodedPrompt] must already be
         * URL-encoded by the caller (Android `Uri.encode`), so spaces/`?`/`&` survive the route parse
         * and are decoded back by Navigation. The question is typed in and NOT sent: the model may have written it.
         */
        fun routeFor(encodedPrompt: String): String = "$ROUTE?$ARG_PROMPT=$encodedPrompt"

        /** [routeFor] that also sends: the user typed this text and tapped «ask the assistant». */
        fun routeToAsk(encodedPrompt: String): String = "${routeFor(encodedPrompt)}&$ARG_SEND=true"

        /**
         * [routeFor] with the encoding done here. The model's question for the assistant
         * reaches a plain-Kotlin command session, which cannot call Android's `Uri.encode`. Every byte of
         * the UTF-8 form is percent-encoded except RFC 3986's unreserved characters, which Navigation's
         * `Uri.decode` reads back exactly — `&`, `?`, `#`, `=`, `+` and spaces included.
         */
        fun routeForPrompt(prompt: String): String = routeFor(encodeQueryValue(prompt))

        private fun encodeQueryValue(value: String): String = buildString {
            value.encodeToByteArray().forEach { byte ->
                val code = byte.toInt() and 0xFF
                val char = code.toChar()
                if (char in 'A'..'Z' || char in 'a'..'z' || char in '0'..'9' || char in "-._~") {
                    append(char)
                } else {
                    append('%')
                    append(HEX[code shr 4])
                    append(HEX[code and 0x0F])
                }
            }
        }

        private const val HEX = "0123456789ABCDEF"
    }
    
    object Settings : Routes() {
        const val ROUTE = "settings"
    }

    /** Dedicated AI-provider setup surface (base URL / model / API key). Reached from Settings; kept
     *  separate from the [Assistant] chat so the two never overlap. */
    object AssistantProvider : Routes() {
        const val ROUTE = "assistant_provider"
    }

    /** What the assistant knows in every chat: the user's instructions and the facts they asked it to remember. Reached from Settings. */
    object ChatMemory : Routes() {
        const val ROUTE = "chat_memory"
    }

    /** The screen Sidr works on unseen, and the rights for it. Reached from Settings. */
    object HiddenScreen : Routes() {
        const val ROUTE = "hidden_screen"
    }

    object LearnedChoices : Routes() {
        const val ROUTE = "learned_choices"
    }

    /**
     * The learned-command cache's screen (B-11): every learned command, its steps and its streak,
     * each forgettable (`DOC-AML-5`). Reached from Settings; composed by `:app` from `:feature:launcher`'s screen
     * — Settings only navigates, so there is no `feature → feature` edge. A pushed, unwrapped destination.
     */
    object LearnedCommands : Routes() {
        const val ROUTE = "learned_commands"
    }

    object Aliases : Routes() {
        const val ROUTE = "aliases"
    }

    /**
     * Prayer setup (DS-6B): method/madhab/location choice. Reached from Settings; a pushed,
     * unwrapped destination like [LearnedChoices]/[Aliases] (bottom tab bar hides on push).
     */
    object PrayerSettings : Routes() {
        const val ROUTE = "prayer_settings"

        /**
         * Optional nav arg naming the ONE setup section to show
         * (`com.sidr.launcher.feature.prayer.PrayerSettingsSection`). Absent ⇒ the whole setup page,
         * which is what the Settings entry point ("Prayer times" row) and first-run still use.
         *
         * Needed because [PrayerDetail]'s Method/Madhab/Location rows pushing the bare route would
         * land at the top of one long scrolling page whose 11-row calculation-method list fills the
         * viewport, so every row would look like it opens the method picker.
         */
        const val ARG_SECTION = "section"

        /** Full pattern registered in the NavHost; the arg is optional (bare `prayer_settings` matches). */
        const val ROUTE_WITH_ARG = "$ROUTE?$ARG_SECTION={$ARG_SECTION}"

        /** Build a concrete route for one section, e.g. `routeFor("MADHAB")`. */
        fun routeFor(section: String): String = "$ROUTE?$ARG_SECTION=$section"
    }

    /**
     * Prayer detail (DS-6B): the five prayers + Sunrise + provenance/freshness/method/madhab/
     * location, linking back to [PrayerSettings]. Reached from the Home strip.
     */
    object PrayerDetail : Routes() {
        const val ROUTE = "prayer_detail"
    }

    /**
     * The App Drawer (full installed-apps list) — the only screen that shows every installed app; Home
     * draws favourites. Registered in `AppNavHost` as the "Apps" TAB ROOT, reached two
     * ways: the bottom tab bar, and «Выполнить» on the model's
     * `app_grid` reading (`LauncherCommandSession.runInterpretation`), which sends a plain
     * [NavigationEvent.NavigateTo], so the drawer is pushed over Home rather than switched to as a tab.
     * FastPath's own «apps» command does not navigate here.
     */
    object AppDrawer : Routes() {
        const val ROUTE = "app_drawer"
    }
    
    object PermissionEducation : Routes() {
        const val ROUTE = "permission_education"

        /** Optional nav arg naming the [com.sidr.launcher.domain.permission.PermissionFeature] to educate. */
        const val ARG_FEATURE = "feature"

        /** Full pattern registered in the NavHost; the arg is optional (defaults to WALLPAPER). */
        const val ROUTE_WITH_ARG = "$ROUTE?$ARG_FEATURE={$ARG_FEATURE}"

        /** Build a concrete route for a feature, e.g. `routeFor("VOICE_INPUT")`. */
        fun routeFor(feature: String): String = "$ROUTE?$ARG_FEATURE=$feature"
    }

    // ── Vision MVP preview destinations ───────────────────────────────
    // Four non-functional preview destinations. Tasks/Agents/Activity are plain tab roots (no nav args)
    // behind the app-level bottom tab bar; Terminal is a pushed destination.

    object Tasks : Routes() {
        const val ROUTE = "preview_tasks"
    }

    object Agents : Routes() {
        const val ROUTE = "preview_agents"
    }

    object Activity : Routes() {
        const val ROUTE = "preview_activity"
    }

    object Terminal : Routes() {
        const val ROUTE = "preview_terminal"
    }

    /**
     * Interaction-moment previews: a pushed, non-tab destination reachable from the
     * Tasks preview footer. Static samples of the Result / Partial / Error command-outcome
     * moments — no args needed.
     */
    object Moments : Routes() {
        const val ROUTE = "preview_moments"
    }
}
