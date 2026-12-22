package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.ScatterPlot
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterTiltShift
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.LinearScale
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.ai.ActiveScreenContext
import com.example.core.data.LabRoute
import com.example.core.localization.AppLanguage
import com.example.core.localization.UiStrings
import com.example.core.localization.tr
import com.example.core.localization.trFmt
import com.example.ui.AppUiState
import com.example.ui.MainViewModel
import com.example.ui.components.ForgeCard
import com.example.ui.components.ForgeTopBar
import com.example.ui.components.HorizontalOptionRow
import com.example.ui.components.SelectablePill
import com.example.ui.labs.ActivationsGradLab
import com.example.ui.labs.AutogradLab
import com.example.ui.labs.BayesUpdaterLab
import com.example.ui.labs.BiasVarianceCurveLab
import com.example.ui.labs.ChallengesScreen
import com.example.ui.labs.ClassificationLab
import com.example.ui.labs.CltSimulatorLab
import com.example.ui.labs.CnnLab
import com.example.ui.labs.ConfidenceIntervalLab
import com.example.ui.labs.DatasetExplorerLab
import com.example.ui.labs.DiagnosticsLab
import com.example.ui.labs.EigenGeometryLab
import com.example.ui.labs.EmbeddingsLab
import com.example.ui.labs.EnsembleVotingLab
import com.example.ui.labs.ExplainableAILab
import com.example.ui.labs.FeatureEngineeringLab
import com.example.ui.labs.FunctionsLab
import com.example.ui.labs.GradientDescentLab
import com.example.ui.labs.HypothesisTestLab
import com.example.ui.labs.KMeansStepLab
import com.example.ui.labs.LinearSystems2DLab
import com.example.ui.labs.MatrixAndSystemsLab
import com.example.ui.labs.NeuralNetLab
import com.example.ui.labs.OptimizersCompareLab
import com.example.ui.labs.PartialsContourLab
import com.example.ui.labs.PcaLab
import com.example.ui.labs.PolynomialExplorerLab
import com.example.ui.labs.PosEncodingLab
import com.example.ui.labs.ProjectStudioScreen
import com.example.ui.labs.RegressionLab
import com.example.ui.labs.RegularizationLab
import com.example.ui.labs.ReinforcementLearningLab
import com.example.ui.labs.SoftmaxTempLab
import com.example.ui.labs.StatsDistributionsLab
import com.example.ui.labs.SvmMarginLab
import com.example.ui.labs.TaylorSeriesLab
import com.example.ui.labs.TransformAndEigenLab
import com.example.ui.labs.TransformerLab
import com.example.ui.labs.UnitCircleLab
import com.example.ui.labs.VectorLab
import com.example.ui.labs.VectorProjectionLab

