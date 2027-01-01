package com.eemhaber.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eemhaber.app.data.model.BursaTaxonomy
import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.model.JobCities
import com.eemhaber.app.data.model.JobListing
import com.eemhaber.app.data.model.RegionalTaxonomy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditJobScreen(
    existingJob: JobListing?,
    onSave: (
        existingId: String?,
        title: String,
        company: String,
        city: String,
        district: String,
        osbZone: String?,
        category: String,
        experienceLevel: String,
        workMode: String,
        salaryRange: String?,
        description: String,
        requirements: String,
        applyUrl: String?,
        contactInfo: String?
    ) -> Unit,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var company by remember { mutableStateOf("") }
    var city by remember { mutableStateOf(JobCities.BURSA) }
    var district by remember { mutableStateOf(BursaTaxonomy.districts.first()) }
    var osbZone by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(EemCategory.EMBEDDED_PCB.name) }
    var experienceLevel by remember { mutableStateOf(BursaTaxonomy.experienceLevels[1]) }
    var workMode by remember { mutableStateOf(BursaTaxonomy.workModes.first()) }
    var salaryRange by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var requirements by remember { mutableStateOf("") }
    var applyUrl by remember { mutableStateOf("") }
    var contactInfo by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(existingJob?.id) {
        if (existingJob != null) {
            title = existingJob.title
            company = existingJob.company
            city = existingJob.city
            district = existingJob.district
            osbZone = existingJob.osbZone.orEmpty()
            category = existingJob.category
            experienceLevel = existingJob.experienceLevel
            workMode = existingJob.workMode
            salaryRange = existingJob.salaryRange.orEmpty()
            description = existingJob.description
            requirements = existingJob.requirements
            applyUrl = existingJob.applyUrl.orEmpty()
            contactInfo = existingJob.contactInfo.orEmpty()
        }
    }

    val cityDistricts = RegionalTaxonomy.districtsForCity(city)
    val cityOsbs = RegionalTaxonomy.osbZonesForCity(city)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (existingJob == null) "İş İlanı Ekle (Bursa / Balıkesir)" else "İlanı Düzenle",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!errorMessage.isNullOrBlank()) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMessage = null },
                label = { Text("Pozisyon Başlığı *") },
                placeholder = { Text("Örn: Gömülü Sistemler Mühendisi") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = company,
                onValueChange = { company = it; errorMessage = null },
                label = { Text("Firma / Kurum Adı *") },
                placeholder = { Text("Örn: Balıkesir OSB Enerji A.Ş.") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            SelectorRow("Şehir", JobCities.selectable, city) { newCity ->
                if (newCity != city) {
                    city = newCity
                    district = RegionalTaxonomy.districtsForCity(newCity).first()
                    osbZone = ""
                }
            }

            SelectorRow("$city İlçe / Bölge", cityDistricts, district) { district = it }
            SelectorRow(
                label = "OSB / Teknopark (Opsiyonel)",
                options = cityOsbs,
                selected = osbZone,
                labelMapper = { it.ifBlank { "Belirtilmedi" } },
                onSelect = { osbZone = it }
            )
            SelectorRow(
                label = "Uzmanlık Alt Dalı",
                options = EemCategory.selectableCategories.map { it.name },
                selected = category,
                labelMapper = { EemCategory.fromNameOrDefault(it).shortName },
                onSelect = { category = it }
            )
            SelectorRow("Deneyim Seviyesi", BursaTaxonomy.experienceLevels, experienceLevel) {
                experienceLevel = it
            }
            SelectorRow("Çalışma Şekli", BursaTaxonomy.workModes, workMode) { workMode = it }

            OutlinedTextField(
                value = salaryRange,
                onValueChange = { salaryRange = it },
                label = { Text("Ücret Aralığı (Opsiyonel)") },
                placeholder = { Text("Örn: 45.000 - 65.000 TL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = requirements,
                onValueChange = { requirements = it },
                label = { Text("Yetkinlikler (Virgülle ayırın)") },
                placeholder = { Text("Örn: STM32, C/C++, SiC, Altium, SCADA") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it; errorMessage = null },
                label = { Text("İş Tanımı ve Detaylar *") },
                placeholder = { Text("Görev tanımı, proje kapsamı ve aranan özellikler...") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = applyUrl,
                onValueChange = { applyUrl = it },
                label = { Text("Başvuru Bağlantısı / E-posta (Opsiyonel)") },
                placeholder = { Text("https://... veya ik@firma.com") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = contactInfo,
                onValueChange = { contactInfo = it },
                label = { Text("İletişim Notu (Opsiyonel)") },
                placeholder = { Text("Telefon veya başvuru notu") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    when {
                        title.trim().isBlank() -> errorMessage = "Lütfen pozisyon başlığını girin."
                        company.trim().isBlank() -> errorMessage = "Lütfen firma adını girin."
                        description.trim().isBlank() -> errorMessage = "Lütfen iş tanımını girin."
                        else -> onSave(
                            existingJob?.id,
                            title,
                            company,
                            city,
                            district,
                            osbZone.takeIf { it.isNotBlank() },
                            category,
                            experienceLevel,
                            workMode,
                            salaryRange.takeIf { it.isNotBlank() },
                            description,
                            requirements,
                            applyUrl.takeIf { it.isNotBlank() },
                            contactInfo.takeIf { it.isNotBlank() }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Text(if (existingJob == null) "  İlanı Kaydet" else "  Değişiklikleri Kaydet")
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SelectorRow(
    label: String,
    options: List<String>,
    selected: String,
    labelMapper: (String) -> String = { it },
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { option ->
                FilterChip(
                    selected = selected == option,
                    onClick = { onSelect(option) },
                    label = { Text(labelMapper(option)) }
                )
            }
        }
    }
}
