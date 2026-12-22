package com.example.core.data

import com.example.core.localization.LText
import kotlin.math.abs
import kotlin.math.exp

data class DiagnosticProbe(
    val id: String,
    val label: LText,
    val isInformative: Boolean,
    val findingOutput: LText
)

data class DiagnosticIntervention(
    val id: String,
    val label: LText,
    val categoryTag: String,
    val isValidFix: Boolean,
    val isOptimal: Boolean,
    val resultMetricPrimary: Double,
    val resultMetricSecondary: Double,
    val simulatedCurveA: List<Float>, // e.g., train loss / precision
    val simulatedCurveB: List<Float>, // e.g., val loss / recall
    val explanation: LText,
    val tradeOffNote: LText
)

data class DiagnosticMission(
    val id: String,
    val title: LText,
    val domainTag: LText,
    val difficulty: Difficulty,
    val topicId: String,
    val scenario: LText,
    val metricPrimaryLabel: String,
    val initialPrimary: Double,
    val targetPrimaryDescription: String,
    val metricSecondaryLabel: String,
    val initialSecondary: Double,
    val initialCurveA: List<Float>,
    val initialCurveB: List<Float>,
    val curveALabel: String,
    val curveBLabel: String,
    val probes: List<DiagnosticProbe>,
    val interventions: List<DiagnosticIntervention>,
    val rootCauseOptions: List<LText>,
    val correctRootCauseIndex: Int,
    val relatedLessonId: String,
    val linkedLab: LabRoute,
    val relatedBugHuntId: String? = null
)

object DiagnosticMissionsEngine {

