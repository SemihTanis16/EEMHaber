package com.eemhaber.app.data.remote

import com.eemhaber.app.data.model.EemCategory
import java.util.Locale

object CategoryClassifier {
    private val turkishLocale = Locale("tr", "TR")

    private val categoryKeywords: Map<EemCategory, List<String>> = mapOf(
        EemCategory.SEMICONDUCTOR to listOf(
            "tsmc", "asml", "nvidia", "intel", "amd", "qualcomm", "arm ", "infineon",
            "stmicroelectronics", "texas instruments", "nxp", "analog devices", "micron",
            "broadcom", "microchip", "samsung foundry", "sk hynix", "globalfoundries",
            "wafer", "foundry", "lithography", "litografi", "euv", "2nm", "3nm", "1.4nm",
            "18a", "gaafet", "finfet", "cowos", "chiplet", "hbm", "hbm3e", "hbm4", "dram",
            "nand", "silicon", "silikon", "yarı iletken", "semiconductor", "çip", "chip",
            "yonga", "soc", "epyc", "ryzen", "blackwell", "rubin", "snapdragon",
            "sic ", "gan ", "silisyum karbür", "galyum nitrür", "eda", "synopsys", "cadence",
            "transistör", "transistor", "fab ", "fabs", "packaging"
        ),
        EemCategory.POWER_ENERGY to listOf(
            "güç", "enerji", "şebeke", "trafo", "transformatör", "yüksek gerilim", "orta gerilim",
            "og/ag", "ag/og", "güneş", "ges", "rüzgar", "res", "hidroelektrik", "batarya",
            "enerji depolama", "inverter", "invertör", "redresör", "akıllı şebeke", "smart grid",
            "power", "grid", "transformer", "voltage", "battery", "solar", "wind", "renewable",
            "hvdc", "mikroşebeke", "microgrid", "şarj istasyonu", "iso 50001", "epdk",
            "teiaş", "edaş", "nükleer", "nuclear", "elektrik üretimi", "enerji yönetimi"
        ),
        EemCategory.EMBEDDED_PCB to listOf(
            "gömülü", "embedded", "pcb", "baskı devre", "mikrodenetleyici", "microcontroller",
            "stm32", "esp32", "arduino", "cortex", "fpga", "verilog", "vhdl", "asic",
            "risc-v", "altium", "kicad", "sensör", "sensor", "adc", "dac", "uart", "spi", "i2c",
            "firmware", "rtos", "freertos", "mosfet", "pcb design", "donanım", "hardware",
            "devre", "circuit", "soldering", "lehim", "oscilloscope", "osiloskop"
        ),
        EemCategory.AUTOMATION_PLC to listOf(
            "otomasyon", "automation", "plc", "scada", "hmi", "siemens", "tia portal", "s7-1200",
            "s7-1500", "abb", "schneider", "omron", "mitsubishi", "modbus", "profinet", "profibus",
            "ethercat", "pano", "endüstri 4.0", "industry 4.0", "fabrika", "sürücü", "vfd",
            "servo", "pid", "kontrol sistemi", "control system", "mechatronics", "mekatronik",
            "cnc", "bakım mühendisi", "üretim hattı", "industrial"
        ),
        EemCategory.TELECOM_RF to listOf(
            "haberleşme", "telekom", "5g", "6g", "rf ", "radyo frekans", "anten", "antenna",
            "mikrodalga", "microwave", "lora", "lorawan", "zigbee", "ble", "bluetooth", "wi-fi",
            "wifi", "fiber", "optik", "uydu", "satellite", "gnss", "gps", "radar", "emi", "emc",
            "emv", "wireless", "kablosuz", "spektrum", "spectrum", "modem", "rfid", "iot",
            "telecommunication", "telecom", "signal processing", "sinyal işleme"
        ),
        EemCategory.AUTOMOTIVE_EV to listOf(
            "otomotiv", "automotive", "elektrikli araç", "electric vehicle", "ev ", "evs",
            "togg", "bms", "batarya yönetim", "adas", "otonom sürüş", "autonomous", "can bus",
            "can-fd", "lin bus", "autosar", "iso 26262", "lidar", "güç aktarma", "powertrain",
            "charging", "şarj", "hibrit araç", "hybrid vehicle", "tesla", "bosch", "tofaş",
            "renault", "ford otosan", "karsan", "oyak", "araç elektroniği"
        ),
        EemCategory.AI_ROBOTICS to listOf(
            "yapay zeka", "yapay zekâ", "artificial intelligence", "robot", "robotik", "robotics",
            "görüntü işleme", "computer vision", "derin öğrenme", "deep learning", "machine learning",
            "makine öğrenmesi", "edge ai", "npu", "llm", "sinir ağı", "neural",
            "insansı robot", "humanoid", "drone", "iha", "siha", "uav", "otonom", "manipülatör",
            "cobot", "kuka", "fanuc"
        )
    )

