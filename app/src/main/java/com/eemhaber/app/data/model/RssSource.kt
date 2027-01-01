package com.eemhaber.app.data.model

data class RssSource(
    val id: String,
    val name: String,
    val url: String,
    val language: String,
    val description: String,
    val defaultCategory: EemCategory = EemCategory.EMBEDDED_PCB,
    val requiresKeywordFilter: Boolean = false,
    val group: String = "GLOBAL_EE",
    val defaultCompany: String? = null,
    val defaultCity: String? = null
)

object AppEndpoints {
    const val GITHUB_OWNER = "SemihTanis16"
    const val GITHUB_REPO = "EEMHaber"
    const val GITHUB_REPO_URL = "https://github.com/$GITHUB_OWNER/$GITHUB_REPO"
    const val REMOTE_FEEDS_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/main/remote/feeds.json"
    const val REMOTE_BURSA_JOBS_URL =
        "https://raw.githubusercontent.com/$GITHUB_OWNER/$GITHUB_REPO/main/remote/bursa_jobs.json"
    const val GITHUB_LATEST_RELEASE_API =
        "https://api.github.com/repos/$GITHUB_OWNER/$GITHUB_REPO/releases/latest"
}

object RssSources {
    const val GROUP_TR_EE = "TR_EE"
    const val GROUP_SEMICONDUCTOR = "SEMICONDUCTOR"
    const val GROUP_GLOBAL_EE = "GLOBAL_EE"
    const val GROUP_BURSA_JOBS = "BURSA_JOBS"

    val newsSources: List<RssSource> = listOf(
        // Türkçe EEM (5)
        RssSource(
            id = "elektrikport",
            name = "Elektrikport",
            url = "https://www.elektrikport.com/rss",
            language = "TR",
            description = "Türkiye elektrik, elektronik, otomasyon ve enerji mühendisliği portalı",
            defaultCategory = EemCategory.POWER_ENERGY,
            group = GROUP_TR_EE
        ),
        RssSource(
            id = "enerji_gunlugu",
            name = "Enerji Günlüğü",
            url = "https://www.enerjigunlugu.net/rss",
            language = "TR",
            description = "Elektrik üretimi, şebeke, yenilenebilir enerji ve mevzuat haberleri",
            defaultCategory = EemCategory.POWER_ENERGY,
            group = GROUP_TR_EE
        ),
        RssSource(
            id = "gnews_eem_tr",
            name = "Google Haberler · EEM",
            url = "https://news.google.com/rss/search?q=elektrik+elektronik+m%C3%BChendisli%C4%9Fi&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Türkçe elektrik-elektronik mühendisliği güncel haber derlemesi",
            defaultCategory = EemCategory.EMBEDDED_PCB,
            group = GROUP_TR_EE
        ),
        RssSource(
            id = "gnews_gomulu_plc",
            name = "Google Haberler · Gömülü & PLC",
            url = "https://news.google.com/rss/search?q=g%C3%B6m%C3%BCl%C3%BC+sistemler+OR+PLC+otomasyon+OR+enerji+sistemleri+m%C3%BChendislik&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Gömülü sistemler, PLC otomasyon ve enerji sistemleri Türkçe araması",
            defaultCategory = EemCategory.AUTOMATION_PLC,
            group = GROUP_TR_EE
        ),
        RssSource(
            id = "donanimhaber",
            name = "DonanımHaber",
            url = "https://www.donanimhaber.com/rss/tum/",
            language = "TR",
            description = "Çip, yarı iletken, elektrikli araç ve mühendislik odaklı filtrelenmiş akış",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            requiresKeywordFilter = true,
            group = GROUP_TR_EE
        ),

        // Büyük Yarı İletken Firmaları & Çip Sektörü (9)
        RssSource(
            id = "nvidia_newsroom",
            name = "NVIDIA Newsroom",
            url = "https://nvidianews.nvidia.com/releases.xml",
            language = "EN",
            description = "NVIDIA resmi basın bültenleri: GPU, yapay zeka hızlandırıcılar ve veri merkezi çipleri",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR,
            defaultCompany = "NVIDIA"
        ),
        RssSource(
            id = "amd_newsroom",
            name = "AMD Newsroom",
            url = "https://ir.amd.com/news-events/press-releases/rss",
            language = "EN",
            description = "AMD resmi duyuruları: EPYC, Ryzen, FPGA/Xilinx ve Instinct hızlandırıcılar",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR,
            defaultCompany = "AMD"
        ),
        RssSource(
            id = "intel_newsroom",
            name = "Intel Newsroom",
            url = "https://www.intc.com/news-events/press-releases/rss",
            language = "EN",
            description = "Intel resmi duyuruları: Intel Foundry, 18A/20A üretim süreçleri ve işlemciler",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR,
            defaultCompany = "Intel"
        ),
        RssSource(
            id = "arm_newsroom",
            name = "Arm Newsroom",
            url = "https://newsroom.arm.com/feed",
            language = "EN",
            description = "Arm resmi blog ve duyuruları: Cortex mimarisi, otomotiv ve IoT platformları",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR,
            defaultCompany = "Arm"
        ),
        RssSource(
            id = "semiengineering",
            name = "Semiconductor Engineering",
            url = "https://semiengineering.com/feed/",
            language = "EN",
            description = "Çip tasarımı, litografi, paketleme (CoWoS/Chiplets) ve üretim mühendisliği",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR
        ),
        RssSource(
            id = "semiwiki",
            name = "SemiWiki",
            url = "https://semiwiki.com/feed/",
            language = "EN",
            description = "TSMC, Samsung Foundry, Intel, EDA araçları ve IP ekosistem analizleri",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR
        ),
        RssSource(
            id = "chips_and_cheese",
            name = "Chips and Cheese",
            url = "https://chipsandcheese.com/feed/",
            language = "EN",
            description = "Derinlemesine CPU/GPU mikro mimari ve silikon analizleri",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR
        ),
        RssSource(
            id = "electronics_weekly",
            name = "Electronics Weekly",
            url = "https://www.electronicsweekly.com/feed/",
            language = "EN",
            description = "Avrupa ve dünya yarı iletken, güç elektroniği ve bileşen haberleri",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR
        ),
        RssSource(
            id = "gnews_semi_giants",
            name = "TSMC · ASML · Infineon · ST · TI",
            url = "https://news.google.com/rss/search?q=TSMC+OR+ASML+OR+Qualcomm+OR+Infineon+OR+STMicroelectronics+OR+%22Texas+Instruments%22+OR+NXP+OR+Micron+semiconductor&hl=en-US&gl=US&ceid=US:en",
            language = "EN",
            description = "TSMC, ASML, Qualcomm, Infineon, ST, TI, NXP ve Micron canlı haber derlemesi",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_SEMICONDUCTOR
        ),

        // Uluslararası Mühendislik, Güç & Gömülü (5)
        RssSource(
            id = "ieee_spectrum",
            name = "IEEE Spectrum",
            url = "https://spectrum.ieee.org/feeds/feed.rss",
            language = "EN",
            description = "IEEE'nin uluslararası mühendislik, enerji, yarı iletken ve robotik yayını",
            defaultCategory = EemCategory.AI_ROBOTICS,
            group = GROUP_GLOBAL_EE
        ),
        RssSource(
            id = "ee_times",
            name = "EE Times",
            url = "https://www.eetimes.com/feed/",
            language = "EN",
            description = "Elektronik tasarım, RISC-V, otomotiv elektroniği ve çip endüstrisi",
            defaultCategory = EemCategory.SEMICONDUCTOR,
            group = GROUP_GLOBAL_EE
        ),
        RssSource(
            id = "power_electronics_news",
            name = "Power Electronics News",
            url = "https://www.powerelectronicsnews.com/feed/",
            language = "EN",
            description = "SiC/GaN güç yarı iletkenleri, invertör ve güç yönetimi teknolojileri",
            defaultCategory = EemCategory.POWER_ENERGY,
            group = GROUP_GLOBAL_EE
        ),
        RssSource(
            id = "cnx_software",
            name = "CNX Software",
            url = "https://www.cnx-software.com/feed/",
            language = "EN",
            description = "Gömülü Linux, SoC modülleri, RISC-V/ARM geliştirme kartları ve MCU haberleri",
            defaultCategory = EemCategory.EMBEDDED_PCB,
            group = GROUP_GLOBAL_EE
        ),
        RssSource(
            id = "hackaday",
            name = "Hackaday",
            url = "https://hackaday.com/blog/feed/",
            language = "EN",
            description = "Donanım geliştirme, PCB tasarımı, mikrodenetleyici ve gömülü projeler",
            defaultCategory = EemCategory.EMBEDDED_PCB,
            group = GROUP_GLOBAL_EE
        )
    )

