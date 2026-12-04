package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppTab(val route: String) {
    HOME("home"),
    MODES("modes"),
    SAVED("saved"),
    SETTINGS("settings")
}

enum class SettingsSubPage {
    MAIN,
    WRITING_STYLE,
    AI_KEYBOARD,
    WHATSAPP_DIRECT,
    SHOP_CATALOG
}

enum class RelationshipType(val id: String, val bnLabel: String, val enLabel: String) {
    PARTNER("partner", "প্রিয়জন", "Partner"),
    BOSS("boss", "বস / অফিস", "Boss / Work"),
    CUSTOMER("customer", "কাস্টমার", "Customer"),
    FAMILY("family", "পরিবার / আত্মীয়", "Family"),
    FRIEND("friend", "বন্ধু", "Friend"),
    STRANGER("stranger", "অপরিচিত", "New Contact")
}

enum class OutputLanguage(val id: String, val bnLabel: String, val enLabel: String) {
    BN("bn", "বাংলা", "Bengali"),
    BANGLISH("banglish", "বাংলিশ", "Banglish"),
    EN("en", "English", "English"),
    DIALECT("dialect", "আঞ্চলিক", "Regional"),
    WORLD("world", "বিশ্ব ভাষা", "Global (MLP)")
}

enum class ReplyLength(val id: String, val bnLabel: String, val enLabel: String) {
    SHORT("short", "ছোট", "Short"),
    MEDIUM("medium", "মাঝারি", "Medium"),
    DETAILED("detailed", "বিস্তারিত", "Long")
}

enum class AiToolMode(
    val id: String,
    val bnTitle: String,
    val enTitle: String,
    val bnDesc: String,
    val enDesc: String,
    val defaultRelationship: RelationshipType
) {
    SMART_REPLY(
        "smart_reply",
        "সাধারণ রিপ্লাই",
        "Smart Reply",
        "যেকোনো মেসেজের ৫টি মানানসই উত্তর",
        "5 natural replies for any message",
        RelationshipType.FRIEND
    ),
    RELATIONSHIP(
        "relationship",
        "মান-অভিমান ভাঙানো",
        "Fix an Argument",
        "রাগ বা অভিমান কমিয়ে সুন্দরভাবে কথা বলা",
        "Calm tension and rebuild warmth",
        RelationshipType.PARTNER
    ),
    BOSS(
        "boss",
        "অফিস ও বসের মেসেজ",
        "Work & Boss",
        "ছুটি, দেরি বা অফিসের কাজের ভদ্র উত্তর",
        "Leave, delays, and polite work updates",
        RelationshipType.BOSS
    ),
    FCOMMERCE(
        "fcommerce",
        "কাস্টমার সেলস রিপ্লাই",
        "Customer Sales",
        "দাম ও ডেলিভারি জানিয়ে অর্ডার কনফার্ম",
        "Share price, delivery & confirm orders",
        RelationshipType.CUSTOMER
    ),
    EXCUSE(
        "excuse",
        "ভদ্রভাবে না বলা",
        "Polite Excuse",
        "মন খারাপ না করিয়ে দাওয়াত বা অনুরোধ এড়ানো",
        "Decline plans politely without friction",
        RelationshipType.FRIEND
    ),
    REDFLAG(
        "redflag",
        "স্ক্যাম ও ঝুঁকি যাচাই",
        "Scam Check",
        "ভুয়া বিকাশ/লিংক বা প্রতারণা চিনে নিন",
        "Spot fake offers, phishing & red flags",
        RelationshipType.STRANGER
    ),
    RELATIVES(
        "relatives",
        "আত্মীয়দের প্রশ্ন সামলানো",
        "Family Questions",
        "বিয়ে, চাকরি বা রেজাল্টের প্রশ্নের স্মার্ট উত্তর",
        "Handle personal questions gracefully",
        RelationshipType.FAMILY
    ),
    CAPTION(
        "caption",
        "পোস্ট ও ক্যাপশন লেখা",
        "Social Captions",
        "ছবি বা মনের কথা অনুযায়ী সুন্দর ক্যাপশন",
        "Clean Bengali & Banglish captions",
        RelationshipType.FRIEND
    )
}

@Keep
@IgnoreExtraProperties
data class ReplyOption(
    val category: String = "",
    val label: String = "",
    val text: String = ""
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Alap-Sathi User",
    val email: String? = null,
    val uiLanguage: String = "bn",
    val themeMode: String = "system",
    val styleTwinEnabled: Boolean = false,
    val styleSampleMessages: List<String> = emptyList(),
    val stylePersonaSummary: String? = null,
    val totalRepliesGenerated: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReplyGeneration(
    @DocumentId val id: String = "",
    val userId: String = "",
    val inputType: String = "text",
    val toolUsed: String = "smart_reply",
    val relationship: String = "friend",
    val outputLanguage: String = "banglish",
    val inputPreview: String = "",
    val emotion: String = "",
    val subtext: String = "",
    val strategyTip: String = "",
    val nextStepPrediction: String = "",
    val riskScore: Long? = null,
    val replies: List<ReplyOption> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedReply(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "Polite",
    val tag: String = "General",
    val text: String = "",
    val usageCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BusinessProduct(
    val name: String = "",
    val price: Long = 0L,
    val stockStatus: String = "in_stock",
    val details: String = ""
)

@Keep
@IgnoreExtraProperties
data class BusinessProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val shopName: String = "",
    val deliveryInsideDhaka: Long = 70L,
    val deliveryOutsideDhaka: Long = 130L,
    val paymentMethods: List<String> = listOf("bKash", "Nagad", "COD"),
    val returnPolicy: String = "ডেলিভারি ম্যানের সামনে প্রোডাক্ট চেক করে নেবেন।",
    val autoReplyGreeting: String = "আসসালামু আলাইকুম! আমাদের পেজে স্বাগতম।",
    val products: List<BusinessProduct> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class OfflineTemplate(
    val id: String,
    val categoryId: String,
    val categoryBn: String,
    val categoryEn: String,
    val language: String,
    val text: String
)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Streaming(val partialText: String) : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
