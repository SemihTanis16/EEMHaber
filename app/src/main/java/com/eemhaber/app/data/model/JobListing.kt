package com.eemhaber.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_listings")
data class JobListing(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
    val city: String = "Bursa",
    val district: String,
    val osbZone: String? = null,
    val category: String,
    val experienceLevel: String,
    val workMode: String,
    val salaryRange: String? = null,
    val description: String,
    val requirements: String = "",
    val applyUrl: String? = null,
    val contactInfo: String? = null,
    val sourceType: String,
    val sourceName: String,
    val postedAt: Long,
    val isBookmarked: Boolean = false
) {
    val categoryEnum: EemCategory
        get() = EemCategory.fromNameOrDefault(category)

    val locationLabel: String
        get() = if (!osbZone.isNullOrBlank() && osbZone != district) {
            "$city • $district • $osbZone"
        } else {
            "$city • $district"
        }

    val skillTags: List<String>
        get() = requirements
            .split(",", ";", "\n")
            .map { it.trim() }
            .filter { it.isNotBlank() }
}

object JobSourceType {
    const val LIVE_RSS = "LIVE_RSS"
    const val REMOTE_CURATED = "REMOTE_CURATED"
    const val USER = "USER"
    const val SAMPLE = "SAMPLE"
}

object JobCities {
    const val ALL = "Tümü"
    const val BURSA = "Bursa"
    const val BALIKESIR = "Balıkesir"

    val all: List<String> = listOf(ALL, BURSA, BALIKESIR)
    val selectable: List<String> = listOf(BURSA, BALIKESIR)
}

object BursaTaxonomy {
    val districts: List<String> = listOf(
        "Nilüfer",
        "Osmangazi",
        "Yıldırım",
        "İnegöl",
        "Gemlik",
        "Mustafakemalpaşa",
        "NOSAB",
        "DOSAB",
        "BOSB",
        "Demirtaş OSB",
        "Hasanağa OSB",
        "Ulutek Teknopark"
    )

    val filterDistricts: List<String> = listOf("Tümü") + districts

    val osbZones: List<String> = listOf(
        "",
        "NOSAB",
        "DOSAB",
        "BOSB",
        "Demirtaş OSB",
        "Hasanağa OSB",
        "Ulutek Teknopark",
        "İnegöl OSB",
        "Gemlik Serbest Bölge",
        "TOSAB",
        "Bursa Merkez"
    )

    val experienceLevels: List<String> = listOf(
        "Stajyer",
        "Yeni Mezun",
        "Deneyimli (2-5 Yıl)",
        "Kıdemli (5+ Yıl)"
    )

    val filterExperienceLevels: List<String> = listOf("Tümü") + experienceLevels

    val workModes: List<String> = listOf(
        "Tam Zamanlı",
        "Hibrit",
        "Uzaktan",
        "Staj"
    )

    val filterWorkModes: List<String> = listOf("Tümü") + workModes
}

object BalikesirTaxonomy {
    val districts: List<String> = listOf(
        "Altıeylül",
        "Karesi",
        "Bandırma",
        "Edremit",
        "Gönen",
        "Susurluk",
        "Burhaniye",
        "Ayvalık",
        "Balıkesir OSB",
        "Bandırma OSB",
        "Gönen OSB",
        "BAÜN Teknokent"
    )

    val osbZones: List<String> = listOf(
        "",
        "Balıkesir OSB",
        "Bandırma OSB",
        "Gönen OSB",
        "BAÜN Teknokent",
        "Balıkesir Merkez",
        "Edremit Körfez"
    )
}

object RegionalTaxonomy {
    fun filterDistrictsForCity(city: String): List<String> = when (city) {
        JobCities.BURSA -> listOf("Tümü") + BursaTaxonomy.districts
        JobCities.BALIKESIR -> listOf("Tümü") + BalikesirTaxonomy.districts
        else -> listOf("Tümü") + (BursaTaxonomy.districts + BalikesirTaxonomy.districts).distinct()
    }

