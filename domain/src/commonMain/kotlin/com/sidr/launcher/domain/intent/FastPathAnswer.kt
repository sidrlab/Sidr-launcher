package com.sidr.launcher.domain.intent

/**
 * What FastPath decided and then **handed to the model** instead of doing: with the model reachable — not local-only, a provider, the network — a confident answer of this
 * kind is not executed by FastPath; `RouteCommandUseCase` asks the model, and if the model cannot answer
 * (`Declined`, `Unavailable`), or answers with a reading the device cannot bind (`NotFound`,
 * `NotUnderstood`, `Unavailable`), runs exactly what FastPath would have run.
 *
 * A closed sum, but its `when`s live only in `RouteCommandUseCase` (`:domain`); nothing outside `:domain` sees it.
 */
sealed interface FastPathYield {

    /**
     * A confident web search (`LauncherIntent.SearchIntent` past the auto-execute gate), not yet resolved or run — never
     * one whose query is an unsafe address (`UrlDetector`'s `SearchFallback`), which FastPath runs.
     */
    data class Search(val intent: LauncherIntent.SearchIntent) : FastPathYield

    /**
     * «No such app», handed to the model before the store: a confident
     * launch whose whole name resolved to nothing — never a name that is an unsafe address («открой https://аpple.com»),
     * which stays FastPath's «нет такого приложения». The model may correct the name (D1); if it cannot take the
     * command, names an app that is not here, or gives a reading the device cannot bind, the router starts the
     * store plan in the user's words ([message]'s `query`).
     */
    data class MissingApp(val message: CommandMessage.NoAppFound) : FastPathYield
}

/**
 * FastPath's answer to one command: the [outcome] it returns, and — only when it was asked to yield and the command
 * was of a kind it yields — what it [yielded] instead of doing. A yielded answer's [outcome] is
 * [CommandOutcome.LowConfidence], so the router treats the command as undecided.
 */
data class FastPathAnswer(val outcome: CommandOutcome, val yielded: FastPathYield? = null)
