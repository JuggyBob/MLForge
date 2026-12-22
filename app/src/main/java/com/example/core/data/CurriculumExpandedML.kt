package com.example.core.data

import com.example.core.localization.LText

val extraMLCoreLessons: List<Lesson> = listOf(
    Lesson(
        id = "ml_ols_closed_form",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter G · Linear Models Deep Dive", "Capitolo G · Modelli Lineari Avanzati"),
        title = LText("Normal Equation vs Gradient Descent", "Equazione Normale vs Discesa del Gradiente"),
        summary = LText(
            "Compare solving linear regression analytically in one shot vs iteratively stepping downhill.",
            "Confronta la soluzione analitica diretta della regressione lineare con l'ottimizzazione iterativa."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("algo1_linear_logistic", "lad_systems_gauss"),
        objectives = listOf(
            LText("Read the Normal Equation w* = (XᵀX)⁻¹ Xᵀ y.", "Leggere l'Equazione Normale w* = (XᵀX)⁻¹ Xᵀ y."),
            LText("Know when to prefer Gradient Descent over direct matrix solves (large d).", "Sapere quando preferire Gradient Descent al calcolo matriciale diretto.")
        ),
        intuition = LText(
            "For linear MSE, setting ∇L(w) = 0 gives an exact closed-form equation solving w* directly without choosing a learning rate! However, inverting/solving a d×d matrix takes O(d³) work — fast for 20 features, impossible for 1,000,000 features where Gradient Descent shines.",
            "Per l'errore quadratico lineare, ∇L(w) = 0 fornisce una formula chiusa esatta senza learning rate! Però risolvere una matrice d×d richiede O(d³): ottimo per 20 feature, proibitivo con milioni di parametri."
        ),
        analogy = LText(
            "Direct algebraic formula vs numeric search: great for tiny linear systems, iterative steps scale to billions of parameters.",
            "Formula esatta contro ricerca iterativa: ottima su pochi parametri, la discesa scala fino a miliardi di pesi."
        ),
        formula = "\\hat{\\mathbf{w}} = (X^{\\top}X)^{-1} X^{\\top} \\mathbf{y}",
        symbols = listOf(
            SymbolMeaning("X^\\top X", LText("d×d feature Gram matrix (symmetric).", "Matrice d×d simmetrica delle feature."))
        ),
        workedExampleTitle = LText("Cost scaling: d = 50 vs d = 50,000 features", "Costo computazionale: d = 50 vs d = 50.000 feature"),
        workedSteps = listOf(
            WorkedStep("d = 50 → d³ = 125,000 ops (< 1 ms!)", LText("Closed form solves instantaneously!", "Forma chiusa istantanea!")),
            WorkedStep("d = 50,000 → d³ = 1.25 × 10¹⁴ ops", LText("Mini-batch SGD or Ridge solver wins easily!", "SGD o metodi iterativi vincono nettamente!"))
        ),
        mlConnection = LText(
            "Adding Ridge λI turns the Normal Equation into (XᵀX + λI)w = Xᵀy, guaranteeing invertibility even with collinear columns!",
            "Aggiungere Ridge λI rende (XᵀX + λI) sempre invertibile anche con feature collineari!"
        ),
        commonMistake = LText(
            "Forgetting a column of 1s in design matrix X for the intercept bias b!",
            "Dimenticare la colonna di 1 in X per rappresentare il termine di bias b!"
        ),
        keyTakeaways = listOf(
            LText("Few features → closed form; huge features/samples → gradient descent.", "Poche feature → forma chiusa; tante feature/righe → gradient descent.")
        ),
        linkedLab = LabRoute.ML_REGRESSION
    ),
    Lesson(
        id = "ml_poly_features",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter G · Linear Models Deep Dive", "Capitolo G · Modelli Lineari Avanzati"),
        title = LText("Polynomial Regression & Non-Linear Curves", "Regressione Polinomiale e Curve Non Lineari"),
        summary = LText(
            "Make linear regression bend smoothly around curves by engineering x², x³, and interaction features.",
            "Fai curvare la regressione lineare creando nuove feature come x², x³ e termini misti."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 7,
        prerequisites = listOf("algo1_linear_logistic", "f12_polynomials"),
        objectives = listOf(
            LText("Understand why y = w₀ + w₁x + w₂x² is STILL linear in the parameters w.", "Capire perché y = w₀ + w₁x + w₂x² è ancora lineare nei pesi w."),
            LText("Balance degree choice against wild boundary overfitting.", "Bilanciare il grado del polinomio per evitare overfitting ai margini.")
        ),
        intuition = LText(
            "Notice that y = w₁x + w₂x² + b is curved in x, yet completely LINEAR in the unknown weights w₁ and w₂! Simply compute z₂ = x² as an extra column and ordinary linear regression learns curved fits automatically!",
            "y = w₁x + w₂x² + b è curva in x, ma lineare nei pesi w₁ e w₂! Basta aggiungere x² come colonna extra e la regressione lineare impara una parabola!"
        ),
        analogy = LText(
            "Giving a chef pre-chopped ingredients (x², sin x, area×rooms) so a simple linear recipe combines them into complex flavors.",
            "Fornire ingredienti già combinati (x², x₁·x₂) così un modello lineare semplice crea curve complesse."
        ),
        formula = "\\hat{y} = b + w_1 x + w_2 x^2 + \\dots + w_d x^d",
        symbols = listOf(
            SymbolMeaning("d", LText("Polynomial degree (higher = more wiggly).", "Grado del polinomio."))
        ),
        workedExampleTitle = LText("Feature matrix expansion for x = [1, 2, 3]", "Espansione polinomiale grado 2 per x = [1, 2, 3]"),
        workedSteps = listOf(
            WorkedStep("Original: [[1], [2], [3]]", LText("Only straight lines possible.", "Solo rette possibili.")),
            WorkedStep("Degree 2: [[1, 1], [2, 4], [3, 9]]", LText("Fits any parabola with identical linear machinery!", "Adatta qualsiasi parabola con lo stesso codice lineare!"))
        ),
        mlConnection = LText(
            "High-degree polynomials explode outside training data range — always check validation error and keep extrapolation modest.",
            "Polinomi di grado troppo alto esplodono fuori dal dominio di training!"
        ),
        commonMistake = LText(
            "Thinking polynomial regression requires a new non-convex optimizer — its optimization over w remains 100% convex!",
            "Credere che la regressione polinomiale sia non lineare nei pesi: rispetto a w resta convessa!"
        ),
        keyTakeaways = listOf(
            LText("Linear in weights ≠ straight line in input x.", "Lineare nei pesi non significa retta rispetto a x.")
        ),
        linkedLab = LabRoute.ML_REGRESSION
    ),
    Lesson(
        id = "ml_multiclass_softmax",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter G · Linear Models Deep Dive", "Capitolo G · Modelli Lineari Avanzati"),
        title = LText("Multiclass Softmax & One-vs-Rest", "Classificazione Multiclasse e Softmax"),
        summary = LText(
            "Move beyond 2 classes (0 vs 1) to predict mutually exclusive probabilities across K categories.",
            "Estendi la classificazione da 2 a K classi mutualmente esclusive con la funzione Softmax."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("algo1_linear_logistic", "s12_info_theory"),
        objectives = listOf(
            LText("Compute Softmax probabilities from raw logit scores z.", "Calcolare le probabilità Softmax dai logit z."),
            LText("Use the log-sum-exp subtraction trick (z - max z) for numerical safety.", "Usare il trucco z - max(z) per evitare overflow esponenziale.")
        ),
        intuition = LText(
            "Binary classification handles two options with one sigmoid. For K classes (Cat, Dog, Bird), compute K raw scores (logits), exponentiate them with e^{zᵢ} so every weight is strictly positive, then divide by their sum so all K probabilities sum cleanly to 1.0!",
            "Per K classi (Gatto, Cane, Uccello) calcoliamo K punteggi grezzi (logit), applichiamo e^{zᵢ} per renderli positivi e dividiamo per la somma totale così sommano a 1,0!"
        ),
        analogy = LText(
            "Splitting a 100% prize pie proportionally to exponentiated judges' scores — subtracting the highest score first keeps numbers safe without changing slice ratios!",
            "Dividere una torta del 100% in base a e^{zᵢ}: sottrarre prima il punteggio massimo non cambia le proporzioni ma evita overflow!"
        ),
        formula = "\\text{softmax}(z_i) = \\frac{e^{z_i - m}}{\\sum_{j=1}^K e^{z_j - m}},\\quad m = \\max_j z_j",
        symbols = listOf(
            SymbolMeaning("z_i", LText("Raw unnormalized logit for class i.", "Logit grezzo per la classe i.")),
            SymbolMeaning("m", LText("Max logit subtracted to prevent exp overflow.", "Massimo logit sottratto per stabilità numerica."))
        ),
        workedExampleTitle = LText("Convert logits [2.0, 1.0, 0.0] to probabilities", "Converti i logit [2.0, 1.0, 0.0] in probabilità"),
        workedSteps = listOf(
            WorkedStep("Subtract max m = 2.0 → [0.0, -1.0, -2.0]", LText("Safest range: all exponents ≤ e⁰ = 1!", "Intervallo sicuro ≤ 1!")),
            WorkedStep("exp = [1.00, 0.368, 0.135], sum ≈ 1.503", LText("Divide each by 1.503.", "Dividi per 1,503.")),
            WorkedStep("probs ≈ [66.5%, 24.5%, 9.0%]  (sum = 100%)", LText("Clean valid categorical distribution!", "Distribuzione valida che somma al 100%!"))
        ),
        numpy = NumPySnippet(
            "import numpy as np\nz = np.array([2.0, 1.0, 0.0])\ne = np.exp(z - np.max(z))\np = e / np.sum(e)\nprint(np.round(p, 3))  # [0.665 0.245 0.09 ]",
            LText("Always subtract np.max(z) before np.exp — otherwise z=1000 yields NaN!", "Sottrai sempre np.max(z) prima di np.exp per evitare NaN!")
        ),
        mlConnection = LText(
            "Softmax is the universal output layer for image classifiers, object detectors, and next-token LLM vocabularies.",
            "Softmax è l'uscita universale per classificatori visivi e vocabolari LLM."
        ),
        commonMistake = LText(
            "Passing probabilities (already normalized) a second time into CrossEntropyLoss when the library expects raw logits!",
            "Passare probabilità invece di logit grezzi alle loss che includono già Softmax interno!"
        ),
        keyTakeaways = listOf(
            LText("Softmax shifts invariant logits into positive sums-to-1 probabilities.", "Softmax trasforma logit in probabilità positive con somma 1.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_feature_scaling",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter H · Feature Engineering", "Capitolo H · Feature Engineering"),
        title = LText("Standardization, Min-Max & Robust Scaling", "Standardizzazione, Min-Max e Robust Scaler"),
        summary = LText(
            "Put features in wildly different units onto fair footing without leaking test statistics.",
            "Metti feature con scale diverse sullo stesso piano senza causare data leakage."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("csd_variance_std", "ml1_concepts"),
        objectives = listOf(
            LText("Choose Z-score vs Min-Max [0, 1] vs Robust (median/IQR) scaling.", "Scegliere tra Z-score, Min-Max [0, 1] e Robust (mediana/IQR)."),
            LText("Know which models NEED scaling (KNN, SVM, PCA, NN) vs tree models that don't.", "Sapere quali modelli richiedono scaling e quali no (Alberi/Forest).")
        ),
        intuition = LText(
            "If Age goes 0–90 while Salary goes 20,000–250,000, Euclidean distance thinks €100 of salary matters more than an entire human lifetime! Z-score centers each column at 0 with std 1; Min-Max squashes into [0, 1]; Robust scaler uses median/IQR so extreme outliers don't crush normal points.",
            "Se Età è 0–90 e Stipendio è 20.000–250.000, la distanza euclidea ignora l'età! StandardScaler centra a media 0 e std 1; MinMax porta in [0, 1]; Robust usa mediana/IQR contro gli outlier."
        ),
        analogy = LText(
            "Converting kilometers and inches into one common standardized tape measure before comparing object sizes.",
            "Convertire metri e chilometri in un'unica scala prima di confrontarli."
        ),
        formula = "x_{\\text{std}} = \\frac{x - \\mu_{\\text{train}}}{\\sigma_{\\text{train}}},\\qquad x_{\\text{minmax}} = \\frac{x - x_{\\min}}{x_{\\max} - x_{\\min}}",
        symbols = listOf(
            SymbolMeaning("\\mu_{\\text{train}}", LText("Computed strictly on training split!", "Calcolata solo sul training set!"))
        ),
        workedExampleTitle = LText("Scale salary [30k, 50k, 70k] (μ=50k, σ≈16.3k)", "Scala stipendi [30k, 50k, 70k]"),
        workedSteps = listOf(
            WorkedStep("Min-Max → [0.0, 0.5, 1.0]", LText("Great for pixel brightness [0..255] → [0..1].", "Ottimo per intervalli limitati.")),
            WorkedStep("Z-score → [-1.22, 0.0, +1.22]", LText("Preserves outlier distances cleanly.", "Mantiene le proporzioni standardizzate."))
        ),
        mlConnection = LText(
            "KNN, K-Means, SVM, Logistic Regression, PCA, and Neural Nets all improve dramatically with scaling; Decision Trees and Random Forests are invariant to monotonic scaling.",
            "KNN, K-Means, SVM, PCA e Reti Neurali richiedono scaling; Alberi e Foreste ne sono invarianti."
        ),
        commonMistake = LText(
            "Calling fit_transform on test data instead of transform with training mean/std!",
            "Ricalcolare media e std sul test set invece di applicare i parametri del training!"
        ),
        keyTakeaways = listOf(
            LText("Fit scaler on train ONLY, transform train & test identically.", "Fai fit dello scaler SOLO sul training.")
        ),
        linkedLab = LabRoute.FEATURE_ENG
    ),
    Lesson(
        id = "ml_encoding_imput",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter H · Feature Engineering", "Capitolo H · Feature Engineering"),
        title = LText("Missing Data, One-Hot & Target Encoding", "Dati Mancanti, One-Hot e Target Encoding"),
        summary = LText(
            "Turn text categories and blank NaN cells safely into clean numbers without inventing false order.",
            "Trasforma categorie testuali e valori mancanti in numeri puliti senza inventare ordini falsi."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("ml1_concepts"),
        objectives = listOf(
            LText("Why integer codes (Red=1, Blue=2, Green=3) mislead linear models.", "Perché codificare colori come 1, 2, 3 inganna i modelli lineari."),
            LText("Impute missing numbers and handle missingness indicators cleanly.", "Imputare valori mancanti e flag di assenza.")
        ),
        intuition = LText(
            "Models only multiply numbers. If you code cities as Milan=1, Rome=2, Naples=3, a model thinks Milan + Rome = Naples! One-Hot Encoding creates separate 0/1 indicator columns so categories stay independent. For missing cells, fill with training median (never zero carelessly!) plus a 'was_missing' flag.",
            "Codificare città come 1, 2, 3 fa credere al modello che 1 + 2 = 3! Il One-Hot Encoding crea colonne binarie 0/1 indipendenti. Per i valori mancanti usa mediana del training più un flag."
        ),
        analogy = LText(
            "A row of radio preset buttons [0, 1, 0]: pressing button 2 doesn't mean 'twice button 1' — each button simply signals ON or OFF.",
            "Tre bottoni separati [0, 1, 0] anziché una manopola 1-2-3."
        ),
        formula = "\\text{OneHot}(\\text{Blue}) = [0,\\; 1,\\; 0]",
        symbols = listOf(
            SymbolMeaning("NaN", LText("Missing cell — impute from training stats only.", "Valore mancante — da imputare usando solo il training."))
        ),
        workedExampleTitle = LText("Color ∈ {Red, Green, Blue}", "Colore ∈ {Rosso, Verde, Blu}"),
        workedSteps = listOf(
            WorkedStep("Bad ordinal encoding: Red=0, Green=1, Blue=2", LText("Forces Blue = 2×Green! Wrong unless ordered (S < M < L).", "Implica un falso ordine matematico!")),
            WorkedStep("One-Hot: Red=[1,0,0], Green=[0,1,0], Blue=[0,0,1]", LText("Every pair has equal √2 distance!", "Ogni coppia ha identica distanza √2!"))
        ),
        mlConnection = LText(
            "High-cardinality IDs (10,000 ZIP codes) explode One-Hot size; modern models use Target Encoding (out-of-fold) or learned Embeddings.",
            "Categorie con migliaia di valori usano Target Encoding (out-of-fold) o Embedding appresi."
        ),
        commonMistake = LText(
            "Doing Target Encoding before K-fold splitting — computing label averages across all rows leaks answers straight into training!",
            "Calcolare Target Encoding sull'intero dataset prima dello split causa grave data leakage!"
        ),
        keyTakeaways = listOf(
            LText("Nominal categories → One-Hot/Embeddings; Ordered → Ordinal; Missing → Impute + flag.", "Nominali → One-Hot; Ordinali → Interi; Mancanti → Imputazione + flag.")
        ),
        linkedLab = LabRoute.FEATURE_ENG
    ),
    Lesson(
        id = "ml_cross_validation",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter I · Validation & Tuning", "Capitolo I · Validazione e Scelta"),
        title = LText("K-Fold, Stratified & Time-Series Splits", "K-Fold, Stratified e Split Temporali"),
        summary = LText(
            "Get trustworthy validation scores from smaller datasets — and respect time ordering when forecasting.",
            "Ottieni stime affidabili su dataset piccoli — e rispetta sempre la freccia del tempo."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("mld_overfitting"),
        objectives = listOf(
            LText("Run 5-Fold cross-validation mentally and average fold metrics.", "Capire la Cross-Validation a K fold e la media dei punteggi."),
            LText("Prevent future leakage in financial/time-series data.", "Evitare future leakage nei dati temporali.")
        ),
        intuition = LText(
            "Splitting once 80/20 leaves 20% untested for training and risks getting a lucky or unlucky validation split. K-Fold splits training data into K slices (say 5): train on 4 slices, validate on 1, rotate 5 times, and average! For rare classes use Stratified K-Fold; for timestamps NEVER shuffle future into past!",
            "Un singolo split può essere fortunato o sfortunato. Il K-Fold ruota K sottoinsiemi (es. 5 volte) così ogni esempio fa da validazione una volta. Con classi rare usa Stratified; con serie temporali MAI mescolare il futuro nel passato!"
        ),
        analogy = LText(
            "Rotating 5 practice exams so every chapter gets tested fairly instead of grading on just one random chapter.",
            "Fare 5 simulazioni d'esame ruotando i capitoli per una valutazione equa."
        ),
        formula = "\\text{CV}_K = \\frac{1}{K}\\sum_{k=1}^K \\text{Metric}(\\mathcal{D}_{\\text{val}}^{(k)})",
        symbols = listOf(
            SymbolMeaning("K", LText("Number of folds (typically 5 or 10).", "Numero di fold (tipicamente 5 o 10)."))
        ),
        workedExampleTitle = LText("Time-series weather prediction", "Previsione meteo nel tempo"),
        workedSteps = listOf(
            WorkedStep("Wrong: Random 5-fold puts July 15 in train, July 14 in val!", LText("Peeks at tomorrow's weather to predict today!", "Spia il meteo di domani per prevedere oggi!")),
            WorkedStep("Right: Expanding window (Jan–May → Jun; Jan–Jun → Jul)", LText("Strictly causal past → future!", "Rigorosamente passato → futuro!"))
        ),
        mlConnection = LText(
            "Put StandardScaler and Imputer INSIDE the CV loop (e.g., sklearn Pipeline) so preprocessing never peeks at validation folds.",
            "Inserisci scaler e imputazioni DENTRO ogni fold della CV per evitare leakage."
        ),
        commonMistake = LText(
            "Randomly shuffling time-series data or fitting PCA/scalers before K-Fold splitting.",
            "Mescolare serie temporali o applicare scaler prima del K-Fold!"
        ),
        keyTakeaways = listOf(
            LText("Stratified K-Fold preserves class balance; TimeSeriesSplit respects chronology.", "Stratified mantiene le proporzioni; TimeSeriesSplit rispetta il tempo.")
        ),
        linkedLab = LabRoute.DIAGNOSTICS
    ),
    Lesson(
        id = "ml_roc_pr_curves",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter I · Validation & Tuning", "Capitolo I · Validazione e Scelta"),
        title = LText("ROC-AUC vs Precision–Recall Curves", "Curve ROC-AUC vs Precision–Recall"),
        summary = LText(
            "Evaluate binary classifiers across EVERY possible probability threshold instead of relying only on 0.5.",
            "Valuta i classificatori su TUTTE le soglie possibili anziché fermarti a 0,5."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("mld_eval_metrics"),
        objectives = listOf(
            LText("Interpret ROC-AUC (0.5 = random coin flip, 1.0 = perfect).", "Interpretare ROC-AUC (0,5 = caso, 1,0 = perfetto)."),
            LText("Know why PR-AUC beats ROC-AUC on heavily imbalanced data.", "Sapere perché PR-AUC è più severa sui dataset sbilanciati.")
        ),
        intuition = LText(
            "Sweeping threshold τ from 1.0 down to 0.0 traces tradeoffs across all cutoffs! ROC plots True Positive Rate (Recall) vs False Positive Rate — ROC-AUC equals the probability a random positive scores higher than a random negative. When positives are 1-in-1000, Precision–Recall curves expose false alarms far more honestly!",
            "Variando la soglia τ tra 1 e 0 si ottengono le curve ROC e Precision–Recall. ROC-AUC vale 0,5 per un modello casuale e 1,0 per quello perfetto. Su eventi rarissimi, la curva PR rivela subito i falsi allarmi!"
        ),
        analogy = LText(
            "Airport scanner sensitivity dial: sliding left catches all threats (100% Recall) with false alarms; sliding right eliminates false alarms while missing quiet threats.",
            "Sensibilità dello scanner: più alta cattura tutto ma aumenta i falsi allarmi."
        ),
        formula = "\\text{TPR} = \\frac{TP}{TP+FN},\\qquad \\text{FPR} = \\frac{FP}{FP+TN}",
        symbols = listOf(
            SymbolMeaning("TPR / FPR", LText("True Positive Rate (Recall) vs False Alarm Rate.", "Tasso di veri positivi vs falsi allarmi."))
        ),
        workedExampleTitle = LText("Interpreting AUC = 0.92 vs 0.50", "Interpretare AUC = 0,92 vs 0,50"),
        workedSteps = listOf(
            WorkedStep("AUC = 0.50 → random ranking", LText("Diagonal dashed line on ROC plot.", "Diagonale casuale sul grafico ROC.")),
            WorkedStep("AUC = 0.92 → 92% chance a true case outranks a negative case", LText("Strong ranking power even before picking final threshold!", "Ottima capacità di ordinamento prima ancora di scegliere la soglia!"))
        ),
        mlConnection = LText(
            "First optimize ranking quality (AUC), then choose the deployment threshold matching business costs of FP vs FN.",
            "Prima ottimizza il ranking (AUC), poi scegli la soglia in base al costo reale di FP e FN."
        ),
        commonMistake = LText(
            "Celebrating 0.98 ROC-AUC on 0.1% fraud data when Precision at your chosen threshold is only 8%!",
            "Farsi ingannare da ROC-AUC 0,98 su dati 99,9% negativi quando la Precision reale è bassissima!"
        ),
        keyTakeaways = listOf(
            LText("Balanced classes → ROC-AUC; Rare positives → PR-AUC + F1.", "Classi bilanciate → ROC-AUC; Positivi rari → PR-AUC.")
        ),
        linkedLab = LabRoute.DIAGNOSTICS
    ),
    Lesson(
        id = "ml_knn_deep",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter J · Distance & Clustering", "Capitolo J · Distanze e Clustering"),
        title = LText("KNN Deep Dive & Curse of Dimensionality", "KNN e Maledizione della Dimensionalità"),
        summary = LText(
            "Why 'nearest neighbors' breaks down smoothly in 1,000 dimensions and how K controls bias-variance.",
            "Perché 'vicini più prossimi' va in crisi a 1.000 dimensioni e come K controlla bias-varianza."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("algo2_knn_kmeans", "ml_feature_scaling"),
        objectives = listOf(
            LText("Pick K balancing smooth decision boundaries vs noisy islands.", "Scegliere K per bilanciare regolarità e sensibilità al rumore."),
            LText("Understand why distances concentrate in very high dimensions.", "Capire perché tutte le distanze diventano simili in alte dimensioni.")
        ),
        intuition = LText(
            "Small K (like K = 1) builds jagged islands memorizing single noisy points (overfitting). Huge K averages across whole neighborhoods (underfitting). Worse: as dimensions grow to d = 500, random points spread far apart and nearest vs farthest distances look nearly identical — the Curse of Dimensionality!",
            "K piccolo memorizza il rumore (overfitting); K troppo grande sfuma tutto (underfitting). Inoltre in 500+ dimensioni quasi tutti i punti sembrano equidistanti: la Maledizione della Dimensionalità!"
        ),
        analogy = LText(
            "Searching a crowded 1D hallway is easy; searching a 100-dimensional warehouse spreads neighbors impossibly sparse unless you have trillions of points.",
            "In 100 dimensioni lo spazio cresce così in fretta che quasi nessun punto ha veri vicini."
        ),
        formula = "\\hat{y}(x) = \\text{mode}\\{y_i : x_i \\in N_K(x)\\}",
        symbols = listOf(
            SymbolMeaning("N_K(x)", LText("The K closest training points after scaling.", "I K punti di training più vicini (dopo scaling)."))
        ),
        workedExampleTitle = LText("Volume explosion across dimensions", "Esplosione del volume con le dimensioni"),
        workedSteps = listOf(
            WorkedStep("10 ticks per axis in 2D = 10² = 100 cells", LText("Easy to fill with 500 points.", "Facile da coprire.")),
            WorkedStep("10 ticks per axis in 10D = 10¹⁰ = 10 billion cells!", LText("Every training set becomes sparse dust!", "Il dataset diventa polvere sparsa!"))
        ),
        mlConnection = LText(
            "Use PCA dimensionality reduction or cosine-normalized embeddings (like HNSW vector search) before running nearest-neighbor lookup in high dimensions.",
            "Usa PCA o ricerche coseno normalizzate (vector DB) quando le dimensioni sono centinaia."
        ),
        commonMistake = LText(
            "Forgetting that KNN stores the entire training set — prediction cost grows O(N·d) per query unless indexed!",
            "Dimenticare che KNN non allena pesi compatti e costa O(N·d) a ogni predizione."
        ),
        keyTakeaways = listOf(
            LText("Tune K via validation; compress/scale features before computing distances.", "Scegli K con la validazione e riduci/scala le feature.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_kmeans_elbow",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter J · Distance & Clustering", "Capitolo J · Distanze e Clustering"),
        title = LText("K-Means++, Inertia & the Elbow Method", "K-Means++, Inerzia e Metodo del Gomito"),
        summary = LText(
            "Choose smart starting centroids, measure cluster tightness (inertia), and pick K cleanly.",
            "Inizializza bene i centroidi, misura la compattezza (inerzia) e scegli K."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("algo2_knn_kmeans"),
        objectives = listOf(
            LText("Compute Inertia (Within-Cluster Sum of Squares).", "Comprendere l'inerzia (somma dei quadrati intra-cluster)."),
            LText("Use the Elbow plot and Silhouette score to select K.", "Usare il grafico del gomito (Elbow) e il Silhouette score per scegliere K.")
        ),
        intuition = LText(
            "Bad random starting centroids can trap K-Means in lopsided clusters. K-Means++ spreads initial centroids far apart probabilistically! To choose K, plot Inertia (total squared distance to nearest centroid): it drops fast until true cluster structure is found, then bends into an 'elbow' where extra clusters just split existing groups.",
            "K-Means++ sceglie centroidi iniziali ben distanziati. L'Inerzia cala sempre aumentando K, ma forma un 'gomito' in corrispondenza del vero numero di cluster."
        ),
        analogy = LText(
            "Adding 1st, 2nd, 3rd pizza delivery hubs cuts drive times dramatically; adding hubs 4–10 saves little extra distance.",
            "I primi 3 centri logistici dimezzano i tempi; aggiungerne altri migliora poco."
        ),
        formula = "J = \\sum_{k=1}^K \\sum_{x_i \\in C_k} \\|x_i - \\mu_k\\|_2^2",
        symbols = listOf(
            SymbolMeaning("J", LText("Inertia (always decreases as K increases).", "Inerzia (diminuisce sempre al crescere di K)."))
        ),
        workedExampleTitle = LText("Why you can't just minimize Inertia over K", "Perché non puoi semplicemente minimizzare J rispetto a K"),
        workedSteps = listOf(
            WorkedStep("At K = N (one cluster per point), J = 0!", LText("Trivial useless clustering!", "Clustering banale e inutile!")),
            WorkedStep("Look for Elbow + high Silhouette score ∈ [-1, 1]", LText("Balances tight clusters against clean separation.", "Bilancia compattezza e separazione."))
        ),
        mlConnection = LText(
            "K-Means vector quantization even powers fast vector database indexes (IVF-PQ) for billion-scale AI search.",
            "La quantizzazione K-Means alimenta gli indici veloci dei vector database (IVF) usati nell'IA."
        ),
        commonMistake = LText(
            "Using K-Means on crescent-moon shapes or wildly varying cluster sizes — K-Means assumes round, roughly equal-radius blobs!",
            "Usare K-Means su forme a mezzaluna o anelli concentrici: K-Means cerca solo sfere!"
        ),
        keyTakeaways = listOf(
            LText("K-Means++ prevents bad initialization; Elbow + Silhouette guide K.", "K-Means++ migliora l'avvio; Elbow e Silhouette guidano la scelta di K.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_dbscan_hier",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter J · Distance & Clustering", "Capitolo J · Distanze e Clustering"),
        title = LText("DBSCAN & Hierarchical Clustering", "DBSCAN e Clustering Gerarchico"),
        summary = LText(
            "Discover arbitrarily shaped clusters and detect noise outliers without specifying K upfront.",
            "Scopri cluster di forma qualsiasi e individua automaticamente gli outlier senza fissare K."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("ml_kmeans_elbow"),
        objectives = listOf(
            LText("Understand DBSCAN parameters ε (radius) and minPts.", "Comprendere i parametri ε (raggio) e minPts di DBSCAN."),
            LText("Read a hierarchical dendrogram merge tree.", "Leggere un dendrogramma gerarchico.")
        ),
        intuition = LText(
            "K-Means struggles with spiral or moon-shaped data and forces every outlier into a cluster. DBSCAN defines dense neighborhoods (at least minPts inside radius ε), connects overlapping dense regions into ANY shape, and flags lonely isolated points cleanly as Noise (-1)!",
            "DBSCAN collega regioni dense con almeno minPts punti nel raggio ε: trova automaticamente forme curve o ad anello, non richiede di fissare K e isola i punti solitari come Rumore!"
        ),
        analogy = LText(
            "Spotting crowds on a satellite city map: crowded streets merge into one festival cluster regardless of street shape; lone hikers stay unclustered.",
            "Seguire le strade affollate in città indipendentemente dalla forma curva, ignorando chi cammina isolato."
        ),
        formula = "|\\{q \\in \\mathcal{D} : d(p, q) \\le \\varepsilon\\}| \\ge \\text{minPts}",
        symbols = listOf(
            SymbolMeaning("\\varepsilon", LText("Neighborhood search radius.", "Raggio dell'intorno.")),
            SymbolMeaning("-1", LText("DBSCAN label assigned to isolated outlier points.", "Etichetta assegnata agli outlier."))
        ),
        workedExampleTitle = LText("Choosing between K-Means, DBSCAN & Agglomerative", "Scegliere tra K-Means, DBSCAN e Gerarchico"),
        workedSteps = listOf(
            WorkedStep("Compact blobs, huge N → K-Means", LText("Fast O(N·K) linear time.", "Veloce e scalabile.")),
            WorkedStep("Curved shapes + outliers → DBSCAN", LText("Finds arbitrary shapes & noise automatically.", "Trova forme arbitrarie e rumore."))
        ),
        mlConnection = LText(
            "Anomaly detection, spatial hotspot discovery, and unsupervised topic clustering (BERTopic + HDBSCAN) rely heavily on density clustering.",
            "Rilevamento anomalie e topic clustering moderno (HDBSCAN) usano proprio la densità locale."
        ),
        commonMistake = LText(
            "Running DBSCAN on datasets where Cluster A is super dense and Cluster B is diffuse — fixed ε struggles unless HDBSCAN is used.",
            "Usare un singolo ε fisso quando i cluster hanno densità molto diverse tra loro."
        ),
        keyTakeaways = listOf(
            LText("DBSCAN detects arbitrary shapes + noise without knowing K beforehand.", "DBSCAN trova forme arbitrarie e rumore senza conoscere K.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_svm_margins",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter K · Margins, Kernels & Boosting", "Capitolo K · Margini, Kernel e Boosting"),
        title = LText("Support Vector Machines & Max Margins", "Support Vector Machine e Margine Massimo"),
        summary = LText(
            "Draw the widest possible safety street separating classes — guided only by borderline support vectors.",
            "Traccia la strada più ampia possibile tra le classi — guidata solo dai punti di confine."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("f8_inequalities", "la2_dot_product"),
        objectives = listOf(
            LText("Explain why maximizing margin = minimizing ‖w‖².", "Spiegare perché massimizzare il margine equivale a minimizzare ‖w‖²."),
            LText("Understand Hinge Loss and slack C tradeoff.", "Comprendere Hinge Loss e il compromesso C.")
        ),
        intuition = LText(
            "Infinitely many straight lines can separate two clusters, yet one sitting right against a blue dot is brittle! An SVM widens the no-man's-land street (margin = 2/‖w‖) as wide as possible. Only the edge points touching the curb — Support Vectors — actually hold the line in place!",
            "Infinite rette possono separare due classi, ma la migliore massimizza la larghezza del corridoio libero (margine = 2/‖w‖). Solo i punti sul bordo del marciapiede (Support Vector) determinano il confine!"
        ),
        analogy = LText(
            "Paving the widest bike lane between two rows of parked cars: only the cars sticking furthest out limit the lane width.",
            "Tracciare la corsia più larga possibile tra due file di auto: contano solo le auto più vicine al bordo."
        ),
        formula = "\\min_{w,b} \\frac{1}{2}\\|\\mathbf{w}\\|_2^2 + C \\sum_i \\max\\big(0,\\; 1 - y_i(\\mathbf{w}\\cdot\\mathbf{x}_i + b)\\big)",
        symbols = listOf(
            SymbolMeaning("2/\\|\\mathbf{w}\\|", LText("Total margin street width.", "Larghezza totale del margine.")),
            SymbolMeaning("C", LText("Penalty for margin violations (soft margin).", "Penalità per le violazioni del margine."))
        ),
        workedExampleTitle = LText("Effect of C = 0.1 vs C = 100", "Effetto di C = 0,1 vs C = 100"),
        workedSteps = listOf(
            WorkedStep("Small C: wide forgiving margin, ignores 1 noisy outlier", LText("Better generalization when data overlaps.", "Generalizza meglio in presenza di rumore.")),
            WorkedStep("Huge C: tight boundary twisting around every outlier", LText("Higher overfitting risk.", "Maggior rischio di overfitting."))
        ),
        mlConnection = LText(
            "Linear SVMs remain remarkably fast and accurate baselines for high-dimensional sparse TF-IDF text classification.",
            "Le SVM lineari restano ottime baseline su testi TF-IDF ad alta dimensione."
        ),
        commonMistake = LText(
            "Using SVMs without scaling features first — margin geometry collapses along huge-scale axes!",
            "Usare SVM senza scalare prima le feature: distorce completamente il margine!"
        ),
        keyTakeaways = listOf(
            LText("Maximizing margin reduces ‖w‖ while Hinge loss ignores confident points beyond margin ≥ 1.", "Massimizzare il margine minimizza ‖w‖ e stabilizza i confini.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_kernel_trick",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter K · Margins, Kernels & Boosting", "Capitolo K · Margini, Kernel e Boosting"),
        title = LText("The Kernel Trick & RBF Boundaries", "Il Kernel Trick e Confini RBF"),
        summary = LText(
            "Solve circular or twisted non-linear boundaries using cheap pairwise similarity scores — without building infinite dimensions.",
            "Separa dati circolari o intrecciati con misure di similarità senza espandere esplicitamente le dimensioni."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("ml_svm_margins"),
        objectives = listOf(
            LText("See how lifting data via φ(x) makes rings linearly separable.", "Vedere come proiettare con φ(x) rende separabili anelli concentrici."),
            LText("Tune RBF kernel width γ safely.", "Regolare γ nel kernel RBF senza overfitting.")
        ),
        intuition = LText(
            "Draw a red circle surrounded by a blue ring on paper: no straight line separates them in 2D! Lift every point vertically to height z = x² + y² into 3D, and suddenly ONE flat plane slices cleanly between them! The Kernel Trick computes K(x, x') = exp(-γ‖x - x'‖²) directly in 2D as if you had taken dot products in infinite dimensions!",
            "Due cerchi concentrici non sono separabili da una retta in 2D, ma sollevandoli in 3D con z = x² + y² un piano piatto li divide! Il Kernel Trick calcola i prodotti scalari nello spazio espanso restando nei dati originali!"
        ),
        analogy = LText(
            "Seeing red and blue confetti mixed flat on a table — lift the table sharply and a sheet of glass easily slices higher confetti from lower!",
            "Sollevare i coriandoli al centro in verticale così un piano orizzontale li separa di netto."
        ),
        formula = "K_{\\text{RBF}}(\\mathbf{x}, \\mathbf{z}) = \\exp\\left(-\\gamma \\|\\mathbf{x} - \\mathbf{z}\\|_2^2\\right)",
        symbols = listOf(
            SymbolMeaning("\\gamma", LText("RBF decay speed: large γ gives tight local bubbles.", "Ampiezza dell'influenza: γ alto crea isole molto locali."))
        ),
        workedExampleTitle = LText("Similarity check at γ = 1", "Similarità con γ = 1"),
        workedSteps = listOf(
            WorkedStep("Identical points: ‖x - z‖ = 0 → K = exp(0) = 1.0", LText("Maximum similarity 1.", "Massima similarità = 1.")),
            WorkedStep("Far points: ‖x - z‖ = 3 → K = exp(-9) ≈ 0.0001", LText("Distant points barely influence each other.", "Punti lontani non si influenzano."))
        ),
        mlConnection = LText(
            "Kernel methods inspired Gaussian Processes and even modern linearized Attention kernels in Transformers!",
            "I kernel hanno ispirato i Gaussian Process e persino varianti di attenzione nei Transformer!"
        ),
        commonMistake = LText(
            "Cranking γ very large paints tiny isolated islands around every single training point (classic overfitting).",
            "Impostare γ enorme crea minuscole bolle attorno a ogni singolo punto di training (overfitting)."
        ),
        keyTakeaways = listOf(
            LText("Kernels replace explicit high-dim coordinates with similarity scores.", "I kernel sostituiscono coordinate esplicite con punteggi di similarità.")
        ),
        linkedLab = LabRoute.ML_CLASSIFY
    ),
    Lesson(
        id = "ml_gbdt_xgboost",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter K · Margins, Kernels & Boosting", "Capitolo K · Margini, Kernel e Boosting"),
        title = LText("Gradient Boosted Trees (GBDT)", "Alberi con Gradient Boosting (GBDT)"),
        summary = LText(
            "Why chaining shallow trees that fit remaining errors dominates real-world tabular datasets.",
            "Perché concatenare piccoli alberi sugli errori residui domina i dataset tabulari."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("mld_ensembles", "c2_gradient_descent"),
        objectives = listOf(
            LText("Trace how tree t+1 learns the residuals (y - ŷₜ).", "Seguire come l'albero t+1 apprende i residui (y - ŷₜ)."),
            LText("Combine shrinkage learning rate η with shallow max_depth.", "Combinare shrinkage η e alberi poco profondi.")
        ),
        intuition = LText(
            "Start with a naive guess ŷ₀ = average house price (say 200k). House #1 really costs 240k, so residual error is +40k! Train a tiny depth-3 tree to predict those leftover residuals, nudge predictions a small step η toward them, compute new residuals, and repeat 200 times. Each tiny tree performs gradient descent directly in function space!",
            "Parti dalla media (200k). La casa #1 vale 240k → residuo +40k. Allena un piccolo albero per prevedere quei residui, aggiorna di un piccolo passo η e ripeti! Ogni nuovo albero fa discesa del gradiente nello spazio delle funzioni!"
        ),
        analogy = LText(
            "Golfing toward the hole: Drive #1 gets within 20 meters; Putt #2 corrects the remaining 20 meters to 2 meters; Putt #3 taps it into the cup!",
            "Golf: ogni colpo successivo corregge esattamente la distanza rimasta fino alla buca!"
        ),
        formula = "F_m(x) = F_{m-1}(x) + \\eta \\, h_m(x),\\qquad r_{im} = y_i - F_{m-1}(x_i)",
        symbols = listOf(
            SymbolMeaning("r_{im}", LText("Residual error left over by earlier trees.", "Errore residuo lasciato dagli alberi precedenti.")),
            SymbolMeaning("\\eta", LText("Shrinkage rate (often 0.03–0.1) preventing over-correction.", "Tasso di apprendimento (spesso 0,03–0,1)."))
        ),
        workedExampleTitle = LText("2 additive boosting steps with η = 0.5", "2 passi di boosting con η = 0,5"),
        workedSteps = listOf(
            WorkedStep("True y = 100, F₀ = 60 → residual = +40", LText("Tree 1 learns +40.", "Albero 1 stima +40.")),
            WorkedStep("F₁ = 60 + 0.5(40) = 80 → residual shrinks to +20", LText("Half the gap closed cleanly without wild jumps!", "Metà divario colmato in modo morbido!"))
        ),
        mlConnection = LText(
            "XGBoost, LightGBM, and CatBoost implement fast histogram-based GBDT — consistently beating deep neural nets on structured tables under 1M rows.",
            "XGBoost, LightGBM e CatBoost restano allo stato dell'arte su tabelle strutturate."
        ),
        commonMistake = LText(
            "Growing deep trees inside GBDT + high η = instant training memorization. Keep boosting trees shallow (depth 3–8) and use early stopping!",
            "Usare alberi profondi nel boosting: gli alberi devono restare bassi (3–8) con early stopping!"
        ),
        keyTakeaways = listOf(
            LText("Boosting fits residuals sequentially with small shrinkage steps.", "Il boosting corregge i residui in sequenza a piccoli passi.")
        ),
        linkedLab = LabRoute.PROJECT_STUDIO
    ),
    Lesson(
        id = "ml_pca_tsne",
        moduleId = "mod_ml_algos",
        chapter = LText("Chapter L · Dimensionality & Maps", "Capitolo L · Riduzione Dimensionale"),
        title = LText("PCA vs t-SNE & UMAP Projections", "Proiezioni PCA vs t-SNE e UMAP"),
        summary = LText(
            "Compare linear global variance projection (PCA) against nonlinear local neighborhood maps (t-SNE/UMAP).",
            "Confronta la proiezione lineare globale (PCA) con mappe locali non lineari (t-SNE/UMAP)."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("adv_pca_rl_xai", "lad_svd_intro"),
        objectives = listOf(
            LText("Choose PCA for compression & linear interpretability vs UMAP/t-SNE for visualization.", "Scegliere PCA per compressione e UMAP/t-SNE per visualizzare cluster."),
            LText("Avoid misreading t-SNE cluster spacing or blob sizes.", "Evitare di interpretare male distanze e dimensioni in t-SNE.")
        ),
        intuition = LText(
            "PCA casts a straight linear shadow preserving big global variance — fast, invertible, and trustworthy on distances! Nonlinear t-SNE and UMAP instead focus on keeping nearby neighbors together while unfolding curved Swiss-roll manifolds cleanly into readable 2D islands.",
            "La PCA proietta linearmente preservando la varianza globale ed è invertibile. t-SNE e UMAP invece preservano i vicini locali srotolando superfici curve in isole leggibili in 2D!"
        ),
        analogy = LText(
            "PCA is a flat X-ray projection of a coiled wire; UMAP gently uncoils the wire flat on the table without snapping its links.",
            "PCA è una radiografia piatta; UMAP distende dolcemente una spirale mantenendo vicine le spire adiacenti."
        ),
        formula = "\\mathbf{z}_i = W_k^{\\top}(\\mathbf{x}_i - \\boldsymbol{\\mu}) \\quad (\\text{PCA projection to } k \\text{ dims})",
        symbols = listOf(
            SymbolMeaning("W_k", LText("Top k eigenvectors of covariance matrix.", "Primi k autovettori della covarianza."))
        ),
        workedExampleTitle = LText("PCA explained variance check", "Verifica varianza spiegata PCA"),
        workedSteps = listOf(
            WorkedStep("PC1 = 72%, PC2 = 24% → 96% total variance kept in 2D!", LText("Only 4% information lost compressing Iris 4D → 2D!", "Solo il 4% perso passando da 4D a 2D!")),
            WorkedStep("On t-SNE plots: don't interpret gap distance between distant islands!", LText("Perplexity scales neighborhoods dynamically.", "t-SNE non conserva le distanze assolute tra isole lontane."))
        ),
        mlConnection = LText(
            "Use our Embeddings Explorer & PCA Lab to inspect 2D projections and verify how much variance survives compression.",
            "Usa il Laboratorio PCA ed Esplora Embedding per ispezionare varianza spiegata e proiezioni 2D."
        ),
        commonMistake = LText(
            "Feeding t-SNE outputs into downstream production classifiers or reading t-SNE cluster diameters as variance!",
            "Usare le coordinate t-SNE come feature fisse o leggere le dimensioni dei cluster t-SNE come varianza reale!"
        ),
        keyTakeaways = listOf(
            LText("PCA = linear, fast, invertible; t-SNE/UMAP = nonlinear local visualization.", "PCA = lineare e invertibile; t-SNE/UMAP = visualizzazione locale non lineare.")
        ),
        linkedLab = LabRoute.PCA_DIM
    )
)
