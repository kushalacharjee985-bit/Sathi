package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BusinessProduct
import com.example.model.UiState
import com.example.ui.BilingualStrings
import com.example.ui.theme.SafeEmerald
import com.example.util.DeviceUtils
import com.example.viewmodel.AlapSathiViewModel

@Composable
private fun SubPageScaffold(
    title: String,
    uiLang: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("subpage_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = if (uiLang == "en") "Back" else "পিছনে"
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content(PaddingValues(16.dp))
        }
    }
}

@Composable
fun WritingStyleSubPage(
    viewModel: AlapSathiViewModel,
    strings: BilingualStrings,
    uiLang: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val profile = (profileState as? UiState.Success)?.data

    var styleEnabled by remember(profile?.styleTwinEnabled) {
        mutableStateOf(profile?.styleTwinEnabled ?: false)
    }
    var newSample by remember { mutableStateOf("") }
    val samples = remember { mutableStateListOf<String>() }

    LaunchedEffect(profile?.styleSampleMessages) {
        val loaded = profile?.styleSampleMessages.orEmpty()
        samples.clear()
        samples.addAll(loaded)
    }

    SubPageScaffold(
        title = strings.writingStyleTitle,
        uiLang = uiLang,
        onBack = onBack,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = strings.writingStyleDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiLang == "en") "Use my writing style" else "আমার লেখার ধরন ব্যবহার করুন",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (uiLang == "en") "Apply your tone automatically to replies" else "রিপ্লাইগুলোতে আপনার কথার ধরন যোগ হবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = styleEnabled,
                            onCheckedChange = { styleEnabled = it },
                            modifier = Modifier.testTag("style_twin_switch")
                        )
                    }
                }
            }

            if (!profile?.stylePersonaSummary.isNullOrBlank()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (uiLang == "en") "Detected style summary" else "শনাক্তকৃত লেখার ধরন",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = profile?.stylePersonaSummary.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (uiLang == "en") "Your sample messages (${samples.size})" else "আপনার নমুনা মেসেজ (${samples.size}টি)",
                            style = MaterialTheme.typography.titleSmall
                        )

                        samples.forEachIndexed { idx, sample ->
                            Surface(
                                color = MaterialTheme.colorScheme.background,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = sample,
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { samples.removeAt(idx) }) {
                                        Icon(
                                            Icons.Rounded.Delete,
                                            contentDescription = "Remove sample",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newSample,
                                onValueChange = { newSample = it },
                                placeholder = {
                                    Text(
                                        if (uiLang == "en") "e.g. Accha bro, ektu por kotha bolchi..."
                                        else "যেমন: আচ্ছা ভাই, একটু পরে কল দিচ্ছি..."
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            FilledTonalButton(
                                onClick = {
                                    val clean = newSample.trim()
                                    if (clean.isNotEmpty() && samples.size < 10) {
                                        samples.add(clean)
                                        newSample = ""
                                    }
                                }
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add sample")
                            }
                        }

                        Button(
                            onClick = { viewModel.updateStyleTwin(styleEnabled, samples.toList()) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_style_twin_button")
                        ) {
                            Text(if (uiLang == "en") "Save Style" else "সেভ করুন")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AiKeyboardSubPage(
    viewModel: AlapSathiViewModel,
    strings: BilingualStrings,
    uiLang: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val transformState by viewModel.quickTransformResult.collectAsStateWithLifecycle()
    var keyboardEnabled by remember { mutableStateOf(DeviceUtils.isAlapKeyboardEnabled(context)) }
    var testText by remember { mutableStateOf("") }

    SubPageScaffold(
        title = if (uiLang == "en") "AI Keyboard" else "AI কীবোর্ড",
        uiLang = uiLang,
        onBack = onBack,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (keyboardEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.Settings,
                                contentDescription = null,
                                tint = if (keyboardEnabled) SafeEmerald else MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text(
                                    text = if (keyboardEnabled) {
                                        if (uiLang == "en") "Keyboard is enabled" else "কীবোর্ড চালু আছে"
                                    } else {
                                        if (uiLang == "en") "Keyboard not enabled yet" else "কীবোর্ড এখনো চালু করা হয়নি"
                                    },
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (uiLang == "en") {
                                        "Step 1: Enable Alap-Sathi Keyboard in Android settings. Step 2: Switch to it while typing."
                                    } else {
                                        "ধাপ ১: সেটিংস থেকে আলাপ-সাথী কীবোর্ড চালু করুন। ধাপ ২: টাইপ করার সময় এটি বাছুন।"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    DeviceUtils.openInputMethodSettings(context)
                                    keyboardEnabled = DeviceUtils.isAlapKeyboardEnabled(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("enable_keyboard_button")
                            ) {
                                Text(if (uiLang == "en") "1. Enable" else "১. চালু করুন")
                            }
                            OutlinedButton(
                                onClick = {
                                    keyboardEnabled = DeviceUtils.isAlapKeyboardEnabled(context)
                                    DeviceUtils.showInputMethodPicker(context)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("switch_keyboard_button")
                            ) {
                                Text(if (uiLang == "en") "2. Switch" else "২. পরিবর্তন")
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (uiLang == "en") "Try quick text rewrite" else "দ্রুত টেক্সট পরিবর্তন পরীক্ষা করুন",
                            style = MaterialTheme.typography.titleSmall
                        )
                        OutlinedTextField(
                            value = testText,
                            onValueChange = { testText = it },
                            placeholder = {
                                Text(
                                    if (uiLang == "en") "Type a rough sentence here..."
                                    else "যেমন: bhai ajke ashte parbo na..."
                                )
                            },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val actions = listOf(
                                Triple("politer", "ভদ্র করুন", "Politer"),
                                Triple("bn", "বাংলায়", "To Bengali"),
                                Triple("en", "ইংরেজিতে", "To English"),
                                Triple("fix", "বানান ঠিক", "Fix Grammar")
                            )
                            actions.forEach { (actionId, bn, en) ->
                                FilledTonalButton(onClick = { viewModel.runQuickTransform(testText, actionId) }) {
                                    Text(if (uiLang == "en") en else bn)
                                }
                            }
                        }

                        when (val st = transformState) {
                            is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp))
                            is UiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error)
                            is UiState.Success -> {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = st.data,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        TextButton(
                                            onClick = {
                                                DeviceUtils.copyToClipboard(context, st.data)
                                                viewModel.showMessage(strings.copiedToast)
                                            }
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.copyAction)
                                        }
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WhatsAppDirectSubPage(
    viewModel: AlapSathiViewModel,
    uiLang: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var phone by remember { mutableStateOf("+880") }
    var message by remember { mutableStateOf("") }

    SubPageScaffold(
        title = if (uiLang == "en") "Direct WhatsApp Sender" else "সরাসরি হোয়াটসঅ্যাপ মেসেজ",
        uiLang = uiLang,
        onBack = onBack,
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (uiLang == "en") {
                    "Send a WhatsApp message to any phone number without saving them in your contacts."
                } else {
                    "ফোনে নম্বর সেভ না করেই যেকোনো নম্বরে সরাসরি হোয়াটসঅ্যাপ মেসেজ পাঠান।"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text(if (uiLang == "en") "Phone number with country code" else "কান্ট্রি কোডসহ ফোন নম্বর") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text(if (uiLang == "en") "Message" else "মেসেজ") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (phone.filter { it.isDigit() }.length < 6) {
                                viewModel.showMessage(
                                    if (uiLang == "en") "Please enter a valid phone number." else "সঠিক ফোন নম্বর দিন।"
                                )
                            } else {
                                DeviceUtils.openWhatsAppWithText(context, message, phone)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_whatsapp_direct_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (uiLang == "en") "Open in WhatsApp" else "হোয়াটসঅ্যাপে পাঠান")
                    }
                }
            }
        }
    }
}

@Composable
fun ShopCatalogSubPage(
    viewModel: AlapSathiViewModel,
    uiLang: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val businessState by viewModel.businessProfileState.collectAsStateWithLifecycle()
    val business = (businessState as? UiState.Success)?.data

    var shopName by remember(business?.shopName) { mutableStateOf(business?.shopName.orEmpty()) }
    var insideDhaka by remember(business?.deliveryInsideDhaka) {
        mutableStateOf((business?.deliveryInsideDhaka ?: 70L).toString())
    }
    var outsideDhaka by remember(business?.deliveryOutsideDhaka) {
        mutableStateOf((business?.deliveryOutsideDhaka ?: 130L).toString())
    }
    var returnPolicy by remember(business?.returnPolicy) {
        mutableStateOf(business?.returnPolicy ?: "ডেলিভারি ম্যানের সামনে প্রোডাক্ট চেক করে নেবেন।")
    }
    var greeting by remember(business?.autoReplyGreeting) {
        mutableStateOf(business?.autoReplyGreeting ?: "আসসালামু আলাইকুম! আমাদের পেজে স্বাগতম।")
    }
    val payments = remember { mutableStateListOf("bKash", "Nagad", "COD") }
    val products = remember { mutableStateListOf<BusinessProduct>() }
    var showAddProduct by remember { mutableStateOf(false) }

    LaunchedEffect(business) {
        if (business != null) {
            payments.clear()
            payments.addAll(business.paymentMethods)
            products.clear()
            products.addAll(business.products)
        }
    }

    if (showAddProduct) {
        AddShopProductDialog(
            uiLang = uiLang,
            onDismiss = { showAddProduct = false },
            onAdd = { name, price, details ->
                products.add(BusinessProduct(name = name, price = price, details = details))
                showAddProduct = false
            }
        )
    }

    SubPageScaffold(
        title = if (uiLang == "en") "My Shop Details" else "আমার শপ ও পণ্যের তালিকা",
        uiLang = uiLang,
        onBack = onBack,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = padding,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = if (uiLang == "en") {
                        "Save your shop prices and delivery fees so Customer Sales replies include accurate details automatically."
                    } else {
                        "আপনার শপের দাম ও ডেলিভারি চার্জ একবার সেভ করে রাখুন, কাস্টমার রিপ্লাইয়ে স্বয়ংক্রিয়ভাবে তা যুক্ত হবে।"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = shopName,
                            onValueChange = { shopName = it },
                            label = { Text(if (uiLang == "en") "Shop / Page Name" else "শপ বা পেজের নাম") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = insideDhaka,
                                onValueChange = { insideDhaka = it },
                                label = { Text(if (uiLang == "en") "Dhaka Fee (৳)" else "ঢাকার চার্জ (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = outsideDhaka,
                                onValueChange = { outsideDhaka = it },
                                label = { Text(if (uiLang == "en") "Outside (৳)" else "ঢাকার বাইরে (৳)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (uiLang == "en") "Payment methods" else "পেমেন্ট মাধ্যম",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("bKash", "Nagad", "Rocket", "COD").forEach { method ->
                                    val selected = payments.contains(method)
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected) payments.remove(method) else payments.add(method)
                                        },
                                        label = { Text(method) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = greeting,
                            onValueChange = { greeting = it },
                            label = { Text(if (uiLang == "en") "Welcome Greeting" else "স্বাগতম মেসেজ") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = returnPolicy,
                            onValueChange = { returnPolicy = it },
                            label = { Text(if (uiLang == "en") "Return Policy" else "রিটার্ন পলিসি") },
                            minLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (uiLang == "en") "Products (${products.size})" else "পণ্যসমূহ (${products.size}টি)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            TextButton(onClick = { showAddProduct = true }) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (uiLang == "en") "Add Product" else "পণ্য যোগ করুন")
                            }
                        }

                        if (products.isEmpty()) {
                            Text(
                                text = if (uiLang == "en") "No products added yet." else "এখনো কোনো পণ্য যোগ করা হয়নি।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            products.forEachIndexed { idx, prod ->
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(prod.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "৳${prod.price}${if (prod.details.isNotBlank()) " • ${prod.details}" else ""}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { products.removeAt(idx) }) {
                                            Icon(Icons.Rounded.Delete, contentDescription = "Remove product")
                                        }
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.saveBusinessProfile(
                                    shopName = shopName.trim(),
                                    insideDhaka = insideDhaka.toLongOrNull() ?: 70L,
                                    outsideDhaka = outsideDhaka.toLongOrNull() ?: 130L,
                                    paymentMethods = payments.toList(),
                                    returnPolicy = returnPolicy.trim(),
                                    greeting = greeting.trim(),
                                    products = products.toList()
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_shop_catalog_button")
                        ) {
                            Text(if (uiLang == "en") "Save Shop Details" else "শপের তথ্য সেভ করুন", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddShopProductDialog(
    uiLang: String,
    onDismiss: () -> Unit,
    onAdd: (String, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (uiLang == "en") "Add Product" else "নতুন পণ্য যোগ করুন") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(if (uiLang == "en") "Product Name" else "পণ্যের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text(if (uiLang == "en") "Price (BDT)" else "দাম (টাকা)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text(if (uiLang == "en") "Sizes / Colors / Note" else "সাইজ / কালার / বিবরণ") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val cleanName = name.trim()
                    val parsedPrice = price.toLongOrNull() ?: 0L
                    if (cleanName.isNotEmpty()) {
                        onAdd(cleanName, parsedPrice, details.trim())
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(if (uiLang == "en") "Add" else "যোগ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (uiLang == "en") "Cancel" else "বাতিল")
            }
        }
    )
}
