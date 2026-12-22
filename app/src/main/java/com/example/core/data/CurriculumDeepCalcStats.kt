package com.example.core.data

import com.example.core.localization.LText

val deepCalcStatsModule = CurriculumModule(
    id = "mod_calc_stats_deep",
    stageNumber = 12,
    title = LText("Calculus & Statistics Deep Dive", "Calcolo e Statistica Approfonditi"),
    subtitle = LText(
        "Limits, derivative rules, chain rule, partial derivatives, gradients & probability intuition",
        "Limiti, regole di derivazione, regola della catena, derivate parziali, gradienti e probabilità"
    ),
    difficulty = Difficulty.INTERMEDIATE,
    lessons = listOf(
        Lesson(
            id = "csd_limits",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Calculus Foundations", "Basi del Calcolo"),
            title = LText("Limits: Getting Arbitrarily Close", "Limiti: Avvicinarsi Sempre di Più"),
            summary = LText(
                "Build a clear visual picture of limits so derivatives make natural sense.",
                "Costruisci una chiara immagine visiva dei limiti per capire le derivate naturalmente."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 6,
            prerequisites = listOf("f1_functions"),
            objectives = listOf(
                LText("Describe what f(x) approaches as x nears a point", "Descrivere a cosa tende f(x) mentre x si avvicina a un punto")
            ),
            intuition = LText(
                "A limit asks: 'Where is this graph heading as we zoom infinitely close to x = a?' Even if a single point is missing (a hole), the trend tells us the destination.",
                "Un limite chiede: 'Dove sta andando il grafico mentre zoomiamo vicino a x = a?' Anche se c'è un buco, il trend rivela la destinazione."
            ),
            analogy = LText(
                "Walking halfway to a wall over and over: you never strictly touch zero gap, yet your limit distance is clearly 0.",
                "Avvicinarti sempre della metà a un muro: il limite della distanza è chiaramente 0."
            ),
            formula = "\\lim_{h \\to 0} \\frac{f(x + h) - f(x)}{h}",
            symbols = listOf(
                SymbolMeaning("h", LText("Tiny step size shrinking toward 0", "Piccolo passo che tende a 0"))
            ),
            workedSteps = listOf(
                WorkedStep("f(x) = x^2, x = 3", LText("Take step h = 0.01.", "Scegli h = 0.01.")),
                WorkedStep("(3.01² - 9) / 0.01 = 6.01", LText("As h → 0, the slope settles to 6.", "Mentre h → 0, la pendenza tende a 6."))
            ),
            mlConnection = LText(
                "Numerical gradient checking approximates derivatives using small h like 1e-5 to verify backprop code.",
                "Il gradient checking numerico usa h piccolo come 1e-5 per verificare la backpropagation."
            ),
            commonMistake = LText(
                "Dividing by zero literally instead of examining tiny non-zero h approaching 0.",
                "Dividere letteralmente per zero invece di studiare piccoli h diversi da 0."
            ),
            keyTakeaways = listOf(LText("Limits measure trend near a point.", "I limiti misurano la tendenza vicino a un punto.")),
            linkedLab = LabRoute.CALCULUS
        ),
        Lesson(
            id = "csd_deriv_rules",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Derivatives", "Derivate"),
            title = LText("Power, Sum & Constant Derivative Rules", "Regole di Derivazione Essenziali"),
            summary = LText(
                "Compute derivatives of polynomial loss functions quickly without limits every time.",
                "Calcola velocemente le derivate dei polinomi senza rifare i limiti ogni volta."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("csd_limits", "c1_derivatives"),
            objectives = listOf(
                LText("Apply the power rule to x^n", "Applicare la regola della potenza a x^n"),
                LText("Differentiate sums like 3x² + 2x + 7", "Derivare somme come 3x² + 2x + 7")
            ),
            intuition = LText(
                "The slope of a constant flat line is 0. Scaling a curve multiplies its slope. Adding two curves adds their slopes. And the power rule brings the exponent down in front and subtracts 1.",
                "La pendenza di una costante è 0. La regola della potenza porta l'esponente davanti e sottrae 1."
            ),
            analogy = LText(
                "If your total distance is sum of two trips, your speed is the sum of both speeds.",
                "Se la distanza totale è la somma di due tragitti, la velocità è la somma delle velocità."
            ),
            formula = "\\frac{d}{dx}(x^n) = n x^{n-1}",
            symbols = listOf(
                SymbolMeaning("n", LText("Exponent brought down as multiplier", "Esponente portato davanti come moltiplicatore"))
            ),
            workedSteps = listOf(
                WorkedStep("f(w) = 3w^2 - 4w + 5", LText("Differentiate term by term.", "Deriva termine per termine.")),
                WorkedStep("f'(w) = 6w - 4 + 0 = 6w - 4", LText("Minimum occurs where 6w - 4 = 0 → w = 2/3.", "Il minimo è dove 6w - 4 = 0 → w = 2/3."))
            ),
            mlConnection = LText(
                "Squared-error loss (w - y)² differentiates cleanly via the power rule to 2(w - y).",
                "La loss quadratica (w - y)² si deriva in 2(w - y)."
            ),
            commonMistake = LText(
                "Forgetting that constants disappear (derivative of +5 is 0, not 5).",
                "Dimenticare che la derivata di una costante è 0."
            ),
            keyTakeaways = listOf(LText("Bring exponent down, subtract 1 from exponent.", "Porta giù l'esponente e sottrai 1.")),
            linkedLab = LabRoute.CALCULUS,
            check = KnowledgeCheck(
                question = LText("What is the derivative of f(x) = 4x² + 3?", "Qual è la derivata di f(x) = 4x² + 3?"),
                options = listOf(LText("8x", "8x"), LText("8x + 3", "8x + 3"), LText("4x", "4x")),
                correctIndex = 0,
                hint = LText("Constant +3 becomes 0.", "La costante +3 diventa 0."),
                explanation = LText("2 × 4x¹ + 0 = 8x.", "2 × 4x¹ + 0 = 8x.")
            )
        ),
        Lesson(
            id = "csd_chain_rule",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Derivatives", "Derivate"),
            title = LText("The Chain Rule: Heart of Backpropagation", "Regola della Catena: Cuore della Backprop"),
            summary = LText(
                "Track how a tiny change ripples through nested functions by multiplying local slopes.",
                "Segui come una piccola variazione si propaga nelle funzioni composte moltiplicando le pendenze locali."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 9,
            prerequisites = listOf("csd_deriv_rules"),
            objectives = listOf(
                LText("Differentiate nested functions f(g(x))", "Derivare funzioni composte f(g(x))"),
                LText("See how neural network layers chain derivatives", "Vedere come gli strati neurali concatenano le derivate")
            ),
            intuition = LText(
                "If changing x by 1 changes u by 2, and changing u by 1 changes y by 3, then changing x by 1 changes y by 2 × 3 = 6! You simply multiply the sensitivity rates along the chain.",
                "Se cambiare x di 1 cambia u di 2, e cambiare u di 1 cambia y di 3, allora x cambia y di 2 × 3 = 6! Si moltiplicano le sensibilità lungo la catena."
            ),
            analogy = LText(
                "Bicycle gears: pedal turns → chain turns → wheel turns. Total gear ratio is the product of ratios.",
                "Ingranaggi della bici: pedali → catena → ruota. Il rapporto totale è il prodotto dei rapporti."
            ),
            formula = "\\frac{dy}{dx} = \\frac{dy}{du} \\cdot \\frac{du}{dx}",
            symbols = listOf(
                SymbolMeaning("u = g(x)", LText("Intermediate variable inside the layer", "Variabile intermedia nello strato")),
                SymbolMeaning("dy/du", LText("Outer sensitivity", "Sensibilità esterna"))
            ),
            workedSteps = listOf(
                WorkedStep("y = (3x + 1)^2, let u = 3x + 1", LText("Split into outer y = u² and inner u = 3x + 1.", "Separa esterna u² e interna 3x + 1.")),
                WorkedStep("dy/du = 2u, du/dx = 3", LText("Compute each simple slope.", "Calcola le due pendenze semplici.")),
                WorkedStep("dy/dx = 2u · 3 = 6(3x + 1)", LText("Multiply them together.", "Moltiplicale insieme."))
            ),
            mlConnection = LText(
                "Backpropagation is literally the chain rule applied backwards from loss through every layer.",
                "La backpropagation è letteralmente la regola della catena applicata all'indietro."
            ),
            commonMistake = LText(
                "Stopping after the outer derivative and forgetting to multiply by the inner derivative.",
                "Dimenticare di moltiplicare per la derivata interna."
            ),
            keyTakeaways = listOf(LText("Multiply local sensitivities along the chain.", "Moltiplica le sensibilità locali lungo la catena.")),
            linkedLab = LabRoute.NEURAL_NET
        ),
        Lesson(
            id = "csd_partials",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Multivariable Calculus", "Calcolo Multivariabile"),
            title = LText("Partial Derivatives & Slicing Surfaces", "Derivate Parziali e Sezioni"),
            summary = LText(
                "Measure slope along one variable while freezing every other parameter still.",
                "Misura la pendenza rispetto a una variabile tenendo ferme tutte le altre."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("csd_deriv_rules"),
            objectives = listOf(
                LText("Compute ∂f/∂x and ∂f/∂y cleanly", "Calcolare ∂f/∂x e ∂f/∂y")
            ),
            intuition = LText(
                "Standing on a mountain, you can ask how steep it is going East (∂/∂x) or going North (∂/∂y). Partial derivatives simply pretend all other variables are ordinary constants.",
                "Su una montagna puoi misurare la pendenza andando verso Est (∂/∂x) o verso Nord (∂/∂y), trattando le altre variabili come costanti."
            ),
            analogy = LText(
                "Adjusting only the bass knob on an equalizer while holding treble constant.",
                "Ruotare solo i bassi sull'equalizzatore lasciando fermi gli alti."
            ),
            formula = "\\frac{\\partial}{\\partial x}(x^2 + 3xy) = 2x + 3y",
            symbols = listOf(
                SymbolMeaning("\\partial", LText("Partial derivative symbol (hold others constant)", "Simbolo di derivata parziale"))
            ),
            workedSteps = listOf(
                WorkedStep("f(x, y) = x^2 + 3xy + y^2", LText("Treat y as a constant number when differentiating w.r.t. x.", "Tratta y come costante rispetto a x.")),
                WorkedStep("∂f/∂x = 2x + 3y, ∂f/∂y = 3x + 2y", LText("Symmetrically hold x constant for ∂f/∂y.", "Tieni x costante per ∂f/∂y."))
            ),
            mlConnection = LText(
                "A model with 1 million weights computes 1 million partial derivatives simultaneously to update every weight.",
                "Un modello con 1 milione di pesi calcola 1 milione di derivate parziali."
            ),
            commonMistake = LText(
                "Differentiating y² as 2y when taking ∂/∂x — it is constant relative to x, so its derivative is 0.",
                "Derivare y² come 2y rispetto a x: è costante, quindi dà 0."
            ),
            keyTakeaways = listOf(LText("Freeze all other variables as constants.", "Congela tutte le altre variabili come costanti.")),
            linkedLab = LabRoute.CALCULUS
        ),
        Lesson(
            id = "csd_gradient",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Multivariable Calculus", "Calcolo Multivariabile"),
            title = LText("The Gradient Vector: Steepest Uphill", "Il Vettore Gradiente: Salita Massima"),
            summary = LText(
                "Stack partial derivatives into one arrow that always points steepest uphill.",
                "Impila le derivate parziali in un unico vettore che punta sempre nella salita più ripida."
            ),
            difficulty = Difficulty.INTERMEDIATE,
            durationMinutes = 8,
            prerequisites = listOf("csd_partials", "la1_vectors"),
            objectives = listOf(
                LText("Assemble ∇f = [∂f/∂x, ∂f/∂y]", "Costruire ∇f = [∂f/∂x, ∂f/∂y]"),
                LText("Explain why gradient descent moves in direction -∇f", "Spiegare perché la discesa del gradiente va in -∇f")
            ),
            intuition = LText(
                "Combining the East slope and North slope into a single arrow tells you the exact direction where elevation rises fastest. So stepping opposite (-∇L) lowers loss fastest!",
                "Unire la pendenza Est e Nord in una freccia indica dove la quota sale più velocemente. Andare nel verso opposto (-∇L) abbassa la loss!"
            ),
            analogy = LText(
                "A marble rolling down a bowl always rolls opposite the uphill slope direction.",
                "Una biglia in una ciotola rotola sempre nel verso opposto alla salita."
            ),
            formula = "\\nabla L(\\mathbf{w}) = \\begin{bmatrix} \\partial L / \\partial w_1 \\\\ \\partial L / \\partial w_2 \\end{bmatrix}",
            symbols = listOf(
                SymbolMeaning("\\nabla L", LText("Gradient vector of the loss function", "Vettore gradiente della funzione di loss"))
            ),
            workedSteps = listOf(
                WorkedStep("L(w_1, w_2) = w_1^2 + w_2^2 at (3, 4)", LText("Loss = 9 + 16 = 25.", "Loss = 25.")),
                WorkedStep("∇L = [6, 8]", LText("Moving opposite with α = 0.1 gives (2.4, 3.2), lowering loss to 16.0!", "Passo -0.1·∇L porta a (2.4, 3.2), loss scende a 16.0!"))
            ),
            mlConnection = LText(
                "Every optimizer (SGD, Adam, RMSProp) starts with this exact gradient vector.",
                "Ogni ottimizzatore (SGD, Adam) parte da questo vettore gradiente."
            ),
            commonMistake = LText(
                "Adding the gradient instead of subtracting it — that climbs uphill (gradient ascent)!",
                "Sommare il gradiente invece di sottrarlo: fa salire la loss!"
            ),
            keyTakeaways = listOf(LText("Go along -∇L to reduce loss.", "Muoviti lungo -∇L per ridurre la loss.")),
            linkedLab = LabRoute.CALCULUS
        ),
        Lesson(
            id = "csd_variance_std",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Descriptive Statistics", "Statistica Descrittiva"),
            title = LText("Variance & Standard Deviation", "Varianza e Deviazione Standard"),
            summary = LText(
                "Quantify how tightly values cluster around the mean — and why we square deviations.",
                "Misura quanto i valori sono concentrati attorno alla media — e perché eleviamo al quadrato."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("s1_descriptive"),
            objectives = listOf(
                LText("Compute variance and std on small datasets", "Calcolare varianza e std su piccoli dataset")
            ),
            intuition = LText(
                "Two groups can share the same average of 50: [49, 50, 51] and [0, 50, 100]. Squaring each distance from the mean prevents +50 and -50 from canceling out; taking √ returns to original units.",
                "Due gruppi possono avere media 50: [49, 50, 51] e [0, 50, 100]. Elevare al quadrato evita che +50 e -50 si annullino; la radice riporta alle unità originali."
            ),
            analogy = LText(
                "Average archery distance from the bullseye measures spread.",
                "La distanza media delle frecce dal centro misura la dispersione."
            ),
            formula = "\\sigma^2 = \\frac{1}{n}\\sum_{i=1}^{n}(x_i - \\mu)^2,\\quad \\sigma = \\sqrt{\\sigma^2}",
            symbols = listOf(
                SymbolMeaning("\\mu", LText("Mean (average) of the dataset", "Media del dataset")),
                SymbolMeaning("\\sigma", LText("Standard deviation (same unit as x)", "Deviazione standard (stessa unità di x)"))
            ),
            workedSteps = listOf(
                WorkedStep("x = [2, 4, 4, 4, 5, 5, 7, 9], μ = 5", LText("Mean is 5.", "La media è 5.")),
                WorkedStep("σ² = (9+1+1+1+0+0+4+16)/8 = 4", LText("Average squared deviation is 4.", "Scarto quadratico medio = 4.")),
                WorkedStep("σ = √4 = 2", LText("Typical spread around 5 is ±2.", "Dispersione tipica attorno a 5 è ±2."))
            ),
            mlConnection = LText(
                "Z-score standardization uses (x - μ) / σ so every ML feature lives on a comparable scale.",
                "La standardizzazione Z-score usa (x - μ) / σ per mettere le feature sulla stessa scala."
            ),
            commonMistake = LText(
                "Comparing variance (squared units) directly to raw data without taking the square root.",
                "Confrontare direttamente la varianza (unità²) con i dati grezzi."
            ),
            keyTakeaways = listOf(LText("Std puts spread back in original units.", "La deviazione standard usa le unità originali.")),
            linkedLab = LabRoute.STATS
        ),
        Lesson(
            id = "csd_correlation",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Relationships", "Relazioni"),
            title = LText("Correlation vs Causation", "Correlazione vs Causalità"),
            summary = LText(
                "Interpret Pearson r properly and spot hidden confounders and nonlinear traps.",
                "Interpreta correttamente r di Pearson evitando errori causali e relazioni non lineari."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("csd_variance_std"),
            objectives = listOf(
                LText("Interpret r near +1, 0, and -1", "Interpretare r vicino a +1, 0 e -1")
            ),
            intuition = LText(
                "Pearson r checks whether points hug a straight line. Values near +1 rise together, -1 move oppositely, and 0 shows no straight-line relationship (though a U-shape parabola can still have r = 0!).",
                "r di Pearson misura quanto i punti seguono una retta. +1 sale insieme, -1 scende, 0 indica assenza di relazione lineare (ma una parabola può avere r = 0!)."
            ),
            analogy = LText(
                "Ice cream sales and sunburns correlate strongly — neither causes the other; summer heat drives both!",
                "Gelati e scottature correlano molto — non si causano a vicenda, il sole estivo causa entrambi!"
            ),
            formula = "r = \\frac{\\sum (x_i - \\bar{x})(y_i - \\bar{y})}{\\sqrt{\\sum (x_i - \\bar{x})^2 \\sum (y_i - \\bar{y})^2}}",
            symbols = listOf(
                SymbolMeaning("r", LText("Pearson correlation in [-1, 1]", "Correlazione di Pearson in [-1, 1]"))
            ),
            workedSteps = listOf(
                WorkedStep("y = x^2 on x ∈ [-2, 2]", LText("Perfect deterministic curve, yet r = 0!", "Curva perfetta, eppure r = 0!"))
            ),
            mlConnection = LText(
                "Feature correlation heatmaps expose redundant columns before training linear models.",
                "Le heatmap di correlazione rivelano feature ridondanti prima dell'addestramento."
            ),
            commonMistake = LText(
                "Assuming r = 0 means two variables are unrelated, or r = 0.9 proves causation.",
                "Credere che r = 0 significhi indipendenza o r = 0.9 provi causalità."
            ),
            keyTakeaways = listOf(LText("Pearson r measures ONLY linear association.", "r misura SOLO la relazione lineare.")),
            linkedLab = LabRoute.STATS
        ),
        Lesson(
            id = "csd_normal_dist",
            moduleId = "mod_calc_stats_deep",
            chapter = LText("Distributions", "Distribuzioni"),
            title = LText("The Normal Distribution & 68-95-99.7 Rule", "Distribuzione Normale e Regola 68-95-99.7"),
            summary = LText(
                "Understand why bell curves appear everywhere and how to flag outliers using Z-scores.",
                "Capisci perché la curva a campana compare ovunque e come trovare outlier con gli Z-score."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("csd_variance_std"),
            objectives = listOf(
                LText("Estimate probabilities using ±1σ, ±2σ, ±3σ", "Stimare probabilità con ±1σ, ±2σ, ±3σ")
            ),
            intuition = LText(
                "Many independent random effects add up to form a symmetric bell curve centered at μ with width σ. Roughly 68% fall within ±1σ, 95% within ±2σ, and 99.7% within ±3σ.",
                "Molti effetti casuali indipendenti sommati creano una campana simmetrica: ~68% entro ±1σ, ~95% entro ±2σ, ~99.7% entro ±3σ."
            ),
            analogy = LText(
                "Adult heights, measurement noise, and exam score averages naturally cluster near the center.",
                "Altezze umane ed errori di misura si concentrano naturalmente attorno al centro."
            ),
            formula = "z = \\frac{x - \\mu}{\\sigma}",
            symbols = listOf(
                SymbolMeaning("z", LText("How many std deviations x sits from the mean", "Quante deviazioni standard x dista dalla media"))
            ),
            workedSteps = listOf(
                WorkedStep("μ = 100, σ = 15, x = 130", LText("z = (130 - 100)/15 = +2.0 (top ~2.5%).", "z = +2.0 (top ~2,5%)."))
            ),
            mlConnection = LText(
                "Neural network weights are often initialized from scaled Gaussian noise to keep signals stable.",
                "I pesi delle reti neurali sono spesso inizializzati con rumore gaussiano."
            ),
            commonMistake = LText(
                "Assuming real skewed data (like income or house prices) is always normally distributed.",
                "Supporre che dati asimmetrici come i redditi siano sempre normali."
            ),
            keyTakeaways = listOf(LText("68-95-99.7 gives fast mental sanity checks.", "68-95-99.7 offre verifiche mentali rapide.")),
            linkedLab = LabRoute.STATS
        )
    )
)
