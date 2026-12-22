package com.example.core.data

import com.example.core.localization.LText

val calculusModule = CurriculumModule(
    id = "mod_calculus",
    stageNumber = 3,
    title = LText("Calculus & Optimization", "Calcolo e Ottimizzazione"),
    subtitle = LText(
        "Derivatives by intuition, gradients, learning rates & gradient descent",
        "Derivate intuitive, gradienti, learning rate e discesa del gradiente"
    ),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "c1_derivatives",
            moduleId = "mod_calculus",
            chapter = LText("Chapter 1 · Change & Slopes", "Capitolo 1 · Cambiamento e Pendenze"),
            title = LText("Derivatives Without Fear", "Le Derivate Senza Paura"),
            summary = LText(
                "Understand the derivative visually as the instant slope of a curve right under your feet.",
                "Comprendi la derivata visivamente come la pendenza istantanea della curva sotto i tuoi piedi."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 9,
            prerequisites = listOf("f3_parabolas"),
            objectives = listOf(
                LText("See f'(x) as the slope of the tangent line at x.", "Vedere f'(x) come la pendenza della tangente in x."),
                LText("Compute simple derivatives of lines and quadratics.", "Calcolare derivate semplici di rette e parabole.")
            ),
            intuition = LText(
                "If you zoom in super closely on any smooth curve — like a parabola — it starts looking like a straight line! The derivative f'(x) simply measures the slope of that tiny zoomed-in piece right at position x.",
                "Se fai uno zoom molto stretto su qualsiasi curva liscia — come una parabola — inizia a sembrare una retta! La derivata f'(x) misura semplicemente la pendenza di quel pezzetto proprio nel punto x."
            ),
            analogy = LText(
                "Driving 120 km in 2 hours gives an average speed of 60 km/h. Your car's speedometer shows your instantaneous speed right NOW — that is a derivative!",
                "Percorrere 120 km in 2 ore dà una velocità media di 60 km/h. Il tachimetro mostra la velocità istantanea ADESSO: quella è una derivata!"
            ),
            formula = "f'(x) = \\lim_{h \\to 0} \\frac{f(x+h) - f(x)}{h} \\qquad \\frac{d}{dx}(x^2) = 2x",
            symbols = listOf(
                SymbolMeaning("f'(x)", LText("Instant slope of curve f at x.", "Pendenza istantanea della curva f nel punto x.")),
                SymbolMeaning("h", LText("A tiny nudge forward (like 0.0001).", "Un piccolissimo passo in avanti (es. 0,0001).")),
                SymbolMeaning("∂L/∂w", LText("Partial derivative: slope changing only weight w.", "Derivata parziale: pendenza cambiando solo il peso w."))
            ),
            workedExampleTitle = LText("Slope of f(x) = x² at x = 3", "Pendenza di f(x) = x² in x = 3"),
            workedSteps = listOf(
                WorkedStep("f(3) = 9,  f(3.01) = 9.0601", LText("Take a tiny step h = 0.01.", "Fai un piccolo passo h = 0,01.")),
                WorkedStep("(9.0601 - 9) / 0.01 = 6.01", LText("Rise divided by run gives ~6.", "Dislivello diviso passo dà ~6.")),
                WorkedStep("Exact rule: f'(3) = 2 · 3 = 6", LText("The exact tangent slope at x = 3 is 6.", "La pendenza esatta della tangente in x = 3 è 6."))
            ),
            numpy = NumPySnippet(
                code = "def f(x): return x**2\nx, h = 3.0, 1e-5\nprint((f(x+h) - f(x-h)) / (2*h))  # 6.0",
                explanation = LText(
                    "Central finite difference checks whether analytical derivatives in your code are mathematically right!",
                    "Le differenze finite centrali verificano che le derivate analitiche nel codice siano corrette!"
                )
            ),
            mlConnection = LText(
                "A model's loss depends on weights. The partial derivative ∂L/∂w tells the model: 'If you nudge w slightly higher, will the error go up or down?'",
                "La loss di un modello dipende dai pesi. La derivata parziale ∂L/∂w dice: 'Se aumento leggermente w, l'errore sale o scende?'"
            ),
            commonMistake = LText(
                "A derivative of 0 means the curve is flat there — it could be a minimum (valley bottom), a maximum (hill top), or a flat saddle!",
                "Una derivata uguale a 0 indica un punto piatto: può essere un minimo, un massimo o un punto di sella!"
            ),
            keyTakeaways = listOf(
                LText("Positive slope means curve rises left→right; negative means falling.", "Pendenza positiva: curva in salita; negativa: in discesa."),
                LText("Partial derivatives test one variable while holding others fixed.", "Le derivate parziali cambiano una variabile lasciando ferme le altre.")
            ),
            linkedLab = LabRoute.CALCULUS,
            glossaryIds = listOf("derivative", "gradient"),
            check = KnowledgeCheck(
                question = LText("If f'(x) = -5 at your current point, which direction moves DOWNHILL?", "Se f'(x) = -5 nel punto attuale, in che direzione si SCENDE?"),
                options = listOf(LText("Increase x (move right)", "Aumenta x (vai a destra)"), LText("Decrease x (move left)", "Diminuisci x (vai a sinistra)"), LText("Stay still", "Resta fermo")),
                correctIndex = 0,
                hint = LText("Negative slope means the curve drops as x gets larger.", "Pendenza negativa significa che la curva scende quando x aumenta."),
                explanation = LText("Because the slope is negative, moving right (increasing x) takes you lower down the curve!", "Poiché la pendenza è negativa, andare a destra (aumentare x) ti porta più in basso!")
            )
        ),
        Lesson(
            id = "c2_gradient_descent",
            moduleId = "mod_calculus",
            chapter = LText("Chapter 2 · Optimization", "Capitolo 2 · Ottimizzazione"),
            title = LText("Gradient Descent & Learning Rates", "Discesa del Gradiente e Learning Rate"),
            summary = LText(
                "Watch the core training loop that teaches almost every modern ML model.",
                "Osserva il ciclo di addestramento che insegna a quasi ogni modello di ML."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 10,
            prerequisites = listOf("c1_derivatives"),
            objectives = listOf(
                LText("Apply the update rule x_new = x - η · f'(x).", "Applicare la regola x_new = x - η · f'(x)."),
                LText("Recognize slow, ideal, and diverging learning rates.", "Riconoscere learning rate lenti, ideali e divergenti.")
            ),
            intuition = LText(
                "Imagine standing on a foggy hill trying to reach the lowest valley. You cannot see the whole map, so you feel which way the ground slopes under your boots, take a careful step downhill, and repeat. Gradient descent does exactly that with math.",
                "Immagina di trovarti su una collina nebbiosa cercando la valle più bassa. Non vedi tutta la mappa, ma senti la pendenza sotto gli scarponi, fai un passo in discesa e ripeti. La discesa del gradiente fa esattamente questo con la matematica."
            ),
            analogy = LText(
                "The learning rate η is your step size: tiny steps take forever to reach the bottom; giant leaps jump straight across the valley and climb even higher on the other side!",
                "Il learning rate η è la lunghezza del passo: passi minuscoli ci mettono un'eternità; salti enormi superano la valle e ti fanno risalire dal lato opposto!"
            ),
            formula = "x_{n+1} = x_n - \\eta \\nabla f(x_n)",
            symbols = listOf(
                SymbolMeaning("xₙ", LText("Current position / parameter value.", "Posizione attuale / valore del parametro.")),
                SymbolMeaning("η", LText("Learning rate (step size hyperparameter).", "Learning rate (lunghezza del passo).")),
                SymbolMeaning("∇f", LText("Gradient: direction of steepest UPHILL climb.", "Gradiente: direzione di massima SALITA.")),
                SymbolMeaning("-", LText("Minus sign flips uphill into downhill!", "Il segno meno trasforma la salita in discesa!"))
            ),
            workedExampleTitle = LText("2 steps on f(x) = x² starting at x = 4, η = 0.2", "2 passi su f(x) = x² da x = 4, η = 0,2"),
            workedSteps = listOf(
                WorkedStep("Step 1: slope = 2(4) = 8 → x₁ = 4 - 0.2(8) = 2.4", LText("Loss drops from 16 to 5.76.", "La loss scende da 16 a 5,76.")),
                WorkedStep("Step 2: slope = 2(2.4) = 4.8 → x₂ = 2.4 - 0.2(4.8) = 1.44", LText("Loss drops to 2.07 — closing in on 0!", "La loss scende a 2,07 — sempre più vicino a 0!"))
            ),
            numpy = NumPySnippet(
                code = "x, lr = 4.0, 0.2\nfor step in range(5):\n    grad = 2 * x\n    x = x - lr * grad\n    print(f'step {step+1}: x={x:.2f}, loss={x**2:.2f}')",
                explanation = LText("This 5-line loop is the heart of training linear regression and deep neural networks.", "Questo ciclo di 5 righe è il cuore dell'addestramento di regressione e reti neurali.")
            ),
            mlConnection = LText(
                "Every epoch in PyTorch/TensorFlow computes the gradient of the loss with respect to all weights and steps slightly opposite the gradient.",
                "Ogni epoca calcola il gradiente della loss rispetto ai pesi e fa un passo nella direzione opposta al gradiente."
            ),
            commonMistake = LText(
                "Choosing a larger learning rate does NOT always make training faster — past the stability limit, loss explodes upward!",
                "Un learning rate più grande NON rende sempre l'addestramento più veloce: oltre un limite la loss esplode!"
            ),
            keyTakeaways = listOf(
                LText("Subtracting the gradient moves downhill toward lower loss.", "Sottrarre il gradiente sposta verso valori di loss più bassi."),
                LText("Non-convex curves can trap gradient descent in local minima.", "Curve non convesse possono intrappolare la discesa in un minimo locale.")
            ),
            linkedLab = LabRoute.CALCULUS,
            glossaryIds = listOf("gradient_descent", "learning_rate", "local_minimum"),
            check = KnowledgeCheck(
                question = LText("What happens if η is far too large on f(x) = x²?", "Cosa succede se η è troppo grande su f(x) = x²?"),
                options = listOf(LText("It overshoots and bounces higher (diverges)", "Supera il minimo e rimbalza sempre più in alto (diverge)"), LText("It reaches 0 in one instant safely", "Raggiunge 0 subito in sicurezza"), LText("Nothing changes", "Non cambia nulla")),
                correctIndex = 0,
                hint = LText("Try setting η = 1.1 from x = 4: x₁ = 4 - 1.1(8) = -4.8.", "Prova η = 1,1 da x = 4: x₁ = 4 - 1,1(8) = -4,8."),
                explanation = LText("When η > 1 on f(x) = x², every step lands farther from 0 than before and diverges!", "Quando η > 1 su x², ogni passo atterra più lontano da 0 e diverge!")
            )
        )
    )
)