    private val companyPatterns: List<Pair<String, List<Regex>>> = listOf(
        "NVIDIA" to listOf(Regex("\\bnvidia\\b", RegexOption.IGNORE_CASE), Regex("\\bgeforce\\b", RegexOption.IGNORE_CASE), Regex("\\bblackwell\\b", RegexOption.IGNORE_CASE)),
        "TSMC" to listOf(Regex("\\btsmc\\b", RegexOption.IGNORE_CASE)),
        "AMD" to listOf(Regex("\\bamd\\b", RegexOption.IGNORE_CASE), Regex("\\bepyc\\b", RegexOption.IGNORE_CASE), Regex("\\bryzen\\b", RegexOption.IGNORE_CASE)),
        "Intel" to listOf(Regex("\\bintel\\b", RegexOption.IGNORE_CASE), Regex("\\bxeon\\b", RegexOption.IGNORE_CASE)),
        "Arm" to listOf(Regex("\\barm\\b", RegexOption.IGNORE_CASE), Regex("\\bcortex\\b", RegexOption.IGNORE_CASE)),
        "ASML" to listOf(Regex("\\basml\\b", RegexOption.IGNORE_CASE)),
        "Qualcomm" to listOf(Regex("\\bqualcomm\\b", RegexOption.IGNORE_CASE), Regex("\\bsnapdragon\\b", RegexOption.IGNORE_CASE)),
        "Infineon" to listOf(Regex("\\binfineon\\b", RegexOption.IGNORE_CASE)),
        "STMicroelectronics" to listOf(Regex("\\bstmicroelectronics\\b", RegexOption.IGNORE_CASE), Regex("\\bstmicro\\b", RegexOption.IGNORE_CASE), Regex("\\bstm32[a-z0-9]*\\b", RegexOption.IGNORE_CASE)),
        "Texas Instruments" to listOf(Regex("\\btexas instruments\\b", RegexOption.IGNORE_CASE)),
        "NXP" to listOf(Regex("\\bnxp\\b", RegexOption.IGNORE_CASE)),
        "Samsung" to listOf(Regex("\\bsamsung\\b", RegexOption.IGNORE_CASE)),
        "Micron" to listOf(Regex("\\bmicron\\b", RegexOption.IGNORE_CASE)),
        "Analog Devices" to listOf(Regex("\\banalog devices\\b", RegexOption.IGNORE_CASE)),
        "Broadcom" to listOf(Regex("\\bbroadcom\\b", RegexOption.IGNORE_CASE)),
        "Microchip" to listOf(Regex("\\bmicrochip\\b", RegexOption.IGNORE_CASE))
    )

