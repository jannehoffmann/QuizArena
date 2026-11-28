package de.thm.mni.quizarena

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import de.thm.mni.quizarena.account.AccountScreen
import de.thm.mni.quizarena.chooseCategory.ChooseCategoryScreen
import de.thm.mni.quizarena.createAccount.CreateAccountScreen
import de.thm.mni.quizarena.duel.DuelScreen
import de.thm.mni.quizarena.duelCreated.DuelCreatedScreen
import de.thm.mni.quizarena.duelResult.DuelResultScreen
import de.thm.mni.quizarena.home.HomeScreen
import de.thm.mni.quizarena.joinDuel.JoinDuelScreen
import de.thm.mni.quizarena.login.LoginScreen
import de.thm.mni.quizarena.ui.theme.QuizArenaTheme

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
    data object DuelCreated : Screen("duel_created")
    data object JoinDuel : Screen("join_duel")
    data object Duel : Screen("duel")
    data object DuelResult : Screen("duel_result")
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Login
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { _, _ ->
                    navController.navigate(Screen.Home.route)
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
                onCreateAccountClick = { _, _ ->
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
            AccountScreen (
                onBackClick = {
                    navController.popBackStack()
                },
                onLogoutClick = {
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        // Kategorie wählen
        composable(Screen.ChooseCategory.route) {
            ChooseCategoryScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCreateDuelClick = { _, _ ->
                    navController.navigate(Screen.DuelCreated.route)
                }
            )
        }

        // Duell erstellt
        composable(Screen.DuelCreated.route) {
            DuelCreatedScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onCopyCodeClick = {
                    // Weiterleitung zum Duell-Bildschirm (ohne Logik)
                    navController.navigate(Screen.Duel.route)
                }
            )
        }

        // Duell beitreten
        composable(Screen.JoinDuel.route) {
            JoinDuelScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onJoinDuelClick = { _, _ ->
                    navController.navigate(Screen.Duel.route)
                }
            )
        }

        // Duell
        composable(Screen.Duel.route) {
            DuelScreen(
                onCloseClick = {
                    navController.popBackStack(Screen.Home.route, inclusive = false)
                },
                onSubmitAnswerClick = { _, _ ->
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
