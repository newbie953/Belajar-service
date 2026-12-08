package com.example.model

enum class ModuleDifficulty(
    val label: String,
    val stageBadge: String,
    val focusDescription: String,
) {
    PEMULA(
        label = "Pemula",
        stageBadge = "TAHAP 1",
        focusDescription = "Alat dasar servis HP, kamus komponen & simbol skema, dasar multimeter, dan sistem pengisian.",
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

data class ElectricalQuantitySpec(
    val id: String,
    val name: String,
    val symbol: String,
    val unit: String,
    val summary: String,
    val analogy: String,
    val phoneExamples: String,
    val howToMeasure: String,
    val faultClue: String,
)

data class ComponentFunctionSpec(
    val id: String,
    val name: String,
    val codePrefix: String,
    val symbolType: SchematicSymbolType,
    val unitOfValue: String,
    val mainFunction: String,
    val variantsInPhone: String,
    val howToTest: String,
    val commonPhoneFault: String,
)

enum class MeasurementCategory(val label: String) {
    PASIF("Komponen Pasif"),
    SEMIKONDUKTOR("Semikonduktor"),
    MODUL_JALUR("Modul & Jalur PCB"),
}

data class MeasurementPrepStep(
    val stepNumber: Int,
    val title: String,
    val detail: String,
)

data class ComponentMeasurementSpec(
    val id: String,
    val componentName: String,
    val codePrefix: String,
    val category: MeasurementCategory,
    val symbolType: SchematicSymbolType,
    val meterMode: String,
    val probePlacement: String,
    val normalResistance: String,
    val faultyReading: String,
    val normalMeterDisplay: String,
    val faultyMeterDisplay: String,
    val measurementSteps: String,
)

enum class ToolCategory(val label: String) {
    BONGKAR_ESD("Bongkar & ESD"),
    UKUR_DAYA("Alat Ukur & Daya"),
    SOLDER_PANAS("Solder & Panas"),
    BAHAN_PENDUKUNG("Bahan & Pendukung"),
}

data class BasicRepairToolSpec(
    val id: String,
    val name: String,
    val category: ToolCategory,
    val specBadge: String,
    val priorityLabel: String,
    val mainFunction: String,
    val safeUsageTip: String,
    val commonMistake: String,
)

enum class WorkingVoltageCategory(val label: String) {
    DAYA_BOOT("Daya & Booting"),
    LAYAR_TOUCH("Layar & Touch"),
    SINYAL_AUDIO_CAM("Sinyal, Audio & Kamera"),
}

data class WorkingVoltagePillar(
    val code: String,
    val title: String,
    val summary: String,
    val phoneExample: String,
)

data class BlockWorkingVoltageSpec(
    val id: String,
    val blockName: String,
    val category: WorkingVoltageCategory,
    val requiredRails: String,
    val enableAndClock: String,
    val expectedOutput: String,
    val howToCheck: String,
    val missingSymptom: String,
)

enum class BlockDiagramDomain(val label: String) {
    POWER_INPUT("Sumber Daya & Charger"),
    POWER_MANAGEMENT("Distribusi & PMIC"),
    CORE_COMPUTING("CPU, RAM & Storage"),
    PERIPHERALS_RF("Layar, Kamera, Audio & RF"),
}

data class BlockDiagramNodeSpec(
    val id: String,
    val shortTitle: String,
    val subtitle: String,
    val domain: BlockDiagramDomain,
    val voltageIn: String,
    val voltageOrSignalOut: String,
    val workingVoltageReq: String,
    val testPointsGuide: String,
    val connectedBlocks: String,
    val normalRole: String,
    val faultClue: String,
)

data class BlockDiagramFlowStep(
    val stepNumber: Int,
    val title: String,
    val pathSummary: String,
    val highlightedNodeIds: Set<String>,
    val explanation: String,
)

enum class SchematicPartKind(val label: String) {
    PORT_CONNECTOR("Port / Soket"),
    DIODE_TVS_ESD("Dioda TVS / ESD"),
    DIODE_SCHOTTKY("Dioda Penyearah"),
    CAPACITOR("Kapasitor (C)"),
    RESISTOR_SENSE("Resistor / R-Sense"),
    COIL_INDUCTOR("Koil / Lilitan (L)"),
    IC_CHIP("IC / Regulator"),
    FUSE_EMI("Fuse / Filter EMI"),
    CRYSTAL_XTAL("Kristal (XTAL)"),
}

enum class CircuitTopology(val shortBadge: String, val label: String) {
    IN_LINE("SERI", "Seri di Jalur Utama (In-Line)"),
    SHUNT_TO_GND("PARALEL GND", "Paralel ke Ground (Shunt)"),
    IC_AUXILIARY("PENDUKUNG IC", "Pin Pendukung / Switching IC"),
}

data class DetailedBlockComponentNode(
    val id: String,
    val designator: String,
    val name: String,
    val partKind: SchematicPartKind,
    val topology: CircuitTopology,
    val railLabel: String,
    val workingVoltage: String,
    val measurementCheck: String,
    val roleInPath: String,
    val faultImpact: String,
)

data class DetailedBlockSchematicSpec(
    val blockId: String,
    val shortTabLabel: String,
    val title: String,
    val routeSummary: String,
    val overviewNote: String,
    val components: List<DetailedBlockComponentNode>,
)

enum class IcPinSide {
    LEFT,
    RIGHT,
}

enum class IcPinRole(val label: String) {
    POWER_IN("Daya Masuk"),
    CONTROL_CLK("Kontrol / Clock / I2C"),
    SIGNAL_OUT("Keluaran / Switching"),
    GROUND("Ground (GND)"),
}

data class IcPinSpec(
    val pinCode: String,
    val side: IcPinSide,
    val role: IcPinRole,
    val connectedTo: String,
    val normalReading: String,
    val functionNote: String,
)

data class DetailedIcPinoutSpec(
    val blockId: String,
    val chipDesignator: String,
    val chipTitle: String,
    val summaryNote: String,
    val pins: List<IcPinSpec>,
)

data class SchematicReadingRule(
    val id: String,
    val stepNumber: Int,
    val badge: String,
    val title: String,
    val schematicSyntaxExample: String,
    val explanation: String,
    val technicianTrap: String,
)

enum class SchematicNetCategory(val label: String) {
    POWER("Jalur Daya"),
    CONTROL("Kontrol & Reset"),
    DATA_BUS("Komunikasi Data"),
    SPECIAL("Tanda Khusus"),
}

data class SchematicNetCodeSpec(
    val code: String,
    val meaning: String,
    val category: SchematicNetCategory,
    val typicalVoltage: String,
    val readingTip: String,
)

data class SchematicTraceQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

