package com.eemhaber.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.JobSourceType
import com.eemhaber.app.ui.components.CategoryBadge
import com.eemhaber.app.ui.components.InfoBanner
import com.eemhaber.app.ui.components.StatusPill
import com.eemhaber.app.ui.components.formatDateTimeTr
import com.eemhaber.app.ui.components.openExternalUrl
import com.eemhaber.app.ui.components.shareText

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun JobDetailScreen(
    job: JobListing?,
    onBookmarkToggle: (JobListing) -> Unit,
    onEditClick: (JobListing) -> Unit,
    onDeleteConfirm: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("İlan Detayı", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (job != null) {
                        IconButton(onClick = { onBookmarkToggle(job) }) {
                            Icon(
                                imageVector = if (job.isBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = "Kaydet"
                            )
                        }
                        IconButton(
                            onClick = {
                                shareText(
                                    context,
                                    job.title,
                                    buildString {
                                        append("${job.title}\n")
                                        append("${job.company} • Bursa (${job.locationLabel})\n")
                                        append("${job.workMode} • ${job.experienceLevel}\n")
                                        if (!job.applyUrl.isNullOrBlank()) append("\n${job.applyUrl}\n")
                                        append("\n— EEMHaber Bursa İlanları")
                                    }
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (job == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("İlan bulunamadı veya silindi.")
            }
            return@Scaffold
        }

        val (sourceLabel, sourceBg, sourceFg) = when (job.sourceType) {
            JobSourceType.LIVE_RSS -> Triple("CANLI RSS", Color(0xFFDCFCE7), Color(0xFF166534))
            JobSourceType.REMOTE_CURATED -> Triple("GITHUB REHBER", Color(0xFFE0E7FF), Color(0xFF3730A3))
            JobSourceType.USER -> Triple("SİZİN İLANINIZ", Color(0xFFDBEAFE), Color(0xFF1E40AF))
            else -> Triple("ÖRNEK REHBER", Color(0xFFFEF3C7), Color(0xFF92400E))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(label = sourceLabel, containerColor = sourceBg, contentColor = sourceFg)
                CategoryBadge(category = job.categoryEnum)
            }

            Text(
                text = job.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            if (job.sourceType == JobSourceType.SAMPLE || job.sourceType == JobSourceType.REMOTE_CURATED) {
                InfoBanner(
                    message = "Bu kayıt Bursa mühendislik ilan rehberinden gelir. Başvur butonu ilgili canlı iş arama portalını açar."
                )
            }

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
                    DetailRow(Icons.Rounded.Business, "Şirket / Kaynak", job.company)
                    DetailRow(Icons.Rounded.LocationOn, "Konum", "Bursa / ${job.locationLabel}")
                    DetailRow(
                        Icons.Rounded.WorkOutline,
                        "Çalışma & Deneyim",
                        "${job.workMode} • ${job.experienceLevel}"
                    )
                    if (!job.salaryRange.isNullOrBlank()) {
                        DetailRow(Icons.Rounded.Payments, "Ücret Aralığı", job.salaryRange)
                    }
                    Text(
                        text = "Yayınlanma: ${formatDateTimeTr(job.postedAt)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pozisyon Detayları", style = MaterialTheme.typography.titleMedium)
                Text(
                    text = job.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (job.skillTags.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Aranan Yetkinlikler", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        job.skillTags.forEach { tag ->
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (!job.contactInfo.isNullOrBlank()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "İletişim / Başvuru Notu",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = job.contactInfo, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (!job.applyUrl.isNullOrBlank()) {
                Button(
                    onClick = { openExternalUrl(context, job.applyUrl) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (job.sourceType == JobSourceType.SAMPLE || job.sourceType == JobSourceType.REMOTE_CURATED) {
                            "Güncel İlanlarda Ara / Başvur"
                        } else {
                            "Başvur / İlanı Aç"
                        }
                    )
                }
            }

            if (job.sourceType == JobSourceType.USER) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onEditClick(job) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Düzenle")
                    }
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sil", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showDeleteDialog && job != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("İlanı Sil") },
            text = { Text("\"${job.title}\" ilanını kalıcı olarak silmek istiyor musunuz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(job.id)
                    }
                ) {
                    Text("Sil", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Vazgeç") }
            }
        )
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
