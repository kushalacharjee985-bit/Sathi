package com.example.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.data.AiRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AlapKeyboardService : InputMethodService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val aiRepository by lazy { AiRepository() }
    private lateinit var statusLabel: TextView

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            setPadding(dp(8), dp(8), dp(8), dp(12))
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        statusLabel = TextView(this).apply {
            text = "Alap-Sathi AI Keyboard Ready"
            setTextColor(Color.parseColor("#A7F3D0"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dp(6), dp(2), dp(6), dp(6))
        }
        root.addView(statusLabel)

        // Top AI Toolbar
        val aiScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
        }
        val aiRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        val aiActions = listOf(
            "Paste & Reply" to "reply",
            "Fix Grammar" to "grammar",
            "Make Witty" to "witty",
            "Romanticize" to "romantic",
            "Banglish -> বাংলা" to "to_bengali"
        )
        for ((label, action) in aiActions) {
            aiRow.addView(createChipButton(label, "#059669", Color.WHITE) {
                runAiKeyboardAction(action)
            })
        }
        aiScroll.addView(aiRow)
        root.addView(aiScroll)

        // Quick Bengali/Banglish phrase strip
        val phraseScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, dp(6), 0, dp(6))
        }
        val phraseRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val quickPhrases = listOf(
            "আসসালামু আলাইকুম",
            "কেমন আছেন?",
            "ধন্যবাদ",
            "ইনশাআল্লাহ",
            "Kemon acho?",
            "Bhalo achi",
            "Order confirm?"
        )
        for (phrase in quickPhrases) {
            phraseRow.addView(createChipButton(phrase, "#1E293B", Color.parseColor("#E2E8F0")) {
                currentInputConnection?.commitText("$phrase ", 1)
            })
        }
        phraseScroll.addView(phraseRow)
        root.addView(phraseScroll)

        // Compact QWERTY rows
        val rows = listOf(
            listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
            listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
            listOf("z", "x", "c", "v", "b", "n", "m", "?", "!")
        )
        for (rowKeys in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, dp(2), 0, dp(2))
            }
            for (key in rowKeys) {
                rowLayout.addView(createKeyButton(key, 1f) {
                    currentInputConnection?.commitText(key, 1)
                })
            }
            root.addView(rowLayout)
        }

        // Bottom control row
        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, 0)
        }
        bottomRow.addView(createKeyButton("ABC", 1.2f) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        })
        bottomRow.addView(createKeyButton("Space", 3.5f) {
            currentInputConnection?.commitText(" ", 1)
        })
        bottomRow.addView(createKeyButton("DEL", 1.3f) {
            currentInputConnection?.deleteSurroundingText(1, 0)
        })
        bottomRow.addView(createKeyButton("Send", 1.5f) {
            currentInputConnection?.commitText("\n", 1)
        })
        root.addView(bottomRow)

        return root
    }

    private fun runAiKeyboardAction(action: String) {
        val ic = currentInputConnection ?: return
        val extracted = ic.getExtractedText(ExtractedTextRequest(), 0)?.text?.toString().orEmpty()
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clipText = clipboard.primaryClip?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty()

        val sourceText = if (action == "reply") {
            clipText.ifBlank { extracted }
        } else {
            extracted.ifBlank { clipText }
        }

        if (sourceText.isBlank()) {
            statusLabel.text = "Copy a message or type text first"
            return
        }

        statusLabel.text = "Alap-Sathi AI thinking..."
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    aiRepository.quickKeyboardAction(sourceText, action)
                }
                if (action != "reply" && extracted.isNotBlank()) {
                    ic.deleteSurroundingText(extracted.length, 0)
                }
                if (!TextUtils.isEmpty(result)) {
                    ic.commitText(result, 1)
                    statusLabel.text = "Inserted AI reply"
                } else {
                    statusLabel.text = "No output returned"
                }
            } catch (e: Exception) {
                statusLabel.text = "AI error: ${e.localizedMessage ?: "Check connection"}"
            }
        }
    }

    private fun createChipButton(label: String, bgHex: String, textColor: Int, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            background = GradientDrawable().apply {
                setColor(Color.parseColor(bgHex))
                cornerRadius = dp(14).toFloat()
            }
            setPadding(dp(12), dp(6), dp(12), dp(6))
            minHeight = dp(36)
            minimumHeight = dp(36)
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(dp(3), 0, dp(3), 0)
            }
            setOnClickListener { onClick() }
        }
    }

    private fun createKeyButton(label: String, weight: Float, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#334155"))
                cornerRadius = dp(8).toFloat()
            }
            minHeight = dp(42)
            minimumHeight = dp(42)
            setPadding(dp(2), dp(4), dp(2), dp(4))
            layoutParams = LinearLayout.LayoutParams(
                0,
                dp(42),
                weight
            ).apply {
                setMargins(dp(2), dp(2), dp(2), dp(2))
            }
            setOnClickListener { onClick() }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
