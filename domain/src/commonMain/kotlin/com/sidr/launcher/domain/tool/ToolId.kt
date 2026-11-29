package com.sidr.launcher.domain.tool

/**
 * Opaque, stable identifier of a registered tool. A value class over a raw [String] for the same
 * reason `ActionId` is one: the string is the identity a plan step references and the
 * identity a model emits.
 */
@JvmInline
value class ToolId(val value: String)

/**
 * The two tools `TemplatePlanner` plans with. Their strings are pinned to the frozen `ActionIds` (ADR 3/4) by
 * `ToolIdsTest`, and `SystemIntentToolSource` (`:data:repository`) *derives* a projected tool's id
 * from its `ActionId` at the point of projection, rather than copying it into a second literal —
 * identity C (fork F1). These constants exist because `TemplatePlanner` and the workers
 * reference them as tool ids in `:domain`/`:domain:agent`. This file, and `ToolId`/`ToolIds`
 * specifically, carry no import edge to `domain/action` — these two strings are written out here
 * rather than imported — so the two *identifier* vocabularies stay separable (a parallel vocabulary,
 * not `ActionCatalog` evolved in place). That is narrower than "`domain/tool` imports
 * nothing from `domain/action`": `ToolDescriptor`, elsewhere in this package, deliberately reuses
 * `ActionArg`/`ActionRiskLevel` rather than cloning them, and that edge is real and intended — it is the
 * *id* vocabulary this KDoc is about, not the whole package's import graph. No test can distinguish a
 * derived id from a correctly hand-copied one — both produce the same string; the derivation itself is
 * held by construction (one expression in `SystemIntentToolSource.project`), not by any test.
 */
object ToolIds {
    val LAUNCH_APP = ToolId("launch_app")
    val PLAY_STORE_SEARCH = ToolId("play_store_search")
}
