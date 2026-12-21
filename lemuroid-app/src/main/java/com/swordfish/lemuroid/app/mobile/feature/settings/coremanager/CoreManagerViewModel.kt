package com.swordfish.lemuroid.app.mobile.feature.settings.coremanager

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.swordfish.lemuroid.lib.core.CoreInfo
import com.swordfish.lemuroid.lib.core.CoreInstallState
import com.swordfish.lemuroid.lib.core.CoreUpdater
import com.swordfish.lemuroid.lib.library.CoreID
import com.swordfish.lemuroid.lib.library.GameSystem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber

data class CoreItem(
    val info: CoreInfo,
    val systems: List<GameSystem>,
    val busy: Boolean = false,
) {
    val coreID: CoreID get() = info.coreID
}

class CoreManagerViewModel(
    private val context: Context,
    private val coreUpdater: CoreUpdater,
) : ViewModel() {
    class Factory(
        private val context: Context,
        private val coreUpdater: CoreUpdater,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CoreManagerViewModel(context, coreUpdater) as T
        }
    }

    private val items = MutableStateFlow<List<CoreItem>>(emptyList())
    val cores: StateFlow<List<CoreItem>> = items.asStateFlow()

    private val lastError = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = lastError.asStateFlow()

    // Downloads and removals run one at a time, so we never touch the same core directory twice.
    private val operationsLock = Mutex()

    init {
        refresh()
    }

    fun dismissError() {
        lastError.value = null
    }

    fun download(coreID: CoreID) = runOperation(listOf(coreID)) { coreUpdater.downloadCores(context, listOf(coreID)) }

    fun delete(coreID: CoreID) = runOperation(listOf(coreID)) { coreUpdater.deleteCore(context, coreID) }

    fun downloadAllMissing() {
        val missing = items.value.filter { it.info.state == CoreInstallState.NOT_INSTALLED }.map { it.coreID }
        missing.forEach { download(it) }
    }

    private fun refresh() {
        viewModelScope.launch {
            items.value = loadItems()
        }
    }

    private suspend fun loadItems(): List<CoreItem> {
        return CoreID.values()
            .map { it to GameSystem.findSystemForCore(it) }
            .filter { (_, systems) -> systems.isNotEmpty() }
            .sortedBy { (coreID, _) -> coreID.coreDisplayName.lowercase() }
            .map { (coreID, systems) -> CoreItem(coreUpdater.getCoreInfo(context, coreID), systems) }
    }

    private fun runOperation(
        coreIDs: List<CoreID>,
        block: suspend () -> Unit,
    ) {
        setBusy(coreIDs, true)
        viewModelScope.launch {
            operationsLock.withLock {
                try {
                    block()
                    lastError.value = null
                } catch (e: Throwable) {
                    Timber.e(e, "Core operation failed")
                    lastError.value = e.message ?: e.javaClass.simpleName
                } finally {
                    items.value = loadItems()
                    setBusy(coreIDs, false)
                }
            }
        }
    }

    private fun setBusy(
        coreIDs: List<CoreID>,
        busy: Boolean,
    ) {
        items.update { list -> list.map { if (it.coreID in coreIDs) it.copy(busy = busy) else it } }
    }
}