    private val eeRelevanceTerms: List<String> = listOf(
        "elektrik", "elektronik", "mühendis", "çip", "işlemci", "yarı iletken", "transistör",
        "batarya", "pil", "şarj", "otomotiv", "togg", "tesla", "elektrikli araç", "hibrit",
        "enerji", "güneş", "rüzgar", "şebeke", "trafo", "nükleer", "füzyon", "gömülü", "pcb",
        "devre", "sensör", "robot", "drone", "yapay zeka", "yapay zekâ", "gpu", "npu", "fpga",
        "risc-v", "arm", "intel", "amd", "nvidia", "qualcomm", "tsmc", "asml", "infineon",
        "stmicro", "micron", "broadcom", "nxp", "5g", "6g", "uydu", "anten", "radar", "lidar",
        "otomasyon", "plc", "scada", "mikrodenetleyici", "chip", "semiconductor", "battery",
        "power", "circuit", "embedded", "robotics", "ai", "wafer", "euv", "hbm"
    )

    fun toTrLower(value: String): String = value.lowercase(turkishLocale)

    private fun normalizeDual(value: String): Pair<String, String> =
        value.lowercase(turkishLocale) to value.lowercase(Locale.ROOT)

    fun classify(
        title: String,
        summary: String,
        tags: List<String> = emptyList(),
        fallback: EemCategory = EemCategory.EMBEDDED_PCB
    ): EemCategory {
        val (titleTr, titleRoot) = normalizeDual(title)
        val (bodyTr, bodyRoot) = normalizeDual("$summary ${tags.joinToString(" ")}")

        var bestCategory = fallback
        var bestScore = 0

        for ((category, keywords) in categoryKeywords) {
            var score = 0
            for (rawKw in keywords) {
                val (kwTr, kwRoot) = normalizeDual(rawKw)
                if (titleTr.contains(kwTr) || titleRoot.contains(kwRoot)) score += 3
                if (bodyTr.contains(kwTr) || bodyRoot.contains(kwRoot)) score += 1
            }
            if (score > bestScore) {
                bestScore = score
                bestCategory = category
            }
        }
        return bestCategory
    }

    fun detectSemiconductorCompany(
        title: String,
        summary: String,
        tags: List<String> = emptyList(),
        defaultCompany: String? = null
    ): String? {
        if (!defaultCompany.isNullOrBlank()) return defaultCompany
        val titleText = title
        val combined = "$title $summary ${tags.joinToString(" ")}"
        // Check title first for higher precision
        for ((canonical, regexes) in companyPatterns) {
            if (regexes.any { it.containsMatchIn(titleText) }) return canonical
        }
        for ((canonical, regexes) in companyPatterns) {
            if (regexes.any { it.containsMatchIn(combined) }) return canonical
        }
        return null
    }

    fun isEeRelevant(title: String, summary: String): Boolean {
        val (combinedTr, combinedRoot) = normalizeDual("$title $summary")
        return eeRelevanceTerms.any { term ->
            val (termTr, termRoot) = normalizeDual(term)
            combinedTr.contains(termTr) || combinedRoot.contains(termRoot)
        }
    }

