package com.example.ui

data class BilingualStrings(
    val appTitle: String,
    val tabHome: String,
    val tabModes: String,
    val tabSaved: String,
    val tabSettings: String,
    val guideTitle: String,
    val guideSteps: String,
    val inputLabel: String,
    val inputHint: String,
    val pasteClipboard: String,
    val voiceInput: String,
    val listening: String,
    val uploadScreenshot: String,
    val clearScreenshot: String,
    val relationshipLabel: String,
    val languageLabel: String,
    val lengthLabel: String,
    val dialectHint: String,
    val generateReplies: String,
    val generating: String,
    val moodInsightTitle: String,
    val emotionLabel: String,
    val subtextLabel: String,
    val strategyLabel: String,
    val nextStepLabel: String,
    val riskScoreLabel: String,
    val copyAction: String,
    val copiedToast: String,
    val whatsappAction: String,
    val shareAction: String,
    val speakAction: String,
    val saveAction: String,
    val savedToast: String,
    val refineShorter: String,
    val refinePoliter: String,
    val refineWarmer: String,
    val refineEmoji: String,
    val modesHeader: String,
    val modesSubheader: String,
    val savedHeader: String,
    val savedStarredTab: String,
    val savedHistoryTab: String,
    val savedOfflineTab: String,
    val searchTemplatesHint: String,
    val settingsHeader: String,
    val signOut: String,
    val deleteAccount: String,
    val writingStyleTitle: String,
    val writingStyleDesc: String,
    val uiLanguageLabel: String,
    val themeLabel: String
)

