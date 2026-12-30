package com.eemhaber.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_listings")
data class JobListing(
    @PrimaryKey val id: String,
    val title: String,
    val company: String,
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
            "$district • $osbZone"
        } else {
            district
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
            id = "kariyernet",
            name = "Kariyer.net",
            subtitle = "Bursa EEM",
            url = "https://www.kariyer.net/is-ilanlari/bursa+elektrik+elektronik+muhendisi",
            colorHex = 0xFF7B2CBF
        ),
        JobPortalLink(
            id = "linkedin",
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
            id = "indeed",
            name = "Indeed",
            subtitle = "Bursa EE",
            url = "https://tr.indeed.com/jobs?q=elektrik+elektronik+m%C3%BChendisi&l=Bursa",
            colorHex = 0xFF2164F3
        ),
        JobPortalLink(
            id = "youthall",
            name = "Youthall",
            subtitle = "Staj & Mezun",
            url = "https://www.youthall.com/tr/jobs/?q=Bursa+m%C3%BChendis",
            colorHex = 0xFF0D9488
        )
    )
}
