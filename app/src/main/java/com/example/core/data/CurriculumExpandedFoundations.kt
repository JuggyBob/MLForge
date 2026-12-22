package com.example.core.data

import com.example.core.localization.LText

val extraFoundationsLessons: List<Lesson> = listOf(
    Lesson(
        id = "f5_variables_expr",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 4 · Pre-Algebra & Symbols", "Capitolo 4 · Pre-Algebra e Simboli"),
        title = LText("Variables, Terms & Expressions", "Variabili, Termini ed Espressioni"),
        summary = LText(
            "Demystify letters in math: what variables, coefficients, and algebraic terms represent.",
            "Svela il significato delle lettere in matematica: variabili, coefficienti e termini."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = emptyList(),
        objectives = listOf(
            LText("Read expressions with coefficients, variables, and constants.", "Leggere espressioni con coefficienti, variabili e costanti."),
            LText("Combine like terms cleanly to simplify formulas.", "Raccogliere i termini simili per semplificare le formule.")
        ),
        intuition = LText(
            "A variable like x is simply a named box holding a number that might change. Writing 3x + 5 means 'triple whatever is inside box x, then add 5.' Combining like terms (2x + 3x = 5x) just counts how many copies of box x you have.",
            "Una variabile come x è semplicemente una scatola con un nome che contiene un numero. Scrivere 3x + 5 significa 'triplica ciò che c'è in x e aggiungi 5'. Unire i termini simili (2x + 3x = 5x) conta quante copie di x hai."
        ),
        analogy = LText(
            "If you have 2 apples + 4 bananas + 3 apples, you combine matching fruit into 5 apples + 4 bananas — never 9 apple-bananas! Variables follow the exact same rule.",
            "Se hai 2 mele + 4 banane + 3 mele, ottieni 5 mele + 4 banane, mai 9 mele-banane! Le variabili seguono la stessa regola."
        ),
        formula = "ax + bx + c = (a + b)x + c",
        symbols = listOf(
            SymbolMeaning("x", LText("Variable (unknown or changeable input).", "Variabile (input incognito o modificabile).")),
            SymbolMeaning("a, b", LText("Coefficients multiplying x.", "Coefficienti che moltiplicano x.")),
            SymbolMeaning("c", LText("Constant term (does not depend on x).", "Termine costante (non dipende da x)."))
        ),
        workedExampleTitle = LText("Simplify 4x + 7 - 2x + 3", "Semplifica 4x + 7 - 2x + 3"),
        workedSteps = listOf(
            WorkedStep("(4x - 2x) + (7 + 3)", LText("Group x-terms together and plain numbers together.", "Raggruppa i termini con x e i numeri tra loro.")),
            WorkedStep("= 2x + 10", LText("Combine matching terms cleanly.", "Somma i termini simili."))
        ),
        mlConnection = LText(
            "In Python and ML models, features (age, area, income) are variables, while learned weights are coefficients multiplying them.",
            "In Python e nel ML le feature sono variabili, mentre i pesi appresi sono i coefficienti che le moltiplicano."
        ),
        commonMistake = LText(
            "Combining 2x + 3 into 5x. Numbers without x cannot merge with x-terms!",
            "Unire 2x + 3 in 5x: i termini costanti non si sommano ai termini con x!"
        ),
        keyTakeaways = listOf(
            LText("Variables hold numbers; coefficients scale them.", "Le variabili contengono numeri; i coefficienti li scalano."),
            LText("Only terms with identical variable powers can be added.", "Si sommano solo i termini con le stesse potenze della variabile.")
        ),
        linkedLab = LabRoute.FUNCTIONS,
        check = KnowledgeCheck(
            question = LText("Simplify: 5x + 2y - 3x + y", "Semplifica: 5x + 2y - 3x + y"),
            options = listOf(LText("2x + 3y", "2x + 3y"), LText("5xy", "5xy"), LText("8x + 3y", "8x + 3y")),
            correctIndex = 0,
            hint = LText("Group x terms (5x - 3x) and y terms (2y + 1y).", "Raggruppa x (5x - 3x) e y (2y + 1y)."),
            explanation = LText("5x - 3x = 2x and 2y + y = 3y.", "5x - 3x = 2x e 2y + y = 3y.")
        )
    ),
    Lesson(
        id = "f6_order_operations",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 4 · Pre-Algebra & Symbols", "Capitolo 4 · Pre-Algebra e Simboli"),
        title = LText("Order of Operations & Distributivity", "Ordine delle Operazioni e Distributività"),
        summary = LText(
            "Avoid classic calculation bugs by mastering precedence and expanding parentheses reliably.",
            "Evita errori classici padroneggiando le precedenze e lo sviluppo delle parentesi."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = listOf("f5_variables_expr"),
        objectives = listOf(
            LText("Evaluate multi-step formulas in strict PEMDAS order.", "Calcolare formule nell'ordine esatto delle operazioni."),
            LText("Apply the distributive law a(b + c) = ab + ac cleanly.", "Applicare la proprietà distributiva a(b + c) = ab + ac.")
        ),
        intuition = LText(
            "Math uses a universal priority order so every scientist and compiler evaluates 2 + 3 × 4 the same way: Parentheses first, then Exponents, then Multiply/Divide (left to right), then Add/Subtract.",
            "La matematica usa una priorità universale: prima Parentesi, poi Esponenti, poi Moltiplicazione/Divisione, poi Addizione/Sottrazione."
        ),
        analogy = LText(
            "The distributive law a(b + c) is like giving everyone inside a room the same gift: a multiplies BOTH b and c inside the brackets.",
            "La proprietà distributiva a(b + c) dà lo stesso fattore a ciascun membro dentro le parentesi."
        ),
        formula = "a(b + c) = ab + ac \\qquad -(x - y) = -x + y",
        symbols = listOf(
            SymbolMeaning("a(b+c)", LText("Factor a distributes across every term inside.", "Il fattore a si distribuisce su ogni termine interno."))
        ),
        workedExampleTitle = LText("Expand and evaluate 3(2 + 4²) - 5", "Espandi e calcola 3(2 + 4²) - 5"),
        workedSteps = listOf(
            WorkedStep("4² = 16 → 2 + 16 = 18", LText("Inside parentheses, evaluate exponent before addition.", "Nelle parentesi calcola prima la potenza.")),
            WorkedStep("3 × 18 - 5 = 54 - 5 = 49", LText("Multiply before subtracting.", "Moltiplica prima di sottrarre."))
        ),
        mlConnection = LText(
            "Writing -(y - ŷ) incorrectly as -y - ŷ flips the sign of loss gradients! Sign discipline matters in every derivation.",
            "Sbagliare i segni in -(y - ŷ) inverte il gradiente della loss! La cura dei segni è fondamentale."
        ),
        commonMistake = LText(
            "Distributing only to the first term inside parentheses, or forgetting the minus sign on -(a - b) = -a + b.",
            "Distribuire solo sul primo termine, o dimenticare il cambio segno su -(a - b) = -a + b."
        ),
        keyTakeaways = listOf(
            LText("Brackets → Powers → Multiply/Divide → Add/Subtract.", "Parentesi → Potenze → ×/÷ → +/-."),
            LText("A negative sign outside brackets flips every sign inside.", "Il segno meno davanti alle parentesi cambia tutti i segni interni.")
        ),
        check = KnowledgeCheck(
            question = LText("Expand -2(x - 3):", "Sviluppa -2(x - 3):"),
            options = listOf(LText("-2x + 6", "-2x + 6"), LText("-2x - 6", "-2x - 6"), LText("-2x - 3", "-2x - 3")),
            correctIndex = 0,
            hint = LText("Multiply -2 by both x and -3.", "Moltiplica -2 sia per x sia per -3."),
            explanation = LText("(-2)(x) + (-2)(-3) = -2x + 6.", "(-2)(x) + (-2)(-3) = -2x + 6.")
        )
    ),
    Lesson(
        id = "f7_linear_equations",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 4 · Pre-Algebra & Symbols", "Capitolo 4 · Pre-Algebra e Simboli"),
        title = LText("Solving Linear Equations", "Risolvere Equazioni Lineari"),
        summary = LText(
            "Isolate the unknown x cleanly using the golden balance rule.",
            "Isola l'incognita x usando la regola della bilancia."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f6_order_operations"),
        objectives = listOf(
            LText("Solve one-step and multi-step linear equations for x.", "Risolvere equazioni lineari a uno o più passi."),
            LText("Always verify solutions by plugging x back in.", "Verificare la soluzione sostituendo x nell'equazione.")
        ),
        intuition = LText(
            "An equals sign (=) is a balanced scale. Anything you do to the left side — adding 5, subtracting 2x, dividing by 3 — keeps the equation true as long as you do the exact same thing to the right side.",
            "L'uguale (=) è una bilancia in equilibrio. Qualsiasi operazione fai a sinistra devi farla identica a destra."
        ),
        analogy = LText(
            "To discover the weight of a sealed mystery box on a balanced scale with extra 1kg weights, remove matching weights from both pans until only one box remains.",
            "Per scoprire il peso di una scatola misteriosa su una bilancia, togli pesi identici da entrambi i piatti finché resta solo la scatola."
        ),
        formula = "ax + b = c \\implies x = \\frac{c - b}{a} \\quad (a \\neq 0)",
        symbols = listOf(
            SymbolMeaning("x", LText("Unknown value we want to isolate.", "Incognita da isolare."))
        ),
        workedExampleTitle = LText("Solve 4x - 6 = 2x + 10", "Risolvi 4x - 6 = 2x + 10"),
        workedSteps = listOf(
            WorkedStep("4x - 2x - 6 = 10  →  2x - 6 = 10", LText("Subtract 2x from both sides.", "Sottrai 2x da entrambi i lati.")),
            WorkedStep("2x = 16  →  x = 8", LText("Add 6 to both sides, then divide by 2.", "Somma 6, poi dividi per 2.")),
            WorkedStep("Check: 4(8)-6 = 26 and 2(8)+10 = 26 ✓", LText("Both sides match!", "Entrambi i lati coincidono!"))
        ),
        mlConnection = LText(
            "Finding where a linear decision boundary crosses zero (w·x + b = 0) or where a derivative equals zero solves linear equations directly.",
            "Trovare dove un confine lineare vale zero (w·x + b = 0) o dove una derivata si annulla richiede equazioni lineari."
        ),
        commonMistake = LText(
            "Forgetting to divide EVERY term when dividing a side, or losing the minus sign when moving a term across =.",
            "Dimenticare di dividere tutti i termini o sbagliare il cambio di segno spostando un termine."
        ),
        keyTakeaways = listOf(
            LText("Preserve balance: perform identical operations on both sides.", "Fai sempre la stessa operazione su entrambi i lati."),
            LText("Plug the answer back into the original equation to be 100% sure.", "Verifica sempre sostituendo nell'equazione iniziale.")
        ),
        linkedLab = LabRoute.FUNCTIONS,
        check = KnowledgeCheck(
            question = LText("Solve for x: 5x - 3 = 17", "Trova x: 5x - 3 = 17"),
            options = listOf(LText("4", "4"), LText("3", "3"), LText("20", "20")),
            correctIndex = 0,
            hint = LText("Add 3 to both sides first, then divide by 5.", "Somma 3 da entrambi i lati, poi dividi per 5."),
            explanation = LText("5x = 20, so x = 20 / 5 = 4.", "5x = 20, quindi x = 20 / 5 = 4.")
        )
    ),
    Lesson(
        id = "f8_inequalities",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 4 · Pre-Algebra & Symbols", "Capitolo 4 · Pre-Algebra e Simboli"),
        title = LText("Inequalities, Thresholds & Intervals", "Disequazioni, Soglie e Intervalli"),
        summary = LText(
            "Compare ranges with <, >, ≤, ≥ and remember why multiplying by a negative flips the sign.",
            "Confronta intervalli con <, >, ≤, ≥ e ricorda perché moltiplicare per un negativo inverte il verso."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = listOf("f7_linear_equations"),
        objectives = listOf(
            LText("Solve linear inequalities and read interval notation [a, b].", "Risolvere disequazioni lineari e leggere gli intervalli [a, b]."),
            LText("Remember the negative multiplication flip rule.", "Ricordare l'inversione del verso con numeri negativi.")
        ),
        intuition = LText(
            "On a number line, 2 < 5 because 2 sits to the left of 5. Multiplying both sides by -1 flips the number line like a mirror: -2 > -5! Every other add/subtract/positive-multiply step behaves like an ordinary equation.",
            "Sulla retta numerica 2 < 5. Moltiplicare per -1 ribalta la retta come uno specchio: -2 > -5! Tutte le altre regole restano identiche."
        ),
        analogy = LText(
            "A classifier triggers an alert when probability p ≥ 0.70 — everything in [0.70, 1.0] predicts Positive.",
            "Un classificatore scatta quando p ≥ 0,70: tutto l'intervallo [0,70, 1,0] attiva la previsione Positiva."
        ),
        formula = "-ax < b \\iff x > -\\frac{b}{a} \\quad (a > 0)",
        symbols = listOf(
            SymbolMeaning("[a, b]", LText("Closed interval including endpoints a and b.", "Intervallo chiuso che include a e b.")),
            SymbolMeaning("(a, b)", LText("Open interval strictly between a and b.", "Intervallo aperto tra a e b."))
        ),
        workedExampleTitle = LText("Solve -3x + 6 > 0", "Risolvi -3x + 6 > 0"),
        workedSteps = listOf(
            WorkedStep("-3x > -6", LText("Subtract 6 from both sides.", "Sottrai 6 da entrambi i lati.")),
            WorkedStep("x < 2", LText("Dividing by negative -3 FLIPS > to <!", "Dividere per -3 INVERTE > in <!")),
            WorkedStep("Interval: (-∞, 2)", LText("All values strictly less than 2.", "Tutti i valori minori di 2."))
        ),
        mlConnection = LText(
            "Activation functions like ReLU (max(0, z)), SVM margin constraints (yᵢ(w·xᵢ+b) ≥ 1), and probability bounds 0 ≤ p ≤ 1 are all inequalities.",
            "ReLU, i margini SVM e i limiti 0 ≤ p ≤ 1 delle probabilità sono tutti espressi con disequazioni."
        ),
        commonMistake = LText(
            "Forgetting to flip < / > when multiplying or dividing both sides by a negative number.",
            "Dimenticare di invertire il verso quando si divide o moltiplica per un numero negativo."
        ),
        keyTakeaways = listOf(
            LText("Multiply/divide by negative → flip the inequality arrow.", "Moltiplicare/dividere per un negativo → inverti il verso."),
            LText("Brackets [ ] include endpoints; parentheses ( ) exclude them.", "Quadre [ ] includono gli estremi; tonde ( ) li escludono.")
        ),
        check = KnowledgeCheck(
            question = LText("If -2x ≤ 8, what is the range of x?", "Se -2x ≤ 8, qual è l'intervallo di x?"),
            options = listOf(LText("x ≥ -4", "x ≥ -4"), LText("x ≤ -4", "x ≤ -4"), LText("x ≥ 4", "x ≥ 4")),
            correctIndex = 0,
            hint = LText("Divide both sides by -2 and flip ≤ to ≥.", "Dividi per -2 e inverti ≤ in ≥."),
            explanation = LText("Dividing by -2 gives x ≥ -4. Check x = 0: -2(0) = 0 ≤ 8 ✓.", "Dividendo per -2 si ottiene x ≥ -4.")
        )
    ),
    Lesson(
        id = "f9_ratios_percent",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 5 · Ratios & Scaling", "Capitolo 5 · Rapporti e Proporzioni"),
        title = LText("Fractions, Ratios & Percentages", "Frazioni, Rapporti e Percentuali"),
        summary = LText(
            "Read proportions, probabilities, accuracy improvements, and relative errors effortlessly.",
            "Leggi proporzioni, probabilità, miglioramenti di accuratezza ed errori relativi con naturalezza."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = listOf("f5_variables_expr"),
        objectives = listOf(
            LText("Convert seamlessly between fractions, decimals, and percentages.", "Convertire tra frazioni, decimali e percentuali."),
            LText("Distinguish percentage points from relative percent change.", "Distinguere punti percentuali da variazione percentuale relativa.")
        ),
        intuition = LText(
            "A ratio a/b compares part to whole (like 18 correct out of 20 questions = 18/20 = 0.90 = 90%). Dividing numerator and denominator by the same factor keeps the ratio unchanged — which is the core of scaling and normalization.",
            "Un rapporto a/b confronta parte e intero (18 su 20 = 0,90 = 90%). Dividere numeratore e denominatore per lo stesso fattore lascia intatto il rapporto."
        ),
        analogy = LText(
            "Whether a pizza has 4 slices (eat 3) or 8 slices (eat 6), you ate the exact same fraction: 3/4 = 6/8 = 75%.",
            "Che la pizza abbia 4 fette (ne mangi 3) o 8 fette (ne mangi 6), mangi sempre il 75%."
        ),
        formula = "\\text{Percentage} = \\frac{\\text{Part}}{\\text{Whole}} \\times 100\\%",
        symbols = listOf(
            SymbolMeaning("a / b", LText("Fraction / proportion between 0 and 1 for part-of-whole.", "Frazione / proporzione parte su intero."))
        ),
        workedExampleTitle = LText("Compute accuracy & relative improvement", "Calcola accuratezza e miglioramento relativo"),
        workedSteps = listOf(
            WorkedStep("45 / 50 = 0.90 = 90%", LText("Multiply top & bottom by 2 to get denominator 100.", "Moltiplica per 2 per avere base 100.")),
            WorkedStep("Error drops from 20% to 10%", LText("That is 10 percentage points lower — or a 50% relative reduction in errors!", "Sono 10 punti percentuali in meno, ma il 50% di errori in meno!"))
        ),
        mlConnection = LText(
            "Confusion matrices, class imbalance (1% fraud vs 99% normal), Precision, Recall, and learning rate percentages rely directly on ratios.",
            "Matrici di confusione, dataset sbilanciati, Precision e Recall si basano interamente sui rapporti."
        ),
        commonMistake = LText(
            "Confusing 'going from 80% to 84%' as +4% relative gain when it is +4 percentage points (a 5% relative gain, or 20% less error!).",
            "Confondere +4 punti percentuali (da 80% a 84%) con un miglioramento relativo del 4%."
        ),
        keyTakeaways = listOf(
            LText("Multiply fraction × 100 to get %, divide % by 100 for decimal.", "Moltiplica per 100 per avere %, dividi per 100 per il decimale."),
            LText("In ML papers, check whether improvements are absolute or relative.", "Negli articoli ML controlla se il guadagno è assoluto o relativo.")
        ),
        check = KnowledgeCheck(
            question = LText("A model gets 36 right out of 40 predictions. What is its accuracy?", "Un modello indovina 36 previsioni su 40. Qual è l'accuratezza?"),
            options = listOf(LText("90% (0.90)", "90% (0,90)"), LText("85% (0.85)", "85% (0,85)"), LText("94% (0.94)", "94% (0,94)")),
            correctIndex = 0,
            hint = LText("Compute 36 / 40 = 9 / 10.", "Calcola 36 / 40 = 9 / 10."),
            explanation = LText("36 / 40 = 0.90 = 90%.", "36 / 40 = 0,90 = 90%.")
        )
    ),
    Lesson(
        id = "f10_powers_roots",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 5 · Ratios & Scaling", "Capitolo 5 · Rapporti e Scala"),
        title = LText("Exponent Laws, Roots & Scientific Notation", "Leggi delle Potenze, Radici e Notazione Scientifica"),
        summary = LText(
            "Understand x⁰=1, negative exponents (1/xⁿ), fractional roots, and scientific notation like 1e-4.",
            "Comprendi x⁰=1, esponenti negativi, radici frazionarie e notazione scientifica come 1e-4."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f4_logs_exp"),
        objectives = listOf(
            LText("Apply product, quotient, and power rules cleanly.", "Applicare le regole di prodotto e quoziente tra potenze."),
            LText("Read ML numbers like 3e-4 and x^{1/2} instantly.", "Leggere subito valori ML come 3e-4 e x^{1/2}.")
        ),
        intuition = LText(
            "Multiplying matching bases adds exponents: x² · x³ = x⁵. Going backward explains why x⁰ = 1 and why negative exponents mean division: x⁻² = 1/x². Fractional exponents express roots cleanly: x^{1/2} = √x.",
            "Moltiplicando la stessa base si sommano gli esponenti: x² · x³ = x⁵. Quindi x⁰ = 1, gli esponenti negativi dividono (x⁻² = 1/x²) e x^{1/2} = √x."
        ),
        analogy = LText(
            "In code, 3e-4 literally means 3 × 10⁻⁴ = 0.0003 — standard notation for learning rates like Adam's 3e-4.",
            "Nel codice 3e-4 significa 3 × 10⁻⁴ = 0,0003 — il learning rate tipico di Adam."
        ),
        formula = "x^a x^b = x^{a+b},\\quad x^{-a}=\\frac{1}{x^a},\\quad x^{1/2}=\\sqrt{x}",
        symbols = listOf(
            SymbolMeaning("x^{-a}", LText("Reciprocal 1 / xᵃ.", "Reciproco 1 / xᵃ.")),
            SymbolMeaning("1e-5", LText("1 × 10⁻⁵ = 0.00001.", "1 × 10⁻⁵ = 0,00001."))
        ),
        workedExampleTitle = LText("Evaluate 16^{1/2} and 2^{-3} and 1e-3 × 5000", "Calcola 16^{1/2}, 2^{-3} e 1e-3 × 5000"),
        workedSteps = listOf(
            WorkedStep("16^{1/2} = √16 = 4", LText("Power 1/2 is the square root.", "Esponente 1/2 equivale alla radice quadrata.")),
            WorkedStep("2^{-3} = 1 / 2³ = 1/8 = 0.125", LText("Negative exponent moves base to denominator.", "Esponente negativo porta al denominatore.")),
            WorkedStep("0.001 × 5000 = 5", LText("1e-3 divides by 1000.", "1e-3 divide per 1000."))
        ),
        mlConnection = LText(
            "Every √dₖ scaling factor in Transformers (d_k^{-1/2}), RMSE square root, weight decay 1e-4, and numerical epsilons 1e-8 use these rules daily.",
            "Il fattore 1/√dₖ nei Transformer, la RMSE e la costante 1e-8 usano queste regole ogni giorno."
        ),
        commonMistake = LText(
            "Thinking x⁰ = 0 or thinking (a + b)² = a² + b². The cross term 2ab is missing!",
            "Credere che x⁰ = 0 oppure (a + b)² = a² + b² dimenticando + 2ab!"
        ),
        keyTakeaways = listOf(
            LText("Add exponents when multiplying same bases; subtract when dividing.", "Somma gli esponenti nel prodotto, sottrai nella divisione."),
            LText("1e-4 means 0.0001, NOT 1 - 4.", "1e-4 significa 0,0001, NON 1 - 4.")
        ),
        check = KnowledgeCheck(
            question = LText("What decimal value is written in Python/ML as 2e-3?", "Quale valore decimale è scritto in Python/ML come 2e-3?"),
            options = listOf(LText("0.002", "0,002"), LText("-6", "-6"), LText("0.02", "0,02")),
            correctIndex = 0,
            hint = LText("2e-3 means 2 × 10⁻³.", "2e-3 significa 2 × 10⁻³."),
            explanation = LText("Move decimal point 3 places left from 2: 0.002.", "Sposta la virgola di 3 posti a sinistra: 0,002.")
        )
    ),
    Lesson(
        id = "f11_coordinate_distance",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 2 · Coordinate Plane", "Capitolo 2 · Piano Cartesiano"),
        title = LText("Cartesian Coordinates, Midpoints & Distance", "Piano Cartesiano, Punto Medio e Distanza"),
        summary = LText(
            "Plot points (x, y) across all four quadrants and compute straight-line distance via Pythagoras.",
            "Posiziona punti (x, y) nei quattro quadranti e calcola la distanza con Pitagora."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = listOf("f2_lines"),
        objectives = listOf(
            LText("Find the midpoint between two 2D points.", "Calcolare il punto medio tra due punti 2D."),
            LText("Derive Euclidean distance from a right triangle.", "Ricavare la distanza euclidea dal teorema di Pitagora.")
        ),
        intuition = LText(
            "Every pair of numbers (x, y) marks an address on a 2D map: x steps across, y steps up/down. To find how far apart two points lie, form a right triangle from Δx and Δy and measure its hypotenuse!",
            "Ogni coppia (x, y) è un indirizzo su una mappa 2D. Per trovare la distanza tra due punti disegna un triangolo rettangolo con cateti Δx e Δy e calcola l'ipotenusa!"
        ),
        analogy = LText(
            "If a drone flies 6 km East and 8 km North, its straight-line shortcut back home is √(6² + 8²) = 10 km.",
            "Se un drone va 6 km a Est e 8 km a Nord, il ritorno in linea d'aria è √(6² + 8²) = 10 km."
        ),
        formula = "d = \\sqrt{(x_2 - x_1)^2 + (y_2 - y_1)^2} \\qquad M = \\left(\\frac{x_1+x_2}{2},\\, \\frac{y_1+y_2}{2}\\right)",
        symbols = listOf(
            SymbolMeaning("Δx, Δy", LText("Horizontal and vertical separation.", "Differenza orizzontale e verticale.")),
            SymbolMeaning("M", LText("Average coordinate midpoint.", "Media delle coordinate (punto medio)."))
        ),
        workedExampleTitle = LText("Distance & midpoint from (1, 2) to (4, 6)", "Distanza e punto medio tra (1, 2) e (4, 6)"),
        workedSteps = listOf(
            WorkedStep("Δx = 4 - 1 = 3,  Δy = 6 - 2 = 4", LText("Legs of the right triangle are 3 and 4.", "I cateti del triangolo sono 3 e 4.")),
            WorkedStep("d = √(3² + 4²) = √25 = 5", LText("Straight distance is 5.", "La distanza in linea retta è 5.")),
            WorkedStep("M = ((1+4)/2, (2+6)/2) = (2.5, 4)", LText("Exact halfway point.", "Punto esattamente a metà."))
        ),
        mlConnection = LText(
            "K-Means averages data points (exact generalized midpoint!) to move cluster centroids, and KNN uses multi-dimensional Euclidean distance to find neighbors.",
            "K-Means fa la media dei punti (punto medio generalizzato!) per spostare i centroidi, e KNN usa la distanza euclidea."
        ),
        commonMistake = LText(
            "Computing d = Δx + Δy instead of √(Δx² + Δy²), which gives Manhattan distance rather than straight-line distance.",
            "Sommare Δx + Δy invece di √(Δx² + Δy²): quella è distanza Manhattan!"
        ),
        keyTakeaways = listOf(
            LText("Distance comes directly from the Pythagorean theorem.", "La distanza deriva direttamente da Pitagora."),
            LText("Midpoint is just the average of coordinates.", "Il punto medio è semplicemente la media delle coordinate.")
        ),
        linkedLab = LabRoute.VECTORS,
        check = KnowledgeCheck(
            question = LText("What is the Euclidean distance between (0, 0) and (6, 8)?", "Qual è la distanza euclidea tra (0, 0) e (6, 8)?"),
            options = listOf(LText("10", "10"), LText("14", "14"), LText("48", "48")),
            correctIndex = 0,
            hint = LText("Compute √(6² + 8²).", "Calcola √(6² + 8²)."),
            explanation = LText("√(36 + 64) = √100 = 10.", "√(36 + 64) = √100 = 10.")
        )
    ),
    Lesson(
        id = "f12_polynomials",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 6 · Polynomials & Quadratics", "Capitolo 6 · Polinomi ed Equazioni Quadratiche"),
        title = LText("Polynomials, Expanding & Factoring", "Polinomi, Espansione e Scomposizione"),
        summary = LText(
            "Expand (x + a)(x + b), recognize (a + b)², and factor simple quadratics cleanly.",
            "Sviluppa (x + a)(x + b), riconosci (a + b)² e scomponi facilmente polinomi di secondo grado."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f6_order_operations"),
        objectives = listOf(
            LText("Expand two binomials accurately without dropping middle terms.", "Espandere due binomi senza perdere il termine misto."),
            LText("Factor expressions like x² + 5x + 6 = (x + 2)(x + 3).", "Scomporre espressioni come x² + 5x + 6 = (x + 2)(x + 3).")
        ),
        intuition = LText(
            "When you multiply (x + a)(x + b), draw a 2×2 area rectangle of side (x + a) by (x + b). You get four pieces: x², ax, bx, and ab. Factoring runs that rectangle backward!",
            "Moltiplicare (x + a)(x + b) equivale all'area di un rettangolo diviso in 4 parti: x², ax, bx e ab. Scomporre fa il percorso inverso!"
        ),
        analogy = LText(
            "In machine learning, polynomial features create interaction terms like area × rooms (exact cross-product terms from expanding two features!).",
            "Nel ML le feature polinomiali creano termini di interazione come area × stanze!"
        ),
        formula = "(a + b)^2 = a^2 + 2ab + b^2 \\qquad (x+a)(x+b) = x^2 + (a+b)x + ab",
        symbols = listOf(
            SymbolMeaning("2ab", LText("The crucial cross-term in squaring a sum.", "Il doppio prodotto fondamentale nello sviluppo di un quadrato."))
        ),
        workedExampleTitle = LText("Expand (w - 3)² and factor x² + 5x + 6", "Sviluppa (w - 3)² e scomponi x² + 5x + 6"),
        workedSteps = listOf(
            WorkedStep("(w - 3)² = w² - 6w + 9", LText("Square w, double product 2·w·(-3) = -6w, square -3.", "Quadrato di w, doppio prodotto -6w, quadrato di -3.")),
            WorkedStep("Find numbers multiplying to 6 and adding to 5: 2 and 3", LText("Check: 2×3 = 6 and 2+3 = 5.", "Verifica: 2×3 = 6 e 2+3 = 5.")),
            WorkedStep("x² + 5x + 6 = (x + 2)(x + 3)", LText("Instantly reveals roots x = -2 and x = -3!", "Rivela subito le radici x = -2 e x = -3!"))
        ),
        mlConnection = LText(
            "Differentiating squared-error loss (ŷ - y)² expands directly into a quadratic function of the weights whose minimum solves linear regression!",
            "Derivare l'errore quadratico (ŷ - y)² produce una forma quadratica nei pesi il cui minimo risolve la regressione!"
        ),
        commonMistake = LText(
            "Writing (w - y)² = w² - y² or w² + y² while dropping the -2wy interaction term!",
            "Scrivere (w - y)² = w² - y² dimenticando -2wy!"
        ),
        keyTakeaways = listOf(
            LText("(a ± b)² always keeps the ±2ab cross-term.", "(a ± b)² contiene sempre il doppio prodotto ±2ab."),
            LText("Roots occur where factored brackets equal zero.", "Le radici sono i valori che annullano i fattori.")
        ),
        linkedLab = LabRoute.FUNCTIONS
    ),
    Lesson(
        id = "f13_quad_formula",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 6 · Polynomials & Quadratics", "Capitolo 6 · Polinomi ed Equazioni Quadratiche"),
        title = LText("Quadratic Equations & Roots", "Equazioni di Secondo Grado e Radici"),
        summary = LText(
            "Find where a parabola crosses the x-axis using factoring and the quadratic formula.",
            "Trova dove una parabola incrocia l'asse x usando la scomposizione e la formula risolutiva."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f3_parabolas", "f12_polynomials"),
        objectives = listOf(
            LText("Read the discriminant Δ = b² - 4ac to count real solutions (2, 1, or 0).", "Leggere il discriminante Δ = b² - 4ac per contare le soluzioni (2, 1 o 0)."),
            LText("Solve ax² + bx + c = 0 reliably.", "Risolvere ax² + bx + c = 0.")
        ),
        intuition = LText(
            "A parabola can cross the horizontal x-axis twice (two roots), touch it right at its tip (one root), or float completely above/below it (zero real roots). The discriminant b² - 4ac tells you which case immediately.",
            "Una parabola può toccare l'asse x in due punti, sfiorarlo nel vertice (1 radice) o non toccarlo mai (0 radici reali). Lo dice Δ = b² - 4ac."
        ),
        analogy = LText(
            "The -b / (2a) part is the exact symmetry center of the bowl, and ±√Δ / (2a) measures how far left and right the walls cross height 0.",
            "-b/(2a) è il centro di simmetria della ciotola, e ±√Δ/(2a) è quanto a sinistra e destra le pareti toccano lo zero."
        ),
        formula = "x = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a} \\qquad \\Delta = b^2 - 4ac",
        symbols = listOf(
            SymbolMeaning("Δ > 0", LText("Two distinct real roots.", "Due radici reali distinte.")),
            SymbolMeaning("Δ = 0", LText("One repeated root at the vertex.", "Una sola radice nel vertice.")),
            SymbolMeaning("Δ < 0", LText("No real roots (parabola misses x-axis).", "Nessuna radice reale."))
        ),
        workedExampleTitle = LText("Solve x² - 5x + 6 = 0", "Risolvi x² - 5x + 6 = 0"),
        workedSteps = listOf(
            WorkedStep("a = 1, b = -5, c = 6 → Δ = 25 - 24 = 1", LText("Positive Δ = 1 means 2 real roots.", "Δ = 1 > 0 indica 2 radici reali.")),
            WorkedStep("x = (5 ± 1) / 2  →  x = 3 or x = 2", LText("Matches factoring (x-2)(x-3) = 0!", "Coincide con (x-2)(x-3) = 0!"))
        ),
        mlConnection = LText(
            "Finding eigenvalues of any 2×2 matrix solves det(A - λI) = 0, which is ALWAYS a quadratic equation in λ!",
            "Calcolare gli autovalori di una matrice 2×2 risolve sempre un'equazione quadratica in λ!"
        ),
        commonMistake = LText(
            "Forgetting to move everything to one side (= 0) before reading a, b, and c.",
            "Dimenticare di portare tutto a zero (= 0) prima di leggere a, b e c."
        ),
        keyTakeaways = listOf(
            LText("Check Δ = b² - 4ac first.", "Controlla prima Δ = b² - 4ac."),
            LText("2×2 characteristic polynomials always produce quadratics.", "Gli autovalori 2×2 producono sempre equazioni quadratiche.")
        ),
        linkedLab = LabRoute.FUNCTIONS
    ),
    Lesson(
        id = "f14_trig_basics",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 7 · Angles & Circles", "Capitolo 7 · Angoli e Cerchi"),
        title = LText("Sine, Cosine & the Unit Circle", "Seno, Coseno e Cerchio Unitario"),
        summary = LText(
            "See cos(θ) and sin(θ) as simple x and y coordinates around a circle — not memorized triangle tricks.",
            "Vedi cos(θ) e sin(θ) come semplici coordinate x e y su un cerchio — essenziali per rotazioni e attention."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 9,
        prerequisites = listOf("f11_coordinate_distance"),
        objectives = listOf(
            LText("Read (cos θ, sin θ) on the unit circle for 0°, 90°, 180°.", "Leggere (cos θ, sin θ) sul cerchio unitario a 0°, 90°, 180°."),
            LText("Understand why cos²θ + sin²θ = 1.", "Capire perché cos²θ + sin²θ = 1.")
        ),
        intuition = LText(
            "Imagine walking around a circle of radius 1 starting from East (1, 0). After rotating by angle θ, your x-coordinate is cos(θ) and your y-coordinate is sin(θ). That's why rotating vectors in 2D uses cosines and sines!",
            "Immagina di camminare su un cerchio di raggio 1 partendo da Est (1, 0). Dopo un angolo θ, la tua x è cos(θ) e la tua y è sin(θ)."
        ),
        analogy = LText(
            "A Ferris wheel cabin moving around the hub: horizontal shadow on the ground is cosine, height above the center is sine!",
            "Una cabina della ruota panoramica: la posizione orizzontale è il coseno, l'altezza dal centro è il seno!"
        ),
        formula = "x = \\cos(\\theta),\\; y = \\sin(\\theta) \\qquad \\cos^2(\\theta) + \\sin^2(\\theta) = 1",
        symbols = listOf(
            SymbolMeaning("cos(θ)", LText("Horizontal projection (1 at 0°, 0 at 90°).", "Proiezione orizzontale (1 a 0°, 0 a 90°).")),
            SymbolMeaning("sin(θ)", LText("Vertical projection (0 at 0°, 1 at 90°).", "Proiezione verticale (0 a 0°, 1 a 90°)."))
        ),
        workedExampleTitle = LText("Key rotation angles on a unit vector [1, 0]", "Angoli chiave sul vettore [1, 0]"),
        workedSteps = listOf(
            WorkedStep("θ = 0°  → (1, 0)", LText("Points right: cos(0°)=1, sin(0°)=0.", "Punta a destra: cos=1, sin=0.")),
            WorkedStep("θ = 90° → (0, 1)", LText("Points straight up: cos(90°)=0, sin(90°)=1.", "Punta in alto: cos=0, sin=1.")),
            WorkedStep("θ = 60° → (0.5, 0.866)", LText("Check: 0.5² + 0.866² = 0.25 + 0.75 = 1 ✓.", "Verifica: 0,25 + 0,75 = 1 ✓."))
        ),
        numpy = NumPySnippet(
            "import numpy as np\ntheta = np.deg2rad(90)\nR = np.array([[np.cos(theta), -np.sin(theta)],\n              [np.sin(theta),  np.cos(theta)]])\nprint(np.round(R @ np.array([1, 0]), 2))  # [0. 1.]",
            LText("A 2×2 rotation matrix is built purely out of cos(θ) and sin(θ)!", "Una matrice di rotazione 2×2 usa solo cos(θ) e sin(θ)!")
        ),
        mlConnection = LText(
            "Cosine similarity between embeddings, 2D matrix rotations, RoPE (Rotary Position Embeddings in modern LLMs), and Transformer sinusoidal positional encoding all use sin and cos.",
            "Cosine similarity, rotazioni 2D, RoPE negli LLM moderni e positional encoding usano tutti seno e coseno."
        ),
        commonMistake = LText(
            "Passing degrees into math/NumPy cos() or sin() which expect RADIANS (π rad = 180°). Always convert with np.deg2rad!",
            "Passare gradi invece di radianti a sin() e cos(): usa sempre np.deg2rad!"
        ),
        keyTakeaways = listOf(
            LText("cos(θ) is x, sin(θ) is y on a unit circle.", "cos(θ) è x, sin(θ) è y sul cerchio unitario."),
            LText("Code trig functions use radians (180° = π).", "Le funzioni in codice usano i radianti (180° = π).")
        ),
        linkedLab = LabRoute.TRANSFORMS
    ),
    Lesson(
        id = "f15_sequences_series",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 7 · Sequences & Sums", "Capitolo 7 · Sequenze e Somme"),
        title = LText("Sequences, Geometric Sums & Sigma ∑", "Sequenze, Somme Geometriche e Simbolo ∑"),
        summary = LText(
            "Decode ∑ notation and see why discounted rewards and momentum averages converge neatly.",
            "Decifra il simbolo ∑ e scopri perché sconti futuri e medie mobili convergono."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 8,
        prerequisites = listOf("f9_ratios_percent", "f10_powers_roots"),
        objectives = listOf(
            LText("Read ∑ summation limits and index variables smoothly.", "Leggere facilmente il simbolo di sommatoria ∑."),
            LText("Compute a finite or infinite geometric sum when |r| < 1.", "Calcolare una somma geometrica con |r| < 1.")
        ),
        intuition = LText(
            "Capital Sigma ∑ is just shorthand for a for-loop adding numbers together! Meanwhile, a geometric sequence multiplies by the same ratio γ each step (1, γ, γ², γ³...). If |γ| < 1, adding infinite steps still equals a finite limit 1 / (1 - γ)!",
            "Sigma ∑ è semplicemente l'abbreviazione matematica di un ciclo for che somma! Una serie geometrica moltiplica sempre per γ: se |γ| < 1, anche infinite somme danno un valore finito 1 / (1 - γ)!"
        ),
        analogy = LText(
            "If you receive €10 today, €9 tomorrow, €8.10 the next day (90% each day), your total lifetime payout never reaches infinity — it settles strictly at €10 / (1 - 0.9) = €100.",
            "Se ricevi 10€ oggi e ogni giorno il 90% del giorno prima, il totale infinito non esplode: converge esattamente a 10 / (1 - 0,9) = 100€."
        ),
        formula = "\\sum_{t=0}^{\\infty} \\gamma^t = \\frac{1}{1 - \\gamma} \\quad (|\\gamma| < 1)",
        symbols = listOf(
            SymbolMeaning("\\sum_{i=1}^n", LText("Sum terms from i = 1 up to i = n.", "Somma i termini da i = 1 fino a n.")),
            SymbolMeaning("γ", LText("Common ratio (or RL discount factor).", "Ragione geometrica (o fattore di sconto RL)."))
        ),
        workedExampleTitle = LText("Evaluate ∑_{i=1}^4 (2i) and ∑ γ^t for γ = 0.5", "Calcola ∑_{i=1}^4 (2i) e la serie per γ = 0,5"),
        workedSteps = listOf(
            WorkedStep("∑_{i=1}^4 (2i) = 2 + 4 + 6 + 8 = 20", LText("Evaluate for i = 1, 2, 3, 4 and add.", "Valuta per i = 1..4 e somma.")),
            WorkedStep("1 + 0.5 + 0.25 + ... = 1 / (1 - 0.5) = 2", LText("Infinite halving converges cleanly to 2.", "Dimezzare all'infinito somma esattamente 2."))
        ),
        mlConnection = LText(
            "Reinforcement learning discounted returns ∑ γᵗ rₜ, Adam's exponential moving averages, and MSE / Cross-Entropy losses all rely on ∑ and geometric decay.",
            "I ritorni scontati in RL ∑ γᵗ rₜ, le medie esponenziali di Adam e MSE/Cross-Entropy usano tutti ∑."
        ),
        commonMistake = LText(
            "Applying 1 / (1 - γ) when |γ| ≥ 1 — then the infinite sum explodes instead of converging!",
            "Applicare 1 / (1 - γ) quando |γ| ≥ 1: in quel caso la somma diverge!"
        ),
        keyTakeaways = listOf(
            LText("∑ is mathematical shorthand for a summation loop.", "∑ è la forma compatta di un ciclo somma."),
            LText("Infinite geometric series converge iff |γ| < 1.", "Le serie geometriche convergono solo se |γ| < 1.")
        ),
        check = KnowledgeCheck(
            question = LText("What is the value of ∑_{k=1}^3 k²?", "Quanto vale ∑_{k=1}^3 k²?"),
            options = listOf(LText("14", "14"), LText("9", "9"), LText("6", "6")),
            correctIndex = 0,
            hint = LText("Compute 1² + 2² + 3².", "Calcola 1² + 2² + 3²."),
            explanation = LText("1 + 4 + 9 = 14.", "1 + 4 + 9 = 14.")
        )
    ),
    Lesson(
        id = "f16_composite_inverse",
        moduleId = "mod_foundations",
        chapter = LText("Chapter 7 · Function Mastery", "Capitolo 7 · Padronanza Funzioni"),
        title = LText("Inverse & Piecewise Functions", "Funzioni Inverse e Definite a Tratti"),
        summary = LText(
            "Undo a rule with f⁻¹(x), and build threshold switches like ReLU using piecewise definitions.",
            "Annulla una regola con f⁻¹(x) e costruisci interruttori a soglia come ReLU."
        ),
        difficulty = Difficulty.BEGINNER,
        durationMinutes = 7,
        prerequisites = listOf("f1_functions", "f8_inequalities"),
        objectives = listOf(
            LText("Evaluate piecewise functions such as ReLU and step functions.", "Calcolare funzioni a tratti come ReLU e gradino."),
            LText("Find simple algebraic inverse functions by solving for x.", "Trovare inverse semplici risolvendo per x.")
        ),
        intuition = LText(
            "A piecewise function uses different formulas in different regions — like 'if z > 0 output z, otherwise output 0' (ReLU!). An inverse function f⁻¹ reverses a mapping: if Celsius→Fahrenheit multiplies by 1.8 and adds 32, Fahrenheit→Celsius subtracts 32 and divides by 1.8.",
            "Una funzione a tratti cambia formula per zone (come ReLU: z se z > 0, altrimenti 0). La funzione inversa f⁻¹ fa il percorso contrario."
        ),
        analogy = LText(
            "StandardScaler transforms data with (x - μ)/σ; its inverse reconstructs original units via z·σ + μ.",
            "StandardScaler fa (x - μ)/σ; l'inversa ricostruisce i valori originali con z·σ + μ."
        ),
        formula = "\\text{ReLU}(z) = \\begin{cases} z & z > 0 \\\\ 0 & z \\le 0 \\end{cases} \\qquad f^{-1}(f(x)) = x",
        symbols = listOf(
            SymbolMeaning("f^{-1}", LText("Inverse function (NOT 1 / f(x)!).", "Funzione inversa (NON 1 / f(x)!)."))
        ),
        workedExampleTitle = LText("Invert z = 2x + 4 back to x", "Inverti z = 2x + 4 verso x"),
        workedSteps = listOf(
            WorkedStep("z - 4 = 2x", LText("Undo adding 4 by subtracting 4.", "Annulla +4 sottraendo 4.")),
            WorkedStep("x = (z - 4) / 2", LText("Undo ×2 by dividing by 2.", "Annulla ×2 dividendo per 2."))
        ),
        mlConnection = LText(
            "ReLU, Leaky ReLU, Hinge loss max(0, 1 - yz), and Huber loss are all piecewise functions. Logit ↔ Sigmoid are inverse transforms.",
            "ReLU, Hinge loss e Huber loss sono funzioni a tratti; Logit e Sigmoide sono trasformazioni inverse."
        ),
        commonMistake = LText(
            "Confusing inverse notation f⁻¹(x) with reciprocal power [f(x)]⁻¹ = 1/f(x).",
            "Confondere l'inversa f⁻¹(x) con il reciproco 1/f(x)."
        ),
        keyTakeaways = listOf(
            LText("Piecewise rules switch formulas by condition.", "Le funzioni a tratti cambiano regola in base a una condizione."),
            LText("Inverse functions undo operations in reverse order.", "La funzione inversa annulla le operazioni in ordine inverso.")
        ),
        linkedLab = LabRoute.FUNCTIONS
    )
)