fun stringsFor(lang: String): BilingualStrings = if (lang == "en") {
    BilingualStrings(
        appTitle = "Alap-Sathi",
        tabHome = "Home",
        tabModes = "Modes",
        tabSaved = "Saved",
        tabSettings = "Settings",
        guideTitle = "Quick 3-Step Guide",
        guideSteps = "1. Paste a message or attach a screenshot  •  2. Pick who it's for  •  3. Tap to copy or send on WhatsApp",
        inputLabel = "Message or situation",
        inputHint = "Paste the message you received, or describe what you want to say...",
        pasteClipboard = "Paste",
        voiceInput = "Voice",
        listening = "Listening...",
        uploadScreenshot = "Screenshot",
        clearScreenshot = "Remove",
        relationshipLabel = "Replying to",
        languageLabel = "Language",
        lengthLabel = "Length",
        dialectHint = "Local flavor (e.g. Dhakaiya, Sylheti, Kolkata)",
        generateReplies = "Get Replies",
        generating = "Writing replies...",
        moodInsightTitle = "What they likely mean",
        emotionLabel = "Mood",
        subtextLabel = "Meaning",
        strategyLabel = "Tip",
        nextStepLabel = "Likely next step",
        riskScoreLabel = "Scam / Risk Level",
        copyAction = "Copy",
        copiedToast = "Copied. Ready to paste!",
        whatsappAction = "WhatsApp",
        shareAction = "Share",
        speakAction = "Listen",
        saveAction = "Save",
        savedToast = "Saved to your list.",
        refineShorter = "Shorter",
        refinePoliter = "Politer",
        refineWarmer = "Warmer",
        refineEmoji = "+ Emoji",
        modesHeader = "Situations",
        modesSubheader = "Choose a situation for more accurate replies.",
        savedHeader = "Saved & Templates",
        savedStarredTab = "Starred",
        savedHistoryTab = "Recent",
        savedOfflineTab = "Offline 160+",
        searchTemplatesHint = "Search ready-made replies...",
        settingsHeader = "Settings",
        signOut = "Sign Out",
        deleteAccount = "Delete Account & Data",
        writingStyleTitle = "My Writing Style",
        writingStyleDesc = "Add a few messages you usually send so replies sound like you.",
        uiLanguageLabel = "App Language",
        themeLabel = "Appearance"
    )
} else {
    BilingualStrings(
        appTitle = "আলাপ-সাথী",
        tabHome = "হোম",
        tabModes = "মোড",
        tabSaved = "সেভড",
        tabSettings = "সেটিংস",
        guideTitle = "সহজ ৩ ধাপে ব্যবহার করুন",
        guideSteps = "১. মেসেজ পেস্ট বা স্ক্রিনশট দিন  •  ২. কার সাথে কথা তা বাছুন  •  ৩. কপি বা হোয়াটসঅ্যাপে পাঠান",
        inputLabel = "মেসেজ বা পরিস্থিতি লিখুন",
        inputHint = "যে মেসেজ পেয়েছেন তা এখানে পেস্ট করুন, অথবা কী বলতে চান লিখুন...",
        pasteClipboard = "পেস্ট",
        voiceInput = "ভয়েস",
        listening = "শুনছি...",
        uploadScreenshot = "স্ক্রিনশট",
        clearScreenshot = "সরান",
        relationshipLabel = "কার সাথে কথা?",
        languageLabel = "ভাষা",
        lengthLabel = "দৈর্ঘ্য",
        dialectHint = "আঞ্চলিক ধাঁচ (যেমন: ঢাকাইয়া, সিলেটি, চাটগাঁইয়া)",
        generateReplies = "রিপ্লাই তৈরি করুন",
        generating = "রিপ্লাই তৈরি হচ্ছে...",
        moodInsightTitle = "মেসেজের ভাব ও পরামর্শ",
        emotionLabel = "মুড",
        subtextLabel = "আসল অর্থ",
        strategyLabel = "পরামর্শ",
        nextStepLabel = "পরবর্তী ধাপ",
        riskScoreLabel = "ঝুঁকির মাত্রা",
        copyAction = "কপি",
        copiedToast = "কপি হয়েছে! এবার চ্যাটে পেস্ট করুন",
        whatsappAction = "হোয়াটসঅ্যাপ",
        shareAction = "শেয়ার",
        speakAction = "শুনুন",
        saveAction = "সেভ",
        savedToast = "আপনার সেভড তালিকায় যোগ হয়েছে",
        refineShorter = "ছোট",
        refinePoliter = "ভদ্র",
        refineWarmer = "আন্তরিক",
        refineEmoji = "ইমোজি",
        modesHeader = "পরিস্থিতি অনুযায়ী মোড",
        modesSubheader = "সঠিক উত্তর পেতে আপনার পরিস্থিতি অনুযায়ী একটি মোড বাছুন।",
        savedHeader = "সেভড ও টেমপ্লেট",
        savedStarredTab = "সেভড",
        savedHistoryTab = "সাম্প্রতিক",
        savedOfflineTab = "অফলাইন ১৬০+",
        searchTemplatesHint = "রেডিমেড রিপ্লাই খুঁজুন...",
        settingsHeader = "সেটিংস",
        signOut = "লগ আউট",
        deleteAccount = "অ্যাকাউন্ট ও ডেটা মুছুন",
        writingStyleTitle = "আমার লেখার ধরন",
        writingStyleDesc = "আপনার নিজের কয়েকটি মেসেজ যোগ করুন, যেন উত্তরগুলো হুবহু আপনার মতো হয়।",
        uiLanguageLabel = "অ্যাপের ভাষা",
        themeLabel = "থিম"
    )
}

fun BilingualStrings.toJsonString(): String {
    return org.json.JSONObject().apply {
        put("appTitle", appTitle)
        put("tabHome", tabHome)
        put("tabModes", tabModes)
        put("tabSaved", tabSaved)
        put("tabSettings", tabSettings)
        put("guideTitle", guideTitle)
        put("guideSteps", guideSteps)
        put("inputLabel", inputLabel)
        put("inputHint", inputHint)
        put("pasteClipboard", pasteClipboard)
        put("voiceInput", voiceInput)
        put("listening", listening)
        put("uploadScreenshot", uploadScreenshot)
        put("clearScreenshot", clearScreenshot)
        put("relationshipLabel", relationshipLabel)
        put("languageLabel", languageLabel)
        put("lengthLabel", lengthLabel)
        put("dialectHint", dialectHint)
        put("generateReplies", generateReplies)
        put("generating", generating)
        put("moodInsightTitle", moodInsightTitle)
        put("emotionLabel", emotionLabel)
        put("subtextLabel", subtextLabel)
        put("strategyLabel", strategyLabel)
        put("nextStepLabel", nextStepLabel)
        put("riskScoreLabel", riskScoreLabel)
        put("copyAction", copyAction)
        put("copiedToast", copiedToast)
        put("whatsappAction", whatsappAction)
        put("shareAction", shareAction)
        put("speakAction", speakAction)
        put("saveAction", saveAction)
        put("savedToast", savedToast)
        put("refineShorter", refineShorter)
        put("refinePoliter", refinePoliter)
        put("refineWarmer", refineWarmer)
        put("refineEmoji", refineEmoji)
        put("modesHeader", modesHeader)
        put("modesSubheader", modesSubheader)
        put("savedHeader", savedHeader)
        put("savedStarredTab", savedStarredTab)
        put("savedHistoryTab", savedHistoryTab)
        put("savedOfflineTab", savedOfflineTab)
        put("searchTemplatesHint", searchTemplatesHint)
        put("settingsHeader", settingsHeader)
        put("signOut", signOut)
        put("deleteAccount", deleteAccount)
        put("writingStyleTitle", writingStyleTitle)
        put("writingStyleDesc", writingStyleDesc)
        put("uiLanguageLabel", uiLanguageLabel)
        put("themeLabel", themeLabel)
    }.toString()
}

