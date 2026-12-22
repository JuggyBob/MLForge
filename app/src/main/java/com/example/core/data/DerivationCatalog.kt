package com.example.core.data

import com.example.core.localization.LText

enum class DerivationStepTaskType(val labelEn: String, val labelIt: String) {
    NEXT_EXPRESSION("Choose Next Transformation", "Scegli il Prossimo Passaggio"),
    APPLY_RULE("Apply Algebraic / Calculus Rule", "Applica Regola"),
    SPOT_INVALID("Spot the Invalid Step", "Individua l'Errore"),
    FILL_MISSING("Complete Missing Factor", "Completa il Termine Mancante"),
    RECOGNIZE_CONCEPT("Identify Key Condition", "Identifica Condizione Chiave")
}

data class DerivationOption(
    val id: String,
    val formulaOrText: String,
    val isFormula: Boolean = true,
    val isCorrect: Boolean,
    val diagnosticFeedback: LText,
    val errorTag: String? = null
)

data class DerivationStep(
    val stepIndex: Int,
    val title: LText,
    val currentLatex: String,
    val taskPrompt: LText,
    val taskType: DerivationStepTaskType,
    val options: List<DerivationOption>,
    val hints: List<LText>, // 5 progressive hints (nudge -> rule -> clue -> near-complete -> full bridge)
    val ruleApplied: String,
    val highlightChangedTerm: String,
    val resultLatex: String,
    val explanation: LText
)

data class GuidedDerivation(
    val id: String,
    val title: LText,
    val subtitle: LText,
    val topicId: String,
    val topicLabel: LText,
    val difficulty: Difficulty,
    val estimatedMinutes: Int,
    val goalLatex: String,
    val prerequisitesNote: LText,
    val relatedLessonIds: List<String>,
    val glossaryIds: List<String>,
    val linkedLab: LabRoute?,
    val steps: List<DerivationStep>
)

object DerivationCatalog {

