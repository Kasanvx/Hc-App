@file:OptIn(ExperimentalMaterial3Api::class)

package com.hotelcianjur.housekeeping.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KingBed
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.hotelcianjur.housekeeping.AppViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private class HociSnack(
    override val message: String,
    override val actionLabel: String?,
    val isError: Boolean,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

private data class TabDef(val title: String, val icon: ImageVector, val header: String)

private val TABS = listOf(
    TabDef("Gudang", Icons.Rounded.Inventory2, "Stok gudang"),
    TabDef("Kamar", Icons.Rounded.KingBed, "Distribusi kamar"),
    TabDef("Riwayat", Icons.Rounded.History, "Riwayat"),
    TabDef("Barang", Icons.Rounded.Category, "Nama barang"),
    TabDef("Akun", Icons.Rounded.Person, "Akun saya"),
)

@Composable
fun MainScreen(vm: AppViewModel) {
    var tab by rememberSaveable { mutableStateOf(0) }
    val snackbar = remember { SnackbarHostState() }
    var visible by remember { mutableStateOf(true) }
    val c = Hoci.colors

    BackHandler(enabled = tab != 0) { tab = 0 }

    var minDone by remember { mutableStateOf(false) }
    var giveUp by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(1100)
        minDone = true
    }
    LaunchedEffect(Unit) {
        delay(10_000)
        giveUp = true
    }
    val showIntro = !((vm.loadedOnce && minDone) || giveUp)

    LaunchedEffect(Unit) {
        vm.events.collect { e ->
            launch {
                snackbar.currentSnackbarData?.dismiss()
                val r = snackbar.showSnackbar(HociSnack(e.message, e.undoLabel, e.isError))
                if (r == SnackbarResult.ActionPerformed) e.undo?.invoke()
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        visible = true
        vm.load(vm.items.isNotEmpty())
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { visible = false }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            if (visible) vm.load(true)
        }
    }

    Box(Modifier.fillMaxSize()) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HeaderBar(
                title = TABS[tab].header,
                subtitle = "Hotel Cianjur",
                username = vm.session?.username ?: "",
                refreshing = vm.loading,
                onRefresh = { vm.load() },
            )
        },
        bottomBar = {
            NavigationBar {
                TABS.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = tab == i,
                        onClick = { tab = i },
                        icon = { Icon(t.icon, contentDescription = t.title) },
                        label = { Text(t.title) },
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(snackbar) { data ->
                val err = (data.visuals as? HociSnack)?.isError == true
                Snackbar(
                    snackbarData = data,
                    containerColor = if (err) c.danger else MaterialTheme.colorScheme.inverseSurface,
                    contentColor = if (err) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.inverseOnSurface,
                    actionColor = c.gold,
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),
                )
            }
        },
    ) { inner ->
        PullToRefreshBox(
            isRefreshing = vm.loading,
            onRefresh = { vm.load() },
            modifier = Modifier.padding(inner),
        ) {
            Crossfade(targetState = tab, label = "tab") { t ->
                Box {
                    when (t) {
                        0 -> GudangScreen(vm)
                        1 -> KamarScreen(vm)
                        2 -> RiwayatScreen(vm)
                        3 -> BarangScreen(vm)
                        else -> AkunScreen(vm)
                    }
                }
            }
        }
    }
    AnimatedVisibility(visible = showIntro, exit = fadeOut(tween(450))) {
        IntroLoading()
    }
    }
}
