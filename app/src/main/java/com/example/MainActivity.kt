package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.LocalProjectRepository
import com.example.data.repository.DesignProjectRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.BuildModeScreen
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.DesignStudioTheme
import com.example.ui.viewmodel.EditorViewModel
import com.example.ui.viewmodel.StudioViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_HOME = "home"
private const val ROUTE_EDITOR = "editor/{projectId}"
private const val ROUTE_BUILD_MODE = "build-mode/{projectId}"
private const val GUEST_USER_ID = "guest_local_user"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                DesignStudioTheme(darkTheme = true) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    var currentUser by remember(auth) { mutableStateOf(auth.currentUser) }
    var guestMode by remember { mutableStateOf(false) }
    var guestUserId by remember { mutableStateOf<String?>(null) }

    DisposableEffect(auth) {
        val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            if (!guestMode) {
                currentUser = firebaseAuth.currentUser
            }
        }
        auth.addAuthStateListener(authStateListener)
        onDispose {
            auth.removeAuthStateListener(authStateListener)
        }
    }

    val user = currentUser
    val effectiveUserId = if (guestMode) guestUserId else (user?.uid ?: null)

    if (effectiveUserId == null) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = auth.currentUser
                guestMode = false
            },
            onGuestMode = {
                guestMode = true
                guestUserId = GUEST_USER_ID
            },
        )
    } else {
        key(effectiveUserId) {
            AuthenticatedAppContent(
                currentUserId = effectiveUserId,
                userEmail = if (guestMode) null else user?.email,
                isGuest = guestMode,
            )
        }
    }
}

@Composable
private fun AuthenticatedAppContent(
    currentUserId: String,
    userEmail: String?,
    isGuest: Boolean = false,
) {
    val navController = rememberNavController()

    val app = checkNotNull(this[APPLICATION_KEY])
    val dbId = app.getString(com.example.R.string.firestore_database_id)

    val remoteDb = if (!isGuest) FirebaseFirestore.getInstance(dbId) else null
    val remoteRepository = if (!isGuest) DesignProjectRepository(remoteDb) else null
    val localRepository = LocalProjectRepository(app.applicationContext, remoteRepository)

    val studioViewModel: StudioViewModel = viewModel(
        key = "studio_$currentUserId",
        factory = viewModelFactory {
            initializer {
                StudioViewModel(localRepository, currentUserId, isGuest, remoteRepository)
            }
        },
    )

    NavHost(
        navController = navController,
        startDestination = ROUTE_HOME,
    ) {
        composable(ROUTE_HOME) {
            HomeScreen(
                viewModel = studioViewModel,
                userEmail = userEmail,
                isGuest = isGuest,
                onOpenProject = { projectId ->
                    navController.navigate("editor/$projectId")
                },
            )
        }

        composable(
            route = ROUTE_EDITOR,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val editorViewModel: EditorViewModel = viewModel(
                key = "editor_${currentUserId}_$projectId",
                factory = viewModelFactory {
                    initializer {
                        EditorViewModel(localRepository, currentUserId, projectId, isGuest, remoteRepository)
                    }
                },
            )
            EditorScreen(
                viewModel = editorViewModel,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable(
            route = ROUTE_BUILD_MODE,
            arguments = listOf(navArgument("projectId") { type = NavType.StringType }),
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getString("projectId").orEmpty()
            val buildViewModel: EditorViewModel = viewModel(
                key = "build_${currentUserId}_$projectId",
                factory = viewModelFactory {
                    initializer {
                        EditorViewModel(localRepository, currentUserId, projectId, isGuest, remoteRepository)
                    }
                },
            )
            BuildModeScreen(
                viewModel = buildViewModel,
                project = null,
                onNavigateBack = { navController.popBackStack() },
                onProjectReady = { project ->
                    navController.popBackStack()
                },
            )
        }
    }
}