    val allDerivations: List<GuidedDerivation> = listOf(
        // 1. Backpropagation & Chain Rule in a Neuron
        GuidedDerivation(
            id = "deriv_backprop",
            title = LText("Backpropagation & Chain Rule", "Backpropagation e Regola della Catena"),
            subtitle = LText(
                "Derive exact weight & bias gradients for a sigmoid neuron with squared loss",
                "Deriva i gradienti esatti di pesi e bias per un neurone sigmoide con loss quadratica"
            ),
            topicId = "backpropagation",
            topicLabel = LText("Neural Networks · Calculus", "Reti Neurali · Calcolo"),
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 8,
            goalLatex = "\\frac{\\partial L}{\\partial w} = (\\hat{y}-y)\\,\\sigma(z)(1-\\sigma(z))\\,x",
            prerequisitesNote = LText(
                "Requires basic derivatives and the chain rule f(g(x))' = f'(g(x))g'(x).",
                "Richiede derivate di base e regola della catena."
            ),
            relatedLessonIds = listOf("nn2_backprop", "csd_chain_rule", "nn1_neurons_activations"),
            glossaryIds = listOf("backpropagation", "sigmoid", "gradient", "loss_function"),
            linkedLab = LabRoute.AUTOGRAD_GRAPH,
            steps = listOf(
                DerivationStep(
                    stepIndex = 0,
                    title = LText("1. Write the Computation Chain", "1. Scrivi la Catena Computazionale"),
                    currentLatex = "z = w x + b,\\quad \\hat{y} = \\sigma(z),\\quad L = \\frac{1}{2}(\\hat{y} - y)^2",
                    taskPrompt = LText(
                        "How does changing weight w reach the loss L via the chain rule?",
                        "Come si propaga una variazione di w fino alla loss L con la regola della catena?"
                    ),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption(
                            "bp_s0_a",
                            "\\frac{\\partial L}{\\partial w} = \\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial z} \\cdot \\frac{\\partial z}{\\partial w}",
                            isFormula = true,
                            isCorrect = true,
                            diagnosticFeedback = LText("Exact! Every intermediate node along w -> z -> ŷ -> L contributes one local factor.", "Esatto! Ogni nodo lungo w -> z -> ŷ -> L contribuisce con un fattore locale.")
                        ),
                        DerivationOption(
                            "bp_s0_b",
                            "\\frac{\\partial L}{\\partial w} = \\frac{\\partial L}{\\partial \\hat{y}} + \\frac{\\partial \\hat{y}}{\\partial z} + \\frac{\\partial z}{\\partial w}",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "Sum instead of product",
                            diagnosticFeedback = LText("Sensitivities through composed functions MULTIPLY, not add. Only parallel paths summing into the same node add.", "Le sensibilità su funzioni composte si MOLTIPLICANO, non si sommano.")
                        ),
                        DerivationOption(
                            "bp_s0_c",
                            "\\frac{\\partial L}{\\partial w} = \\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial z}{\\partial w}",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "Skipped activation derivative",
                            diagnosticFeedback = LText("Missing ∂ŷ/∂z skips the nonlinear sigmoid activation! Without σ'(z), the neuron acts purely linear.", "Manca ∂ŷ/∂z! Saltare σ'(z) ignora la non-linearità.")
                        ),
                        DerivationOption(
                            "bp_s0_d",
                            "\\frac{\\partial L}{\\partial w} = \\frac{\\partial w}{\\partial z} \\cdot \\frac{\\partial z}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial L}",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "Inverted fractions",
                            diagnosticFeedback = LText("The partial fractions are upside down! We want how L changes per unit change in w.", "Le derivate parziali sono capovolte: cerchiamo ∂L/∂w.")
                        )
                    ),
                    hints = listOf(
                        LText("Follow the dependency arrows from w to z, then ŷ, then L.", "Segui le frecce da w a z, poi ŷ, poi L."),
                        LText("Apply the multivariable chain rule for a single sequential path.", "Applica la regola della catena lungo un singolo percorso."),
                        LText("Write three partial fractions whose intermediate numerator/denominators visually cancel.", "Scrivi tre frazioni in cui ŷ e z si collegano in sequenza."),
                        LText("You need ∂L/∂ŷ, ∂ŷ/∂z, and ∂z/∂w combined.", "Servono ∂L/∂ŷ, ∂ŷ/∂z e ∂z/∂w moltiplicati."),
                        LText("Answer: (∂L/∂ŷ) · (∂ŷ/∂z) · (∂z/∂w).", "Risposta: (∂L/∂ŷ) · (∂ŷ/∂z) · (∂z/∂w).")
                    ),
                    ruleApplied = "Chain Rule: w → z → ŷ → L",
                    highlightChangedTerm = "\\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial z} \\cdot \\frac{\\partial z}{\\partial w}",
                    resultLatex = "\\frac{\\partial L}{\\partial w} = \\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial z} \\cdot \\frac{\\partial z}{\\partial w}",
                    explanation = LText("Because L depends on ŷ, which depends on z, which depends on w, local slopes multiply backward from output to parameter.", "Poiché L dipende da ŷ -> z -> w, le derivate locali si moltiplicano all'indietro.")
                ),
                DerivationStep(
                    stepIndex = 1,
                    title = LText("2. Output Loss Derivative", "2. Derivata della Loss sull'Output"),
                    currentLatex = "L = \\frac{1}{2}(\\hat{y} - y)^2",
                    taskPrompt = LText("Differentiate L with respect to prediction ŷ.", "Deriva L rispetto alla previsione ŷ."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("bp_s1_a", "\\frac{\\partial L}{\\partial \\hat{y}} = \\hat{y} - y", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Correct! The exponent 2 cancels the ½ factor cleanly.", "Corretto! L'esponente 2 cancella esattamente il fattore ½.")),
                        DerivationOption("bp_s1_b", "\\frac{\\partial L}{\\partial \\hat{y}} = 2(\\hat{y} - y)", isFormula = true, isCorrect = false, errorTag = "Factor of 2 error", diagnosticFeedback = LText("Remember the ½ in front of (ŷ - y)²! ½ × 2 = 1.", "Ricorda il fattore ½ davanti a (ŷ - y)²!")),
                        DerivationOption("bp_s1_c", "\\frac{\\partial L}{\\partial \\hat{y}} = (\\hat{y} - y)^2", isFormula = true, isCorrect = false, errorTag = "Forgot to differentiate", diagnosticFeedback = LText("You didn't reduce the power by 1 when applying the power rule.", "Non hai ridotto l'esponente di 1.")),
                        DerivationOption("bp_s1_d", "\\frac{\\partial L}{\\partial \\hat{y}} = y - \\hat{y}", isFormula = true, isCorrect = false, errorTag = "Sign flip", diagnosticFeedback = LText("Inside the derivative w.r.t. ŷ, d/dŷ(ŷ - y) = +1, so the sign stays (ŷ - y). Flipping sign would walk uphill!", "La derivata interna è +1, quindi resta (ŷ - y)."))
                    ),
                    hints = listOf(
                        LText("Treat target y as a constant while differentiating w.r.t. ŷ.", "Considera y costante rispetto a ŷ."),
                        LText("Use the power rule d/du (½ u²) = u · du/dŷ.", "Usa la regola della potenza su ½(ŷ - y)²."),
                        LText("Bring down the exponent 2 in front of ½.", "Porta davanti l'esponente 2 a moltiplicare ½."),
                        LText("½ · 2 · (ŷ - y) · d(ŷ - y)/dŷ.", "½ · 2 · (ŷ - y) · 1."),
                        LText("Answer: ŷ - y.", "Risposta: ŷ - y.")
                    ),
                    ruleApplied = "Power Rule",
                    highlightChangedTerm = "\\hat{y} - y",
                    resultLatex = "\\frac{\\partial L}{\\partial \\hat{y}} = \\hat{y} - y",
                    explanation = LText("The residual (ŷ - y) is the initial error signal sent backward from the loss.", "Il residuo (ŷ - y) è il segnale di errore iniziale inviato all'indietro.")
                ),
                DerivationStep(
                    stepIndex = 2,
                    title = LText("3. Sigmoid Local Derivative", "3. Derivata Locale della Sigmoide"),
                    currentLatex = "\\hat{y} = \\sigma(z) = \\frac{1}{1 + e^{-z}}",
                    taskPrompt = LText("Express ∂ŷ/∂z cleanly in terms of σ(z).", "Esprimi ∂ŷ/∂z in funzione di σ(z)."),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption("bp_s2_a", "\\frac{\\partial \\hat{y}}{\\partial z} = \\sigma(z)\\big(1 - \\sigma(z)\\big)", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Spot-on! Since ŷ = σ(z) is already computed during forward pass, ∂ŷ/∂z = ŷ(1-ŷ) avoids extra exponentials.", "Perfetto! Avendo già σ(z) dal forward pass, ∂ŷ/∂z = σ(z)(1-σ(z)) è immediato.")),
                        DerivationOption("bp_s2_b", "\\frac{\\partial \\hat{y}}{\\partial z} = \\sigma(z)^2", isFormula = true, isCorrect = false, errorTag = "Wrong sigmoid identity", diagnosticFeedback = LText("Check at z = 0: σ(0) = 0.5, slope is 0.25, same as 0.5² by coincidence — check z → +∞ where slope should drop to 0, whereas σ(z)² → 1!", "Per z grandi la pendenza tende a 0, ma σ(z)² tenderebbe a 1!")),
                        DerivationOption("bp_s2_c", "\\frac{\\partial \\hat{y}}{\\partial z} = 1 - \\sigma(z)", isFormula = true, isCorrect = false, errorTag = "Missing σ(z) factor", diagnosticFeedback = LText("As z → -∞, 1 - σ(z) → 1 even though the curve is flat! You need both tails to approach 0.", "Per z molto negativi la curva è piatta: manca il fattore σ(z).")),
                        DerivationOption("bp_s2_d", "\\frac{\\partial \\hat{y}}{\\partial z} = e^{-z}", isFormula = true, isCorrect = false, errorTag = "Ignored denominator", diagnosticFeedback = LText("By quotient/chain rule, d/dz(1+e⁻ᶻ)⁻¹ = -(1+e⁻ᶻ)⁻²(-e⁻ᶻ), not just e⁻ᶻ.", "Manca il denominatore al quadrato nella derivata."))
                    ),
                    hints = listOf(
                        LText("Rewrite σ(z) = (1 + e⁻ᶻ)⁻¹ and differentiate.", "Riscrivi σ(z) = (1 + e⁻ᶻ)⁻¹."),
                        LText("Quotient/chain rule gives e⁻ᶻ / (1 + e⁻ᶻ)².", "Si ottiene e⁻ᶻ / (1 + e⁻ᶻ)²."),
                        LText("Split as [1/(1+e⁻ᶻ)] · [e⁻ᶻ/(1+e⁻ᶻ)].", "Separa in [1/(1+e⁻ᶻ)] · [e⁻ᶻ/(1+e⁻ᶻ)]."),
                        LText("Notice e⁻ᶻ/(1+e⁻ᶻ) = (1 + e⁻ᶻ - 1)/(1+e⁻ᶻ) = 1 - σ(z).", "Nota che e⁻ᶻ/(1+e⁻ᶻ) = 1 - σ(z)."),
                        LText("Answer: σ(z)(1 - σ(z)).", "Risposta: σ(z)(1 - σ(z)).")
                    ),
                    ruleApplied = "Sigmoid Identity",
                    highlightChangedTerm = "\\sigma(z)(1-\\sigma(z))",
                    resultLatex = "\\frac{\\partial \\hat{y}}{\\partial z} = \\sigma(z)\\big(1 - \\sigma(z)\\big) = \\hat{y}(1 - \\hat{y})",
                    explanation = LText("Notice σ'(z) peaks at 0.25 when z=0 and shrinks near 0 when saturated (root cause of vanishing gradients!).", "Nota che σ'(z) ha massimo 0.25 e crolla a 0 alle code (origine dei vanishing gradients!).")
                ),
                DerivationStep(
                    stepIndex = 3,
                    title = LText("4. Spot the Invalid Shortcut", "4. Individua l'Errore nel Passaggio"),
                    currentLatex = "z = w x + b,\\quad \\delta = \\frac{\\partial L}{\\partial z} = (\\hat{y} - y)\\sigma(z)(1-\\sigma(z))",
                    taskPrompt = LText(
                        "A student tries to jump from δ = ∂L/∂z to ∂L/∂w and writes the candidate lines below. Which line is INVALID?",
                        "Uno studente scrive i passaggi qui sotto per passare da δ = ∂L/∂z a ∂L/∂w. Qual è INVALIDO?"
                    ),
                    taskType = DerivationStepTaskType.SPOT_INVALID,
                    options = listOf(
                        DerivationOption(
                            "bp_s3_a",
                            "\\text{Invalid: } \\frac{\\partial L}{\\partial w} = \\delta \\cdot w",
                            isFormula = true,
                            isCorrect = true,
                            diagnosticFeedback = LText("Good catch! ∂(wx+b)/∂w is the input x, NOT the weight w itself!", "Ottima diagnosi! ∂(wx+b)/∂w vale l'input x, non w!")
                        ),
                        DerivationOption(
                            "bp_s3_b",
                            "\\text{Invalid: } \\frac{\\partial z}{\\partial w} = x",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "This statement is actually valid",
                            diagnosticFeedback = LText("∂(wx+b)/∂w = x IS completely valid because b is constant w.r.t. w and x scales w linearly.", "Questa è corretta: la derivata di wx+b rispetto a w è proprio x.")
                        ),
                        DerivationOption(
                            "bp_s3_c",
                            "\\text{Invalid: } \\frac{\\partial z}{\\partial b} = 1",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "This statement is actually valid",
                            diagnosticFeedback = LText("∂(wx+b)/∂b = 1 IS valid! That is why ∂L/∂b simply equals δ.", "Questa è corretta: ∂z/∂b = 1.")
                        ),
                        DerivationOption(
                            "bp_s3_d",
                            "\\text{Invalid: } \\delta = \\frac{\\partial L}{\\partial \\hat{y}} \\cdot \\frac{\\partial \\hat{y}}{\\partial z}",
                            isFormula = true,
                            isCorrect = false,
                            errorTag = "This statement is actually valid",
                            diagnosticFeedback = LText("That definition of the pre-activation error δ = ∂L/∂z IS valid.", "La definizione di δ = ∂L/∂z è corretta.")
                        )
                    ),
                    hints = listOf(
                        LText("Look closely at what multiplies δ when differentiating z = wx + b w.r.t. w.", "Guarda cosa moltiplica δ derivando z = wx + b rispetto a w."),
                        LText("If f(w) = 5w + 2, what is f'(w)? It's 5, not w!", "Se f(w) = 5w + 2, f'(w) = 5, non w!"),
                        LText("Three of the equations above are algebraically true; only one swaps x and w.", "Tre equazioni sono vere; una scambia x con w."),
                        LText("Check the expression claiming ∂L/∂w = δ · w.", "Controlla l'espressione ∂L/∂w = δ · w."),
                        LText("Select 'Invalid: ∂L/∂w = δ · w'.", "Seleziona 'Invalid: ∂L/∂w = δ · w'.")
                    ),
                    ruleApplied = "Partial Derivative Audit",
                    highlightChangedTerm = "\\frac{\\partial z}{\\partial w} = x",
                    resultLatex = "\\delta = \\frac{\\partial L}{\\partial z} = (\\hat{y} - y)\\sigma(z)(1-\\sigma(z)),\\quad \\frac{\\partial z}{\\partial w} = x,\\quad \\frac{\\partial z}{\\partial b} = 1",
                    explanation = LText("Because w multiplies x in z = wx + b, changing w shifts z at rate x. Weight updates depend on input magnitude x!", "Poiché w moltiplica x, cambiare w sposta z in proporzione all'input x.")
                ),
                DerivationStep(
                    stepIndex = 4,
                    title = LText("5. Assemble Final Weight & Bias Gradients", "5. Componi i Gradienti Finali"),
                    currentLatex = "\\delta = (\\hat{y} - y)\\sigma(z)(1-\\sigma(z)),\\quad \\frac{\\partial z}{\\partial w} = x,\\quad \\frac{\\partial z}{\\partial b} = 1",
                    taskPrompt = LText("Combine all pieces into final expressions for ∂L/∂w and ∂L/∂b.", "Combina i termini nelle formule finali per ∂L/∂w e ∂L/∂b."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("bp_s4_a", "\\frac{\\partial L}{\\partial w} = (\\hat{y}-y)\\,\\sigma(z)(1-\\sigma(z))\\,x,\\quad \\frac{\\partial L}{\\partial b} = (\\hat{y}-y)\\,\\sigma(z)(1-\\sigma(z))", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Complete! Both share the cached neuron delta δ = ∂L/∂z, which is why backprop computes one δ per neuron and reuses it!", "Completo! Entrambi riusano lo stesso δ = ∂L/∂z.")),
                        DerivationOption("bp_s4_b", "\\frac{\\partial L}{\\partial w} = (\\hat{y}-y)\\,x,\\quad \\frac{\\partial L}{\\partial b} = \\hat{y}-y", isFormula = true, isCorrect = false, errorTag = "Dropped σ'(z)", diagnosticFeedback = LText("You dropped σ(z)(1-σ(z)) from the chain rule! Only linear identity activation or binary CE + sigmoid cancels σ'(z).", "Hai perso σ(z)(1-σ(z)) dalla regola della catena.")),
                        DerivationOption("bp_s4_c", "\\frac{\\partial L}{\\partial w} = \\delta,\\quad \\frac{\\partial L}{\\partial b} = \\delta \\cdot x", isFormula = true, isCorrect = false, errorTag = "Swapped x factor", diagnosticFeedback = LText("Wait—you swapped w and b! The input x scales weight w, while bias b is multiplied by 1.", "Hai scambiato i fattori di w e b.")),
                        DerivationOption("bp_s4_d", "\\frac{\\partial L}{\\partial w} = \\sigma(z)(1-\\sigma(z))\\,x,\\quad \\frac{\\partial L}{\\partial b} = 1", isFormula = true, isCorrect = false, errorTag = "Missing residual", diagnosticFeedback = LText("Without (ŷ - y), the gradient wouldn't know the error sign or reach zero at the target!", "Senza (ŷ - y) il gradiente non saprebbe in che direzione correggere."))
                    ),
                    hints = listOf(
                        LText("Multiply δ by ∂z/∂w for weight w, and by ∂z/∂b for bias b.", "Moltiplica δ per ∂z/∂w e per ∂z/∂b."),
                        LText("Remember ∂z/∂w = x and ∂z/∂b = 1.", "Ricorda ∂z/∂w = x e ∂z/∂b = 1."),
                        LText("Substitute δ = (ŷ - y)σ(z)(1 - σ(z)).", "Sostituisci δ."),
                        LText("The bias gradient equals δ alone; the weight gradient is δ · x.", "Il gradiente del bias è δ; quello del peso è δ · x."),
                        LText("Answer: ∂L/∂w = (ŷ-y)σ(z)(1-σ(z))x, ∂L/∂b = (ŷ-y)σ(z)(1-σ(z)).", "Risposta: ∂L/∂w = (ŷ-y)σ(z)(1-σ(z))x.")
                    ),
                    ruleApplied = "Final Assembly",
                    highlightChangedTerm = "\\delta \\cdot x",
                    resultLatex = "\\frac{\\partial L}{\\partial w} = (\\hat{y}-y)\\,\\sigma(z)(1-\\sigma(z))\\,x,\\quad \\frac{\\partial L}{\\partial b} = (\\hat{y}-y)\\,\\sigma(z)(1-\\sigma(z))",
                    explanation = LText("Gradient descent now updates w ← w - η(∂L/∂w). When x = 0, w gets zero gradient; when ŷ = y, both gradients become 0.", "Con questo risultato w si aggiorna in discesa lungo L.")
                )
            )
        ),

        // 2. Ordinary Least Squares Normal Equations
        GuidedDerivation(
            id = "deriv_ols",
            title = LText("OLS Normal Equations", "Equazioni Normali OLS"),
            subtitle = LText(
                "Minimize matrix squared error ‖Xw - y‖² analytically using vector calculus",
                "Minimizza l'errore quadratico matriciale ‖Xw - y‖² con il calcolo matriciale"
            ),
            topicId = "linear_regression",
            topicLabel = LText("Linear Algebra · ML", "Algebra Lineare · ML"),
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 9,
            goalLatex = "w^* = (X^T X)^{-1} X^T y",
            prerequisitesNote = LText(
                "Requires matrix transpose (AB)^T = B^T A^T and vector quadratic gradients.",
                "Richiede trasposta (AB)^T = B^T A^T e derivate quadratiche vettoriali."
            ),
            relatedLessonIds = listOf("ml_ols_closed_form", "algo1_linear_logistic", "lad_matmul_shapes"),
            glossaryIds = listOf("linear_regression", "matrix", "gradient", "loss_function"),
            linkedLab = LabRoute.ML_REGRESSION,
            steps = listOf(
                DerivationStep(
                    stepIndex = 0,
                    title = LText("1. Expand the Squared Norm", "1. Espandi la Norma al Quadrato"),
                    currentLatex = "L(w) = \\|Xw - y\\|_2^2 = (Xw - y)^T (Xw - y)",
                    taskPrompt = LText("Expand (Xw - y)^T (Xw - y) into scalar/matrix terms.", "Espandi (Xw - y)^T (Xw - y)."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("ols_s0_a", "L(w) = w^T X^T X w - 2 y^T X w + y^T y", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Clean! Since w^T X^T y is a 1×1 scalar, it equals its transpose y^T X w, combining into -2 y^T X w.", "Esatto! Essendo w^T X^T y uno scalare 1×1, coincide con la sua trasposta y^T X w.")),
                        DerivationOption("ols_s0_b", "L(w) = w^T X^T X w + y^T y", isFormula = true, isCorrect = false, errorTag = "Dropped cross term", diagnosticFeedback = LText("Remember (A - B)^T(A - B) has cross terms -A^T B - B^T A!", "Mancano i termini misti dello sviluppo!")),
                        DerivationOption("ols_s0_c", "L(w) = X^T w^T w X - 2 y^T X w + y^T y", isFormula = true, isCorrect = false, errorTag = "Wrong transpose order", diagnosticFeedback = LText("Wait: (Xw)^T = w^T X^T (transpose reverses multiplication order!), not X^T w^T.", "(Xw)^T = w^T X^T, non X^T w^T!")),
                        DerivationOption("ols_s0_d", "L(w) = w^T X^T X w - y^T X w + y^T y", isFormula = true, isCorrect = false, errorTag = "Missing factor 2", diagnosticFeedback = LText("There are TWO cross terms: -w^T X^T y and -y^T X w, which sum to -2 y^T X w.", "I termini misti sono due e si sommano in -2 y^T X w."))
                    ),
                    hints = listOf(
                        LText("First apply (Xw)^T = w^T X^T.", "Applica prima (Xw)^T = w^T X^T."),
                        LText("Distribute (w^T X^T - y^T)(Xw - y) into four terms.", "Distribuisci in quattro termini."),
                        LText("Check dimensions of w^T X^T y: it is (1×d)(d×N)(N×1) = 1×1 scalar.", "w^T X^T y ha dimensione 1×1."),
                        LText("A 1×1 scalar equals its own transpose: w^T X^T y = y^T X w.", "Uno scalare 1×1 coincide con la propria trasposta."),
                        LText("Result: w^T X^T X w - 2 y^T X w + y^T y.", "Risultato: w^T X^T X w - 2 y^T X w + y^T y.")
                    ),
                    ruleApplied = "Transpose Expansion: (AB)^T = B^T A^T",
                    highlightChangedTerm = "- 2 y^T X w",
                    resultLatex = "L(w) = w^T X^T X w - 2 y^T X w + y^T y",
                    explanation = LText("Rewriting L(w) as a quadratic polynomial in vector w reveals how calculus applies matrix-by-matrix.", "Riscrivere L(w) come forma quadratica in w permette di derivare facilmente rispetto a w.")
                ),
                DerivationStep(
                    stepIndex = 1,
                    title = LText("2. Differentiate w.r.t. Weight Vector w", "2. Deriva rispetto al Vettore w"),
                    currentLatex = "L(w) = w^T (X^T X) w - 2 y^T X w + y^T y",
                    taskPrompt = LText("Using ∇_w(w^T A w) = 2 A w (for symmetric A = X^T X) and ∇_w(c^T w) = c, compute ∇_w L(w).", "Usando le identità del gradiente matriciale per A simmetrica = X^T X, calcola ∇_w L(w)."),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption("ols_s1_a", "\\nabla_w L(w) = 2 X^T X w - 2 X^T y", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Exact! Every term keeps matching shape ℝ^d: (d×d)(d×1) - (d×N)(N×1).", "Esatto! Ogni termine è un vettore colonna in ℝ^d.")),
                        DerivationOption("ols_s1_b", "\\nabla_w L(w) = 2 X^T X w - 2 y^T X", isFormula = true, isCorrect = false, errorTag = "Shape mismatch (row vs col)", diagnosticFeedback = LText("Check dimensions! c^T = 2 y^T X is (1×N)(N×d) = 1×d (a row), whereas column gradient ∇_w L must be c = 2 X^T y (d×1).", "2 y^T X è un vettore riga 1×d, ma il gradiente colonna è c = 2 X^T y (d×1)!")),
                        DerivationOption("ols_s1_c", "\\nabla_w L(w) = X^T X w - 2 X^T y", isFormula = true, isCorrect = false, errorTag = "Dropped factor 2", diagnosticFeedback = LText("Because X^T X is symmetric, differentiating w^T A w gives (A + A^T)w = 2 A w.", "Derivando w^T A w con A simmetrica si ottiene 2 A w.")),
                        DerivationOption("ols_s1_d", "\\nabla_w L(w) = 2 X^T X w - 2 X^T y + 2y", isFormula = true, isCorrect = false, errorTag = "Differentiated constant y^T y", diagnosticFeedback = LText("y^T y does not contain w, so its gradient w.r.t. w is 0!", "y^T y non dipende da w, quindi la sua derivata rispetto a w è 0."))
                    ),
                    hints = listOf(
                        LText("Differentiate each of the 3 terms w.r.t. w.", "Deriva i tre termini rispetto a w."),
                        LText("Notice A = X^T X is symmetric: (X^T X)^T = X^T X.", "A = X^T X è simmetrica."),
                        LText("Term 1: ∇_w(w^T A w) = 2 A w = 2 X^T X w.", "Primo termine: 2 X^T X w."),
                        LText("Term 2: -2 y^T X w = -(2 X^T y)^T w, so gradient is -2 X^T y.", "Secondo termine: gradiente -2 X^T y."),
                        LText("Answer: 2 X^T X w - 2 X^T y.", "Risposta: 2 X^T X w - 2 X^T y.")
                    ),
                    ruleApplied = "Quadratic Matrix Gradient",
                    highlightChangedTerm = "2 X^T X w - 2 X^T y",
                    resultLatex = "\\nabla_w L(w) = 2 X^T X w - 2 X^T y",
                    explanation = LText("Setting this gradient to zero asks for weights whose residuals y - Xw are orthogonal to every column of X: X^T(Xw - y) = 0!", "Azzerare il gradiente impone X^T(Xw - y) = 0: residuo ortogonale allo spazio delle colonne!")
                ),
                DerivationStep(
                    stepIndex = 2,
                    title = LText("3. Spot the Invalid Normal Equation", "3. Individua l'Errore Algebraico"),
                    currentLatex = "2 X^T X w - 2 X^T y = 0 \\implies X^T X w = X^T y",
                    taskPrompt = LText(
                        "A student tries to isolate w by canceling X^T on both sides or inverting incorrectly. Which manipulation is INVALID in general (N > d)?",
                        "Uno studente prova a isolare w per un dataset rettangolare (N > d). Quale passaggio è INVALIDO?"
                    ),
                    taskType = DerivationStepTaskType.SPOT_INVALID,
                    options = listOf(
                        DerivationOption("ols_s2_a", "\\text{Invalid: Cancel } X^T \\text{ directly to write } X w = y", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Sharp catch! Rectangular X (N×d) is NOT invertible, and Xw = y generally has no exact solution when N > d.", "Ottimo! X è rettangolare e non invertibile; in generale Xw = y non ha soluzione esatta.")),
                        DerivationOption("ols_s2_b", "\\text{Invalid: Divide both sides by scalar 2 to get } X^T X w = X^T y", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("Dividing an equation by nonzero scalar 2 IS completely valid.", "Dividere per lo scalare 2 è del tutto lecito.")),
                        DerivationOption("ols_s2_c", "\\text{Invalid: Notice } X^T X \\text{ is square } d\\times d \\text{ positive semidefinite}", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("For X ∈ ℝ^{N×d}, X^T X is indeed square d×d and v^T X^T X v = ‖Xv‖² ≥ 0.", "X^T X è davvero quadrata d×d e semidefinita positiva.")),
                        DerivationOption("ols_s2_d", "\\text{Invalid: Rewrite } X^T(y - Xw) = 0", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("Factoring out X^T using distributivity IS algebraically valid and shows residual orthogonality.", "Raccogliere X^T è valido e mostra l'ortogonalità dei residui."))
                    ),
                    hints = listOf(
                        LText("Think about what happens if you cancel X^T when X is tall (N > d).", "Cosa succede se semplifichi X^T quando X è rettangolare?"),
                        LText("Matrix cancellation A B = A C => B = C only holds when A is square and invertible.", "La cancellazione vale solo se la matrice è invertibile."),
                        LText("Here X^T is d×N (wide), so it has no two-sided inverse!", "X^T è d×N, quindi non ha inversa bilatera!"),
                        LText("Also, with noisy real data y rarely lies inside the column space of X.", "Inoltre y raramente giace esattamente nello spazio delle colonne di X."),
                        LText("Answer: Canceling X^T to write Xw = y is invalid.", "Risposta: semplificare X^T scrivendo Xw = y è invalido.")
                    ),
                    ruleApplied = "Rectangular Matrix Caution",
                    highlightChangedTerm = "X^T X w = X^T y",
                    resultLatex = "X^T X w = X^T y",
                    explanation = LText("Because X^T X is square (d×d), we NEVER cancel X^T; instead we check when (X^T X) itself can be inverted.", "Non si semplifica mai X^T; si lavora con il sistema quadrato X^T X w = X^T y.")
                ),
                DerivationStep(
                    stepIndex = 3,
                    title = LText("4. Solve & Verify Invertibility Condition", "4. Risolvi e Verifica la Condizione d'Invertibilità"),
                    currentLatex = "(X^T X)\\, w = X^T y",
                    taskPrompt = LText("When does multiplying on the left by (X^T X)^{-1} yield the unique closed-form solution w*?", "Quando moltiplicare a sinistra per (X^T X)^{-1} dà l'unica soluzione chiusa w*?"),
                    taskType = DerivationStepTaskType.RECOGNIZE_CONCEPT,
                    options = listOf(
                        DerivationOption("ols_s3_a", "w^* = (X^T X)^{-1} X^T y \\text{ when } X \\text{ has linearly independent columns (full rank } d\\text{)}", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Exactly! Collinear features make X^T X singular (det = 0), which is why Ridge adds +λI: (X^T X + λI)^{-1} X^T y.", "Esatto! Colonne collineari rendono X^T X singolare; Ridge risolve aggiungendo +λI.")),
                        DerivationOption("ols_s3_b", "w^* = X^T y (X^T X)^{-1} \\text{ for any matrix } X", isFormula = true, isCorrect = false, errorTag = "Right-multiply & missing rank condition", diagnosticFeedback = LText("Matrix multiplication is non-commutative: (X^T X)^{-1} must go on the LEFT, and X^T X fails if features are duplicate/collinear.", "L'inversa va moltiplicata a SINISTRA, e serve rango pieno d.")),
                        DerivationOption("ols_s3_c", "w^* = X^{-1} y \\text{ whenever } N \\ge d", isFormula = true, isCorrect = false, errorTag = "Inverse of non-square X", diagnosticFeedback = LText("A tall N×d matrix has no inverse X^{-1}!", "Una matrice rettangolare non ha inversa.")),
                        DerivationOption("ols_s3_d", "w^* = (X^T X)^{-1} X^T y \\text{ requires Hessian } X^T X \\prec 0", isFormula = true, isCorrect = false, errorTag = "Wrong definiteness sign", diagnosticFeedback = LText("The Hessian 2 X^T X must be positive definite (≻ 0) for a minimum, not negative definite.", "Per avere un minimo serve Hessiana definita positiva."))
                    ),
                    hints = listOf(
                        LText("Left-multiply both sides by (X^T X)^{-1}.", "Moltiplica entrambi i lati a sinistra per (X^T X)^{-1}."),
                        LText("Ask: when does (X^T X)^{-1} exist?", "Quando esiste (X^T X)^{-1}?"),
                        LText("If one feature is a multiple of another, v ≠ 0 exists with Xv = 0, so X^T X v = 0.", "Se due colonne sono dipendenti, X^T X ha autovalore nullo."),
                        LText("So columns of X must be linearly independent (rank = d).", "Serve indipendenza lineare delle colonne di X (rango d)."),
                        LText("Answer: w* = (X^T X)^{-1} X^T y when X has full column rank d.", "Risposta: w* = (X^T X)^{-1} X^T y con colonne linearmente indipendenti.")
                    ),
                    ruleApplied = "Left Inverse + Rank Condition",
                    highlightChangedTerm = "(X^T X)^{-1} X^T y",
                    resultLatex = "w^* = (X^T X)^{-1} X^T y \\quad (\\text{unique if } \\operatorname{rank}(X) = d)",
                    explanation = LText("Geometrically, X w* projects y orthogonally onto the column space of X. With Ridge regularization, adding λI guarantees invertibility even with collinearity.", "Geometricamente Xw* proietta y sullo spazio delle colonne di X.")
                )
            )
        ),

        // 3. Bayes' Theorem & Posterior Updates
        GuidedDerivation(
            id = "deriv_bayes",
            title = LText("Bayes' Theorem & Updates", "Teorema di Bayes e Aggiornamento"),
            subtitle = LText(
                "Derive posterior belief P(H|E) from joint probability and apply a real numerical update",
                "Deriva la probabilità a posteriori P(H|E) e applica un aggiornamento numerico reale"
            ),
            topicId = "bayes_theorem",
            topicLabel = LText("Probability · Inference", "Probabilità · Inferenza"),
            difficulty = Difficulty.BEGINNER,
            estimatedMinutes = 7,
            goalLatex = "P(H\\mid E) = \\frac{P(E\\mid H)\\,P(H)}{P(E\\mid H)P(H) + P(E\\mid \\neg H)P(\\neg H)}",
            prerequisitesNote = LText(
                "Requires conditional probability definition P(A|B) = P(A ∩ B)/P(B).",
                "Richiede la definizione di probabilità condizionata."
            ),
            relatedLessonIds = listOf("s2_prob_bayes", "adv_eval"),
            glossaryIds = listOf("bayes_theorem", "naive_bayes"),
            linkedLab = LabRoute.BAYES_UPDATING,
            steps = listOf(
                DerivationStep(
                    stepIndex = 0,
                    title = LText("1. Symmetry of Joint Probability", "1. Simmetria della Probabilità Congiunta"),
                    currentLatex = "P(H \\mid E) = \\frac{P(H \\cap E)}{P(E)},\\quad P(E \\mid H) = \\frac{P(H \\cap E)}{P(H)}",
                    taskPrompt = LText("Solve the second equation for P(H ∩ E) and substitute into P(H | E).", "Ricava P(H ∩ E) dalla seconda equazione e sostituisci in P(H | E)."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("by_s0_a", "P(H \\mid E) = \\frac{P(E \\mid H)\\,P(H)}{P(E)}", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Exact! Both conditional viewpoints describe the same joint event H ∩ E.", "Esatto! Entrambe le forme descrivono lo stesso evento congiunto H ∩ E.")),
                        DerivationOption("by_s0_b", "P(H \\mid E) = \\frac{P(E \\mid H)\\,P(E)}{P(H)}", isFormula = true, isCorrect = false, errorTag = "Swapped P(H) and P(E)", diagnosticFeedback = LText("Check the product: P(H ∩ E) = P(E | H) P(H). Then divide by P(E), not P(H)!", "P(H ∩ E) = P(E | H) P(H), quindi al denominatore resta P(E).")),
                        DerivationOption("by_s0_c", "P(H \\mid E) = P(E \\mid H) \\cdot P(H) \\cdot P(E)", isFormula = true, isCorrect = false, errorTag = "Multiplied instead of dividing by P(E)", diagnosticFeedback = LText("To condition on E, we restrict the sample space by DIVIDING by P(E).", "Condizionare su E richiede di DIVIDERE per P(E).")),
                        DerivationOption("by_s0_d", "P(H \\mid E) = P(E \\mid H)", isFormula = true, isCorrect = false, errorTag = "Prosecutor's fallacy", diagnosticFeedback = LText("P(H|E) ≠ P(E|H) in general — confusing the two ignores how common H and E are separately.", "Confondere P(H|E) con P(E|H) ignora i tassi base!"))
                    ),
                    hints = listOf(
                        LText("Multiply P(E|H) = P(H∩E)/P(H) by P(H).", "Moltiplica la seconda equazione per P(H)."),
                        LText("That gives P(H ∩ E) = P(E | H) P(H).", "Ottieni P(H ∩ E) = P(E | H) P(H)."),
                        LText("Replace the numerator P(H ∩ E) inside P(H | E).", "Sostituisci al numeratore di P(H | E)."),
                        LText("Keep P(E) in the denominator.", "Mantieni P(E) al denominatore."),
                        LText("Answer: P(H|E) = P(E|H)P(H)/P(E).", "Risposta: P(H|E) = P(E|H)P(H)/P(E).")
                    ),
                    ruleApplied = "Product Rule of Probability",
                    highlightChangedTerm = "P(E \\mid H)\\,P(H)",
                    resultLatex = "P(H \\mid E) = \\frac{P(E \\mid H)\\,P(H)}{P(E)}",
                    explanation = LText("Likelihood P(E|H) scales the Prior P(H), and Evidence P(E) normalizes the result into a valid probability.", "La verosimiglianza scala il prior e l'evidenza P(E) normalizza.")
                ),
                DerivationStep(
                    stepIndex = 1,
                    title = LText("2. Expand Evidence P(E) via Total Probability", "2. Espandi l'Evidenza P(E)"),
                    currentLatex = "P(H \\mid E) = \\frac{P(E \\mid H)\\,P(H)}{P(E)}",
                    taskPrompt = LText("Since hypothesis H is either true (H) or false (¬H), expand denominator P(E).", "Poiché H è vera o falsa (¬H), espandi il denominatore P(E)."),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption("by_s1_a", "P(E) = P(E\\mid H)P(H) + P(E\\mid \\neg H)P(\\neg H)", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Correct! P(E) sums the true-positive pathway and false-positive pathway.", "Corretto! P(E) somma i due modi in cui l'evidenza E può verificarsi.")),
                        DerivationOption("by_s1_b", "P(E) = P(E\\mid H) + P(E\\mid \\neg H)", isFormula = true, isCorrect = false, errorTag = "Missing prior weights", diagnosticFeedback = LText("Without weighting by P(H) and P(¬H), this sum can exceed 1!", "Senza pesare per P(H) e P(¬H) la somma può superare 1!")),
                        DerivationOption("by_s1_c", "P(E) = P(E\\mid H)P(H)", isFormula = true, isCorrect = false, errorTag = "Ignored false positives", diagnosticFeedback = LText("If P(E) = P(E|H)P(H), then P(H|E) would always be 100%, ignoring false alarms!", "Se P(E) ignorasse ¬H, ogni evidenza darebbe certezza al 100%!")),
                        DerivationOption("by_s1_d", "P(E) = P(H) + P(\\neg H)", isFormula = true, isCorrect = false, errorTag = "That equals 1, not P(E)", diagnosticFeedback = LText("P(H) + P(¬H) = 1 always, regardless of evidence E.", "P(H) + P(¬H) vale sempre 1, indipendentemente da E."))
                    ),
                    hints = listOf(
                        LText("Partition event E into (E ∩ H) and (E ∩ ¬H).", "Partiziona E in (E ∩ H) e (E ∩ ¬H)."),
                        LText("These two cases are mutually exclusive, so P(E) = P(E ∩ H) + P(E ∩ ¬H).", "Sono incompatibili, quindi le loro probabilità si sommano."),
                        LText("Apply the product rule to both intersections.", "Applica la regola del prodotto a entrambe."),
                        LText("P(E∩H) = P(E|H)P(H) and P(E∩¬H) = P(E|¬H)P(¬H).", "Espandi ciascuna intersezione."),
                        LText("Answer: P(E|H)P(H) + P(E|¬H)P(¬H).", "Risposta: P(E|H)P(H) + P(E|¬H)P(¬H).")
                    ),
                    ruleApplied = "Law of Total Probability",
                    highlightChangedTerm = "P(E\\mid H)P(H) + P(E\\mid \\neg H)P(\\neg H)",
                    resultLatex = "P(H \\mid E) = \\frac{P(E \\mid H)\\,P(H)}{P(E\\mid H)P(H) + P(E\\mid \\neg H)P(\\neg H)}",
                    explanation = LText("This full formula guarantees posteriors across H and ¬H sum cleanly to 1.", "La legge della probabilità totale garantisce che le probabilità a posteriori sommino a 1.")
                ),
                DerivationStep(
                    stepIndex = 2,
                    title = LText("3. Spot the Base-Rate Fallacy", "3. Individua l'Errore del Tasso Base"),
                    currentLatex = "P(H) = 0.01,\\quad P(+\\mid H) = 0.90,\\quad P(+\\mid \\neg H) = 0.09",
                    taskPrompt = LText("A diagnostic classifier detects a rare defect (1% prevalence) with 90% sensitivity and 9% false-positive rate. Which claim about a positive test P(H|+) is INVALID?", "Un test rileva un difetto raro (1%) con sensibilità 90% e falsi positivi 9%. Quale affermazione è INVALIDA?"),
                    taskType = DerivationStepTaskType.SPOT_INVALID,
                    options = listOf(
                        DerivationOption("by_s2_a", "\\text{Invalid: Since sensitivity is 90\\%, } P(H \\mid +) \\text{ must be } 90\\%", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Spot-on! Confusing P(+|H) with P(H|+) ignores the 1% prior! False positives come from the 99% healthy pool.", "Perfetto! Confondere P(+|H) con P(H|+) ignora il prior dell'1%!")),
                        DerivationOption("by_s2_b", "\\text{Invalid: } P(\\neg H) = 1 - P(H) = 0.99", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("Complement probability P(¬H) = 1 - 0.01 = 0.99 IS valid.", "P(¬H) = 0.99 è corretto.")),
                        DerivationOption("by_s2_c", "\\text{Invalid: True-positive mass is } 0.90 \\times 0.01 = 0.009", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("0.90 × 0.01 = 0.009 IS the exact numerator P(+|H)P(H).", "0.009 è proprio il numeratore esatto.")),
                        DerivationOption("by_s2_d", "\\text{Invalid: False-positive mass is } 0.09 \\times 0.99 = 0.0891", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("0.09 × 0.99 = 0.0891 IS the exact false-positive contribution.", "0.0891 è il contributo esatto dei falsi positivi."))
                    ),
                    hints = listOf(
                        LText("Look at how large the healthy group (99%) is compared to the defect group (1%).", "Confronta il gruppo sano (99%) con quello difettoso (1%)."),
                        LText("Even a small 9% false-positive rate on 99% of cases yields many alarms.", "Il 9% sul 99% genera molti falsi allarmi."),
                        LText("Sensitivity = P(+|H), whereas Precision = P(H|+).", "Sensibilità ≠ Precisione."),
                        LText("Claiming P(H|+) = 90% commits the base-rate fallacy.", "Affermare P(H|+) = 90% ignora il tasso base."),
                        LText("Select the claim saying P(H|+) must be 90%.", "Seleziona l'affermazione P(H|+) = 90%.")
                    ),
                    ruleApplied = "Base-Rate Check",
                    highlightChangedTerm = "0.009 + 0.0891 = 0.0981",
                    resultLatex = "P(+) = 0.90(0.01) + 0.09(0.99) = 0.009 + 0.0891 = 0.0981",
                    explanation = LText("Notice false positives (0.0891) outnumber true positives (0.009) nearly 10 to 1!", "I falsi positivi (0.0891) superano di quasi 10 volte i veri positivi (0.009)!")
                ),
                DerivationStep(
                    stepIndex = 3,
                    title = LText("4. Compute Posterior Belief P(H | +)", "4. Calcola il Posterior P(H | +)"),
                    currentLatex = "P(H \\mid +) = \\frac{0.009}{0.009 + 0.0891} = \\frac{0.009}{0.0981}",
                    taskPrompt = LText("What is the actual posterior probability P(H | +) after one positive test?", "Qual è la vera probabilità a posteriori P(H | +) dopo un test positivo?"),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("by_s3_a", "P(H \\mid +) \\approx 0.0917 \\;(9.2\\%)", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Right! Only ~9.2% — though it jumped 9× from the 1% prior! A second independent test now uses 0.0917 as its new prior.", "Esatto! Circa 9.2%: è aumentato 9× rispetto all'1%, e ora diventa il nuovo prior.")),
                        DerivationOption("by_s3_b", "P(H \\mid +) \\approx 0.50 \\;(50\\%)", isFormula = true, isCorrect = false, errorTag = "Arithmetic error", diagnosticFeedback = LText("0.009 / 0.0981 is just under 0.009 / 0.09 = 0.10, far below 50%.", "0.009 / 0.0981 è leggermente sotto 0.10.")),
                        DerivationOption("by_s3_c", "P(H \\mid +) \\approx 0.90 \\;(90\\%)", isFormula = true, isCorrect = false, errorTag = "Base-rate fallacy", diagnosticFeedback = LText("That is sensitivity P(+|H), not posterior P(H|+).", "Quella è la sensibilità, non il posterior.")),
                        DerivationOption("by_s3_d", "P(H \\mid +) \\approx 0.009 \\;(0.9\\%)", isFormula = true, isCorrect = false, errorTag = "Forgot evidence denominator", diagnosticFeedback = LText("0.009 is the joint probability P(H ∩ +); you forgot to divide by P(+) = 0.0981!", "0.009 è la congiunta P(H ∩ +): va divisa per 0.0981!"))
                    ),
                    hints = listOf(
                        LText("Divide 0.009 by 0.0981.", "Dividi 0.009 per 0.0981."),
                        LText("Note 0.009 / 0.09 = 0.10 (10%).", "Nota che 0.009 / 0.09 = 0.10."),
                        LText("Since 0.0981 > 0.09, the result must be slightly under 10%.", "Poiché 0.0981 > 0.09, il risultato è poco sotto 10%."),
                        LText("0.009 / 0.0981 ≈ 0.09174.", "0.009 / 0.0981 ≈ 0.09174."),
                        LText("Answer: P(H|+) ≈ 0.0917 (9.2%).", "Risposta: ≈ 9.2%.")
                    ),
                    ruleApplied = "Posterior Normalization",
                    highlightChangedTerm = "\\approx 9.2\\%",
                    resultLatex = "P(H \\mid +) = \\frac{0.009}{0.0981} \\approx 0.0917 \\;(9.2\\%)",
                    explanation = LText("Sequential Bayesian updating: today's posterior (9.2%) becomes tomorrow's prior if a second independent measurement arrives!", "Nell'aggiornamento bayesiano sequenziale, il posterior di oggi è il prior di domani.")
                )
            )
        ),

        // 4. Softmax + Cross-Entropy Gradient Simplification
        GuidedDerivation(
            id = "deriv_softmax_ce",
            title = LText("Softmax + Cross-Entropy Gradient", "Gradiente Softmax + Cross-Entropy"),
            subtitle = LText(
                "Prove why multi-class Softmax + Cross-Entropy collapses into the astonishingly clean gradient p_i - y_i",
                "Dimostra perché il gradiente di Softmax + Cross-Entropy si semplifica esattamente in p_i - y_i"
            ),
            topicId = "softmax",
            topicLabel = LText("Deep Learning · Classification", "Deep Learning · Classificazione"),
            difficulty = Difficulty.ADVANCED,
            estimatedMinutes = 9,
            goalLatex = "\\frac{\\partial L}{\\partial z_i} = p_i - y_i",
            prerequisitesNote = LText(
                "Requires quotient/log derivative rule and chain rule over a sum ∑_k.",
                "Richiede regola di derivazione del logaritmo e regola della catena su somme."
            ),
            relatedLessonIds = listOf("ml_multiclass_softmax", "mld_losses", "nn2_backprop"),
            glossaryIds = listOf("softmax", "loss_function", "gradient", "backpropagation"),
            linkedLab = LabRoute.SOFTMAX_TEMP,
            steps = listOf(
                DerivationStep(
                    stepIndex = 0,
                    title = LText("1. Expand Log-Softmax in the Loss", "1. Espandi Log-Softmax nella Loss"),
                    currentLatex = "p_k = \\frac{e^{z_k}}{S},\\; S = \\sum_{j} e^{z_j},\\quad L = -\\sum_{k} y_k \\ln(p_k)",
                    taskPrompt = LText("Substitute p_k = e^{z_k}/S into L = -∑_k y_k ln(p_k) and simplify using ∑_k y_k = 1.", "Sostituisci p_k = e^{z_k}/S usando ln(a/b) = ln a - ln b e ∑ y_k = 1."),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption("sm_s0_a", "L = -\\sum_k y_k z_k + \\ln\\!\\left(\\sum_j e^{z_j}\\right)", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Brilliant! Since y is a one-hot / probability vector summing to 1, ∑ y_k ln(S) collapses cleanly to ln(S)!", "Perfetto! Poiché ∑ y_k = 1, ∑ y_k ln(S) si riduce a ln(S)!")),
                        DerivationOption("sm_s0_b", "L = -\\sum_k y_k z_k - \\ln\\!\\left(\\sum_j e^{z_j}\\right)", isFormula = true, isCorrect = false, errorTag = "Sign error on log(S)", diagnosticFeedback = LText("Check the double negative: -(y_k (z_k - ln S)) = -y_k z_k + y_k ln S.", "Attento al doppio segno meno: -(-ln S) = +ln S.")),
                        DerivationOption("sm_s0_c", "L = -\\sum_k y_k e^{z_k} + S", isFormula = true, isCorrect = false, errorTag = "Dropped logarithm", diagnosticFeedback = LText("ln(e^{z_k}) simplifies to z_k, not e^{z_k}, and ln(S) remains.", "ln(e^{z_k}) = z_k, e ln(S) resta un logaritmo.")),
                        DerivationOption("sm_s0_d", "L = -y_i z_i", isFormula = true, isCorrect = false, errorTag = "Ignored normalizer S", diagnosticFeedback = LText("Without +ln(S), logits could grow to +∞ to make loss arbitrarily negative!", "Senza +ln(S) la loss scenderebbe all'infinito facendo esplodere i logit!"))
                    ),
                    hints = listOf(
                        LText("Use ln(e^{z_k} / S) = z_k - ln(S).", "Usa ln(e^{z_k} / S) = z_k - ln(S)."),
                        LText("Multiply by -y_k and distribute the sum over k.", "Moltiplica per -y_k e distribuisci la somma."),
                        LText("L = -∑ y_k z_k + (∑ y_k) ln(S).", "L = -∑ y_k z_k + (∑ y_k) ln(S)."),
                        LText("Remember true labels sum to 1: ∑ y_k = 1.", "Le etichette sommano a 1: ∑ y_k = 1."),
                        LText("Answer: L = -∑ y_k z_k + ln(∑ e^{z_j}).", "Risposta: L = -∑ y_k z_k + ln(∑ e^{z_j}).")
                    ),
                    ruleApplied = "Log-Sum-Exp Reformulation",
                    highlightChangedTerm = "+ \\ln\\!\\left(\\sum_j e^{z_j}\\right)",
                    resultLatex = "L = -\\sum_k y_k z_k + \\ln\\!\\left(\\sum_j e^{z_j}\\right)",
                    explanation = LText("This log-sum-exp identity isn't just algebraically simpler — it's also the foundation of numerically stable cross-entropy!", "Questa forma log-sum-exp è sia più semplice da derivare sia numericamente stabile!")
                ),
                DerivationStep(
                    stepIndex = 1,
                    title = LText("2. Differentiate Both Terms w.r.t. Logit z_i", "2. Deriva Rispetto al Logit z_i"),
                    currentLatex = "L = -\\sum_k y_k z_k + \\ln\\!\\left(\\sum_j e^{z_j}\\right)",
                    taskPrompt = LText("Differentiate the first sum (-∑_k y_k z_k) and the log term ln(∑_j e^{z_j}) with respect to a specific logit z_i.", "Deriva entrambi i termini rispetto a uno specifico logit z_i."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("sm_s1_a", "\\frac{\\partial L}{\\partial z_i} = -y_i + \\frac{e^{z_i}}{\\sum_j e^{z_j}}", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Clean! In ∑_k y_k z_k only the k=i term depends on z_i, and d/dz_i ln(S) = (∂S/∂z_i)/S = e^{z_i}/S.", "Esatto! Nella somma sopravvive solo k=i, e d/dz_i ln(S) = e^{z_i}/S.")),
                        DerivationOption("sm_s1_b", "\\frac{\\partial L}{\\partial z_i} = -\\sum_k y_k + \\frac{1}{\\sum_j e^{z_j}}", isFormula = true, isCorrect = false, errorTag = "Summed unrelated logits + missed inner deriv", diagnosticFeedback = LText("Only k=i contains z_i! And by chain rule, differentiating ln(S) requires multiplying by ∂S/∂z_i = e^{z_i}.", "Solo k=i contiene z_i, e nella regola della catena di ln(S) manca il numeratore e^{z_i}.")),
                        DerivationOption("sm_s1_c", "\\frac{\\partial L}{\\partial z_i} = -y_i + e^{z_i}", isFormula = true, isCorrect = false, errorTag = "Forgot 1/S denominator", diagnosticFeedback = LText("Remember d/dz ln(S) = S' / S — you forgot to divide by S!", "Manca il denominatore S della derivata logaritmica.")),
                        DerivationOption("sm_s1_d", "\\frac{\\partial L}{\\partial z_i} = y_i - \\frac{e^{z_i}}{\\sum_j e^{z_j}}", isFormula = true, isCorrect = false, errorTag = "Overall sign flip", diagnosticFeedback = LText("Look at the minus sign in front of ∑ y_k z_k: its derivative is -y_i, not +y_i.", "Attento al segno meno davanti alla prima somma."))
                    ),
                    hints = listOf(
                        LText("Only one term in ∑_k y_k z_k contains z_i: namely y_i z_i.", "Solo k = i contiene z_i."),
                        LText("So ∂/∂z_i (-∑_k y_k z_k) = -y_i.", "Quindi il primo termine dà -y_i."),
                        LText("For ln(S), chain rule gives (1 / S) · ∂S/∂z_i.", "Per ln(S) applica (1/S) · ∂S/∂z_i."),
                        LText("In S = ∑_j e^{z_j}, only j = i depends on z_i, giving ∂S/∂z_i = e^{z_i}.", "In S solo j=i dipende da z_i: ∂S/∂z_i = e^{z_i}."),
                        LText("Answer: -y_i + e^{z_i} / ∑_j e^{z_j}.", "Risposta: -y_i + e^{z_i} / ∑_j e^{z_j}.")
                    ),
                    ruleApplied = "Log Derivative Chain Rule",
                    highlightChangedTerm = "-y_i + \\frac{e^{z_i}}{\\sum_j e^{z_j}}",
                    resultLatex = "\\frac{\\partial L}{\\partial z_i} = -y_i + \\frac{e^{z_i}}{\\sum_j e^{z_j}}",
                    explanation = LText("Recognize the second term: e^{z_i} / ∑_j e^{z_j} is literally the Softmax probability p_i!", "Il secondo termine è esattamente la probabilità Softmax p_i!")
                ),
                DerivationStep(
                    stepIndex = 2,
                    title = LText("3. Spot the Common Softmax Mistake", "3. Individua l'Errore Frequente"),
                    currentLatex = "p_k = \\frac{e^{z_k}}{\\sum_j e^{z_j}}",
                    taskPrompt = LText("Someone instead differentiates L = -∑_k y_k ln(p_k) term-by-term without expanding S. Which assumption below is INVALID?", "Qualcuno deriva -∑_k y_k ln(p_k) senza espandere S. Quale assunzione è INVALIDA?"),
                    taskType = DerivationStepTaskType.SPOT_INVALID,
                    options = listOf(
                        DerivationOption("sm_s2_a", "\\text{Invalid: Assume } \\frac{\\partial p_k}{\\partial z_i} = 0 \\text{ whenever } k \\neq i", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Caught it! Every p_k shares the denominator S = ∑_j e^{z_j}, so changing logit z_i ALSO changes every other probability p_k (k ≠ i)!", "Preso! Ogni p_k condivide il denominatore S: cambiare z_i modifica tutte le p_k!")),
                        DerivationOption("sm_s2_b", "\\text{Invalid: Replace } \\frac{e^{z_i}}{\\sum_j e^{z_j}} \\text{ with } p_i", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("That substitution IS the exact definition of Softmax probability p_i.", "Quella sostituzione è la definizione stessa di p_i.")),
                        DerivationOption("sm_s2_c", "\\text{Invalid: Verify } \\sum_i \\frac{\\partial L}{\\partial z_i} = \\sum_i (p_i - y_i) = 1 - 1 = 0", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("Shifting all logits by +c keeps softmax unchanged, so gradients MUST sum to 0 — this identity IS valid!", "Spostare tutti i logit di +c lascia invariato Softmax, quindi i gradienti sommano a 0.")),
                        DerivationOption("sm_s2_d", "\\text{Invalid: Notice } p_i - y_i \\text{ equals } (\\text{predicted} - \\text{target})", isFormula = true, isCorrect = false, errorTag = "Actually valid", diagnosticFeedback = LText("Yes! Both MSE+linear and Cross-Entropy+Softmax yield (predicted - target)!", "Esatto! Sia MSE lineare che CE+Softmax producono (previsto - target)."))
                    ),
                    hints = listOf(
                        LText("Think about how the denominator S couples all classes together.", "Il denominatore S accoppia tutte le classi."),
                        LText("If logit z_0 increases while z_1 stays fixed, what happens to p_1?", "Se z_0 sale e z_1 resta fermo, cosa fa p_1?"),
                        LText("p_1 decreases because probabilities must still sum to 1!", "p_1 scende perché la somma resta 1!"),
                        LText("Therefore ∂p_k / ∂z_i = -p_k p_i ≠ 0 when k ≠ i.", "Quindi ∂p_k / ∂z_i = -p_k p_i ≠ 0 per k ≠ i."),
                        LText("Answer: Assuming ∂p_k/∂z_i = 0 for k ≠ i is invalid.", "Risposta: assumere ∂p_k/∂z_i = 0 per k ≠ i è invalido.")
                    ),
                    ruleApplied = "Coupled Jacobian Audit",
                    highlightChangedTerm = "p_i - y_i",
                    resultLatex = "\\frac{\\partial L}{\\partial z_i} = p_i - y_i",
                    explanation = LText("Unlike sigmoid (which scales by p(1-p) and vanishes at extreme confidence), Softmax + Cross-Entropy gives clean linear error (p_i - y_i) that avoids saturation!", "A differenza della sigmoide con MSE, qui il fattore p(1-p) si cancella evitando il saturamento!")
                )
            )
        ),

        // 5. Logistic Regression Binary Cross-Entropy Gradient
        GuidedDerivation(
            id = "deriv_logreg_grad",
            title = LText("Logistic Regression BCE Gradient", "Gradiente Logistic Regression (BCE)"),
            subtitle = LText(
                "See how Binary Cross-Entropy cancels sigmoid's derivative into a clean σ(z) - y residual",
                "Osserva come la Binary Cross-Entropy cancella la derivata sigmoide in σ(z) - y"
            ),
            topicId = "gradient",
            topicLabel = LText("Classification · Calculus", "Classificazione · Calcolo"),
            difficulty = Difficulty.INTERMEDIATE,
            estimatedMinutes = 6,
            goalLatex = "\\nabla_w L = (\\sigma(w^T x + b) - y)\\,x",
            prerequisitesNote = LText(
                "Requires σ'(z) = σ(z)(1-σ(z)) and d/dp ln(p) = 1/p.",
                "Richiede σ'(z) = σ(z)(1-σ(z)) e derivata del logaritmo."
            ),
            relatedLessonIds = listOf("algo1_linear_logistic", "c4_exp_log_deriv"),
            glossaryIds = listOf("sigmoid", "loss_function", "gradient"),
            linkedLab = LabRoute.ML_REGRESSION,
            steps = listOf(
                DerivationStep(
                    stepIndex = 0,
                    title = LText("1. Differentiate BCE w.r.t. Probability p", "1. Deriva la BCE rispetto a p"),
                    currentLatex = "L = -\\big[y\\ln(p) + (1-y)\\ln(1-p)\\big],\\quad p = \\sigma(z)",
                    taskPrompt = LText("Compute ∂L/∂p by differentiating both log terms (careful with 1 - p!).", "Calcola ∂L/∂p derivando entrambi i logaritmi (attenzione a 1 - p!)."),
                    taskType = DerivationStepTaskType.APPLY_RULE,
                    options = listOf(
                        DerivationOption("lr_s0_a", "\\frac{\\partial L}{\\partial p} = -\\frac{y}{p} + \\frac{1-y}{1-p}", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Exact! d/dp ln(1-p) = -1/(1-p), and two minus signs flip to +!", "Esatto! d/dp ln(1-p) = -1/(1-p) e i due segni meno danno +!")),
                        DerivationOption("lr_s0_b", "\\frac{\\partial L}{\\partial p} = -\\frac{y}{p} - \\frac{1-y}{1-p}", isFormula = true, isCorrect = false, errorTag = "Missed chain rule -1 on (1-p)", diagnosticFeedback = LText("When differentiating ln(1-p), the inner derivative of (1-p) is -1, turning the second minus into +.", "Derivando ln(1-p), la derivata interna vale -1.")),
                        DerivationOption("lr_s0_c", "\\frac{\\partial L}{\\partial p} = \\frac{y}{p} - \\frac{1-y}{1-p}", isFormula = true, isCorrect = false, errorTag = "Flipped leading sign", diagnosticFeedback = LText("Check the leading minus outside L: differentiating y ln p gives -y/p.", "Il meno davanti a tutta la BCE rende negativo -y/p.")),
                        DerivationOption("lr_s0_d", "\\frac{\\partial L}{\\partial p} = -y p - (1-y)(1-p)", isFormula = true, isCorrect = false, errorTag = "Forgot 1/p rule", diagnosticFeedback = LText("d/dp ln(p) is 1/p, not p.", "La derivata di ln(p) è 1/p."))
                    ),
                    hints = listOf(
                        LText("Differentiate y ln(p) -> y/p.", "Deriva y ln(p) -> y/p."),
                        LText("Differentiate (1-y) ln(1-p) -> -(1-y)/(1-p).", "Deriva (1-y) ln(1-p) -> -(1-y)/(1-p)."),
                        LText("Apply the outer minus sign to both fractions.", "Applica il segno meno esterno a entrambe le frazioni."),
                        LText("-(y/p - (1-y)/(1-p)) = -y/p + (1-y)/(1-p).", "Semplifica i due segni meno."),
                        LText("Answer: -y/p + (1-y)/(1-p).", "Risposta: -y/p + (1-y)/(1-p).")
                    ),
                    ruleApplied = "Logarithm Chain Rule",
                    highlightChangedTerm = "-\\frac{y}{p} + \\frac{1-y}{1-p}",
                    resultLatex = "\\frac{\\partial L}{\\partial p} = \\frac{p - y}{p(1-p)}",
                    explanation = LText("Putting both terms over common denominator p(1-p) gives -y(1-p) + (1-y)p = p - y!", "Portando a denominatore comune p(1-p) il numeratore diventa esattamente p - y!")
                ),
                DerivationStep(
                    stepIndex = 1,
                    title = LText("2. Cancel p(1-p) with Sigmoid Derivative", "2. Semplifica con la Derivata Sigmoide"),
                    currentLatex = "\\frac{\\partial L}{\\partial z} = \\frac{\\partial L}{\\partial p}\\cdot\\frac{\\partial p}{\\partial z} = \\frac{p - y}{p(1-p)} \\cdot p(1-p)",
                    taskPrompt = LText("Simplify ∂L/∂z and multiply by ∂z/∂w = x to obtain ∇_w L.", "Semplifica ∂L/∂z e moltiplica per ∂z/∂w = x per ottenere ∇_w L."),
                    taskType = DerivationStepTaskType.NEXT_EXPRESSION,
                    options = listOf(
                        DerivationOption("lr_s1_a", "\\nabla_w L = (\\sigma(w^T x + b) - y)\\,x", isFormula = true, isCorrect = true, diagnosticFeedback = LText("Magic! The p(1-p) denominator cancels σ'(z) = p(1-p) completely, eliminating saturation!", "Fantastico! Il denominatore p(1-p) cancella esattamente σ'(z), evitando gradienti nulli per errori grandi.")),
                        DerivationOption("lr_s1_b", "\\nabla_w L = (\\sigma(z) - y)\\,\\sigma(z)(1-\\sigma(z))\\,x", isFormula = true, isCorrect = false, errorTag = "Failed to cancel p(1-p)", diagnosticFeedback = LText("You already have p(1-p) in the denominator of ∂L/∂p! Cancel it against ∂p/∂z = p(1-p).", "Il fattore p(1-p) si cancella col denominatore!")),
                        DerivationOption("lr_s1_c", "\\nabla_w L = \\frac{\\sigma(z) - y}{\\sigma(z)(1-\\sigma(z))}\\,x", isFormula = true, isCorrect = false, errorTag = "Inverted cancellation", diagnosticFeedback = LText("Remember ∂p/∂z is in the numerator, canceling the denominator.", "∂p/∂z sta al numeratore, cancellando il denominatore.")),
                        DerivationOption("lr_s1_d", "\\nabla_w L = (y - \\sigma(z))\\,x", isFormula = true, isCorrect = false, errorTag = "Wrong gradient sign", diagnosticFeedback = LText("Keep (σ(z) - y) for gradient descent w ← w - η∇L; (y - σ(z)) is for gradient ASCENT on log-likelihood.", "Per la discesa serve (σ(z) - y)."))
                    ),
                    hints = listOf(
                        LText("Cancel the common factor p(1-p) in numerator and denominator.", "Semplifica p(1-p) tra numeratore e denominatore."),
                        LText("You get ∂L/∂z = p - y = σ(z) - y.", "Rimane ∂L/∂z = σ(z) - y."),
                        LText("For z = w^T x + b, ∂z/∂w = x.", "Per z = w^T x + b vale ∂z/∂w = x."),
                        LText("Multiply ∂L/∂z by x.", "Moltiplica ∂L/∂z per x."),
                        LText("Answer: ∇_w L = (σ(w^T x + b) - y) x.", "Risposta: (σ(w^T x + b) - y) x.")
                    ),
                    ruleApplied = "Clean Cancellation",
                    highlightChangedTerm = "(\\sigma(w^T x + b) - y)\\,x",
                    resultLatex = "\\nabla_w L = (\\sigma(w^T x + b) - y)\\,x",
                    explanation = LText("This explains why Binary Cross-Entropy pairs naturally with Sigmoid: large mistakes keep large gradients proportional to |σ(z) - y|.", "Ecco perché Binary Cross-Entropy e Sigmoide formano una coppia naturale.")
                )
            )
        )
    )

    fun byId(id: String): GuidedDerivation? = allDerivations.firstOrNull { it.id == id }
}
