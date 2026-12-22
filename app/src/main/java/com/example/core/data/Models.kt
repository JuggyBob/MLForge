package com.example.core.data

import com.example.core.localization.LText

enum class Difficulty(val label: LText) {
    BEGINNER(LText("Beginner", "Base")),
    INTERMEDIATE(LText("Intermediate", "Intermedio")),
    ADVANCED(LText("Advanced", "Avanzato"))
}

enum class LabRoute(val id: String, val title: LText, val subtitle: LText) {
    FUNCTIONS(
        "lab_functions",
        LText("Functions & Graphs", "Funzioni e Grafici"),
        LText("Explore lines, parabolas, logs & intersections", "Esplora rette, parabole, logaritmi e intersezioni")
    ),
    VECTORS(
        "lab_vectors",
        LText("Vector Plane", "Piano Vettoriale"),
        LText("Add, subtract, dot product, angle & projections", "Somma, sottrazione, prodotto scalare, angolo e proiezioni")
    ),
    MATRICES(
        "lab_matrices",
        LText("Matrix & Systems", "Matrici e Sistemi"),
        LText("Multiply matrices, inverse & step-by-step Gauss", "Moltiplicazione, inversa ed eliminazione di Gauss guidata")
    ),
    TRANSFORMS(
        "lab_transforms",
        LText("Linear Transforms", "Trasformazioni Lineari"),
        LText("Scale, rotate, shear shapes & inspect eigenvectors", "Scala, ruota, inclina figure e osserva gli autovettori")
    ),
    CALCULUS(
        "lab_calculus",
        LText("Gradient Descent Lab", "Lab Discesa del Gradiente"),
        LText("Move tangent lines & tune learning rate live", "Muovi la tangente e regola il learning rate dal vivo")
    ),
    STATS(
        "lab_stats",
        LText("Stats & Distributions", "Statistica e Distribuzioni"),
        LText("Live outliers, histograms, correlation & Bayes", "Outlier dal vivo, istogrammi, correlazione e Bayes")
    ),
    ML_REGRESSION(
        "lab_ml_regression",
        LText("Linear & Logistic Reg", "Reg. Lineare e Logistica"),
        LText("Fit lines, train with GD, move decision thresholds", "Adatta rette, allena con GD e sposta la soglia")
    ),
    ML_CLASSIFY(
        "lab_ml_classify",
        LText("KNN, K-Means & Trees", "KNN, K-Means e Alberi"),
        LText("Explore neighbors, centroids, splits & Naive Bayes", "Esplora vicini, centroidi, split e Naive Bayes")
    ),
    NEURAL_NET(
        "lab_neural_net",
        LText("Neural Network Lab", "Lab Reti Neurali"),
        LText("Activations, forward pass, backprop & live XOR", "Attivazioni, forward pass, backprop e XOR dal vivo")
    ),
    DATASETS(
        "lab_datasets",
        LText("Dataset Explorer", "Esplora Dataset"),
        LText("Iris, Housing, CSV import, heatmaps & train/test", "Iris, Case, import CSV, heatmap e train/test")
    ),
    CNN(
        "lab_cnn",
        LText("CNN & Convolutions", "CNN e Convoluzioni"),
        LText("Interactive kernels, feature maps, pooling & tensor shapes", "Kernel interattivi, feature map, pooling e tensori")
    ),
    TRANSFORMERS(
        "lab_transformers",
        LText("Transformers & Attention", "Transformer e Attenzione"),
        LText("Tokenizer, positional encoding, Q/K/V, mask & decoding", "Tokenizer, posizioni, Q/K/V, maschera e decodifica")
    ),
    EMBEDDINGS(
        "lab_embeddings",
        LText("Embeddings Explorer", "Esplora Embedding"),
        LText("Cosine similarity, Euclidean distance & 2D PCA map", "Similarità coseno, distanza euclidea e mappa PCA 2D")
    ),
    PROJECT_STUDIO(
        "lab_project_studio",
        LText("ML Project Studio", "Studio Progetti ML"),
        LText("Create projects, preprocess, train, evaluate & compare", "Crea progetti, preprocessa, allena, valuta e confronta")
    ),
    DIAGNOSTICS(
        "lab_diagnostics",
        LText("Evaluation & Diagnostics", "Valutazione e Diagnostica"),
        LText("Confusion matrix, ROC/PR, residuals, K-fold & leakage", "Matrice confusione, ROC/PR, residui, K-fold e leakage")
    ),
    FEATURE_ENG(
        "lab_feature_eng",
        LText("Feature Engineering", "Feature Engineering"),
        LText("Imputation, scaling, encoding, outliers & selection", "Imputazione, scaling, encoding, outlier e selezione")
    ),
    REINFORCEMENT(
        "lab_rl",
        LText("Reinforcement Learning", "Apprendimento per Rinforzo"),
        LText("Grid-World play mode & live Q-learning simulator", "Grid-World manuale e simulatore Q-learning dal vivo")
    ),
    EXPLAINABLE_AI(
        "lab_xai",
        LText("Explainable AI", "IA Spiegabile"),
        LText("Linear weights, tree path, permutation, PDP & Shapley", "Pesi lineari, percorso albero, permutazione, PDP e Shapley")
    ),
    PCA_DIM(
        "lab_pca",
        LText("PCA & Dimensionality", "PCA e Dimensionalità"),
        LText("Jacobi eigen, principal axes, variance & reconstruction", "Autovettori Jacobi, assi principali, varianza ed errore")
    ),
    CHALLENGES(
        "lab_challenges",
        LText("ML Forge Challenges", "Sfide ML Forge"),
        LText("8 hands-on interactive challenges with measurable checks", "8 sfide pratiche interattive con verifica reale")
    ),
    COMPLEX_UNIT_CIRCLE(
        "lab_unit_circle",
        LText("Unit Circle & Trig", "Cerchio Unitario e Trig"),
        LText("Interactive angle, radians, sin, cos & tan projections", "Angolo interattivo, radianti, seno, coseno e tangente")
    ),
    POLYNOMIAL_FIT(
        "lab_polynomial",
        LText("Polynomial Explorer", "Esplora Polinomi"),
        LText("Tune cubic coefficients, slope & turning points live", "Regola coefficienti cubici, pendenza e flessi dal vivo")
    ),
    VECTOR_PROJECTION(
        "lab_projection",
        LText("Vector Projection & GS", "Proiezioni e Gram-Schmidt"),
        LText("Orthogonal shadow, residual & orthonormal basis in 2D", "Ombra ortogonale, residuo e base ortonormale 2D")
    ),
    MATRIX_DECOMPOSITION(
        "lab_eigen_geom",
        LText("Eigen & Area Geometry", "Autovalori e Area"),
        LText("2×2 trace, det, discriminant & real/complex eigenvalues", "Traccia, det, discriminante e autovalori 2×2")
    ),
    SYSTEMS_SOLVER(
        "lab_systems_2d",
        LText("Linear Systems 2D", "Sistemi Lineari 2D"),
        LText("Line intersections, parallel/singular cases & Cramer", "Intersezioni di rette, casi singolari e Cramer")
    ),
    TAYLOR_APPROX(
        "lab_taylor",
        LText("Taylor Series Lab", "Serie di Taylor"),
        LText("Approximate sin, cos & exp with rising polynomial degree", "Approssima sin, cos ed exp aumentando il grado")
    ),
    PARTIALS_CONTOUR(
        "lab_contours",
        LText("Loss Contours & ∇f", "Curve di Livello e ∇f"),
        LText("Move across bowls & saddles inspecting live gradients", "Esplora valli e selle con il gradiente dal vivo")
    ),
    OPTIMIZERS_COMPARE(
        "lab_optimizers",
        LText("SGD vs Momentum vs Adam", "Confronto Ottimizzatori"),
        LText("Race 4 optimizers live on an elongated ravine surface", "Gara tra 4 ottimizzatori su una valle allungata")
    ),
    BAYES_UPDATING(
        "lab_bayes_update",
        LText("Bayes Updater", "Aggiornamento Bayes"),
        LText("Test prior, sensitivity & specificity with posterior bars", "Regola prior, sensibilità e specificità dal vivo")
    ),
    CLT_SIMULATOR(
        "lab_clt",
        LText("Central Limit Theorem", "Teorema Limite Centrale"),
        LText("Watch sample means converge to a bell curve", "Osserva le medie campionarie convergere alla Gaussiana")
    ),
    HYPOTHESIS_TEST(
        "lab_ztest",
        LText("Hypothesis & p-Value", "Test d'Ipotesi e p-Value"),
        LText("Explore z-scores, alpha tails & rejection decisions", "Esplora z-score, code alpha e decisioni del test")
    ),
    CONFIDENCE_INTERVAL(
        "lab_ci",
        LText("Confidence Intervals", "Intervalli di Confidenza"),
        LText("Simulate 20 intervals & inspect empirical coverage", "Simula 20 intervalli e verifica la copertura")
    ),
    REGULARIZATION(
        "lab_regularization",
        LText("L1 Lasso vs L2 Ridge", "Lasso L1 vs Ridge L2"),
        LText("Compare diamond vs circle penalty geometry & sparsity", "Confronta geometria rombo vs cerchio e sparsità")
    ),
    OVERFITTING_CURVE(
        "lab_bias_variance",
        LText("Bias–Variance Curve", "Curva Bias-Varianza"),
        LText("Slide model complexity & watch train vs test U-curve", "Varia la complessità e osserva la curva a U")
    ),
    SVM_MARGIN(
        "lab_svm_margin",
        LText("SVM Margin & Soft-C", "Margine SVM e Soft-C"),
        LText("Maximize margin width & tune slack penalty C", "Massimizza il margine e regola la penalità C")
    ),
    ENSEMBLE_VOTING(
        "lab_ensemble",
        LText("Bagging & Voting Lab", "Bagging e Voto"),
        LText("See how combining weak models boosts majority accuracy", "Scopri come combinare modelli deboli alza l'accuratezza")
    ),
    CLUSTERING_COMPARE(
        "lab_kmeans_step",
        LText("K-Means Stepper", "K-Means Passo-Passo"),
        LText("Step through assign/update centroids & inertia drop", "Avanza tra assegnazione, update e calo inerzia")
    ),
    ACTIVATIONS_GRAD(
        "lab_activations",
        LText("Activations & Vanishing", "Attivazioni e Gradienti"),
        LText("Compare curves, derivatives & deep-layer decay", "Confronta curve, derivate e decadimento profondo")
    ),
    SOFTMAX_TEMP(
        "lab_softmax_temp",
        LText("Softmax & Temperature", "Softmax e Temperatura"),
        LText("Tune logits and T to inspect entropy & probability sharpness", "Regola logit e T osservando entropia e picchi")
    ),
    POS_ENCODING(
        "lab_pos_encoding",
        LText("Positional Encoding", "Codifica Posizionale"),
        LText("Inspect Transformer sin/cos matrix & position similarity", "Esplora matrice sin/cos e similarità posizionale")
    ),
    AUTOGRAD_GRAPH(
        "lab_autograd",
        LText("Live Autograd Graph", "Grafo Autograd dal Vivo"),
        LText("Step forward & backward through DAGs, chain rule & Dead ReLU", "Esplora forward/backward su DAG, regola della catena e Dead ReLU")
    )
}

