package de.thm.mni.quizarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.thm.mni.quizarena.account.AccountScreen
import de.thm.mni.quizarena.chooseCategory.ChooseCategoryScreen
import de.thm.mni.quizarena.createAccount.CreateAccountScreen
import de.thm.mni.quizarena.data.supabase
import de.thm.mni.quizarena.duel.DuelScreen
import de.thm.mni.quizarena.duelCreated.DuelCreatedScreen
import de.thm.mni.quizarena.duelResult.DuelResultScreen
import de.thm.mni.quizarena.home.HomeScreen
import de.thm.mni.quizarena.joinDuel.JoinDuelScreen
import de.thm.mni.quizarena.login.LoginScreen
import de.thm.mni.quizarena.ui.theme.QuizArenaTheme
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizArenaTheme {
                AppNavigation()
            }
        }
    }
}

// Routen für die einzelnen Screens
sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object CreateAccount : Screen("create_account")
    data object Home : Screen("home")
    data object Account : Screen("account")
    data object ChooseCategory : Screen("choose_category")
    data object DuelCreated : Screen("duel_created/{duelId}") {
        fun createRoute(duelId: String) = "duel_created/$duelId"
    }
    data object JoinDuel : Screen("join_duel")
    data object Duel : Screen("duel/{duelId}") {
        fun createRoute(duelId: String) = "duel/$duelId"
    }
    data object DuelResult : Screen("duel_result")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val sessionStatus by supabase.auth.sessionStatus.collectAsState()

    if (sessionStatus is SessionStatus.Initializing) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val startRoute = if (sessionStatus is SessionStatus.Authenticated)
        Screen.Home.route else Screen.Login.route

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {
        // Login
        composable(Screen.Login.route) {
            LoginScreen(
                loginAccount = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Screen.CreateAccount.route)
                }
            )
        }

        // Neues Konto erstellen
        composable(Screen.CreateAccount.route) {
            CreateAccountScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onAccountCreated = {
                    navController.navigate(Screen.Home.route)
                }
            )
        }

        // Home
        composable(Screen.Home.route) {
            HomeScreen(
                onProfileClick = {
                    navController.navigate(Screen.Account.route)
                },
                onCreateDuelClick = {
                    navController.navigate(Screen.ChooseCategory.route)
                },
                onJoinDuelClick = {
                    navController.navigate(Screen.JoinDuel.route)
                }
            )
        }

        // Konto
        composable(Screen.Account.route) {
            AccountScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Kategorie wählen
        composable(Screen.ChooseCategory.route) { entry ->
            ChooseCategoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onDuelCreated = { duelId ->
                    if (navController.currentBackStackEntry == entry) {
                        navController.navigate(Screen.DuelCreated.createRoute(duelId)) {
                            popUpTo(Screen.ChooseCategory.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        // Duell erstellt
        composable(
            route = Screen.DuelCreated.route,
            arguments = listOf(navArgument("duelId") { type = NavType.StringType })
        ) {
            DuelCreatedScreen(
                onBackClick = { navController.popBackStack() },
                onGameStart = { duelId ->
                    navController.navigate(Screen.Duel.createRoute(duelId)) {
                        popUpTo(Screen.DuelCreated.route) { inclusive = true }
                    }
                }
            )
        }

        // Duell beitreten
        composable(Screen.JoinDuel.route) {
            JoinDuelScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onJoined = { duelId ->
                    navController.navigate(Screen.DuelCreated.createRoute(duelId)) {
                        popUpTo(Screen.JoinDuel.route) { inclusive = true }
                    }
                }
            )
        }

        // Duell
        composable(
            route = Screen.Duel.route,
            arguments = listOf(navArgument("duelId") { type = NavType.StringType })
        ) {
            DuelScreen(
                onCloseClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onSubmitAnswerClick = {
                    navController.navigate(Screen.DuelResult.route)
                }
            )
        }

        // Duellergebnis
        composable(Screen.DuelResult.route) {
            DuelResultScreen(
                onCloseClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onHomeClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                }
            )
        }
    }
}
