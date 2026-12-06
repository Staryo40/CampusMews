package com.staryo.campusmews.shell.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.staryo.campusmews.common.session.Session
import com.staryo.campusmews.common.session.SessionState
import com.staryo.campusmews.shell.Route
import com.staryo.campusmews.shell.Tab
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ShellViewModel(
    private val session: Session,
) : ViewModel() {
    val state: StateFlow<SessionState> = session.state
    val sessionEnded: Flow<Unit> = session.ended
    val backStack: SnapshotStateList<Route> = mutableStateListOf(Tab.Collection)
    val selectedTab: Tab get() = backStack.first() as Tab

    // tabs you've left, kept alive with their state; the camera always opens fresh
    val parkedTabs: SnapshotStateList<Tab> = mutableStateListOf()

    // a full-screen moment (waiting, couldn't process) hides the bar and the rail
    var barHidden by mutableStateOf(false)

    // a zone the map opens on, once
    var focusZone by mutableStateOf<String?>(null)
        private set

    // the sign-in cover, open over this tab; null when closed
    var cover by mutableStateOf<Tab?>(null)
        private set

    init {
        viewModelScope.launch {
            session.restore()
            if (session.state.value is SessionState.Guest) openCover()
        }
        viewModelScope.launch {
            session.state.collect { if (it is SessionState.SignedIn || it is SessionState.NeedsUsername) cover = null }
        }
    }

    fun openCover() {
        cover = selectedTab
    }

    fun closeCover() {
        cover = null
    }

    fun select(tab: Tab) {
        val left = selectedTab
        if (left != tab && left != Tab.Camera) parkedTabs.add(left)
        parkedTabs.remove(tab)
        backStack.clear()
        backStack.add(tab)
    }

    fun openZone(name: String) {
        focusZone = name
        select(Tab.Map)
    }

    fun onZoneFocused() {
        focusZone = null
    }

    fun open(route: Route) {
        backStack.add(route)
    }

    fun needsSignIn(
        tab: Tab,
        session: SessionState = state.value,
    ): Boolean = tab.needsAccount && session !is SessionState.SignedIn

    fun retry() {
        viewModelScope.launch { session.retry() }
    }
}
