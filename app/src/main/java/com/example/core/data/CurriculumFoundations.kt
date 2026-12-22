package com.example.core.data

import com.example.core.localization.LText

val foundationsModule = CurriculumModule(
    id = "mod_foundations",
    stageNumber = 1,
    title = LText("Mathematical Foundations", "Fondamenti Matematici"),
    subtitle = LText(
        "Functions, coordinates, lines, parabolas, radicals & logarithms explained from scratch",
        "Funzioni, coordinate, rette, parabole, radicali e logaritmi spiegati da zero"
    ),
    difficulty = Difficulty.BEGINNER,
    lessons = listOf(
        Lesson(
            id = "f1_functions",
            moduleId = "mod_foundations",
            chapter = LText("Chapter 1 · Language of Math", "Capitolo 1 · Il Linguaggio"),
            title = LText("Functions: Inputs & Outputs", "Funzioni: Input e Output"),
            summary = LText(
                "Understand functions as predictable machines that turn numbers into answers.",
                "Comprendi le funzioni come macchine prevedibili che trasformano numeri in risultati."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = emptyList(),
            objectives = listOf(
                LText("Recognize what f(x) means without fear of notation.", "Riconoscere il significato di f(x) senza timore della notazione."),
                LText("Evaluate simple and composed functions step by step.", "Calcolare funzioni semplici e composte passo dopo passo.")
            ),
            intuition = LText(
                "When we want to predict something — like a house price from its floor area — we need a reliable rule that connects an input to an output. A mathematical function is simply that rule: give it one input number x, and it always gives back exactly one output number f(x).",
                "Quando vogliamo prevedere qualcosa — come il prezzo di una casa dalla sua superficie — ci serve una regola affidabile che colleghi un ingresso a un risultato. Una funzione matematica è esattamente questa regola: le dai un numero in ingresso x, e lei restituisce sempre esattamente un numero f(x)."
            ),
            analogy = LText(
                "Think of a vending machine where you press code B2 (the input x) and receive a bottle of water (the output y). You can also chain two machines together — that is called function composition: the output of the first becomes the input of the second.",
                "Pensa a un distributore automatico: premi il codice B2 (l'input x) e ottieni una bottiglia d'acqua (l'output y). Puoi anche collegare due macchine in serie — si chiama composizione di funzioni: l'output della prima diventa l'input della seconda."
            ),
            formula = "y = f(x) = 2x + 3 \\quad \\big| \\quad g(f(x))",
            symbols = listOf(
                SymbolMeaning("x", LText("The input variable (what you feed in).", "La variabile di input (ciò che inserisci).")),
                SymbolMeaning("f", LText("The name of the rule/function.", "Il nome della regola/funzione.")),
                SymbolMeaning("f(x) or y", LText("The output produced for input x.", "L'output prodotto per l'input x.")),
                SymbolMeaning("g(f(x))", LText("First apply f to x, then feed that result into g.", "Applica prima f a x, poi passa quel risultato a g."))
            ),
            workedExampleTitle = LText("Evaluate f(4) and g(f(4)) where f(x) = 2x + 3, g(u) = u²", "Calcola f(4) e g(f(4)) con f(x) = 2x + 3, g(u) = u²"),
            workedSteps = listOf(
                WorkedStep("f(4) = 2(4) + 3", LText("Replace x with 4 everywhere.", "Sostituisci x con 4 ovunque.")),
                WorkedStep("= 8 + 3 = 11", LText("Multiply first, then add.", "Prima moltiplica, poi somma.")),
                WorkedStep("g(f(4)) = g(11) = 11² = 121", LText("Feed the output 11 into g to get 121.", "Inserisci l'output 11 in g per ottenere 121."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\ndef f(x):\n    return 2 * x + 3\n\nxs = np.array([1, 2, 4])\nprint(f(xs))  # [5 7 11]",
                explanation = LText(
                    "In NumPy, passing an array of inputs runs f(x) on every number at once — no loop needed.",
                    "In NumPy, passando un array di input esegui f(x) su tutti i numeri insieme, senza ciclo for."
                )
            ),
            mlConnection = LText(
                "Every machine learning model is a giant function y = f(x) whose rule is learned from data instead of written by hand. Neural networks are literally chains of composed functions.",
                "Ogni modello di machine learning è una grande funzione y = f(x) la cui regola viene appresa dai dati. Le reti neurali sono letteralmente catene di funzioni composte."
            ),
            commonMistake = LText(
                "f(x) does NOT mean 'f multiplied by x'. The parentheses show what input is fed into the rule f.",
                "f(x) NON significa 'f moltiplicato per x'. Le parentesi indicano quale input viene dato alla regola f."
            ),
            keyTakeaways = listOf(
                LText("A function maps every input to one predictable output.", "Una funzione associa ogni input a un unico output prevedibile."),
                LText("Function composition chains rules: output of one feeds the next.", "La composizione concatena le regole: l'output di una alimenta la successiva.")
            ),
            linkedLab = LabRoute.FUNCTIONS,
            glossaryIds = listOf("function", "scalar"),
            check = KnowledgeCheck(
                question = LText("If f(x) = 3x - 2, what is f(5)?", "Se f(x) = 3x - 2, quanto vale f(5)?"),
                options = listOf(LText("13", "13"), LText("15", "15"), LText("9", "9"), LText("17", "17")),
                correctIndex = 0,
                hint = LText("Replace x with 5, multiply by 3, then subtract 2.", "Sostituisci x con 5, moltiplica per 3 e sottrai 2."),
                explanation = LText("3 × 5 = 15, and 15 - 2 = 13. Remember to multiply before subtracting.", "3 × 5 = 15, e 15 - 2 = 13. Ricorda la precedenza della moltiplicazione.")
            )
        ),
        Lesson(
            id = "f2_lines",
            moduleId = "mod_foundations",
            chapter = LText("Chapter 2 · Coordinate Plane", "Capitolo 2 · Piano Cartesiano"),
            title = LText("Straight Lines: Slope & Intercept", "Rette: Pendenza e Intercetta"),
            summary = LText(
                "See how just two numbers — m and b — control every straight line on a graph.",
                "Scopri come soli due numeri — m e b — controllano ogni retta sul grafico."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("f1_functions"),
            objectives = listOf(
                LText("Read slope (rise over run) and y-intercept directly from a graph.", "Leggere pendenza e intercetta direttamente dal grafico."),
                LText("Connect y = mx + b directly to machine learning weights and bias.", "Collegare y = mx + b ai pesi e al bias del machine learning.")
            ),
            intuition = LText(
                "To draw a straight line, you only need to know two things: where it crosses the vertical y-axis (your starting height), and how steeply it tilts as you step 1 unit to the right (its slope).",
                "Per disegnare una retta servono solo due informazioni: dove incrocia l'asse verticale y (l'altezza di partenza) e quanto sale o scende quando avanzi di 1 unità verso destra (la pendenza)."
            ),
            analogy = LText(
                "Imagine a taxi ride: there is a fixed base fee when you sit down (b = intercept) and a price per kilometer driven (m = slope). Distance x tells you the total fare y.",
                "Pensa a una corsa in taxi: c'è una tariffa fissa alla partenza (b = intercetta) e un costo per chilometro percorso (m = pendenza). La distanza x determina il prezzo totale y."
            ),
            formula = "y = mx + b \\qquad m = \\frac{y_2 - y_1}{x_2 - x_1}",
            symbols = listOf(
                SymbolMeaning("m", LText("Slope: how much y changes when x increases by 1.", "Pendenza: quanto cambia y quando x aumenta di 1.")),
                SymbolMeaning("b", LText("y-intercept: the value of y when x = 0.", "Intercetta: il valore di y quando x = 0.")),
                SymbolMeaning("Δy / Δx", LText("Rise over run between two points.", "Rapporto tra dislivello verticale e spostamento orizzontale."))
            ),
            workedExampleTitle = LText("Find the line through (1, 5) and (3, 9)", "Trova la retta passante per (1, 5) e (3, 9)"),
            workedSteps = listOf(
                WorkedStep("m = (9 - 5) / (3 - 1) = 4 / 2 = 2", LText("Moving 2 steps right raises y by 4, so 2 per step.", "Spostandoci di 2 a destra y sale di 4: quindi 2 per passo.")),
                WorkedStep("5 = 2(1) + b  →  b = 3", LText("Plug one point into y = mx + b to solve for b.", "Inserisci un punto in y = mx + b per trovare b.")),
                WorkedStep("y = 2x + 3", LText("Check with (3, 9): 2(3) + 3 = 9. Exact match!", "Verifica con (3, 9): 2(3) + 3 = 9. Esatto!"))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nx = np.array([0, 1, 2, 3])\nm, b = 2.0, 3.0\ny = m * x + b\nprint(y)  # [3. 5. 7. 9.]",
                explanation = LText(
                    "Changing m tilts the array of predictions; changing b shifts all predictions up or down equally.",
                    "Cambiare m inclina le previsioni; cambiare b le sposta tutte in alto o in basso."
                )
            ),
            mlConnection = LText(
                "Linear regression literally searches for the best slope (called weight w) and intercept (called bias b) so the line y = wx + b passes as close as possible to your data points.",
                "La regressione lineare cerca letteralmente la migliore pendenza (chiamata peso w) e intercetta (bias b) per far passare y = wx + b il più vicino possibile ai dati."
            ),
            commonMistake = LText(
                "A negative slope (m < 0) means the line goes DOWN from left to right. A slope of 0 means a flat horizontal line.",
                "Una pendenza negativa (m < 0) significa che la retta SCENDE da sinistra a destra. Una pendenza 0 è una linea orizzontale."
            ),
            keyTakeaways = listOf(
                LText("Slope m measures steepness and direction.", "La pendenza m misura inclinazione e direzione."),
                LText("Intercept b sets the vertical anchor at x = 0.", "L'intercetta b fissa il punto verticale a x = 0.")
            ),
            linkedLab = LabRoute.FUNCTIONS,
            glossaryIds = listOf("slope", "linear_regression"),
            check = KnowledgeCheck(
                question = LText("Where does y = -2x + 4 cross the vertical y-axis?", "Dove incrocia l'asse verticale y la retta y = -2x + 4?"),
                options = listOf(LText("(0, 4)", "(0, 4)"), LText("(0, -2)", "(0, -2)"), LText("(4, 0)", "(4, 0)"), LText("(2, 0)", "(2, 0)")),
                correctIndex = 0,
                hint = LText("On the y-axis, x is always 0.", "Sull'asse y, x vale sempre 0."),
                explanation = LText("Plug x = 0: y = -2(0) + 4 = 4, giving the point (0, 4).", "Sostituisci x = 0: y = -2(0) + 4 = 4, quindi (0, 4).")
            )
        ),
        Lesson(
            id = "f3_parabolas",
            moduleId = "mod_foundations",
            chapter = LText("Chapter 3 · Curves & Growth", "Capitolo 3 · Curve e Crescita"),
            title = LText("Parabolas & Quadratic Shapes", "Parabole e Forme Quadratiche"),
            summary = LText(
                "See why U-shaped curves are the secret behind measuring errors and finding minimums.",
                "Scopri perché le curve a U sono il segreto per misurare l'errore e trovare il minimo."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 8,
            prerequisites = listOf("f2_lines"),
            objectives = listOf(
                LText("Understand how a, b, and c shape the parabola y = ax² + bx + c.", "Capire come a, b e c modellano la parabola y = ax² + bx + c."),
                LText("Recognize the vertex as the lowest (or highest) point.", "Riconoscere il vertice come punto più basso o più alto.")
            ),
            intuition = LText(
                "Unlike straight lines, whose slope never changes, a parabola bends into a smooth U-shape (when a > 0) or an upside-down arch (when a < 0). Its special bottom point — the vertex — is where the curve momentarily flattens out.",
                "A differenza di una retta, una parabola si piega a forma di U (quando a > 0) o di arco rovesciato (quando a < 0). Il suo punto speciale — il vertice — è dove la curva diventa momentaneamente piatta."
            ),
            analogy = LText(
                "Picture dropping a marble into a smooth wooden bowl. Regardless of where you release it, it rolls downhill toward the lowest spot at the center — the vertex.",
                "Immagina di lasciare una biglia in una ciotola liscia. Da qualunque lato la lasci andare, rotola verso il punto più basso al centro: il vertice."
            ),
            formula = "y = a(x - h)^2 + k \\qquad x_{\\text{vertex}} = -\\frac{b}{2a}",
            symbols = listOf(
                SymbolMeaning("a", LText("Controls opening direction (+ up, - down) and width.", "Controlla apertura (+ verso l'alto, - verso il basso) e larghezza.")),
                SymbolMeaning("(h, k)", LText("Coordinates of the vertex (bottom or top).", "Coordinate del vertice (minimo o massimo)."))
            ),
            workedExampleTitle = LText("Find the lowest point of y = x² - 4x + 5", "Trova il punto più basso di y = x² - 4x + 5"),
            workedSteps = listOf(
                WorkedStep("a = 1, b = -4, c = 5", LText("Since a = 1 > 0, the bowl opens upward.", "Poiché a = 1 > 0, la parabola si apre verso l'alto.")),
                WorkedStep("x = -(-4) / (2 · 1) = 2", LText("The vertex sits horizontally at x = 2.", "Il vertice si trova a x = 2.")),
                WorkedStep("y = 2² - 4(2) + 5 = 1", LText("Minimum value is 1 at point (2, 1).", "Il valore minimo è 1 nel punto (2, 1)."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\nx = np.linspace(-2, 6, 9)\ny = x**2 - 4*x + 5\nprint(x[np.argmin(y)], np.min(y))  # 2.0 1.0",
                explanation = LText(
                    "np.argmin finds the index where y reaches its smallest value — super handy in optimization.",
                    "np.argmin trova l'indice dove y raggiunge il valore più piccolo — utilissimo in ottimizzazione."
                )
            ),
            mlConnection = LText(
                "Squaring an error (prediction - target)² creates a smooth U-shaped bowl (Mean Squared Error). That guarantees a clear downhill direction toward the best weights.",
                "Elevare al quadrato un errore (previsione - target)² crea una ciotola liscia a U (MSE). Questo garantisce una chiara discesa verso i pesi migliori."
            ),
            commonMistake = LText(
                "A line touching a parabola at just one point is called a tangent line — its slope matches the parabola's steepness at that exact spot!",
                "Una retta che tocca una parabola in un solo punto è chiamata tangente: la sua pendenza coincide con quella della curva proprio lì!"
            ),
            keyTakeaways = listOf(
                LText("Positive a gives a bowl with one global minimum.", "Un coefficiente a positivo crea una ciotola con un unico minimo globale."),
                LText("Tangents preview the exact idea of derivatives.", "Le tangenti anticipano l'idea esatta di derivata.")
            ),
            linkedLab = LabRoute.FUNCTIONS,
            glossaryIds = listOf("loss_function", "gradient_descent"),
            check = KnowledgeCheck(
                question = LText("Does y = -3x² + 6x - 1 have a minimum or a maximum?", "La parabola y = -3x² + 6x - 1 ha un minimo o un massimo?"),
                options = listOf(LText("A maximum (opens downward)", "Un massimo (si apre in basso)"), LText("A minimum (opens upward)", "Un minimo (si apre in alto)"), LText("Neither", "Nessuno dei due")),
                correctIndex = 0,
                hint = LText("Check the sign of a, the number in front of x².", "Guarda il segno di a, il numero davanti a x²."),
                explanation = LText("Because a = -3 is negative, the parabola arches downward and has a peak (maximum).", "Poiché a = -3 è negativo, la parabola si apre verso il basso e ha un massimo.")
            )
        ),
        Lesson(
            id = "f4_logs_exp",
            moduleId = "mod_foundations",
            chapter = LText("Chapter 3 · Curves & Growth", "Capitolo 3 · Curve e Crescita"),
            title = LText("Exponents, Radicals & Logarithms", "Esponenti, Radicali e Logaritmi"),
            summary = LText(
                "What question does a logarithm answer? Learn why eˣ and ln(x) power probabilities.",
                "A quale domanda risponde un logaritmo? Scopri perché eˣ e ln(x) guidano le probabilità."
            ),
            difficulty = Difficulty.BEGINNER,
            durationMinutes = 7,
            prerequisites = listOf("f1_functions"),
            objectives = listOf(
                LText("Understand ln(x) as the inverse question to eˣ.", "Capire ln(x) come la domanda inversa di eˣ."),
                LText("Read square roots and exponents naturally in distance formulas.", "Leggere radici ed esponenti nelle formule di distanza.")
            ),
            intuition = LText(
                "An exponent asks: 'What do I get if I multiply 2 by itself 3 times?' (Answer: 8.) A logarithm asks the reverse question: 'How many times must I multiply 2 by itself to reach 8?' (Answer: 3.) In ML, we usually use the special base e ≈ 2.718, written ln(x).",
                "Un esponente chiede: 'Cosa ottengo moltiplicando 2 per se stesso 3 volte?' (Risposta: 8.) Un logaritmo fa la domanda opposta: 'Quante volte devo moltiplicare 2 per arrivare a 8?' (Risposta: 3.) Nel ML usiamo spesso la base e ≈ 2,718, scritta ln(x)."
            ),
            analogy = LText(
                "Exponents turn tiny steps into huge numbers (like compound interest). Logarithms gently shrink huge ranges back down so computers can compare tiny probabilities like 0.0001 and 0.00001 without losing precision.",
                "Gli esponenti trasformano piccoli passi in numeri enormi. I logaritmi comprimono grandi scale così i computer possono confrontare probabilità minuscole senza perdere precisione."
            ),
            formula = "b^y = x \\iff \\log_b(x) = y \\qquad \\ln(1)=0,\\; \\ln(e)=1",
            symbols = listOf(
                SymbolMeaning("e ≈ 2.718", LText("Euler's natural growth constant.", "Costante naturale di crescita di Eulero.")),
                SymbolMeaning("ln(x)", LText("Natural logarithm (base e). Only defined for x > 0.", "Logaritmo naturale (base e). Definito solo per x > 0.")),
                SymbolMeaning("√x", LText("Square root: undoes squaring (for x ≥ 0).", "Radice quadrata: annulla il quadrato (per x ≥ 0)."))
            ),
            workedExampleTitle = LText("Convert between exponential & log forms", "Converti tra forma esponenziale e logaritmica"),
            workedSteps = listOf(
                WorkedStep("2⁴ = 16  ⟺  log₂(16) = 4", LText("You multiply 2 four times to hit 16.", "Moltiplichi 2 quattro volte per arrivare a 16.")),
                WorkedStep("ln(0.01) ≈ -4.61", LText("Logs of numbers between 0 and 1 are always negative.", "I logaritmi tra 0 e 1 sono sempre negativi.")),
                WorkedStep("√(3² + 4²) = √25 = 5", LText("The classic 3-4-5 right triangle gives vector length.", "Il classico triangolo 3-4-5 dà la lunghezza di un vettore."))
            ),
            numpy = NumPySnippet(
                code = "import numpy as np\np = np.array([0.99, 0.5, 0.01])\nprint(-np.log(p))  # [0.01, 0.69, 4.61]",
                explanation = LText(
                    "Notice how -ln(p) is tiny when probability p is near 1, and huge when p is near 0 — that's cross-entropy loss!",
                    "Nota come -ln(p) è quasi zero quando p è vicino a 1, ed enorme vicino a 0: è la loss cross-entropy!"
                )
            ),
            mlConnection = LText(
                "Cross-entropy loss uses -ln(p) to punish confident wrong predictions heavily. Softmax uses eˣ to turn raw scores into smooth positive probabilities.",
                "La cross-entropy usa -ln(p) per punire duramente gli errori sicuri. La Softmax usa eˣ per trasformare punteggi in probabilità positive."
            ),
            commonMistake = LText(
                "Never take ln(0) or ln(negative): it is undefined. In code, ML libraries clip probabilities slightly above 0 (like 1e-12).",
                "Non calcolare mai ln(0) o ln di un numero negativo: non esiste. Nel codice si limita sempre p leggermente sopra 0 (es. 1e-12)."
            ),
            keyTakeaways = listOf(
                LText("Logarithms undo exponents.", "I logaritmi invertono gli esponenti."),
                LText("-ln(p) rises sharply when a model is confident and wrong.", "-ln(p) cresce rapidamente quando il modello sbaglia con sicurezza.")
            ),
            linkedLab = LabRoute.FUNCTIONS,
            glossaryIds = listOf("sigmoid", "loss_function"),
            check = KnowledgeCheck(
                question = LText("Why is -ln(0.01) much larger than -ln(0.9)?", "Perché -ln(0.01) è molto più grande di -ln(0.9)?"),
                options = listOf(
                    LText("Because log penalizes low probability predictions strongly", "Perché il logaritmo penalizza molto le probabilità basse"),
                    LText("Because 0.01 is negative", "Perché 0.01 è negativo"),
                    LText("It is actually smaller", "In realtà è più piccolo")
                ),
                correctIndex = 0,
                hint = LText("Remember ln(1) = 0 and ln gets more negative as x gets closer to 0.", "Ricorda ln(1) = 0 e che ln diventa più negativo avvicinandosi a 0."),
                explanation = LText("ln(0.01) ≈ -4.61, so -ln(0.01) ≈ +4.61, while -ln(0.9) ≈ +0.105.", "ln(0.01) ≈ -4,61 quindi -ln(0.01) ≈ +4,61, mentre -ln(0.9) ≈ +0,105.")
            )
        )
    )
)
