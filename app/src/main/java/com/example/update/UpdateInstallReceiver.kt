package com.example.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface InstallResultEvent {
    data object Success : InstallResultEvent
    data object UserActionLaunched : InstallResultEvent
    data class Failed(val message: String) : InstallResultEvent
}

object UpdateInstallEventBus {
    private val _events = MutableSharedFlow<InstallResultEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<InstallResultEvent> = _events.asSharedFlow()

    internal fun emit(event: InstallResultEvent) {
        _events.tryEmit(event)
    }
}

/**
 * Receives callbacks from Android [PackageInstaller.Session.commit].
 * Launches the system installer confirmation UI on [PackageInstaller.STATUS_PENDING_USER_ACTION].
 */
class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_INSTALL_RESULT) return
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        val statusMessage = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)

        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent: Intent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                }
                if (confirmIntent != null) {
                    confirmIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    try {
                        context.startActivity(confirmIntent)
                        UpdateInstallEventBus.emit(InstallResultEvent.UserActionLaunched)
                    } catch (e: Exception) {
                        UpdateInstallEventBus.emit(
                            InstallResultEvent.Failed(
                                e.localizedMessage ?: "Could not open system installer."
                            )
                        )
                    }
                } else {
                    UpdateInstallEventBus.emit(
                        InstallResultEvent.Failed("System installer prompt was missing.")
                    )
                }
            }

            PackageInstaller.STATUS_SUCCESS -> {
                UpdateInstallEventBus.emit(InstallResultEvent.Success)
            }

            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                UpdateInstallEventBus.emit(
                    InstallResultEvent.Failed("Installation cancelled.")
                )
            }

            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                UpdateInstallEventBus.emit(
                    InstallResultEvent.Failed(
                        "Package signature conflicts with the installed app. Uninstall the old build or install a build signed with the same key."
                    )
                )
            }

            PackageInstaller.STATUS_FAILURE_STORAGE -> {
                UpdateInstallEventBus.emit(
                    InstallResultEvent.Failed("Not enough storage space to install the update.")
                )
            }

            PackageInstaller.STATUS_FAILURE_INVALID -> {
                UpdateInstallEventBus.emit(
                    InstallResultEvent.Failed("Downloaded APK appears invalid or corrupted.")
                )
            }

            else -> {
                UpdateInstallEventBus.emit(
                    InstallResultEvent.Failed(statusMessage ?: "Installation failed (code $status).")
                )
            }
        }
    }

    companion object {
        const val ACTION_INSTALL_RESULT = "com.example.update.ACTION_INSTALL_RESULT"
    }
}
