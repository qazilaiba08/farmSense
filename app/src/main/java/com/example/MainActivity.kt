package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditLocationAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppLanguage
import com.example.ui.screens.PlannerScreen
import com.example.ui.screens.ThresholdsScreen
import com.example.ui.screens.WeeklyPlanScreen
import com.example.ui.theme.FarmSenseTheme
import com.example.ui.viewmodel.FarmSenseViewModel
import com.example.ui.viewmodel.FarmTab

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch Intent BEFORE any UI or ViewModel creation.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: FarmSenseViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val isUrdu = uiState.settings.language == AppLanguage.URDU

            FarmSenseTheme(isUrdu = isUrdu) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
                ) {
                    FarmSenseApp(
                        viewModel = viewModel,
                        uiState = uiState,
                    )
                }
            }
        }
    }
}

@Composable
private fun FarmSenseApp(
    viewModel: FarmSenseViewModel,
    uiState: com.example.ui.viewmodel.FarmSenseUiState,
) {
    val lang = uiState.settings.language
    val samples = viewModel.availableSamples()

    if (uiState.activeTab != FarmTab.PLANNER) {
        BackHandler {
            viewModel.selectTab(FarmTab.PLANNER)
        }
    }

    val navItems = listOf(
        Triple(
            FarmTab.PLANNER,
            if (lang == AppLanguage.URDU) "سیٹ اپ" else "Setup",
            Icons.Outlined.EditLocationAlt to Icons.Filled.EditLocationAlt,
        ),
        Triple(
            FarmTab.WEEKLY_PLAN,
            if (lang == AppLanguage.URDU) "منصوبہ" else "Week Plan",
            Icons.Outlined.CalendarMonth to Icons.Filled.CalendarMonth,
        ),
        Triple(
            FarmTab.RULES,
            if (lang == AppLanguage.URDU) "اصول" else "Rules",
            Icons.Outlined.Tune to Icons.Filled.Tune,
        ),
    )

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.second else icons.first,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        ActiveTabContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            samples = samples,
                        )
                    }
                }
            }
        } else {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ) {
                        navItems.forEach { (tab, label, icons) ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) icons.second else icons.first,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    ActiveTabContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        samples = samples,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    uiState: com.example.ui.viewmodel.FarmSenseUiState,
    viewModel: FarmSenseViewModel,
    samples: List<com.example.data.SampleScenario>,
) {
    when (uiState.activeTab) {
        FarmTab.PLANNER -> PlannerScreen(
            uiState = uiState,
            samples = samples,
            onLanguageChange = viewModel::setLanguage,
            onPlaceQueryChange = viewModel::updatePlaceQuery,
            onSearchPlaces = viewModel::searchPlaces,
            onConfirmPlace = viewModel::confirmPlace,
            onClearPlace = viewModel::clearConfirmedPlace,
            onCropSelect = viewModel::selectCrop,
            onSowingDateSelect = viewModel::selectSowingDate,
            onIrrigationSelect = viewModel::selectIrrigationType,
            onBuildLivePlan = viewModel::buildLivePlan,
            onLoadSample = viewModel::loadSampleScenario,
        )

        FarmTab.WEEKLY_PLAN -> WeeklyPlanScreen(
            uiState = uiState,
            defaultSample = samples.first(),
            onRetryAi = viewModel::retryAiExplanation,
            onGoToPlanner = { viewModel.selectTab(FarmTab.PLANNER) },
            onLoadSample = viewModel::loadSampleScenario,
        )

        FarmTab.RULES -> ThresholdsScreen(
            language = uiState.settings.language,
            onResetSettings = viewModel::resetSettings,
        )
    }
}
