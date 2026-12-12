package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MemorySection(val label: String) {
    PHOTOGRAPHS("Our Photographs"),
    FAVOURITE_MOMENTS("Favourite Moments"),
    CONVERSATIONS("Special Conversations"),
    FUNNY_MEMORIES("Funny Memories"),
    IMPORTANT_DATES("Important Dates"),
    PERSONAL_LETTERS("Personal Letters"),
    UNFORGETTABLE("Unforgettable Experiences");

    companion object {
        fun fromRaw(raw: String): MemorySection =
            entries.firstOrNull { it.name == raw } ?: FAVOURITE_MOMENTS
    }
}

enum class SurpriseKind(val label: String) {
    LETTER("Romantic Letter"),
    COMPLIMENT("Compliment"),
    FUNNY("Funny Message"),
    KISS("Virtual Kiss"),
    HIDDEN("Hidden Note"),
    MEMORY_NOTE("Special Memory"),
    DOOR_CONTENT("Seven Doors Secret");

    companion object {
        fun fromRaw(raw: String): SurpriseKind =
            entries.firstOrNull { it.name == raw } ?: COMPLIMENT
    }
}

enum class VoiceCategory(val label: String) {
    GOOD_MORNING("Good Morning"),
    GOODNIGHT("Goodnight"),
    MISS_YOU("I Miss You"),
    ROMANTIC("Romantic"),
    COMFORTING("Comforting"),
    BIRTHDAY("Birthday"),
    SURPRISE("Special Surprises");

    companion object {
        fun fromRaw(raw: String): VoiceCategory =
            entries.firstOrNull { it.name == raw } ?: ROMANTIC
    }
}

enum class VoiceSourceKind(val badge: String) {
    ACTUAL_RECORDING("Actual Recording by Sifat"),
    TEXT_NOTE("Written Voice Note");

    companion object {
        fun fromRaw(raw: String): VoiceSourceKind =
            entries.firstOrNull { it.name == raw } ?: TEXT_NOTE
    }
}

enum class SifatPersonalityMode(
    val title: String,
    val emoji: String,
    val subtitle: String
) {
    ROMANTIC("Romantic Sifat", "❤️", "Sweet words, compliments & warm affection"),
    FUNNY("Funny Sifat", "😂", "Playful teasing, jokes & silly banter"),
    CARING("Caring Sifat", "🥺", "Gentle listening, comfort & encouragement"),
    MIDNIGHT("Midnight Sifat", "🌙", "Deep late-night thoughts, dreams & feelings");

    companion object {
        fun fromRaw(raw: String): SifatPersonalityMode =
            entries.firstOrNull { it.name == raw } ?: ROMANTIC
    }
}

enum class ProposalChoice {
    NONE,
    YES_FOREVER,
    NEED_TIME;

    companion object {
        fun fromRaw(raw: String): ProposalChoice =
            entries.firstOrNull { it.name == raw } ?: NONE
    }
}

@Keep
@IgnoreExtraProperties
data class UniverseConfig(
    @DocumentId val id: String = "",
    val published: Boolean = true,
    val welcomeSubtitle: String = "A universe created just for you.",
    val anniversaryDateIso: String = "",
    val anniversaryTitle: String = "Our Special Day",
    val proposalLetter: String = DEFAULT_PROPOSAL_LETTER,
    val finalLetter: String = DEFAULT_FINAL_LETTER,
    val musicTrackTitle: String = "Starlight Serenade (Nourinverse Theme)",
    val aiPersonaNotes: String = "Warm, playful, respectful, bilingual in English, Bangla, and Banglish.",
    val updatedBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    companion object {
        const val DEFAULT_PROPOSAL_LETTER =
            "My dearest Nourin Binte Elma,\n\nEvery day with you feels like discovering a brighter constellation in my own sky. Thank you for bringing warmth, laughter, and meaning into my life. Whatever tomorrow holds, my heart chooses you gently, proudly, and endlessly.\n\nForever yours,\nSifat Ahmed ❤️"

        const val DEFAULT_FINAL_LETTER =
            "Nourin Binte Elma,\n\nIf I had to create the universe again, I would still create a path that leads me to you.\n\nAmong billions of people, thousands of places, and millions of possibilities, I would still want to meet you.\n\nI don't know everything about tomorrow, but I know that every beautiful dream I have includes you.\n\nThis isn't the end of our story.\n\nIt's just the beginning.\n\nForever yours,\nSifat Ahmed. ❤️"
    }
}

@Keep
@IgnoreExtraProperties
data class MemoryItem(
    @DocumentId val id: String = "",
    val section: String = MemorySection.FAVOURITE_MOMENTS.name,
    val title: String = "",
    val caption: String = "",
    val dateLabel: String = "",
    val personalMessage: String = "",
    val imageData: String? = null,
    val audioData: String? = null,
    val audioDurationSec: Long = 0L,
    val published: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SurpriseItem(
    @DocumentId val id: String = "",
    val kind: String = SurpriseKind.COMPLIMENT.name,
    val title: String = "",
    val message: String = "",
    val doorNumber: Long = 0L,
    val published: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VoiceMessageItem(
    @DocumentId val id: String = "",
    val category: String = VoiceCategory.ROMANTIC.name,
    val title: String = "",
    val caption: String = "",
    val durationSec: Long = 0L,
    val audioData: String? = null,
    val sourceKind: String = VoiceSourceKind.TEXT_NOTE.name,
    val published: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AiMemoryItem(
    @DocumentId val id: String = "",
    val category: String = "Relationship",
    val title: String = "",
    val content: String = "",
    val approvedForAi: Boolean = true,
    val ownerId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val currentChapter: Long = 1L,
    val kissesCount: Long = 0L,
    val dateProposalAccepted: Boolean = false,
    val proposalChoice: String = ProposalChoice.NONE.name,
    val quizBestScore: Long = 0L,
    val visitCount: Long = 1L,
    val reducedMotion: Boolean = false,
    val aiMemoryEnabled: Boolean = true,
    val aiVoiceOutputEnabled: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DatePlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateLabel: String = "",
    val timeLabel: String = "",
    val location: String = "",
    val activity: String = "",
    val notes: String = "",
    val confirmed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessageItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    val personalityMode: String = SifatPersonalityMode.ROMANTIC.name,
    val clientTimestampMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAiNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val summary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
