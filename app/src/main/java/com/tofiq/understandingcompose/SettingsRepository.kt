package com.tofiq.understandingcompose
import kotlinx.coroutines.delay

// Define the state the repository will load/save
data class UserSettings(
    val username: String,
    val notificationsEnabled: Boolean,
    val theme: AppTheme,
    val textSize: Float
)

// An enum for our dropdown
enum class AppTheme { LIGHT, DARK, SYSTEM }

// The repository interface (the "contract")
interface SettingsRepository {
    suspend fun loadSettings(): UserSettings
    suspend fun saveSettings(settings: UserSettings)
}

// The real implementation
class FakeSettingsRepository : SettingsRepository {
    override suspend fun loadSettings(): UserSettings {
        delay(1000) // Simulate network load
        return UserSettings(
            username = "AndroidArchitect",
            notificationsEnabled = true,
            theme = AppTheme.DARK,
            textSize = 16f
        )
    }

    override suspend fun saveSettings(settings: UserSettings) {
        delay(1500) // Simulate network save
        println("Saved settings: $settings")
    }
}