private fun LabRoute.icon(): ImageVector = when (this) {
    LabRoute.FUNCTIONS -> Icons.Default.Functions
    LabRoute.VECTORS -> Icons.Default.AutoGraph
    LabRoute.MATRICES -> Icons.Default.GridOn
    LabRoute.TRANSFORMS -> Icons.Default.Transform
    LabRoute.CALCULUS -> Icons.Default.Timeline
    LabRoute.STATS -> Icons.Default.BarChart
    LabRoute.ML_REGRESSION -> Icons.Default.Insights
    LabRoute.ML_CLASSIFY -> Icons.Default.ScatterPlot
    LabRoute.NEURAL_NET -> Icons.Default.Hub
    LabRoute.DATASETS -> Icons.Default.TableChart
    LabRoute.CNN -> Icons.Default.Layers
    LabRoute.TRANSFORMERS -> Icons.Default.AutoAwesome
    LabRoute.EMBEDDINGS -> Icons.Default.Psychology
    LabRoute.PROJECT_STUDIO -> Icons.Default.Science
    LabRoute.DIAGNOSTICS -> Icons.Default.Analytics
    LabRoute.FEATURE_ENG -> Icons.Default.Build
    LabRoute.REINFORCEMENT -> Icons.Default.Gamepad
    LabRoute.EXPLAINABLE_AI -> Icons.Default.Visibility
    LabRoute.PCA_DIM -> Icons.Default.Compress
    LabRoute.CHALLENGES -> Icons.Default.EmojiEvents
    LabRoute.COMPLEX_UNIT_CIRCLE -> Icons.Default.Radar
    LabRoute.POLYNOMIAL_FIT -> Icons.Default.ShowChart
    LabRoute.VECTOR_PROJECTION -> Icons.Default.Explore
    LabRoute.MATRIX_DECOMPOSITION -> Icons.Default.FilterTiltShift
    LabRoute.SYSTEMS_SOLVER -> Icons.Default.CompareArrows
    LabRoute.TAYLOR_APPROX -> Icons.Default.GraphicEq
    LabRoute.PARTIALS_CONTOUR -> Icons.Default.Map
    LabRoute.OPTIMIZERS_COMPARE -> Icons.Default.Speed
    LabRoute.BAYES_UPDATING -> Icons.Default.Tune
    LabRoute.CLT_SIMULATOR -> Icons.Default.BarChart
    LabRoute.HYPOTHESIS_TEST -> Icons.Default.Analytics
    LabRoute.CONFIDENCE_INTERVAL -> Icons.Default.LinearScale
    LabRoute.REGULARIZATION -> Icons.Default.FilterTiltShift
    LabRoute.OVERFITTING_CURVE -> Icons.Default.ShowChart
    LabRoute.SVM_MARGIN -> Icons.Default.CompareArrows
    LabRoute.ENSEMBLE_VOTING -> Icons.Default.Hub
    LabRoute.CLUSTERING_COMPARE -> Icons.Default.ScatterPlot
    LabRoute.ACTIVATIONS_GRAD -> Icons.Default.Timeline
    LabRoute.SOFTMAX_TEMP -> Icons.Default.Tune
    LabRoute.POS_ENCODING -> Icons.Default.GridOn
    LabRoute.AUTOGRAD_GRAPH -> Icons.Default.Hub
}

private fun LabRoute.category(): Int = when (this) {
    LabRoute.FUNCTIONS, LabRoute.VECTORS, LabRoute.MATRICES, LabRoute.TRANSFORMS, LabRoute.CALCULUS, LabRoute.STATS,
    LabRoute.COMPLEX_UNIT_CIRCLE, LabRoute.POLYNOMIAL_FIT, LabRoute.VECTOR_PROJECTION, LabRoute.MATRIX_DECOMPOSITION,
    LabRoute.SYSTEMS_SOLVER, LabRoute.TAYLOR_APPROX, LabRoute.PARTIALS_CONTOUR, LabRoute.BAYES_UPDATING,
    LabRoute.CLT_SIMULATOR, LabRoute.HYPOTHESIS_TEST, LabRoute.CONFIDENCE_INTERVAL -> 1 // Math & Stats
    LabRoute.ML_REGRESSION, LabRoute.ML_CLASSIFY, LabRoute.DATASETS, LabRoute.PROJECT_STUDIO, LabRoute.DIAGNOSTICS,
    LabRoute.FEATURE_ENG, LabRoute.PCA_DIM, LabRoute.EXPLAINABLE_AI, LabRoute.OPTIMIZERS_COMPARE,
    LabRoute.REGULARIZATION, LabRoute.OVERFITTING_CURVE, LabRoute.SVM_MARGIN, LabRoute.ENSEMBLE_VOTING,
    LabRoute.CLUSTERING_COMPARE -> 2 // Practical ML
    LabRoute.NEURAL_NET, LabRoute.CNN, LabRoute.TRANSFORMERS, LabRoute.EMBEDDINGS, LabRoute.REINFORCEMENT,
    LabRoute.ACTIVATIONS_GRAD, LabRoute.SOFTMAX_TEMP, LabRoute.POS_ENCODING, LabRoute.AUTOGRAD_GRAPH -> 3 // Modern AI & RL
    LabRoute.CHALLENGES -> 4 // Challenges
}

