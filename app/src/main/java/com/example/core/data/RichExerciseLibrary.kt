package com.example.core.data

import com.example.core.localization.AppLanguage
import com.example.core.localization.LText
import kotlin.math.abs

enum class ExerciseCategory(val label: LText) {
    MATHEMATICAL(LText("Math", "Matematica")),
    CONCEPTUAL(LText("Theory", "Teoria")),
    VISUAL(LText("Visual", "Visivo")),
    PYTHON_NUMPY(LText("Python / NumPy", "Python / NumPy")),
    ML_APPLIED(LText("ML & AI", "ML e IA"))
}

enum class RichExerciseFormat {
    MULTIPLE_CHOICE,
    NUMERIC,
    MATRIX_2X2,
    NUMPY_WORKBOOK
}

data class RichExercise(
    val id: String,
    val title: LText,
    val lessonId: String?,
    val subject: LText,
    val category: ExerciseCategory,
    val format: RichExerciseFormat,
    val difficulty: Difficulty,
    val prompt: LText,
    val formula: String? = null,
    val options: List<LText> = emptyList(),
    val correctIndex: Int = 0,
    val numericAnswer: Double? = null,
    val tolerance: Double = 0.05,
    val matrixAnswer: List<Double>? = null, // row-major [c00, c01, c10, c11]
    val starterCode: String? = null,
    val expectedOutput: String? = null,
    val solutionCode: String? = null,
    val hints: List<LText> = emptyList(),
    val explanation: LText,
    val commonMistake: LText = LText("", ""),
    val isAiGenerated: Boolean = false
)

object ExerciseGrader {
    fun gradeNumeric(input: String, expected: Double, tolerance: Double): Boolean {
        val parsed = input.trim().replace(',', '.').toDoubleOrNull() ?: return false
        return parsed.isFinite() && abs(parsed - expected) <= tolerance
    }

    fun gradeMatrix2x2(inputs: List<String>, expected: List<Double>, tolerance: Double = 0.05): Boolean {
        if (inputs.size != 4 || expected.size != 4) return false
        return inputs.indices.all { i -> gradeNumeric(inputs[i], expected[i], tolerance) }
    }

    fun gradeOutputPrediction(input: String, expected: String): Boolean {
        fun norm(s: String) = s.trim().lowercase().replace(Regex("\\s+"), " ").replace(",", ", ")
        val a = norm(input)
        val b = norm(expected)
        if (a.isEmpty() || b.isEmpty()) return false
        return a == b || a.replace(" ", "") == b.replace(" ", "")
    }
}

