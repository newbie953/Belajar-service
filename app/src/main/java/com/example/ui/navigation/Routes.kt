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

    fun moduleDetail(moduleId: String): String = "module_detail/$moduleId"
    fun quiz(moduleId: String): String = "quiz/$moduleId"
}