    val allMissions: List<DiagnosticMission> = listOf(
        DiagnosticMission(
            id = "dm01",
            title = LText("99% Train, 58% Validation Collapse", "Collasso da 99% Train a 58% Validation"),
            domainTag = LText("Generalization", "Generalizzazione"),
            difficulty = Difficulty.BEGINNER,
            topicId = "overfitting",
            scenario = LText(
                "You trained a degree-11 polynomial classifier on 140 noisy sensor readings. Training accuracy hits 99.1%, yet held-out validation accuracy collapses to 58.2%.",
                "Hai addestrato un classificatore polinomiale di grado 11 su 140 campioni rumorosi: 99,1% in train ma 58,2% in validazione."
            ),
            metricPrimaryLabel = "Val Acc",
            initialPrimary = 0.582,
            targetPrimaryDescription = "Target: Val Acc ≥ 0.85 without exploding train-val gap",
            metricSecondaryLabel = "Train–Val Gap",
            initialSecondary = 0.409,
            initialCurveA = listOf(0.82f, 0.90f, 0.95f, 0.98f, 0.991f),
            initialCurveB = listOf(0.76f, 0.74f, 0.67f, 0.61f, 0.582f),
            curveALabel = "Train Acc",
            curveBLabel = "Val Acc",
            probes = listOf(
                DiagnosticProbe("dm01_p1", LText("Compare Learning Curves (Train vs Val)", "Confronta Curve Train vs Val"), true, LText("Train climbed steadily to 99%, while Validation peaked at epoch 2 (0.74) then fell to 0.58 — textbook variance/overfitting!", "Train sale al 99% mentre Val crolla al 58%: classico overfitting!")),
                DiagnosticProbe("dm01_p2", LText("Inspect Weight Magnitudes ||w||", "Ispeziona Norma Pesi ||w||"), true, LText("High-degree polynomial weights reached ±18,400 — oscillating wildly between training samples.", "I pesi raggiungono ±18.400 oscillando tra i punti.")),
                DiagnosticProbe("dm01_p3", LText("Check UTF-8 CSV Header Encoding", "Controlla Codifica Header CSV"), false, LText("All feature columns parse cleanly as finite float64 numbers.", "Le colonne sono float64 valide."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm01_i1", LText("Lower Complexity to Degree 3 + L2 Ridge (λ=1.0)", "Riduci a Grado 3 + Ridge L2 (λ=1.0)"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.892, resultMetricSecondary = 0.024,
                    simulatedCurveA = listOf(0.79f, 0.86f, 0.89f, 0.91f, 0.916f),
                    simulatedCurveB = listOf(0.78f, 0.85f, 0.88f, 0.89f, 0.892f),
                    explanation = LText("Cutting excess polynomial degrees and penalizing weight growth aligns train (91.6%) and validation (89.2%) smoothly.", "Ridurre il grado e aggiungere penalità L2 elimina le oscillazioni."),
                    tradeOffNote = LText("Best balance: small bias rise drops variance dramatically.", "Ottimo compromesso bias-varianza.")
                ),
                DiagnosticIntervention(
                    "dm01_i2", LText("Keep Degree 11 + Add Strong L2 Decay (λ=50.0) & Early Stop", "Mantieni Grado 11 + Forte L2 (λ=50.0) e Early Stop"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.858, resultMetricSecondary = 0.045,
                    simulatedCurveA = listOf(0.77f, 0.84f, 0.88f, 0.90f, 0.903f),
                    simulatedCurveB = listOf(0.76f, 0.82f, 0.85f, 0.86f, 0.858f),
                    explanation = LText("Strong L2 shrinkage suppresses wild higher-order coefficients and achieves 85.8% validation accuracy.", "La forte regolarizzazione L2 contiene i coefficienti portando la val a 85,8%."),
                    tradeOffNote = LText("Valid fix, though carrying unused degree-11 features adds compute cost and slightly larger gap (4.5%).", "Valido ma computazionalmente più pesante.")
                ),
                DiagnosticIntervention(
                    "dm01_i3", LText("Increase Polynomial Degree from 11 to 18", "Aumenta Grado Polinomiale da 11 a 18"), "Worsens Variance",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.44, resultMetricSecondary = 0.56,
                    simulatedCurveA = listOf(0.88f, 0.95f, 0.99f, 1.0f, 1.0f),
                    simulatedCurveB = listOf(0.65f, 0.55f, 0.49f, 0.46f, 0.44f),
                    explanation = LText("Adding more degrees gives the model even more room to memorize noise — validation worsens to 44%!", "Aumentare il grado peggiora ancora di più la varianza."),
                    tradeOffNote = LText("Never raise capacity when train–val gap is already massive.", "Mai aumentare la capacità con overfitting evidente.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Overfitting / High Variance (model memorized sample noise)", "Overfitting / Alta Varianza (ha memorizzato il rumore)"),
                LText("Underfitting / High Bias (model too simple)", "Underfitting / Alto Bias"),
                LText("Floating-point log(0) instability", "Instabilità numerica log(0)")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "mld_overfitting",
            linkedLab = LabRoute.OVERFITTING_CURVE
        ),
        DiagnosticMission(
            id = "dm02",
            title = LText("98% Cross-Val Fails in Production", "98% in Cross-Val Crolla in Produzione"),
            domainTag = LText("Data Integrity", "Integrità Dati"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "overfitting",
            scenario = LText(
                "A hospital readmission predictor achieves 0.985 ROC-AUC in 5-fold CV, yet fails at 0.610 ROC-AUC when deployed to new patients.",
                "Un modello di riammissione ospedaliera ottiene 0,985 AUC in CV ma crolla a 0,610 sui nuovi pazienti."
            ),
            metricPrimaryLabel = "Prod AUC",
            initialPrimary = 0.610,
            targetPrimaryDescription = "Target: Honest CV matches Production AUC ≥ 0.82",
            metricSecondaryLabel = "CV–Prod Gap",
            initialSecondary = 0.375,
            initialCurveA = listOf(0.96f, 0.98f, 0.985f, 0.985f),
            initialCurveB = listOf(0.60f, 0.61f, 0.615f, 0.610f),
            curveALabel = "Reported CV",
            curveBLabel = "Live Prod",
            probes = listOf(
                DiagnosticProbe("dm02_p1", LText("Audit Feature Importance & Names", "Controlla Feature Importance"), true, LText("Top feature (importance 0.84!) is `discharge_bill_code`—assigned ONLY AFTER readmission outcome is already known!", "La feature principale è `discharge_bill_code`, generata DOPO l'evento!")),
                DiagnosticProbe("dm02_p2", LText("Inspect Preprocessing Pipeline Order", "Controlla Ordine Preprocessing"), true, LText("StandardScaler was fit on the combined full dataset BEFORE K-fold splitting!", "StandardScaler è stato addestrato prima dello split K-fold!")),
                DiagnosticProbe("dm02_p3", LText("Check ReLU vs GELU Speed", "Confronta Velocità ReLU vs GELU"), false, LText("Activation choice has <0.005 impact and does not explain a 0.375 AUC drop.", "Le attivazioni non spiegano un divario di 0,375 AUC."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm02_i1", LText("Drop Post-Outcome Column + Fit Scaler Inside Each Fold", "Rimuovi Colonna Post-Evento + Fit Scaler Dentro Ogni Fold"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.842, resultMetricSecondary = 0.012,
                    simulatedCurveA = listOf(0.81f, 0.83f, 0.85f, 0.854f),
                    simulatedCurveB = listOf(0.80f, 0.82f, 0.84f, 0.842f),
                    explanation = LText("Removing the leaky target-correlated column and moving preprocessing inside CV restores honest alignment between CV (0.854) and production (0.842)!", "Rimuovere la feature futura e mettere lo scaling nei fold allinea CV e produzione."),
                    tradeOffNote = LText("Honest validation drops slightly from fake 0.985 to real 0.854, while live production jumps +0.232!", "La CV scende dal falso 0.985 al reale 0.854 ma in produzione sale a 0.842.")
                ),
                DiagnosticIntervention(
                    "dm02_i2", LText("Increase K-Fold Splits from 5 to 10 Without Removing Features", "Aumenta Split K-Fold da 5 a 10 Senza Toccare Feature"), "Doesn't Fix Leak",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.610, resultMetricSecondary = 0.378,
                    simulatedCurveA = listOf(0.97f, 0.985f, 0.988f, 0.988f),
                    simulatedCurveB = listOf(0.60f, 0.61f, 0.61f, 0.61f),
                    explanation = LText("10-fold CV still leaks future discharge codes into every validation fold; live accuracy stays broken at 0.61!", "Anche 10-fold mantiene la feature futura, restando a 0.610 in produzione."),
                    tradeOffNote = LText("More folds cannot fix temporal/target leakage.", "Più fold non risolvono il leakage.")
                ),
                DiagnosticIntervention(
                    "dm02_i3", LText("Train a Deeper XGBoost Ensemble", "Usa XGBoost Più Profondo"), "Exploits Leak Worse",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.59, resultMetricSecondary = 0.40,
                    simulatedCurveA = listOf(0.98f, 0.99f, 0.992f, 0.994f),
                    simulatedCurveB = listOf(0.58f, 0.59f, 0.59f, 0.59f),
                    explanation = LText("Stronger tree splits exploit the leaked column even more aggressively while still failing in live inference.", "Modelli più potenti sfruttano ancora di più il leakage."),
                    tradeOffNote = LText("Fix data pipeline before tuning model capacity.", "Correggi i dati prima dei modelli.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Target & Preprocessing Data Leakage", "Data Leakage di Target e Preprocessing"),
                LText("Vanishing Sigmoid Gradients", "Vanishing Gradient Sigmoide"),
                LText("Gradient Descent Learning Rate Too Small", "Learning Rate Troppo Basso")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_cross_validation",
            linkedLab = LabRoute.DIAGNOSTICS,
            relatedBugHuntId = "bh03"
        ),
        DiagnosticMission(
            id = "dm03",
            title = LText("Flat Line Missing Curved Signal", "Modello Troppo Rigido sul Segnale Curvo"),
            domainTag = LText("Model Capacity", "Capacità Modello"),
            difficulty = Difficulty.BEGINNER,
            topicId = "underfitting",
            scenario = LText(
                "Predicting engine efficiency from temperature follows a curved parabola, yet your pure linear regression gets Train R² = 0.24 and Val R² = 0.21.",
                "L'efficienza termica segue una parabola ma la regressione lineare pura ottiene Train R² = 0,24 e Val R² = 0,21."
            ),
            metricPrimaryLabel = "Val R²",
            initialPrimary = 0.21,
            targetPrimaryDescription = "Target: Val R² ≥ 0.88",
            metricSecondaryLabel = "Train R²",
            initialSecondary = 0.24,
            initialCurveA = listOf(0.18f, 0.21f, 0.23f, 0.24f),
            initialCurveB = listOf(0.17f, 0.19f, 0.20f, 0.21f),
            curveALabel = "Train R²",
            curveBLabel = "Val R²",
            probes = listOf(
                DiagnosticProbe("dm03_p1", LText("Plot Residuals vs Feature x", "Grafico Residui vs Feature x"), true, LText("Residuals show a clean U-shape (+, −, +): the straight line systematically misses quadratic curvature!", "I residui formano una U netta: manca il termine quadratico.")),
                DiagnosticProbe("dm03_p2", LText("Check Both Train & Val Error Together", "Confronta Errore Train e Val"), true, LText("Both Train (0.24) and Val (0.21) R² are equally bad — low variance, high bias!", "Entrambi bassi: classico bias alto (underfitting)."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm03_i1", LText("Add Polynomial x² Feature (Degree 2)", "Aggiungi Feature Quadratica x²"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.935, resultMetricSecondary = 0.941,
                    simulatedCurveA = listOf(0.55f, 0.78f, 0.91f, 0.941f),
                    simulatedCurveB = listOf(0.54f, 0.77f, 0.90f, 0.935f),
                    explanation = LText("Including x² lets linear regression fit the exact parabolic relationship cleanly!", "Aggiungere x² permette al modello di catturare la parabola con R² = 0,935."),
                    tradeOffNote = LText("Minimal +1 parameter keeps interpretability while solving bias completely.", "Un solo parametro extra e piena interpretabilità.")
                ),
                DiagnosticIntervention(
                    "dm03_i2", LText("Switch to 2-Layer ReLU MLP (hidden=16)", "Passa a MLP ReLU a 2 Strati"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.912, resultMetricSecondary = 0.928,
                    simulatedCurveA = listOf(0.45f, 0.72f, 0.88f, 0.928f),
                    simulatedCurveB = listOf(0.43f, 0.70f, 0.87f, 0.912f),
                    explanation = LText("Nonlinear hidden units approximate the U-curve flexibly and hit 0.912 Val R².", "I neuroni ReLU approssimano bene la curvatura raggiungendo 0,912."),
                    tradeOffNote = LText("Works well, though slightly more parameters and hyperparameters than simple degree-2 polynomial.", "Più parametri rispetto a un semplice x².")
                ),
                DiagnosticIntervention(
                    "dm03_i3", LText("Add Heavy L2 Regularization (λ = 100)", "Aggiungi Forte L2 (λ = 100)"), "Worsens Bias",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.04, resultMetricSecondary = 0.05,
                    simulatedCurveA = listOf(0.15f, 0.10f, 0.07f, 0.05f),
                    simulatedCurveB = listOf(0.14f, 0.09f, 0.06f, 0.04f),
                    explanation = LText("Regularization shrinks capacity even further, flattening the line into a constant mean!", "La regolarizzazione schiaccia ancora di più un modello già troppo semplice."),
                    tradeOffNote = LText("Never regularize harder when suffering underfitting.", "Mai aumentare la penalità in caso di underfitting.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Underfitting / High Bias (model lacks nonlinear capacity)", "Underfitting / Alto Bias (manca capacità non lineare)"),
                LText("Feature Scaling Mismatch", "Scala Feature Sbilanciata"),
                LText("Class Imbalance", "Classi Sbilanciate")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_poly_features",
            linkedLab = LabRoute.POLYNOMIAL_FIT
        ),
        DiagnosticMission(
            id = "dm04",
            title = LText("Loss Explodes to NaN at Epoch 4", "La Loss Esplode a NaN all'Epoca 4"),
            domainTag = LText("Numerical Stability", "Stabilità Numerica"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "softmax",
            scenario = LText(
                "A multi-class classifier prints loss 1.82 -> 3.91 -> NaN. Predictions collapsed after log(0) / exp overflow in custom cross-entropy.",
                "Un classificatore stampa loss 1,82 -> 3,91 -> NaN per overflow di exp() e log(0)."
            ),
            metricPrimaryLabel = "Val Loss",
            initialPrimary = 999.0,
            targetPrimaryDescription = "Target: Finite converging Val Loss ≤ 0.45",
            metricSecondaryLabel = "NaN Batch %",
            initialSecondary = 1.0,
            initialCurveA = listOf(1.8f, 3.9f, 99.0f, 99.0f),
            initialCurveB = listOf(1.9f, 4.2f, 99.0f, 99.0f),
            curveALabel = "Train Loss",
            curveBLabel = "Val Loss",
            probes = listOf(
                DiagnosticProbe("dm04_p1", LText("Inspect Max Logit & Probability Min Values", "Controlla Logit Massimi e Min Prob"), true, LText("Max logit hit +118.4, overflowing exp(118); one clamped probability reached 0.0 -> log(0) = NaN!", "Logit +118 manda in overflow exp() e prob 0.0 produce log(0) = NaN!")),
                DiagnosticProbe("dm04_p2", LText("Verify Dataset Label Counts", "Controlla Conteggio Etichette"), false, LText("All 4 classes have clean integer IDs 0..3.", "Tutte le etichette sono integre."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm04_i1", LText("Use Log-Sum-Exp Shifted Softmax + Clip Probs [1e-12, 1-1e-12]", "Usa Log-Sum-Exp + Clip Prob [1e-12, 1-1e-12]"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.28, resultMetricSecondary = 0.0,
                    simulatedCurveA = listOf(1.45f, 0.85f, 0.42f, 0.24f),
                    simulatedCurveB = listOf(1.48f, 0.89f, 0.45f, 0.28f),
                    explanation = LText("Subtracting max(z) prevents exp overflow and probability clipping eliminates log(0) NaNs completely!", "Sottrarre max(z) e applicare clip elimina sia overflow sia log(0)."),
                    tradeOffNote = LText("Mathematically identical Softmax values with guaranteed float64 safety.", "Valori matematicamente identici e sicuri.")
                ),
                DiagnosticIntervention(
                    "dm04_i2", LText("Raise Learning Rate 10× to Escape NaN Faster", "Alza Learning Rate 10×"), "Crashes Earlier",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 999.0, resultMetricSecondary = 1.0,
                    simulatedCurveA = listOf(99.0f, 99.0f, 99.0f, 99.0f),
                    simulatedCurveB = listOf(99.0f, 99.0f, 99.0f, 99.0f),
                    explanation = LText("Higher learning rate makes logits grow even larger and explodes at epoch 1!", "Un LR più alto fa esplodere i logit già all'epoca 1."),
                    tradeOffNote = LText("Worsens instability immediately.", "Peggiora subito la stabilità.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Floating-point Overflow (exp) & log(0) Underflow", "Overflow di exp() e log(0)"),
                LText("Too Few Training Epochs", "Poche Epoche"),
                LText("Euclidean Distance Axis Bug", "Errore di Asse in Distanza Euclidea")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_multiclass_softmax",
            linkedLab = LabRoute.SOFTMAX_TEMP,
            relatedBugHuntId = "bh05"
        ),
        DiagnosticMission(
            id = "dm05",
            title = LText("KNN Ignores Important Small-Unit Features", "KNN Ignora Feature su Scala Piccola"),
            domainTag = LText("Feature Engineering", "Feature Engineering"),
            difficulty = Difficulty.BEGINNER,
            topicId = "feature_scaling",
            scenario = LText(
                "Credit scoring KNN (K=5) gets only 62% accuracy even though Age (18–75) and Debt Ratio (0.0–1.0) are strong signals alongside Income (20,000–250,000).",
                "KNN (K=5) ottiene solo 62% nonostante Età (18-75) e Debito (0-1) siano informativi quanto il Reddito (20k-250k)."
            ),
            metricPrimaryLabel = "Val Acc",
            initialPrimary = 0.620,
            targetPrimaryDescription = "Target: Val Acc ≥ 0.84",
            metricSecondaryLabel = "Income Distance Share",
            initialSecondary = 0.998,
            initialCurveA = listOf(0.61f, 0.63f, 0.62f, 0.62f),
            initialCurveB = listOf(0.60f, 0.62f, 0.61f, 0.62f),
            curveALabel = "KNN Val Acc",
            curveBLabel = "Scaled Baseline",
            probes = listOf(
                DiagnosticProbe("dm05_p1", LText("Compare Pairwise Distance Contributions per Feature", "Confronta Contributo alla Distanza per Feature"), true, LText("Income differences ~50,000 dominate 99.8% of √(Δincome² + Δage² + Δratio²); Age and Debt Ratio contribute < 0.2%!", "Il reddito domina al 99,8% la distanza euclidea cancellando le altre feature!")),
                DiagnosticProbe("dm05_p2", LText("Count Missing Null Rows", "Conta Valori Mancanti"), false, LText("Zero NaNs found across all 3 columns.", "Zero valori mancanti."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm05_i1", LText("Standardize with Z-Score (fit on train only)", "Standardizza con Z-Score (solo su train)"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.884, resultMetricSecondary = 0.34,
                    simulatedCurveA = listOf(0.79f, 0.84f, 0.87f, 0.884f),
                    simulatedCurveB = listOf(0.78f, 0.83f, 0.86f, 0.884f),
                    explanation = LText("Equalizing every feature to mean=0, std=1 lets Age, Debt Ratio, and Income vote equally in Euclidean distance!", "Portare tutte le feature a media 0 e std 1 ripristina il peso equo nella distanza."),
                    tradeOffNote = LText("Robust even if mild income outliers exist.", "Robusto anche con moderati outlier.")
                ),
                DiagnosticIntervention(
                    "dm05_i2", LText("Apply Min-Max Scaling [0, 1] (fit on train only)", "Applica Min-Max Scaling [0, 1] (solo su train)"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.855, resultMetricSecondary = 0.39,
                    simulatedCurveA = listOf(0.77f, 0.82f, 0.84f, 0.855f),
                    simulatedCurveB = listOf(0.76f, 0.81f, 0.84f, 0.855f),
                    explanation = LText("Mapping features to [0, 1] jumps accuracy to 85.5%!", "Scalare in [0, 1] porta l'accuracy all'85,5%."),
                    tradeOffNote = LText("Valid fix, though an extreme income outlier compresses normal rows toward [0, 0.1].", "Valido, ma più sensibile a un singolo outlier estremo.")
                ),
                DiagnosticIntervention(
                    "dm05_i3", LText("Switch KNN Distance from Euclidean to Squared Euclidean", "Passa a Distanza Euclidea al Quadrato"), "No Effect",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.620, resultMetricSecondary = 0.999,
                    simulatedCurveA = listOf(0.61f, 0.62f, 0.62f, 0.62f),
                    simulatedCurveB = listOf(0.61f, 0.62f, 0.62f, 0.62f),
                    explanation = LText("Squaring keeps the exact same nearest-neighbor order and still lets Income dominate!", "Il quadrato non cambia l'ordine dei vicini né le scale."),
                    tradeOffNote = LText("Fails to normalize units.", "Non normalizza le unità.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Unscaled Heterogeneous Feature Units", "Feature su Scale Eterogenee Non Normalizzate"),
                LText("Decision Threshold Inverted", "Soglia di Decisione Invertita"),
                LText("PCA Mean Offset", "Offset della Media PCA")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_feature_scaling",
            linkedLab = LabRoute.FEATURE_ENG
        ),
        DiagnosticMission(
            id = "dm06",
            title = LText("99.1% Accuracy Catching Zero Fraud", "99,1% Accuracy Con Zero Frodi Rilevate"),
            domainTag = LText("Class Imbalance", "Classi Sbilanciate"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "ml_metrics",
            scenario = LText(
                "Only 0.9% of card payments are fraudulent. Your logistic classifier reports 99.1% test accuracy—yet customer support reports zero blocked frauds!",
                "Solo lo 0,9% dei pagamenti è frode: 99,1% accuracy ma zero frodi bloccate!"
            ),
            metricPrimaryLabel = "Fraud Recall",
            initialPrimary = 0.0,
            targetPrimaryDescription = "Target: Fraud Recall ≥ 0.75 while F1 ≥ 0.65",
            metricSecondaryLabel = "F1 Score",
            initialSecondary = 0.0,
            initialCurveA = listOf(0.991f, 0.991f, 0.991f, 0.991f),
            initialCurveB = listOf(0.0f, 0.0f, 0.0f, 0.0f),
            curveALabel = "Accuracy",
            curveBLabel = "Fraud Recall",
            probes = listOf(
                DiagnosticProbe("dm06_p1", LText("Print Confusion Matrix & Minority Recall", "Stampa Matrice Confusione e Recall"), true, LText("TN=9910, FP=0, FN=90, TP=0! Every sample predicts class 0.", "TN=9910, FP=0, FN=90, TP=0: predice sempre classe 0!")),
                DiagnosticProbe("dm06_p2", LText("Inspect Probability Histogram", "Controlla Istogramma Probabilità"), true, LText("Fraud cases score 0.18–0.44 while legitimate ones score <0.03: separation exists below 0.50!", "Le frodi hanno punteggi 0,18–0,44 mentre i sani <0,03: il segnale c'è sotto 0,50!"))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm06_i1", LText("Apply Class-Weighted Loss (pos_weight = 40) + Threshold 0.35", "Usa Loss Pesata (pos_weight=40) + Soglia 0.35"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.84, resultMetricSecondary = 0.74,
                    simulatedCurveA = listOf(0.96f, 0.97f, 0.975f, 0.98f),
                    simulatedCurveB = listOf(0.45f, 0.68f, 0.79f, 0.84f),
                    explanation = LText("Up-weighting rare positives pushes fraud probabilities sharply upward and recovers 84% Recall with F1 = 0.74!", "Pesare la classe rara porta la Recall all'84% e F1 a 0,74!"),
                    tradeOffNote = LText("Introduces small false-positive rate (1.2%) — worth saving 84% of frauds.", "Piccolo aumento dei falsi allarmi a fronte dell'84% di frodi rilevate.")
                ),
                DiagnosticIntervention(
                    "dm06_i2", LText("Oversample Fraud Cases in Train + Optimize PR-Threshold", "Oversampling Frodi in Train + Ottimizza Soglia PR"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.79, resultMetricSecondary = 0.69,
                    simulatedCurveA = listOf(0.95f, 0.96f, 0.97f, 0.972f),
                    simulatedCurveB = listOf(0.40f, 0.62f, 0.74f, 0.79f),
                    explanation = LText("Oversampling ONLY on training split (never val/test!) boosts Recall to 79% and F1 to 0.69.", "L'oversampling solo su train porta Recall a 79% e F1 a 0,69."),
                    tradeOffNote = LText("Training takes slightly longer; must calibrate probabilities afterward.", "Richiede ricalibrazione delle probabilità.")
                ),
                DiagnosticIntervention(
                    "dm06_i3", LText("Optimize Accuracy Metric Harder for 500 Epochs", "Ottimizza Solo l'Accuracy per 500 Epoche"), "Stuck at 0 Recall",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.0, resultMetricSecondary = 0.0,
                    simulatedCurveA = listOf(0.991f, 0.991f, 0.991f, 0.991f),
                    simulatedCurveB = listOf(0.0f, 0.0f, 0.0f, 0.0f),
                    explanation = LText("Training longer without reweighting or threshold adjustment stays stuck predicting the majority class.", "Senza pesi o soglia resta bloccato sulla classe maggioritaria."),
                    tradeOffNote = LText("Zero fraud detection gain.", "Nessun miglioramento.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Severe Class Imbalance & Accuracy Objective Trap", "Grave Sbilanciamento Classi e Trappola Accuracy"),
                LText("Data Leakage from Test Labels", "Leakage delle Label di Test"),
                LText("Transpose Dimension Mismatch", "Incompatibilità Trasposta")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_roc_pr_curves",
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        DiagnosticMission(
            id = "dm07",
            title = LText("High ROC-AUC, Unusable Decision Threshold", "Ottima ROC-AUC ma Soglia Inutilizzabile"),
            domainTag = LText("Decision Policy", "Politica Decisionale"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "ml_metrics",
            scenario = LText(
                "A spam filter has strong 0.93 ROC-AUC, yet with default threshold t = 0.50, 38% of urgent user emails get sent to Spam (low Precision = 0.34)!",
                "Il filtro spam ha 0,93 ROC-AUC ma con soglia 0,50 sposta nel cestino troppe email legittime (Precision = 0,34)."
            ),
            metricPrimaryLabel = "Precision",
            initialPrimary = 0.34,
            targetPrimaryDescription = "Target: Precision ≥ 0.85 with Recall ≥ 0.72",
            metricSecondaryLabel = "Recall",
            initialSecondary = 0.94,
            initialCurveA = listOf(0.34f, 0.34f, 0.34f, 0.34f),
            initialCurveB = listOf(0.94f, 0.94f, 0.94f, 0.94f),
            curveALabel = "Precision",
            curveBLabel = "Recall",
            probes = listOf(
                DiagnosticProbe("dm07_p1", LText("Sweep Decision Threshold t from 0.2 to 0.9", "Scansiona Soglia t da 0.2 a 0.9"), true, LText("At t = 0.78, Precision rises sharply from 0.34 -> 0.88 while Recall stays strong at 0.76!", "A t = 0,78 la Precision sale a 0,88 mantenendo Recall 0,76!")),
                DiagnosticProbe("dm07_p2", LText("Check Ranking Quality (ROC-AUC)", "Controlla ROC-AUC"), true, LText("AUC = 0.93 proves the underlying scores rank spam above ham well — no retraining needed!", "AUC 0,93 mostra che i punteggi ordinano già bene le email."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm07_i1", LText("Calibrate & Raise Decision Threshold t = 0.78 on Val PR-Curve", "Alza Soglia Decisionale a t = 0.78 su Val PR-Curve"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.88, resultMetricSecondary = 0.76,
                    simulatedCurveA = listOf(0.34f, 0.56f, 0.75f, 0.88f),
                    simulatedCurveB = listOf(0.94f, 0.89f, 0.82f, 0.76f),
                    explanation = LText("Raising the threshold requires higher confidence before flagging Spam, jumping Precision to 88% while preserving 76% Recall!", "Alzare la soglia riduce i falsi allarmi portando Precision all'88% e Recall al 76%."),
                    tradeOffNote = LText("Slight Recall trade-off (-18%) cuts annoying false spam blocks by 5×.", "Meno falsi positivi a costo di qualche spam residuo.")
                ),
                DiagnosticIntervention(
                    "dm07_i2", LText("Lower Threshold t to 0.20", "Abbassa Soglia t a 0.20"), "Wrong Direction",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.16, resultMetricSecondary = 0.99,
                    simulatedCurveA = listOf(0.34f, 0.26f, 0.20f, 0.16f),
                    simulatedCurveB = listOf(0.94f, 0.97f, 0.98f, 0.99f),
                    explanation = LText("Lowering the threshold flags EVEN MORE legitimate emails as spam, crashing Precision to 16%!", "Abbassare la soglia fa passare ancora più email normali come spam."),
                    tradeOffNote = LText("Moves opposite to requirement.", "Direzione opposta.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Default 0.50 Threshold Misaligned with False-Positive Cost", "Soglia Default 0.50 Inadatta al Costo dei Falsi Positivi"),
                LText("Exploding Softmax Logits", "Esplosione dei Logit Softmax"),
                LText("Wrong Matrix Multiplication Order", "Ordine Moltiplicazione Matriciale Errato")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_roc_pr_curves",
            linkedLab = LabRoute.DIAGNOSTICS,
            relatedBugHuntId = "bh12"
        ),
        DiagnosticMission(
            id = "dm08",
            title = LText("K-Means Merges Distinct Customer Groups", "K-Means Mescola Gruppi Distinti"),
            domainTag = LText("Unsupervised ML", "ML Non Supervisionato"),
            difficulty = Difficulty.BEGINNER,
            topicId = "k_means",
            scenario = LText(
                "3 clear customer clusters exist in Purchase Frequency (1–12/yr) vs Total Spend ($50–$9,000), yet K-Means (K=2, raw units) splits purely vertically on Spend.",
                "Ci sono 3 segmenti chiari su Frequenza (1-12) e Spesa ($50-9000), ma K-Means (K=2, grezzo) taglia solo verticalmente sulla Spesa."
            ),
            metricPrimaryLabel = "Silhouette",
            initialPrimary = 0.31,
            targetPrimaryDescription = "Target: Silhouette ≥ 0.68 with all 3 segments separated",
            metricSecondaryLabel = "Inertia Ratio",
            initialSecondary = 1.0,
            initialCurveA = listOf(1.0f, 0.62f, 0.59f, 0.58f),
            initialCurveB = listOf(0.28f, 0.31f, 0.30f, 0.31f),
            curveALabel = "Norm Inertia",
            curveBLabel = "Silhouette",
            probes = listOf(
                DiagnosticProbe("dm08_p1", LText("Run Elbow Curve for K = 1..6 + Feature Ranges", "Calcola Curva a Gomito K=1..6"), true, LText("1) Frequency spans 11 while Spend spans 8950 (800× scale!). 2) After scaling, Elbow bends sharply at K=3!", "La spesa ha scala 800× la frequenza, e dopo scaling il gomito cade netto a K=3!")),
                DiagnosticProbe("dm08_p2", LText("Check Random Seed Initialization", "Verifica Seed Casuale"), false, LText("Even 10 restarts converge to the exact same vertical split due to scale & K=2.", "Il problema è indipendente dal seed."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm08_i1", LText("Standardize Both Features + Set K = 3 via Elbow", "Standardizza Entrambe le Feature + Imposta K = 3"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.74, resultMetricSecondary = 0.22,
                    simulatedCurveA = listOf(1.0f, 0.48f, 0.22f, 0.19f),
                    simulatedCurveB = listOf(0.31f, 0.55f, 0.74f, 0.74f),
                    explanation = LText("Equalized scales let Frequency shape distance alongside Spend, and K=3 snaps centroids cleanly onto all three clusters (Silhouette = 0.74)!", "Scala uniforme + K=3 separano nettamente i 3 cluster."),
                    tradeOffNote = LText("Low inertia and crisp cluster interpretation.", "Bassa inerzia e alta interpretabilità.")
                ),
                DiagnosticIntervention(
                    "dm08_i2", LText("Set K = 3 Without Scaling Features", "Imposta K = 3 Senza Scaling"), "Partial / Still Skewed",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.43, resultMetricSecondary = 0.51,
                    simulatedCurveA = listOf(1.0f, 0.58f, 0.51f, 0.49f),
                    simulatedCurveB = listOf(0.31f, 0.38f, 0.43f, 0.43f),
                    explanation = LText("Without scaling, K-Means still ignores Purchase Frequency and merely slices Spend into 3 horizontal dollar bands.", "Senza scaling divide comunque solo per fasce di spesa."),
                    tradeOffNote = LText("Distance clustering fails without scaling.", "Richiede standardizzazione.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Feature Scale Dominance + Wrong Cluster Count K=2", "Scala Dominante + Numero Cluster K=2 Errato"),
                LText("Overfitting from High Learning Rate", "Overfitting da Learning Rate"),
                LText("Uncorrected Log(0) Loss", "Log(0) nella Loss")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "ml_kmeans_elbow",
            linkedLab = LabRoute.CLUSTERING_COMPARE
        ),
        DiagnosticMission(
            id = "dm09",
            title = LText("PCA First Component Points Away from Data Spread", "PC1 Non Punta Lungo la Dispersione"),
            domainTag = LText("Dimensionality Reduction", "Riduzione Dimensionalità"),
            difficulty = Difficulty.ADVANCED,
            topicId = "pca",
            scenario = LText(
                "You run PCA via `X.T @ X` on measurements centered around `(1200, 15)` spreading diagonally along `[1, -1]`. PC1 gets 99.6% 'variance' yet fails reconstruction!",
                "Esegui PCA con `X.T @ X` su dati attorno a `(1200, 15)` sparsi su `[1, -1]`. PC1 dichiara 99,6% varianza ma sbaglia completamente!"
            ),
            metricPrimaryLabel = "Recon Cosine Align",
            initialPrimary = 0.14,
            targetPrimaryDescription = "Target: True Principal Axis Alignment ≥ 0.98",
            metricSecondaryLabel = "Uncentered Bias",
            initialSecondary = 0.86,
            initialCurveA = listOf(0.14f, 0.14f, 0.14f),
            initialCurveB = listOf(0.86f, 0.86f, 0.86f),
            curveALabel = "Axis Align",
            curveBLabel = "Offset Bias",
            probes = listOf(
                DiagnosticProbe("dm09_p1", LText("Inspect Column Means & Uncentered PC1 Vector", "Ispeziona Medie Colonne e PC1"), true, LText("Feature means are [1200, 15] and uncentered PC1 is [0.9999, 0.012]—literally pointing at the mean instead of cloud spread!", "PC1 punta a [0.9999, 0.012] verso la media invece che lungo la varianza!")),
                DiagnosticProbe("dm09_p2", LText("Verify Sample Size N", "Controlla Dimensione N"), false, LText("N = 300 is plenty for 2D covariance estimation.", "N = 300 è sufficiente."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm09_i1", LText("Subtract Feature Means & Standardize Units Before Covariance", "Sottrai Medie + Standardizza Prima della Covarianza"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.995, resultMetricSecondary = 0.0,
                    simulatedCurveA = listOf(0.50f, 0.92f, 0.995f),
                    simulatedCurveB = listOf(0.50f, 0.08f, 0.0f),
                    explanation = LText("Centering moves the cloud to (0,0) so eigenvectors measure true internal covariance, aligning 0.995 with the diagonal spread!", "Centrare all'origine fa trovare all'autovettore la vera direzione di massima dispersione."),
                    tradeOffNote = LText("Essential preprocessing step for every PCA pipeline.", "Passaggio obbligatorio per ogni PCA.")
                ),
                DiagnosticIntervention(
                    "dm09_i2", LText("Keep Uncentered Matrix and Take PC2 Instead", "Tieni Dati Non Centrati e Usa PC2"), "Fragile Workaround",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 0.52, resultMetricSecondary = 0.45,
                    simulatedCurveA = listOf(0.14f, 0.40f, 0.52f),
                    simulatedCurveB = listOf(0.86f, 0.55f, 0.45f),
                    explanation = LText("In higher dimensions D>2, uncentered offset corrupts MULTIPLE components because orthogonality forces rotation!", "In D>2 l'offset corrompe tutte le componenti successive."),
                    tradeOffNote = LText("Always center directly rather than hacking PC2.", "Centra sempre esplicitamente.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Missing Mean-Centering & Scale Normalization in PCA", "Mancata Centratura alla Media e Scaling nella PCA"),
                LText("Too High Regularization Penalty", "Troppa Regolarizzazione"),
                LText("Decision Threshold Inversion", "Soglia Decisionale Invertita")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "adv_pca_rl_xai",
            linkedLab = LabRoute.PCA_DIM,
            relatedBugHuntId = "bh07"
        ),
        DiagnosticMission(
            id = "dm10",
            title = LText("Gradient Descent Diverges Into Ravine Oscillation", "GD Diverge e Oscilla nella Valle"),
            domainTag = LText("Optimization", "Ottimizzazione"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "gradient_descent",
            scenario = LText(
                "Training loss on an elongated quadratic bowl jumps 2.4 -> 8.1 -> 64.0 -> 510.0 because step size η=0.95 overshoots the valley walls.",
                "La loss diverge 2,4 -> 8,1 -> 64 -> 510 perché η=0,95 supera ripetutamente le pareti della valle."
            ),
            metricPrimaryLabel = "Final Loss",
            initialPrimary = 510.0,
            targetPrimaryDescription = "Target: Smooth convergence to Loss ≤ 0.05",
            metricSecondaryLabel = "Gradient Stability",
            initialSecondary = 0.0,
            initialCurveA = listOf(2.4f, 8.1f, 64.0f, 510.0f),
            initialCurveB = listOf(0.5f, 0.2f, 0.05f, 0.0f),
            curveALabel = "Loss",
            curveBLabel = "Stability",
            probes = listOf(
                DiagnosticProbe("dm10_p1", LText("Trace Parameter Trajectory Oscillations", "Traccia Oscillazioni dei Pesi"), true, LText("Parameter w flips signs every step (+2.1 -> -4.2 -> +8.4): textbook η > 2 / L_smooth divergence!", "Il peso cambia segno raddoppiando a ogni passo: η eccessivo!")),
                DiagnosticProbe("dm10_p2", LText("Check Loss Sign Formula", "Controlla Segno Loss"), false, LText("Loss MSE = ½(y_hat - y)² ≥ 0 is properly non-negative.", "La loss MSE è definita correttamente."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm10_i1", LText("Reduce Learning Rate (η = 0.05) with Cosine Decay", "Riduci Learning Rate (η = 0.05) con Decay"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.012, resultMetricSecondary = 0.98,
                    simulatedCurveA = listOf(2.4f, 0.85f, 0.14f, 0.012f),
                    simulatedCurveB = listOf(0.80f, 0.92f, 0.96f, 0.98f),
                    explanation = LText("Cutting η below 1/curvature stops cross-ravine bouncing and lands directly at the minimum (Loss = 0.012)!", "Portare η sotto la soglia di stabilità elimina le oscillazioni fino a 0,012."),
                    tradeOffNote = LText("Converges monotonically and reliably.", "Convergenza monotona.")
                ),
                DiagnosticIntervention(
                    "dm10_i2", LText("Switch to Adam (η = 0.08) with Adaptive Scaling", "Passa ad Adam (η = 0.08) Adattivo"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.025, resultMetricSecondary = 0.95,
                    simulatedCurveA = listOf(2.4f, 0.72f, 0.18f, 0.025f),
                    simulatedCurveB = listOf(0.78f, 0.88f, 0.93f, 0.95f),
                    explanation = LText("Adam dampens high-curvature axes automatically via second moments v_t and converges cleanly to 0.025!", "Adam normalizza gli assi ripidi tramite la varianza adattiva e converge a 0,025."),
                    tradeOffNote = LText("Slightly slower final polish near minimum than tuned SGD decay.", "Leggermente più memoria di stato per m_t e v_t.")
                ),
                DiagnosticIntervention(
                    "dm10_i3", LText("Multiply Learning Rate by 2× for Faster Steps", "Raddoppia Ancora η"), "Explodes Faster",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 9999.0, resultMetricSecondary = 0.0,
                    simulatedCurveA = listOf(2.4f, 45.0f, 1200.0f, 9999.0f),
                    simulatedCurveB = listOf(0.1f, 0.0f, 0.0f, 0.0f),
                    explanation = LText("Increasing an already unstable learning rate multiplies explosion speed!", "Aumentare η accelera l'esplosione."),
                    tradeOffNote = LText("Immediate divergence.", "Divergenza immediata.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Learning Rate Too Large Relative to Loss Curvature", "Learning Rate Troppo Alto Rispetto alla Curvatura"),
                LText("Dead ReLU Bias Offset", "Offset Bias Dead ReLU"),
                LText("Class Imbalance", "Sbilanciamento Classi")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "c2_gradient_descent",
            linkedLab = LabRoute.OPTIMIZERS_COMPARE,
            relatedBugHuntId = "bh11"
        ),
        DiagnosticMission(
            id = "dm11",
            title = LText("Silent Broadcast Distorts Batch MSE 8×", "Broadcast Silenzioso Altera MSE 8×"),
            domainTag = LText("Tensor Shapes & Engineering", "Forme Tensori"),
            difficulty = Difficulty.INTERMEDIATE,
            topicId = "tensors",
            scenario = LText(
                "A regression MLP outputs `y_hat` of shape `(16, 1)` while target loader yields `y` of shape `(16,)`. Code runs without crashing, yet MSE stays artificially inflated at 4.8!",
                "La rete produce `y_hat` di forma `(16, 1)` mentre `y` ha forma `(16,)`. Nessun crash ma MSE resta bloccata su valori sballati!"
            ),
            metricPrimaryLabel = "MSE Error",
            initialPrimary = 4.82,
            targetPrimaryDescription = "Target: True Sample-Wise MSE ≤ 0.15 with shape (16, 1)",
            metricSecondaryLabel = "Element Count",
            initialSecondary = 256.0,
            initialCurveA = listOf(6.1f, 5.2f, 4.9f, 4.82f),
            initialCurveB = listOf(256f, 256f, 256f, 256f),
            curveALabel = "Buggy MSE",
            curveBLabel = "Diff Tensor Size",
            probes = listOf(
                DiagnosticProbe("dm11_p1", LText("Print `(y_hat - y).shape` Inside Training Loop", "Stampa `(y_hat - y).shape`"), true, LText("`(y_hat - y).shape` is `(16, 16)` (256 pairwise differences!) instead of `(16, 1)` or `(16,)`!", "La differenza ha forma `(16, 16)`: sta sottraendo ogni predizione con tutti i 16 target!")),
                DiagnosticProbe("dm11_p2", LText("Verify Optimizer Name", "Verifica Nome Ottimizzatore"), false, LText("Adam works normally once the residual tensor shape is aligned.", "Adam funziona regolarmente."))
            ),
            interventions = listOf(
                DiagnosticIntervention(
                    "dm11_i1", LText("Reshape Target `y.reshape(-1, 1)` (with Shape Assert)", "Riforma Target `y.reshape(-1, 1)` (+ Assert Shape)"), "Recommended",
                    isValidFix = true, isOptimal = true, resultMetricPrimary = 0.08, resultMetricSecondary = 16.0,
                    simulatedCurveA = listOf(2.4f, 0.9f, 0.25f, 0.08f),
                    simulatedCurveB = listOf(16f, 16f, 16f, 16f),
                    explanation = LText("Aligning `(16, 1) - (16, 1)` keeps exact 16 sample-wise residuals and drops MSE cleanly to 0.08!", "Allineare `(16, 1) - (16, 1)` calcola solo i 16 residui corretti scendendo a MSE 0,08."),
                    tradeOffNote = LText("Adding `assert y_hat.shape == y.shape` prevents silent broadcast bugs forever.", "Un assert garantisce zero regressioni future.")
                ),
                DiagnosticIntervention(
                    "dm11_i2", LText("Flatten `y_hat` to 1D `(16,)` via `.reshape(-1)`", "Appiattisci `y_hat` a `(16,)`"), "Alternative Fix",
                    isValidFix = true, isOptimal = false, resultMetricPrimary = 0.08, resultMetricSecondary = 16.0,
                    simulatedCurveA = listOf(2.4f, 0.9f, 0.25f, 0.08f),
                    simulatedCurveB = listOf(16f, 16f, 16f, 16f),
                    explanation = LText("Matching both to 1D `(16,)` equally eliminates the 16×16 matrix expansion and reaches MSE = 0.08!", "Portare entrambi a 1D `(16,)` elimina ugualmente l'espansione 16×16."),
                    tradeOffNote = LText("Works identically for single-target regression; 2D `(B, 1)` scales better to multi-target.", "Ottimo per target singolo.")
                ),
                DiagnosticIntervention(
                    "dm11_i3", LText("Divide Buggy Loss by 16 Without Fixing Shape", "Dividi la Loss per 16 Senza Cambiare Shape"), "Still Corrupted",
                    isValidFix = false, isOptimal = false, resultMetricPrimary = 4.82, resultMetricSecondary = 256.0,
                    simulatedCurveA = listOf(4.9f, 4.85f, 4.82f, 4.82f),
                    simulatedCurveB = listOf(256f, 256f, 256f, 256f),
                    explanation = LText("You are still pulling every sample's prediction toward OTHER samples' targets — minimizing the conditional mean only!", "Stai comunque confrontando ogni predizione coi target degli altri campioni!"),
                    tradeOffNote = LText("Mathematically invalid loss target.", "Obiettivo matematicamente sbagliato.")
                )
            ),
            rootCauseOptions = listOf(
                LText("Implicit Broadcasting (16, 1) - (16,) -> (16, 16) Matrix", "Broadcasting Implicito (16, 1) - (16,) -> (16, 16)"),
                LText("Train-Test Normalization Leakage", "Leakage Train-Test"),
                LText("Vanishing Sigmoid Derivative", "Derivata Sigmoide Svanita")
            ),
            correctRootCauseIndex = 0,
            relatedLessonId = "mld_numpy_vec",
            linkedLab = LabRoute.NEURAL_NET,
            relatedBugHuntId = "bh01"
        )
    )

    fun computeMissionScore(
        mission: DiagnosticMission,
        probesRun: Int,
        informativeProbesRun: Int,
        selectedIntervention: DiagnosticIntervention,
        rootCauseCorrect: Boolean
    ): Int {
        var score = 0
        if (selectedIntervention.isValidFix) score += 50
        if (selectedIntervention.isOptimal) score += 15
        if (rootCauseCorrect) score += 25
        if (informativeProbesRun >= 1) score += 10
        val wastedProbes = (probesRun - informativeProbesRun).coerceAtLeast(0)
        return (score - wastedProbes * 5).coerceIn(0, 100)
    }

    fun byId(id: String): DiagnosticMission? = allMissions.firstOrNull { it.id == id }
}
