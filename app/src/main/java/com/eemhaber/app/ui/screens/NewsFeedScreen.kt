package com.eemhaber.app.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.data.model.NewsLanguageFilter
import com.eemhaber.app.data.model.SemiconductorCompanies
import com.eemhaber.app.data.model.ThemeMode
import com.eemhaber.app.data.remote.ReleaseInfo
import com.eemhaber.app.data.remote.TranslationModelState
import com.eemhaber.app.ui.components.InfoBanner
import com.eemhaber.app.ui.components.NewsCompactCard
import com.eemhaber.app.ui.components.NewsHeroCard
import com.eemhaber.app.ui.components.formatRelativeTimeTr
import com.eemhaber.app.ui.components.icon
import com.eemhaber.app.ui.components.openExternalUrl
import com.eemhaber.app.ui.state.NewsFilterState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsFeedScreen(
    articles: List<NewsArticle>,
    filterState: NewsFilterState,
    isRefreshing: Boolean,
    isTranslating: Boolean,
    autoTranslateEn: Boolean,
    translationModelState: TranslationModelState,
    bannerMessage: String?,
    lastSyncAt: Long,
    themeMode: ThemeMode,
    availableUpdate: ReleaseInfo?,
    updateDownloadProgress: Int?,
    onQueryChange: (String) -> Unit,
    onCategoryChange: (EemCategory) -> Unit,
    onLanguageChange: (NewsLanguageFilter) -> Unit,
    onCompanyChange: (String) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit,
    onToggleAutoTranslate: () -> Unit,
    onCycleTheme: () -> Unit,
    onInstallUpdate: () -> Unit,
    onDismissUpdate: () -> Unit,
    onArticleClick: (NewsArticle) -> Unit,
    onBookmarkToggle: (NewsArticle) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSearch by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = "EEMHaber",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (lastSyncAt > 0L) {
                                "Son güncelleme: ${formatRelativeTimeTr(lastSyncAt)}"
                            } else {
                                "EEM & Yarı İletken Haber Akışı"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            actions = {
                IconButton(onClick = onToggleAutoTranslate) {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = if (autoTranslateEn) "Türkçe çeviri açık" else "Türkçe çeviri kapalı",
                        tint = if (autoTranslateEn) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
                IconButton(onClick = { showSearch = !showSearch }) {
                    Icon(
                        imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Ara"
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Yenile")
                }
                IconButton(onClick = onCycleTheme) {
                    Icon(
                        imageVector = Icons.Rounded.Contrast,
                        contentDescription = "Tema: ${themeMode.label}"
                    )
                }
            }
        )

        if (showSearch) {
            OutlinedTextField(
                value = filterState.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Haber veya firma ara (TSMC, NVIDIA, PLC, GES...)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (filterState.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Temizle")
                        }
                    }
                }
            )
        }

        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            val languages = NewsLanguageFilter.entries
            languages.forEachIndexed { index, lang ->
                SegmentedButton(
                    selected = filterState.language == lang,
                    onClick = { onLanguageChange(lang) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = languages.size)
                ) {
                    Text(lang.label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EemCategory.entries.forEach { category ->
                FilterChip(
                    selected = filterState.category == category,
                    onClick = { onCategoryChange(category) },
                    label = { Text(category.shortName) },
                    leadingIcon = {
                        Icon(
                            imageVector = category.icon(),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        if (filterState.category == EemCategory.ALL ||
            filterState.category == EemCategory.SEMICONDUCTOR ||
            filterState.selectedCompany != "Tümü"
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Çip:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                SemiconductorCompanies.filterOptions.forEach { company ->
                    FilterChip(
                        selected = filterState.selectedCompany == company,
                        onClick = { onCompanyChange(company) },
                        label = {
                            Text(
                                SemiconductorCompanies.shortLabel(company),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier.fillMaxSize()
        ) {
            if (articles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Bu filtreye uygun haber bulunamadı.",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = onResetFilters) {
                            Text("Filtreleri Temizle")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (availableUpdate != null) {
                        item(key = "update_banner") {
                            UpdateAvailableCard(
                                release = availableUpdate,
                                downloadProgress = updateDownloadProgress,
                                onInstall = {
                                    if (!availableUpdate.apkDownloadUrl.isNullOrBlank()) {
                                        onInstallUpdate()
                                    } else {
                                        openExternalUrl(context, availableUpdate.releasePageUrl)
                                    }
                                },
                                onDismiss = onDismissUpdate
                            )
                        }
                    }

                    if (isTranslating || translationModelState == TranslationModelState.DOWNLOADING) {
                        item(key = "translating_banner") {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Translate,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (translationModelState == TranslationModelState.DOWNLOADING) {
                                                "Türkçe çeviri modeli hazırlanıyor..."
                                            } else {
                                                "İngilizce haberler Türkçeye çevriliyor..."
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }

                    if (!bannerMessage.isNullOrBlank()) {
                        item(key = "news_banner") {
                            InfoBanner(message = bannerMessage)
                        }
                    }

                    val hero = articles.first()
                    item(key = "hero_${hero.id}") {
                        NewsHeroCard(
                            article = hero,
                            preferTurkish = autoTranslateEn,
                            onClick = { onArticleClick(hero) },
                            onBookmarkToggle = { onBookmarkToggle(hero) }
                        )
                    }

                    items(
                        items = articles.drop(1),
                        key = { it.id }
                    ) { article ->
                        NewsCompactCard(
                            article = article,
                            preferTurkish = autoTranslateEn,
                            onClick = { onArticleClick(article) },
                            onBookmarkToggle = { onBookmarkToggle(article) }
                        )
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateAvailableCard(
    release: ReleaseInfo,
    downloadProgress: Int?,
    onInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Yeni sürüm: v${release.versionName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (downloadProgress != null) {
                LinearProgressIndicator(
                    progress = { downloadProgress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "İndiriliyor... %$downloadProgress",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Button(onClick = onInstall, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        if (!release.apkDownloadUrl.isNullOrBlank()) {
                            "İndir ve Güncelle"
                        } else {
                            "GitHub Sürüm Sayfasını Aç"
                        }
                    )
                }
            }
        }
    }
}