fun parseBilingualStringsJson(jsonString: String): BilingualStrings? {
    return try {
        val obj = org.json.JSONObject(jsonString)
        val fallback = stringsFor("en")
        BilingualStrings(
            appTitle = obj.optString("appTitle", fallback.appTitle).ifBlank { fallback.appTitle },
            tabHome = obj.optString("tabHome", fallback.tabHome).ifBlank { fallback.tabHome },
            tabModes = obj.optString("tabModes", fallback.tabModes).ifBlank { fallback.tabModes },
            tabSaved = obj.optString("tabSaved", fallback.tabSaved).ifBlank { fallback.tabSaved },
            tabSettings = obj.optString("tabSettings", fallback.tabSettings).ifBlank { fallback.tabSettings },
            guideTitle = obj.optString("guideTitle", fallback.guideTitle).ifBlank { fallback.guideTitle },
            guideSteps = obj.optString("guideSteps", fallback.guideSteps).ifBlank { fallback.guideSteps },
            inputLabel = obj.optString("inputLabel", fallback.inputLabel).ifBlank { fallback.inputLabel },
            inputHint = obj.optString("inputHint", fallback.inputHint).ifBlank { fallback.inputHint },
            pasteClipboard = obj.optString("pasteClipboard", fallback.pasteClipboard).ifBlank { fallback.pasteClipboard },
            voiceInput = obj.optString("voiceInput", fallback.voiceInput).ifBlank { fallback.voiceInput },
            listening = obj.optString("listening", fallback.listening).ifBlank { fallback.listening },
            uploadScreenshot = obj.optString("uploadScreenshot", fallback.uploadScreenshot).ifBlank { fallback.uploadScreenshot },
            clearScreenshot = obj.optString("clearScreenshot", fallback.clearScreenshot).ifBlank { fallback.clearScreenshot },
            relationshipLabel = obj.optString("relationshipLabel", fallback.relationshipLabel).ifBlank { fallback.relationshipLabel },
            languageLabel = obj.optString("languageLabel", fallback.languageLabel).ifBlank { fallback.languageLabel },
            lengthLabel = obj.optString("lengthLabel", fallback.lengthLabel).ifBlank { fallback.lengthLabel },
            dialectHint = obj.optString("dialectHint", fallback.dialectHint).ifBlank { fallback.dialectHint },
            generateReplies = obj.optString("generateReplies", fallback.generateReplies).ifBlank { fallback.generateReplies },
            generating = obj.optString("generating", fallback.generating).ifBlank { fallback.generating },
            moodInsightTitle = obj.optString("moodInsightTitle", fallback.moodInsightTitle).ifBlank { fallback.moodInsightTitle },
            emotionLabel = obj.optString("emotionLabel", fallback.emotionLabel).ifBlank { fallback.emotionLabel },
            subtextLabel = obj.optString("subtextLabel", fallback.subtextLabel).ifBlank { fallback.subtextLabel },
            strategyLabel = obj.optString("strategyLabel", fallback.strategyLabel).ifBlank { fallback.strategyLabel },
            nextStepLabel = obj.optString("nextStepLabel", fallback.nextStepLabel).ifBlank { fallback.nextStepLabel },
            riskScoreLabel = obj.optString("riskScoreLabel", fallback.riskScoreLabel).ifBlank { fallback.riskScoreLabel },
            copyAction = obj.optString("copyAction", fallback.copyAction).ifBlank { fallback.copyAction },
            copiedToast = obj.optString("copiedToast", fallback.copiedToast).ifBlank { fallback.copiedToast },
            whatsappAction = obj.optString("whatsappAction", fallback.whatsappAction).ifBlank { fallback.whatsappAction },
            shareAction = obj.optString("shareAction", fallback.shareAction).ifBlank { fallback.shareAction },
            speakAction = obj.optString("speakAction", fallback.speakAction).ifBlank { fallback.speakAction },
            saveAction = obj.optString("saveAction", fallback.saveAction).ifBlank { fallback.saveAction },
            savedToast = obj.optString("savedToast", fallback.savedToast).ifBlank { fallback.savedToast },
            refineShorter = obj.optString("refineShorter", fallback.refineShorter).ifBlank { fallback.refineShorter },
            refinePoliter = obj.optString("refinePoliter", fallback.refinePoliter).ifBlank { fallback.refinePoliter },
            refineWarmer = obj.optString("refineWarmer", fallback.refineWarmer).ifBlank { fallback.refineWarmer },
            refineEmoji = obj.optString("refineEmoji", fallback.refineEmoji).ifBlank { fallback.refineEmoji },
            modesHeader = obj.optString("modesHeader", fallback.modesHeader).ifBlank { fallback.modesHeader },
            modesSubheader = obj.optString("modesSubheader", fallback.modesSubheader).ifBlank { fallback.modesSubheader },
            savedHeader = obj.optString("savedHeader", fallback.savedHeader).ifBlank { fallback.savedHeader },
            savedStarredTab = obj.optString("savedStarredTab", fallback.savedStarredTab).ifBlank { fallback.savedStarredTab },
            savedHistoryTab = obj.optString("savedHistoryTab", fallback.savedHistoryTab).ifBlank { fallback.savedHistoryTab },
            savedOfflineTab = obj.optString("savedOfflineTab", fallback.savedOfflineTab).ifBlank { fallback.savedOfflineTab },
            searchTemplatesHint = obj.optString("searchTemplatesHint", fallback.searchTemplatesHint).ifBlank { fallback.searchTemplatesHint },
            settingsHeader = obj.optString("settingsHeader", fallback.settingsHeader).ifBlank { fallback.settingsHeader },
            signOut = obj.optString("signOut", fallback.signOut).ifBlank { fallback.signOut },
            deleteAccount = obj.optString("deleteAccount", fallback.deleteAccount).ifBlank { fallback.deleteAccount },
            writingStyleTitle = obj.optString("writingStyleTitle", fallback.writingStyleTitle).ifBlank { fallback.writingStyleTitle },
            writingStyleDesc = obj.optString("writingStyleDesc", fallback.writingStyleDesc).ifBlank { fallback.writingStyleDesc },
            uiLanguageLabel = obj.optString("uiLanguageLabel", fallback.uiLanguageLabel).ifBlank { fallback.uiLanguageLabel },
            themeLabel = obj.optString("themeLabel", fallback.themeLabel).ifBlank { fallback.themeLabel }
        )
    } catch (_: Exception) {
        null
    }
}

