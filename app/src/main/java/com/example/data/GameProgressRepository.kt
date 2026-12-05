package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.SavedGameProgress
import com.example.model.ShapeType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.gameProgressDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "shape_adventure_progress"
)

interface ProgressRepository {
    val progressFlow: Flow<SavedGameProgress>
    suspend fun saveProgress(progress: SavedGameProgress)
    suspend fun clearProgress()
}

/**
 * Persists the child's progress locally using Jetpack DataStore Preferences —
 * no login required, instant resume across sessions.
 */
class DataStoreProgressRepository(
    private val context: Context,
) : ProgressRepository {

    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val HIGHEST_UNLOCKED_STAGE = intPreferencesKey("highest_unlocked_stage")
        val COMPLETED_STAGES = stringSetPreferencesKey("completed_stages")
        val EXPLORED_SHAPES = stringSetPreferencesKey("explored_shapes_stage1")
        val TOTAL_STARS = intPreferencesKey("total_stars")
        val CORRECT_ANSWERS = intPreferencesKey("correct_answers")
        val WRONG_ANSWERS = intPreferencesKey("wrong_answers")
        val IS_MUTED = booleanPreferencesKey("is_muted")
    }

    override val progressFlow: Flow<SavedGameProgress> =
        context.gameProgressDataStore.data.map { prefs ->
            val completed = prefs[Keys.COMPLETED_STAGES]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()

            val explored = prefs[Keys.EXPLORED_SHAPES]
                ?.mapNotNull { name -> ShapeType.entries.firstOrNull { it.name == name } }
                ?.toSet()
                ?: emptySet()

            SavedGameProgress(
                childName = prefs[Keys.CHILD_NAME] ?: "",
                highestUnlockedStage = (prefs[Keys.HIGHEST_UNLOCKED_STAGE] ?: 1).coerceIn(1, 5),
                completedStages = completed,
                exploredShapesStage1 = explored,
                totalStars = prefs[Keys.TOTAL_STARS] ?: 0,
                correctAnswers = prefs[Keys.CORRECT_ANSWERS] ?: 0,
                wrongAnswers = prefs[Keys.WRONG_ANSWERS] ?: 0,
                isMuted = prefs[Keys.IS_MUTED] ?: false,
            )
        }

    override suspend fun saveProgress(progress: SavedGameProgress) {
        context.gameProgressDataStore.edit { prefs ->
            prefs[Keys.CHILD_NAME] = progress.childName
            prefs[Keys.HIGHEST_UNLOCKED_STAGE] = progress.highestUnlockedStage.coerceIn(1, 5)
            prefs[Keys.COMPLETED_STAGES] = progress.completedStages.map { it.toString() }.toSet()
            prefs[Keys.EXPLORED_SHAPES] = progress.exploredShapesStage1.map { it.name }.toSet()
            prefs[Keys.TOTAL_STARS] = progress.totalStars
            prefs[Keys.CORRECT_ANSWERS] = progress.correctAnswers
            prefs[Keys.WRONG_ANSWERS] = progress.wrongAnswers
            prefs[Keys.IS_MUTED] = progress.isMuted
        }
    }

    override suspend fun clearProgress() {
        context.gameProgressDataStore.edit { prefs ->
            val preservedName = prefs[Keys.CHILD_NAME] ?: ""
            val preservedMuted = prefs[Keys.IS_MUTED] ?: false
            prefs.clear()
            prefs[Keys.CHILD_NAME] = preservedName
            prefs[Keys.IS_MUTED] = preservedMuted
        }
    }
}
