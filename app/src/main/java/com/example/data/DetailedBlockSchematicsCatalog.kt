package com.example.data

import com.example.model.DetailedBlockSchematicSpec

object DetailedBlockSchematicsCatalog {

    val schematics: List<DetailedBlockSchematicSpec> =
        DetailedPowerSchematicsCatalog.schematics +
            DetailedCoreSchematicsCatalog.schematics +
            DetailedDisplayCameraSchematicsCatalog.schematics +
            DetailedRfAudioSchematicsCatalog.schematics

    fun findByBlockId(blockId: String): DetailedBlockSchematicSpec? {
        val normalizedId = when (blockId) {
            "blk_usb", "blk_battery" -> "blk_charger"
            "blk_pwrkey" -> "blk_pmic"
            else -> blockId
        }
        return schematics.firstOrNull { it.blockId == normalizedId }
    }
}
