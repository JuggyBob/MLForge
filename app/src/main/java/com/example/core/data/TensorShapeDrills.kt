package com.example.core.data

import com.example.core.localization.LText

enum class ShapeDrillTier(val label: LText) {
    FOUNDATIONAL(LText("Tier 1 · Foundations", "Livello 1 · Basi")),
    INTERMEDIATE(LText("Tier 2 · Matmul & Batch", "Livello 2 · Matmul e Batch")),
    ADVANCED(LText("Tier 3 · Conv & Attention", "Livello 3 · Conv e Attention")),
    INTEGRATED_ML(LText("Tier 4 · Params & Models", "Livello 4 · Parametri e Modelli"))
}

data class ShapeVisualSpec(
    val leftName: String,
    val leftShape: List<String>,
    val operationSymbol: String,
    val rightName: String? = null,
    val rightShape: List<String>? = null,
    val resultPattern: String
)

data class TensorShapeDrill(
    val id: String,
    val tier: ShapeDrillTier,
    val topicId: String,
    val title: LText,
    val prompt: LText,
    val codeExpression: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: LText,
    val formulaHint: String,
    val visual: ShapeVisualSpec,
    val relatedLessonId: String
)

object TensorShapeDrillsCatalog {

    val allDrills: List<TensorShapeDrill> = listOf(
        // --- Tier 1: Foundational (6) ---
        TensorShapeDrill(
            id = "ts01",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("Reshape Inferred Dimension", "Reshape con Dimensione Dedotta"),
            prompt = LText(
                "What shape does `x.reshape(3, -1)` produce for an array of length 12?",
                "Che shape produce `x.reshape(3, -1)` per un array di 12 elementi?"
            ),
            codeExpression = "x = np.arange(12)  # (12,)\ny = x.reshape(3, -1)",
            options = listOf("(3, 4)", "(3, 12)", "(4, 3)", "(3, -1)"),
            correctIndex = 0,
            explanation = LText("Total elements = 12. Fixing 3 rows forces `-1` to infer 12 / 3 = 4 columns.", "Totale 12 elementi: 3 righe implicano 12 / 3 = 4 colonne."),
            formulaHint = "\\prod d_i = 12 \\implies 3 \\times c = 12 \\implies c = 4",
            visual = ShapeVisualSpec("x", listOf("12"), "reshape(3,-1)", null, null, "(3, ?)"),
            relatedLessonId = "lad_scalars_tensors"
        ),
        TensorShapeDrill(
            id = "ts02",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("2D Feature Slicing", "Slicing 2D di Feature"),
            prompt = LText(
                "What is the shape of `X[:, 1:4]` when `X.shape == (100, 6)`?",
                "Qual è la shape di `X[:, 1:4]` se `X.shape == (100, 6)`?"
            ),
            codeExpression = "X = np.zeros((100, 6))\nsub = X[:, 1:4]",
            options = listOf("(100, 3)", "(100, 4)", "(99, 3)", "(100, 2)"),
            correctIndex = 0,
            explanation = LText("`:` keeps all 100 rows; slice `1:4` selects indices {1, 2, 3} -> length 4 - 1 = 3.", "`:` mantiene tutte le 100 righe; `1:4` seleziona 3 colonne."),
            formulaHint = "\\text{len}(a{:}b) = b - a = 4 - 1 = 3",
            visual = ShapeVisualSpec("X", listOf("100", "6"), "[:, 1:4]", null, null, "(100, ?)"),
            relatedLessonId = "lad_mat_indexing"
        ),
        TensorShapeDrill(
            id = "ts03",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("Outer-Grid Broadcasting", "Broadcasting a Griglia"),
            prompt = LText(
                "What shape results from broadcasting `A + B` with shapes `(4, 1)` and `(1, 5)`?",
                "Che shape produce il broadcasting `A + B` con forme `(4, 1)` e `(1, 5)`?"
            ),
            codeExpression = "A = np.ones((4, 1))\nB = np.ones((1, 5))\nC = A + B",
            options = listOf("(4, 5)", "(5, 4)", "(4, 1)", "Broadcast Error"),
            correctIndex = 0,
            explanation = LText("Rule: compare trailing axes right-to-left: (4 vs 1 -> 4) and (1 vs 5 -> 5), giving (4, 5).", "Confronto da destra: max(4,1)=4 e max(1,5)=5 -> (4, 5)."),
            formulaHint = "(4, 1) \\oplus (1, 5) \\to (\\max(4,1),\\, \\max(1,5)) = (4, 5)",
            visual = ShapeVisualSpec("A", listOf("4", "1"), "+", "B", listOf("1", "5"), "(?, ?)"),
            relatedLessonId = "lad_scalars_tensors"
        ),
        TensorShapeDrill(
            id = "ts04",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("Broadcast Trap: (4, 1) + (4,)", "Trappola Broadcast: (4, 1) + (4,)"),
            prompt = LText(
                "What shape does `(4, 1) - (4,)` silently produce in NumPy?",
                "Che shape produce silenziosamente `(4, 1) - (4,)` in NumPy?"
            ),
            codeExpression = "y_hat = np.zeros((4, 1))\ny = np.zeros((4,))\nerr = y_hat - y",
            options = listOf("(4, 4)", "(4, 1)", "(4,)", "ValueError"),
            correctIndex = 0,
            explanation = LText("NumPy left-pads `(4,)` to `(1, 4)`! Then `(4, 1) - (1, 4)` expands to `(4, 4)` — a classic silent bug!", "NumPy allinea `(4,)` a destra come `(1, 4)` generando `(4, 4)`!"),
            formulaHint = "(4, 1) \\oplus (?, 4) = (4, 1) \\oplus (1, 4) = (4, 4)",
            visual = ShapeVisualSpec("y_hat", listOf("4", "1"), "-", "y", listOf("4"), "(?, ?)"),
            relatedLessonId = "mld_numpy_vec"
        ),
        TensorShapeDrill(
            id = "ts05",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("Axis Concatenation", "Concatenazione lungo Asse"),
            prompt = LText(
                "Concatenating `A(8, 3)` and `B(8, 5)` via `np.concatenate([A, B], axis=1)` yields what shape?",
                "Concatenando `A(8, 3)` e `B(8, 5)` con `axis=1`, che shape si ottiene?"
            ),
            codeExpression = "np.concatenate([A_8x3, B_8x5], axis=1)",
            options = listOf("(8, 8)", "(16, 8)", "(8, 15)", "Shape Error"),
            correctIndex = 0,
            explanation = LText("Only `axis=1` sizes sum (`3 + 5 = 8`), while non-concat axes (`8`) must match.", "Solo le dimensioni lungo `axis=1` si sommano (`3+5=8`)."),
            formulaHint = "\\text{axis}=1:\\; (8, 3+5) = (8, 8)",
            visual = ShapeVisualSpec("A", listOf("8", "3"), "concat(axis=1)", "B", listOf("8", "5"), "(?, ?)"),
            relatedLessonId = "lad_scalars_tensors"
        ),
        TensorShapeDrill(
            id = "ts06",
            tier = ShapeDrillTier.FOUNDATIONAL,
            topicId = "tensors",
            title = LText("Reduction with keepdims=False", "Riduzione senza keepdims"),
            prompt = LText(
                "What shape does `np.mean(X, axis=1)` return when `X.shape == (16, 10)`?",
                "Che shape restituisce `np.mean(X, axis=1)` se `X.shape == (16, 10)`?"
            ),
            codeExpression = "X = np.ones((16, 10))\nm = np.mean(X, axis=1)",
            options = listOf("(16,)", "(16, 1)", "(10,)", "(1, 10)"),
            correctIndex = 0,
            explanation = LText("By default `keepdims=False` collapses axis 1 completely, leaving `(16,)`. Use `keepdims=True` for `(16, 1)`.", "`keepdims=False` elimina l'asse 1 lasciando `(16,)`. Con `keepdims=True` sarebbe `(16, 1)`."),
            formulaHint = "(16, \\cancel{10}) \\to (16,)",
            visual = ShapeVisualSpec("X", listOf("16", "10"), "mean(axis=1)", null, null, "(?)"),
            relatedLessonId = "lad_mat_indexing"
        ),

        // --- Tier 2: Intermediate Matmul & Batch (6) ---
        TensorShapeDrill(
            id = "ts07",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "linear_algebra",
            title = LText("Standard Dense Layer Matmul", "Matmul di Strato Denso"),
            prompt = LText(
                "Batch `X` has shape `(32, 64)` and weight matrix `W` has shape `(64, 128)`. What is `X @ W`?",
                "Il batch `X(32, 64)` moltiplica `W(64, 128)`. Che shape ha `X @ W`?"
            ),
            codeExpression = "H = X_32x64 @ W_64x128",
            options = listOf("(32, 128)", "(64, 64)", "(128, 32)", "Invalid"),
            correctIndex = 0,
            explanation = LText("Inner dims `64 == 64` match and contract, leaving outer dims `(32, 128)`.", "Le dimensioni interne 64 combaciano e restano gli estremi `(32, 128)`."),
            formulaHint = "(32, 64) \\times (64, 128) \\to (32, 128)",
            visual = ShapeVisualSpec("X", listOf("32", "64"), "@", "W", listOf("64", "128"), "(32, 128)"),
            relatedLessonId = "lad_matmul_shapes"
        ),
        TensorShapeDrill(
            id = "ts08",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "linear_algebra",
            title = LText("Inner-Dimension Mismatch", "Incompatibilità Dimensione Interna"),
            prompt = LText(
                "What happens when executing `A @ B` for `A(8, 4)` and `B(5, 2)`?",
                "Cosa succede eseguendo `A @ B` per `A(8, 4)` e `B(5, 2)`?"
            ),
            codeExpression = "C = A_8x4 @ B_5x2",
            options = listOf("Invalid (ValueError: 4 ≠ 5)", "(8, 2)", "(4, 5)", "(8, 5)"),
            correctIndex = 0,
            explanation = LText("Columns of `A` (4) must equal rows of `B` (5). Because 4 != 5, matrix multiplication is undefined.", "Le colonne di A (4) devono uguagliare le righe di B (5): impossibile."),
            formulaHint = "(8, 4) \\times (5, 2) \\implies 4 \\neq 5\\;\\text{(Invalid)}",
            visual = ShapeVisualSpec("A", listOf("8", "4"), "@", "B", listOf("5", "2"), "INVALID"),
            relatedLessonId = "lad_matmul_shapes"
        ),
        TensorShapeDrill(
            id = "ts09",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "linear_algebra",
            title = LText("Batch Matrix Multiplication", "Moltiplicazione Matriciale a Batch"),
            prompt = LText(
                "Given 3D tensors `A(4, 10, 3)` and `B(4, 3, 6)`, what is the shape of `A @ B`?",
                "Dati `A(4, 10, 3)` e `B(4, 3, 6)`, che shape ha `A @ B`?"
            ),
            codeExpression = "C = A_4x10x3 @ B_4x3x6",
            options = listOf("(4, 10, 6)", "(16, 10, 6)", "(4, 3, 3)", "(10, 6)"),
            correctIndex = 0,
            explanation = LText("Batch `@` broadcasts leading dims `(4,)` and multiplies `(10, 3) @ (3, 6) -> (10, 6)` per batch item.", "La prima dimensione 4 è di batch; le ultime due danno `(10, 3) @ (3, 6) -> (10, 6)`."),
            formulaHint = "(B{=}4,\\; 10, 3) @ (B{=}4,\\; 3, 6) \\to (4, 10, 6)",
            visual = ShapeVisualSpec("A", listOf("4", "10", "3"), "@", "B", listOf("4", "3", "6"), "(4, 10, 6)"),
            relatedLessonId = "lad_matmul_shapes"
        ),
        TensorShapeDrill(
            id = "ts10",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "linear_algebra",
            title = LText("Gram Matrix X.T @ X", "Matrice di Gram X.T @ X"),
            prompt = LText(
                "If design matrix `X` has shape `(250, 12)` (samples × features), what is `(X.T @ X).shape`?",
                "Se `X` ha shape `(250, 12)`, qual è la shape di `X.T @ X`?"
            ),
            codeExpression = "G = X_250x12.T @ X_250x12",
            options = listOf("(12, 12)", "(250, 250)", "(12, 250)", "(250, 12)"),
            correctIndex = 0,
            explanation = LText("`X.T` is `(12, 250)`, so `(12, 250) @ (250, 12) = (12, 12)` (feature covariance/Gram matrix size).", "`X.T` è `(12, 250)`, quindi `(12, 250) @ (250, 12) = (12, 12)`."),
            formulaHint = "(12, 250) \\times (250, 12) = (12, 12)",
            visual = ShapeVisualSpec("X^T", listOf("12", "250"), "@", "X", listOf("250", "12"), "(12, 12)"),
            relatedLessonId = "ml_ols_closed_form"
        ),
        TensorShapeDrill(
            id = "ts11",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "linear_algebra",
            title = LText("Broadcast Bias in MLP Batch", "Bias in Batch MLP"),
            prompt = LText(
                "`Z = X @ W` has shape `(64, 128)`. Which bias shape broadcasts validly to add one bias per hidden neuron?",
                "`Z = X @ W` ha shape `(64, 128)`. Quale shape per `b` aggiunge correttamente un bias per neurone?"
            ),
            codeExpression = "Z_64x128 + b",
            options = listOf("(128,) or (1, 128)", "(64,)", "(64, 1)", "(128, 64)"),
            correctIndex = 0,
            explanation = LText("Each of the 128 hidden neurons has 1 scalar bias broadcast identically across all 64 samples.", "Ogni neurone tra i 128 ha un bias replicato su tutti i 64 campioni."),
            formulaHint = "(64, 128) + (1, 128) \\to (64, 128)",
            visual = ShapeVisualSpec("Z", listOf("64", "128"), "+", "b", listOf("128"), "(64, 128)"),
            relatedLessonId = "nn1_neurons_activations"
        ),
        TensorShapeDrill(
            id = "ts12",
            tier = ShapeDrillTier.INTERMEDIATE,
            topicId = "tensors",
            title = LText("Swap Axes via Transpose(0, 2, 1)", "Scambio Assi con Transpose"),
            prompt = LText(
                "For `T` of shape `(8, 16, 64)`, what is `T.transpose(0, 2, 1).shape`?",
                "Per `T` di shape `(8, 16, 64)`, qual è `T.transpose(0, 2, 1).shape`?"
            ),
            codeExpression = "T.transpose(0, 2, 1)",
            options = listOf("(8, 64, 16)", "(64, 16, 8)", "(16, 64, 8)", "(8, 16, 64)"),
            correctIndex = 0,
            explanation = LText("Axis order `(0, 2, 1)` keeps axis 0 (`8`) and swaps axis 1 (`16`) with axis 2 (`64`).", "L'ordine `(0, 2, 1)` mantiene l'asse 0 (`8`) e scambia gli assi 1 e 2."),
            formulaHint = "(d_0, d_1, d_2) \\xrightarrow{(0,2,1)} (d_0, d_2, d_1)",
            visual = ShapeVisualSpec("T", listOf("8", "16", "64"), "transpose(0,2,1)", null, null, "(8, 64, 16)"),
            relatedLessonId = "mld_attention_qkv"
        ),

        // --- Tier 3: Conv2D & Attention (6) ---
        TensorShapeDrill(
            id = "ts13",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "cnn",
            title = LText("Valid 3×3 Conv2D Spatial Size", "Dimensione Conv2D 3×3 (padding=0)"),
            prompt = LText(
                "Image tensor `(1, 3, 28, 28)` passes through Conv2D(`in=3, out=16, kernel=3, stride=1, padding=0`). Output shape?",
                "Tensore `(1, 3, 28, 28)` entra in Conv2D(`out=16, k=3, stride=1, pad=0`). Shape di uscita?"
            ),
            codeExpression = "Conv2d(3, 16, k=3, s=1, p=0)(x_1x3x28x28)",
            options = listOf("(1, 16, 26, 26)", "(1, 16, 28, 28)", "(1, 3, 26, 26)", "(1, 16, 25, 25)"),
            correctIndex = 0,
            explanation = LText("`H_out = floor((28 + 0 - 3)/1) + 1 = 26`, channels become `out_channels = 16`.", "`H_out = (28 - 3)/1 + 1 = 26`, canali = 16."),
            formulaHint = "O = \\left\\lfloor \\frac{H + 2P - K}{S} \\right\\rfloor + 1 = 28 - 3 + 1 = 26",
            visual = ShapeVisualSpec("Input", listOf("1", "3", "28", "28"), "Conv(16,k=3)", null, null, "(1, 16, 26, 26)"),
            relatedLessonId = "cnn_conv"
        ),
        TensorShapeDrill(
            id = "ts14",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "cnn",
            title = LText("Strided Conv2D with Padding=1", "Conv2D con Stride=2 e Padding=1"),
            prompt = LText(
                "Input `(4, 3, 32, 32)` passes through Conv2D(`out=32, kernel=3, stride=2, padding=1`). Output shape?",
                "Input `(4, 3, 32, 32)` passa in Conv2D(`out=32, k=3, stride=2, pad=1`). Shape di uscita?"
            ),
            codeExpression = "Conv2d(3, 32, k=3, s=2, p=1)(x_4x3x32x32)",
            options = listOf("(4, 32, 16, 16)", "(4, 32, 15, 15)", "(4, 32, 32, 32)", "(4, 3, 16, 16)"),
            correctIndex = 0,
            explanation = LText("`floor((32 + 2*1 - 3)/2) + 1 = floor(31/2) + 1 = 15 + 1 = 16`. Stride 2 halves spatial resolution cleanly!", "`floor((32 + 2 - 3)/2) + 1 = 16`."),
            formulaHint = "\\left\\lfloor \\frac{32 + 2 - 3}{2} \\right\\rfloor + 1 = 15 + 1 = 16",
            visual = ShapeVisualSpec("Input", listOf("4", "3", "32", "32"), "Conv(32,k=3,s=2,p=1)", null, null, "(4, 32, 16, 16)"),
            relatedLessonId = "cnn_conv"
        ),
        TensorShapeDrill(
            id = "ts15",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "cnn",
            title = LText("2×2 MaxPool Spatial Halving", "Dimezzamento MaxPool 2×2"),
            prompt = LText(
                "Feature map `(8, 64, 14, 14)` enters `MaxPool2d(kernel=2, stride=2)`. Output shape?",
                "Feature map `(8, 64, 14, 14)` entra in `MaxPool2d(k=2, s=2)`. Shape?"
            ),
            codeExpression = "MaxPool2d(k=2, s=2)(h_8x64x14x14)",
            options = listOf("(8, 64, 7, 7)", "(8, 32, 7, 7)", "(8, 64, 12, 12)", "(4, 64, 7, 7)"),
            correctIndex = 0,
            explanation = LText("Pooling preserves batch (8) and channels (64) while halving spatial H and W (14 -> 7).", "Il pooling mantiene batch e canali e dimezza H, W da 14 a 7."),
            formulaHint = "\\text{floor}(14 / 2) = 7\\; (\\text{channels unchanged})",
            visual = ShapeVisualSpec("H", listOf("8", "64", "14", "14"), "MaxPool(2,s=2)", null, null, "(8, 64, 7, 7)"),
            relatedLessonId = "cnn_pooling"
        ),
        TensorShapeDrill(
            id = "ts16",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "transformers",
            title = LText("Multi-Head Split Projection", "Suddivisione Teste Attention"),
            prompt = LText(
                "Sequence `Q` of `(B=2, T=10, D=512)` splits into `H=8` attention heads (`d_k = D / H`). Shape after splitting & transposing to `(B, H, T, d_k)`?",
                "`Q(2, 10, 512)` viene diviso in `H=8` teste (`d_k = D/H`). Shape in formato `(B, H, T, d_k)`?"
            ),
            codeExpression = "Q.reshape(2, 10, 8, -1).transpose(0, 2, 1, 3)",
            options = listOf("(2, 8, 10, 64)", "(2, 8, 10, 512)", "(2, 10, 8, 64)", "(8, 2, 10, 64)"),
            correctIndex = 0,
            explanation = LText("`d_k = 512 / 8 = 64`. Transposing puts head dimension `8` before sequence length `10`: `(2, 8, 10, 64)`.", "`d_k = 512 / 8 = 64`; l'ordine finale è `(2, 8, 10, 64)`."),
            formulaHint = "(B, T, H \\cdot d_k) \\to (B, H, T, d_k),\\; d_k = 512/8 = 64",
            visual = ShapeVisualSpec("Q", listOf("2", "10", "512"), "split(H=8)", null, null, "(2, 8, 10, 64)"),
            relatedLessonId = "mld_attention_qkv"
        ),
        TensorShapeDrill(
            id = "ts17",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "transformers",
            title = LText("Attention Score Matrix Q @ K.T", "Matrice Punteggi Q @ K.T"),
            prompt = LText(
                "With `Q(2, 8, 10, 64)` and `K(2, 8, 10, 64)`, what shape does `Q @ K.transpose(0, 1, 3, 2)` produce?",
                "Con `Q(2, 8, 10, 64)` e `K(2, 8, 10, 64)`, che shape ha `Q @ K^T` sugli ultimi due assi?"
            ),
            codeExpression = "scores = Q_2x8x10x64 @ K_T_2x8x64x10",
            options = listOf("(2, 8, 10, 10)", "(2, 8, 64, 64)", "(2, 10, 10)", "(2, 8, 10, 64)"),
            correctIndex = 0,
            explanation = LText("Each of the 8 heads computes token-to-token affinities `(10, 64) @ (64, 10) -> (10, 10)` across sequence `T=10`!", "Ogni testa calcola affinità `(10, 64) @ (64, 10) -> (10, 10)` tra tutti i 10 token."),
            formulaHint = "(B, H, T, d_k) @ (B, H, d_k, T) \\to (B, H, T, T)",
            visual = ShapeVisualSpec("Q", listOf("2", "8", "10", "64"), "@", "K^T", listOf("2", "8", "64", "10"), "(2, 8, 10, 10)"),
            relatedLessonId = "tr_attention"
        ),
        TensorShapeDrill(
            id = "ts18",
            tier = ShapeDrillTier.ADVANCED,
            topicId = "cnn",
            title = LText("Conv2D Parameter Count", "Conteggio Parametri Conv2D"),
            prompt = LText(
                "How many trainable parameters (weights + bias) are in `Conv2d(in_channels=3, out_channels=16, kernel=5)`?",
                "Quanti parametri addestrabili (pesi + bias) ha `Conv2d(in=3, out=16, kernel=5)`?"
            ),
            codeExpression = "Conv2d(in=3, out=16, kernel=5, bias=True)",
            options = listOf("1,216", "1,200", "416", "400"),
            correctIndex = 0,
            explanation = LText("Each of 16 filters reads `3 * 5 * 5 = 75` weights + `1` bias = 76 params. `16 * 76 = 1,216`.", "16 filtri × (3 × 5 × 5 pesi + 1 bias) = 16 × 76 = 1.216."),
            formulaHint = "C_{out} \\times (C_{in} \\cdot K^2 + 1) = 16 \\times (75 + 1) = 1216",
            visual = ShapeVisualSpec("Kernel", listOf("16", "3", "5", "5"), "+ bias(16)", null, null, "1,216 params"),
            relatedLessonId = "cnn_conv"
        ),

        // --- Tier 4: Integrated Parameter Counts & Architecture Flows (6) ---
        TensorShapeDrill(
            id = "ts19",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "neural_nets",
            title = LText("Dense Linear Layer Parameters", "Parametri Strato Lineare"),
            prompt = LText(
                "Total trainable parameters in `Linear(in_features=128, out_features=64, bias=True)`?",
                "Totale parametri in `Linear(in=128, out=64, bias=True)`?"
            ),
            codeExpression = "W: (128, 64), b: (64,)",
            options = listOf("8,256", "8,192", "8,320", "192"),
            correctIndex = 0,
            explanation = LText("Weights: `128 * 64 = 8,192`, plus `64` biases = `8,256`.", "Pesi: `128 × 64 = 8.192`, più `64` bias = `8.256`."),
            formulaHint = "128 \\times 64 + 64 = 8192 + 64 = 8256",
            visual = ShapeVisualSpec("W", listOf("128", "64"), "+ b(64)", null, null, "8,256 params"),
            relatedLessonId = "nn1_neurons_activations"
        ),
        TensorShapeDrill(
            id = "ts20",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "neural_nets",
            title = LText("2-Layer MNIST Classifier Params", "Parametri MLP MNIST a 2 Strati"),
            prompt = LText(
                "Calculate total parameters of `Linear(784 -> 100) -> ReLU -> Linear(100 -> 10)` (with bias on both layers).",
                "Calcola i parametri totali di `Linear(784 -> 100) -> ReLU -> Linear(100 -> 10)` con bias."
            ),
            codeExpression = "Layer1: 784->100, Layer2: 100->10",
            options = listOf("79,510", "79,400", "78,510", "80,100"),
            correctIndex = 0,
            explanation = LText("Layer 1 = `784*100 + 100 = 78,500`; ReLU = `0`; Layer 2 = `100*10 + 10 = 1,010`. Sum = `79,510`.", "Strato 1 = 78.500; ReLU = 0; Strato 2 = 1.010 -> Totale = 79.510."),
            formulaHint = "(784\\cdot 100 + 100) + (100\\cdot 10 + 10) = 78500 + 1010 = 79510",
            visual = ShapeVisualSpec("784", listOf("784"), "-> 100 ->", "10", listOf("10"), "79,510 params"),
            relatedLessonId = "nn2_backprop"
        ),
        TensorShapeDrill(
            id = "ts21",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "transformers",
            title = LText("Flatten Conv Output to Dense Head", "Flatten da Conv a Strato Denso"),
            prompt = LText(
                "After Conv/Pool your tensor has shape `(16, 32, 4, 4)` (`N, C, H, W`). What feature width enters `Linear(?, 10)` after flattening per sample?",
                "Dopo Conv/Pool il tensore è `(16, 32, 4, 4)`. Quante feature entrano in `Linear(?, 10)` dopo flatten?"
            ),
            codeExpression = "flat = feat.reshape(16, -1)",
            options = listOf("512", "128", "64", "8,192"),
            correctIndex = 0,
            explanation = LText("Batch axis `16` stays separate; flatten merges `C * H * W = 32 * 4 * 4 = 512` features per sample.", "Il batch 16 resta separato; ogni immagine diventa un vettore di `32 × 4 × 4 = 512`."),
            formulaHint = "32 \\times 4 \\times 4 = 512\\;\\text{features per sample}",
            visual = ShapeVisualSpec("feat", listOf("16", "32", "4", "4"), "reshape(16,-1)", null, null, "(16, 512)"),
            relatedLessonId = "cnn_pooling"
        ),
        TensorShapeDrill(
            id = "ts22",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "transformers",
            title = LText("Multi-Head Attention Total Weights", "Pesi Totali Multi-Head Attention"),
            prompt = LText(
                "For model dim `d_model = 64` (biases=False), an MHA block has 4 linear projections `W_Q, W_K, W_V, W_O` each `(64, 64)`. Total parameters?",
                "Con `d_model = 64` (senza bias), un blocco MHA ha 4 proiezioni `W_Q, W_K, W_V, W_O` di forma `(64, 64)`. Totale parametri?"
            ),
            codeExpression = "4 projections × (64 × 64)",
            options = listOf("16,384", "4,096", "12,288", "8,192"),
            correctIndex = 0,
            explanation = LText("Each square projection has `64² = 4,096` params. Four projections (`Q, K, V, O`) total `4 * 4,096 = 16,384` (independent of head count `H`!).", "4 proiezioni × 64² = 16.384 parametri, indipendentemente dal numero di teste!"),
            formulaHint = "4 \\times d_{model}^2 = 4 \\times 64^2 = 16384",
            visual = ShapeVisualSpec("Q,K,V,O", listOf("4", "64", "64"), "total weights", null, null, "16,384 params"),
            relatedLessonId = "tr_attention"
        ),
        TensorShapeDrill(
            id = "ts23",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "transformers",
            title = LText("Embedding Lookup Output Shape", "Shape dell'Embedding Lookup"),
            prompt = LText(
                "Token IDs `tokens` of shape `(B=4, T=12)` index into embedding table `E` of shape `(V=1000, D=128)`. Output shape of `E[tokens]`?",
                "Token ID `tokens(4, 12)` indicizzano la tabella `E(1000, 128)`. Shape di `E[tokens]`?"
            ),
            codeExpression = "emb = E_1000x128[tokens_4x12]",
            options = listOf("(4, 12, 128)", "(4, 1000, 128)", "(12, 128)", "(4, 12, 1000)"),
            correctIndex = 0,
            explanation = LText("Each integer ID in `(4, 12)` is replaced by its length-128 row vector from `E`, producing `(4, 12, 128)`.", "Ogni ID in `(4, 12)` viene sostituito dal rispettivo vettore di dimensione 128 -> `(4, 12, 128)`."),
            formulaHint = "(B, T) \\xrightarrow{E[V, D]} (B, T, D) = (4, 12, 128)",
            visual = ShapeVisualSpec("E", listOf("1000", "128"), "index", "tokens", listOf("4", "12"), "(4, 12, 128)"),
            relatedLessonId = "tr_tokens_emb"
        ),
        TensorShapeDrill(
            id = "ts24",
            tier = ShapeDrillTier.INTEGRATED_ML,
            topicId = "neural_nets",
            title = LText("Residual Skip Connection Compatibility", "Compatibilità Connessione Residua"),
            prompt = LText(
                "Block input `x` has shape `(8, 64, 16, 16)`. Block output `F(x)` has shape `(8, 128, 8, 8)`. Can we compute `x + F(x)` directly?",
                "`x` ha shape `(8, 64, 16, 16)` e `F(x)` ha shape `(8, 128, 8, 8)`. Si può calcolare direttamente `x + F(x)`?"
            ),
            codeExpression = "out = x_8x64x16x16 + Fx_8x128x8x8",
            options = listOf("No — need 1×1 stride-2 projection Conv on x", "Yes — broadcasts to (8, 128, 16, 16)", "Yes — slices F(x) automatically", "Yes — averages spatial grid"),
            correctIndex = 0,
            explanation = LText("Channels (64 ≠ 128) and spatial dims (16 ≠ 8) differ! ResNets insert a `1×1 Conv(64->128, stride=2)` on the skip shortcut so shapes match cleanly.", "Canali (64≠128) e dimensioni spaziali (16≠8) differiscono: serve una proiezione 1×1 con stride=2 sullo shortcut."),
            formulaHint = "(8, 64, 16, 16) \\xrightarrow{\\text{Conv } 1{\\times}1,\\, s=2} (8, 128, 8, 8)",
            visual = ShapeVisualSpec("x", listOf("8", "64", "16", "16"), "+ F(x)?", "F(x)", listOf("8", "128", "8", "8"), "Mismatch -> 1x1 Proj"),
            relatedLessonId = "cnn_pooling"
        )
    )
}
