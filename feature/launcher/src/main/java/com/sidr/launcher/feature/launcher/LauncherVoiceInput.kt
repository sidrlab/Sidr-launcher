package com.sidr.launcher.feature.launcher

import com.sidr.launcher.domain.voice.SpeechInputSource
import com.sidr.launcher.domain.voice.SpeechRecognitionError
import com.sidr.launcher.domain.voice.SpeechRecognitionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Voice input: the recognizer collection loop of `LauncherViewModel.startVoiceInput()` — `Partial`/`Final`/
 * `Error`/`Ended` branching, restart-on-retap semantics (a new [start] cancels any in-flight recognition).
 *
 * The `micInputEnabled` preference gate and the `isAvailable()`-unavailable feedback stay in
 * `LauncherViewModel` (they read [com.sidr.launcher.domain.preferences.UserPreferences] and write
 * `commandFeedback`, both ViewModel-owned state this class has no access to) — only the recognizer
 * collection loop lives here. The three callbacks are the side effects of the loop
 * (`setCommandInput` on Partial/Final, `onCommandSubmitted` on Final, and the
 * `CommandFeedback.VoiceError` write on Error); wiring them at construction keeps
 * `start(languageTag)`'s public signature identical to `startVoiceInput(languageTag)`.
 * `LauncherViewModel` wires a Partial through the edit path, `LauncherCommandSession.onChanged`, and so
 * does a Final, which then submits — `onChanged` then `submit` — so either one dismisses a standing
 * interpretation card and abandons a command still waiting on the model, as typing does.
 *
 * The class exposes no `state: StateFlow<SpeechRecognitionState>`: the three callbacks are how every
 * state transition reaches the ViewModel.
 */
internal class LauncherVoiceInput(
    private val speechInputSource: SpeechInputSource,
    private val scope: CoroutineScope,
    private val onPartial: (String) -> Unit,
    private val onFinal: (String) -> Unit,
    private val onError: (SpeechRecognitionError) -> Unit,
) {

    // Tracks the in-flight recognition so a second call restarts cleanly (cancelling the previous
    // collection calls destroy() on the recognizer via the impl's awaitClose) — same as the original
    // ViewModel-private `voiceJob`.
    private var job: Job? = null

    fun start(languageTag: String? = null) {
        job?.cancel()
        job = scope.launch {
            speechInputSource.listen(languageTag).collect { recognitionState ->
                when (recognitionState) {
                    SpeechRecognitionState.Ready -> Unit
                    is SpeechRecognitionState.Partial -> onPartial(recognitionState.text)
                    is SpeechRecognitionState.Final -> onFinal(recognitionState.text)
                    is SpeechRecognitionState.Error -> onError(recognitionState.error)
                    SpeechRecognitionState.Ended -> Unit
                }
            }
        }
    }
}
