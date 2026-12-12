package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiMemoryItem
import com.example.data.ChatMessageItem
import com.example.data.DatePlan
import com.example.data.MemoryItem
import com.example.data.ProposalChoice
import com.example.data.SifatAiRepository
import com.example.data.SifatPersonalityMode
import com.example.data.SurpriseItem
import com.example.data.UniverseConfig
import com.example.data.UniverseRepository
import com.example.data.UserAiNote
import com.example.data.UserProgress
import com.example.data.VoiceMessageItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Thinking : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String, val lastFailedPrompt: String) : AiStreamState
}

class UniverseViewModel(
    private val repository: UniverseRepository,
    private val aiRepository: SifatAiRepository,
    val currentUserId: String,
    val isVerifiedAdmin: Boolean
) : ViewModel() {

    companion object {
        private const val TAG = "UniverseViewModel"
        private const val STOP_TIMEOUT_MS = 5000L
    }

    private fun <T> Flow<T>.toUiStateFlow(errorLabel: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, errorLabel, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: errorLabel))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val universeConfigState: StateFlow<UiState<UniverseConfig>> =
        repository.observeUniverseConfig().toUiStateFlow("Failed to load universe configuration")

    val memoriesState: StateFlow<UiState<List<MemoryItem>>> =
        repository.observeMemories(isVerifiedAdmin).toUiStateFlow("Failed to load Memory Museum")

    val surprisesState: StateFlow<UiState<List<SurpriseItem>>> =
        repository.observeSurprises(isVerifiedAdmin).toUiStateFlow("Failed to load surprises")

    val voicesState: StateFlow<UiState<List<VoiceMessageItem>>> =
        repository.observeVoices(isVerifiedAdmin).toUiStateFlow("Failed to load Voice of Sifat")

    val aiMemoriesState: StateFlow<UiState<List<AiMemoryItem>>> =
        repository.observeAiMemories(isVerifiedAdmin).toUiStateFlow("Failed to load AI memories")

    val userProgressState: StateFlow<UiState<UserProgress?>> =
        repository.observeUserProgress(currentUserId).toUiStateFlow("Failed to load progress")

    val datePlanState: StateFlow<UiState<DatePlan?>> =
        repository.observeDatePlan(currentUserId).toUiStateFlow("Failed to load date plan")

    val chatMessagesState: StateFlow<UiState<List<ChatMessageItem>>> =
        repository.observeChatMessages(currentUserId).toUiStateFlow("Failed to load chat history")

    val userAiNotesState: StateFlow<UiState<List<UserAiNote>>> =
        repository.observeUserAiNotes(currentUserId).toUiStateFlow("Failed to load conversation notes")

    private val _selectedPersonality = MutableStateFlow(SifatPersonalityMode.ROMANTIC)
    val selectedPersonality: StateFlow<SifatPersonalityMode> = _selectedPersonality.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _statusFeedback = MutableStateFlow<String?>(null)
    val statusFeedback: StateFlow<String?> = _statusFeedback.asStateFlow()

    private val _adminPreviewAsVisitor = MutableStateFlow(false)
    val adminPreviewAsVisitor: StateFlow<Boolean> = _adminPreviewAsVisitor.asStateFlow()

    private val _adminSessionVerified = MutableStateFlow(false)
    val adminSessionVerified: StateFlow<Boolean> = _adminSessionVerified.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureAndBumpUserVisit(currentUserId)
        }
    }

    fun clearStatusFeedback() {
        _statusFeedback.value = null
    }

    fun setAdminPreviewAsVisitor(preview: Boolean) {
        _adminPreviewAsVisitor.value = preview
    }

    fun verifyAdminSession(confirmedEmailInput: String): Boolean {
        val ok = isVerifiedAdmin && confirmedEmailInput.trim().equals("kaisursifat999@gmail.com", ignoreCase = true)
        _adminSessionVerified.value = ok
        if (!ok) {
            _statusFeedback.value = "Verification email did not match authorized admin."
        }
        return ok
    }

    fun setPersonalityMode(mode: SifatPersonalityMode) {
        _selectedPersonality.value = mode
    }

    fun updateCurrentChapter(chapter: Int) {
        val bounded = chapter.coerceIn(1, 16).toLong()
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("currentChapter" to bounded)
            )
        }
    }

    fun saveKissesProgress(count: Int) {
        val bounded = count.coerceIn(0, 10000).toLong()
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("kissesCount" to bounded)
            )
        }
    }

    fun acceptDateProposal() {
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("dateProposalAccepted" to true)
            )
        }
    }

    fun saveProposalChoice(choice: ProposalChoice) {
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("proposalChoice" to choice.name)
            )
        }
    }

    fun saveQuizScore(scorePercent: Int) {
        val bounded = scorePercent.coerceIn(0, 100).toLong()
        val currentBest = (userProgressState.value as? UiState.Success)?.data?.quizBestScore ?: 0L
        if (bounded > currentBest) {
            viewModelScope.launch {
                repository.updateUserProgressFields(
                    currentUserId,
                    mapOf("quizBestScore" to bounded)
                )
            }
        }
    }

    fun setReducedMotion(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("reducedMotion" to enabled)
            )
        }
    }

    fun setAiMemoryEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("aiMemoryEnabled" to enabled)
            )
        }
    }

    fun setAiVoiceOutputEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateUserProgressFields(
                currentUserId,
                mapOf("aiVoiceOutputEnabled" to enabled)
            )
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetUserProgress(currentUserId)
                .onSuccess { _statusFeedback.value = "Universe progress reset." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to reset progress." }
        }
    }

    fun saveDatePlan(
        dateLabel: String,
        timeLabel: String,
        location: String,
        activity: String,
        notes: String,
        confirmed: Boolean,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveDatePlan(
                userId = currentUserId,
                dateLabel = dateLabel,
                timeLabel = timeLabel,
                location = location,
                activity = activity,
                notes = notes,
                confirmed = confirmed
            ).onSuccess {
                _statusFeedback.value = if (confirmed) "Date invitation saved privately ❤️" else "Draft updated."
                onSaved()
            }.onFailure {
                _statusFeedback.value = it.localizedMessage ?: "Could not save date plan."
            }
        }
    }

    fun sendChatToSifatAi(rawPrompt: String, onReplyComplete: (String) -> Unit = {}) {
        val clean = rawPrompt.trim()
        if (clean.isEmpty()) return
        if (_aiStreamState.value is AiStreamState.Thinking || _aiStreamState.value is AiStreamState.Streaming) {
            return
        }

        val mode = _selectedPersonality.value
        val nowMs = System.currentTimeMillis()
        val existingHistory = (chatMessagesState.value as? UiState.Success)?.data ?: emptyList()
        val config = (universeConfigState.value as? UiState.Success)?.data ?: UniverseConfig()
        val approvedMemories = (aiMemoriesState.value as? UiState.Success)?.data ?: emptyList()
        val userNotes = (userAiNotesState.value as? UiState.Success)?.data ?: emptyList()
        val memoryEnabled = (userProgressState.value as? UiState.Success)?.data?.aiMemoryEnabled ?: true

        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Thinking
            val userSaveResult = repository.saveChatMessage(
                userId = currentUserId,
                role = "user",
                text = clean,
                personalityMode = mode,
                clientTimestampMs = nowMs
            )
            if (userSaveResult.isFailure) {
                _aiStreamState.value = AiStreamState.Error(
                    userSaveResult.exceptionOrNull()?.localizedMessage ?: "Failed to save message.",
                    clean
                )
                return@launch
            }

            try {
                var latestText = ""
                aiRepository.streamChatReply(
                    userMessage = clean,
                    historyItems = existingHistory,
                    mode = mode,
                    personaNotes = config.aiPersonaNotes,
                    approvedMemories = approvedMemories,
                    userConversationNotes = userNotes,
                    memoryEnabled = memoryEnabled
                ).collect { partial ->
                    latestText = partial
                    _aiStreamState.value = AiStreamState.Streaming(partial)
                }

                if (latestText.isNotBlank()) {
                    repository.saveChatMessage(
                        userId = currentUserId,
                        role = "model",
                        text = latestText,
                        personalityMode = mode,
                        clientTimestampMs = System.currentTimeMillis()
                    )
                    if (memoryEnabled && clean.length >= 18) {
                        // Save a concise, user-deletable memory note when conversation memory is enabled
                        val snippet = "Nourin shared (${mode.title}): ${clean.take(160)}"
                        repository.addUserAiNote(currentUserId, snippet)
                    }
                    _aiStreamState.value = AiStreamState.Idle
                    onReplyComplete(latestText)
                } else {
                    _aiStreamState.value = AiStreamState.Error("Sifat AI returned an empty response.", clean)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Sifat AI timed out", e)
                _aiStreamState.value = AiStreamState.Error("Sifat AI took too long to reply. Tap retry.", clean)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Sifat AI chat error", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "Unable to reach Sifat AI right now.",
                    clean
                )
            }
        }
    }

    fun requestAiSurpriseMessage(onReplyComplete: (String) -> Unit = {}) {
        if (_aiStreamState.value is AiStreamState.Thinking || _aiStreamState.value is AiStreamState.Streaming) {
            return
        }
        val mode = _selectedPersonality.value
        val config = (universeConfigState.value as? UiState.Success)?.data ?: UniverseConfig()
        val approvedMemories = (aiMemoriesState.value as? UiState.Success)?.data ?: emptyList()

        viewModelScope.launch {
            _aiStreamState.value = AiStreamState.Thinking
            try {
                var latestText = ""
                aiRepository.streamRomanticSurprise(
                    mode = mode,
                    personaNotes = config.aiPersonaNotes,
                    approvedMemories = approvedMemories
                ).collect { partial ->
                    latestText = partial
                    _aiStreamState.value = AiStreamState.Streaming(partial)
                }
                if (latestText.isNotBlank()) {
                    repository.saveChatMessage(
                        userId = currentUserId,
                        role = "model",
                        text = latestText,
                        personalityMode = mode,
                        clientTimestampMs = System.currentTimeMillis()
                    )
                    _aiStreamState.value = AiStreamState.Idle
                    onReplyComplete(latestText)
                } else {
                    _aiStreamState.value = AiStreamState.Error("Could not generate surprise note.", "")
                }
            } catch (e: TimeoutCancellationException) {
                _aiStreamState.value = AiStreamState.Error("Timed out generating surprise note.", "")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Surprise note generation failed", e)
                _aiStreamState.value = AiStreamState.Error(e.localizedMessage ?: "Failed to generate note.", "")
            }
        }
    }

    fun dismissAiError() {
        _aiStreamState.value = AiStreamState.Idle
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            repository.clearChatHistory(currentUserId)
                .onSuccess { _statusFeedback.value = "Chat history cleared." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Could not clear chat." }
        }
    }

    fun deleteUserAiNote(noteId: String) {
        viewModelScope.launch {
            repository.deleteUserAiNote(currentUserId, noteId)
                .onSuccess { _statusFeedback.value = "Conversation note removed." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Could not delete note." }
        }
    }

    // --- Admin Actions ---
    fun saveUniverseConfig(config: UniverseConfig) {
        viewModelScope.launch {
            repository.saveUniverseConfig(config)
                .onSuccess { _statusFeedback.value = "Universe settings saved ❤️" }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to save settings." }
        }
    }

    fun saveMemory(item: MemoryItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertMemory(item)
                .onSuccess {
                    _statusFeedback.value = "Memory saved to museum ❤️"
                    onSuccess()
                }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to save memory." }
        }
    }

    fun deleteMemory(id: String) {
        viewModelScope.launch {
            repository.deleteMemory(id)
                .onSuccess { _statusFeedback.value = "Memory deleted." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to delete memory." }
        }
    }

    fun saveSurprise(item: SurpriseItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertSurprise(item)
                .onSuccess {
                    _statusFeedback.value = "Surprise saved ❤️"
                    onSuccess()
                }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to save surprise." }
        }
    }

    fun deleteSurprise(id: String) {
        viewModelScope.launch {
            repository.deleteSurprise(id)
                .onSuccess { _statusFeedback.value = "Surprise deleted." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to delete surprise." }
        }
    }

    fun saveVoiceMessage(item: VoiceMessageItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertVoiceMessage(item)
                .onSuccess {
                    _statusFeedback.value = "Voice message saved ❤️"
                    onSuccess()
                }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to save voice message." }
        }
    }

    fun deleteVoiceMessage(id: String) {
        viewModelScope.launch {
            repository.deleteVoiceMessage(id)
                .onSuccess { _statusFeedback.value = "Voice message deleted." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to delete voice message." }
        }
    }

    fun saveAiMemory(item: AiMemoryItem, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.upsertAiMemory(item)
                .onSuccess {
                    _statusFeedback.value = "AI memory saved ❤️"
                    onSuccess()
                }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to save AI memory." }
        }
    }

    fun deleteAiMemory(id: String) {
        viewModelScope.launch {
            repository.deleteAiMemory(id)
                .onSuccess { _statusFeedback.value = "AI memory deleted." }
                .onFailure { _statusFeedback.value = it.localizedMessage ?: "Failed to delete AI memory." }
        }
    }
}
