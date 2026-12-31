
package com.alok.resumemind.app

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.alok.resumemind.presentation.analyzer.ResumeAnalyzerScreen
import com.alok.resumemind.presentation.analyzer.ResumeAnalyzerViewModel

import com.alok.resumemind.presentation.history.ResumeHistoryDetailScreen
import com.alok.resumemind.presentation.history.ResumeHistoryDetailViewModel
import com.alok.resumemind.presentation.history.ResumeHistoryDetailViewModelFactory
import com.alok.resumemind.presentation.history.ResumeHistoryScreen
import com.alok.resumemind.presentation.history.ResumeHistoryViewModel

import com.alok.resumemind.presentation.skilllearning.SkillLearningScreen
import com.alok.resumemind.presentation.skilllearning.SkillLearningViewModel

import com.alok.resumemind.presentation.splash.SplashScreen
import com.alok.resumemind.ui.theme.ResumeAnalyzerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as ResumeAnalyzerApplication
        val appContainer = app.appContainer

        val isConnected =
            appContainer.networkConnectivityObserver.isConnected()

        Log.d("NetworkCheck", "Internet connected: $isConnected")

        setContent {
            ResumeAnalyzerTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "splash"
                ) {

                    // 1. Splash Screen
                    composable("splash") {

                        SplashScreen(
                            onNavigateToAnalyzer = {

                                navController.navigate("analyzer") {
                                    popUpTo("splash") {
                                        inclusive = true
                                    }
                                }
                            }
                        )
                    }

                    // 2. Resume Analyzer Screen
                    composable("analyzer") {

                        val resumeViewModel =
                            viewModel<ResumeAnalyzerViewModel>(
                                factory = appContainer.resumeAnalyzerViewModelFactory
                            )

                        ResumeAnalyzerScreen(
                            viewModel = resumeViewModel,

                            onHistoryClick = {
                                navController.navigate("history")
                            },

                            onMissingSkillClick = { skillName, jobRole ->

                                navController.navigate(
                                    "skill-learning/${Uri.encode(skillName)}?jobRole=${Uri.encode(jobRole)}"
                                )
                            }
                        )
                    }

                    // 3. Resume History Screen
                    composable("history") {

                        val historyViewModel =
                            viewModel<ResumeHistoryViewModel>(
                                factory = appContainer.resumeHistoryViewModelFactory
                            )

                        ResumeHistoryScreen(
                            viewModel = historyViewModel,

                            onHistoryClick = { historyId ->

                                navController.navigate(
                                    "history/$historyId"
                                )
                            },

                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // 4. Resume History Detail Screen
                    composable(
                        route = "history/{historyId}",
                        arguments = listOf(
                            navArgument("historyId") {
                                type = NavType.IntType
                            }
                        )
                    ) { backStackEntry ->

                        val historyId =
                            backStackEntry.arguments?.getInt("historyId")
                                ?: return@composable

                        val detailViewModel =
                            viewModel<ResumeHistoryDetailViewModel>(
                                factory = ResumeHistoryDetailViewModelFactory(
                                    historyId = historyId,
                                    getResumeHistoryByIdUseCase =
                                        appContainer.getResumeHistoryByIdUseCase
                                )
                            )

                        ResumeHistoryDetailScreen(
                            viewModel = detailViewModel,

                            onBackClick = {
                                navController.popBackStack()
                            },

                            onMissingSkillClick = { skillName, jobRole ->

                                navController.navigate(
                                    "skill-learning/${Uri.encode(skillName)}?jobRole=${Uri.encode(jobRole.orEmpty())}"
                                )
                            }
                        )
                    }

                    // 5. Skill Learning Screen

                    composable(
                        route = "skill-learning/{skillName}?jobRole={jobRole}",
                        arguments = listOf(
                            navArgument("skillName") {
                                type = NavType.StringType
                            },
                            navArgument("jobRole") {
                                type = NavType.StringType
                                defaultValue = ""
                            }
                        )
                    ) { backStackEntry ->

                        val skillName = backStackEntry.arguments
                            ?.getString("skillName")
                            .orEmpty()

                        val jobRole = backStackEntry.arguments
                            ?.getString("jobRole")
                            .orEmpty()

                        val skillLearningViewModel =
                            viewModel<SkillLearningViewModel>(
                                factory = appContainer.skillLearningViewModelFactory
                            )

                        SkillLearningScreen(
                            skillName = skillName,
                            jobRole = jobRole,
                            viewModel = skillLearningViewModel,
                            onBackClick = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
