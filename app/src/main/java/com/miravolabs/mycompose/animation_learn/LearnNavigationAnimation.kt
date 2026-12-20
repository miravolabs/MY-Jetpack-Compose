package com.miravolabs.mycompose.animation_learn
/*
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
sealed interface LearnNavigationAnimationRoute {
    @Serializable
    data object FirstScreen
    @Serializable
    data object SecondScreen
    @Serializable
    data object ThirdScreen
}

@Composable
fun LearnNavigationAnimationScreen() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = LearnNavigationAnimationRoute.FirstScreen,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(300)
            ) + fadeIn(tween(300))
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Left,
                tween(300)
            ) + fadeOut(tween(300))
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(300)
            ) + fadeIn(tween(300))
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Right,
                tween(300)
            ) + fadeOut(tween(300))
        }
    ) {
        composable<LearnNavigationAnimationRoute.FirstScreen> {
            FirstScreen(
                onNavigateToSecondScreen = {
                    navController.navigate(LearnNavigationAnimationRoute.SecondScreen) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<LearnNavigationAnimationRoute.SecondScreen> {
            SecondScreen(
                onNavigateToThirdScreen = {
                    navController.navigate(LearnNavigationAnimationRoute.ThirdScreen) {
                        launchSingleTop = true
                    }
                },
                onBackToFirstScreen = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }

        composable<LearnNavigationAnimationRoute.ThirdScreen> {
            ThirdScreen(
                onBackToSecondScreen = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

@Composable
fun FirstScreen(
    onNavigateToSecondScreen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome !",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 36.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "to our First Screen",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { onNavigateToSecondScreen() },
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Navigate to second screen"
            )
        }
    }
}

@Composable
fun SecondScreen(
    onNavigateToThirdScreen: () -> Unit,
    onBackToFirstScreen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome !",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 36.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "to our Second Screen",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { onNavigateToThirdScreen() },
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            )
        ) {
            Text(
                text = "Navigate to third screen"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onBackToFirstScreen() },
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary
            )
        ) {
            Text(
                text = "Back to first screen"
            )
        }
    }
}

@Composable
fun ThirdScreen(
    onBackToSecondScreen: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Welcome !",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 36.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "to our Third Screen",
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(22.dp))

        Button(
            onClick = { onBackToSecondScreen() },
            shapes = ButtonDefaults.shapes(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = "Back to second screen"
            )
        }
    }
}

 */