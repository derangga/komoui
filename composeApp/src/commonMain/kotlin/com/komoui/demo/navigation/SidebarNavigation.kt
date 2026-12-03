package com.komoui.demo.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.komoui.demo.SidebarRoute
import com.komoui.demo.pages.sidebar.DashboardPage
import com.komoui.demo.pages.sidebar.ProjectPage
import com.komoui.demo.pages.sidebar.TaskPage

@Composable
fun SidebarNavigation(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = SidebarRoute.Dashboard.path,
        // Keeps a sliding page from painting over a docked sidebar.
        modifier = Modifier.clipToBounds(),
    ) {
        opaqueComposable(SidebarRoute.Dashboard.path) {
            DashboardPage(navController)
        }
        opaqueComposable(SidebarRoute.Project.path) {
            ProjectPage(navController)
        }
        opaqueComposable(SidebarRoute.Task.path) {
            TaskPage(navController)
        }
    }
}
