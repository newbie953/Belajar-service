package com.example.ui.navigation

object Routes {
    const val ROUTE_HOME = "home"
    const val ROUTE_SIMULATOR = "simulator"
    const val ROUTE_FORUM = "forum"
    const val ROUTE_ANALYTICS = "analytics"
    const val ROUTE_PROFILE = "profile"
    const val ROUTE_MODULE_DETAIL = "module_detail/{moduleId}"
    const val ROUTE_QUIZ = "quiz/{moduleId}"
    const val ROUTE_NORMAL_FLOW = "normal_flow"
    const val ROUTE_BASIC_ELECTRONICS = "basic_electronics"
    const val ROUTE_COMPONENT_MEASUREMENT = "component_measurement"
    const val ROUTE_SCHEMATIC_DICTIONARY = "schematic_dictionary"
    const val ROUTE_SCHEMATIC_READING = "schematic_reading"
    const val ROUTE_BASIC_TOOLS = "basic_tools"
    const val ROUTE_WORKING_VOLTAGE = "working_voltage"
    const val ROUTE_BLOCK_DIAGRAM = "block_diagram"
    const val ROUTE_HARDWARE_MENU = "hardware_menu"

    fun moduleDetail(moduleId: String): String = "module_detail/$moduleId"
    fun quiz(moduleId: String): String = "quiz/$moduleId"
}
