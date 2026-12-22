package com.nadinee.interactivechristmasornament

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nadinee.interactivechristmasornament.data.OrnamentRepository
import com.nadinee.interactivechristmasornament.model.AppScreen
import com.nadinee.interactivechristmasornament.ui.MyOrnamentsScreen
import com.nadinee.interactivechristmasornament.ui.StudioScreen
import com.nadinee.interactivechristmasornament.ui.StudioViewModel
import com.nadinee.interactivechristmasornament.ui.theme.OrnamentStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            val repository = remember { OrnamentRepository.create(applicationContext) }
            val studioViewModel: StudioViewModel = viewModel(
                factory = StudioViewModel.Factory(repository)
            )
            OrnamentStudioTheme {
                OrnamentStudioApp(viewModel = studioViewModel)
            }
        }
    }
}

@Composable
private fun OrnamentStudioApp(viewModel: StudioViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpanded = maxWidth >= 840.dp

            if (isExpanded) {
                Row(modifier = Modifier.fillMaxSize()) {
                    StudioScreen(
                        uiState = uiState,
                        showCollectionButton = false,
                        onNavigateToCollection = {},
                        onToggleSnow = viewModel::toggleSnow,
                        onSelectTab = viewModel::selectTab,
                        onSelectShape = viewModel::updateShape,
                        onSelectColor = viewModel::updateColor,
                        onSelectFinish = viewModel::updateFinish,
                        onSelectPattern = viewModel::updatePattern,
                        onSelectDecoration = viewModel::updateDecoration,
                        onRandomize = viewModel::randomize,
                        onReset = viewModel::reset,
                        onOpenSaveDialog = viewModel::openSaveDialog,
                        onDismissSaveDialog = viewModel::dismissSaveDialog,
                        onConfirmSave = viewModel::saveOrnament,
                        onOpenPresets = viewModel::openPresetsSheet,
                        onDismissPresets = viewModel::dismissPresetsSheet,
                        onApplyPreset = viewModel::applyPreset,
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    MyOrnamentsScreen(
                        ornaments = uiState.savedOrnaments,
                        lastDeleted = uiState.lastDeleted,
                        showBackButton = false,
                        onBack = {},
                        onOpenOrnament = viewModel::openOrnament,
                        onDeleteOrnament = viewModel::deleteOrnament,
                        onUndoDelete = viewModel::undoDelete,
                        onClearLastDeleted = viewModel::clearLastDeleted,
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                    )
                }
            } else {
                BackHandler(enabled = uiState.currentScreen == AppScreen.MY_ORNAMENTS) {
                    viewModel.navigateToStudio()
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = uiState.currentScreen,
                        transitionSpec = {
                            if (targetState == AppScreen.MY_ORNAMENTS) {
                                (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                                        (slideOutHorizontally { -it / 4 } + fadeOut())
                            } else {
                                (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                                        (slideOutHorizontally { it / 4 } + fadeOut())
                            }
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 560.dp),
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            AppScreen.STUDIO -> {
                                StudioScreen(
                                    uiState = uiState,
                                    showCollectionButton = true,
                                    onNavigateToCollection = viewModel::navigateToCollection,
                                    onToggleSnow = viewModel::toggleSnow,
                                    onSelectTab = viewModel::selectTab,
                                    onSelectShape = viewModel::updateShape,
                                    onSelectColor = viewModel::updateColor,
                                    onSelectFinish = viewModel::updateFinish,
                                    onSelectPattern = viewModel::updatePattern,
                                    onSelectDecoration = viewModel::updateDecoration,
                                    onRandomize = viewModel::randomize,
                                    onReset = viewModel::reset,
                                    onOpenSaveDialog = viewModel::openSaveDialog,
                                    onDismissSaveDialog = viewModel::dismissSaveDialog,
                                    onConfirmSave = viewModel::saveOrnament,
                                    onOpenPresets = viewModel::openPresetsSheet,
                                    onDismissPresets = viewModel::dismissPresetsSheet,
                                    onApplyPreset = viewModel::applyPreset
                                )
                            }
                            AppScreen.MY_ORNAMENTS -> {
                                MyOrnamentsScreen(
                                    ornaments = uiState.savedOrnaments,
                                    lastDeleted = uiState.lastDeleted,
                                    showBackButton = true,
                                    onBack = viewModel::navigateToStudio,
                                    onOpenOrnament = viewModel::openOrnament,
                                    onDeleteOrnament = viewModel::deleteOrnament,
                                    onUndoDelete = viewModel::undoDelete,
                                    onClearLastDeleted = viewModel::clearLastDeleted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