    fun detectCityAndDistrict(text: String, defaultCity: String = "Bursa"): Triple<String, String, String?> {
        val lower = toTrLower(text)
        return when {
            // Balıkesir zones & districts
            lower.contains("balıkesir osb") || lower.contains("balikesir osb") || lower.contains("balosb") ->
                Triple("Balıkesir", "Altıeylül", "Balıkesir OSB")
            lower.contains("bandırma osb") || lower.contains("bandirma osb") ->
                Triple("Balıkesir", "Bandırma", "Bandırma OSB")
            lower.contains("gönen osb") || lower.contains("gonen osb") ->
                Triple("Balıkesir", "Gönen", "Gönen OSB")
            lower.contains("baün") || lower.contains("baun") ||
                (lower.contains("balıkesir") && lower.contains("teknokent")) ->
                Triple("Balıkesir", "Altıeylül", "BAÜN Teknokent")
            lower.contains("altıeylül") || lower.contains("altieylul") ->
                Triple("Balıkesir", "Altıeylül", null)
            lower.contains("karesi") -> Triple("Balıkesir", "Karesi", null)
            lower.contains("bandırma") || lower.contains("bandirma") ->
                Triple("Balıkesir", "Bandırma", "Bandırma OSB")
            lower.contains("edremit") -> Triple("Balıkesir", "Edremit", "Edremit Körfez")
            lower.contains("gönen") || lower.contains("gonen") -> Triple("Balıkesir", "Gönen", "Gönen OSB")
            lower.contains("susurluk") -> Triple("Balıkesir", "Susurluk", null)
            lower.contains("burhaniye") -> Triple("Balıkesir", "Burhaniye", null)
            lower.contains("ayvalık") || lower.contains("ayvalik") -> Triple("Balıkesir", "Ayvalık", null)

            // Bursa zones & districts
            lower.contains("nosab") -> Triple("Bursa", "Nilüfer", "NOSAB")
            lower.contains("hasanağa") || lower.contains("hasanaga") || lower.contains("hosab") ->
                Triple("Bursa", "Nilüfer", "Hasanağa OSB")
            lower.contains("ulutek") -> Triple("Bursa", "Nilüfer", "Ulutek Teknopark")
            lower.contains("dosab") || lower.contains("demirtaş") || lower.contains("demirtas") ->
                Triple("Bursa", "Osmangazi", "DOSAB")
            lower.contains("bosb") || lower.contains("bursa organize") ->
                Triple("Bursa", "Osmangazi", "BOSB")
            lower.contains("tosab") -> Triple("Bursa", "Nilüfer", "TOSAB")
            lower.contains("nilüfer") || lower.contains("nilufer") -> Triple("Bursa", "Nilüfer", null)
            lower.contains("osmangazi") -> Triple("Bursa", "Osmangazi", null)
            lower.contains("yıldırım") || lower.contains("yildirim") -> Triple("Bursa", "Yıldırım", null)
            lower.contains("inegöl") || lower.contains("inegol") -> Triple("Bursa", "İnegöl", "İnegöl OSB")
            lower.contains("gemlik") -> Triple("Bursa", "Gemlik", "Gemlik Serbest Bölge")
            lower.contains("mustafakemalpaşa") || lower.contains("mustafakemalpasa") ->
                Triple("Bursa", "Mustafakemalpaşa", null)
            lower.contains("mudanya") -> Triple("Bursa", "Nilüfer", "Bursa Merkez")
            lower.contains("karacabey") -> Triple("Bursa", "BOSB", null)

            // City-level fallback mentions
            lower.contains("balıkesir") || lower.contains("balikesir") ->
                Triple("Balıkesir", "Altıeylül", "Balıkesir Merkez")
            defaultCity.equals("Balıkesir", ignoreCase = true) ->
                Triple("Balıkesir", "Altıeylül", "Balıkesir Merkez")
            else -> Triple("Bursa", "Nilüfer", "Bursa Merkez")
        }
    }

    fun detectBursaDistrict(text: String): Pair<String, String?> {
        val (_, district, osbZone) = detectCityAndDistrict(text, defaultCity = "Bursa")
        return district to osbZone
    }

    fun detectExperienceLevel(text: String): String {
        val lower = toTrLower(text)
        return when {
            lower.contains("staj") || lower.contains("intern") -> "Stajyer"
            lower.contains("yeni mezun") || lower.contains("jr") || lower.contains("junior") ->
                "Yeni Mezun"
            lower.contains("kıdemli") || lower.contains("senior") || lower.contains("müdür") ||
                lower.contains("lider") || lower.contains("lead") -> "Kıdemli (5+ Yıl)"
            else -> "Deneyimli (2-5 Yıl)"
        }
    }

    fun detectWorkMode(text: String): String {
        val lower = toTrLower(text)
        return when {
            lower.contains("staj") -> "Staj"
            lower.contains("uzaktan") || lower.contains("remote") -> "Uzaktan"
            lower.contains("hibrit") || lower.contains("hybrid") -> "Hibrit"
            else -> "Tam Zamanlı"
        }
    }
}
