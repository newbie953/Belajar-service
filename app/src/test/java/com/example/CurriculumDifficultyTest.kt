package com.example

import com.example.data.CurriculumCatalog
import com.example.data.SimulatorCatalog
import com.example.model.ModuleDifficulty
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
        assertEquals(7, stages.size)
        assertEquals("OFF_BATTERY", stages.first().phoneScreenState)
        assertEquals("HOME_READY", stages.last().phoneScreenState)
        stages.forEachIndexed { index, stage ->
            assertEquals(index + 1, stage.stepNumber)
            assertTrue(stage.currentDraw.isNotBlank())
            assertTrue(stage.normalIndicator.isNotBlank())
        }
    }
}
