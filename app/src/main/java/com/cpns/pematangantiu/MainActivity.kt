package com.cpns.pematangantiu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cpns.pematangantiu.data.TargetStore
import com.cpns.pematangantiu.data.TestType
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.ui.pematangan.PackageListScreen
import com.cpns.pematangantiu.ui.exam.ExamScreen
import com.cpns.pematangantiu.ui.exam.ExamViewModel
import com.cpns.pematangantiu.ui.history.HistoryScreen
import com.cpns.pematangantiu.ui.home.HomeScreen
import com.cpns.pematangantiu.ui.result.AttemptViewModel
import com.cpns.pematangantiu.ui.result.ResultScreen
import com.cpns.pematangantiu.ui.review.ReviewScreen
import com.cpns.pematangantiu.ui.theme.LocalThemeController
import com.cpns.pematangantiu.ui.theme.PematanganTheme
import com.cpns.pematangantiu.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as PematanganApp
        val repo = app.repository
        val themeController = app.themeController
        setContent {
            val dark = when (themeController.mode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            SideEffect {
                // Ikon status bar ikut mode yang dipilih, bukan hanya mode sistem.
                val style = if (dark) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            CompositionLocalProvider(LocalThemeController provides themeController) {
                PematanganTheme(themeController.mode) { AppNav(repo, app.targets) }
            }
        }
    }
}

@Composable
private fun AppNav(repo: AttemptRepository, targets: TargetStore) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                repo, targets,
                onOpen = { type -> if (type == TestType.TIU_MATANG) nav.navigate("pematangan") },
                onHistory = { nav.navigate("history") },
            )
        }
        composable("pematangan") {
            PackageListScreen(repo, onStart = { nav.navigate("exam/$it") }, onBack = { nav.popBackStack() })
        }
        composable("exam/{pkg}", listOf(navArgument("pkg") { type = NavType.IntType })) { entry ->
            val pkg = entry.arguments!!.getInt("pkg")
            val vm: ExamViewModel = viewModel(factory = viewModelFactory { initializer { ExamViewModel(pkg, repo) } })
            ExamScreen(
                vm,
                onFinished = { id -> nav.navigate("result/$id") { popUpTo("pematangan") } },
                onExit = { nav.popBackStack() },
            )
        }
        composable("result/{id}", listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments!!.getLong("id")
            val vm: AttemptViewModel = viewModel(factory = viewModelFactory { initializer { AttemptViewModel(id, repo) } })
            ResultScreen(
                vm,
                onReview = { nav.navigate("review/$id") },
                onRetry = { p -> nav.navigate("exam/$p") { popUpTo("pematangan") } },
                onHome = { nav.popBackStack("home", inclusive = false) },
            )
        }
        composable("review/{id}", listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments!!.getLong("id")
            val vm: AttemptViewModel = viewModel(factory = viewModelFactory { initializer { AttemptViewModel(id, repo) } })
            ReviewScreen(vm, onBack = { nav.popBackStack() })
        }
        composable("history") {
            HistoryScreen(repo, onOpen = { nav.navigate("result/$it") }, onBack = { nav.popBackStack() })
        }
    }
}
