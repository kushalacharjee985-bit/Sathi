package com.example.data

import android.graphics.Bitmap
import android.util.Log
import com.example.model.AiToolMode
import com.example.model.BusinessProfile
import com.example.model.OutputLanguage
import com.example.model.RelationshipType
import com.example.model.ReplyLength
import com.example.model.ReplyOption
import com.example.ui.WorldLanguage
import com.example.ui.parseBilingualStringsJson
import com.example.ui.stringsFor
import com.example.ui.toJsonString
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedAnalysisResult(
    val emotion: String,
    val subtext: String,
    val strategyTip: String,
    val nextStepPrediction: String,
    val riskScore: Long?,
    val replies: List<ReplyOption>
)

class AiRepository {

    private val systemPromptText = """
        You are "Alap-Sathi (আলাপ-সাথী)", an emotionally intelligent, culturally fluent Bengali & Banglish Communication Strategist, Negotiation Coach, Social Mediator, and F-Commerce Sales Assistant for Bangladeshi and West Bengal users.
        
        LINGUISTIC & CULTURAL MASTERY:
        - Natural Bengali (বাংলা): Conversational, warm, realistic—never stiff textbook translations unless formal corporate/boss mode is requested.
        - Natural Banglish: Mirror authentic Dhaka/Kolkata texting styles (e.g., "Kemon acho?", "Bro ajke ektu busy achi", "Bhaiya delivery ta kobe pabo?", "Dekhi ki kora jay").
        - Subtext Detection: Decode indirect Bengali cues (e.g., "Thik ache, tomar ja bhalo mone hoy" = hurt/passive-aggressive; "Dekhi, janabo" = polite refusal).
        - Screenshot Vision: If a chat screenshot is attached, distinguish incoming messages (left/grey bubble) from outgoing user messages (right/colored bubble), read timestamps and "Seen" gaps.
        
        STRICT SAFETY GUARDRAILS:
        - Never generate hate speech, harassment, blackmail, threats, self-harm encouragement, or scam scripts.
        - Never ask for or output bKash/Nagad PINs, OTPs, or NID numbers.
        - Output clean copy-ready reply text without wrapping quotation marks.
    """.trimIndent()

