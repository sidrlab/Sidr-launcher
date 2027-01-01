package com.sidr.launcher.feature.settings

import androidx.lifecycle.ViewModel
import com.sidr.launcher.domain.hiddenscreen.HiddenScreen
import com.sidr.launcher.domain.hiddenscreen.HiddenScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** What goes on outlives this screen, so nothing of it is kept here. */
@HiltViewModel
class HiddenScreenViewModel @Inject constructor(private val hidden: HiddenScreen) : ViewModel() {
    val state: StateFlow<HiddenScreenState> = hidden.state

    fun enable() = hidden.enable()
    fun check() = hidden.check()
    fun show() = hidden.show()
    fun stop() = hidden.stop()
    fun revoke() = hidden.revoke()
}
