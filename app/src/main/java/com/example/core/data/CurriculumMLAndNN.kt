package com.example.core.data

import com.example.core.localization.LText

val mlFoundationsModule = CurriculumModule(
    id = "mod_ml_foundations",
    stageNumber = 5,
    title = LText("Machine Learning Foundations", "Fondamenti di Machine Learning"),
    subtitle = LText(
        "AI vs ML vs Deep Learning, datasets, features, labels, overfitting & evaluation",
        "IA vs ML vs Deep Learning, dataset, feature, etichette, overfitting e valutazione"
    ),
    difficulty = Difficulty.BEGINNER,
    lessons = listOf(
        Lesson(
            id = "ml1_concepts",
            moduleId = "mod_ml_foundations",
            chapter = LText("Chapter 1 · The Big Picture", "Capitolo 1 · Il Quadro Generale"),
            title = LText("How Machines Actually Learn", "Come Imparano Davvero le Macchine"),
            summary = LText(
                "Separate hype from reality: models, features, labels, parameters & hyperparameters.",
                "Separa il mito dalla realtà: modelli, feature, label, parametri e iperparametri."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 9,
            prerequisites = listOf("s1_descriptive"),
            objectives = listOf(
                LText("Distinguish AI, ML, and Deep Learning clearly.", "Distinguere chiaramente IA, ML e Deep Learning."),
                LText("Tell parameters apart from hyperparameters and supervised from unsupervised.", "Distinguere parametri da iperparametri e supervised da unsupervised.")
            ),
            intuition = LText(
                "In traditional programming, YOU write explicit rules (if area > 100 then price > 300k). In machine learning, you show the computer examples — pairs of input features and target labels — and an optimization loop discovers the mathematical rules automatically.",
                "Nella programmazione tradizionale scrivi TU le regole esplicite. Nel machine learning mostri al computer tanti esempi (feature e label) e un algoritmo di ottimizzazione scopre da solo le regole matematiche."
            ),
            analogy = LText(
                "Supervised learning is studying with an answer key (you check your guesses against true labels). Unsupervised learning is sorting a messy drawer of socks by color without anyone telling you the names of the groups!",
                "L'apprendimento supervisionato è studiare con le soluzioni. Quello non supervisionato è ordinare calzini spaiati per colore senza etichette!"
            ),
            formula = "\\mathcal{D} = \\{(x_1, y_1), (x_2, y_2), \\ldots, (x_n, y_n)\\}",
            symbols = listOf(
                SymbolMeaning("xᵢ", LText("Feature vector (inputs like area, rooms).", "Vettore di feature (input come m², stanze).")),
                SymbolMeaning("yᵢ", LText("True label or target value (like price or species).", "Etichetta reale o valore target.")),
                SymbolMeaning("θ / w,b", LText("Parameters learned during training.", "Parametri appresi durante l'addestramento."))
            ),
            workedExampleTitle = LText("Parameters vs Hyperparameters", "Parametri vs Iperparametri"),
            workedSteps = listOf(
                WorkedStep("Parameters: w, b, neuron weights", LText("Adjusted automatically by training data.", "Modificati automaticamente dai dati.")),
                WorkedStep("Hyperparameters: learning rate η, K, tree depth", LText("Chosen by YOU before training begins.", "Scelti da TE prima di iniziare."))
            ),
            numpy = NumPySnippet(
                code = "# Standard 80/20 split with NumPy\nidx = np.random.default_rng(42).permutation(len(X))\ncut = int(0.8 * len(X))\nX_train, X_test = X[idx[:cut]], X[idx[cut:]]",
                explanation = LText(
                    "Always hide a test set until the very end so you measure real generalization — never peek!",
                    "Tieni sempre nascosto un set di test fino alla fine per misurare la vera generalizzazione!"
                )
            ),
            mlConnection = LText(
                "Underfitting means the model is too simple to capture patterns (high bias). Overfitting means it memorized training noise instead of learning general rules (high variance).",
                "Underfitting: modello troppo semplice. Overfitting: memorizza il rumore del training invece di generalizzare."
            ),
            commonMistake = LText(
                "High training accuracy alone does NOT mean a good model! Always check unseen test data to catch overfitting and avoid data leakage.",
                "Un'alta precisione sul training NON significa un buon modello! Controlla sempre dati mai visti per evitare overfitting e data leakage."
            ),
            keyTakeaways = listOf(
                LText("Regression predicts numbers; Classification predicts categories; Clustering finds groups.", "Regressione prevede numeri; Classificazione categorie; Clustering trova gruppi."),
                LText("Split data into Train / Validation / Test to evaluate honestly.", "Dividi i dati in Train / Validation / Test per valutare onestamente.")
            ),
            linkedLab = LabRoute.DATASETS,
            glossaryIds = listOf("feature", "label", "overfitting", "hyperparameter"),
            check = KnowledgeCheck(
                question = LText("Which one is a HYPERPARAMETER (chosen by you before training)?", "Quale tra questi è un IPERPARAMETRO (scelto prima del training)?"),
                options = listOf(LText("Learning rate η", "Learning rate η"), LText("Learned slope w", "Pendenza appresa w"), LText("Trained neural weight", "Peso appreso della rete")),
                correctIndex = 0,
                hint = LText("Which value is set BEFORE gradient descent starts updating anything?", "Quale valore imposti PRIMA che inizi la discesa del gradiente?"),
                explanation = LText("Learning rate η is a hyperparameter set by the human. Weights w and biases b are learned parameters.", "Il learning rate η è un iperparametro. Pesi w e bias b sono parametri appresi.")
            )
        )
    )
)

val mlAlgorithmsModule = CurriculumModule(
    id = "mod_ml_algos",
    stageNumber = 6,
    title = LText("Core ML Algorithms", "Algoritmi ML Fondamentali"),
    subtitle = LText(
        "Linear & logistic regression, KNN, K-Means, decision trees & Naive Bayes",
        "Regressione lineare e logistica, KNN, K-Means, alberi decisionali e Naive Bayes"
    ),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "algo1_linear_logistic",
            moduleId = "mod_ml_algos",
            chapter = LText("Chapters A–B · Regression & Classification", "Capitoli A–B · Regressione e Classificazione"),
            title = LText("Linear & Logistic Regression", "Regressione Lineare e Logistica"),
            summary = LText(
                "Predict continuous prices with a line — and class probabilities with a sigmoid.",
                "Prevedi prezzi continui con una retta — e probabilità di classe con una sigmoide."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 11,
            prerequisites = listOf("c2_gradient_descent", "ml1_concepts"),
            objectives = listOf(
                LText("Measure regression fit with MSE and MAE.", "Misurare l'errore di regressione con MSE e MAE."),
                LText("Explain why logistic regression classifies using sigmoid(z) and a threshold.", "Spiegare perché la regressione logistica classifica usando sigmoide e soglia.")
            ),
            intuition = LText(
                "Linear regression slides and tilts a line y = wx + b until average squared vertical gap (MSE) is smallest. Logistic regression computes the same linear score z = w·x + b, then squashes z through the S-shaped sigmoid function so it always lies between 0 and 1 — turning it into a probability!",
                "La regressione lineare muove la retta y = wx + b finché lo scarto quadratico medio (MSE) è minimo. La regressione logistica calcola z = w·x + b e lo comprime con la sigmoide a forma di S tra 0 e 1, trasformandolo in una probabilità!"
            ),
            analogy = LText(
                "A dimmer switch vs a light switch: linear regression outputs any brightness (price = 215.4k€). Logistic regression outputs the probability a switch should be ON (e.g., 0.87 chance of spam), and a threshold like 0.5 flips the decision.",
                "La regressione lineare restituisce un valore continuo (es. prezzo). La logistica restituisce una probabilità (es. 0,87 di essere spam) e una soglia come 0,5 decide la classe."
            ),
            formula = "\\MSE = \\frac{1}{n}\\sum_{i=1}^{n}(\\hat{y}_i - y_i)^2 \\qquad \\sigma(z) = \\frac{1}{1 + e^{-z}}",
            symbols = listOf(
                SymbolMeaning("ŷᵢ", LText("Model prediction for sample i.", "Previsione del modello per il dato i.")),
                SymbolMeaning("σ(z)", LText("Sigmoid probability between 0 and 1.", "Probabilità sigmoide tra 0 e 1.")),
                SymbolMeaning("threshold", LText("Cutoff (default 0.5) turning probability into class 0 or 1.", "Soglia (default 0,5) che assegna classe 0 o 1."))
            ),
            workedExampleTitle = LText("Evaluate sigmoid at z = -2, 0, +2", "Valuta la sigmoide per z = -2, 0, +2"),
            workedSteps = listOf(
                WorkedStep("σ(-2) ≈ 0.12  (confident class 0)", LText("Negative scores map below 0.5.", "Punteggi negativi vanno sotto 0,5.")),
                WorkedStep("σ(0) = 0.50   (exact decision boundary)", LText("Right on the fence between classes.", "Esattamente sul confine tra le classi.")),
                WorkedStep("σ(+2) ≈ 0.88  (confident class 1)", LText("Positive scores map above 0.5.", "Punteggi positivi vanno sopra 0,5."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\ndef sigmoid(z):\n    return 1.0 / (1.0 + np.exp(-z))\nprint(np.round(sigmoid(np.array([-2, 0, 2])), 2))",
                explanation = LText("Output is [0.12, 0.5, 0.88]. In production code, clip z to avoid overflow.", "Output: [0.12, 0.5, 0.88]. Nel codice reale si gestisce z molto grande/piccolo per stabilità.")
            ),
            mlConnection = LText(
                "Despite the name 'regression', logistic regression is one of the most popular, interpretable binary classifiers ever invented.",
                "Nonostante il nome 'regressione', la regressione logistica è uno dei classificatori binari più usati e interpretabili."
            ),
            commonMistake = LText(
                "Lowering the threshold below 0.5 catches MORE positives (higher recall) but also raises false alarms!",
                "Abbassare la soglia sotto 0,5 trova più positivi ma aumenta anche i falsi allarmi!"
            ),
            keyTakeaways = listOf(
                LText("MSE squares residuals, penalizing large errors strongly.", "MSE eleva al quadrato gli errori penalizzando quelli grandi."),
                LText("Binary cross-entropy pairs naturally with sigmoid probabilities.", "La binary cross-entropy si abbina naturalmente alla sigmoide.")
            ),
            linkedLab = LabRoute.ML_REGRESSION,
            glossaryIds = listOf("linear_regression", "sigmoid", "loss_function"),
            check = KnowledgeCheck(
                question = LText("What is σ(0), the output of the sigmoid function at z = 0?", "Quanto vale σ(0), l'output della sigmoide per z = 0?"),
                options = listOf(LText("0.5", "0,5"), LText("0.0", "0,0"), LText("1.0", "1,0"), LText("-1.0", "-1,0")),
                correctIndex = 0,
                hint = LText("e⁰ = 1, so calculate 1 / (1 + 1).", "e⁰ = 1, quindi calcola 1 / (1 + 1)."),
                explanation = LText("1 / (1 + e⁰) = 1 / 2 = 0.5 — right on the decision boundary.", "1 / (1 + e⁰) = 1 / 2 = 0,5 — esattamente sul confine decisionale.")
            )
        ),
        Lesson(
            id = "algo2_knn_kmeans",
            moduleId = "mod_ml_algos",
            chapter = LText("Chapters C–F · Neighbors, Clusters & Trees", "Capitoli C–F · Vicini, Cluster e Alberi"),
            title = LText("KNN, K-Means, Trees & Naive Bayes", "KNN, K-Means, Alberi e Naive Bayes"),
            summary = LText(
                "Four intuitive, geometry-first algorithms you can inspect point by point.",
                "Quattro algoritmi intuitivi e geometrici che puoi ispezionare punto per punto."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 12,
            prerequisites = listOf("la3_norms_proj", "s2_prob_bayes"),
            objectives = listOf(
                LText("Contrast supervised KNN with unsupervised K-Means.", "Confrontare KNN (supervisionato) con K-Means (non supervisionato)."),
                LText("Read Gini impurity, information gain, and Naive Bayes independence.", "Leggere impurità di Gini, guadagno informativo e indipendenza Naive Bayes.")
            ),
            intuition = LText(
                "• KNN says: 'Tell me who your K closest labeled neighbors are, and I'll predict their majority vote.'\n• K-Means has NO labels — it places K centroids, assigns each point to its nearest centroid, moves each centroid to the average of its points, and repeats until settled.\n• Decision Trees ask sharp yes/no split questions to reduce impurity (Gini or Entropy).\n• Naive Bayes multiplies word probabilities assuming features act independently given the class.",
                "• KNN: 'Dimmi chi sono i tuoi K vicini più prossimi e voterò la loro maggioranza.'\n• K-Means non ha etichette: posiziona K centroidi, assegna i punti al più vicino, aggiorna i centroidi alla media e ripete.\n• Alberi Decisionali: fanno domande sì/no per ridurre l'impurità (Gini o Entropia).\n• Naive Bayes: moltiplica le probabilità assumendo feature indipendenti."
            ),
            analogy = LText(
                "KNN is asking the 3 closest houses on your street what they sold for. K-Means is placing 3 coffee kiosks in a park so every visitor has the shortest walk to one of them.",
                "KNN è chiedere alle 3 case più vicine quanto valgono. K-Means è posizionare 3 chioschi in un parco così ognuno ha il tragitto più breve."
            ),
            formula = "\\text{Gini} = 1 - \\sum_{i} p_i^2 \\qquad H = -\\sum_{i} p_i \\log_2(p_i)",
            symbols = listOf(
                SymbolMeaning("K (KNN)", LText("Number of nearest neighbors voting.", "Numero di vicini che votano.")),
                SymbolMeaning("K (K-Means)", LText("Number of clusters to discover.", "Numero di cluster da scoprire.")),
                SymbolMeaning("Gini = 0", LText("A perfectly pure node (all same class).", "Un nodo perfettamente puro (tutti stessa classe)."))
            ),
            workedExampleTitle = LText("Gini impurity of a mixed vs pure group", "Impurità di Gini di un gruppo misto vs puro"),
            workedSteps = listOf(
                WorkedStep("50% A, 50% B → Gini = 1 - (0.5² + 0.5²) = 0.5", LText("Maximum impurity for 2 classes.", "Massima impurità per 2 classi.")),
                WorkedStep("100% A, 0% B → Gini = 1 - (1² + 0²) = 0", LText("Completely pure — no split needed!", "Completamente puro — nessuno split necessario!"))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nprobs = np.array([0.5, 0.5])\ngini = 1.0 - np.sum(probs**2)\nentropy = -np.sum(probs * np.log2(probs))\nprint(gini, entropy)  # 0.5 1.0",
                explanation = LText("Both Gini and Entropy peak when classes are split 50/50 and drop to 0 when pure.", "Sia Gini sia Entropia toccano il massimo al 50/50 e scendono a 0 quando il gruppo è puro.")
            ),
            mlConnection = LText(
                "Modern powerhouse models like Random Forests and Gradient Boosted Trees are ensembles built by combining dozens or hundreds of simple decision trees!",
                "Modelli potentissimi come Random Forest e Gradient Boosting sono insiemi di decine o centinaia di alberi decisionali!"
            ),
            commonMistake = LText(
                "Setting K = 1 in KNN memorizes noise (overfitting). Letting a decision tree grow too deep does the exact same thing.",
                "Usare K = 1 in KNN memorizza il rumore (overfitting). Anche un albero troppo profondo fa lo stesso errore."
            ),
            keyTakeaways = listOf(
                LText("Scale features before distance-based KNN and K-Means.", "Scala sempre le feature prima di KNN e K-Means."),
                LText("Naive Bayes works remarkably well even when independence is only approximate.", "Naive Bayes funziona sorprendentemente bene anche se l'indipendenza è approssimata.")
            ),
            linkedLab = LabRoute.ML_CLASSIFY,
            glossaryIds = listOf("knn", "k_means", "decision_tree", "naive_bayes"),
            check = KnowledgeCheck(
                question = LText("What is the Gini impurity when ALL samples in a node belong to the same class?", "Quanto vale l'impurità di Gini quando tutti i dati in un nodo hanno la stessa classe?"),
                options = listOf(LText("0.0 (pure)", "0,0 (puro)"), LText("0.5", "0,5"), LText("1.0", "1,0")),
                correctIndex = 0,
                hint = LText("Calculate 1 - 1².", "Calcola 1 - 1²."),
                explanation = LText("When p = 1.0, Gini = 1 - 1² = 0: zero uncertainty!", "Quando p = 1,0, Gini = 1 - 1² = 0: zero incertezza!")
            )
        )
    )
)

val neuralNetworksModule = CurriculumModule(
    id = "mod_neural_nets",
    stageNumber = 7,
    title = LText("Neural Networks", "Reti Neurali"),
    subtitle = LText(
        "Artificial neurons, activations, architecture, forward pass, loss & backpropagation",
        "Neuroni artificiali, attivazioni, architettura, forward pass, loss e backpropagation"
    ),
    difficulty = Difficulty.ADVANCED,
    lessons = listOf(
        Lesson(
            id = "nn1_neurons_activations",
            moduleId = "mod_neural_nets",
            chapter = LText("Chapters A–C · Neurons & Activations", "Capitoli A–C · Neuroni e Attivazioni"),
            title = LText("The Artificial Neuron & Activations", "Il Neurone Artificiale e le Attivazioni"),
            summary = LText(
                "One tiny neuron is just a dot product, a bias, and a bending activation curve.",
                "Un singolo neurone è solo un prodotto scalare, un bias e una funzione di attivazione."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 9,
            prerequisites = listOf("la2_dot_product", "algo1_linear_logistic"),
            objectives = listOf(
                LText("Trace z = w·x + b and a = φ(z) inside one neuron.", "Seguire z = w·x + b e a = φ(z) dentro un neurone."),
                LText("Compare Sigmoid, Tanh, ReLU, Leaky ReLU & Softmax.", "Confrontare Sigmoid, Tanh, ReLU, Leaky ReLU e Softmax.")
            ),
            intuition = LText(
                "Without nonlinear activation functions, stacking 100 layers of straight-line math only produces ONE straight line — it could never solve curves like XOR! Activation functions like ReLU (turn negatives to 0) and Tanh (bend smoothly between -1 and 1) give neural networks the power to fold and curve space.",
                "Senza attivazioni non lineari, impilare 100 strati lineari equivarrebbe comunque a UNA sola retta (incapace di risolvere XOR!). Funzioni come ReLU e Tanh permettono alla rete di curvare lo spazio."
            ),
            analogy = LText(
                "Think of a neuron as a tiny decision committee: each input votes multiplied by its importance (weight w), a bias shifts how skeptical the committee is, and the activation decides how loudly to pass the result onward.",
                "Pensa al neurone come a un piccolo comitato: ogni input vota pesato per la sua importanza, il bias regola lo scetticismo, e l'attivazione decide quanto forte passare il segnale."
            ),
            formula = "z = \\sum_{i=1}^{n} w_i x_i + b \\qquad a = \\varphi(z) \\qquad \\ReLU(z) = \\max(0, z)",
            symbols = listOf(
                SymbolMeaning("wᵢ", LText("Weight for input xᵢ.", "Peso dell'input xᵢ.")),
                SymbolMeaning("b", LText("Bias term (threshold offset).", "Bias (soglia di spostamento).")),
                SymbolMeaning("φ", LText("Activation function (ReLU, Tanh, Sigmoid…).", "Funzione di attivazione."))
            ),
            workedExampleTitle = LText("Neuron with x=[2, -1], w=[0.5, 1.5], b=1, ReLU", "Neurone con x=[2, -1], w=[0.5, 1.5], b=1, ReLU"),
            workedSteps = listOf(
                WorkedStep("z = (0.5)(2) + (1.5)(-1) + 1", LText("Weighted sum plus bias.", "Somma pesata più bias.")),
                WorkedStep("z = 1.0 - 1.5 + 1.0 = 0.5", LText("Compute inner score z.", "Calcola il punteggio z.")),
                WorkedStep("a = ReLU(0.5) = 0.5", LText("Since 0.5 > 0, ReLU passes it right through!", "Poiché 0,5 > 0, ReLU lo lascia passare!"))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nx, w, b = np.array([2.0, -1.0]), np.array([0.5, 1.5]), 1.0\nz = np.dot(w, x) + b\na = np.maximum(0, z)  # ReLU\nprint(z, a)  # 0.5 0.5",
                explanation = LText("One dot product plus np.maximum(0, z) builds a working ReLU neuron.", "Un prodotto scalare e np.maximum costruiscono un vero neurone ReLU.")
            ),
            mlConnection = LText(
                "Softmax is placed at the final output layer of multi-class classifiers to convert raw logits into probabilities summing cleanly to 1.0.",
                "La Softmax si mette sullo strato finale per trasformare punteggi grezzi in probabilità la cui somma è esattamente 1,0."
            ),
            commonMistake = LText(
                "ReLU outputs 0 for ALL negative inputs — if a neuron's weights push z permanently negative, it 'dies' (zero gradient). Leaky ReLU fixes this with a tiny 0.1 slope.",
                "ReLU restituisce 0 per tutti i valori negativi: se un neurone resta sempre negativo smette di aggiornarsi. Leaky ReLU risolve con una pendenza di 0,1."
            ),
            keyTakeaways = listOf(
                LText("Nonlinear activations let networks bend decision boundaries.", "Le attivazioni non lineari curvano i confini decisionali."),
                LText("Softmax outputs probabilities summing to 100%.", "Softmax produce probabilità che sommano al 100%.")
            ),
            linkedLab = LabRoute.NEURAL_NET,
            glossaryIds = listOf("activation_function", "relu", "softmax"),
            check = KnowledgeCheck(
                question = LText("What is Leaky ReLU(-4) with negative slope 0.1?", "Quanto vale Leaky ReLU(-4) con pendenza negativa 0,1?"),
                options = listOf(LText("-0.4", "-0,4"), LText("0.0", "0,0"), LText("-4.0", "-4,0"), LText("0.4", "0,4")),
                correctIndex = 0,
                hint = LText("Multiply -4 by 0.1.", "Moltiplica -4 per 0,1."),
                explanation = LText("For negative inputs, Leaky ReLU scales by 0.1: -4 × 0.1 = -0.4.", "Per input negativi Leaky ReLU moltiplica per 0,1: -4 × 0,1 = -0,4.")
            )
        ),
        Lesson(
            id = "nn2_backprop",
            moduleId = "mod_neural_nets",
            chapter = LText("Chapters D–G · Forward Pass & Backprop", "Capitoli D–G · Forward Pass e Backpropagation"),
            title = LText("Forward Pass, Loss & Backpropagation", "Forward Pass, Loss e Backpropagation"),
            summary = LText(
                "Demystify how error flows backward via the chain rule to teach every weight.",
                "Comprendi come l'errore scorre all'indietro tramite la regola della catena per aggiornare ogni peso."
            ),
            difficulty = Difficulty.ADVANCED,
            durationMinutes = 12,
            prerequisites = listOf("nn1_neurons_activations", "c2_gradient_descent"),
            objectives = listOf(
                LText("Trace exact forward propagation numbers through a hidden layer.", "Seguire i numeri esatti del forward pass in uno strato nascosto."),
                LText("Understand how the chain rule assigns blame backward to each weight.", "Capire come la regola della catena assegna la colpa all'indietro a ogni peso.")
            ),
            intuition = LText(
                "1) Forward Pass: inputs flow left-to-right through weights and activations to make a prediction ŷ.\n2) Measure Loss: compare ŷ with true target y to compute how wrong we were.\n3) Backpropagation: walk right-to-left using the chain rule! If changing weight w slightly changes the hidden neuron, and that changes the output, and that changes the loss, multiply those tiny local sensitivities together to find ∂L/∂w!",
                "1) Forward Pass: gli input scorrono da sinistra a destra per generare la previsione ŷ.\n2) Loss: misuriamo quanto ŷ è lontana dal valore reale y.\n3) Backpropagation: camminiamo da destra a sinistra con la regola della catena! Moltiplichiamo le sensibilità locali per calcolare ∂L/∂w per ogni peso!"
            ),
            analogy = LText(
                "Imagine a relay team that lost a race by 2 seconds. Backpropagation asks each runner from the finish line backward: 'How much did your leg contribute to the final 2-second error?' Then every runner adjusts slightly.",
                "Immagina una staffetta che perde per 2 secondi. La backpropagation chiede dal traguardo indietro a ogni atleta quanto ha influito sul ritardo finale, poi ciascuno migliora un po'."
            ),
            formula = "\\frac{\\partial L}{\\partial w_1} = \\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial a_1} \\cdot \\frac{\\partial a_1}{\\partial z_1} \\cdot \\frac{\\partial z_1}{\\partial w_1}",
            symbols = listOf(
                SymbolMeaning("∂L/∂ŷ", LText("How loss reacts to prediction error.", "Come cambia la loss rispetto alla previsione.")),
                SymbolMeaning("∂a/∂z", LText("Derivative of the activation curve.", "Derivata della funzione di attivazione.")),
                SymbolMeaning("w ← w - η·∂L/∂w", LText("Gradient descent weight update.", "Aggiornamento del peso con gradient descent."))
            ),
            workedExampleTitle = LText("Chain rule on output neuron with BCE loss", "Regola della catena sull'uscita con BCE loss"),
            workedSteps = listOf(
                WorkedStep("Suppose target y = 1, model predicts ŷ = 0.2", LText("Big error! BCE loss = -ln(0.2) ≈ 1.61.", "Grande errore! Loss = -ln(0,2) ≈ 1,61.")),
                WorkedStep("∂L/∂z_out = ŷ - y = 0.2 - 1 = -0.8", LText("Negative gradient! Subtracting it increases z_out.", "Gradiente negativo! Sottraendolo aumentiamo z_out.")),
                WorkedStep("w_out ← w_out - η · (-0.8 · a_hidden)", LText("Weights carrying positive signal grow stronger.", "I pesi con segnale positivo diventano più forti."))
            ),
            numpy = NumPySnippet(
                code = "# Exact output gradient for Sigmoid + Binary Cross-Entropy\ndz_out = y_hat - y_true\ndw_ho = dz_out * a_hidden\nw_ho -= lr * dw_ho",
                explanation = LText("Because Sigmoid and Binary Cross-Entropy cancel neatly, the gradient simplifies to (ŷ - y)!", "Sigmoide e Binary Cross-Entropy si semplificano perfettamente in (ŷ - y)!")
            ),
            mlConnection = LText(
                "Modern deep learning frameworks compute these exact same chain-rule products automatically across millions or billions of parameters — it's called autograd.",
                "I framework moderni eseguono automaticamente esattamente questi prodotti della regola della catena su miliardi di parametri (autograd)."
            ),
            commonMistake = LText(
                "A single linear perceptron CANNOT solve XOR because no single straight line separates (-1,1),(1,-1) from (-1,-1),(1,1). Adding a hidden layer solves it cleanly!",
                "Un solo percettrone lineare NON può risolvere XOR con una sola retta. Aggiungere uno strato nascosto lo risolve facilmente!"
            ),
            keyTakeaways = listOf(
                LText("Forward computes predictions; Backward computes gradients.", "Forward calcola le previsioni; Backward calcola i gradienti."),
                LText("Try training the live XOR network in the Neural Network Lab!", "Prova ad addestrare la rete XOR dal vivo nel Laboratorio Reti Neurali!")
            ),
            linkedLab = LabRoute.NEURAL_NET,
            glossaryIds = listOf("backpropagation", "epoch", "loss_function"),
            check = KnowledgeCheck(
                question = LText("Why does learning XOR require at least one hidden layer with nonlinear activation?", "Perché imparare XOR richiede almeno uno strato nascosto non lineare?"),
                options = listOf(
                    LText("No single straight line can separate XOR's two classes", "Nessuna singola retta può separare le due classi di XOR"),
                    LText("XOR has negative numbers", "XOR contiene numeri negativi"),
                    LText("A single neuron can solve XOR easily", "Un solo neurone può risolverlo facilmente")
                ),
                correctIndex = 0,
                hint = LText("Plot the 4 corners of a square with opposite corners having the same color.", "Disegna i 4 angoli di un quadrato con angoli opposti dello stesso colore."),
                explanation = LText("Opposite corners cannot be cut apart by one straight line — XOR is not linearly separable!", "Gli angoli opposti non possono essere separati da una singola retta: XOR non è linearmente separabile!")
            )
        )
    )
)

val allModules: List<CurriculumModule> = listOf(
    foundationsModule.copy(lessons = foundationsModule.lessons + extraFoundationsLessons),
    linearAlgebraModule,
    deepLinearAlgebraModule.copy(lessons = deepLinearAlgebraModule.lessons + extraLinearAlgebraLessons),
    calculusModule.copy(lessons = calculusModule.lessons + extraCalcLessons),
    statsProbModule.copy(lessons = statsProbModule.lessons + extraStatsLessons),
    deepCalcStatsModule,
    mlFoundationsModule,
    mlAlgorithmsModule.copy(lessons = mlAlgorithmsModule.lessons + extraMLCoreLessons),
    neuralNetworksModule.copy(lessons = neuralNetworksModule.lessons + extraNeuralLessons),
    moduleCnn,
    moduleTransformers.copy(lessons = moduleTransformers.lessons + extraModernAILessons),
    moduleAdvancedPractical,
    deepMLModule,
    pythonNumpyModule
)

val allLessons: List<Lesson> = allModules.flatMap { it.lessons }

fun findLesson(id: String): Lesson? = allLessons.firstOrNull { it.id == id }
fun findModule(id: String): CurriculumModule? = allModules.firstOrNull { it.id == id }