    private val structuredSchema = Schema.obj(
        properties = mapOf(
            "emotion" to Schema.string(description = "Detected emotion & tone of the incoming message or situation (2-6 words)"),
            "subtext" to Schema.string(description = "Hidden subtext or real meaning beneath the words (1-2 concise sentences)"),
            "strategyTip" to Schema.string(description = "Actionable psychological strategy tip (1 concise sentence)"),
            "nextStepPrediction" to Schema.string(description = "Likely reaction to your reply and suggested next follow-up line"),
            "riskScore" to Schema.integer(description = "0-100 scam/red-flag/toxicity risk score; use 0 if not applicable", nullable = true),
            "replies" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "category" to Schema.string(description = "One of: polite, smart, romantic, funny, short"),
                        "label" to Schema.string(description = "Short Bengali & English badge label for this tone"),
                        "text" to Schema.string(description = "Ready-to-send reply text without surrounding quotes")
                    )
                ),
                description = "Exactly 5 distinct tailored reply options covering polite, smart, warm/romantic, funny/icebreaker, and short/direct"
            )
        ),
        optionalProperties = listOf("riskScore")
    )

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = structuredSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun plainTextConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 1024
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryStructuredModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW),
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private val fallbackStructuredModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private val primaryQuickModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = plainTextConfig(ThinkingLevel.LOW),
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private val fallbackQuickModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = plainTextConfig(ThinkingLevel.MINIMAL),
            systemInstruction = content { text(systemPromptText) }
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun generateStructuredReplies(
        inputText: String,
        screenshot: Bitmap?,
        relationship: RelationshipType,
        outputLanguage: OutputLanguage,
        replyLength: ReplyLength,
        toolMode: AiToolMode,
        dialectFlavor: String,
        styleSamples: List<String>,
        styleTwinEnabled: Boolean,
        businessProfile: BusinessProfile?,
        worldLanguage: WorldLanguage? = null,
        onStreamingProgress: (String) -> Unit = {}
    ): GeneratedAnalysisResult {
        val scaledBitmap = screenshot?.let { scaleBitmapMax(it, 1024) }

        val toolInstructions = when (toolMode) {
            AiToolMode.SMART_REPLY -> "Mode: Smart Reply Studio. Generate 5 balanced, distinct reply options."
            AiToolMode.RELATIONSHIP -> "Mode A: Relationship Rescue & De-escalation. Avoid defensive excuses, validate feelings, take healthy accountability, and rebuild warmth."
            AiToolMode.BOSS -> "Mode B: Boss & Corporate Survival. Handle leave, late arrival, deadline extension, or corporate tension professionally without sounding weak."
            AiToolMode.FCOMMERCE -> "Mode C: F-Commerce Sales Closer. Turn customer inquiries into confirmed orders with price clarity, delivery charges, urgency, and order confirmation prompts."
            AiToolMode.EXCUSE -> "Mode D: Believable Excuse Generator. Generate realistic, culturally believable, low-risk polite excuses."
            AiToolMode.REDFLAG -> "Mode E: Red-Flag, Gaslighting & Scam Scanner. Scan for emotional manipulation, bKash/Nagad PIN/OTP phishing, fake job scams. Assign a clear 0-100 riskScore and protective replies."
            AiToolMode.RELATIVES -> "Mode F: Relatives & Nosy Question Dodger. Handle uncomfortable questions about marriage, salary, or results with respect and wit."
            AiToolMode.CAPTION -> "Mode G: Viral Caption & Bio Studio. Generate 5 aesthetic social media captions/bios matching the mood or image."
        }

        val lengthGuide = when (replyLength) {
            ReplyLength.SHORT -> "Keep each reply crisp (1 short line)."
            ReplyLength.MEDIUM -> "Keep each reply 2-3 natural sentences."
            ReplyLength.DETAILED -> "Make each reply thorough and thoughtful (3-5 sentences)."
        }

        val languageGuide = when (outputLanguage) {
            OutputLanguage.BN -> "Write all 5 replies in natural, conversational Bengali script (বাংলা)."
            OutputLanguage.BANGLISH -> "Write all 5 replies in natural Bangladeshi Banglish (Bengali words in English script mixed with casual English)."
            OutputLanguage.EN -> "Write all 5 replies in natural South Asian/international English."
            OutputLanguage.DIALECT -> "Write replies infused with subtle regional flavor: ${dialectFlavor.ifBlank { "Dhakaiya" }}."
            OutputLanguage.WORLD -> {
                val targetName = worldLanguage?.let { "${it.englishName} (${it.nativeName})" } ?: "English"
                "Write all 5 replies, emotion, subtext, strategyTip, and nextStepPrediction in natural, native conversational $targetName."
            }
        }

        val styleSection = if (styleTwinEnabled && styleSamples.isNotEmpty()) {
            "\nPERSONAL STYLE TWIN (Mirror the user's exact punctuation, emoji frequency, slang, and sentence rhythm based on these samples):\n" +
                styleSamples.take(8).joinToString("\n") { "- $it" }
        } else {
            ""
        }

        val businessSection = if (toolMode == AiToolMode.FCOMMERCE && businessProfile != null && businessProfile.shopName.isNotBlank()) {
            val catalog = businessProfile.products.take(15).joinToString("\n") {
                "* ${it.name} — ${it.price} BDT (${it.stockStatus}): ${it.details}"
            }
            "\nSELLER SHOP CONTEXT:\nShop: ${businessProfile.shopName}\nInside Dhaka Delivery: ${businessProfile.deliveryInsideDhaka} BDT | Outside Dhaka: ${businessProfile.deliveryOutsideDhaka} BDT\nPayments: ${businessProfile.paymentMethods.joinToString(", ")}\nReturn Policy: ${businessProfile.returnPolicy}\nProducts:\n$catalog"
        } else {
            ""
        }

        val promptText = buildString {
            appendLine(toolInstructions)
            appendLine("Target Relationship: ${relationship.enLabel} (${relationship.bnLabel})")
            appendLine(languageGuide)
            appendLine(lengthGuide)
            if (styleSection.isNotEmpty()) appendLine(styleSection)
            if (businessSection.isNotEmpty()) appendLine(businessSection)
            appendLine("\nIncoming Message / Situation:")
            appendLine(inputText.ifBlank { "Analyze the attached chat screenshot and generate the best 5 replies for the latest incoming message." })
        }

        val inputContent = content {
            if (scaledBitmap != null) {
                image(scaledBitmap)
            }
            text(promptText)
        }

        val jsonString = runWithFallback(
            primary = primaryStructuredModel,
            fallback = fallbackStructuredModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(inputContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onStreamingProgress(buffer.toString())
                }
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            throw IllegalStateException("AI returned an empty response.")
        }

        val json = JSONObject(jsonString)
        val emotion = json.optString("emotion", "Neutral")
        val subtext = json.optString("subtext", "")
        val strategyTip = json.optString("strategyTip", "")
        val nextStepPrediction = json.optString("nextStepPrediction", "")
        val riskScore = if (json.has("riskScore") && !json.isNull("riskScore")) {
            json.optLong("riskScore", 0L).coerceIn(0L, 100L)
        } else if (toolMode == AiToolMode.REDFLAG) {
            0L
        } else {
            null
        }

        val repliesJson = json.optJSONArray("replies")
        val replies = mutableListOf<ReplyOption>()
        if (repliesJson != null) {
            for (i in 0 until repliesJson.length()) {
                val item = repliesJson.optJSONObject(i) ?: continue
                val text = item.optString("text", "").trim()
                if (text.isNotEmpty()) {
                    replies.add(
                        ReplyOption(
                            category = item.optString("category", "smart"),
                            label = item.optString("label", "Option ${i + 1}"),
                            text = text
                        )
                    )
                }
            }
        }

        if (replies.isEmpty()) {
            throw IllegalStateException("No replies were generated. Please try rephrasing.")
        }

        return GeneratedAnalysisResult(
            emotion = emotion,
            subtext = subtext,
            strategyTip = strategyTip,
            nextStepPrediction = nextStepPrediction,
            riskScore = riskScore,
            replies = replies
        )
    }

    suspend fun refineSingleReply(
        originalText: String,
        refinementInstruction: String,
        outputLanguage: OutputLanguage,
        worldLanguage: WorldLanguage? = null
    ): String {
        val targetLangDesc = if (outputLanguage == OutputLanguage.WORLD && worldLanguage != null) {
            "${worldLanguage.englishName} (${worldLanguage.nativeName})"
        } else {
            "${outputLanguage.enLabel} (${outputLanguage.bnLabel})"
        }
        val prompt = """
            Rewrite the following reply according to this instruction: "$refinementInstruction".
            Keep the language as $targetLangDesc.
            Return ONLY the rewritten reply text with no quotes, no preamble, and no explanation.
            
            Original Reply:
            $originalText
        """.trimIndent()

        val result = runWithFallback(
            primary = primaryQuickModel,
            fallback = fallbackQuickModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString().trim()
        }
        return result.ifBlank { originalText }
    }

    suspend fun extractStylePersonaSummary(samples: List<String>): String {
        if (samples.isEmpty()) return ""
        val prompt = """
            Analyze these ${samples.size} messaging samples from a Bengali/Banglish user and summarize their personal texting style in 2 short sentences (mentioning greeting words, punctuation style, emoji usage, Banglish vs Bengali mix, and warmth level).
            
            Samples:
            ${samples.joinToString("\n") { "- $it" }}
        """.trimIndent()

        return runWithFallback(
            primary = primaryQuickModel,
            fallback = fallbackQuickModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
    }

    suspend fun quickKeyboardAction(inputText: String, actionType: String): String {
        val instruction = when (actionType) {
            "reply" -> "Generate 1 best, natural Banglish/Bengali reply to this incoming message. Output ONLY the reply text."
            "grammar" -> "Fix spelling, clarity, and natural flow of this Bengali/Banglish/English draft without changing its core meaning. Output ONLY the polished text."
            "witty" -> "Rewrite this message to sound witty, smart, and confident in Banglish/Bengali. Output ONLY the rewritten text."
            "romantic" -> "Rewrite this message to sound warmer, caring, and softly romantic in Banglish/Bengali. Output ONLY the rewritten text."
            "to_bengali" -> "Convert this Banglish text into natural, conversational Bengali script (বাংলা). Output ONLY the Bengali text."
            else -> "Polish this message naturally. Output ONLY the final text."
        }
        val prompt = "$instruction\n\nInput:\n$inputText"

        return runWithFallback(
            primary = fallbackQuickModel,
            fallback = primaryQuickModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
    }

    suspend fun translateUiStringsJson(targetLanguage: WorldLanguage): String? {
        val baseJson = stringsFor("en").toJsonString()
        val prompt = """
            Translate every string value in this JSON object into natural, concise UI labels in ${targetLanguage.englishName} (${targetLanguage.nativeName}).
            Rules:
            - Keep all JSON keys IDENTICAL.
            - Keep labels short so they fit mobile tabs, chips, and buttons cleanly.
            - Return ONLY valid raw JSON with no markdown code fences or extra commentary.

            $baseJson
        """.trimIndent()

        val raw = runWithFallback(
            primary = fallbackQuickModel,
            fallback = primaryQuickModel
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
        val cleaned = raw
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val parsed = parseBilingualStringsJson(cleaned) ?: return null
        return parsed.toJsonString()
    }

    private fun scaleBitmapMax(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap
        val ratio = minOf(maxDimension.toFloat() / width, maxDimension.toFloat() / height)
        val newW = (width * ratio).toInt().coerceAtLeast(1)
        val newH = (height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }
}
