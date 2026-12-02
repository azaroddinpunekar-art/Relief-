package com.example

import android.content.Context
import com.example.ai.AskReliefAiRepository
import com.example.audio.AudioRecitationPlayer
import com.example.data.local.ReliefDatabase
import com.example.data.local.ScriptureSeederAndValidator
import com.example.data.preferences.PreferencesRepository
import com.example.data.repository.ScriptureRetriever
import com.example.firebase.CloudSyncRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: ReliefDatabase by lazy { ReliefDatabase.getInstance(appContext) }
    val seeder: ScriptureSeederAndValidator by lazy { ScriptureSeederAndValidator(appContext, database) }
    val preferences: PreferencesRepository by lazy { PreferencesRepository(appContext) }
    val retriever: ScriptureRetriever by lazy {
        ScriptureRetriever(database.quranDao(), database.gitaDao())
    }
    val aiRepository: AskReliefAiRepository by lazy { AskReliefAiRepository(retriever) }
    val cloudSync: CloudSyncRepository by lazy { CloudSyncRepository(appContext) }
    val audioPlayer: AudioRecitationPlayer by lazy { AudioRecitationPlayer() }
}
