package com.eemhaber.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CellTower
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.ElectricCar
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.SettingsInputComponent
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eemhaber.app.data.model.EemCategory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun EemCategory.icon(): ImageVector = when (this) {
    EemCategory.ALL -> Icons.Rounded.SettingsInputComponent
    EemCategory.SEMICONDUCTOR -> Icons.Rounded.DeveloperBoard
    EemCategory.POWER_ENERGY -> Icons.Rounded.Bolt
    EemCategory.EMBEDDED_PCB -> Icons.Rounded.Memory
    EemCategory.AUTOMATION_PLC -> Icons.Rounded.PrecisionManufacturing
    EemCategory.TELECOM_RF -> Icons.Rounded.CellTower
    EemCategory.AUTOMOTIVE_EV -> Icons.Rounded.ElectricCar
    EemCategory.AI_ROBOTICS -> Icons.Rounded.AutoAwesome
}

@Composable
fun CategoryBadge(
    category: EemCategory,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val accent = Color(category.colorHex)
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 6.dp else 8.dp,
                vertical = if (compact) 2.dp else 4.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = category.icon(),
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(if (compact) 11.dp else 13.dp)
            )
            Text(
                text = if (compact) category.shortName else category.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun InfoBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(containerColor, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            fontWeight = FontWeight.Bold
        )
    }
}

fun formatRelativeTimeTr(timestamp: Long): String {
    if (timestamp <= 0L) return "Henüz yok"
    val diffMs = System.currentTimeMillis() - timestamp
    val minutes = diffMs / 60_000L
    val hours = diffMs / 3_600_000L
    val days = diffMs / 86_400_000L
    return when {
        minutes < 2 -> "Az önce"
        minutes < 60 -> "$minutes dk önce"
        hours < 24 -> "$hours sa önce"
        days == 1L -> "Dün"
        days < 7L -> "$days gün önce"
        else -> {
            val fmt = SimpleDateFormat("d MMM yyyy", Locale("tr", "TR"))
            fmt.format(Date(timestamp))
        }
    }
}

fun formatDateTimeTr(timestamp: Long): String {
    if (timestamp <= 0L) return "Henüz senkronize edilmedi"
    val fmt = SimpleDateFormat("d MMM yyyy, HH:mm", Locale("tr", "TR"))
    return fmt.format(Date(timestamp))
}

fun shareText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    try {
        context.startActivity(Intent.createChooser(intent, "Paylaş"))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Paylaşım uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
    }
}

fun openExternalUrl(context: Context, rawUrl: String) {
    val url = rawUrl.trim()
    if (url.isBlank()) return
    val uri = Uri.parse(url)
    try {
        if (url.startsWith("http://", true) || url.startsWith("https://", true)) {
            val customTabs = CustomTabsIntent.Builder()
                .setShowTitle(true)
                .build()
            customTabs.launchUrl(context, uri)
        } else {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: Exception) {
            Toast.makeText(context, "Bağlantı açılamadı: $url", Toast.LENGTH_SHORT).show()
        }
    }
}
