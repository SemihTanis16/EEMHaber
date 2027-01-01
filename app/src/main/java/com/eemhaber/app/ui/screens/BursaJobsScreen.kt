package com.eemhaber.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.eemhaber.app.data.model.BursaTaxonomy
import com.eemhaber.app.data.model.JobCities
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.RegionalJobPortals
import com.eemhaber.app.data.model.RegionalTaxonomy
import com.eemhaber.app.ui.components.InfoBanner
import com.eemhaber.app.ui.components.JobCard
import com.eemhaber.app.ui.components.openExternalUrl
import com.eemhaber.app.ui.state.JobSourceFilter
import com.eemhaber.app.ui.state.JobsFilterState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BursaJobsScreen(
    jobs: List<JobListing>,
    filterState: JobsFilterState,
    isRefreshing: Boolean,
    bannerMessage: String?,
    onQueryChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onDistrictChange: (String) -> Unit,
    onExperienceChange: (String) -> Unit,
    onWorkModeChange: (String) -> Unit,
    onSourceFilterChange: (JobSourceFilter) -> Unit,
    onResetFilters: () -> Unit,
    onRefresh: () -> Unit,
    onJobClick: (JobListing) -> Unit,
    onBookmarkToggle: (JobListing) -> Unit,
    onAddJobClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSearch by rememberSaveable { mutableStateOf(false) }
    var showExtraFilters by rememberSaveable { mutableStateOf(false) }

    val districtOptions = RegionalTaxonomy.filterDistrictsForCity(filterState.city)
    val portalLinks = RegionalJobPortals.linksForCity(filterState.city)

    Scaffold(
        modifier = modifier,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddJobClick,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("İlan Ekle") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Bursa & Balıkesir İlanları",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${jobs.size} ilan listeleniyor • OSB & İlçe Filtreli",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(
                            imageVector = if (showSearch) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Ara"
                        )
                    }
                    IconButton(onClick = { showExtraFilters = !showExtraFilters }) {
                        Icon(Icons.Rounded.FilterList, contentDescription = "Filtreler")
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Canlı Akışı Yenile")
                    }
                }
            )

            // City switcher (Tümü | Bursa | Balıkesir)
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                JobCities.all.forEachIndexed { index, city ->
                    SegmentedButton(
                        selected = filterState.city == city,
                        onClick = { onCityChange(city) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = JobCities.all.size
                        )
                    ) {
                        Text(city, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (showSearch) {
                OutlinedTextField(
                    value = filterState.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    placeholder = { Text("Pozisyon, firma, NOSAB, Balıkesir OSB, Bandırma, PLC...") },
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                districtOptions.forEach { district ->
                    FilterChip(
                        selected = filterState.district == district,
                        onClick = { onDistrictChange(district) },
                        label = { Text(district) }
                    )
                }
            }

            if (showExtraFilters) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Deneyim",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BursaTaxonomy.filterExperienceLevels.forEach { exp ->
                            FilterChip(
                                selected = filterState.experience == exp,
                                onClick = { onExperienceChange(exp) },
                                label = { Text(exp) }
                            )
                        }
                    }
                    Text(
                        text = "Çalışma Şekli & Kaynak",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BursaTaxonomy.filterWorkModes.forEach { mode ->
                            FilterChip(
                                selected = filterState.workMode == mode,
                                onClick = { onWorkModeChange(mode) },
                                label = { Text(mode) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        JobSourceFilter.entries.forEach { sf ->
                            FilterChip(
                                selected = filterState.sourceFilter == sf,
                                onClick = { onSourceFilterChange(sf) },
                                label = { Text(sf.label) }
                            )
                        }
                    }
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.fillMaxSize()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "portal_strip") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (filterState.city) {
                                    JobCities.BURSA -> "Hızlı Bursa İlan Aramaları"
                                    JobCities.BALIKESIR -> "Hızlı Balıkesir İlan Aramaları"
                                    else -> "Hızlı Bölgesel İlan Aramaları"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                portalLinks.forEach { portal ->
                                    val accent = Color(portal.colorHex)
                                    Card(
                                        modifier = Modifier.clickable {
                                            openExternalUrl(context, portal.url)
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = accent.copy(alpha = 0.12f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Column {
                                                Text(
                                                    text = portal.name,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = portal.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (!bannerMessage.isNullOrBlank()) {
                        item(key = "jobs_banner") {
                            InfoBanner(message = bannerMessage)
                        }
                    }

                    if (jobs.isEmpty()) {
                        item(key = "empty_jobs") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.SearchOff,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Seçilen filtrelere uygun ilan yok.",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    TextButton(onClick = onResetFilters) {
                                        Text("Filtreleri Temizle")
                                    }
                                }
                            }
                        }
                    } else {
                        items(items = jobs, key = { it.id }) { job ->
                            JobCard(
                                job = job,
                                onClick = { onJobClick(job) },
                                onBookmarkToggle = { onBookmarkToggle(job) }
                            )
                        }
                    }
                }
            }
        }
    }
}