data class SymbolMeaning(val symbol: String, val meaning: LText)

data class WorkedStep(val math: String, val explanation: LText)

data class KnowledgeCheck(
    val question: LText,
    val options: List<LText>,
    val correctIndex: Int,
    val hint: LText,
    val explanation: LText
)

data class NumPySnippet(
    val code: String,
    val explanation: LText
)

data class Lesson(
    val id: String,
    val moduleId: String,
    val chapter: LText,
    val title: LText,
    val summary: LText,
    val difficulty: Difficulty,
    val durationMinutes: Int,
    val prerequisites: List<String>,
    val objectives: List<LText>,
    val intuition: LText,
    val analogy: LText,
    val formula: String? = null,
    val symbols: List<SymbolMeaning> = emptyList(),
    val derivation: LText? = null,
    val workedExampleTitle: LText? = null,
    val workedSteps: List<WorkedStep> = emptyList(),
    val numpy: NumPySnippet? = null,
    val mlConnection: LText,
    val commonMistake: LText,
    val keyTakeaways: List<LText>,
    val linkedLab: LabRoute? = null,
    val glossaryIds: List<String> = emptyList(),
    val check: KnowledgeCheck? = null
)

data class CurriculumModule(
    val id: String,
    val stageNumber: Int,
    val title: LText,
    val subtitle: LText,
    val difficulty: Difficulty,
    val lessons: List<Lesson>
)

data class ExperimentItem(
    val id: String,
    val title: LText,
    val subject: LText,
    val difficulty: Difficulty,
    val lab: LabRoute,
    val objective: LText,
    val instructions: List<LText>,
    val expectedObservation: LText,
    val reflectionQuestion: LText,
    val explanation: LText
)

enum class ExerciseKind { MULTIPLE_CHOICE, TRUE_FALSE, NUMERIC }

data class ExerciseItem(
    val id: String,
    val subject: LText,
    val moduleId: String,
    val difficulty: Difficulty,
    val kind: ExerciseKind,
    val question: LText,
    val options: List<LText> = emptyList(),
    val correctIndex: Int = 0,
    val numericAnswer: Double? = null,
    val tolerance: Double = 0.05,
    val hint: LText,
    val explanation: LText
)

data class FlashcardItem(
    val id: String,
    val category: LText,
    val front: LText,
    val back: LText,
    val formula: String? = null
)

data class GlossaryTerm(
    val id: String,
    val term: LText,
    val category: LText,
    val shortDef: LText,
    val simpleExample: LText,
    val formula: String? = null
)
