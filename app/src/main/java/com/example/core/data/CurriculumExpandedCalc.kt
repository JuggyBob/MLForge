package com.example.core.data

import com.example.core.localization.LText

val extraCalcLessons: List<Lesson> = listOf(
    Lesson(
        id = "c3_prod_quot_rules",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 3 · Differentiation Rules", "Capitolo 3 · Regole di Derivazione"),
        title = LText("Product & Quotient Rules", "Regola del Prodotto e del Quoziente"),
        summary = LText(
            "Differentiate multiplied and divided expressions — key for softmax and gating derivations.",
            "Deriva prodotti e rapporti di funzioni — essenziale per softmax e gate neurali."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("csd_deriv_rules"),
        objectives = listOf(
            LText("Apply (fg)' = f'g + fg' cleanly.", "Applicare correttamente (fg)' = f'g + fg'."),
            LText("Avoid the common trap of differentiating factors separately.", "Evitare l'errore di moltiplicare le derivate.")
        ),
        intuition = LText(
            "If a rectangle grows both in width f(x) and height g(x), total area change comes from TWO thin strips added together: f'·g (width grows) PLUS f·g' (height grows)!",
            "Se un rettangolo cresce sia in larghezza f(x) sia in altezza g(x), la variazione dell'area somma DUE contributi: f'·g più f·g'!"
        ),
        analogy = LText(
            "Revenue = Price × Quantity. If both price rises and customers buy more, total revenue change blends both effects.",
            "Ricavo = Prezzo × Quantità: la variazione totale somma l'effetto della variazione del prezzo e quello della quantità."
        ),
        formula = "(fg)' = f'g + fg' \\qquad \\left(\\frac{f}{g}\\right)' = \\frac{f'g - fg'}{g^2}",
        symbols = listOf(
            SymbolMeaning("f', g'", LText("Individual derivatives of each factor.", "Derivate individuali di ciascun fattore."))
        ),
        workedExampleTitle = LText("Differentiate f(x) = x · eˣ", "Deriva f(x) = x · eˣ"),
        workedSteps = listOf(
            WorkedStep("Let u = x (u'=1) and v = eˣ (v'=eˣ)", LText("Identify both factors.", "Identifica i due fattori.")),
            WorkedStep("(uv)' = 1·eˣ + x·eˣ = (1 + x)eˣ", LText("Combine using product rule!", "Applica la regola del prodotto!"))
        ),
        mlConnection = LText(
            "Deriving LSTM gates, softmax Jacobians, and probability likelihood ratios uses the product and quotient rules.",
            "Le derivate dei gate LSTM e della softmax usano le regole del prodotto e del quoziente."
        ),
        commonMistake = LText(
            "Writing (fg)' = f' · g'. That is almost NEVER true!",
            "Scrivere (fg)' = f' · g': è quasi sempre sbagliato!"
        ),
        keyTakeaways = listOf(
            LText("Product rule: derivative of first × second + first × derivative of second.", "Regola del prodotto: f'g + fg'.")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c4_exp_log_deriv",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 3 · Differentiation Rules", "Capitolo 3 · Regole di Derivazione"),
        title = LText("Derivatives of eˣ, ln(x) & Sigmoid", "Derivate di eˣ, ln(x) e Sigmoide"),
        summary = LText(
            "Discover why eˣ is its own slope and why Sigmoid's derivative simplifies to σ(1 - σ).",
            "Scopri perché eˣ è la sua stessa derivata e perché quella della sigmoide è σ(1 - σ)."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 9,
        prerequisites = listOf("f4_logs_exp", "csd_chain_rule"),
        objectives = listOf(
            LText("Recall d/dx(eˣ) = eˣ and d/dx(ln x) = 1/x.", "Ricordare d/dx(eˣ) = eˣ e d/dx(ln x) = 1/x."),
            LText("Evaluate sigmoid derivative σ'(z) = σ(z)(1 - σ(z)) quickly.", "Calcolare σ'(z) = σ(z)(1 - σ(z)).")
        ),
        intuition = LText(
            "Euler's number e ≈ 2.718 was born specifically so that the slope of eˣ at ANY point equals its exact height eˣ! Meanwhile, the slope of ln(x) is 1/x — steeper near 0, flatter for huge x. Combining them via the chain rule makes Sigmoid's slope depend purely on its output!",
            "Il numero e nasce proprio affinché la pendenza di eˣ sia uguale a eˣ stessa! E grazie alla regola della catena la derivata della sigmoide diventa semplicemente σ(z)(1 - σ(z))."
        ),
        analogy = LText(
            "Sigmoid peaks in slope right at the center (0.5 × 0.5 = 0.25) and flattens near 0 when output is very sure (near 0 or 1).",
            "La sigmoide ha pendenza massima al centro (0,25) e quasi zero agli estremi."
        ),
        formula = "\\frac{d}{dx}e^x = e^x,\\quad \\frac{d}{dx}\\ln(x)=\\frac{1}{x},\\quad \\sigma'(z)=\\sigma(z)(1-\\sigma(z))",
        symbols = listOf(
            SymbolMeaning("\\sigma'(z)", LText("Maximum 0.25 at z = 0; shrinks near extremes.", "Massimo 0,25 a z = 0; si annulla agli estremi."))
        ),
        workedExampleTitle = LText("Evaluate σ'(0) and why deep sigmoid nets saturate", "Calcola σ'(0) e la saturazione della sigmoide"),
        workedSteps = listOf(
            WorkedStep("At z = 0: σ(0) = 0.5 → σ'(0) = 0.5(0.5) = 0.25", LText("Steepest slope is only 0.25!", "La pendenza massima è solo 0,25!")),
            WorkedStep("At z = 5: σ(5) ≈ 0.993 → σ'(5) ≈ 0.007", LText("Gradient shrinks 140× — vanishing gradients!", "Il gradiente si schiaccia → vanishing gradient!"))
        ),
        mlConnection = LText(
            "This exact formula σ'(z) ≤ 0.25 explains why ReLU replaced Sigmoid in hidden layers of deep networks!",
            "Il limite σ'(z) ≤ 0,25 spiega perché ReLU ha sostituito la sigmoide negli strati nascosti!"
        ),
        commonMistake = LText(
            "Forgetting chain rule on ln(p): d/dp [-ln(1-p)] = +1/(1-p) with a minus-times-minus flip!",
            "Dimenticare il segno interno nella derivata di ln(1 - p)."
        ),
        keyTakeaways = listOf(
            LText("σ'(z) = σ(z)(1 - σ(z)) is trivial to compute during backprop.", "σ'(z) = σ(z)(1 - σ(z)) è immediata in backpropagation.")
        ),
        linkedLab = LabRoute.NEURAL_NET,
        check = KnowledgeCheck(
            question = LText("What is the maximum possible slope σ'(z) of the logistic sigmoid function?", "Qual è la massima pendenza possibile σ'(z) della sigmoide?"),
            options = listOf(LText("0.25 (at z = 0)", "0,25 (in z = 0)"), LText("1.0", "1,0"), LText("0.5", "0,5")),
            correctIndex = 0,
            hint = LText("Plug σ(0) = 0.5 into σ(1 - σ).", "Inserisci σ(0) = 0,5 in σ(1 - σ)."),
            explanation = LText("0.5 × (1 - 0.5) = 0.25.", "0,5 × (1 - 0,5) = 0,25.")
        )
    ),
    Lesson(
        id = "c5_higher_derivs",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 4 · Curvature & Optima", "Capitolo 4 · Curvatura e Ottimi"),
        title = LText("Second Derivatives & Curvature", "Derivate Seconde e Curvatura"),
        summary = LText(
            "Distinguish steep canyons from gentle bowls by measuring how fast the slope itself changes.",
            "Distingui canyon ripidi da ciotole dolci misurando quanto velocemente cambia la pendenza."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 7,
        prerequisites = listOf("csd_deriv_rules"),
        objectives = listOf(
            LText("Compute f''(x) as the derivative of f'(x).", "Calcolare f''(x) come derivata di f'(x)."),
            LText("Read f'' > 0 as upward-curving (cup / minimum) and f'' < 0 as downward (cap / max).", "Leggere f'' > 0 come concavità verso l'alto e f'' < 0 verso il basso.")
        ),
        intuition = LText(
            "Position is f(x), speed is f'(x), and acceleration is f''(x). On a loss landscape, f''(x) measures curvature: big positive curvature means narrow steep walls (easy to overshoot!), while small positive curvature means a wide forgiving valley.",
            "Posizione = f(x), velocità = f'(x), accelerazione = f''(x). Sulla loss f'' misura la curvatura: f'' grande indica pareti ripide dove è facile oltrepassare il minimo."
        ),
        analogy = LText(
            "A sharp hairpin turn vs a wide highway bend — curvature dictates your safe speed limit (learning rate!).",
            "Una curva a gomito contro un curvone autostradale: la curvatura detta la velocità massima (learning rate!)."
        ),
        formula = "f''(x) = \\frac{d^2 f}{dx^2} \\qquad \\text{Stable } \\eta < \\frac{2}{f''(x^*)}",
        symbols = listOf(
            SymbolMeaning("f''(x)", LText("Curvature (second derivative).", "Curvatura (derivata seconda)."))
        ),
        workedExampleTitle = LText("Analyze curvature of f(x) = 5x² vs g(x) = 0.2x²", "Analizza f(x) = 5x² vs g(x) = 0,2x²"),
        workedSteps = listOf(
            WorkedStep("f''(x) = 10  (steep narrow bowl; η must stay < 0.2)", LText("Large curvature forces smaller learning rates.", "Alta curvatura richiede learning rate più piccolo.")),
            WorkedStep("g''(x) = 0.4  (wide shallow bowl; safe up to η < 5)", LText("Gentle curvature allows larger steps.", "Bassa curvatura consente passi più ampi."))
        ),
        mlConnection = LText(
            "Sharpness-aware training (SAM) and second-order Newton methods use curvature f'' to rescale steps automatically.",
            "I metodi di Newton del secondo ordine usano f'' per adattare automaticamente il passo."
        ),
        commonMistake = LText(
            "Confusing f'(x) = 0 as always being a minimum — check f''(x) > 0 to confirm it's a valley bottom rather than a peak!",
            "Credere che f'(x) = 0 sia sempre un minimo: serve f''(x) > 0 per confermare la valle!"
        ),
        keyTakeaways = listOf(
            LText("f'' > 0 curves upward like a cup; f'' < 0 curves downward.", "f'' > 0 curva verso l'alto (minimo); f'' < 0 verso il basso (massimo).")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c6_critical_pts",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 4 · Curvature & Optima", "Capitolo 4 · Curvatura e Ottimi"),
        title = LText("Minima, Maxima & Saddle Points", "Minimi, Massimi e Punti di Sella"),
        summary = LText(
            "Why zero gradient in high dimensions usually means a Pringle-chip saddle rather than a local minimum.",
            "Perché gradiente nullo in alte dimensioni indica spesso un punto di sella a forma di Pringle."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("c5_higher_derivs", "csd_gradient"),
        objectives = listOf(
            LText("Solve ∇f = 0 to find critical points.", "Risolvere ∇f = 0 per trovare i punti critici."),
            LText("Contrast local minima, global minima, and saddle points.", "Distinguere minimi locali, globali e punti di sella.")
        ),
        intuition = LText(
            "Where the slope hits zero, gradient descent stops moving. In 1D you get valleys or peaks, plus flat shelves like x³. In millions of dimensions, you get saddle points: curves UP along some weights and DOWN along others — shaped like a horse saddle!",
            "Dove la pendenza è zero, la discesa si ferma. In milioni di dimensioni quasi tutti i punti con gradiente nullo sono punti di sella: salgono lungo alcuni assi e scendono lungo altri!"
        ),
        analogy = LText(
            "A mountain pass: standing at the pass, East/West climbs up steep peaks while North/South slopes steeply downhill into valleys.",
            "Un passo montano: a Est e Ovest sale verso le cime, a Nord e Sud scende a valle."
        ),
        formula = "\\nabla L(\\mathbf{w}^*) = \\mathbf{0},\\qquad f(x, y) = x^2 - y^2",
        symbols = listOf(
            SymbolMeaning("x² - y²", LText("Classic saddle point at (0, 0).", "Classico punto di sella nell'origine."))
        ),
        workedExampleTitle = LText("Inspect f(x, y) = x² - y² near (0, 0)", "Esamina f(x, y) = x² - y² vicino a (0, 0)"),
        workedSteps = listOf(
            WorkedStep("∇f = [2x, -2y] = [0, 0] at (0, 0)", LText("Gradient vanishes at origin!", "Il gradiente si annulla in (0, 0).")),
            WorkedStep("Move along x: +0.01 → +0.0001 (UP). Move along y: +0.01 → -0.0001 (DOWN)", LText("Any slight nudge in y lets gradient descent slide off!", "Una minima spinta su y fa scivolare giù la discesa!"))
        ),
        mlConnection = LText(
            "Mini-batch noise in Stochastic Gradient Descent naturally shakes parameters off saddle points in deep neural nets!",
            "Il rumore dei mini-batch nella SGD fa scivolare facilmente la rete fuori dai punti di sella!"
        ),
        commonMistake = LText(
            "Assuming neural network training gets permanently stuck because of local minima — usually saddle plateaus slow it down.",
            "Temere soprattutto i minimi locali nelle reti grandi: spesso sono i plateau dei punti di sella a rallentare."
        ),
        keyTakeaways = listOf(
            LText("∇f = 0 finds critical points, which include saddles.", "∇f = 0 trova i punti critici, inclusi i punti di sella.")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c7_directional_grad",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 5 · Multivariable Geometry", "Capitolo 5 · Geometria Multivariabile"),
        title = LText("Directional Derivatives & Contours", "Derivate Direzionali e Linee di Livello"),
        summary = LText(
            "See why ∇f always points at a crisp 90° angle perpendicular to contour lines.",
            "Scopri perché il gradiente ∇f è sempre perpendicolare a 90° rispetto alle linee di livello."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("csd_gradient", "la2_dot_product"),
        objectives = listOf(
            LText("Compute slope along any unit direction u via ∇f · u.", "Calcolare la pendenza lungo qualsiasi direzione unitaria u con ∇f · u."),
            LText("Use ∇f · u = ‖∇f‖ cos θ to prove -∇f is steepest descent.", "Usare ∇f · u = ‖∇f‖ cos θ per dimostrare la massima discesa.")
        ),
        intuition = LText(
            "Topographic contour maps draw curves of constant height (iso-loss rings). Walking along a contour ring gives slope 0 (∇f · u = 0), so the gradient vector MUST sit 90° perpendicular to the contour! Stepping strictly along u = -∇f / ‖∇f‖ makes cos θ = -1 — guaranteed steepest possible drop.",
            "Sulle mappe topografiche le curve di livello hanno pendenza zero (∇f · u = 0), quindi ∇f è sempre a 90° dalle curve di livello! Andare verso -∇f massimizza la discesa."
        ),
        analogy = LText(
            "Walking straight across contour lines drops altitude fastest; walking parallel to contour lines keeps your elevation flat.",
            "Tagliare perpendicolarmente le curve di livello fa scendere più in fretta."
        ),
        formula = "D_{\\hat{u}} f = \\nabla f \\cdot \\hat{u} = \\|\\nabla f\\|\\cos(\\theta)",
        symbols = listOf(
            SymbolMeaning("\\hat{u}", LText("Unit direction vector (‖û‖ = 1).", "Versore di direzione unitario."))
        ),
        workedExampleTitle = LText("Best direction vs contour walk", "Direzione migliore vs cammino in piano"),
        workedSteps = listOf(
            WorkedStep("Suppose ∇f = [3, 4] (‖∇f‖ = 5)", LText("Gradient norm tells maximum possible slope = 5.", "La norma del gradiente dà pendenza massima 5.")),
            WorkedStep("Step along û = [-3/5, -4/5] → slope = -5", LText("Steepest possible downhill step!", "Discesa più ripida possibile!"))
        ),
        mlConnection = LText(
            "Elongated elliptical loss contours cause plain gradient descent to bounce side to side instead of pointing straight at the center.",
            "Curve di livello ellittiche allungate fanno rimbalzare la discesa del gradiente da un lato all'altro."
        ),
        commonMistake = LText(
            "Using an un-normalized vector u in ∇f · u, which scales the slope artificially.",
            "Dimenticare di normalizzare u (‖û‖ = 1) prima di calcolare la derivata direzionale."
        ),
        keyTakeaways = listOf(
            LText("Gradient points steepest uphill and orthogonal to contour lines.", "Il gradiente punta in salita massima, ortogonale alle curve di livello.")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c8_jacobian_hessian",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 5 · Multivariable Geometry", "Capitolo 5 · Geometria Multivariabile"),
        title = LText("Jacobians & Hessians Simply Explained", "Matrici Jacobiana ed Hessiana"),
        summary = LText(
            "Scale single-output gradients up to vector outputs (Jacobian) and second derivatives (Hessian).",
            "Estendi il gradiente a output vettoriali (Jacobiana) e derivate seconde (Hessiana)."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 9,
        prerequisites = listOf("csd_gradient", "lad_symmetric_spd"),
        objectives = listOf(
            LText("Read the shape of a Jacobian matrix for vector functions f: ℝⁿ → ℝᵐ.", "Capire la shape della matrice Jacobiana per f: ℝⁿ → ℝᵐ."),
            LText("Interpret the Hessian matrix as local curvature in all directions.", "Interpretare l'Hessiana come curvatura locale in tutte le direzioni.")
        ),
        intuition = LText(
            "When a function takes n inputs and returns m outputs (like a neural layer!), collect every output's gradient as a row inside an m×n matrix: that is the Jacobian J. When a scalar loss f takes n weights, arrange all second partial derivatives ∂²f/(∂wᵢ∂wⱼ) into a symmetric n×n matrix: the Hessian H!",
            "Se una funzione ha n input e m output (come uno strato neurale), tutte le derivate parziali formano la Jacobiana m×n. Le derivate seconde della loss formano la matrice Hessiana n×n."
        ),
        analogy = LText(
            "Scalar gradient is the slope vector; Jacobian is the multi-output sensitivity matrix; Hessian is the full multi-dimensional curvature matrix.",
            "Gradiente = pendenza scalare; Jacobiana = sensibilità multi-output; Hessiana = matrice completa delle curvature."
        ),
        formula = "J_{ij} = \\frac{\\partial f_i}{\\partial x_j},\\qquad H_{ij} = \\frac{\\partial^2 L}{\\partial w_i\\partial w_j}",
        symbols = listOf(
            SymbolMeaning("J", LText("m×n first-derivative matrix for vector-valued layers.", "Matrice m×n delle derivate prime.")),
            SymbolMeaning("H", LText("n×n symmetric curvature matrix.", "Matrice simmetrica n×n delle derivate seconde."))
        ),
        workedExampleTitle = LText("Matrix sizes for a 10→4 layer vs scalar loss", "Dimensioni per uno strato 10→4 e una loss scalare"),
        workedSteps = listOf(
            WorkedStep("Layer outputs 4 numbers from 10 inputs → J shape (4, 10)", LText("Chain rule multiplies layer Jacobians neatly!", "La regola della catena moltiplica le Jacobiane!")),
            WorkedStep("10 weights feeding 1 scalar loss → H shape (10, 10)", LText("All positive Hessian eigenvalues → strict bowl minimum.", "Autovalori tutti positivi → minimo stretto."))
        ),
        mlConnection = LText(
            "Reverse-mode autograd computes Vector-Jacobian Products (VJP) without ever storing huge explicit Jacobian matrices in memory!",
            "Autograd calcola prodotti Vettore–Jacobiana (VJP) senza mai costruire in memoria intere matrici gigantesche!"
        ),
        commonMistake = LText(
            "Trying to store an n×n Hessian when n = 1 billion parameters — it would take exabytes of RAM!",
            "Provare a memorizzare un'Hessiana esplicita n×n con miliardi di parametri!"
        ),
        keyTakeaways = listOf(
            LText("Autograd uses Jacobian–vector chains to keep memory linear.", "Autograd usa catene Vettore–Jacobiana per mantenere la memoria lineare.")
        )
    ),
    Lesson(
        id = "c9_convexity",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 6 · Optimization Landscape", "Capitolo 6 · Paesaggi di Ottimizzazione"),
        title = LText("Convex vs Non-Convex Optimization", "Ottimizzazione Convessa vs Non Convessa"),
        summary = LText(
            "Why linear regression has ONE guaranteed global valley while neural nets wander bumpy landscapes.",
            "Perché la regressione lineare ha UNA sola valle globale mentre le reti neurali esplorano paesaggi complessi."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("c6_critical_pts"),
        objectives = listOf(
            LText("Apply the chord test to identify convex curves.", "Usare il test della corda per riconoscere funzioni convesse."),
            LText("Know which classic ML losses are convex (OLS, Logistic, SVM) vs non-convex (Neural Nets).", "Distinguere problemi convessi (OLS, Logistica, SVM) da non convessi (Reti Neurali).")
        ),
        intuition = LText(
            "A function is convex if connecting any two points on its graph with a straight ruler never dips below the curve itself — it forms ONE giant smooth bowl with no traps! Any minimum you find in a convex bowl is guaranteed to be the GLOBAL minimum.",
            "Una funzione è convessa se il segmento tra due suoi punti resta sempre sopra la curva: forma una sola grande ciotola! Ogni minimo trovato è automaticamente il minimo GLOBALE."
        ),
        analogy = LText(
            "Convex = one cereal bowl (drop a marble anywhere, it reaches the exact bottom). Non-convex = the Alps mountain range.",
            "Convesso = una ciotola liscia (un unico fondo). Non convesso = le Alpi piene di valli diverse."
        ),
        formula = "f(\\lambda x + (1-\\lambda)y) \\le \\lambda f(x) + (1-\\lambda)f(y) \\quad (\\lambda\\in[0,1])",
        symbols = listOf(
            SymbolMeaning("\\lambda", LText("Blend fraction sliding along the straight line between x and y.", "Frazione tra x e y lungo il segmento."))
        ),
        workedExampleTitle = LText("Compare MSE linear regression vs 2-layer NN", "Confronta regressione MSE vs rete a 2 strati"),
        workedSteps = listOf(
            WorkedStep("Linear MSE (Xw - y)²: always convex bowl!", LText("All initializations converge to the same optimal loss.", "Qualsiasi inizializzazione converge alla stessa loss.")),
            WorkedStep("Neural Net: swapping hidden neurons gives identical symmetry peaks/valleys!", LText("Non-convex, so random initialization and Adam matter!", "Non convesso: contano inizializzazione e ottimizzatore."))
        ),
        mlConnection = LText(
            "Logistic Regression, Ridge/Lasso, and SVMs are 100% convex — reliable, repeatable, fast!",
            "Regressione logistica, Ridge/Lasso e SVM sono problemi convessi e garantiscono l'ottimo globale."
        ),
        commonMistake = LText(
            "Assuming non-convex means gradient descent won't work — overparameterized neural nets still reach good valleys cleanly.",
            "Pensare che il non convesso non sia addestrabile: le reti moderne trovano ottime soluzioni."
        ),
        keyTakeaways = listOf(
            LText("Convex = every local minimum is global.", "Convesso = ogni minimo locale è globale.")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c10_sgd_minibatch",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 6 · Modern Optimizers", "Capitolo 6 · Ottimizzatori Moderni"),
        title = LText("Batch, Stochastic & Mini-Batch GD", "Batch, Stochastic e Mini-Batch GD"),
        summary = LText(
            "Why computing gradients on 32–256 examples at a time beats scanning millions of rows per step.",
            "Perché calcolare i gradienti su 32–256 esempi alla volta batte la scansione dell'intero dataset."
        ),
        difficulty = Difficulty.INTERMEDIATE,
        durationMinutes = 8,
        prerequisites = listOf("c2_gradient_descent"),
        objectives = listOf(
            LText("Contrast Full-Batch, Stochastic (B=1), and Mini-Batch GD.", "Confrontare Full-Batch, Stocastico (B=1) e Mini-Batch GD."),
            LText("Calculate steps per epoch from dataset size N and batch size B.", "Calcolare gli step per epoca da N e batch size B.")
        ),
        intuition = LText(
            "Full-Batch reads all 1,000,000 training images just to take ONE step — painfully slow! Pure SGD (B = 1) steps fast after each single image, but its noisy steps jump wildly. Mini-Batch (say B = 64) averages enough examples to smooth noise while running lightning fast on GPU matrix multiplies!",
            "Il Full-Batch legge 1 milione di immagini per fare UN solo passo. SGD (B=1) è rapidissimo ma rumoroso. Il Mini-Batch (es. 64) bilancia velocità GPU e direzione stabile."
        ),
        analogy = LText(
            "Estimating a city's height preference: polling every citizen (Full Batch) takes months; asking 1 person (SGD) is chaotic; surveying a random 64-person sample (Mini-Batch) is fast and accurate.",
            "Chiedere a tutta la città è lento; a una persona è caotico; un campione casuale di 64 persone è rapido e affidabile."
        ),
        formula = "\\mathbf{w}_{t+1} = \\mathbf{w}_t - \\frac{\\eta}{|\\mathcal{B}|}\\sum_{i\\in\\mathcal{B}} \\nabla \\ell_i(\\mathbf{w}_t)",
        symbols = listOf(
            SymbolMeaning("|\\mathcal{B}|", LText("Mini-batch size (e.g., 32, 64, 128).", "Dimensione del mini-batch (es. 32, 64, 128)."))
        ),
        workedExampleTitle = LText("Dataset N = 1,000, Batch size B = 50", "Dataset N = 1.000, Batch size B = 50"),
        workedSteps = listOf(
            WorkedStep("1000 / 50 = 20 updates per epoch", LText("Each epoch updates weights 20× instead of once!", "Ogni epoca aggiorna i pesi 20 volte!")),
            WorkedStep("Shuffle data each epoch", LText("Prevents ordered mini-batch bias.", "Mescola i dati ad ogni epoca."))
        ),
        mlConnection = LText(
            "Every modern neural training loop shuffles the dataset into mini-batches and performs N/B gradient steps per epoch.",
            "Ogni ciclo di addestramento moderno mescola il dataset in mini-batch ad ogni epoca."
        ),
        commonMistake = LText(
            "Forgetting to shuffle sorted training data — feeding all 'class 0' batches followed by all 'class 1' batches wrecks convergence!",
            "Dimenticare di mescolare dati ordinati per classe!"
        ),
        keyTakeaways = listOf(
            LText("Mini-batches trade tiny gradient noise for huge speedups and saddle escape.", "I mini-batch offrono velocità e aiutano a evitare punti di sella.")
        ),
        linkedLab = LabRoute.CALCULUS
    ),
    Lesson(
        id = "c11_momentum_adam",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 6 · Modern Optimizers", "Capitolo 6 · Ottimizzatori Moderni"),
        title = LText("Momentum, RMSProp & the Adam Optimizer", "Momentum, RMSProp e l'Ottimizzatore Adam"),
        summary = LText(
            "Give gradient descent physical inertia + per-weight adaptive step sizes for effortless convergence.",
            "Aggiungi inerzia fisica e passi adattivi per peso per una convergenza molto più rapida."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 10,
        prerequisites = listOf("c10_sgd_minibatch"),
        objectives = listOf(
            LText("See how Momentum smooths zig-zags using velocity v.", "Vedere come il Momentum smorza le oscillazioni."),
            LText("Understand Adam = Momentum (first moment m) + RMSProp (second moment v).", "Capire Adam = Momentum + RMSProp.")
        ),
        intuition = LText(
            "Plain GD rolls downhill without memory, bouncing back and forth across steep canyon walls. Momentum adds a heavy rolling ball's velocity: oscillations cancel out while steady downhill directions build speed! RMSProp shrinks steps on noisy huge-gradient weights and boosts tiny-gradient weights. Adam combines BOTH!",
            "La discesa semplice rimbalza nelle valli strette. Il Momentum aggiunge l'inerzia di una palla pesante che accelera lungo la valle. RMSProp scala il passo per ciascun peso. Adam unisce entrambi!"
        ),
        analogy = LText(
            "A heavy bowling ball rolling down a ribbed gutter glides smoothly along the valley center rather than zigzagging like a light ping-pong ball.",
            "Una palla da bowling pesante ignora le piccole buche laterali e scende dritta al centro."
        ),
        formula = "m_t = \\beta_1 m_{t-1} + (1-\\beta_1)g_t,\\quad v_t = \\beta_2 v_{t-1} + (1-\\beta_2)g_t^2,\\quad \\Delta w = -\\frac{\\eta\\,\\hat{m}_t}{\\sqrt{\\hat{v}_t}+\\epsilon}",
        symbols = listOf(
            SymbolMeaning("m_t", LText("Exponential moving average of gradients (velocity).", "Media mobile dei gradienti (velocità).")),
            SymbolMeaning("v_t", LText("Moving average of squared gradients (adaptive scale).", "Media mobile dei quadrati dei gradienti."))
        ),
        workedExampleTitle = LText("Default Adam settings in modern ML", "Valori tipici di Adam nel ML moderno"),
        workedSteps = listOf(
            WorkedStep("β₁ = 0.9,  β₂ = 0.999,  ε = 1e-8", LText("Retains ~90% prior direction, normalizes by RMS gradient size.", "Conserva ~90% della direzione e normalizza per la scala RMS.")),
            WorkedStep("lr = 3e-4 (often ideal Adam baseline)", LText("Adaptive scaling works cleanly out of the box.", "Funziona quasi subito con lr = 3e-4."))
        ),
        mlConnection = LText(
            "AdamW (Adam with decoupled weight decay) is the standard optimizer training Transformers, diffusion models, and CNNs today.",
            "AdamW è oggi l'ottimizzatore predefinito per Transformer, reti vision e modelli generativi."
        ),
        commonMistake = LText(
            "Applying classical L2 penalty directly inside adaptive gradients instead of decoupled AdamW weight decay.",
            "Confondere la regolarizzazione L2 accoppiata con il weight decay disaccoppiato di AdamW."
        ),
        keyTakeaways = listOf(
            LText("Momentum cancels oscillation; adaptive scaling balances step sizes across weights.", "Il Momentum riduce le oscillazioni; v_t bilancia i passi per ogni peso.")
        ),
        linkedLab = LabRoute.CALCULUS,
        check = KnowledgeCheck(
            question = LText("Which two mechanisms does Adam combine?", "Quali due meccanismi combina l'ottimizzatore Adam?"),
            options = listOf(LText("Momentum + adaptive per-weight scaling (RMSProp)", "Momentum + scala adattiva per peso (RMSProp)"), LText("Decision trees + K-Means", "Alberi + K-Means"), LText("Only fixed constant step size", "Solo passo fisso costante")),
            correctIndex = 0,
            hint = LText("Look at m_t (mean gradient) and v_t (mean squared gradient).", "Guarda m_t e v_t nella formula di Adam."),
            explanation = LText("Adam tracks both first moment m_t (Momentum) and second moment v_t (RMSProp scaling).", "Adam traccia sia m_t (Momentum) sia v_t (scala RMSProp).")
        )
    ),
    Lesson(
        id = "c12_lr_schedules",
        moduleId = "mod_calculus",
        chapter = LText("Chapter 6 · Modern Optimizers", "Capitolo 6 · Ottimizzatori Moderni"),
        title = LText("LR Warmup, Cosine Decay & Gradient Clipping", "Warmup, Decay Coseno e Gradient Clipping"),
        summary = LText(
            "Keep deep training rock-steady: start gently, glide down with cosine annealing, and cap runaway spikes.",
            "Mantieni stabile il training profondo: parti dolcemente, scendi con il coseno e taglia i picchi."
        ),
        difficulty = Difficulty.ADVANCED,
        durationMinutes = 8,
        prerequisites = listOf("c11_momentum_adam"),
        objectives = listOf(
            LText("Understand why warmup prevents early Adam instability.", "Capire perché il warmup evita l'instabilità iniziale."),
            LText("Explain norm gradient clipping against exploding gradients.", "Spiegare il gradient clipping per norma contro l'esplosione dei gradienti.")
        ),
        intuition = LText(
            "At training step 1, weights are random and optimizer statistics aren't calibrated yet — jumping with max learning rate can shock parameters. Warmup ramps lr gently from 0 up to peak η, then Cosine Decay smoothly cools lr down toward 0 so weights settle precisely into the bottom of the valley! And if a single weird batch gives a giant gradient spike ‖g‖ > C, clipping rescales it back to norm C.",
            "All'inizio i pesi sono casuali: il Warmup aumenta dolcemente il learning rate da 0, poi il Cosine Decay lo riduce verso 0 per stabilizzare il minimo. Il Gradient Clipping taglia i gradienti troppo grandi."
        ),
        analogy = LText(
            "Cruising to a parking spot: accelerate smoothly from the curb (warmup), glide fast down the highway, then feather the brakes softly right into the spot (cosine decay).",
            "Guidare verso un parcheggio: partenza dolce (warmup), crociera veloce, frenata morbida finale (cosine decay)."
        ),
        formula = "\\text{if } \\|\\mathbf{g}\\| > C \\implies \\mathbf{g} \\leftarrow \\frac{C}{\\|\\mathbf{g}\\|}\\mathbf{g}",
        symbols = listOf(
            SymbolMeaning("C", LText("Maximum allowed gradient norm threshold (e.g., 1.0).", "Soglia massima per la norma del gradiente (es. 1,0)."))
        ),
        workedExampleTitle = LText("Clip gradient g = [6, 8] with threshold C = 5", "Clippa gradiente g = [6, 8] con soglia C = 5"),
        workedSteps = listOf(
            WorkedStep("‖g‖ = √(6² + 8²) = 10 > 5", LText("Norm exceeds threshold 5 by factor 2×.", "La norma è doppia della soglia.")),
            WorkedStep("g_clipped = (5 / 10)·[6, 8] = [3, 4]", LText("Keeps exact direction while fixing length = 5!", "Mantiene la direzione esatta riducendo la lunghezza a 5!"))
        ),
        mlConnection = LText(
            "Almost every Transformer pretraining run uses linear warmup + cosine learning rate decay + gradient norm clipping at 1.0.",
            "Quasi tutti i Transformer moderni usano warmup lineare + decay coseno + gradient clipping a 1,0."
        ),
        commonMistake = LText(
            "Clipping gradients element-by-element carelessly can alter direction; norm clipping preserves the exact downhill angle.",
            "Il clipping per norma preserva l'esatta direzione di discesa, a differenza del taglio per singolo elemento."
        ),
        keyTakeaways = listOf(
            LText("Warmup protects early steps; decay polishes final accuracy.", "Warmup protegge i primi passi; il decay rifinisce il minimo finale.")
        ),
        linkedLab = LabRoute.CALCULUS
    )
)
