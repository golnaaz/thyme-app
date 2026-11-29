package com.golnaz.fridgelist

import kotlinx.coroutines.flow.MutableStateFlow

object AppNavigationBus {
    val pendingTab = MutableStateFlow<Int?>(null)

    fun navigateTo(tab: Int) {
        pendingTab.value = tab
    }

    fun consume() {
        pendingTab.value = null
    }
}
