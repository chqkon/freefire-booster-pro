package com.example.freefireboosterpro

import android.content.Intent
import android.os.Bundle
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.freefireboosterpro.ui.BoosterScreen
import com.example.freefireboosterpro.ui.BoosterTheme
import com.example.freefireboosterpro.ui.BoosterViewModel
import com.example.freefireboosterpro.shizuku.ShizukuAccess
import rikka.shizuku.Shizuku

class MainActivity : ComponentActivity() {
    private val viewModel: BoosterViewModel by viewModels()
    private val shizukuListener = Shizuku.OnRequestPermissionResultListener { requestCode, _ ->
        if (requestCode == ShizukuAccess.REQUEST_CODE) viewModel.refreshShizuku()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addRequestPermissionResultListener(shizukuListener)
        setContent {
            val state = viewModel.uiState.collectAsStateWithLifecycle()
            BoosterTheme {
                BoosterScreen(
                    state = state.value,
                    onDpiChanged = viewModel::setDpi,
                    onRefreshPermission = viewModel::refreshPermission,
                    onOpenDeveloperOptions = ::openDeveloperOptions,
                    onRefreshApps = viewModel::refreshInstalledApps,
                    onLaunchApp = viewModel::launchApp,
                    onGraphicsProfileChanged = viewModel::setGraphicsProfile,
                    onOpenUsageAccess = ::openUsageAccess,
                    onApplyDpi = viewModel::applyDpi,
                    onAnimationsChanged = viewModel::setAnimations,
                    onBoost = viewModel::requestMemoryTrim,
                    onToggleOverlay = viewModel::toggleOverlay,
                    onOpenOverlayPermission = ::openOverlayPermission,
                    onHudOpacityChanged = viewModel::setHudOpacity,
                    onHudScaleChanged = viewModel::setHudScale,
                    onHudMetricChanged = { metric, enabled ->
                        when (metric) {
                            "fps" -> viewModel.setHudMetrics(showFps = enabled)
                            "temperature" -> viewModel.setHudMetrics(showTemperature = enabled)
                            "memory" -> viewModel.setHudMetrics(showMemory = enabled)
                            "frame_time" -> viewModel.setHudMetrics(showFrameTime = enabled)
                            "battery" -> viewModel.setHudMetrics(showBatteryLevel = enabled)
                        }
                    },
                    onRequestShizuku = viewModel::requestShizukuPermission,
                    onRefreshShizuku = viewModel::refreshShizuku,
                    onOpenShizuku = ::openShizuku,
                    onOpenUpdates = ::openUpdates,
                    onDnsChanged = viewModel::applyDns,
                    onRefreshRateChanged = viewModel::applyRefreshRate
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // El usuario puede volver de Ajustes/ADB con el permiso recién concedido.
        viewModel.refreshPermission()
        viewModel.refreshInstalledApps()
        viewModel.restoreGameMode()
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(shizukuListener)
        super.onDestroy()
    }

    private fun openOverlayPermission() {
        startActivity(
            Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
        )
    }

    private fun openDeveloperOptions() {
        startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
    }

    private fun openUsageAccess() {
        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
    }

    private fun openShizuku() {
        val launchIntent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
        if (launchIntent != null) {
            startActivity(launchIntent)
        } else {
            startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=moe.shizuku.privileged.api")
                )
            )
        }
    }

    private fun openUpdates() {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/chqkon/freefire-booster-pro/releases")))
    }
}
