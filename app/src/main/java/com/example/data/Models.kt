package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val PRIMARY_ADMIN_EMAIL = "social.pge.csd@gmail.com"
const val DEFAULT_BKASH_NUMBER = "01700000000"

val CLASS_FILTERS = listOf(
    "সব",
    "৬ষ্ঠ শ্রেণি",
    "৭ম শ্রেণি",
    "৮ম শ্রেণি",
    "৯ম-১০ম শ্রেণি",
    "এসএসসি",
    "এইচএসসি",
)

val EDITABLE_CLASSES = listOf(
    "৬ষ্ঠ শ্রেণি",
    "৭ম শ্রেণি",
    "৮ম শ্রেণি",
    "৯ম-১০ম শ্রেণি",
    "এসএসসি",
    "এইচএসসি",
)

val DOC_TYPES = listOf("PDF", "DOC")

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class MainTab {
    HOME,
    MY_FILES,
}

enum class AdminTab {
    PAYMENTS,
    SUGGESTIONS,
    SETTINGS,
}

enum class SuggestionAccessStatus {
    UNLOCKED,
    LOCKED,
}

data class UnlockedItem(
    val id: String = "",
    val suggestionId: String = "",
    val title: String = "",
    val className: String = "",
    val type: String = "PDF",
    val price: Long = 0L,
    val paymentId: String = "",
    val fileUrl: String = "",
    val description: String = "",
)

@Keep
@IgnoreExtraProperties
data class AdminPinConfig(
    @DocumentId val id: String = "",
    val pinHash: String = "",
    val pinSalt: String = "",
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AppSettings(
    @DocumentId val id: String = "",
    val bkashNumber: String = DEFAULT_BKASH_NUMBER,
    val logoBase64: String = "",
    val logoZoom: Long = 100L,
    val logoFit: String = "cover",
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class Suggestion(
    @DocumentId val id: String = "",
    val title: String = "",
    val className: String = "এসএসসি",
    val type: String = "PDF",
    val price: Long = 0L,
    val fileUrl: String = "",
    val description: String = "",
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class PaymentRequest(
    @DocumentId val id: String = "",
    val suggestionId: String = "",
    val itemTitle: String = "",
    val itemClassName: String = "এসএসসি",
    val itemType: String = "PDF",
    val amount: Long = 0L,
    val studentName: String = "",
    val senderPhone: String = "",
    val trxId: String = "",
    val status: String = "auto_approved",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class SampleSuggestionSeed(
    val docId: String,
    val title: String,
    val className: String,
    val type: String,
    val price: Long,
    val description: String,
)

val DEFAULT_SAMPLE_SUGGESTIONS = listOf(
    SampleSuggestionSeed(
        docId = "sug-1",
        title = "এসএসসি ২০২৬ গণিত চূড়ান্ত সাজেশন",
        className = "এসএসসি",
        type = "PDF",
        price = 50L,
        description = "বীজগণিত, জ্যামিতি, ত্রিকোণমিতি ও পরিসংখ্যানের সৃজনশীল ও বহুনির্বাচনি প্রশ্নের ১০০% কমন উপযোগী চূড়ান্ত সাজেশন।",
    ),
    SampleSuggestionSeed(
        docId = "sug-2",
        title = "এইচএসসি ইংরেজি ১ম পত্র স্পেশাল নোটস",
        className = "এইচএসসি",
        type = "DOC",
        price = 60L,
        description = "Seen & Unseen Passage, Summary, Rearrange এবং Paragraph রাইটিংয়ের সহজ ও আধুনিক ফরম্যাট।",
    ),
    SampleSuggestionSeed(
        docId = "sug-3",
        title = "এইচএসসি আইসিটি (HTML ও লজিক গেট)",
        className = "এইচএসসি",
        type = "PDF",
        price = 0L,
        description = "বিনামূল্যে ডাউনলোড করুন! এইচটিএমএল কোডিং, টেবিল, লিস্ট এবং লজিক গেটের সহজ সমাধান।",
    ),
    SampleSuggestionSeed(
        docId = "sug-4",
        title = "৯ম-১০ম শ্রেণি বিজ্ঞান মডেল টেস্ট ও উত্তরপত্র",
        className = "৯ম-১০ম শ্রেণি",
        type = "PDF",
        price = 40L,
        description = "অধ্যায়ভিত্তিক গুরুত্বপূর্ণ সৃজনশীল প্রশ্ন ও সংক্ষিপ্ত উত্তরপত্র।",
    ),
    SampleSuggestionSeed(
        docId = "sug-5",
        title = "৮ম শ্রেণি ইংরেজি গ্রামার ও কম্পোজিশন",
        className = "৮ম শ্রেণি",
        type = "DOC",
        price = 30L,
        description = "Narration, Voice Change, Tense এবং Email/Letter রাইটিংয়ের পূর্ণাঙ্গ গাইডলাইন।",
    ),
    SampleSuggestionSeed(
        docId = "sug-6",
        title = "৬ষ্ঠ শ্রেণি বাংলা ও গণিত সংক্ষিপ্ত সাজেশন",
        className = "৬ষ্ঠ শ্রেণি",
        type = "PDF",
        price = 0L,
        description = "বার্ষিক পরীক্ষার প্রস্তুতির জন্য ফ্রি প্র্যাকটিস শিট।",
    ),
)
