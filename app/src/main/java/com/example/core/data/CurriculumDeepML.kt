package com.example.core.data

import com.example.core.localization.LText

val deepMLModule = CurriculumModule(
    id = "mod_ml_deep",
    stageNumber = 13,
    title = LText("Practical ML & Modern AI Deep Dive", "ML Pratico e IA Moderna Approfonditi"),
    subtitle = LText(
        "Overfitting, loss functions, regularization, trees, ensembles, NumPy vectorization & attention",
        "Overfitting, loss, regolarizzazione, alberi, ensemble, vettorizzazione NumPy e attenzione"
    ),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "mld_overfitting",
            moduleId = "mod_ml_deep",
            chapter = LText("Generalization", "Generalizzazione"),
            title = LText("Bias-Variance, Overfitting & Splits", "Bias-Varianza, Overfitting e Split"),
            summary = LText(
                "Why a model scoring 100% on training data can fail catastrophically on new inputs.",
                "Perché un modello con 100% sul training può fallire sui nuovi dati."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("ml1_concepts"),
            objectives = listOf(
                LText("Spot underfitting vs overfitting from train/val curves", "Riconoscere underfitting e overfitting dalle curve"),
                LText("Explain train/validation/test separation", "Spiegare la separazione train/validation/test")
            ),
            intuition = LText(
                "Underfitting is like memorizing zero rules and guessing straight lines through curved data. Overfitting is memorizing every single noisy training example instead of the true pattern.",
                "L'underfitting ignora il pattern. L'overfitting memorizza ogni singolo rumore del training invece della regola generale."
            ),
            analogy = LText(
                "Studying only the exact answers to last year's exam fails as soon as the questions change slightly.",
                "Imparare a memoria solo le risposte dell'esame scorso fallisce appena cambiano le domande."
            ),
            formula = "\\text{Gap} = E_{\\text{val}} - E_{\\text{train}}",
            symbols = listOf(
                SymbolMeaning("E_{train}", LText("Training error (seen data)", "Errore di training (dati visti)")),
                SymbolMeaning("E_{val}", LText("Validation error (unseen data)", "Errore di validazione (dati nuovi)"))
            ),
            workedSteps = listOf(
                WorkedStep("Degree 1: Train 0.35, Val 0.37", LText("Both high → Underfitting (high bias).", "Entrambi alti → Underfitting.")),
                WorkedStep("Degree 12: Train 0.01, Val 0.85", LText("Huge gap → Overfitting (high variance).", "Divario enorme → Overfitting."))
            ),
            mlConnection = LText(
                "Always evaluate model choices on validation data, and keep the test set untouched until final evaluation.",
                "Valuta sempre sul validation set e tieni il test set intatto fino alla fine."
            ),
            commonMistake = LText(
                "Scaling features on the whole dataset BEFORE splitting leaks validation statistics into training!",
                "Fare scaling prima dello split causa data leakage!"
            ),
            keyTakeaways = listOf(LText("Generalization matters more than training score.", "La generalizzazione conta più del punteggio di training.")),
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        Lesson(
            id = "mld_losses",
            moduleId = "mod_ml_deep",
            chapter = LText("Objectives", "Funzioni Obiettivo"),
            title = LText("Loss Functions: MSE & Cross-Entropy", "Funzioni di Loss: MSE e Cross-Entropy"),
            summary = LText(
                "Compare how regression and classification penalize wrong predictions.",
                "Confronta come regressione e classificazione penalizzano gli errori."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("algo1_linear_logistic"),
            objectives = listOf(
                LText("Choose MSE for regression and Cross-Entropy for classification", "Scegliere MSE per regressione e Cross-Entropy per classificazione")
            ),
            intuition = LText(
                "MSE measures squared distance for continuous numbers (like house prices). Cross-entropy severely punishes confident wrong probabilities — predicting 0.01 when the truth is 1 costs -ln(0.01) = 4.6!",
                "MSE misura l'errore quadratico per numeri continui. La Cross-Entropy punisce duramente le previsioni sicure ma sbagliate: -ln(0.01) = 4.6!"
            ),
            analogy = LText(
                "Being mildly unsure and wrong is fine; betting everything on the wrong horse hurts exponentially.",
                "Scommettere tutto sul cavallo sbagliato costa esponenzialmente di più."
            ),
            formula = "\\mathcal{L}_{\\text{BCE}} = -\\big[y\\ln(\\hat{p}) + (1-y)\\ln(1-\\hat{p})\\big]",
            symbols = listOf(
                SymbolMeaning("y", LText("True label (0 or 1)", "Etichetta reale (0 o 1)")),
                SymbolMeaning("\\hat{p}", LText("Predicted probability in (0, 1)", "Probabilità prevista in (0, 1)"))
            ),
            workedSteps = listOf(
                WorkedStep("y=1, p=0.9 → -ln(0.9) ≈ 0.105", LText("Small loss: confident and right!", "Loss bassa: sicuro e giusto!")),
                WorkedStep("y=1, p=0.1 → -ln(0.1) ≈ 2.303", LText("Large penalty: confident and wrong!", "Loss alta: sicuro e sbagliato!"))
            ),
            mlConnection = LText(
                "LLMs train on token-level cross-entropy loss across vocabularies of 32k–128k tokens.",
                "Gli LLM si addestrano minimizzando la cross-entropy sui token."
            ),
            commonMistake = LText(
                "Passing raw logits into ln() without softmax/sigmoid causes NaN errors.",
                "Passare logit grezzi a ln() senza sigmoid/softmax genera NaN."
            ),
            keyTakeaways = listOf(LText("Pick the loss matching your output type.", "Scegli la loss coerente con il tipo di output.")),
            linkedLab = LabRoute.ML_REGRESSION
        ),
        Lesson(
            id = "mld_regularization",
            moduleId = "mod_ml_deep",
            chapter = LText("Generalization", "Generalizzazione"),
            title = LText("L1 (Lasso) vs L2 (Ridge) Regularization", "Regolarizzazione L1 (Lasso) vs L2 (Ridge)"),
            summary = LText(
                "Discourage overly large weights to keep models smooth, simpler, and resistant to noise.",
                "Scoraggia pesi troppo grandi per mantenere i modelli semplici e resistenti al rumore."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("mld_overfitting"),
            objectives = listOf(
                LText("Contrast L2 weight shrinking vs L1 feature sparsity", "Confrontare riduzione pesi L2 e sparsità L1")
            ),
            intuition = LText(
                "Adding a penalty proportional to weight size forces the model to justify every large coefficient with real predictive gain. L2 smoothly shrinks weights toward zero; L1 can push useless weights to exact zero.",
                "Una penalità sulla grandezza dei pesi costringe il modello a giustificare coefficienti grandi. L2 li riduce gradualmente; L1 può portarli esattamente a zero."
            ),
            analogy = LText(
                "Budgeting luggage: L2 spreads weight evenly; L1 throws unnecessary items completely out of the bag.",
                "L2 distribuisce il peso; L1 elimina del tutto gli oggetti inutili."
            ),
            formula = "\\mathcal{L}_{\\text{reg}} = \\mathcal{L}_{\\text{data}} + \\lambda \\sum w_j^2",
            symbols = listOf(
                SymbolMeaning("\\lambda", LText("Regularization strength hyperparameter", "Forza della regolarizzazione")),
                SymbolMeaning("w_j", LText("Model weight parameter", "Peso del modello"))
            ),
            workedSteps = listOf(
                WorkedStep("w=[2, 0.5], λ=0.1", LText("L2 penalty = 0.1 × (4 + 0.25) = 0.425.", "Penalità L2 = 0.425."))
            ),
            mlConnection = LText(
                "In deep learning, L2 regularization is called weight decay (used in AdamW).",
                "Nel deep learning la regolarizzazione L2 è detta weight decay (usata in AdamW)."
            ),
            commonMistake = LText(
                "Forgetting to standardize features before regularization — unscaled features get penalized unevenly!",
                "Dimenticare di standardizzare le feature prima della regolarizzazione."
            ),
            keyTakeaways = listOf(LText("L2 shrinks smoothly; L1 creates sparsity.", "L2 riduce dolcemente; L1 crea sparsità.")),
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        Lesson(
            id = "mld_trees",
            moduleId = "mod_ml_deep",
            chapter = LText("Classical ML", "ML Classico"),
            title = LText("Decision Trees & Entropy / Gini", "Alberi Decisionali, Entropia e Gini"),
            summary = LText(
                "How trees choose the single best yes/no question at every node to separate classes.",
                "Come gli alberi scelgono la domanda sì/no migliore per separare le classi."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("algo2_knn_kmeans"),
            objectives = listOf(
                LText("Interpret Gini impurity (0 = pure, 0.5 = mixed binary)", "Interpretare impurità di Gini")
            ),
            intuition = LText(
                "Like playing 20 Questions: at each node, pick the threshold split that leaves the child groups as pure (mostly one class) as possible.",
                "Come il gioco delle 20 domande: ad ogni nodo scegli lo split che rende i gruppi figli più puri possibile."
            ),
            analogy = LText(
                "Sorting fruit: 'Is weight > 100g?' quickly separates cherries from apples.",
                "Separare frutta: 'Peso > 100g?' separa subito ciliegie e mele."
            ),
            formula = "Gini = 1 - \\sum_{c} p_c^2",
            symbols = listOf(
                SymbolMeaning("p_c", LText("Fraction of class c in the node", "Frazione della classe c nel nodo"))
            ),
            workedSteps = listOf(
                WorkedStep("Pure node: p=[1, 0] → 1 - 1 = 0", LText("Zero impurity!", "Impurità zero!")),
                WorkedStep("50/50 split: p=[0.5, 0.5] → 1 - 0.5 = 0.5", LText("Maximum binary uncertainty.", "Incertezza massima."))
            ),
            mlConnection = LText(
                "Decision trees don't require feature scaling and produce human-readable rules.",
                "Gli alberi non richiedono scaling delle feature e sono interpretabili."
            ),
            commonMistake = LText(
                "Letting a tree grow unlimited depth memorizes training noise perfectly.",
                "Lasciare un albero crescere senza limite memorizza il rumore."
            ),
            keyTakeaways = listOf(LText("Lower Gini/entropy = purer split.", "Gini minore = split più puro.")),
            linkedLab = LabRoute.ML_CLASSIFY
        ),
        Lesson(
            id = "mld_ensembles",
            moduleId = "mod_ml_deep",
            chapter = LText("Classical ML", "ML Classico"),
            title = LText("Ensembles: Bagging, Forests & Boosting", "Ensemble: Bagging, Foreste e Boosting"),
            summary = LText(
                "Combine many weak learners to beat almost any single decision tree.",
                "Combina molti modelli semplici per battere qualsiasi singolo albero."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("mld_trees"),
            objectives = listOf(
                LText("Distinguish parallel bagging (Random Forest) vs sequential boosting", "Distinguere bagging parallelo e boosting sequenziale")
            ),
            intuition = LText(
                "Random Forests grow many independent trees on random subsets and vote — averaging cancels individual mistakes. Boosting trains trees sequentially, where each new tree focuses specifically on fixing earlier errors.",
                "Le Random Forest votano tra tanti alberi indipendenti. Il Boosting allena alberi in sequenza, ognuno per correggere gli errori del precedente."
            ),
            analogy = LText(
                "Bagging = asking 100 doctors independently and taking majority vote. Boosting = a specialist team reviewing only the hardest cases previous doctors missed.",
                "Bagging = voto di 100 medici indipendenti. Boosting = specialisti che studiano i casi sbagliati."
            ),
            formula = "\\hat{y}_{\\text{forest}} = \\frac{1}{T}\\sum_{t=1}^{T} f_t(x)",
            symbols = listOf(
                SymbolMeaning("T", LText("Number of trees in the ensemble", "Numero di alberi nell'ensemble"))
            ),
            workedSteps = listOf(
                WorkedStep("3 trees predict [0.7, 0.8, 0.6] → mean = 0.70", LText("Smoother and lower variance than any single tree.", "Più stabile di un singolo albero."))
            ),
            mlConnection = LText(
                "Gradient boosted trees (XGBoost, LightGBM) still dominate most tabular data competitions.",
                "Gli alberi boosted dominano ancora oggi sui dati tabulari."
            ),
            commonMistake = LText(
                "Setting boosting learning rate too high causes rapid overfitting.",
                "Un learning rate troppo alto nel boosting causa rapido overfitting."
            ),
            keyTakeaways = listOf(LText("Bagging lowers variance; Boosting lowers bias.", "Il bagging riduce varianza; il boosting riduce bias.")),
            linkedLab = LabRoute.PROJECT_STUDIO
        ),
        Lesson(
            id = "mld_numpy_vec",
            moduleId = "mod_ml_deep",
            chapter = LText("Python & NumPy", "Python e NumPy"),
            title = LText("NumPy Vectorization & Broadcasting", "Vettorizzazione e Broadcasting in NumPy"),
            summary = LText(
                "Replace slow Python for-loops with clean, fast array math matching linear algebra notation.",
                "Sostituisci i cicli Python lenti con calcolo vettoriale veloce e leggibile."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("lad_scalars_tensors"),
            objectives = listOf(
                LText("Use broadcasting rules like (m, n) + (n,)", "Usare il broadcasting come (m, n) + (n,)")
            ),
            intuition = LText(
                "Instead of looping over 1,000 rows in Python, NumPy hands the entire array to compiled C/SIMD loops at once. Broadcasting automatically stretches compatible 1D bias vectors across every row.",
                "NumPy esegue l'operazione sull'intero array in C/SIMD in una volta sola. Il broadcasting adatta automaticamente un vettore di bias su ogni riga."
            ),
            analogy = LText(
                "Stamping an entire sheet of labels at once instead of writing each sticker by hand.",
                "Stampare un intero foglio di etichette in un colpo solo."
            ),
            formula = "Y = XW + \\mathbf{b}",
            symbols = listOf(
                SymbolMeaning("X", LText("Batch matrix (batch, in_features)", "Batch di dati")),
                SymbolMeaning("b", LText("Bias vector (out_features,) broadcast per row", "Vettore bias adattato per riga"))
            ),
            workedSteps = listOf(
                WorkedStep("X shape (4, 3), W shape (3, 2) → (4, 2)", LText("Matrix multiply produces 4 rows × 2 outputs.", "Il prodotto dà shape (4, 2).")),
                WorkedStep("+ b shape (2,) → (4, 2)", LText("Broadcasts b onto all 4 rows cleanly.", "Adatta b su tutte le 4 righe."))
            ),
            numpy = NumPySnippet(
                "import numpy as np\nX = np.ones((4, 3))\nW = np.full((3, 2), 0.5)\nb = np.array([1.0, -1.0])\nY = X @ W + b  # shape (4, 2)",
                LText("Notice zero loops needed — run this in Python on your computer to verify Y.", "Zero cicli necessari — provalo sul tuo computer.")
            ),
            mlConnection = LText(
                "GPUs accelerate vectorized tensor ops hundreds of times faster than scalar Python loops.",
                "Le GPU accelerano operazioni vettorizzate centinaia di volte più dei cicli Python."
            ),
            commonMistake = LText(
                "Unintended broadcasting between (n,) and (n, 1) accidentally creates an (n, n) matrix!",
                "Un broadcasting involontario tra (n,) e (n, 1) crea una matrice (n, n)!"
            ),
            keyTakeaways = listOf(LText("Vectorize math to match formulas and run fast.", "Vettorizza per velocità e chiarezza."))
        ),
        Lesson(
            id = "mld_eval_metrics",
            moduleId = "mod_ml_deep",
            chapter = LText("Model Evaluation", "Valutazione Modelli"),
            title = LText("Precision, Recall, F1 & Imbalanced Data", "Precision, Recall, F1 e Dati Sbilanciati"),
            summary = LText(
                "Why accuracy lies on rare events and how to choose the right classification metric.",
                "Perché l'accuracy inganna sugli eventi rari e come scegliere la metrica giusta."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("adv_eval"),
            objectives = listOf(
                LText("Compute Precision and Recall from TP, FP, FN", "Calcolare Precision e Recall da TP, FP, FN")
            ),
            intuition = LText(
                "If only 1% of emails are fraud, predicting 'never fraud' gets 99% accuracy while catching 0% of fraud! Precision asks 'of all alarms I raised, how many were real?' Recall asks 'of all real cases, how many did I catch?'",
                "Se l'1% è frode, dire sempre 'no' dà il 99% di accuracy ma prende 0 frodi! Precision = allarmi veri / allarmi totali. Recall = frodi trovate / frodi reali."
            ),
            analogy = LText(
                "Precision measures false alarms; Recall measures missed dangers.",
                "Precision misura i falsi allarmi; Recall misura i pericoli mancati."
            ),
            formula = "P = \\frac{TP}{TP + FP},\\quad R = \\frac{TP}{TP + FN},\\quad F_1 = \\frac{2PR}{P+R}",
            symbols = listOf(
                SymbolMeaning("TP", LText("True Positives (caught real cases)", "Veri Positivi")),
                SymbolMeaning("FP", LText("False Positives (false alarms)", "Falsi Positivi")),
                SymbolMeaning("FN", LText("False Negatives (missed real cases)", "Falsi Negativi"))
            ),
            workedSteps = listOf(
                WorkedStep("TP=8, FP=2, FN=4", LText("Precision = 8/10 = 0.80, Recall = 8/12 ≈ 0.67.", "Precision = 0.80, Recall ≈ 0.67."))
            ),
            mlConnection = LText(
                "Medical screening prioritizes high Recall; spam filters prioritize high Precision.",
                "Lo screening medico privilegia Recall; l'antispam privilegia Precision."
            ),
            commonMistake = LText(
                "Optimizing accuracy alone when one class dominates 95% of samples.",
                "Usare solo l'accuracy quando una classe domina il 95% dei casi."
            ),
            keyTakeaways = listOf(LText("Always inspect the confusion matrix first.", "Controlla sempre prima la matrice di confusione.")),
            linkedLab = LabRoute.DIAGNOSTICS
        ),
        Lesson(
            id = "mld_attention_qkv",
            moduleId = "mod_ml_deep",
            chapter = LText("Modern AI", "IA Moderna"),
            title = LText("Self-Attention Q, K, V Intuition", "Intuizione Self-Attention Q, K, V"),
            summary = LText(
                "Understand Queries, Keys, and Values as a soft, differentiable database lookup.",
                "Comprendi Query, Key e Value come una ricerca morbida e differenziabile."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 10,
            prerequisites = listOf("tr_attention", "lad_cosine_sim"),
            objectives = listOf(
                LText("Trace how Q·Kᵀ / √d_k creates attention weights", "Seguire come Q·Kᵀ / √d_k genera i pesi di attenzione")
            ),
            intuition = LText(
                "Every word asks a question (Query), advertises what it offers (Key), and holds content to share (Value). Dot product measures how well a Query matches each Key; softmax turns scores into weights summing to 1.",
                "Ogni parola fa una domanda (Query), offre un'etichetta (Key) e trasporta contenuto (Value). Il prodotto scalare misura la compatibilità; softmax converte i punteggi in pesi."
            ),
            analogy = LText(
                "Searching a library: your search query matches book spine labels (keys) to blend together the best matching book pages (values).",
                "Come cercare in biblioteca: confronti la domanda con i titoli (key) per pesare le pagine migliori (value)."
            ),
            formula = "\\text{Attention}(Q,K,V) = \\text{softmax}\\!\\left(\\frac{QK^{\\top}}{\\sqrt{d_k}}\\right)V",
            symbols = listOf(
                SymbolMeaning("Q, K, V", LText("Query, Key, Value matrices", "Matrici Query, Key, Value")),
                SymbolMeaning("\\sqrt{d_k}", LText("Scaling preventing softmax saturation", "Fattore di scala che evita la saturazione"))
            ),
            workedSteps = listOf(
                WorkedStep("Q·Kᵀ scores = [2, 0] → softmax = [0.88, 0.12]", LText("Strongly focuses on token 1 (88%) over token 2 (12%).", "Si concentra all'88% sul token 1."))
            ),
            mlConnection = LText(
                "This single equation powers modern language models, vision transformers, and multimodal AI.",
                "Questa singola equazione alimenta gli LLM moderni e i Vision Transformer."
            ),
            commonMistake = LText(
                "Skipping the 1/√d_k scaling factor causes huge dot products and tiny gradients in softmax.",
                "Omettere 1/√d_k fa saturare il softmax e annulla i gradienti."
            ),
            keyTakeaways = listOf(LText("Attention blends Values using Query–Key alignment.", "L'attenzione combina i Value in base al match Query–Key.")),
            linkedLab = LabRoute.TRANSFORMERS
        )
    )
)
