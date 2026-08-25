package com.fitness.personal

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.health.connect.client.PermissionController
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitness.personal.core.ui.appCanvas
import com.fitness.personal.core.ui.ErrorBanner
import com.fitness.personal.core.ui.appInk
import com.fitness.personal.core.ui.appLeaf
import com.fitness.personal.core.ui.MyLifeTheme
import com.fitness.personal.core.share.AppShare
import com.fitness.personal.feature.auth.LoginScreen
import com.fitness.personal.feature.exercise.ExerciseManagerScreen
import com.fitness.personal.feature.home.HomeScreen
import com.fitness.personal.feature.plan.PlanManagerScreen
import com.fitness.personal.feature.profile.ProfileScreen
import com.fitness.personal.feature.stats.StatsScreen
import com.fitness.personal.feature.workout.WorkoutScreen

class MainActivity : ComponentActivity() {
    private val fitnessViewModel: FitnessViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { FitnessApp(fitnessViewModel) }
    }

    override fun onResume() {
        super.onResume()
        fitnessViewModel.onAppResume()
    }

    override fun onPause() {
        fitnessViewModel.onAppPause()
        super.onPause()
    }
}

@Composable
fun FitnessApp(vm: FitnessViewModel = viewModel()) {
    val state by vm.state.collectAsState()
    val stepPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
        vm::onStepPermissionResult
    )
    val healthPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract(),
        { vm.onHealthConnectPermissionResult() }
    )
    MyLifeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = appCanvas(), contentColor = appInk()) {
            if (!state.loggedIn) {
                LoginScreen(state, vm::login, vm::register)
            } else {
                MainShell(state, vm, onRequestHealthConnectPermission = {
                    if (state.vivoHealthAvailable && state.vivoHealthAuthorizationRequired) {
                        vm.requestVivoStepAuthorization()
                    } else {
                        healthPermissionLauncher.launch(vm.healthConnectPermissions())
                    }
                }) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        stepPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainShell(
    state: FitnessState,
    vm: FitnessViewModel,
    onRequestHealthConnectPermission: () -> Unit,
    onRequestStepPermission: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var showExerciseManager by remember { mutableStateOf(false) }
    var showPlanManager by remember { mutableStateOf(false) }
    val titles = listOf("概览", "训练", "统计", "我的")
    val icons = listOf(
        Icons.Outlined.Home,
        Icons.AutoMirrored.Outlined.DirectionsRun,
        Icons.Outlined.BarChart,
        Icons.Outlined.Person
    )

    Scaffold(
        containerColor = appCanvas(),
        topBar = {
            TopAppBar(
                title = { Text(if (showExerciseManager) "动作库" else if (showPlanManager) "训练计划" else titles[tab], fontWeight = FontWeight.Bold) },
                actions = {
                    if (!showExerciseManager && !showPlanManager) {
                        IconButton(onClick = vm::refresh) { Icon(Icons.Outlined.Refresh, "刷新") }
                    }
                }
            )
        },
        bottomBar = {
            if (!showExerciseManager && !showPlanManager) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    titles.forEachIndexed { index, title ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(icons[index], title) },
                            label = { Text(title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AnimatedContent(
                targetState = Triple(showExerciseManager, showPlanManager, tab),
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
                label = "main-content"
            ) { (exerciseMgr, planMgr, currentTab) ->
                when {
                    exerciseMgr -> ExerciseManagerScreen(state, vm, onBack = { showExerciseManager = false })
                    planMgr -> PlanManagerScreen(state, vm, onBack = { showPlanManager = false })
                    currentTab == 0 -> HomeScreen(
                        state,
                        vm,
                        onRequestStepPermission,
                        onRequestHealthConnectPermission,
                        onManagePlan = { showPlanManager = true }
                    )
                    currentTab == 1 -> WorkoutScreen(state, vm, onManagePlan = { showPlanManager = true })
                    currentTab == 2 -> StatsScreen(state, vm)
                    else -> ProfileScreen(
                        state,
                        vm,
                        onManageExercises = { showExerciseManager = true },
                        onManagePlan = { showPlanManager = true },
                        onShareApp = { AppShare.shareApk(context) }
                    )
                }
            }
            if (state.loading) {
                LinearProgressIndicator(modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth(), color = appLeaf())
            }
            state.error?.let { message -> ErrorBanner(message, vm::clearError) }
        }
    }
}
