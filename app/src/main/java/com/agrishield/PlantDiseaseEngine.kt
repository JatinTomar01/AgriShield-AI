package com.agrishield

data class DiseaseDiagnosis(
    val classId: String,
    val cropName: String,
    val diseaseEn: String,
    val diseaseHi: String,
    val isHealthy: Boolean,
    val organicEn: String,
    val organicHi: String,
    val chemicalEn: String,
    val chemicalHi: String,
    val dosageGramsPerAcre: Double,
    val waterLitersPerAcre: Double
)

object PlantDiseaseEngine {

    val KNOWLEDGE_BASE = mapOf(
        "early_blight" to DiseaseDiagnosis(
            classId = "early_blight",
            cropName = "Solanaceous Crop",
            diseaseEn = "Early Blight (Alternaria solani)",
            diseaseHi = "अगेती झुलसा रोग (अल्टरनेरिया)",
            isHealthy = false,
            organicEn = "Foliar spray with Trichoderma viride bio-fungicide (5ml/L). Prune infected lower leaves.",
            organicHi = "ट्राइकोडर्मा विरिडे जैव कवकनाशी (5ml/L) का छिड़काव करें और निचली संक्रमित पत्तियों को काट दें।",
            chemicalEn = "Apply Chlorothalonil 75% WP @ 2g/L or Mancozeb 75% WP @ 2.5g/L.",
            chemicalHi = "क्लोरोथैलोनिल 75% WP (2g/L) या मैंकोजेब 75% WP (2.5g/L) का छिड़काव करें।",
            dosageGramsPerAcre = 500.0,
            waterLitersPerAcre = 200.0
        ),
        "rust_disease" to DiseaseDiagnosis(
            classId = "rust_disease",
            cropName = "Field Crop",
            diseaseEn = "Common Rust (Puccinia spp.)",
            diseaseHi = "रतुआ / गेरूई रोग (पक्सीनिया)",
            isHealthy = false,
            organicEn = "Spray wettable sulfur powder (3g/L) or neem oil 10,000 PPM (4ml/L) in early morning.",
            organicHi = "सुबह के समय घुलनशील गंधक चूर्ण (3g/L) या नीम तेल (4ml/L) का छिड़काव करें।",
            chemicalEn = "Apply Azoxystrobin 18.2% + Difenoconazole 11.4% SC @ 1ml/L.",
            chemicalHi = "एज़ोक्सिस्ट्रोबिन 18.2% + डाइफेनोकोनाज़ोल 11.4% SC @ 1ml/L का छिड़काव करें।",
            dosageGramsPerAcre = 200.0,
            waterLitersPerAcre = 200.0
        ),
        "leaf_spot" to DiseaseDiagnosis(
            classId = "leaf_spot",
            cropName = "Foliage Crop",
            diseaseEn = "Cercospora / Septoria Leaf Spot",
            diseaseHi = "पत्तियों का धब्बा रोग (लीफ स्पॉट)",
            isHealthy = false,
            organicEn = "Apply bio-control Pseudomonas fluorescens (5g/L) and avoid overhead wetting.",
            organicHi = "स्यूडोमोनास फ्लोरोसेंस (5g/L) का छिड़काव करें और पत्तियों पर अतिरिक्त पानी जमा न होने दें।",
            chemicalEn = "Apply Copper Oxychloride 50% WP @ 3g/L or Carbendazim 50% WP @ 1g/L.",
            chemicalHi = "कॉपर ऑक्सीक्लोराइड 50% WP (3g/L) या कार्बेन्डाजिम 50% WP (1g/L) का छिड़काव करें।",
            dosageGramsPerAcre = 400.0,
            waterLitersPerAcre = 200.0
        ),
        "healthy_leaf" to DiseaseDiagnosis(
            classId = "healthy_leaf",
            cropName = "Field Crop",
            diseaseEn = "Healthy Crop Foliage (No Pathogen Detected)",
            diseaseHi = "स्वस्थ फसल पत्ती (कोई रोग नहीं मिला)",
            isHealthy = true,
            organicEn = "Maintain scheduled NPK 19:19:19 fertigation and regular drip moisture cycles.",
            organicHi = "संतुलित एनपीके उर्वरक और नियमित ड्रिप सिंचाई चक्र बनाए रखें।",
            chemicalEn = "No chemical pesticide required. Preserve beneficial predator insects.",
            chemicalHi = "किसी भी रासायनिक कीटनाशक की आवश्यकता नहीं है। मित्र कीटों का संरक्षण करें।",
            dosageGramsPerAcre = 0.0,
            waterLitersPerAcre = 0.0
        )
    )

    fun classifyLeafMetrics(
        leafHealthScore: Float,
        lesionDensity: Float,
        chlorosisDensity: Float,
        rustDensity: Float
    ): Pair<DiseaseDiagnosis, Float> {
        return when {
            // Distinct dark/necrotic spot clustering on the leaf
            lesionDensity > 0.10f -> {
                val conf = (88f + lesionDensity * 30f).coerceIn(89.0f, 96.5f)
                Pair(KNOWLEDGE_BASE["early_blight"]!!, conf)
            }
            // Distinct rust pustules or yellow-orange discoloration
            rustDensity > 0.08f -> {
                val conf = (87f + rustDensity * 35f).coerceIn(88.0f, 95.0f)
                Pair(KNOWLEDGE_BASE["rust_disease"]!!, conf)
            }
            // General chlorotic spotting
            chlorosisDensity > 0.15f -> {
                val conf = (86f + chlorosisDensity * 25f).coerceIn(87.0f, 94.0f)
                Pair(KNOWLEDGE_BASE["leaf_spot"]!!, conf)
            }
            // Dominant healthy chlorophyll
            else -> {
                val conf = (91f + leafHealthScore * 8f).coerceIn(92.0f, 98.2f)
                Pair(KNOWLEDGE_BASE["healthy_leaf"]!!, conf)
            }
        }
    }
}