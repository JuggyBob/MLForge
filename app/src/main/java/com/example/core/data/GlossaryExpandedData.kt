package com.example.core.data

import com.example.core.localization.LText

/**
 * Rich metadata extending glossary terms with deep explanations, common misconceptions,
 * ML connections, and cross-links without breaking existing GlossaryTerm call sites.
 */
data class GlossaryRichDetail(
    val formalDef: String = "",
    val symbols: String = "",
    val commonMisconception: String = "",
    val whyItMatters: String = "",
    val mlConnection: String = "",
    val relatedTermIds: List<String> = emptyList(),
    val relatedLessonIds: List<String> = emptyList(),
    val relatedLab: LabRoute? = null
)

private fun g(
    id: String,
    en: String,
    it: String,
    catEn: String,
    catIt: String,
    defEn: String,
    exEn: String = "",
    formula: String? = null
) = GlossaryTerm(
    id = id,
    term = LText(en, it),
    category = LText(catEn, catIt),
    shortDef = LText(defEn, defEn),
    simpleExample = LText(exEn, exEn),
    formula = formula
)

val extraGlossaryTerms: List<GlossaryTerm> = listOf(
    // Linear Algebra (14)
    g("norm_l1", "L1 Norm (Manhattan)", "Norma L1", "Linear Algebra", "Algebra Lineare", "Sum of absolute values of a vector's entries.", "‖[3, -4]‖₁ = 3 + 4 = 7.", "‖x‖₁ = Σ |xᵢ|"),
    g("norm_l2", "L2 Norm (Euclidean)", "Norma L2", "Linear Algebra", "Algebra Lineare", "Straight-line geometric length of a vector.", "‖[3, -4]‖₂ = √(9+16) = 5.", "‖x‖₂ = √(Σ xᵢ²)"),
    g("unit_vector", "Unit Vector", "Vettore Unitario", "Linear Algebra", "Algebra Lineare", "A vector scaled to have Euclidean length exactly equal to 1.", "[0.6, 0.8] has length 1 and keeps direction.", "û = v / ‖v‖"),
    g("transpose", "Transpose", "Trasposta", "Linear Algebra", "Algebra Lineare", "Flips a matrix over its main diagonal, swapping rows and columns.", "A (2×3) becomes Aᵀ (3×2).", "(Aᵀ)ᵢⱼ = Aⱼᵢ"),
    g("identity_matrix", "Identity Matrix", "Matrice Identità", "Linear Algebra", "Algebra Lineare", "Square matrix with 1s on the diagonal and 0s elsewhere; acts like multiplying by 1.", "I · v = v for any vector v.", "I = diag(1,…,1)"),
    g("inverse_matrix", "Inverse Matrix", "Matrice Inversa", "Linear Algebra", "Algebra Lineare", "Matrix A⁻¹ that undoes A so that A⁻¹A = I. Exists only when det(A) ≠ 0.", "Undoing a 2× stretch with a 0.5× stretch.", "A⁻¹A = I"),
    g("rank", "Matrix Rank", "Rango", "Linear Algebra", "Algebra Lineare", "Number of linearly independent rows or columns in a matrix.", "Two identical rows in a 2×2 matrix give rank 1.", "rank(A) ≤ min(m,n)"),
    g("span", "Span", "Span Lineare", "Linear Algebra", "Algebra Lineare", "All vectors reachable by scaling and adding a given set of vectors.", "Standard axes [1,0] and [0,1] span all of ℝ².", "span{v₁,…,vₖ}"),
    g("linear_independence", "Linear Independence", "Indipendenza Lineare", "Linear Algebra", "Algebra Lineare", "A set of vectors where none can be formed as a combination of the others.", "[1,0] and [0,1] are independent; [1,0] and [2,0] are not.", "Σ cᵢvᵢ = 0 ⇒ cᵢ = 0"),
    g("basis", "Basis", "Base", "Linear Algebra", "Algebra Lineare", "A minimal linearly independent set that spans an entire vector space.", "The standard basis of ℝ³ is {e₁, e₂, e₃}."),
    g("projection", "Orthogonal Projection", "Proiezione Ortogonale", "Linear Algebra", "Algebra Lineare", "The shadow one vector casts perpendicularly onto another vector or subspace.", "Dropping a perpendicular line from point y onto a regression line.", "projᵤ(v) = (v·u / u·u) u"),
    g("eigenvalue", "Eigenvalue", "Autovalore", "Linear Algebra", "Algebra Lineare", "The scale factor λ by which an eigenvector is stretched or shrunk by A.", "If Av = 3v, eigenvalue λ = 3.", "Av = λv"),
    g("svd", "SVD (Singular Value Decomposition)", "SVD", "Linear Algebra", "Algebra Lineare", "Factorizes any matrix into rotation, scaling, and rotation: A = UΣVᵀ.", "Compressing an image by keeping only top-k singular values.", "A = UΣVᵀ"),
    g("cosine_similarity", "Cosine Similarity", "Similarità Coseno", "Linear Algebra", "Algebra Lineare", "Measures angle alignment between two vectors from -1 (opposite) to +1 (identical).", "Comparing two text embeddings independent of document length.", "cos θ = (u·v)/(‖u‖‖v‖)"),

    // Foundations (8)
    g("domain_range", "Domain & Range", "Dominio e Codominio", "Foundations", "Fondamenti", "Valid input set (domain) and possible output set (range) of a function.", "Sigmoid has domain (-∞,∞) and range (0,1)."),
    g("linear_function", "Linear Function", "Funzione Lineare", "Foundations", "Fondamenti", "Produces a straight line with constant slope m and intercept b.", "y = 3x + 2.", "y = mx + b"),
    g("quadratic", "Quadratic Function", "Funzione Quadratica", "Foundations", "Fondamenti", "Degree-2 polynomial whose graph is a U-shaped or inverted parabola.", "MSE loss as a function of weight w is quadratic.", "ax² + bx + c"),
    g("logarithm", "Logarithm", "Logaritmo", "Foundations", "Fondamenti", "Inverse of exponentiation: asks what power yields a given number.", "ln(e³) = 3; log₂(8) = 3.", "logₐ(aˣ) = x"),
    g("exponential", "Exponential Function", "Funzione Esponenziale", "Foundations", "Fondamenti", "Growth curve where the rate of change is proportional to current value.", "eˣ appears in sigmoid, softmax, and Gaussian density.", "f(x) = eˣ"),
    g("composition", "Function Composition", "Composizione", "Foundations", "Fondamenti", "Feeding the output of one function directly into the input of another.", "Deep neural layers are compositions f(g(h(x))).", "(f ∘ g)(x) = f(g(x))"),
    g("radian", "Radian", "Radiante", "Foundations", "Fondamenti", "Natural angle unit where a full circle equals 2π radians (360°).", "90° = π/2 rad; 180° = π rad.", "θ = arc / r"),
    g("inequality", "Inequality", "Disuguaglianza", "Foundations", "Fondamenti", "Statement comparing relative magnitude with <, ≤, >, ≥.", "Probability always satisfies 0 ≤ p ≤ 1."),

    // Calculus & Optimization (12)
    g("limit", "Limit", "Limite", "Calculus", "Calcolo", "The value a function approaches as its input gets arbitrarily close to a point.", "limₓ→₀ sin(x)/x = 1.", "limₓ→ₐ f(x)"),
    g("partial_derivative", "Partial Derivative", "Derivata Parziale", "Calculus", "Calcolo", "Rate of change of a multivariable function when moving one variable and freezing others.", "For f(x,y) = x² + 3y, ∂f/∂x = 2x.", "∂f / ∂xᵢ"),
    g("chain_rule", "Chain Rule", "Regola della Catena", "Calculus", "Calcolo", "Rule for differentiating composed functions by multiplying local slopes.", "Backpropagation is the chain rule applied across layers.", "dy/dx = (dy/du)(du/dx)"),
    g("jacobian", "Jacobian Matrix", "Jacobiana", "Calculus", "Calcolo", "Grid of all first-order partial derivatives for a vector-valued function.", "Maps small input nudges to output vector nudges.", "Jᵢⱼ = ∂fᵢ / ∂xⱼ"),
    g("hessian", "Hessian Matrix", "Hessiana", "Calculus", "Calcolo", "Square matrix of second-order partial derivatives describing local curvature.", "Positive-definite Hessian signals a local minimum valley.", "Hᵢⱼ = ∂²f / ∂xᵢ∂xⱼ"),
    g("taylor_series", "Taylor Series", "Serie di Taylor", "Calculus", "Calcolo", "Approximates a smooth curve near a point using derivatives as polynomial terms.", "sin(x) ≈ x - x³/6 near x = 0.", "Σ f⁽ⁿ⁾(a)(x-a)ⁿ/n!"),
    g("integral", "Integral", "Integrale", "Calculus", "Calcolo", "Signed area under a curve; continuous analog of summation.", "Area under a PDF over [a, b] equals P(a ≤ X ≤ b).", "∫ₐᵇ f(x) dx"),
    g("convexity", "Convexity", "Convessità", "Optimization", "Ottimizzazione", "Bowl-like shape where every local minimum is guaranteed to be the global minimum.", "Linear regression MSE and logistic cross-entropy are convex."),
    g("saddle_point", "Saddle Point", "Punto di Sella", "Optimization", "Ottimizzazione", "Zero-gradient point that curves up in some directions and down in others.", "f(x,y) = x² - y² at (0,0)."),
    g("momentum", "Momentum", "Momentum", "Optimization", "Ottimizzazione", "Adds a velocity memory of past gradients to smooth oscillations and accelerate descent.", "Heavy ball rolling smoothly down a narrow ravine.", "v ← βv + ∇L"),
    g("adam", "Adam Optimizer", "Ottimizzatore Adam", "Optimization", "Ottimizzazione", "Adaptive optimizer combining Momentum (1st moment) and RMSProp (2nd moment).", "Default workhorse optimizer for training deep models."),
    g("sgd", "Stochastic Gradient Descent", "SGD", "Optimization", "Ottimizzazione", "Updates weights using the noisy gradient from a single sample or small mini-batch.", "Fast updates on datasets with millions of examples."),

    // Probability & Statistics (14)
    g("random_variable", "Random Variable", "Variabile Casuale", "Probability", "Probabilità", "Function assigning a numeric value to each outcome of a random experiment.", "Number of heads in 3 coin flips."),
    g("pdf", "PDF (Density Function)", "PDF", "Probability", "Probabilità", "Describes relative likelihood of a continuous random variable; integrates to 1.", "Height of the bell curve at x."),
    g("cdf", "CDF (Cumulative Distribution)", "CDF", "Probability", "Probabilità", "Probability that random variable X takes a value less than or equal to x.", "For normal Z, CDF(0) = 0.5.", "F(x) = P(X ≤ x)"),
    g("pmf", "PMF (Mass Function)", "PMF", "Probability", "Probabilità", "Assigns exact probabilities to discrete outcomes summing to 1.", "Rolling a fair die: P(X = k) = 1/6."),
    g("expected_value", "Expected Value", "Valore Atteso", "Probability", "Probabilità", "Long-run probability-weighted average of a random variable.", "Fair die expectation is 3.5.", "E[X] = Σ x·p(x)"),
    g("conditional_prob", "Conditional Probability", "Probabilità Condizionata", "Probability", "Probabilità", "Probability of event A occurring given that event B has already occurred.", "P(Rain | Dark clouds) > P(Rain).", "P(A|B) = P(A∩B)/P(B)"),
    g("independence", "Independence", "Indipendenza", "Probability", "Probabilità", "Two events where knowing one gives zero information about the other.", "Successive fair coin flips.", "P(A∩B) = P(A)P(B)"),
    g("covariance", "Covariance", "Covarianza", "Statistics", "Statistica", "Measures whether two variables move together (+) or oppositely (-).", "Height and weight have positive covariance.", "Cov(X,Y) = E[(X-μₓ)(Y-μᵧ)]"),
    g("std_dev", "Standard Deviation", "Deviazione Standard", "Statistics", "Statistica", "Square root of variance, measuring spread in the original data units.", "Mean 100, std 15 means typical values sit in [85, 115].", "σ = √Var(X)"),
    g("z_score", "Z-Score", "Z-Score", "Statistics", "Statistica", "Number of standard deviations a data point sits above or below the mean.", "z = +2 means 2σ above average.", "z = (x - μ) / σ"),
    g("clt", "Central Limit Theorem", "Teorema del Limite Centrale", "Probability", "Probabilità", "Averages of many independent samples tend toward a Normal distribution.", "Mean of 30 dice rolls looks bell-shaped."),
    g("p_value", "p-Value", "p-Value", "Statistics", "Statistica", "Probability of seeing data at least as extreme assuming the null hypothesis holds.", "p < 0.05 often signals statistical evidence against H₀."),
    g("confidence_interval", "Confidence Interval", "Intervallo di Confidenza", "Statistics", "Statistica", "Range constructed so that 95% of repeated samples capture the true parameter.", "Estimated accuracy: 88% ± 2%."),
    g("entropy", "Entropy", "Entropia", "Probability", "Probabilità", "Average surprise or uncertainty in a probability distribution (bits or nats).", "Fair coin has 1 bit; certain coin has 0 bits.", "H(p) = -Σ pᵢ log pᵢ"),

    // Python / NumPy (10)
    g("ndarray", "ndarray", "ndarray", "Python / NumPy", "Python / NumPy", "NumPy's homogeneous, contiguous N-dimensional array powering fast math.", "np.array([[1, 2], [3, 4]]) with shape (2, 2)."),
    g("broadcasting", "Broadcasting", "Broadcasting", "Python / NumPy", "Python / NumPy", "Automatic shape alignment rule allowing arrays of different sizes to combine.", "Adding bias shape (3,) to matrix shape (64, 3)."),
    g("vectorization", "Vectorization", "Vettorizzazione", "Python / NumPy", "Python / NumPy", "Replacing slow Python loops with single whole-array NumPy operations.", "`x * 2 + 1` instead of a `for` loop."),
    g("slicing", "Slicing", "Slicing", "Python / NumPy", "Python / NumPy", "Extracting sub-arrays using `start:stop:step` syntax without loops.", "`M[:, 0]` selects the entire first column."),
    g("boolean_mask", "Boolean Masking", "Maschera Booleana", "Python / NumPy", "Python / NumPy", "Selecting elements using a True/False condition array of the same shape.", "`x[x > 0]` returns only positive elements."),
    g("axis", "Axis", "Asse (axis)", "Python / NumPy", "Python / NumPy", "Dimension index collapsed by a reduction (`axis=0` rows, `axis=1` cols).", "`np.mean(X, axis=0)` averages each column."),
    g("keepdims", "keepdims", "keepdims", "Python / NumPy", "Python / NumPy", "Keeps reduced axes with length 1 so results broadcast cleanly back.", "`X / X.sum(axis=1, keepdims=True)`."),
    g("dtype", "dtype", "dtype", "Python / NumPy", "Python / NumPy", "Uniform element data type inside an array (e.g., float32, int64, bool).", "Float32 halves memory vs float64 in GPUs."),
    g("one_hot", "One-Hot Encoding", "Codifica One-Hot", "Python / NumPy", "Python / NumPy", "Represents categorical class k as a vector of 0s with a single 1 at index k.", "Class 1 of 3 → `[0, 1, 0]`."),
    g("nan", "NaN (Not a Number)", "NaN", "Python / NumPy", "Python / NumPy", "Special floating-point marker for missing data or undefined math (e.g. 0/0).", "Use `np.nanmean` to ignore missing entries."),

    // Classical ML & Evaluation (16)
    g("underfitting", "Underfitting", "Underfitting", "ML", "ML", "Model is too simple to capture the underlying pattern (high bias).", "Fitting a straight line to a curved parabola."),
    g("bias_variance", "Bias–Variance Tradeoff", "Compromesso Bias-Varianza", "ML", "ML", "Balance between systematic underfit error (bias) and sensitivity to noise (variance)."),
    g("regularization", "Regularization", "Regolarizzazione", "ML", "ML", "Adds a penalty on model weight magnitude to discourage overfitting.", "L2 Ridge penalizes Σwᵢ²; L1 Lasso penalizes Σ|wᵢ|."),
    g("ridge", "Ridge (L2)", "Ridge (L2)", "Algorithms", "Algoritmi", "Linear regression with squared-weight penalty shrinking coefficients smoothly.", "Adds `λ Σ wᵢ²` to MSE loss."),
    g("lasso", "Lasso (L1)", "Lasso (L1)", "Algorithms", "Algoritmi", "Linear regression with absolute-weight penalty producing sparse zero weights.", "Automatic feature selection by zeroing weak terms."),
    g("logistic_regression", "Logistic Regression", "Regressione Logistica", "Algorithms", "Algoritmi", "Binary linear classifier applying sigmoid to compute calibrated probabilities.", "Predicting spam vs not-spam."),
    g("svm", "Support Vector Machine (SVM)", "SVM", "Algorithms", "Algoritmi", "Finds the decision boundary maximizing the margin to closest training points.", "Margin width equals `2 / ‖w‖`."),
    g("random_forest", "Random Forest", "Random Forest", "Algorithms", "Algoritmi", "Ensemble averaging many decorrelated decision trees trained on bootstrapped subsets.", "Strong tabular baseline resisting single-tree overfit."),
    g("boosting", "Gradient Boosting", "Gradient Boosting", "Algorithms", "Algoritmi", "Builds trees sequentially where each tree corrects the residual errors of prior trees.", "XGBoost, LightGBM, CatBoost."),
    g("cross_validation", "k-Fold Cross-Validation", "Cross-Validation", "ML", "ML", "Splits data into k folds, validating on each fold once to estimate generalization reliably."),
    g("data_leakage", "Data Leakage", "Data Leakage", "ML", "ML", "Bug where test information contaminates training, inflating validation scores.", "Fitting StandardScaler on all data before train/test split."),
    g("precision", "Precision", "Precisione", "ML", "ML", "Of items predicted positive, fraction that actually are positive.", "TP / (TP + FP).", "TP / (TP + FP)"),
    g("recall", "Recall (Sensitivity)", "Recall", "ML", "ML", "Of all truly positive items, fraction successfully detected by the model.", "TP / (TP + FN).", "TP / (TP + FN)"),
    g("f1_score", "F1 Score", "F1 Score", "ML", "ML", "Harmonic mean of precision and recall, rewarding balance on imbalanced classes.", "2 · (P · R) / (P + R).", "2PR / (P + R)"),
    g("auc_roc", "ROC-AUC", "ROC-AUC", "ML", "ML", "Threshold-free ranking score (0.5 random, 1.0 perfect) measuring TPR vs FPR area."),
    g("gini", "Gini Impurity", "Impurità di Gini", "Algorithms", "Algoritmi", "Measures class mixing in a decision tree node (0 = pure node).", "1 - Σ pᵢ².", "1 - Σ pᵢ²"),

    // Neural Nets & Modern AI (16)
    g("perceptron", "Perceptron", "Percettrone", "Neural Nets", "Reti Neurali", "Single linear threshold unit computing `step(w · x + b)`; cannot solve XOR alone."),
    g("mlp", "MLP (Multilayer Perceptron)", "MLP", "Neural Nets", "Reti Neurali", "Stack of dense layers with nonlinear activations capable of approximating smooth functions."),
    g("cross_entropy", "Cross-Entropy Loss", "Cross-Entropy", "Neural Nets", "Reti Neurali", "Measures divergence between true label distribution and predicted probabilities.", "-Σ yᵢ log(pᵢ).", "H(y, p) = -Σ yᵢ log pᵢ"),
    g("vanishing_gradient", "Vanishing Gradient", "Gradiente Evanescente", "Neural Nets", "Reti Neurali", "Gradients shrink exponentially toward 0 in deep networks, stalling early layers."),
    g("batch_norm", "Batch Normalization", "BatchNorm", "Neural Nets", "Reti Neurali", "Normalizes layer activations across each mini-batch to stabilize and speed training."),
    g("layer_norm", "Layer Normalization", "LayerNorm", "Neural Nets", "Reti Neurali", "Normalizes across features within each single token/sample; standard in Transformers."),
    g("dropout", "Dropout", "Dropout", "Neural Nets", "Reti Neurali", "Randomly zeroes a fraction of activations during training to reduce co-adaptation."),
    g("residual_connection", "Residual / Skip Connection", "Connessione Residua", "Neural Nets", "Reti Neurali", "Adds layer input directly to its output (`x + F(x)`), improving gradient flow.", "Key innovation of ResNets and Transformers."),
    g("embedding", "Embedding", "Embedding", "Modern AI", "IA Moderna", "Dense learned vector mapping discrete tokens or items into continuous semantic space.", "Words with similar meaning sit close together."),
    g("attention", "Self-Attention", "Self-Attention", "Modern AI", "IA Moderna", "Lets every token dynamically weight and aggregate information from every other token.", "softmax(QKᵀ/√dₖ) V.", "softmax(QKᵀ/√dₖ)V"),
    g("positional_encoding", "Positional Encoding", "Codifica Posizionale", "Modern AI", "IA Moderna", "Injects token order into Transformers via sinusoids or rotary angles."),
    g("transformer", "Transformer", "Transformer", "Modern AI", "IA Moderna", "Parallel sequence architecture combining multi-head attention, residuals, and FFNs."),
    g("tokenization", "Tokenization", "Tokenizzazione", "Modern AI", "IA Moderna", "Splits raw text into integer subword IDs (e.g. BPE) before embedding lookup."),
    g("temperature", "Softmax Temperature", "Temperatura", "Modern AI", "IA Moderna", "Divides logits by T before softmax: low T sharpens choices, high T increases randomness.", "pᵢ ∝ exp(zᵢ / T)."),
    g("rag", "RAG (Retrieval-Augmented Gen)", "RAG", "Modern AI", "IA Moderna", "Retrieves grounded reference chunks via vector search before generating an answer."),
    g("qlora", "LoRA / PEFT", "LoRA", "Modern AI", "IA Moderna", "Fine-tunes large models efficiently by updating tiny low-rank adapter matrices A·B.")
)

