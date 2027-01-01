package com.eemhaber.app.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.eemhaber.app.data.model.NewsArticle
import com.eemhaber.app.ui.components.ArticleArtwork
import com.eemhaber.app.ui.components.CategoryBadge
import com.eemhaber.app.ui.components.StatusPill
import com.eemhaber.app.ui.components.formatDateTimeTr
import com.eemhaber.app.ui.components.openExternalUrl
import com.eemhaber.app.ui.components.shareText

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleDetailScreen(
    article: NewsArticle?,
    fontScale: Float,
    autoTranslateEn: Boolean,
    isTranslatingThisArticle: Boolean,
    onRequestTranslate: (NewsArticle) -> Unit,
    onAdjustFontScale: (Float) -> Unit,
    onBookmarkToggle: (NewsArticle) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showWebView by rememberSaveable { mutableStateOf(false) }
    var webProgress by rememberSaveable { mutableIntStateOf(0) }
    var showTranslated by rememberSaveable(article?.id) { mutableStateOf(autoTranslateEn) }

    LaunchedEffect(article?.id, showTranslated) {
        if (article != null &&
            article.language == "EN" &&
            showTranslated &&
            article.translatedContent.isNullOrBlank()
        ) {
            onRequestTranslate(article)
        }
    }

    val shownTitle = article?.displayTitle(showTranslated).orEmpty()
    val shownContent = article?.displayContent(showTranslated).orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (showWebView) "Web Görünümü" else "Haber Detayı",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (showWebView) showWebView = false else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (!showWebView && article != null) {
                        IconButton(onClick = { onAdjustFontScale(-0.1f) }) {
                            Icon(Icons.Rounded.TextDecrease, contentDescription = "Yazıyı küçült")
                        }
                        IconButton(onClick = { onAdjustFontScale(0.1f) }) {
                            Icon(Icons.Rounded.TextIncrease, contentDescription = "Yazıyı büyüt")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (article != null) {
                BottomAppBar(tonalElevation = 3.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onBookmarkToggle(article) }) {
                            Icon(
                                imageVector = if (article.isBookmarked) {
                                    Icons.Rounded.Bookmark
                                } else {
                                    Icons.Rounded.BookmarkBorder
                                },
                                contentDescription = "Kaydet",
                                tint = if (article.isBookmarked) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                        IconButton(
                            onClick = {
                                shareText(
                                    context,
                                    shownTitle,
                                    "$shownTitle\n\n${article.sourceName}\n${article.link}\n\n— EEMHaber"
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "Paylaş")
                        }
                        OutlinedButton(onClick = { showWebView = !showWebView }) {
                            Icon(
                                Icons.Rounded.Web,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (showWebView) "Okuyucu" else "Site İçinde Oku")
                        }
                        IconButton(onClick = { openExternalUrl(context, article.link) }) {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = "Tarayıcıda Aç")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Haber bulunamadı veya kaldırıldı.")
            }
            return@Scaffold
        }

        if (showWebView) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (webProgress in 1..99) {
                    LinearProgressIndicator(
                        progress = { webProgress / 100f },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx ->
                        WebView(ctx).apply {
                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.loadWithOverviewMode = true
                            settings.useWideViewPort = true
                            webViewClient = WebViewClient()
                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    webProgress = newProgress
                                }
                            }
                            loadUrl(article.link)
                        }
                    }
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                ArticleArtwork(
                    imageUrl = article.imageUrl,
                    category = article.categoryEnum,
                    contentDescription = shownTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryBadge(category = article.categoryEnum)
                    if (!article.companyTag.isNullOrBlank()) {
                        StatusPill(
                            label = article.companyTag,
                            containerColor = Color(0xFF4F46E5).copy(alpha = 0.14f),
                            contentColor = Color(0xFF4F46E5)
                        )
                    }
                    StatusPill(
                        label = when {
                            article.language == "EN" && showTranslated && !article.translatedTitle.isNullOrBlank() -> "TR ÇEVİRİ"
                            article.language == "EN" -> "İNGİLİZCE"
                            else -> "TÜRKÇE"
                        },
                        containerColor = if (article.language == "EN" && showTranslated && !article.translatedTitle.isNullOrBlank()) {
                            Color(0xFF0D9488).copy(alpha = 0.14f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = if (article.language == "EN" && showTranslated && !article.translatedTitle.isNullOrBlank()) {
                            Color(0xFF0D9488)
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                if (article.language == "EN") {
                    Spacer(modifier = Modifier.height(12.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = showTranslated,
                            onClick = { showTranslated = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    Icons.Rounded.Translate,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        ) {
                            Text("Türkçe Çeviri")
                        }
                        SegmentedButton(
                            selected = !showTranslated,
                            onClick = { showTranslated = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("Orijinal (EN)")
                        }
                    }
                    if (isTranslatingThisArticle && showTranslated) {
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Makale Türkçeye çevriliyor...",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = shownTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${article.sourceName}  •  ${formatDateTimeTr(article.publishedAt)}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))
                val bodySize = (16f * fontScale).sp
                val lineHeight = (25f * fontScale).sp
                Text(
                    text = shownContent,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = bodySize,
                        lineHeight = lineHeight
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(22.dp))
                Button(
                    onClick = { showWebView = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Web, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Orijinal Makaleyi Uygulama İçinde Aç")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { openExternalUrl(context, article.link) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Harici Tarayıcıda Aç")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