private fun LabRoute.categoryLabel(lang: AppLanguage): String = when (category()) {
    1 -> tr(lang, "Math Core", "Matematica")
    2 -> tr(lang, "Practical ML", "ML Pratico")
    3 -> tr(lang, "Modern AI", "IA Moderna")
    else -> tr(lang, "Challenges", "Sfide")
}

@Composable
fun LabsHubScreen(
    language: AppLanguage,
    onOpenLab: (LabRoute) -> Unit,
    onLanguageClick: () -> Unit
) {
    var cat by remember { mutableIntStateOf(0) }
    var search by remember { mutableStateOf("") }
    val filtered = remember(cat, search, language) {
        val q = search.trim().lowercase()
        LabRoute.entries.filter { lab ->
            (cat == 0 || lab.category() == cat) &&
                (q.isEmpty() || lab.title.get(language).lowercase().contains(q) || lab.subtitle.get(language).lowercase().contains(q))
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = UiStrings.exploreLabs(language),
            subtitle = trFmt(language, "{0} interactive offline laboratories", "{0} laboratori interattivi offline", LabRoute.entries.size),
            language = language,
            onLanguageClick = onLanguageClick
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(UiStrings.search(language)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("labs_search_input")
        )
        HorizontalOptionRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp)) {
            SelectablePill(tr(language, "All", "Tutti"), cat == 0, { cat = 0 })
            SelectablePill(tr(language, "Math Core", "Matematica"), cat == 1, { cat = 1 })
            SelectablePill(tr(language, "Practical ML", "ML Pratico"), cat == 2, { cat = 2 })
            SelectablePill(tr(language, "Modern AI", "IA Moderna"), cat == 3, { cat = 3 })
            SelectablePill(tr(language, "Challenges", "Sfide"), cat == 4, { cat = 4 })
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp + com.example.ui.components.LocalFloatingNavExtraBottom.current),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filtered, key = { it.id }) { lab ->
                ForgeCard(onClick = { onOpenLab(lab) }, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ) {
                            Box(
                                modifier = Modifier.size(44.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    lab.icon(),
                                    contentDescription = lab.title.get(language),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                lab.categoryLabel(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                lab.title.get(language),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                lab.subtitle.get(language),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LabHostScreen(
    route: LabRoute,
    state: AppUiState,
    vm: MainViewModel,
    language: AppLanguage,
    reducedMotion: Boolean,
    onBack: () -> Unit,
    onLanguageClick: () -> Unit,
    onUpdateLiveContext: (ActiveScreenContext.LabContext) -> Unit = {},
    onAskTutor: () -> Unit = {}
) {
    LaunchedEffect(route, language) {
        onUpdateLiveContext(
            ActiveScreenContext.LabContext(
                labId = route.id,
                title = route.title.get(language),
                parametersSummary = route.subtitle.get(language),
                outputsSummary = ""
            )
        )
    }

    val reportLive: (String, String) -> Unit = remember(route, language, onUpdateLiveContext) {
        { params, outputs ->
            onUpdateLiveContext(
                ActiveScreenContext.LabContext(
                    labId = route.id,
                    title = route.title.get(language),
                    parametersSummary = params,
                    outputsSummary = outputs
                )
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ForgeTopBar(
            title = route.title.get(language),
            subtitle = route.subtitle.get(language),
            onBack = onBack,
            language = language,
            onLanguageClick = onLanguageClick,
            actions = {
                IconButton(
                    onClick = onAskTutor,
                    modifier = Modifier.testTag("lab_ai_tutor_btn")
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = tr(language, "Ask AI Tutor about this lab", "Chiedi al Tutor IA su questo laboratorio"),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )
        when (route) {
            LabRoute.FUNCTIONS -> FunctionsLab(language, reportLive)
            LabRoute.VECTORS -> VectorLab(language, reportLive)
            LabRoute.MATRICES -> MatrixAndSystemsLab(language, reportLive)
            LabRoute.TRANSFORMS -> TransformAndEigenLab(language, reducedMotion, reportLive)
            LabRoute.CALCULUS -> GradientDescentLab(language, reportLive)
            LabRoute.STATS -> StatsDistributionsLab(language, reportLive)
            LabRoute.ML_REGRESSION -> RegressionLab(language, reportLive)
            LabRoute.ML_CLASSIFY -> ClassificationLab(language, reportLive)
            LabRoute.NEURAL_NET -> NeuralNetLab(language)
            LabRoute.DATASETS -> DatasetExplorerLab(language)
            LabRoute.CNN -> CnnLab(language)
            LabRoute.TRANSFORMERS -> TransformerLab(language)
            LabRoute.EMBEDDINGS -> EmbeddingsLab(language)
            LabRoute.PROJECT_STUDIO -> ProjectStudioScreen(state, vm, language)
            LabRoute.DIAGNOSTICS -> DiagnosticsLab(language)
            LabRoute.FEATURE_ENG -> FeatureEngineeringLab(language)
            LabRoute.REINFORCEMENT -> ReinforcementLearningLab(language)
            LabRoute.EXPLAINABLE_AI -> ExplainableAILab(language)
            LabRoute.PCA_DIM -> PcaLab(language)
            LabRoute.CHALLENGES -> ChallengesScreen(state, vm::recordChallengeResult, language)
            LabRoute.COMPLEX_UNIT_CIRCLE -> UnitCircleLab(language, reportLive)
            LabRoute.POLYNOMIAL_FIT -> PolynomialExplorerLab(language, reportLive)
            LabRoute.VECTOR_PROJECTION -> VectorProjectionLab(language, reportLive)
            LabRoute.MATRIX_DECOMPOSITION -> EigenGeometryLab(language, reportLive)
            LabRoute.SYSTEMS_SOLVER -> LinearSystems2DLab(language, reportLive)
            LabRoute.TAYLOR_APPROX -> TaylorSeriesLab(language, reportLive)
            LabRoute.PARTIALS_CONTOUR -> PartialsContourLab(language, reportLive)
            LabRoute.OPTIMIZERS_COMPARE -> OptimizersCompareLab(language, reportLive)
            LabRoute.BAYES_UPDATING -> BayesUpdaterLab(language, reportLive)
            LabRoute.CLT_SIMULATOR -> CltSimulatorLab(language, reportLive)
            LabRoute.HYPOTHESIS_TEST -> HypothesisTestLab(language, reportLive)
            LabRoute.CONFIDENCE_INTERVAL -> ConfidenceIntervalLab(language, reportLive)
            LabRoute.REGULARIZATION -> RegularizationLab(language, reportLive)
            LabRoute.OVERFITTING_CURVE -> BiasVarianceCurveLab(language, reportLive)
            LabRoute.SVM_MARGIN -> SvmMarginLab(language, reportLive)
            LabRoute.ENSEMBLE_VOTING -> EnsembleVotingLab(language, reportLive)
            LabRoute.CLUSTERING_COMPARE -> KMeansStepLab(language, reportLive)
            LabRoute.ACTIVATIONS_GRAD -> ActivationsGradLab(language, reportLive)
            LabRoute.SOFTMAX_TEMP -> SoftmaxTempLab(language, reportLive)
            LabRoute.POS_ENCODING -> PosEncodingLab(language, reportLive)
            LabRoute.AUTOGRAD_GRAPH -> AutogradLab(language) { summary -> reportLive("Autograd DAG", summary) }
        }
    }
}
