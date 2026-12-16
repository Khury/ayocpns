package com.cpns.pematangantiu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cpns.pematangantiu.data.db.AttemptRepository
import com.cpns.pematangantiu.ui.exam.ExamScreen
import com.cpns.pematangantiu.ui.exam.ExamViewModel
import com.cpns.pematangantiu.ui.history.HistoryScreen
import com.cpns.pematangantiu.ui.home.HomeScreen
import com.cpns.pematangantiu.ui.result.AttemptViewModel
import com.cpns.pematangantiu.ui.result.ResultScreen
import com.cpns.pematangantiu.ui.review.ReviewScreen
import com.cpns.pematangantiu.ui.theme.PematanganTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as PematanganApp).repository
        setContent { PematanganTheme { AppNav(repo) } }
    }
}

@Composable
private fun AppNav(repo: AttemptRepository) {
    val nav = rememberNavController()
    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(repo, onStart = { nav.navigate("exam/$it") }, onHistory = { nav.navigate("history") })
        }
        composable("exam/{pkg}", listOf(navArgument("pkg") { type = NavType.IntType })) { entry ->
            val pkg = entry.arguments!!.getInt("pkg")
            val vm: ExamViewModel = viewModel(factory = viewModelFactory { initializer { ExamViewModel(pkg, repo) } })
            ExamScreen(
                vm,
                onFinished = { id -> nav.navigate("result/$id") { popUpTo("home") } },
                onExit = { nav.popBackStack() },
            )
        }
        composable("result/{id}", listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            val id = entry.arguments!!.getLong("id")
            val vm: AttemptViewModel = viewModel(factory = viewModelFactory { initializer { AttemptViewModel(id, repo) } })
            ResultScreen(
                vm,
                onReview = { nav.navigate("review/$id") },
                onRetry = { p -> nav.navigate("exam/$p") { popUpTo("home") } },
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