val allGlossaryTermsExpanded: List<GlossaryTerm> = allGlossaryTerms + extraGlossaryTerms

val glossaryRichDetails: Map<String, GlossaryRichDetail> = mapOf(
    "vector" to GlossaryRichDetail(
        formalDef = "An element of a vector space ℝⁿ equipped with addition and scalar multiplication.",
        symbols = "v = [v₁, v₂, …, vₙ]ᵀ ∈ ℝⁿ",
        commonMisconception = "A vector is just an arrow in 2D — in ML, vectors live in hundreds or thousands of dimensions.",
        whyItMatters = "Every data point, embedding, and weight update is stored and transformed as a vector.",
        mlConnection = "Input features, word embeddings, gradients, and softmax probabilities are all vectors.",
        relatedTermIds = listOf("scalar", "dot_product", "unit_vector", "embedding"),
        relatedLab = LabRoute.VECTORS
    ),
    "dot_product" to GlossaryRichDetail(
        formalDef = "Bilinear inner product mapping ℝⁿ × ℝⁿ → ℝ via Σ uᵢvᵢ = ‖u‖‖v‖ cos θ.",
        symbols = "u · v = uᵀv = Σ uᵢvᵢ",
        commonMisconception = "Multiplying two vectors entrywise gives a vector, not a dot product (which sums to a scalar).",
        whyItMatters = "Measures alignment and weighted sum simultaneously.",
        mlConnection = "Every neuron computes w·x+b, and self-attention scores are scaled dot products QKᵀ/√dₖ.",
        relatedTermIds = listOf("orthogonal", "cosine_similarity", "projection", "attention"),
        relatedLab = LabRoute.VECTORS
    ),
    "eigenvector" to GlossaryRichDetail(
        formalDef = "Non-zero v ∈ ℝⁿ satisfying Av = λv for some scalar eigenvalue λ.",
        symbols = "A, v ≠ 0, λ ∈ ℝ/ℂ",
        commonMisconception = "Eigenvalues don't have to be positive — negative flips direction; zero collapses to origin.",
        whyItMatters = "Reveals invariant axes of any linear operator.",
        mlConnection = "PCA picks the top eigenvectors of the covariance matrix as principal axes.",
        relatedTermIds = listOf("eigenvalue", "determinant", "svd", "pca"),
        relatedLab = LabRoute.MATRICES
    ),
    "gradient_descent" to GlossaryRichDetail(
        formalDef = "First-order iterative optimization updating θ_{t+1} = θ_t − η∇L(θ_t).",
        symbols = "θ parameters, η learning rate, ∇L gradient",
        commonMisconception = "Zero gradient always means a global minimum — it can be a saddle point or local minimum.",
        whyItMatters = "Scales linearly with parameter count where closed-form inversion is impossible.",
        mlConnection = "Backpropagation supplies ∇L; SGD/Adam turn it into weight updates.",
        relatedTermIds = listOf("gradient", "learning_rate", "adam", "momentum", "saddle_point"),
        relatedLab = LabRoute.CALCULUS
    ),
    "softmax" to GlossaryRichDetail(
        formalDef = "Vector map σ(z)ᵢ = exp(zᵢ) / Σⱼ exp(zⱼ) projecting ℝᴷ onto the open probability simplex.",
        symbols = "z logits, T temperature",
        commonMisconception = "Raw softmax outputs are NOT automatically calibrated real-world confidence.",
        whyItMatters = "Turns unconstrained scores into smooth, differentiable probabilities.",
        mlConnection = "Used in multi-class heads, Transformer attention weights, and LLM token sampling.",
        relatedTermIds = listOf("temperature", "cross_entropy", "attention", "sigmoid"),
        relatedLab = LabRoute.NEURAL_NET
    ),
    "overfitting" to GlossaryRichDetail(
        formalDef = "High variance regime where empirical training error is low while expected test risk is high.",
        commonMisconception = "More training epochs always improve accuracy — after the valley, validation loss rises.",
        whyItMatters = "ML succeeds only when models generalize to unseen inputs.",
        mlConnection = "Mitigated via regularization (L1/L2), dropout, cross-validation, and more data.",
        relatedTermIds = listOf("underfitting", "bias_variance", "regularization", "cross_validation", "dropout"),
        relatedLab = LabRoute.DATASETS
    ),
    "attention" to GlossaryRichDetail(
        formalDef = "Weighted value aggregation where weights come from softmax of scaled query-key inner products.",
        symbols = "Q, K, V ∈ ℝ^{n×d}",
        commonMisconception = "Attention does not care about word order unless positional encoding is added.",
        whyItMatters = "Connects distant tokens in O(1) path length instead of sequential recurrence.",
        mlConnection = "Core mechanism enabling modern LLMs, ViTs, and multimodal foundation models.",
        relatedTermIds = listOf("transformer", "positional_encoding", "softmax", "dot_product"),
        relatedLab = LabRoute.VECTORS
    ),
    "bayes_theorem" to GlossaryRichDetail(
        formalDef = "P(H|E) = P(E|H)P(H) / P(E) connecting posterior, likelihood, prior, and evidence.",
        commonMisconception = "Confusing P(Positive | Disease) with P(Disease | Positive) — the base-rate fallacy.",
        whyItMatters = "Quantifies rational belief updates as new data arrives.",
        mlConnection = "Powers Naive Bayes, MAP estimation (which yields L2 regularization!), and Bayesian inference.",
        relatedTermIds = listOf("conditional_prob", "naive_bayes", "independence"),
        relatedLab = LabRoute.STATS
    )
)