    fun districtsForCity(city: String): List<String> = when (city) {
        JobCities.BALIKESIR -> BalikesirTaxonomy.districts
        else -> BursaTaxonomy.districts
    }

    fun osbZonesForCity(city: String): List<String> = when (city) {
        JobCities.BALIKESIR -> BalikesirTaxonomy.osbZones
        else -> BursaTaxonomy.osbZones
    }
}

data class JobPortalLink(
    val id: String,
    val name: String,
    val subtitle: String,
    val url: String,
    val colorHex: Long
)

object BursaJobPortals {
    val links: List<JobPortalLink> = listOf(
        JobPortalLink(
            id = "bursa_kariyernet",
            name = "Kariyer.net",
            subtitle = "Bursa EEM",
            url = "https://www.kariyer.net/is-ilanlari/bursa+elektrik+elektronik+muhendisi",
            colorHex = 0xFF7B2CBF
        ),
        JobPortalLink(
            id = "bursa_linkedin",
            name = "LinkedIn",
            subtitle = "Bursa İşleri",
            url = "https://www.linkedin.com/jobs/search/?keywords=Elektrik%20Elektronik%20M%C3%BChendisi&location=Bursa%2C%20T%C3%BCrkiye",
            colorHex = 0xFF0A66C2
        ),
        JobPortalLink(
            id = "iskur",
            name = "İŞKUR",
            subtitle = "Açık İşler",
            url = "https://esube.iskur.gov.tr/Istihdam/AcikIsIlanAra.aspx",
            colorHex = 0xFF1D4ED8
        ),
        JobPortalLink(
            id = "bursa_indeed",
            name = "Indeed",
            subtitle = "Bursa EE",
            url = "https://tr.indeed.com/jobs?q=elektrik+elektronik+m%C3%BChendisi&l=Bursa",
            colorHex = 0xFF2164F3
        ),
        JobPortalLink(
            id = "bursa_youthall",
            name = "Youthall",
            subtitle = "Bursa Staj",
            url = "https://www.youthall.com/tr/jobs/?q=Bursa+m%C3%BChendis",
            colorHex = 0xFF0D9488
        )
    )
}

object RegionalJobPortals {
    val balikesirLinks: List<JobPortalLink> = listOf(
        JobPortalLink(
            id = "balikesir_kariyernet",
            name = "Kariyer.net",
            subtitle = "Balıkesir EEM",
            url = "https://www.kariyer.net/is-ilanlari/balikesir+elektrik+elektronik+muhendisi",
            colorHex = 0xFF7B2CBF
        ),
        JobPortalLink(
            id = "balikesir_linkedin",
            name = "LinkedIn",
            subtitle = "Balıkesir İşleri",
            url = "https://www.linkedin.com/jobs/search/?keywords=Elektrik%20Elektronik%20M%C3%BChendisi&location=Bal%C4%B1kesir%2C%20T%C3%BCrkiye",
            colorHex = 0xFF0A66C2
        ),
        JobPortalLink(
            id = "iskur",
            name = "İŞKUR",
            subtitle = "Açık İşler",
            url = "https://esube.iskur.gov.tr/Istihdam/AcikIsIlanAra.aspx",
            colorHex = 0xFF1D4ED8
        ),
        JobPortalLink(
            id = "balikesir_indeed",
            name = "Indeed",
            subtitle = "Balıkesir EE",
            url = "https://tr.indeed.com/jobs?q=elektrik+elektronik+m%C3%BChendisi&l=Bal%C4%B1kesir",
            colorHex = 0xFF2164F3
        ),
        JobPortalLink(
            id = "balikesir_youthall",
            name = "Youthall",
            subtitle = "Balıkesir Staj",
            url = "https://www.youthall.com/tr/jobs/?q=Bal%C4%B1kesir+m%C3%BChendis",
            colorHex = 0xFF0D9488
        )
    )

    fun linksForCity(city: String): List<JobPortalLink> = when (city) {
        JobCities.BURSA -> BursaJobPortals.links
        JobCities.BALIKESIR -> balikesirLinks
        else -> (BursaJobPortals.links + balikesirLinks).distinctBy { it.id }
    }
}
