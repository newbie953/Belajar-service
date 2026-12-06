package com.example

import com.example.data.BasicElectronicsCatalog
import com.example.data.BasicToolsCatalog
import com.example.data.BlockDiagramCatalog
import com.example.data.CurriculumCatalog
import com.example.data.DetailedBlockSchematicsCatalog
import com.example.data.SimulatorCatalog
import com.example.data.WorkingVoltageCatalog
import com.example.model.BlockDiagramDomain
import com.example.model.ModuleDifficulty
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
    fun basicElectronicsCatalogCoversQuantitiesAndFourComponents() {
        assertEquals(3, BasicElectronicsCatalog.electricalQuantities.size)
        assertEquals(4, BasicElectronicsCatalog.componentFunctions.size)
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
        assertEquals(6, schematics.size)
        val validNodeIds = BlockDiagramCatalog.nodes.map { it.id }.toSet()

        schematics.forEach { spec ->
            assertTrue("Detailed schematic ${spec.blockId} must match a diagram block", spec.blockId in validNodeIds)
            assertTrue("Detailed schematic ${spec.blockId} should have >= 7 components", spec.components.size >= 7)
            spec.components.forEach { comp ->
                assertTrue(comp.designator.isNotBlank())
                assertTrue(comp.name.isNotBlank())
                assertTrue(comp.workingVoltage.isNotBlank())
                assertTrue(comp.measurementCheck.isNotBlank())
                assertTrue(comp.roleInPath.isNotBlank())
                assertTrue(comp.faultImpact.isNotBlank())
            }
        }

        val charger = DetailedBlockSchematicsCatalog.findByBlockId("blk_charger")
        requireNotNull(charger)
        assertEquals("chg_usb_port", charger.components.first().id)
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
}
