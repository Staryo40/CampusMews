package com.staryo.campusmews.shell.presentation

import androidx.compose.runtime.mutableStateListOf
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

class ShellViewModel(private val session: Session) : ViewModel() {
    val state: StateFlow<SessionState> = session.state
    val sessionEnded: Flow<Unit> = session.ended
    val backStack: SnapshotStateList<Route> = mutableStateListOf(Tab.Collection)
    val selectedTab: Tab get() = backStack.first() as Tab

    init {
        viewModelScope.launch { session.restore() }
    }

    fun select(tab: Tab) {
        backStack.clear()
        backStack.add(tab)
    }

    fun open(route: Route) {
        backStack.add(route)
    }

    fun needsSignIn(tab: Tab): Boolean = tab.needsAccount && state.value is SessionState.Guest

    fun retry() {
        viewModelScope.launch { session.retry() }
    }
}
