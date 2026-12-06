package com.example.model

enum class ModuleDifficulty(
    val label: String,
    val stageBadge: String,
    val focusDescription: String,
) {
    PEMULA(
        label = "Pemula",
        stageBadge = "TAHAP 1",
        focusDescription = "Dasar multimeter, simbol skema, alur suplai VBUS/VBAT, dan sistem pengisian.",
    ),
    MENENGAH(
        label = "Menengah",
        stageBadge = "TAHAP 2",
        focusDescription = "Diagnosa layar LCD/AMOLED, boost backlight, thermistor NTC, dan PMIC Buck/LDO.",
    ),
    MAHIR(
        label = "Mahir",
        stageBadge = "TAHAP 3",
        focusDescription = "Analisa baseband RF & audio, solder presisi SMD, hot air, dan reballing BGA.",
    ),
}

enum class MasteryCategory(val label: String) {
    DIAGNOSA("Diagnosa"),
    PENGISIAN("Pengisian"),
    DISPLAY("Layar & Lampu"),
    DAYA("Daya & PMIC"),
    AUDIO_RF("Audio & RF"),
    SOLDERING("Solder & IC"),
}

data class PinoutSpec(
    val lineName: String,
    val normalVoltage: String,
    val diodeMode: String,
    val symptomIfFaulty: String,
)

data class LessonStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val toolNeeded: String,
    val proTip: String,
)

data class VideoHotspot(
    val id: String,
    val label: String,
    val xFraction: Float,
    val yFraction: Float,
    val inspectionNote: String,
)

data class InteractiveVideoChapter(
    val id: String,
    val title: String,
    val durationSec: Int,
    val toolHighlight: String,
    val narration: String,
    val schematicFocus: String,
    val hotspots: List<VideoHotspot>,
)

enum class SchematicSymbolType {
    RESISTOR,
    CAPACITOR,
    INDUCTOR,
    DIODE,
    IC_CHIP,
    TRANSISTOR,
    FUSE,
    CONNECTOR,
    CRYSTAL,
    TEST_POINT,
}

data class SchematicComponentSpec(
    val codePrefix: String,
    val exampleCode: String,
    val name: String,
    val symbolType: SchematicSymbolType,
    val pcbAppearance: String,
    val functionAndCheck: String,
)

data class PowerFlowStage(
    val stepNumber: Int,
    val shortTitle: String,
    val fullTitle: String,
    val voltageSource: String,
    val voltageOutput: String,
    val currentDraw: String = "",
    val phoneScreenState: String = "",
    val normalIndicator: String = "",
    val keyComponents: String,
    val workingFlow: String,
    val faultSymptom: String,
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

data class LearningModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: MasteryCategory,
    val difficulty: ModuleDifficulty,
    val estimatedMinutes: Int,
    val offlineSizeKb: Int,
    val summary: String,
    val requiredTools: List<String>,
    val safetyWarning: String,
    val lessonSteps: List<LessonStep>,
    val pinoutSpecs: List<PinoutSpec>,
    val schematicComponents: List<SchematicComponentSpec> = emptyList(),
    val powerFlowStages: List<PowerFlowStage> = emptyList(),
    val videoChapters: List<InteractiveVideoChapter>,
    val quizQuestions: List<QuizQuestion>,
)

enum class RepairTool(val label: String, val unitHint: String) {
    MULTIMETER_DC("Multimeter DC (V)", "Tegangan DC"),
    MULTIMETER_DIODE("Multimeter Buzzer/Dioda", "Short / Kontinuitas"),
    IPA_CLEANER("Cairan IPA & Sikat ESD", "Bersihkan Korosi"),
    HOT_AIR_BLOWER("Hot Air Blower (350°C)", "Angkat / Pasang SMD"),
    MICRO_SOLDER("Solder Mikro (330°C)", "Solder Kaki Komponen"),
    POWER_SUPPLY("DC Power Supply Uji", "Uji Arus Booting"),
}

data class TestPoint(
    val id: String,
    val code: String,
    val name: String,
    val xFraction: Float,
    val yFraction: Float,
    val dcVoltageFaulty: String,
    val diodeFaulty: String,
    val dcVoltageFixed: String,
    val diodeFixed: String,
    val isFaultyTarget: Boolean,
    val diagnosisHint: String,
)

data class RepairScenario(
    val id: String,
    val title: String,
    val deviceName: String,
    val symptom: String,
    val difficulty: ModuleDifficulty,
    val targetPointId: String,
    val requiredInspectTool: RepairTool,
    val requiredCleanOrPrepTool: RepairTool?,
    val requiredRepairTool: RepairTool,
    val successMeterReading: String,
    val xpReward: Int,
    val briefing: String,
    val testPoints: List<TestPoint>,
)

data class BadgeDefinition(
    val id: String,
    val title: String,
    val description: String,
    val categoryLabel: String,
    val targetCount: Int,
)
