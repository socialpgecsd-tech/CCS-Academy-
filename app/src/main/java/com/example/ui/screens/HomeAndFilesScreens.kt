package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettings
import com.example.data.CLASS_FILTERS
import com.example.data.Suggestion
import com.example.data.SuggestionAccessStatus
import com.example.data.UiState
import com.example.data.UnlockedItem
import com.example.ui.components.AcademyLogo
import com.example.ui.theme.BkashPink
import com.example.ui.theme.CyanDark
import com.example.ui.theme.DocBlue
import com.example.ui.theme.DocBlueSoft
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldFree
import com.example.ui.theme.HeroBlueEnd
import com.example.ui.theme.NavyLight
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.PdfRed
import com.example.ui.theme.PdfRedSoft
import com.example.util.toBengaliDigits
import java.util.Calendar

@Composable
fun AcademyStickyHeader(
    appSettings: AppSettings,
    onAdminClick: () -> Unit,
) {
    Surface(
        color = NavyPrimary,
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
            ) {
                AcademyLogo(
                    logoBase64 = appSettings.logoBase64,
                    logoZoom = appSettings.logoZoom,
                    logoFit = appSettings.logoFit,
                    size = 44.dp,
                    cornerRadius = 12.dp,
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = ElectricCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Discreet Admin icon button — requires verified admin Google login + custom PIN
            IconButton(
                onClick = onAdminClick,
                modifier = Modifier.testTag("admin_header_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = stringResource(R.string.btn_admin),
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun HomeSuggestionsScreen(
    appSettings: AppSettings,
    suggestionsState: UiState<List<Suggestion>>,
    unlockedIds: Set<String>,
    searchQuery: String,
    selectedClass: String,
    isAdminAuthenticated: Boolean,
    onSearchChange: (String) -> Unit,
    onClassSelect: (String) -> Unit,
    onSuggestionAction: (Suggestion) -> Unit,
    onSeedSampleSuggestions: () -> Unit,
) {
    val allSuggestions = (suggestionsState as? UiState.Success)?.data.orEmpty()
    val filtered = allSuggestions.filter { item ->
        val matchesClass = selectedClass == "সব" || item.className == selectedClass
        val q = searchQuery.trim().lowercase()
        val matchesQuery = q.isEmpty() ||
            item.title.lowercase().contains(q) ||
            item.className.lowercase().contains(q) ||
            item.description.lowercase().contains(q)
        matchesClass && matchesQuery
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useTwoColumns = maxWidth >= 600.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero Banner
            item(key = "hero") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyPrimary, NavyLight, HeroBlueEnd),
                            )
                        )
                        .padding(18.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AcademyLogo(
                            logoBase64 = appSettings.logoBase64,
                            logoZoom = appSettings.logoZoom,
                            logoFit = appSettings.logoFit,
                            size = 64.dp,
                            cornerRadius = 16.dp,
                            borderColor = ElectricCyan.copy(alpha = 0.6f),
                            borderWidth = 2.dp,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.hero_headline),
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(R.string.hero_subheadline),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDBEAFE),
                            )
                        }
                    }
                }
            }

            // Search bar
            item(key = "search") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("clear_search_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "মুছুন",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input"),
                )
            }

            // Class Filter Pills
            item(key = "filters") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CLASS_FILTERS, key = { it }) { cls ->
                        val active = cls == selectedClass
                        FilterChip(
                            selected = active,
                            onClick = { onClassSelect(cls) },
                            label = {
                                Text(text = cls, style = MaterialTheme.typography.labelLarge)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = active,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = NavyPrimary,
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("class_filter_$cls"),
                        )
                    }
                }
            }

            // List Header
            item(key = "list_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (selectedClass == "সব") "সকল সাজেশন" else "$selectedClass সাজেশন",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = NavyPrimary.copy(alpha = 0.1f),
                    ) {
                        Text(
                            text = "${filtered.size.toBengaliDigits()}টি ফাইল",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // State Content
            when (suggestionsState) {
                is UiState.Loading -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = NavyPrimary)
                        }
                    }
                }
                is UiState.Error -> {
                    item(key = "error") {
                        EmptyStateCard(
                            icon = Icons.Rounded.AutoStories,
                            title = "সাজেশন লোড করা যায়নি",
                            subtitle = suggestionsState.message,
                        )
                    }
                }
                is UiState.Success -> {
                    if (filtered.isEmpty()) {
                        item(key = "empty") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                EmptyStateCard(
                                    icon = Icons.Rounded.AutoStories,
                                    title = stringResource(R.string.empty_suggestions),
                                    subtitle = if (allSuggestions.isEmpty()) {
                                        "শীঘ্রই নতুন সাজেশন ও নোটস যুক্ত করা হবে।"
                                    } else {
                                        "অন্য কোনো বিষয় বা শ্রেণি দিয়ে আবার খুঁজে দেখুন।"
                                    },
                                )
                                if (isAdminAuthenticated && allSuggestions.isEmpty()) {
                                    Button(
                                        onClick = onSeedSampleSuggestions,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ElectricCyan,
                                            contentColor = Color.White,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("seed_suggestions_button"),
                                    ) {
                                        Text(
                                            text = "নমুনা সাজেশনসমূহ যুক্ত করুন",
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                        }
                    } else if (useTwoColumns) {
                        val rows = filtered.chunked(2)
                        items(rows, key = { pair -> pair.joinToString("_") { it.id } }) { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                pair.forEach { suggestion ->
                                    val status = if (suggestion.price == 0L || suggestion.id in unlockedIds) {
                                        SuggestionAccessStatus.UNLOCKED
                                    } else {
                                        SuggestionAccessStatus.LOCKED
                                    }
                                    SuggestionCard(
                                        suggestion = suggestion,
                                        status = status,
                                        onAction = { onSuggestionAction(suggestion) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    } else {
                        items(filtered, key = { it.id }) { suggestion ->
                            val status = if (suggestion.price == 0L || suggestion.id in unlockedIds) {
                                SuggestionAccessStatus.UNLOCKED
                            } else {
                                SuggestionAccessStatus.LOCKED
                            }
                            SuggestionCard(
                                suggestion = suggestion,
                                status = status,
                                onAction = { onSuggestionAction(suggestion) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // Footer
            item(key = "footer") {
                val year = Calendar.getInstance().get(Calendar.YEAR)
                Text(
                    text = stringResource(R.string.copyright_footer, year),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                )
            }
        }
    }
}

@Composable
fun SuggestionCard(
    suggestion: Suggestion,
    status: SuggestionAccessStatus,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPdf = suggestion.type == "PDF"
    val badgeBg = if (isPdf) PdfRedSoft else DocBlueSoft
    val badgeFg = if (isPdf) PdfRed else DocBlue
    val isFree = suggestion.price == 0L

    Card(
        modifier = modifier.testTag("suggestion_card_${suggestion.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(color = badgeBg, shape = RoundedCornerShape(50)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = if (isPdf) Icons.Rounded.PictureAsPdf else Icons.Rounded.Description,
                            contentDescription = null,
                            tint = badgeFg,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = suggestion.type,
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeFg,
                        )
                    }
                }
                Text(
                    text = suggestion.className,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Text(
                text = suggestion.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (suggestion.description.isNotBlank()) {
                Text(
                    text = suggestion.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "মূল্য:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (isFree) "ফ্রি" else "৳${suggestion.price.toBengaliDigits()}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isFree) EmeraldFree else MaterialTheme.colorScheme.primary,
                )
            }

            when (status) {
                SuggestionAccessStatus.UNLOCKED -> {
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanDark,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("action_unlocked_${suggestion.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFree) "দেখুন ও ডাউনলোড (ফ্রি)" else stringResource(R.string.btn_view_download),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                SuggestionAccessStatus.LOCKED -> {
                    Button(
                        onClick = onAction,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BkashPink,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("action_pay_${suggestion.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "বিকাশ পেমেন্ট (৳${suggestion.price.toBengaliDigits()})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MyFilesScreen(
    unlockedItems: List<UnlockedItem>,
    freeSuggestions: List<Suggestion>,
    onOpenUnlocked: (UnlockedItem) -> Unit,
    onOpenFree: (Suggestion) -> Unit,
    onBrowseHome: () -> Unit,
) {
    val unlockedIds = unlockedItems.map { it.suggestionId }.toSet()
    val extraFree = freeSuggestions.filter { it.price == 0L && it.id !in unlockedIds }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 840.dp),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "আমার আনলক করা ফাইলসমূহ",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "পেমেন্ট করার সাথে সাথেই আনলক হওয়া সকল ফাইল এখানে সংরক্ষিত থাকে।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = ElectricCyan.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(
                        text = "${(unlockedItems.size + extraFree.size).toBengaliDigits()}টি",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavyPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
            }
        }

        if (unlockedItems.isEmpty() && extraFree.isEmpty()) {
            item(key = "empty") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    EmptyStateCard(
                        icon = Icons.Rounded.FolderOpen,
                        title = "কোনো আনলক করা ফাইল নেই",
                        subtitle = stringResource(R.string.empty_my_files),
                    )
                    Button(
                        onClick = onBrowseHome,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("browse_suggestions_button"),
                    ) {
                        Text(
                            text = "সাজেশনসমূহ দেখুন",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        } else {
            items(unlockedItems, key = { "unlocked_${it.suggestionId}" }) { item ->
                UnlockedFileCard(
                    title = item.title,
                    className = item.className,
                    type = item.type,
                    badgeText = if (item.price == 0L) "ফ্রি" else "আনলক সম্পন্ন",
                    onOpen = { onOpenUnlocked(item) },
                )
            }
            if (extraFree.isNotEmpty()) {
                item(key = "free_header") {
                    Text(
                        text = "সবার জন্য ফ্রি ফাইল",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
                items(extraFree, key = { "free_${it.id}" }) { sug ->
                    UnlockedFileCard(
                        title = sug.title,
                        className = sug.className,
                        type = sug.type,
                        badgeText = "ফ্রি",
                        onOpen = { onOpenFree(sug) },
                    )
                }
            }
        }
    }
}

@Composable
private fun UnlockedFileCard(
    title: String,
    className: String,
    type: String,
    badgeText: String,
    onOpen: () -> Unit,
) {
    val isPdf = type == "PDF"
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isPdf) PdfRedSoft else DocBlueSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPdf) Icons.Rounded.PictureAsPdf else Icons.Rounded.Description,
                    contentDescription = type,
                    tint = if (isPdf) PdfRed else DocBlue,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "$className • $type",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        color = EmeraldFree.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldFree,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Icon(
                imageVector = Icons.Rounded.DownloadDone,
                contentDescription = "খুলুন",
                tint = CyanDark,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(18.dp),
            ),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}