val curatedRichExercises: List<RichExercise> = listOf(
    // ===== Linear Algebra & Matrix Multiplication =====
    RichExercise(
        id = "re_la_dot_1",
        title = LText("Dot Product Alignment", "Allineamento Prodotto Scalare"),
        lessonId = "la2_dot_product",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Compute the dot product of u = [2, -1, 4] and v = [3, 5, 1].", "Calcola il prodotto scalare tra u = [2, -1, 4] e v = [3, 5, 1]."),
        formula = "\\mathbf{u} \\cdot \\mathbf{v} = \\sum_i u_i v_i",
        numericAnswer = 5.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Multiply matching positions first.", "Moltiplica prima gli elementi corrispondenti."),
            LText("2×3 = 6, (-1)×5 = -5, 4×1 = 4.", "2×3 = 6, (-1)×5 = -5, 4×1 = 4."),
            LText("Add all three products: 6 + (-5) + 4.", "Somma i tre risultati: 6 - 5 + 4.")
        ),
        explanation = LText("2·3 + (-1)·5 + 4·1 = 6 - 5 + 4 = 5. Positive value means the vectors point broadly the same direction.", "2·3 + (-1)·5 + 4·1 = 5. Valore positivo = direzione simile."),
        commonMistake = LText("Forgetting the minus sign on (-1)·5.", "Dimenticare il segno meno in (-1)·5.")
    ),
    RichExercise(
        id = "re_la_shape_1",
        title = LText("Matrix Product Shape", "Dimensione Prodotto Matriciale"),
        lessonId = "lad_matmul_shapes",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.CONCEPTUAL,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("A batch matrix X has shape (32, 128) and weights W have shape (128, 10). What is the shape of X @ W?", "Il batch X ha shape (32, 128) e i pesi W hanno shape (128, 10). Qual è la shape di X @ W?"),
        formula = "(m \\times n)(n \\times p) = (m \\times p)",
        options = listOf(LText("(32, 10)", "(32, 10)"), LText("(128, 128)", "(128, 128)"), LText("(10, 32)", "(10, 32)")),
        correctIndex = 0,
        hints = listOf(
            LText("Check that the inner numbers match: 128 == 128.", "Verifica che i numeri interni coincidano: 128 == 128."),
            LText("Keep the outer numbers in the same order.", "Mantieni i numeri esterni nello stesso ordine.")
        ),
        explanation = LText("Inner dimensions (128) match and collapse, leaving outer dimensions (32, 10).", "Le dimensioni interne (128) si elidono, lasciando (32, 10).")
    ),
    RichExercise(
        id = "re_la_mat2x2_1",
        title = LText("2×2 Matrix Multiply", "Moltiplicazione Matrici 2×2"),
        lessonId = "lad_matmul_rowcol",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.MATRIX_2X2,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Compute every entry of C = A × B where A = [[1, 2], [3, 4]] and B = [[1, 2], [3, 4]].", "Calcola ogni elemento di C = A × B con A = [[1, 2], [3, 4]] e B = [[1, 2], [3, 4]]."),
        formula = "C = \\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}",
        matrixAnswer = listOf(7.0, 10.0, 15.0, 22.0),
        hints = listOf(
            LText("Each entry C_ij is row i of A dotted with column j of B.", "Ogni C_ij è riga i di A · colonna j di B."),
            LText("C₁₁ = 1·1 + 2·3 = 7.", "C₁₁ = 1·1 + 2·3 = 7.")
        ),
        explanation = LText("C₁₁=1·1+2·3=7, C₁₂=1·2+2·4=10, C₂₁=3·1+4·3=15, C₂₂=3·2+4·4=22.", "C₁₁=7, C₁₂=10, C₂₁=15, C₂₂=22."),
        commonMistake = LText("Multiplying cell-by-cell gives [[1,4],[9,16]], which is NOT matrix multiplication.", "Moltiplicare cella per cella dà [[1,4],[9,16]], che è sbagliato.")
    ),
    RichExercise(
        id = "re_la_mat2x2_2",
        title = LText("Transform Matrix Multiply", "Prodotto di Trasformazione"),
        lessonId = "lad_matmul_rowcol",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.MATRIX_2X2,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Compute C = [[2, 0], [1, 3]] × [[1, 4], [0, 2]].", "Calcola C = [[2, 0], [1, 3]] × [[1, 4], [0, 2]]."),
        matrixAnswer = listOf(2.0, 8.0, 1.0, 10.0),
        hints = listOf(
            LText("Row 1 is [2, 0] — it simply doubles row 1 of B!", "La riga 1 [2, 0] raddoppia la riga 1 di B!"),
            LText("C₂₁ = 1·1 + 3·0 = 1, C₂₂ = 1·4 + 3·2 = 10.", "C₂₁ = 1, C₂₂ = 10.")
        ),
        explanation = LText("C₁₁=2, C₁₂=8, C₂₁=1, C₂₂=10.", "C₁₁=2, C₁₂=8, C₂₁=1, C₂₂=10.")
    ),
    RichExercise(
        id = "re_la_det_1",
        title = LText("2×2 Determinant", "Determinante 2×2"),
        lessonId = "lad_determinant",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Find det(A) for A = [[4, 2], [3, 5]].", "Trova det(A) per A = [[4, 2], [3, 5]]."),
        formula = "\\det\\begin{bmatrix} 4 & 2 \\\\ 3 & 5 \\end{bmatrix} = ad - bc",
        numericAnswer = 14.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Multiply the main diagonal: 4 × 5.", "Moltiplica la diagonale principale: 4 × 5."),
            LText("Subtract the anti-diagonal: 2 × 3.", "Sottrai la diagonale secondaria: 2 × 3.")
        ),
        explanation = LText("4·5 - 2·3 = 20 - 6 = 14. This matrix expands 2D areas by 14×.", "20 - 6 = 14: espande le aree di 14×.")
    ),
    RichExercise(
        id = "re_la_cos_1",
        title = LText("Orthogonal Cosine Similarity", "Similarità Coseno Ortogonale"),
        lessonId = "lad_cosine_sim",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.VISUAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("What is the cosine similarity between u = [3, 0] and v = [0, 5]?", "Quanto vale la similarità coseno tra u = [3, 0] e v = [0, 5]?"),
        formula = "\\cos(\\theta) = \\frac{\\mathbf{u} \\cdot \\mathbf{v}}{\\|\\mathbf{u}\\|\\,\\|\\mathbf{v}\\|}",
        numericAnswer = 0.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Visualize the two arrows: East and North form a 90° angle.", "Visualizza i due vettori: Est e Nord formano 90°."),
            LText("u · v = 3·0 + 0·5 = 0.", "u · v = 0.")
        ),
        explanation = LText("Perpendicular vectors always have dot product 0 and cosine similarity 0.", "Vettori perpendicolari hanno sempre similarità coseno 0.")
    ),
    RichExercise(
        id = "re_la_eigen_1",
        title = LText("Spot the Eigenvalue", "Trova l'Autovalore"),
        lessonId = "lad_eigen_deep",
        subject = LText("Linear Algebra", "Algebra Lineare"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.ADVANCED,
        prompt = LText("Matrix A = [[3, 1], [1, 3]] has eigenvector v = [1, 1]. What is its eigenvalue λ?", "La matrice A = [[3, 1], [1, 3]] ha autovettore v = [1, 1]. Qual è l'autovalore λ?"),
        formula = "A\\mathbf{v} = \\lambda\\mathbf{v}",
        numericAnswer = 4.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Compute A @ [1, 1].", "Calcola A @ [1, 1]."),
            LText("First entry: 3·1 + 1·1 = 4.", "Prima voce: 3 + 1 = 4.")
        ),
        explanation = LText("A @ [1, 1] = [4, 4] = 4 · [1, 1], so λ = 4.", "A @ [1, 1] = [4, 4], quindi λ = 4.")
    ),

    // ===== Calculus & Optimization =====
    RichExercise(
        id = "re_calc_pow_1",
        title = LText("Derivative at a Point", "Derivata in un Punto"),
        lessonId = "csd_deriv_rules",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("For f(x) = 3x² - 4x + 5, compute the slope f'(2).", "Per f(x) = 3x² - 4x + 5, calcola la pendenza f'(2)."),
        numericAnswer = 8.0,
        tolerance = 0.01,
        hints = listOf(
            LText("First find f'(x) using the power rule.", "Trova prima f'(x)."),
            LText("f'(x) = 6x - 4.", "f'(x) = 6x - 4."),
            LText("Plug in x = 2: 6(2) - 4.", "Sostituisci x = 2.")
        ),
        explanation = LText("f'(x) = 6x - 4, so f'(2) = 12 - 4 = 8.", "f'(2) = 6(2) - 4 = 8.")
    ),
    RichExercise(
        id = "re_calc_chain_1",
        title = LText("Chain Rule Numerical Value", "Regola della Catena Numerica"),
        lessonId = "csd_chain_rule",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("If y = (2x + 1)², evaluate dy/dx at x = 1.", "Se y = (2x + 1)², calcola dy/dx in x = 1."),
        formula = "\\frac{dy}{dx} = \\frac{dy}{du} \\cdot \\frac{du}{dx}",
        numericAnswer = 12.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Let u = 2x + 1, so y = u².", "Poni u = 2x + 1, quindi y = u²."),
            LText("dy/dx = 2u · 2 = 4(2x + 1).", "dy/dx = 4(2x + 1).")
        ),
        explanation = LText("At x = 1, u = 3, so dy/dx = 2(3)·2 = 12.", "Con x = 1, u = 3, quindi 2·3·2 = 12."),
        commonMistake = LText("Forgetting the inner derivative 2 gives 6 instead of 12.", "Dimenticare il 2 interno porta a 6 invece di 12.")
    ),
    RichExercise(
        id = "re_calc_gd_1",
        title = LText("One Gradient Descent Step", "Un Passo di Discesa del Gradiente"),
        lessonId = "csd_gradient",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Starting at w = 5 with gradient g = 4 and learning rate α = 0.25, what is the updated weight w_new?", "Partendo da w = 5 con gradiente g = 4 e learning rate α = 0.25, quanto vale w_new?"),
        formula = "w_{\\text{new}} = w - \\alpha g",
        numericAnswer = 4.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Subtract α × g from w.", "Sottrai α × g da w."),
            LText("0.25 × 4 = 1.0.", "0.25 × 4 = 1.0.")
        ),
        explanation = LText("w_new = 5 - 0.25×4 = 5 - 1 = 4.0.", "w_new = 5 - 1 = 4.0.")
    ),
    RichExercise(
        id = "re_calc_partial_1",
        title = LText("Partial Derivative ∂f/∂x", "Derivata Parziale ∂f/∂x"),
        lessonId = "csd_partials",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Given f(x, y) = x² + 3xy + 5y², find ∂f/∂x at (x, y) = (2, 1).", "Data f(x, y) = x² + 3xy + 5y², calcola ∂f/∂x in (2, 1)."),
        numericAnswer = 7.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Treat y as a constant! The 5y² term disappears.", "Tratta y come costante!"),
            LText("∂f/∂x = 2x + 3y.", "∂f/∂x = 2x + 3y.")
        ),
        explanation = LText("2(2) + 3(1) = 4 + 3 = 7.", "2(2) + 3(1) = 7.")
    ),

    // ===== Statistics & Probability =====
    RichExercise(
        id = "re_stat_std_1",
        title = LText("Standard Deviation Check", "Calcolo Deviazione Standard"),
        lessonId = "csd_variance_std",
        subject = LText("Statistics", "Statistica"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Compute the population standard deviation σ of [2, 4, 4, 4, 5, 5, 7, 9] (mean = 5).", "Calcola la deviazione standard σ di [2, 4, 4, 4, 5, 5, 7, 9] (media = 5)."),
        numericAnswer = 2.0,
        tolerance = 0.02,
        hints = listOf(
            LText("Sum squared deviations from 5: 9+1+1+1+0+0+4+16 = 32.", "Somma scarti quadratici: 32."),
            LText("Variance = 32 / 8 = 4. Now take √4.", "Varianza = 4, ora fai √4.")
        ),
        explanation = LText("Variance is 4, so σ = √4 = 2.0.", "Varianza = 4, quindi σ = 2.0.")
    ),
    RichExercise(
        id = "re_stat_z_1",
        title = LText("Z-Score Standardization", "Standardizzazione Z-Score"),
        lessonId = "csd_normal_dist",
        subject = LText("Statistics", "Statistica"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("A test has mean μ = 70 and std σ = 10. What is the Z-score of x = 85?", "Un test ha media μ = 70 e std σ = 10. Qual è lo Z-score di x = 85?"),
        formula = "z = \\frac{x - \\mu}{\\sigma}",
        numericAnswer = 1.5,
        tolerance = 0.01,
        hints = listOf(LText("(85 - 70) / 10.", "(85 - 70) / 10.")),
        explanation = LText("85 sits 1.5 standard deviations above the mean.", "85 è a +1,5 deviazioni standard sopra la media.")
    ),
    RichExercise(
        id = "re_stat_corr_1",
        title = LText("Zero Correlation Trap", "Trappola Correlazione Zero"),
        lessonId = "csd_correlation",
        subject = LText("Statistics", "Statistica"),
        category = ExerciseCategory.CONCEPTUAL,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Suppose y = x² sampled symmetrically on [-3, 3]. What does Pearson r tell us?", "Se y = x² è campionata simmetricamente su [-3, 3], cosa indica r di Pearson?"),
        options = listOf(
            LText("r ≈ 0, even though y depends perfectly on x (nonlinearly)", "r ≈ 0, anche se y dipende esattamente da x (non lineare)"),
            LText("r = +1.0 because y is strictly deterministic", "r = +1.0 perché è deterministica"),
            LText("r = -1.0", "r = -1.0")
        ),
        correctIndex = 0,
        hints = listOf(LText("Pearson r only measures STRAIGHT-line trends.", "r misura solo relazioni lineari.")),
        explanation = LText("Symmetric U-shapes have zero linear correlation despite being perfectly related.", "Una curva a U simmetrica ha correlazione lineare nulla.")
    ),

    // ===== Machine Learning & Modern AI =====
    RichExercise(
        id = "re_ml_prec_1",
        title = LText("Precision Calculation", "Calcolo della Precision"),
        lessonId = "mld_eval_metrics",
        subject = LText("Machine Learning", "Machine Learning"),
        category = ExerciseCategory.ML_APPLIED,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("A spam filter flags TP = 18 spam emails and FP = 2 normal emails (FN = 6). Compute Precision.", "Un filtro antispam ha TP = 18, FP = 2, FN = 6. Calcola la Precision."),
        formula = "P = \\frac{TP}{TP + FP}",
        numericAnswer = 0.9,
        tolerance = 0.01,
        hints = listOf(LText("Precision divides true positives by all predicted positives (TP + FP).", "TP / (TP + FP).")),
        explanation = LText("18 / (18 + 2) = 18 / 20 = 0.90 (90% of flagged emails were truly spam).", "18 / 20 = 0.90.")
    ),
    RichExercise(
        id = "re_ml_rec_1",
        title = LText("Recall Calculation", "Calcolo della Recall"),
        lessonId = "mld_eval_metrics",
        subject = LText("Machine Learning", "Machine Learning"),
        category = ExerciseCategory.ML_APPLIED,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("With the same counts (TP = 18, FP = 2, FN = 6), compute Recall.", "Con TP = 18, FP = 2, FN = 6, calcola la Recall."),
        formula = "R = \\frac{TP}{TP + FN}",
        numericAnswer = 0.75,
        tolerance = 0.01,
        hints = listOf(LText("Divide TP by all actual positives (TP + FN).", "TP / (TP + FN).")),
        explanation = LText("18 / (18 + 6) = 18 / 24 = 0.75 (75% of real spam caught).", "18 / 24 = 0.75.")
    ),
    RichExercise(
        id = "re_ml_overfit_1",
        title = LText("Diagnose Overfitting", "Diagnostica l'Overfitting"),
        lessonId = "mld_overfitting",
        subject = LText("Machine Learning", "Machine Learning"),
        category = ExerciseCategory.ML_APPLIED,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Your model achieves 99% training accuracy but only 62% validation accuracy. Best diagnosis?", "Il modello fa 99% sul training ma solo 62% sulla validazione. Diagnosi migliore?"),
        options = listOf(
            LText("Overfitting (high variance) — simplify model, add data or regularization", "Overfitting (alta varianza) — semplifica, aggiungi dati o regolarizzazione"),
            LText("Underfitting (high bias) — make the model much bigger", "Underfitting (alto bias) — rendi il modello molto più grande"),
            LText("Perfect generalization", "Generalizzazione perfetta")
        ),
        correctIndex = 0,
        hints = listOf(LText("A giant gap between train and validation scores means memorization.", "Un grande divario indica memorizzazione.")),
        explanation = LText("The model memorized noise in the training set rather than learning generalizable patterns.", "Il modello ha memorizzato il rumore del training.")
    ),
    RichExercise(
        id = "re_ml_gini_1",
        title = LText("Gini Impurity", "Impurità di Gini"),
        lessonId = "mld_trees",
        subject = LText("Machine Learning", "Machine Learning"),
        category = ExerciseCategory.ML_APPLIED,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("A tree node has class probabilities p = [0.8, 0.2]. Compute its Gini impurity.", "Un nodo ha probabilità p = [0.8, 0.2]. Calcola l'impurità di Gini."),
        formula = "Gini = 1 - (0.8^2 + 0.2^2)",
        numericAnswer = 0.32,
        tolerance = 0.01,
        hints = listOf(LText("0.8² = 0.64 and 0.2² = 0.04.", "0.64 + 0.04 = 0.68.")),
        explanation = LText("1 - (0.64 + 0.04) = 0.32. Lower than the 0.50 maximum of a 50/50 split.", "1 - 0.68 = 0.32.")
    ),
    RichExercise(
        id = "re_ml_attn_1",
        title = LText("Attention Scaling Purpose", "Scopo dello Scaling nell'Attenzione"),
        lessonId = "mld_attention_qkv",
        subject = LText("Modern AI", "IA Moderna"),
        category = ExerciseCategory.CONCEPTUAL,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Why do Transformers divide Q·Kᵀ by √d_k before softmax?", "Perché i Transformer dividono Q·Kᵀ per √d_k prima del softmax?"),
        options = listOf(
            LText("To keep dot products from growing too large and saturating softmax gradients", "Per evitare che i prodotti scalari saturino il softmax annullando i gradienti"),
            LText("To double the embedding dimension", "Per raddoppiare la dimensione degli embedding"),
            LText("To convert matrices into integers", "Per convertire in numeri interi")
        ),
        correctIndex = 0,
        hints = listOf(LText("Large inputs push softmax close to a hard 0/1 one-hot spike.", "Input grandi spingono softmax verso 0/1 netti.")),
        explanation = LText("Dividing by √d_k stabilizes score variance around 1 so gradients stay healthy during training.", "Dividere per √d_k stabilizza la varianza mantenendo gradienti utili.")
    ),

    // ===== Python / NumPy Workbook Exercises (NOT executed in app!) =====
    RichExercise(
        id = "re_np_shape_1",
        title = LText("NumPy Output Shape", "Shape di Output NumPy"),
        lessonId = "mld_numpy_vec",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.BEGINNER,
        prompt = LText(
            "Predict the printed output when you run this snippet on your computer.",
            "Prevedi l'output stampato quando esegui questo snippet sul tuo computer."
        ),
        starterCode = "import numpy as np\nX = np.ones((5, 3))\nW = np.zeros((3, 2))\nprint((X @ W).shape)",
        expectedOutput = "(5, 2)",
        solutionCode = "# Matrix multiplication (5, 3) @ (3, 2) -> (5, 2)\nprint((X @ W).shape)  # (5, 2)",
        hints = listOf(
            LText("The inner dimension is 3.", "La dimensione interna è 3."),
            LText("Outer dimensions are 5 and 2.", "Le dimensioni esterne sono 5 e 2.")
        ),
        explanation = LText("The @ operator multiplies (5, 3) and (3, 2), outputting shape (5, 2).", "L'operatore @ moltiplica (5, 3) e (3, 2), dando shape (5, 2)."),
        commonMistake = LText("Using X * W raises a ValueError because shapes (5,3) and (3,2) don't broadcast.", "Usare X * W genera ValueError.")
    ),
    RichExercise(
        id = "re_np_bcast_1",
        title = LText("NumPy Broadcasting Result", "Risultato Broadcasting NumPy"),
        lessonId = "mld_numpy_vec",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.BEGINNER,
        prompt = LText(
            "What exact array is printed by running this bias addition in Python?",
            "Quale array esatto viene stampato eseguendo questa somma col bias?"
        ),
        starterCode = "import numpy as np\nX = np.array([[1, 2], [3, 4]])\nb = np.array([10, 20])\nprint((X + b)[1])",
        expectedOutput = "[13 24]",
        solutionCode = "# Row 1 is [3, 4] + [10, 20] = [13, 24]\nprint((X + b)[1])",
        hints = listOf(
            LText("Index [1] selects the second row (0-based indexing).", "L'indice [1] seleziona la seconda riga."),
            LText("Add [10, 20] element-wise to [3, 4].", "Somma [10, 20] a [3, 4].")
        ),
        explanation = LText("Broadcasting adds b to every row; row 1 becomes [3+10, 4+20] = [13 24].", "Il broadcasting somma b ad ogni riga: [3+10, 4+20] = [13 24].")
    ),
    RichExercise(
        id = "re_np_dot_1",
        title = LText("NumPy Dot Product", "Prodotto Scalare NumPy"),
        lessonId = "la2_dot_product",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.BEGINNER,
        prompt = LText(
            "Predict the printed integer output of this NumPy dot product.",
            "Prevedi l'output intero stampato da questo prodotto scalare NumPy."
        ),
        starterCode = "import numpy as np\na = np.array([2, 3, 4])\nb = np.array([5, 0, -1])\nprint(np.dot(a, b))",
        expectedOutput = "6",
        solutionCode = "# 2*5 + 3*0 + 4*(-1) = 10 + 0 - 4 = 6\nprint(np.dot(a, b))",
        hints = listOf(LText("Compute 2*5 + 3*0 + 4*(-1).", "Calcola 2*5 + 3*0 + 4*(-1).")),
        explanation = LText("10 + 0 - 4 = 6.", "10 + 0 - 4 = 6.")
    ),
    RichExercise(
        id = "re_np_mean_1",
        title = LText("NumPy Axis Mean", "Media per Asse in NumPy"),
        lessonId = "csd_variance_std",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText(
            "Predict the output shape of X.mean(axis=0) for a dataset with 100 rows and 4 columns.",
            "Prevedi la shape di X.mean(axis=0) per un dataset con 100 righe e 4 colonne."
        ),
        starterCode = "import numpy as np\nX = np.random.randn(100, 4)\nprint(X.mean(axis=0).shape)",
        expectedOutput = "(4,)",
        solutionCode = "# axis=0 collapses rows -> one mean per column\nprint(X.mean(axis=0).shape)  # (4,)",
        hints = listOf(LText("axis=0 collapses the row dimension (100).", "axis=0 comprime le righe (100).")),
        explanation = LText("Computing column means collapses axis 0, leaving 1 mean per feature: shape (4,).", "Si ottiene 1 media per ciascuna delle 4 colonne: (4,).")
    ),

    // ===== Foundations, Algebra, Calculus, Stats & Python Expanded =====
    RichExercise(
        id = "re_fd_linear_eq_1",
        title = LText("Solve Linear Equation", "Risolvi Equazione Lineare"),
        lessonId = "f7_linear_equations",
        subject = LText("Foundations", "Fondamenti"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Solve for x: 4x - 7 = 2x + 5", "Trova x: 4x - 7 = 2x + 5"),
        formula = "4x - 7 = 2x + 5",
        numericAnswer = 6.0,
        tolerance = 0.01,
        hints = listOf(
            LText("Subtract 2x from both sides.", "Sottrai 2x da entrambi i lati."),
            LText("2x = 12 → divide by 2.", "2x = 12 → dividi per 2.")
        ),
        explanation = LText("2x = 12 gives x = 6. Check: 4(6)-7=17 and 2(6)+5=17.", "2x = 12 quindi x = 6.")
    ),
    RichExercise(
        id = "re_fd_ineq_1",
        title = LText("Negative Inequality Flip", "Cambio Verso Disequazione"),
        lessonId = "f8_inequalities",
        subject = LText("Foundations", "Fondamenti"),
        category = ExerciseCategory.CONCEPTUAL,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Which interval solves -3x + 6 ≤ 0?", "Quale intervallo risolve -3x + 6 ≤ 0?"),
        options = listOf(LText("x ≥ 2", "x ≥ 2"), LText("x ≤ 2", "x ≤ 2"), LText("x ≥ -2", "x ≥ -2")),
        correctIndex = 0,
        hints = listOf(LText("-3x ≤ -6, then divide by -3 and flip ≤ to ≥!", "-3x ≤ -6, poi dividi per -3 invertendo il verso!")),
        explanation = LText("Dividing by negative -3 flips the inequality sign, yielding x ≥ 2.", "Dividendo per -3 il segno si inverte in x ≥ 2.")
    ),
    RichExercise(
        id = "re_fd_dist_1",
        title = LText("2D Euclidean Distance", "Distanza Euclidea 2D"),
        lessonId = "f11_coordinate_distance",
        subject = LText("Foundations", "Fondamenti"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Compute the straight-line distance between points (1, 2) and (7, 10).", "Calcola la distanza euclidea tra i punti (1, 2) e (7, 10)."),
        formula = "d = \\sqrt{(x_2-x_1)^2 + (y_2-y_1)^2}",
        numericAnswer = 10.0,
        tolerance = 0.01,
        hints = listOf(LText("Δx = 6 and Δy = 8.", "Δx = 6 e Δy = 8.")),
        explanation = LText("√(6² + 8²) = √(36 + 64) = √100 = 10.", "√(6² + 8²) = 10.")
    ),
    RichExercise(
        id = "re_calc_sig_1",
        title = LText("Peak Sigmoid Slope", "Pendenza Massima Sigmoide"),
        lessonId = "c4_exp_log_deriv",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Compute the exact derivative σ'(0) of the sigmoid function at z = 0.", "Calcola la derivata esatta σ'(0) della sigmoide in z = 0."),
        formula = "\\sigma'(z) = \\sigma(z)(1 - \\sigma(z))",
        numericAnswer = 0.25,
        tolerance = 0.005,
        hints = listOf(LText("At z = 0, σ(0) = 0.5.", "In z = 0, σ(0) = 0,5.")),
        explanation = LText("σ'(0) = 0.5 × (1 - 0.5) = 0.25.", "σ'(0) = 0,5 × 0,5 = 0,25.")
    ),
    RichExercise(
        id = "re_calc_adam_1",
        title = LText("Adam Optimizer Components", "Componenti di Adam"),
        lessonId = "c11_momentum_adam",
        subject = LText("Calculus", "Calcolo"),
        category = ExerciseCategory.CONCEPTUAL,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Why does Adam scale updates by 1 / (√v_t + ε)?", "Perché Adam divide l'aggiornamento per (√v_t + ε)?"),
        options = listOf(
            LText("To adapt step sizes per parameter based on gradient magnitude history", "Per adattare il passo di ogni peso in base alla storia dei gradienti"),
            LText("To erase all training gradients after 1 step", "Per azzerare tutti i gradienti dopo 1 passo"),
            LText("To remove the learning rate hyperparameter completely", "Per eliminare il learning rate")
        ),
        correctIndex = 0,
        hints = listOf(LText("Think about RMSProp adapting step size per weight.", "Pensa a RMSProp che adatta il passo per ogni peso.")),
        explanation = LText("Tracking the squared gradient EMA v_t shrinks oversized steps on steep weights and stabilizes flat ones.", "v_t regola automaticamente la scala del passo su ogni parametro.")
    ),
    RichExercise(
        id = "re_stat_cond_1",
        title = LText("Conditional Probability", "Probabilità Condizionata"),
        lessonId = "s4_cond_prob",
        subject = LText("Statistics", "Statistica"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("In a dataset, 40% of days are cloudy and 10% are both cloudy and rainy. Compute P(Rain | Cloudy).", "Il 40% dei giorni è nuvoloso e il 10% è nuvoloso e piovoso. Calcola P(Pioggia | Nuvoloso)."),
        formula = "P(A\\mid B) = \\frac{P(A\\cap B)}{P(B)}",
        numericAnswer = 0.25,
        tolerance = 0.01,
        hints = listOf(LText("Divide 0.10 by 0.40.", "Dividi 0,10 per 0,40.")),
        explanation = LText("0.10 / 0.40 = 0.25 (25%).", "0,10 / 0,40 = 0,25.")
    ),
    RichExercise(
        id = "re_stat_var_scale_1",
        title = LText("Variance Scaling Rule", "Scala della Varianza"),
        lessonId = "s6_expectation_var",
        subject = LText("Statistics", "Statistica"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("If random variable X has Var(X) = 3, what is Var(2X + 5)?", "Se Var(X) = 3, quanto vale Var(2X + 5)?"),
        formula = "\\text{Var}(aX + b) = a^2 \\text{Var}(X)",
        numericAnswer = 12.0,
        tolerance = 0.01,
        hints = listOf(LText("Shifting by +5 leaves spread unchanged; scaling by 2 multiplies variance by 2².", "Aggiungere 5 non cambia la varianza; 2 moltiplica per 2².")),
        explanation = LText("2² × 3 = 4 × 3 = 12.", "4 × 3 = 12.")
    ),
    RichExercise(
        id = "re_ml_lora_1",
        title = LText("LoRA Parameter Savings", "Risparmio Parametri LoRA"),
        lessonId = "lad_low_rank",
        subject = LText("Modern AI", "IA Moderna"),
        category = ExerciseCategory.MATHEMATICAL,
        format = RichExerciseFormat.NUMERIC,
        difficulty = Difficulty.ADVANCED,
        prompt = LText("Instead of updating a 500×500 dense matrix, LoRA trains B(500×4) + A(4×500). How many trainable parameters are in B + A?", "Invece di aggiornare una matrice 500×500, LoRA addestra B(500×4) + A(4×500). Quanti parametri totali ha B + A?"),
        numericAnswer = 4000.0,
        tolerance = 1.0,
        hints = listOf(LText("2 × (500 × 4).", "2 × (500 × 4).")),
        explanation = LText("2,000 + 2,000 = 4,000 vs 250,000 full parameters!", "4.000 parametri contro 250.000!")
    ),
    RichExercise(
        id = "re_ml_leakage_1",
        title = LText("Preventing Data Leakage", "Prevenire Data Leakage"),
        lessonId = "py4_data_pipelines",
        subject = LText("Machine Learning", "Machine Learning"),
        category = ExerciseCategory.ML_APPLIED,
        format = RichExerciseFormat.MULTIPLE_CHOICE,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Which code snippet avoids data leakage during standardization?", "Quale flusso evita il data leakage nella standardizzazione?"),
        options = listOf(
            LText("Fit μ, σ on X_train only, then transform X_train and X_test using them", "Calcola μ, σ solo su X_train, poi trasforma X_train e X_test con quelli"),
            LText("Fit μ, σ on all X together, then split train/test", "Calcola μ, σ su tutto X, poi dividi train/test"),
            LText("Fit a separate μ, σ on X_test alone", "Calcola μ, σ separati su X_test")
        ),
        correctIndex = 0,
        hints = listOf(LText("Test statistics must NEVER influence training.", "Le statistiche del test non devono mai influenzare il training.")),
        explanation = LText("Only training statistics may be estimated during fitting; validation/test reuse them.", "Solo il training può stimare μ e σ.")
    ),
    RichExercise(
        id = "re_np_slice_1",
        title = LText("Python Slice Indexing", "Slicing in Python"),
        lessonId = "py1_lists_funcs",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("What does this Python slice print?", "Cosa stampa questo slicing Python?"),
        starterCode = "xs = [10, 20, 30, 40, 50]\nprint(xs[1:4])",
        expectedOutput = "[20, 30, 40]",
        solutionCode = "# Indices 1, 2, 3 (stop index 4 excluded)\nprint(xs[1:4])  # [20, 30, 40]",
        hints = listOf(LText("0-based indexing: index 1 is 20, index 4 is excluded.", "Indicizzazione da 0: indice 1 è 20, indice 4 è escluso.")),
        explanation = LText("Slices [start:stop] include start and exclude stop: [20, 30, 40].", "Lo slicing esclude l'estremo finale: [20, 30, 40].")
    ),
    RichExercise(
        id = "re_np_relu_1",
        title = LText("Vectorized ReLU Output", "Output ReLU Vettoriale"),
        lessonId = "py3_numpy_linalg",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.BEGINNER,
        prompt = LText("Predict the printed NumPy array output of vectorized ReLU.", "Prevedi l'array NumPy stampato dalla ReLU vettoriale."),
        starterCode = "import numpy as np\nz = np.array([-3, 0, 4])\nprint(np.maximum(0, z))",
        expectedOutput = "[0 0 4]",
        solutionCode = "print(np.maximum(0, z))  # [0 0 4]",
        hints = listOf(LText("Negative entries clamp to 0; positives pass unchanged.", "I negativi diventano 0; i positivi restano uguali.")),
        explanation = LText("np.maximum compares 0 element-wise, returning [0 0 4].", "np.maximum restituisce [0 0 4].")
    ),
    RichExercise(
        id = "re_np_sum_ax1",
        title = LText("NumPy Row Sums (axis=1)", "Somma per Righe (axis=1)"),
        lessonId = "py2_numpy_arrays",
        subject = LText("Python / NumPy", "Python / NumPy"),
        category = ExerciseCategory.PYTHON_NUMPY,
        format = RichExerciseFormat.NUMPY_WORKBOOK,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = LText("Predict what M.sum(axis=1) prints.", "Prevedi cosa stampa M.sum(axis=1)."),
        starterCode = "import numpy as np\nM = np.array([[1, 2, 3], [4, 5, 6]])\nprint(M.sum(axis=1))",
        expectedOutput = "[6 15]",
        solutionCode = "# axis=1 sums across columns per row\nprint(M.sum(axis=1))  # [6 15]",
        hints = listOf(LText("axis=1 collapses columns -> 1 sum per row.", "axis=1 somma lungo le colonne dando 1 totale per riga.")),
        explanation = LText("Row 0 sums 1+2+3 = 6; Row 1 sums 4+5+6 = 15 → [6 15].", "Riga 0: 6; Riga 1: 15 → [6 15].")
    )
)

/** Combines curated rich exercises + legacy allExercises adapted seamlessly. */
fun allRichExercises(generated: List<RichExercise> = emptyList()): List<RichExercise> {
    val legacyAdapted = allExercises.map { ex ->
        RichExercise(
            id = ex.id,
            title = LText(ex.subject.en + " Check", "Verifica " + ex.subject.it),
            lessonId = null,
            subject = ex.subject,
            category = if (ex.kind == ExerciseKind.NUMERIC) ExerciseCategory.MATHEMATICAL else ExerciseCategory.CONCEPTUAL,
            format = if (ex.kind == ExerciseKind.NUMERIC) RichExerciseFormat.NUMERIC else RichExerciseFormat.MULTIPLE_CHOICE,
            difficulty = ex.difficulty,
            prompt = ex.question,
            options = ex.options,
            correctIndex = ex.correctIndex,
            numericAnswer = ex.numericAnswer,
            tolerance = ex.tolerance,
            hints = listOf(ex.hint),
            explanation = ex.explanation
        )
    }
    return curatedRichExercises + generated + legacyAdapted
}

fun parseStoredGeneratedExercise(entityId: String, payloadJson: String, subject: String, lang: AppLanguage): RichExercise? {
    val parsed = com.example.core.ai.ContentGenerationPipeline.parseSingleExercise(payloadJson).getOrNull() ?: return null
    val diff = Difficulty.entries.firstOrNull { it.name == parsed.difficulty } ?: Difficulty.BEGINNER
    val format = when (parsed.kind) {
        "NUMERIC" -> RichExerciseFormat.NUMERIC
        "NUMPY_WORKBOOK" -> RichExerciseFormat.NUMPY_WORKBOOK
        else -> RichExerciseFormat.MULTIPLE_CHOICE
    }
    val category = when (format) {
        RichExerciseFormat.NUMPY_WORKBOOK -> ExerciseCategory.PYTHON_NUMPY
        RichExerciseFormat.NUMERIC -> ExerciseCategory.MATHEMATICAL
        else -> ExerciseCategory.CONCEPTUAL
    }
    return RichExercise(
        id = entityId,
        title = LText(parsed.title, parsed.title),
        lessonId = null,
        subject = LText(subject, subject),
        category = category,
        format = format,
        difficulty = diff,
        prompt = LText(parsed.prompt, parsed.prompt),
        options = parsed.options.map { LText(it, it) },
        correctIndex = parsed.correctIndex,
        numericAnswer = parsed.numericAnswer,
        tolerance = parsed.tolerance,
        starterCode = parsed.starterCode,
        expectedOutput = parsed.expectedOutput,
        solutionCode = parsed.solutionCode,
        hints = parsed.hints.map { LText(it, it) },
        explanation = LText(parsed.explanation, parsed.explanation),
        commonMistake = LText(parsed.commonMistake, parsed.commonMistake),
        isAiGenerated = true
    )
}
