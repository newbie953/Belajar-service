package com.example

import com.example.data.BasicElectronicsCatalog
import com.example.data.BasicToolsCatalog
import com.example.data.BlockDiagramCatalog
import com.example.data.CurriculumCatalog
import com.example.data.DetailedBlockSchematicsCatalog
import com.example.data.DetailedIcPinoutCatalog
import com.example.data.SchematicReadingCatalog
import com.example.data.SimulatorCatalog
import com.example.data.WorkingVoltageCatalog
import com.example.model.BlockDiagramDomain
import com.example.model.IcPinSide
import com.example.model.ModuleDifficulty
import com.example.model.SchematicNetCategory
import com.example.model.SchematicPartKind
import com.example.model.ToolCategory
import com.example.model.WorkingVoltageCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumDifficultyTest {
    @Test
    fun allDifficultyTiersHaveBalancedModulesAndSimulations() {
        ModuleDifficulty.entries.forEach { tier ->
            val modulesInTier = CurriculumCatalog.modules.filter { it.difficulty == tier }
            val simsInTier = SimulatorCatalog.scenarios.filter { it.difficulty == tier }
            assertEquals("Expected 2 modules for ${tier.label}", 2, modulesInTier.size)
            assertEquals("Expected 2 simulator scenarios for ${tier.label}", 2, simsInTier.size)
        }
    }

    @Test
    fun everySimulatorScenarioHasValidFaultyTarget() {
        SimulatorCatalog.scenarios.forEach { scenario ->
            val targetMatches = scenario.testPoints.count { it.isFaultyTarget && it.id == scenario.targetPointId }
            assertTrue("Scenario ${scenario.id} must have a matching faulty target point", targetMatches == 1)
        }
    }

    @Test
    fun normalAndroidBootFlowCoversBatteryToReadyMenu() {
        val stages = CurriculumCatalog.normalAndroidBootFlowStages
        assertEquals(8, stages.size)
        assertEquals("OFF_BATTERY", stages.first().phoneScreenState)
        assertTrue(stages.any { it.shortTitle.contains("IC Charger", ignoreCase = true) })
        assertEquals("HOME_READY", stages.last().phoneScreenState)
        stages.forEachIndexed { index, stage ->
            assertEquals(index + 1, stage.stepNumber)
            assertTrue(stage.currentDraw.isNotBlank())
            assertTrue(stage.normalIndicator.isNotBlank())
        }
    }

    @Test
    fun basicElectronicsCatalogCoversQuantitiesAndComponents() {
        assertEquals(3, BasicElectronicsCatalog.electricalQuantities.size)
        val components = BasicElectronicsCatalog.componentFunctions
        assertEquals(9, components.size)
        val types = components.map { it.symbolType }.toSet()
        assertTrue(
            types.containsAll(
                listOf(
                    com.example.model.SchematicSymbolType.CAPACITOR,
                    com.example.model.SchematicSymbolType.RESISTOR,
                    com.example.model.SchematicSymbolType.DIODE,
                    com.example.model.SchematicSymbolType.TRANSISTOR,
                    com.example.model.SchematicSymbolType.IC_CHIP,
                    com.example.model.SchematicSymbolType.INDUCTOR,
                    com.example.model.SchematicSymbolType.FUSE,
                    com.example.model.SchematicSymbolType.CRYSTAL,
                    com.example.model.SchematicSymbolType.CONNECTOR,
                ),
            ),
        )
        val amps = BasicElectronicsCatalog.calculateCurrentAmps(voltage = 4.0f, resistance = 2.0f)
        assertEquals(2.0f, amps, 0.001f)
    }

    @Test
    fun componentMeasurementCatalogProvidesNormalResistanceValues() {
        assertEquals(4, BasicElectronicsCatalog.measurementPrepSteps.size)
        val specs = BasicElectronicsCatalog.componentMeasurements
        assertTrue(specs.size >= 10)
        specs.forEach { spec ->
            assertTrue(spec.normalResistance.isNotBlank())
            assertTrue(spec.faultyReading.isNotBlank())
            assertTrue(spec.probePlacement.isNotBlank())
            assertTrue(spec.meterMode.isNotBlank())
        }
    }

    @Test
    fun schematicDictionaryIsInBeginnerModuleAndCoversAllSymbolTypes() {
        val beginnerMultimeter = CurriculumCatalog.findModule("mod_multimeter")
        requireNotNull(beginnerMultimeter)
        assertEquals(ModuleDifficulty.PEMULA, beginnerMultimeter.difficulty)
        val coveredTypes = beginnerMultimeter.schematicComponents.map { it.symbolType }.toSet()
        assertEquals(com.example.model.SchematicSymbolType.entries.toSet(), coveredTypes)
    }

    @Test
    fun basicToolsCatalogCoversAllToolCategories() {
        val tools = BasicToolsCatalog.basicTools
        assertTrue(tools.size >= 10)
        assertEquals(ToolCategory.entries.toSet(), tools.map { it.category }.toSet())
        tools.forEach { tool ->
            assertTrue(tool.name.isNotBlank())
            assertTrue(tool.mainFunction.isNotBlank())
            assertTrue(tool.safeUsageTip.isNotBlank())
            assertTrue(tool.commonMistake.isNotBlank())
        }
    }

    @Test
    fun workingVoltageCatalogCoversPillarsAndAllBlocks() {
        assertEquals(4, WorkingVoltageCatalog.fourPillars.size)
        assertTrue(WorkingVoltageCatalog.diagnosticOrderTips.size >= 4)
        val blocks = WorkingVoltageCatalog.blockSpecs
        assertEquals(WorkingVoltageCategory.entries.toSet(), blocks.map { it.category }.toSet())
        blocks.forEach { block ->
            assertTrue(block.requiredRails.isNotBlank())
            assertTrue(block.enableAndClock.isNotBlank())
            assertTrue(block.expectedOutput.isNotBlank())
            assertTrue(block.howToCheck.isNotBlank())
            assertTrue(block.missingSymptom.isNotBlank())
        }
    }

    @Test
    fun blockDiagramCatalogCoversArchitectureAndSteps() {
        val nodes = BlockDiagramCatalog.nodes
        assertEquals(14, nodes.size)
        assertEquals(BlockDiagramDomain.entries.toSet(), nodes.map { it.domain }.toSet())
        val nodeIds = nodes.map { it.id }.toSet()
        assertTrue(
            nodeIds.containsAll(
                listOf(
                    "blk_usb",
                    "blk_charger",
                    "blk_battery",
                    "blk_pmic",
                    "blk_cpu",
                    "blk_ram",
                    "blk_ufs",
                    "blk_display",
                    "blk_audio",
                    "blk_wifi_bt",
                    "blk_rf",
                ),
            ),
        )
        nodes.forEach { node ->
            assertTrue("Node ${node.id} must have workingVoltageReq", node.workingVoltageReq.isNotBlank())
            assertTrue("Node ${node.id} must have testPointsGuide", node.testPointsGuide.isNotBlank())
        }

        val steps = BlockDiagramCatalog.flowSteps
        assertEquals(7, steps.size)
        steps.forEachIndexed { idx, step ->
            assertEquals(idx + 1, step.stepNumber)
            assertTrue(step.highlightedNodeIds.isNotEmpty())
            assertTrue(nodeIds.containsAll(step.highlightedNodeIds))
        }
    }

    @Test
    fun detailedBlockSchematicsCoverComponentChains() {
        val schematics = DetailedBlockSchematicsCatalog.schematics
        assertEquals(11, schematics.size)
        val validNodeIds = BlockDiagramCatalog.nodes.map { it.id }.toSet()

        schematics.forEach { spec ->
            assertTrue("Detailed schematic ${spec.blockId} must match a diagram block", spec.blockId in validNodeIds)
            assertTrue("Detailed schematic ${spec.blockId} should have >= 6 components", spec.components.size >= 6)
            spec.components.forEach { comp ->
                assertTrue(comp.designator.isNotBlank())
                assertTrue(comp.name.isNotBlank())
                assertTrue(comp.workingVoltage.isNotBlank())
                assertTrue(comp.measurementCheck.isNotBlank())
                assertTrue(comp.roleInPath.isNotBlank())
                assertTrue(comp.faultImpact.isNotBlank())
            }
        }

        // Every single block out of 14 must resolve to a detailed component schematic
        validNodeIds.forEach { nodeId ->
            val resolved = DetailedBlockSchematicsCatalog.findByBlockId(nodeId)
            assertTrue("Block $nodeId should resolve to a detailed schematic", resolved != null)
        }

        val charger = DetailedBlockSchematicsCatalog.findByBlockId("blk_charger")
        requireNotNull(charger)
        assertEquals(17, charger.components.size)
        assertEquals("chg_usb_port", charger.components.first().id)
        assertEquals("chg_bat_conn", charger.components.last().id)
        val chargerKinds = charger.components.map { it.partKind }.toSet()
        assertTrue(
            chargerKinds.containsAll(
                listOf(
                    SchematicPartKind.PORT_CONNECTOR,
                    SchematicPartKind.DIODE_TVS_ESD,
                    SchematicPartKind.CAPACITOR,
                    SchematicPartKind.IC_CHIP,
                    SchematicPartKind.COIL_INDUCTOR,
                    SchematicPartKind.RESISTOR_SENSE,
                ),
            ),
        )
    }

    @Test
    fun detailedIcPinoutCatalogCoversAllSchematicBlocks() {
        val schematicBlockIds = DetailedBlockSchematicsCatalog.schematics.map { it.blockId }
        assertEquals(11, schematicBlockIds.size)

        schematicBlockIds.forEach { blockId ->
            val pinouts = DetailedIcPinoutCatalog.findByBlockId(blockId)
            assertTrue("Block $blockId must have at least one IC pinout", pinouts.isNotEmpty())
            pinouts.forEach { chip ->
                assertTrue(chip.chipDesignator.isNotBlank())
                assertTrue(chip.chipTitle.isNotBlank())
                assertTrue(chip.summaryNote.isNotBlank())
                assertTrue(
                    "Chip ${chip.chipDesignator} in $blockId must have LEFT pins",
                    chip.pins.any { it.side == IcPinSide.LEFT },
                )
                assertTrue(
                    "Chip ${chip.chipDesignator} in $blockId must have RIGHT pins",
                    chip.pins.any { it.side == IcPinSide.RIGHT },
                )
                chip.pins.forEach { pin ->
                    assertTrue(pin.pinCode.isNotBlank())
                    assertTrue(pin.connectedTo.isNotBlank())
                    assertTrue(pin.normalReading.isNotBlank())
                    assertTrue(pin.functionNote.isNotBlank())
                }
            }
        }

        val chargerChipNames = DetailedIcPinoutCatalog.findByBlockId("blk_charger")
            .map { it.chipDesignator }
            .toSet()
        assertTrue("Charger block must include U_CHG and U_OVP", chargerChipNames.containsAll(listOf("U_CHG", "U_OVP")))
    }

    @Test
    fun schematicReadingCatalogCoversRulesNetCodesAndQuestions() {
        val rules = SchematicReadingCatalog.readingRules
        assertEquals(6, rules.size)
        rules.forEachIndexed { idx, rule ->
            assertEquals(idx + 1, rule.stepNumber)
            assertTrue(rule.title.isNotBlank())
            assertTrue(rule.schematicSyntaxExample.isNotBlank())
            assertTrue(rule.explanation.isNotBlank())
            assertTrue(rule.technicianTrap.isNotBlank())
        }

        val nets = SchematicReadingCatalog.netAbbreviations
        assertTrue(nets.size >= 10)
        assertEquals(SchematicNetCategory.entries.toSet(), nets.map { it.category }.toSet())
        nets.forEach { net ->
            assertTrue(net.code.isNotBlank())
            assertTrue(net.meaning.isNotBlank())
            assertTrue(net.typicalVoltage.isNotBlank())
            assertTrue(net.readingTip.isNotBlank())
        }

        val questions = SchematicReadingCatalog.tracePracticeQuestions
        assertTrue(questions.size >= 3)
        questions.forEach { q ->
            assertTrue(q.prompt.isNotBlank())
            assertTrue(q.options.size >= 3)
            assertTrue(q.correctIndex in q.options.indices)
            assertTrue(q.explanation.isNotBlank())
        }
    }
}
