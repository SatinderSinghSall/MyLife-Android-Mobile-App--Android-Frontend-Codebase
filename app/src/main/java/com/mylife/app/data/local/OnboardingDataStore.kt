package com.mylife.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.onboardingDataStore by preferencesDataStore(
    name = "mylife_onboarding"
)

@Singleton
class OnboardingDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val COMPLETED =
            booleanPreferencesKey("onboarding_completed")
    }

    val isCompleted: Flow<Boolean> =
        context.onboardingDataStore.data.map { preferences ->
            preferences[COMPLETED] ?: false
        }

    suspend fun setCompleted() {
        context.onboardingDataStore.edit { preferences ->
            preferences[COMPLETED] = true
        }
    }
}