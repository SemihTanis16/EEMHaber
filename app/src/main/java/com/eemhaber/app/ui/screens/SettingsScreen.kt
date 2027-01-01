package com.eemhaber.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eemhaber.app.BuildConfig
import com.eemhaber.app.data.model.AppEndpoints
import com.eemhaber.app.data.model.RssSource
import com.eemhaber.app.data.model.RssSources
import com.eemhaber.app.data.model.SyncIntervalHours
import com.eemhaber.app.data.model.ThemeMode
import com.eemhaber.app.data.remote.ReleaseInfo
import com.eemhaber.app.data.remote.TranslationModelState
import com.eemhaber.app.ui.components.StatusPill
import com.eemhaber.app.ui.components.formatDateTimeTr
import com.eemhaber.app.ui.components.openExternalUrl

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    themeMode: ThemeMode,
    autoTranslateEn: Boolean,
    translationModelState: TranslationModelState,
    isTranslatingNews: Boolean,
    translatedEnglishCount: Int,
    totalEnglishCount: Int,
    activeSources: List<RssSource>,
    disabledSourceIds: Set<String>,
    totalNewsCount: Int,
    totalJobsCount: Int,
    lastNewsSyncAt: Long,
    lastJobsSyncAt: Long,
    lastRemoteConfigSyncAt: Long,
    syncIntervalHours: Int,
    availableUpdate: ReleaseInfo?,
    isCheckingUpdate: Boolean,
    updateDownloadProgress: Int?,
    onThemeChange: (ThemeMode) -> Unit,
    onAutoTranslateChange: (Boolean) -> Unit,
    onTranslatePendingNow: () -> Unit,
    onSyncIntervalChange: (Int) -> Unit,
    onSyncRemoteCatalog: () -> Unit,
    onCheckUpdate: () -> Unit,
    onInstallUpdate: () -> Unit,
    onSourceToggle: (String, Boolean) -> Unit,
    onRefreshAll: () -> Unit,
    onClearCache: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val grouped = activeSources.groupBy { it.group }
    val groupOrder = listOf(
        RssSources.GROUP_SEMICONDUCTOR to "Büyük Yarı İletken Firmaları & Çip Sektörü",
        RssSources.GROUP_TR_EE to "Türkçe EEM Kaynakları",
        RssSources.GROUP_GLOBAL_EE to "Uluslararası Mühendislik & Güç Elektroniği"
    )

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            title = {
                Text(
                    text = "Ayarlar & Güncelleme",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Translation Card
            item(key = "translation_card") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                                Column {
                                    Text(
                                        "İngilizce → Türkçe Çeviri",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "Cihaz içi ML Kit + çevrimiçi yedek çeviri",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = autoTranslateEn,
                                onCheckedChange = onAutoTranslateChange
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                label = translationModelState.label,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Çevrilen: $translatedEnglishCount / $totalEnglishCount EN haber",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isTranslatingNews) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedButton(
                            onClick = onTranslatePendingNow,
                            enabled = !isTranslatingNews,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isTranslatingNews) "Çevriliyor..." else "İngilizce Haberleri Şimdi Çevir")
                        }
                    }
                }
            }

            // OTA & App Auto-Update Card
            item(key = "updates_card") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudSync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                "Otomatik Güncelleme (APK Kurmadan)",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Text(
                            text = "Haber kaynakları ile Bursa & Balıkesir rehber ilanları GitHub üzerinden otomatik çekilir; yeni kaynak eklendiğinde APK'yı yeniden kurmanız gerekmez.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Arka plan senkronizasyon sıklığı:",
                            style = MaterialTheme.typography.labelLarge
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val intervals = SyncIntervalHours.entries
                            intervals.forEachIndexed { index, item ->
                                SegmentedButton(
                                    selected = syncIntervalHours == item.hours,
                                    onClick = { onSyncIntervalChange(item.hours) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = intervals.size)
                                ) {
                                    Text(item.shortLabel, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        Text(
                            text = "OTA katalog son kontrol: ${formatDateTimeTr(lastRemoteConfigSyncAt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = onSyncRemoteCatalog,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Uzak Kaynak Listesini Şimdi Güncelle")
                        }

                        HorizontalDivider()

                        Column {
                            Text(
                                "Uygulama Sürümü: v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Yeni APK sürümlerini GitHub Releases'ten kontrol eder.",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        if (availableUpdate != null) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        "Yeni sürüm hazır: v${availableUpdate.versionName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    if (availableUpdate.notes.isNotBlank()) {
                                        Text(
                                            availableUpdate.notes.take(240),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    if (updateDownloadProgress != null) {
                                        LinearProgressIndicator(
                                            progress = { updateDownloadProgress / 100f },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Text("İndiriliyor... %$updateDownloadProgress")
                                    } else {
                                        Button(
                                            onClick = {
                                                if (!availableUpdate.apkDownloadUrl.isNullOrBlank()) {
                                                    onInstallUpdate()
                                                } else {
                                                    openExternalUrl(context, availableUpdate.releasePageUrl)
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Tek Tuşla İndir ve Kur")
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onCheckUpdate,
                            enabled = !isCheckingUpdate,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (isCheckingUpdate) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kontrol ediliyor...")
                            } else {
                                Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Uygulama Güncellemesi Denetle")
                            }
                        }
                    }
                }
            }

            item(key = "theme_card") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Görünüm Teması", style = MaterialTheme.typography.titleMedium)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            val modes = ThemeMode.entries
                            modes.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = themeMode == mode,
                                    onClick = { onThemeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(index = index, count = modes.size)
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "cache_card") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Çevrimdışı Önbellek", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Haber: $totalNewsCount • İş ilanı: $totalJobsCount • Aktif kaynak: ${activeSources.count { it.id !in disabledSourceIds }}/${activeSources.size}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Haber son güncelleme: ${formatDateTimeTr(lastNewsSyncAt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "İlan son güncelleme: ${formatDateTimeTr(lastJobsSyncAt)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(onClick = onRefreshAll, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Tümünü Yenile")
                            }
                            OutlinedButton(onClick = onClearCache, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Temizle")
                            }
                        }
                    }
                }
            }

            groupOrder.forEach { (groupKey, title) ->
                val list = grouped[groupKey].orEmpty()
                if (list.isNotEmpty()) {
                    item(key = "header_$groupKey") {
                        Text(
                            text = "$title (${list.size})",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                    items(items = list, key = { it.id }) { source ->
                        val enabled = source.id !in disabledSourceIds
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(text = source.name, style = MaterialTheme.typography.titleMedium)
                                        StatusPill(
                                            label = source.language,
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (!source.defaultCompany.isNullOrBlank()) {
                                            StatusPill(
                                                label = source.defaultCompany,
                                                containerColor = Color(0xFF4F46E5).copy(alpha = 0.14f),
                                                contentColor = Color(0xFF4F46E5)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = source.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = enabled,
                                    onCheckedChange = { checked -> onSourceToggle(source.id, checked) }
                                )
                            }
                        }
                    }
                }
            }

            item(key = "about_card") {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("EEMHaber Hakkında", style = MaterialTheme.typography.titleMedium)
                        HorizontalDivider()
                        Text("Sürüm: v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Elektrik-elektronik mühendisliği, büyük yarı iletken firmaları, otomatik İngilizce→Türkçe çeviri ve Bursa & Balıkesir OSB iş ilanlarını tek uygulamada birleştirir.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = { openExternalUrl(context, AppEndpoints.GITHUB_REPO_URL) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GitHub Deposunu Aç (${AppEndpoints.GITHUB_OWNER}/${AppEndpoints.GITHUB_REPO})")
                        }
                    }
                }
            }
        }
    }
}
