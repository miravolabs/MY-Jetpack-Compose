package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable


// Navigation Animation Learning 26/12/2026
// part 1
@Serializable
sealed interface AppRoute {
    @Serializable
    data object HomeRoute : AppRoute
    @Serializable
    data class DetailsRoute(val title: String) : AppRoute
}

@Composable
fun IntermediateAnimation8Part1() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 400)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 400)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 400)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 400)
            )
        }
    ) {
        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Compose Animation")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

@Composable
private fun HomeScreenDemo(onNavigateToDetailsScreen: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Home Screen",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onNavigateToDetailsScreen() }
        ) {
            Text("Go to details")
        }
    }
}

@Composable
private fun DetailsScreenDemo(title: String, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Details: $title",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { onBack() }
        ) {
            Text("← Go Back")
        }
    }
}

// part 2

@Composable
fun IntermediateAnimation8Part2() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            ExitTransition.KeepUntilTransitionsFinished
        },
        popEnterTransition = {
            EnterTransition.None
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
            )
        }
    ) {
        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Overlay & Depth Animation")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// part 2 Pro

@Composable
fun IntermediateAnimation8Part2Pro() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            scaleOut(targetScale = 0.92f, animationSpec = tween(450)) +
                    fadeOut(targetAlpha = 0.5f, animationSpec = tween(450))
        },
        popEnterTransition = {
            scaleIn(initialScale = 0.92f, animationSpec = tween(450)) +
                    fadeIn(initialAlpha = 0.5f, animationSpec = tween(450))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing)
            )
        }
    ) {
        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Overlay & Depth Animation")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// part 3
// Google Material Shared X-Axis ও iOS Parallax Navigation Animation
@Composable
fun IntermediateAnimation8Part3() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                initialOffset = { it / 4 }
            ) + fadeIn(animationSpec = tween(durationMillis = 350))
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                targetOffset = { it / 4 }
            ) + fadeOut(animationSpec = tween(durationMillis = 250))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                initialOffset = { it / 4 }
            ) + fadeIn(animationSpec = tween(durationMillis = 350))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                targetOffset = { it / 4 }
            ) + fadeOut(animationSpec = tween(durationMillis = 250))
        }
    ) {

        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Shared X-Axis")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// part 3 iOS Parallax Slide

@Composable
fun IntermediateAnimation8Part3ProIos() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                targetOffset = { it / 3 }
            ) + fadeOut(targetAlpha = 0.7f, animationSpec = tween(350))
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                initialOffset = { it / 3 }
            ) + fadeIn(initialAlpha = 0.7f, animationSpec = tween(350))
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
        }
    ) {

        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "iOS Parallax Slide")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}


// Part 4, Material Fade Through Navigation Animation
@Composable
fun IntermediateAnimation8Part4() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            fadeIn(
                animationSpec = tween(durationMillis = 210, delayMillis = 90)
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(
                    durationMillis = 210,
                    delayMillis = 90,
                    easing = FastOutSlowInEasing
                )
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 90))
        },
        popEnterTransition = {
            fadeIn(
                animationSpec = tween(durationMillis = 210, delayMillis = 90)
            ) + scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(
                    durationMillis = 210,
                    delayMillis = 90,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(durationMillis = 90))
        }
    ) {

        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Fade Through")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// Part 4 , Center Zoom (Shared Z-Axis)

@Composable
fun IntermediateAnimation8Part4Zoom() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            fadeIn(
                animationSpec = tween(durationMillis = 350)
            ) + scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(
                    durationMillis = 350,
                    easing = FastOutSlowInEasing
                )
            )
        },
        exitTransition = {
            fadeOut(
                animationSpec = tween(durationMillis = 250)
            ) + scaleOut(
                targetScale = 1.1f,
                animationSpec = tween(
                    durationMillis = 350,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popEnterTransition = {
            fadeIn(
                animationSpec = tween(durationMillis = 350)
            ) + scaleIn(
                initialScale = 1.1f,
                animationSpec = tween(
                    durationMillis = 350,
                    easing = FastOutSlowInEasing
                )
            )
        },
        popExitTransition = {
            fadeOut(
                animationSpec = tween(durationMillis = 250)
            ) + scaleOut(
                targetScale = 0.8f,
                animationSpec = tween(
                    durationMillis = 350,
                    easing = FastOutSlowInEasing
                )
            )
        }
    ) {

        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Shared Z-Axis")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

// Navigation Practice 1
@Composable
fun NavigationAnimationPractice1(){
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoute.HomeRoute,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Up,
                animationSpec = tween(durationMillis = 450)
            )
        },
        exitTransition = {
            fadeOut(
                targetAlpha = 0.4f,
                animationSpec = tween(durationMillis = 450)
            )
        },
        popEnterTransition = {
            fadeIn(
                initialAlpha = 0.4f,
                animationSpec = tween(durationMillis = 450)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Down,
                animationSpec = tween(durationMillis = 450)
            )
        }
    ) {

        composable<AppRoute.HomeRoute> {
            HomeScreenDemo(
                onNavigateToDetailsScreen = {
                    navController.navigate(AppRoute.DetailsRoute(title = "Practice Animation No.1")) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<AppRoute.DetailsRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AppRoute.DetailsRoute>()

            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}


// Part 5, Spacific Animation Per Screen

@Serializable
sealed interface AppRoutePart5 {
    @Serializable data object Home: AppRoutePart5
    @Serializable data class Details(val title: String): AppRoutePart5
    @Serializable data object Setting: AppRoutePart5
}

@Composable
fun IntermediateAnimation8Part5(){
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = AppRoutePart5.Home,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 400)
            )
        },
        exitTransition = {
            if (targetState.destination.hasRoute<AppRoutePart5.Setting>()){
                fadeOut(targetAlpha = 0.5f, animationSpec = tween(durationMillis = 400))
            } else {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                    animationSpec = tween(durationMillis = 400)
                )
            }
        },
        popEnterTransition = {
            if (initialState.destination.hasRoute<AppRoutePart5.Setting>()) {
                fadeIn(initialAlpha = 0.5f, animationSpec = tween(durationMillis = 400))
            } else {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                    animationSpec = tween(durationMillis = 400)
                )
            }
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 400)
            )
        }
    ){
        composable<AppRoutePart5.Home>{
            HomePart5Screen(
                onOpenDetails = {
                    navController.navigate(AppRoutePart5.Details("Item Details")) {
                        launchSingleTop = true
                    }
                },
                onOpenSettings = {
                    navController.navigate(AppRoutePart5.Setting){
                        launchSingleTop = true
                    }
                }
            )
        }
        composable<AppRoutePart5.Details>{ backStackEntry ->
            val route = backStackEntry.toRoute<AppRoutePart5.Details>()
            DetailsScreenDemo(
                title = route.title,
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
        composable<AppRoutePart5.Setting>(
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Up,
                    animationSpec = tween(durationMillis = 400)
                )
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Down,
                    animationSpec = tween(durationMillis = 400)
                )
            }
        ) {
            SettingsScreenDemo(
                onBack = {
                    if (navController.previousBackStackEntry != null) {
                        navController.popBackStack()
                    }
                }
            )
        }
    }
}

@Composable
private fun HomePart5Screen(
    onOpenDetails: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Home Screen", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onOpenDetails) {
            Text(text = "Open Details (Side Slide →)")
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onOpenSettings) {
            Text(text = "Open Settings (Bottom Up ↑)")
        }
    }
}

@Composable
private fun SettingsScreenDemo(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primaryContainer)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Settings Screen",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) {
            Text(text = "Close Settings ↓")
        }
    }
}