    val bursaJobSources: List<RssSource> = listOf(
        RssSource(
            id = "bursa_jobs_eem",
            name = "Bursa EEM Akışı",
            url = "https://news.google.com/rss/search?q=Bursa+elektrik+elektronik+m%C3%BChendisi+i%C5%9F+ilan%C4%B1&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Bursa elektrik-elektronik mühendisi ilan ve alım duyuruları",
            defaultCategory = EemCategory.POWER_ENERGY,
            group = GROUP_BURSA_JOBS,
            defaultCity = "Bursa"
        ),
        RssSource(
            id = "bursa_jobs_osb",
            name = "Bursa OSB İstihdam",
            url = "https://news.google.com/rss/search?q=Bursa+OSB+sanayi+m%C3%BChendis+istihdam+OR+i%C5%9F+ilan%C4%B1&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Bursa OSB ve sanayi bölgesi mühendis alım haberleri",
            defaultCategory = EemCategory.AUTOMATION_PLC,
            group = GROUP_BURSA_JOBS,
            defaultCity = "Bursa"
        ),
        RssSource(
            id = "balikesir_jobs_eem",
            name = "Balıkesir EEM Akışı",
            url = "https://news.google.com/rss/search?q=Bal%C4%B1kesir+elektrik+elektronik+m%C3%BChendisi+i%C5%9F+ilan%C4%B1&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Balıkesir elektrik-elektronik mühendisi ilan ve alım duyuruları",
            defaultCategory = EemCategory.POWER_ENERGY,
            group = GROUP_BURSA_JOBS,
            defaultCity = "Balıkesir"
        ),
        RssSource(
            id = "balikesir_jobs_osb",
            name = "Balıkesir OSB & Bandırma",
            url = "https://news.google.com/rss/search?q=Bal%C4%B1kesir+OSB+OR+Band%C4%B1rma+m%C3%BChendis+istihdam+OR+i%C5%9F+ilan%C4%B1&hl=tr&gl=TR&ceid=TR:tr",
            language = "TR",
            description = "Balıkesir OSB, Bandırma ve çevresi mühendis alım haberleri",
            defaultCategory = EemCategory.AUTOMATION_PLC,
            group = GROUP_BURSA_JOBS,
            defaultCity = "Balıkesir"
        )
    )
}
