package com.antigravity.phoneconnect.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.antigravity.phoneconnect.BuildConfig
import com.antigravity.phoneconnect.data.api.GitHubApiService
import com.antigravity.phoneconnect.data.model.GitHubRelease
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UpdateManager @Inject constructor(
    private val apiService: GitHubApiService,
    @ApplicationContext private val context: Context
) {
    private val _updateAvailable = MutableStateFlow<GitHubRelease?>(null)
    val updateAvailable: StateFlow<GitHubRelease?> = _updateAvailable.asStateFlow()

    suspend fun checkForUpdates() {
        try {
            val latest = apiService.getLatestRelease()
            val currentVersion = BuildConfig.VERSION_NAME
            
            // Simple string comparison for semver-like tags (e.g., "v1.1.0" > "1.0.0")
            val latestClean = latest.tagName.removePrefix("v")
            val currentClean = currentVersion.removePrefix("v")
            
            if (isUpdateAvailable(currentClean, latestClean)) {
                _updateAvailable.value = latest
            }
        } catch (e: Exception) {
            // Silently fail update check
        }
    }

    private fun isUpdateAvailable(current: String, latest: String): Boolean {
        // Very basic semver comparison
        val currentParts = current.split(".").mapNotNull { it.toIntOrNull() }
        val latestParts = latest.split(".").mapNotNull { it.toIntOrNull() }
        
        for (i in 0 until minOf(currentParts.size, latestParts.size)) {
            if (latestParts[i] > currentParts[i]) return true
            if (latestParts[i] < currentParts[i]) return false
        }
        return latestParts.size > currentParts.size
    }

    fun openDownloadPage(release: GitHubRelease) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
