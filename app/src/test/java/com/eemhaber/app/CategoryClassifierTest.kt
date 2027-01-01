package com.eemhaber.app

import com.eemhaber.app.data.model.EemCategory
import com.eemhaber.app.data.remote.CategoryClassifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryClassifierTest {
    @Test
    fun classifiesAllSevenCategoriesIncludingSemiconductor() {
        assertEquals(
            EemCategory.SEMICONDUCTOR,
            CategoryClassifier.classify("TSMC 2nm GAAFET and ASML High-NA EUV Lithography", "Wafer foundry ramp")
        )
        assertEquals(
            EemCategory.POWER_ENERGY,
            CategoryClassifier.classify("Yeni Trafo ve Akıllı Şebeke Projesi", "Güneş enerjisi (GES) ile OG/AG dağıtım")
        )
        assertEquals(
            EemCategory.EMBEDDED_PCB,
            CategoryClassifier.classify("STM32 ve KiCad ile Çok Katmanlı PCB Tasarımı", "FreeRTOS gömülü yazılım")
        )
        assertEquals(
            EemCategory.AUTOMATION_PLC,
            CategoryClassifier.classify("Siemens S7-1500 PLC ve SCADA Entegrasyonu", "PROFINET ve TIA Portal")
        )
        assertEquals(
            EemCategory.TELECOM_RF,
            CategoryClassifier.classify("5G Anten Dizisi ve LoRaWAN Haberleşme Testi", "Mikrodalga RF ve EMC")
        )
        assertEquals(
            EemCategory.AUTOMOTIVE_EV,
            CategoryClassifier.classify("Elektrikli Araç BMS ve AUTOSAR Mimarisi", "CAN-FD ve ISO 26262")
        )
        assertEquals(
            EemCategory.AI_ROBOTICS,
            CategoryClassifier.classify("Edge AI ve Görüntü İşleme Destekli Robotik Hücre", "Yapay zeka cobot")
        )
    }

    @Test
    fun detectsMajorSemiconductorCompanies() {
        assertEquals("NVIDIA", CategoryClassifier.detectSemiconductorCompany("NVIDIA Blackwell Ultra GPU Launch", ""))
        assertEquals("TSMC", CategoryClassifier.detectSemiconductorCompany("TSMC Arizona 3nm Fab", ""))
        assertEquals("ASML", CategoryClassifier.detectSemiconductorCompany("ASML ships High-NA EUV scanner", ""))
        assertEquals("AMD", CategoryClassifier.detectSemiconductorCompany("AMD EPYC Venice CPU", ""))
        assertEquals("Intel", CategoryClassifier.detectSemiconductorCompany("Intel 18A Foundry Update", ""))
        assertEquals("Infineon", CategoryClassifier.detectSemiconductorCompany("Infineon expands SiC power fab", ""))
        assertEquals("STMicroelectronics", CategoryClassifier.detectSemiconductorCompany("STM32N6 with neural accelerator", ""))
        assertEquals("Texas Instruments", CategoryClassifier.detectSemiconductorCompany("Texas Instruments new GaN driver", ""))
        assertEquals("Qualcomm", CategoryClassifier.detectSemiconductorCompany("Qualcomm Snapdragon automotive SoC", ""))
        assertEquals("NXP", CategoryClassifier.detectSemiconductorCompany("NXP introduces S32 radar MCU", ""))
        assertEquals("Arm", CategoryClassifier.detectSemiconductorCompany("Arm Cortex-A next-gen architecture", ""))
        assertEquals("Micron", CategoryClassifier.detectSemiconductorCompany("Micron starts HBM4 sampling", ""))
    }

    @Test
    fun filtersGeneralNewsWithDualLocaleAcronyms() {
        assertTrue(CategoryClassifier.isEeRelevant("NVIDIA AI Chip Architecture", "Semiconductor wafer"))
        assertTrue(CategoryClassifier.isEeRelevant("Togg batarya şarj hızını artırdı", "Elektrikli araç"))
        assertFalse(CategoryClassifier.isEeRelevant("En iyi romantik komedi filmleri", "Sinema listesi"))
    }

    @Test
    fun detectsBursaDistrictsAndOsbZones() {
        assertEquals("Nilüfer" to "NOSAB", CategoryClassifier.detectBursaDistrict("Bursa NOSAB Otomasyon"))
        assertEquals("Osmangazi" to "DOSAB", CategoryClassifier.detectBursaDistrict("DOSAB elektrik bakım"))
        assertEquals("Osmangazi" to "BOSB", CategoryClassifier.detectBursaDistrict("Bursa Organize Sanayi PLC"))
        assertEquals("Nilüfer" to "Ulutek Teknopark", CategoryClassifier.detectBursaDistrict("Ulutek gömülü"))
        assertEquals("İnegöl" to "İnegöl OSB", CategoryClassifier.detectBursaDistrict("İNEGÖL otomasyon"))
        assertEquals("Gemlik" to "Gemlik Serbest Bölge", CategoryClassifier.detectBursaDistrict("Gemlik batarya"))
    }

    @Test
    fun detectsBalikesirDistrictsAndOsbZones() {
        assertEquals(Triple("Balıkesir", "Altıeylül", "Balıkesir OSB"), CategoryClassifier.detectCityAndDistrict("Balıkesir OSB trafo test"))
        assertEquals(Triple("Balıkesir", "Altıeylül", "Balıkesir OSB"), CategoryClassifier.detectCityAndDistrict("BALOSB elektrik bakım"))
        assertEquals(Triple("Balıkesir", "Bandırma", "Bandırma OSB"), CategoryClassifier.detectCityAndDistrict("Bandırma RES SCADA"))
        assertEquals(Triple("Balıkesir", "Altıeylül", "BAÜN Teknokent"), CategoryClassifier.detectCityAndDistrict("BAÜN Teknokent gömülü IoT"))
        assertEquals(Triple("Balıkesir", "Karesi", null), CategoryClassifier.detectCityAndDistrict("Karesi fabrika PLC"))
        assertEquals(Triple("Balıkesir", "Edremit", "Edremit Körfez"), CategoryClassifier.detectCityAndDistrict("Edremit GES projesi"))
        assertEquals(Triple("Balıkesir", "Gönen", "Gönen OSB"), CategoryClassifier.detectCityAndDistrict("Gönen otomasyon staj"))
        assertEquals(Triple("Balıkesir", "Susurluk", null), CategoryClassifier.detectCityAndDistrict("Susurluk elektrik mühendisi"))
    }
}
