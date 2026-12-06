package com.example

import com.example.data.BasicElectronicsCatalog
import com.example.data.BasicToolsCatalog
import com.example.data.CurriculumCatalog
import com.example.data.SimulatorCatalog
import com.example.model.ModuleDifficulty
import com.example.model.ToolCategory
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
}
