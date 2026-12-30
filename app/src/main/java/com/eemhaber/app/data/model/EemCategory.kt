package com.eemhaber.app.data.model

enum class EemCategory(
    val displayName: String,
    val shortName: String,
    val colorHex: Long
) {
    ALL("Tümü", "Tümü", 0xFF0F4C81),
    SEMICONDUCTOR("Yarı İletken & Çip", "Yarı İletken", 0xFF4F46E5),
    POWER_ENERGY("Güç & Enerji", "Güç/Enerji", 0xFFD97706),
    EMBEDDED_PCB("Gömülü & PCB", "Gömülü/PCB", 0xFF0D9488),
    AUTOMATION_PLC("Otomasyon & PLC", "Otomasyon", 0xFF2563EB),
    TELECOM_RF("Haberleşme & RF", "Haberleşme/RF", 0xFF7C3AED),
    AUTOMOTIVE_EV("Otomotiv Elektroniği", "Otomotiv/EV", 0xFFDC2626),
    AI_ROBOTICS("Yapay Zeka & Robotik", "YZ & Robotik", 0xFF0891B2);

    companion object {
        val selectableCategories: List<EemCategory> = entries.filter { it != ALL }

        fun fromNameOrDefault(name: String?): EemCategory {
            if (name.isNullOrBlank()) return EMBEDDED_PCB
            return entries.firstOrNull { it.name == name } ?: EMBEDDED_PCB
        }
    }
}

object SemiconductorCompanies {
    val filterOptions: List<String> = listOf(
        "Tümü",
        "NVIDIA",
        "TSMC",
        "AMD",
        "Intel",
        "Arm",
        "ASML",
        "Qualcomm",
        "Infineon",
        "STMicroelectronics",
        "Texas Instruments",
        "NXP",
        "Samsung",
        "Micron",
        "Analog Devices",
        "Broadcom",
        "Microchip"
    )

    fun shortLabel(company: String): String = when (company) {
        "STMicroelectronics" -> "ST"
        "Texas Instruments" -> "TI"
        "Analog Devices" -> "ADI"
        else -> company
    }
}