val statsProbModule = CurriculumModule(
    id = "mod_stats",
    stageNumber = 4,
    title = LText("Statistics & Probability", "Statistica e Probabilità"),
    subtitle = LText(
        "Mean, variance, outliers, correlation, distributions & Bayes' theorem",
        "Media, varianza, outlier, correlazione, distribuzioni e teorema di Bayes"
    ),
    difficulty = Difficulty.BEGINNER,
    lessons = listOf(
        Lesson(
            id = "s1_descriptive",
            moduleId = "mod_stats",
            chapter = LText("Chapter 1 · Summarizing Data", "Capitolo 1 · Riassumere i Dati"),
            title = LText("Center, Spread & Outliers", "Centro, Dispersione e Outlier"),
            summary = LText(
                "See how a single extreme outlier shifts the mean — while the median stays calm.",
                "Scopri come un singolo outlier sposta la media, mentre la mediana resta stabile."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = emptyList(),
            objectives = listOf(
                LText("Compare mean vs median, variance vs standard deviation.", "Confrontare media e mediana, varianza e deviazione standard."),
                LText("Understand standardization (z-score) and normalization.", "Comprendere standardizzazione (z-score) e normalizzazione.")
            ),
            intuition = LText(
                "Two neighborhoods can both have an average income of 40k€, yet one is completely equal while the other has one billionaire and nine low earners. That's why we always measure BOTH the center (mean/median) and the spread (standard deviation / IQR).",
                "Due quartieri possono avere entrambi reddito medio di 40k€, ma uno è equo e l'altro ha un miliardario e nove persone con reddito basso. Per questo misuriamo SIA il centro sia la dispersione."
            ),
            analogy = LText(
                "Standard deviation tells you the 'typical distance' of a data point away from the average — like how tightly darts cluster around a bullseye.",
                "La deviazione standard misura la 'distanza tipica' dei dati dalla media — come quanto sono raggruppate le freccette intorno al bersaglio."
            ),
            formula = "\\mu = \\frac{1}{n}\\sum_{i=1}^{n} x_i \\quad \\sigma = \\sqrt{\\frac{1}{n}\\sum_{i=1}^{n}(x_i-\\mu)^2} \\quad z = \\frac{x-\\mu}{\\sigma}",
            symbols = listOf(
                SymbolMeaning("μ", LText("Mean (average).", "Media.")),
                SymbolMeaning("σ² / σ", LText("Variance / standard deviation.", "Varianza / deviazione standard.")),
                SymbolMeaning("z", LText("How many std deviations x sits from mean.", "Quante deviazioni standard separano x dalla media."))
            ),
            workedExampleTitle = LText("Stats for [2, 4, 4, 6] vs adding outlier 24", "Statistiche per [2, 4, 4, 6] vs aggiunta outlier 24"),
            workedSteps = listOf(
                WorkedStep("[2,4,4,6] → mean = 4, median = 4", LText("Symmetric data: mean and median agree.", "Dati simmetrici: media e mediana coincidono.")),
                WorkedStep("[2,4,4,6,24] → mean = 8, median = 4", LText("Mean doubled! Median did not budge.", "La media è raddoppiata! La mediana non si è mossa."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\na = np.array([2, 4, 4, 6, 24])\nprint(a.mean(), np.median(a), a.std())\nz = (a - a.mean()) / a.std()",
                explanation = LText("One line gives z-score standardization so features live on comparable scales.", "Una riga calcola la standardizzazione z-score per rendere le feature confrontabili.")
            ),
            mlConnection = LText(
                "Neural networks, SVM, and KNN train much faster and cleaner after standardizing input features to mean 0 and std 1.",
                "Reti neurali e KNN si addestrano meglio quando le feature sono standardizzate con media 0 e deviazione standard 1."
            ),
            commonMistake = LText(
                "Correlation measures straight-line association (-1 to +1). It NEVER proves one variable causes the other!",
                "La correlazione misura la relazione lineare (-1 a +1). Non dimostra MAI che una variabile causi l'altra!"
            ),
            keyTakeaways = listOf(
                LText("Use median + IQR when outliers skew the data.", "Usa mediana + IQR quando ci sono outlier."),
                LText("Standard deviation shares the original units of the data.", "La deviazione standard ha la stessa unità di misura dei dati.")
            ),
            linkedLab = LabRoute.STATS,
            glossaryIds = listOf("variance", "correlation"),
            check = KnowledgeCheck(
                question = LText("Which statistic is LEAST affected by adding a huge outlier?", "Quale statistica è MENO influenzata da un enorme outlier?"),
                options = listOf(LText("Median", "Mediana"), LText("Mean", "Media"), LText("Range", "Intervallo (Range)"), LText("Variance", "Varianza")),
                correctIndex = 0,
                hint = LText("Which one only cares about the middle position in a sorted list?", "Quale guarda solo la posizione centrale dei dati ordinati?"),
                explanation = LText("The median depends only on the middle rank, ignoring how far extreme values lie.", "La mediana dipende solo dalla posizione centrale e ignora la distanza degli estremi.")
            )
        ),
        Lesson(
            id = "s2_prob_bayes",
            moduleId = "mod_stats",
            chapter = LText("Chapter 2 · Probability & Bayes", "Capitolo 2 · Probabilità e Bayes"),
            title = LText("Distributions & Bayes' Theorem", "Distribuzioni e Teorema di Bayes"),
            summary = LText(
                "Update your beliefs mathematically as new evidence arrives.",
                "Aggiorna matematicamente le tue convinzioni quando arrivano nuove prove."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 10,
            prerequisites = listOf("s1_descriptive"),
            objectives = listOf(
                LText("Recognize Uniform, Normal (bell), Bernoulli, and Binomial shapes.", "Riconoscere distribuzioni Uniforme, Normale, Bernoulli e Binomiale."),
                LText("Apply Bayes' theorem to update a prior probability.", "Applicare il teorema di Bayes per aggiornare una probabilità a priori.")
            ),
            intuition = LText(
                "Probability measures uncertainty between 0 (impossible) and 1 (certain). Bayes' theorem answers a surprisingly sneaky question: if a medical test is 95% accurate and comes back positive, how likely am I to actually have a rare disease? The base rate (prior) matters enormously!",
                "La probabilità misura l'incertezza tra 0 (impossibile) e 1 (certo). Il teorema di Bayes risponde a una domanda ingannevole: se un test è preciso al 95% ed esce positivo, quanto è probabile avere davvero una malattia rara? La frequenza di base (prior) conta moltissimo!"
            ),
            analogy = LText(
                "If a rare illness affects 1 in 100 people, and a test wrongly flags 5% of healthy people, out of 100 people you get 1 true positive and ~5 false positives — so even after a positive test, the chance is closer to 17%, not 95%!",
                "Se una malattia colpisce 1 su 100 e un test sbaglia il 5% sui sani, su 100 persone hai 1 vero positivo e ~5 falsi positivi: dopo un positivo la probabilità è ~17%, non 95%!"
            ),
            formula = "P(A \\mid B) = \\frac{P(B \\mid A)\\,P(A)}{P(B)}",
            symbols = listOf(
                SymbolMeaning("P(A)", LText("Prior probability before seeing evidence.", "Probabilità a priori prima delle prove.")),
                SymbolMeaning("P(B | A)", LText("Likelihood: chance of evidence B if A is true.", "Verosimiglianza: probabilità della prova B se A è vero.")),
                SymbolMeaning("P(A | B)", LText("Posterior: updated probability after seeing B.", "Posteriore: probabilità aggiornata dopo aver visto B."))
            ),
            workedExampleTitle = LText("Rare event: prior = 1%, sensitivity = 95%, false pos = 5%", "Evento raro: prior = 1%, sensibilità = 95%, falsi pos = 5%"),
            workedSteps = listOf(
                WorkedStep("Numerator = 0.95 × 0.01 = 0.0095", LText("Chance of being sick AND testing positive.", "Probabilità di essere malato E positivo.")),
                WorkedStep("P(B) = 0.0095 + 0.05 × 0.99 = 0.059", LText("Total chance of any positive result.", "Probabilità totale di qualsiasi risultato positivo.")),
                WorkedStep("P(A|B) = 0.0095 / 0.059 ≈ 16.1%", LText("Base rate dominates rare conditions!", "La probabilità di base domina gli eventi rari!"))
            ),
            numpy = NumPySnippet(
                code = "prior, sens, fpr = 0.01, 0.95, 0.05\nnum = sens * prior\npost = num / (num + fpr * (1 - prior))\nprint(round(post * 100, 1))  # 16.1",
                explanation = LText("Three tiny lines implement exact Bayesian belief updating.", "Tre semplici righe implementano l'aggiornamento bayesiano esatto.")
            ),
            mlConnection = LText(
                "Naive Bayes classifiers apply this exact formula to filter spam emails, classify text, and run fast probabilistic baselines.",
                "I classificatori Naive Bayes applicano esattamente questa formula per filtrare lo spam e classificare testi."
            ),
            commonMistake = LText(
                "Do not confuse P(Positive | Sick) with P(Sick | Positive) — they can be dramatically different numbers!",
                "Non confondere P(Positivo | Malato) con P(Malato | Positivo): possono essere numeri molto diversi!"
            ),
            keyTakeaways = listOf(
                LText("Normal distributions center at μ with ~68% within ±1σ.", "La Normale è centrata in μ con ~68% dei dati entro ±1σ."),
                LText("Always combine new evidence with the prior base rate.", "Combina sempre le nuove prove con la frequenza di base (prior).")
            ),
            linkedLab = LabRoute.STATS,
            glossaryIds = listOf("bayes_theorem", "normal_distribution"),
            check = KnowledgeCheck(
                question = LText("In Bayes' theorem, what is P(A) called?", "Nel teorema di Bayes, come si chiama P(A)?"),
                options = listOf(LText("Prior probability", "Probabilità a priori (prior)"), LText("Posterior probability", "Probabilità a posteriori"), LText("Standard deviation", "Deviazione standard")),
                correctIndex = 0,
                hint = LText("It is your belief BEFORE observing new evidence B.", "È la tua stima PRIMA di osservare la prova B."),
                explanation = LText("P(A) is the prior probability before updating with evidence B to get posterior P(A|B).", "P(A) è la probabilità a priori prima dell'aggiornamento con B.")
            )
        )
    )
)