data class AuthScreenCopy(
    val title: String,
    val subtitle: String,
    val benefit1: String,
    val benefit2: String,
    val benefit3: String,
    val continueGoogle: String
)

fun authCopyFor(langCode: String): AuthScreenCopy = when (langCode) {
    "bn" -> AuthScreenCopy(
        title = "আলাপ-সাথী",
        subtitle = "বাংলা ও বিশ্বের সব ভাষায় সঠিক উত্তর লিখুন কয়েক সেকেন্ডে।",
        benefit1 = "মেসেজ বা স্ক্রিনশট দিলেই ৫টি মানানসই রিপ্লাই",
        benefit2 = "বস, প্রিয়জন, আত্মীয় ও কাস্টমারের জন্য আলাদা মোড",
        benefit3 = "অফলাইন ১৬০+ রেডিমেড টেমপ্লেট ও মাল্টি-ল্যাঙ্গুয়েজ সুবিধা",
        continueGoogle = "গুগল দিয়ে শুরু করুন"
    )
    "hi" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "कुछ ही सेकंड में स्वाभाविक और सही जवाब लिखें।",
        benefit1 = "मैसेज या स्क्रीनशॉट डालें और 5 सटीक जवाब पाएं",
        benefit2 = "ऑफिस, परिवार, दोस्तों और ग्राहकों के लिए अलग मोड",
        benefit3 = "160+ ऑफलाइन टेम्पलेट और विश्व की हर भाषा (A–Z)",
        continueGoogle = "Google के साथ जारी रखें"
    )
    "ar" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "اكتب ردوداً طبيعية وذكية خلال ثوانٍ بأي لغة.",
        benefit1 = "ألصق أي رسالة أو لقطة شاشة للحصول على 5 ردود مناسبة",
        benefit2 = "أوضاع مخصصة للعمل والأحبة والعائلة والمبيعات",
        benefit3 = "أكثر من 160 قالباً جاهزاً مع دعم لغات العالم A–Z",
        continueGoogle = "المتابعة باستخدام Google"
    )
    "es" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Escribe respuestas naturales e inteligentes en segundos.",
        benefit1 = "Pega cualquier texto o captura para recibir 5 respuestas",
        benefit2 = "Modos dedicados para trabajo, pareja, familia y ventas",
        benefit3 = "Más de 160 plantillas sin conexión y soporte global A–Z",
        continueGoogle = "Continuar con Google"
    )
    "fr" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Rédigez des réponses naturelles et adaptées en quelques secondes.",
        benefit1 = "Collez un message ou une capture pour obtenir 5 réponses",
        benefit2 = "Modes dédiés pour le travail, les proches, la famille et les ventes",
        benefit3 = "160+ modèles hors ligne et toutes les langues du monde A–Z",
        continueGoogle = "Continuer avec Google"
    )
    "pt" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Escreva respostas naturais e certeiras em segundos.",
        benefit1 = "Cole uma mensagem ou captura para receber 5 respostas",
        benefit2 = "Modos dedicados para trabalho, família, amigos e vendas",
        benefit3 = "Mais de 160 modelos offline e idiomas do mundo A–Z",
        continueGoogle = "Continuar com o Google"
    )
    "de" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Schreibe in Sekunden natürliche und passende Antworten.",
        benefit1 = "Nachricht oder Screenshot einfügen für 5 passende Antworten",
        benefit2 = "Eigene Modi für Beruf, Partner, Familie & Kundenverkauf",
        benefit3 = "160+ Offline-Vorlagen & alle Weltsprachen (A–Z)",
        continueGoogle = "Mit Google fortfahren"
    )
    "id", "ms" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Tulis balasan yang natural dan tepat dalam hitungan detik.",
        benefit1 = "Tempel teks atau tangkapan layar untuk 5 pilihan balasan",
        benefit2 = "Mode khusus untuk kerja, pasangan, keluarga & pelanggan",
        benefit3 = "160+ templat offline & dukungan bahasa dunia A–Z",
        continueGoogle = "Lanjutkan dengan Google"
    )
    "ja" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "自然で心のこもった返信を数秒で作成します。",
        benefit1 = "メッセージやスクリーンショットから最適な5つの返信を提案",
        benefit2 = "仕事・恋人・家族・接客など状況別の専用モード",
        benefit3 = "160以上のオフライン定型文＆世界の言語 (A–Z) 対応",
        continueGoogle = "Google で続行"
    )
    "zh" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "几秒内写出自然、得体的回复。",
        benefit1 = "粘贴文字或聊天截图，立即生成5条贴心回复",
        benefit2 = "内置职场、亲友、家庭与客服销售专属模式",
        benefit3 = "160+ 离线模板与全球多语言支持 (A–Z)",
        continueGoogle = "使用 Google 继续"
    )
    "tr" -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Saniyeler içinde doğal ve doğru yanıtlar yazın.",
        benefit1 = "Mesaj veya ekran görüntüsü ekleyin, 5 özel yanıt alın",
        benefit2 = "İş, sevdikleriniz, aile ve müşteri satışları için modlar",
        benefit3 = "160+ çevrimdışı şablon ve A–Z tüm dünya dilleri",
        continueGoogle = "Google ile devam et"
    )
    else -> AuthScreenCopy(
        title = "Alap-Sathi",
        subtitle = "Write natural, smart replies in seconds across any language.",
        benefit1 = "Paste any text or chat screenshot for 5 tailored replies",
        benefit2 = "Dedicated modes for work, loved ones, family & sales",
        benefit3 = "160+ offline templates & Multi-Language Program (A–Z)",
        continueGoogle = "Continue with Google"
    )
}

