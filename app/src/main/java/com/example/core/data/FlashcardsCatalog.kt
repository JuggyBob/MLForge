package com.example.core.data

import com.example.core.localization.LText

enum class FlashcardDeckId(val titleEn: String, val titleIt: String) {
    ALL("All Cards", "Tutte"),
    FOUNDATIONS("Foundations", "Fondamenti"),
    LINEAR_ALGEBRA("Linear Algebra", "Algebra Lineare"),
    CALCULUS("Calculus & Opt", "Calcolo e Ott."),
    PROB_STATS("Probability & Stats", "Probabilità e Stat."),
    NUMPY("Python & NumPy", "Python & NumPy"),
    CLASSICAL_ML("Classical ML", "ML Classico"),
    NEURAL_NETS("Neural Networks", "Reti Neurali"),
    MODERN_AI("Modern AI & LLMs", "IA Moderna e LLM"),
    MISTAKES("Common Mistakes", "Errori Comuni")
}

data class RichFlashcard(
    val id: String,
    val deck: FlashcardDeckId,
    val difficulty: Difficulty,
    val front: String,
    val back: String,
    val formula: String? = null,
    val hint: String? = null
)

private fun fc(
    id: String,
    deck: FlashcardDeckId,
    diff: Difficulty,
    front: String,
    back: String,
    formula: String? = null,
    hint: String? = null
) = RichFlashcard(id, deck, diff, front, back, formula, hint)

val richFlashcardsCatalog: List<RichFlashcard> = listOf(
    // Baseline 8 mapped cleanly preserving fc1..fc8 IDs
    fc("fc1", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "What does u · v = 0 mean geometrically?", "The two non-zero vectors are perpendicular (orthogonal, 90° angle).", "u · v = 0", "Think of cos(90°)."),
    fc("fc2", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "When is a 2×2 matrix invertible?", "When its determinant ad − bc is NOT zero.", "det(A) ≠ 0", "Zero area collapse cannot be undone."),
    fc("fc3", FlashcardDeckId.CALCULUS, Difficulty.BEGINNER, "State the gradient descent update rule.", "Subtract learning rate times the gradient to move downhill.", "w ← w − η∇L", "Opposite of steepest climb."),
    fc("fc4", FlashcardDeckId.PROB_STATS, Difficulty.BEGINNER, "What does Z-score standardization do?", "Centers data at mean 0 with standard deviation 1.", "z = (x − μ) / σ", "Shift then scale."),
    fc("fc5", FlashcardDeckId.CLASSICAL_ML, Difficulty.BEGINNER, "Overfitting vs Underfitting?", "Overfitting memorizes noise (fails on test). Underfitting is too simple (fails on both).", null, "Homework vs exam analogy."),
    fc("fc6", FlashcardDeckId.CLASSICAL_ML, Difficulty.BEGINNER, "Why does Logistic Regression use Sigmoid?", "Maps any raw logit (−∞, +∞) smoothly into probability (0, 1).", "σ(z) ∈ (0, 1)", "At z = 0, σ(0) = 0.5."),
    fc("fc7", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "What does Gini impurity = 0 mean?", "Every sample in the node belongs to the exact same class (perfect purity).", "G = 1 − Σ pᵢ²", "1 − 1² = 0."),
    fc("fc8", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "What is the role of Backpropagation?", "Applies the chain rule backward to compute ∂L/∂w for every weight and bias.", "∂L/∂w = (∂L/∂z)(∂z/∂w)", "Local slope multiplication."),

    // Foundations (10)
    fc("fc9", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "In y = mx + b, what do m and b control?", "m is the slope (rate of change per +1 step in x); b is the y-intercept at x = 0.", "y = mx + b"),
    fc("fc10", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "What is ln(eˣ) equal to?", "x — the natural logarithm and exponential cancel each other.", "ln(eˣ) = x"),
    fc("fc11", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "Why do logs convert products into sums?", "Because log(a · b) = log(a) + log(b), preventing underflow in likelihoods.", "log(ab) = log a + log b"),
    fc("fc12", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "How many radians are in 180° and 90°?", "180° = π radians; 90° = π/2 radians.", "π rad = 180°"),
    fc("fc13", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "What is a monotonic function?", "A function that strictly preserves order (never reverses direction); scaling by it keeps argmax unchanged."),
    fc("fc14", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "Why is log(p) negative for probabilities p ∈ (0, 1)?", "Because e⁰ = 1, so numbers smaller than 1 have negative exponents.", "p ∈ (0,1) ⇒ ln p < 0"),
    fc("fc15", FlashcardDeckId.FOUNDATIONS, Difficulty.INTERMEDIATE, "Domain and range of sigmoid σ(x)?", "Domain: (−∞, +∞). Range: (0, 1).", "σ: ℝ → (0, 1)"),
    fc("fc16", FlashcardDeckId.FOUNDATIONS, Difficulty.INTERMEDIATE, "What is function composition (f ∘ g)(x)?", "Apply g first, then feed its output into f: f(g(x)).", "f(g(x))"),
    fc("fc17", FlashcardDeckId.FOUNDATIONS, Difficulty.BEGINNER, "Geometric meaning of |a − b|?", "Distance between points a and b on the number line."),
    fc("fc18", FlashcardDeckId.FOUNDATIONS, Difficulty.INTERMEDIATE, "Why does log-loss heavily punish confident wrong predictions?", "As p → 0⁺, −log(p) → +∞ steeply."),

    // Linear Algebra (12)
    fc("fc19", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "When is matrix multiplication A · B valid?", "When columns of A equal rows of B: (m × k) · (k × n) = (m × n).", "(m×k)(k×n) → (m×n)"),
    fc("fc20", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "Does A · B equal B · A in general?", "No — matrix multiplication is NOT commutative."),
    fc("fc21", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "What is the transpose of a product (AB)ᵀ?", "Reverse the order and transpose each: Bᵀ Aᵀ.", "(AB)ᵀ = BᵀAᵀ"),
    fc("fc22", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.BEGINNER, "Compute the L2 norm of [6, 8].", "√(6² + 8²) = √(36 + 64) = 10.", "‖v‖₂ = 10"),
    fc("fc23", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "Geometric meaning of the determinant det(A)?", "Signed factor by which A scales areas (2D) or volumes (3D); negative flips orientation."),
    fc("fc24", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "Define eigenvector and eigenvalue.", "A non-zero vector whose line direction stays unchanged under A, scaled only by λ.", "Av = λv"),
    fc("fc25", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "What does matrix rank measure?", "Number of linearly independent rows (or columns) — effective output dimension."),
    fc("fc26", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "Formula for cosine similarity?", "(u · v) / (‖u‖₂ ‖v‖₂). Ranges from −1 to +1.", "cos θ"),
    fc("fc27", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "Projection of v onto unit vector û?", "(v · û) û — dot product gives shadow length; multiply by û to orient it.", "(v·û)û"),
    fc("fc28", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.ADVANCED, "What are the three matrices in SVD A = UΣVᵀ?", "U: left singular vectors (rotation), Σ: non-negative singular values (scaling), Vᵀ: right singular vectors (rotation).", "A = UΣVᵀ"),
    fc("fc29", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.INTERMEDIATE, "Why is trace(A) equal to the sum of eigenvalues?", "Sum of diagonal entries equals sum of eigenvalues (basis-invariant).", "tr(A) = Σ λᵢ"),
    fc("fc30", FlashcardDeckId.LINEAR_ALGEBRA, Difficulty.ADVANCED, "Why solve Ax = b via LU/solve instead of computing A⁻¹b?", "Direct solvers are numerically far more stable and ~3× faster than explicit inversion."),

    // Calculus & Optimization (12)
    fc("fc31", FlashcardDeckId.CALCULUS, Difficulty.BEGINNER, "Derivative of f(x) = xⁿ?", "Bring exponent down and subtract 1: n·xⁿ⁻¹.", "nxⁿ⁻¹"),
    fc("fc32", FlashcardDeckId.CALCULUS, Difficulty.BEGINNER, "Derivative of sigmoid σ(x)?", "σ(x) · (1 − σ(x)). Peaks at 0.25 when x = 0.", "σ'(x) = σ(1−σ)"),
    fc("fc33", FlashcardDeckId.CALCULUS, Difficulty.BEGINNER, "Which direction does the gradient ∇f point?", "Direction of steepest uphill ascent (maximum local increase)."),
    fc("fc34", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "What happens if learning rate η is too large?", "Updates overshoot the valley and loss oscillates or diverges to infinity."),
    fc("fc35", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "What does the chain rule state?", "For y = f(g(x)), dy/dx = f'(g(x)) · g'(x).", "dy/dx = (dy/du)(du/dx)"),
    fc("fc36", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "What is a saddle point?", "A flat spot (∇f = 0) that rises in some directions and falls in others."),
    fc("fc37", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "Why is convexity loved in optimization?", "Any local minimum of a convex function is automatically the global minimum."),
    fc("fc38", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "How does Momentum improve SGD?", "Accumulates an exponential moving average of gradients to dampen zig-zagging.", "v ← βv + ∇L"),
    fc("fc39", FlashcardDeckId.CALCULUS, Difficulty.ADVANCED, "What two moving averages does Adam track?", "First moment (mean gradient, like momentum) and second moment (squared gradient, for adaptive scaling)."),
    fc("fc40", FlashcardDeckId.CALCULUS, Difficulty.ADVANCED, "Difference between Jacobian and Hessian?", "Jacobian holds 1st partial derivatives; Hessian holds 2nd partial derivatives (curvature)."),
    fc("fc41", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "Taylor linear approximation of f near a?", "f(x) ≈ f(a) + f'(a)(x − a).", "f(a)+f'(a)(x−a)"),
    fc("fc42", FlashcardDeckId.CALCULUS, Difficulty.INTERMEDIATE, "Why use mini-batch SGD instead of full-batch GD?", "Faster noisy updates, better GPU memory efficiency, and noise helps escape sharp minima."),

    // Probability & Stats (12)
    fc("fc43", FlashcardDeckId.PROB_STATS, Difficulty.BEGINNER, "68–95–99.7 rule for Normal distribution?", "About 68% within ±1σ, 95% within ±2σ, and 99.7% within ±3σ of mean μ."),
    fc("fc44", FlashcardDeckId.PROB_STATS, Difficulty.BEGINNER, "Variance vs Standard Deviation?", "Variance is average squared deviation (σ²); std dev is its square root (σ, original units)."),
    fc("fc45", FlashcardDeckId.PROB_STATS, Difficulty.BEGINNER, "State Bayes' Theorem.", "Posterior equals Likelihood × Prior divided by Evidence.", "P(A|B)=P(B|A)P(A)/P(B)"),
    fc("fc46", FlashcardDeckId.PROB_STATS, Difficulty.BEGINNER, "Does correlation r = 0.9 prove causation?", "No — correlation measures linear association, not cause-and-effect."),
    fc("fc47", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "When are two events A and B independent?", "When P(A ∩ B) = P(A) · P(B), so knowing B does not change P(A)."),
    fc("fc48", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "Why prefer median & IQR over mean & std for skewed data?", "Median and IQR are robust to extreme outliers."),
    fc("fc49", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "What does the Central Limit Theorem say?", "Sample means of i.i.d. draws approach a Normal distribution as sample size n grows."),
    fc("fc50", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "What does a p-value actually mean?", "Probability of observing data at least as extreme IF the null hypothesis H₀ were true."),
    fc("fc51", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "Entropy of a fair coin vs a biased 100%-heads coin?", "Fair coin: 1 bit (max uncertainty). Certain coin: 0 bits (no surprise).", "H = −Σ p log₂ p"),
    fc("fc52", FlashcardDeckId.PROB_STATS, Difficulty.ADVANCED, "What is KL divergence D_KL(P ‖ Q)?", "Extra surprise when using distribution Q to approximate true distribution P. Always ≥ 0.", "Σ P log(P/Q)"),
    fc("fc53", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "What does Bessel's correction (n − 1) fix?", "Corrects downward bias when estimating population variance from a small sample."),
    fc("fc54", FlashcardDeckId.PROB_STATS, Difficulty.INTERMEDIATE, "Difference between PDF and PMF?", "PMF gives exact probabilities for discrete outcomes; PDF gives density for continuous values (integrate for probability)."),

    // Python & NumPy (12)
    fc("fc55", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "In NumPy, what does `axis=0` collapse?", "Rows — produces one summary value per column."),
    fc("fc56", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "Difference between `A * B` and `A @ B`?", "`*` multiplies elementwise (Hadamard). `@` performs matrix multiplication."),
    fc("fc57", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "Are shapes `(4, 3)` and `(3,)` broadcast-compatible?", "Yes — trailing axis 3 matches, so `(3,)` stretches across all 4 rows."),
    fc("fc58", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "Why use `keepdims=True` in `np.sum(X, axis=1, keepdims=True)`?", "Preserves shape `(m, 1)` instead of `(m,)` so `X / row_sums` broadcasts cleanly."),
    fc("fc59", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "What does `x[::-1]` return?", "A reversed view of 1D array `x`."),
    fc("fc60", FlashcardDeckId.NUMPY, Difficulty.INTERMEDIATE, "How to extract all positive elements from `x`?", "`x[x > 0]` using boolean masking."),
    fc("fc61", FlashcardDeckId.NUMPY, Difficulty.INTERMEDIATE, "How to find indices of top-3 largest values in `s`?", "`np.argsort(s)[::-1][:3]`."),
    fc("fc62", FlashcardDeckId.NUMPY, Difficulty.INTERMEDIATE, "How to one-hot encode labels `y` for C classes?", "`np.eye(C)[y]`."),
    fc("fc63", FlashcardDeckId.NUMPY, Difficulty.INTERMEDIATE, "Why subtract `np.max(z)` before `np.exp(z)` in softmax?", "Prevents floating-point overflow while leaving output probabilities mathematically identical."),
    fc("fc64", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "What does `flat.reshape(-1, 2)` mean?", "Infer the first dimension automatically so total elements divide evenly into 2 columns."),
    fc("fc65", FlashcardDeckId.NUMPY, Difficulty.BEGINNER, "What does `np.nanmean(x)` do?", "Computes the arithmetic mean while ignoring any `np.nan` entries."),
    fc("fc66", FlashcardDeckId.NUMPY, Difficulty.INTERMEDIATE, "Why prefer vectorized NumPy over Python `for` loops?", "Operations execute in compiled contiguous C/BLAS loops without per-element interpreter overhead."),

    // Classical ML (12)
    fc("fc67", FlashcardDeckId.CLASSICAL_ML, Difficulty.BEGINNER, "Supervised vs Unsupervised learning?", "Supervised learns from labeled pairs (x, y). Unsupervised discovers structure in unlabeled x."),
    fc("fc68", FlashcardDeckId.CLASSICAL_ML, Difficulty.BEGINNER, "What is the purpose of a validation set vs test set?", "Validation tunes hyperparameters; test set is held untouched for final unbiased evaluation."),
    fc("fc69", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "Ridge (L2) vs Lasso (L1) regularization?", "Ridge shrinks weights smoothly toward 0. Lasso drives some weights to EXACT zero (sparsity)."),
    fc("fc70", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "Why is accuracy misleading on 99%/1% imbalanced classes?", "Always predicting the majority class gets 99% accuracy while missing every minority case."),
    fc("fc71", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "Define Precision and Recall.", "Precision = TP/(TP+FP) (how pure positives are). Recall = TP/(TP+FN) (how many positives found)."),
    fc("fc72", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "Why does F1 use harmonic mean instead of regular average?", "Harmonic mean stays low if EITHER precision or recall is very poor.", "2PR/(P+R)"),
    fc("fc73", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "How does KNN predict?", "Majority vote (or average) of the K closest training points by distance."),
    fc("fc74", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "Why MUST you scale features before KNN, SVM, or PCA?", "Large-magnitude features otherwise dominate distance and variance calculations."),
    fc("fc75", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "How does K-Means iterate?", "1) Assign each point to nearest centroid. 2) Recompute each centroid as the mean of its assigned points."),
    fc("fc76", FlashcardDeckId.CLASSICAL_ML, Difficulty.ADVANCED, "Bagging (Random Forest) vs Boosting (XGBoost)?", "Bagging averages parallel independent models to lower variance; Boosting fits sequential trees on residuals to lower bias."),
    fc("fc77", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "What is the margin in an SVM?", "Distance from the decision boundary to the nearest points (support vectors)."),
    fc("fc78", FlashcardDeckId.CLASSICAL_ML, Difficulty.INTERMEDIATE, "What causes data leakage in preprocessing?", "Fitting scalers/imputers or feature selectors on the full dataset before splitting train/test."),

    // Neural Networks (10)
    fc("fc79", FlashcardDeckId.NEURAL_NETS, Difficulty.BEGINNER, "Why can't a single linear perceptron solve XOR?", "XOR is not linearly separable — no single straight line separates (0,0),(1,1) from (0,1),(1,0)."),
    fc("fc80", FlashcardDeckId.NEURAL_NETS, Difficulty.BEGINNER, "Why are nonlinear activations required between layers?", "Without them, stacked linear layers collapse into a single matrix multiply W₂W₁x."),
    fc("fc81", FlashcardDeckId.NEURAL_NETS, Difficulty.BEGINNER, "ReLU formula and main advantage?", "max(0, z). Constant gradient 1 for z > 0 avoids saturation and trains much faster than sigmoid."),
    fc("fc82", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "What causes the vanishing gradient problem?", "Multiplying many derivatives < 1 (like sigmoid ≤ 0.25) shrinks early-layer gradients exponentially."),
    fc("fc83", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "How do residual skip connections (x + F(x)) help deep nets?", "Create a direct gradient highway so ∂(x + F(x))/∂x = 1 + ∂F/∂x never vanishes easily."),
    fc("fc84", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "How does Dropout work during training vs inference?", "Randomly zeroes units during training; keeps all active (scaled) during inference."),
    fc("fc85", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "BatchNorm vs LayerNorm?", "BatchNorm normalizes across the batch dimension; LayerNorm normalizes across features of each single example."),
    fc("fc86", FlashcardDeckId.NEURAL_NETS, Difficulty.BEGINNER, "Difference between Epoch, Batch, and Iteration?", "Epoch: full dataset pass. Batch: subset processed together. Iteration: one gradient update step."),
    fc("fc87", FlashcardDeckId.NEURAL_NETS, Difficulty.INTERMEDIATE, "What does gradient clipping solve?", "Prevents exploding gradients by capping gradient norm or element magnitude."),
    fc("fc88", FlashcardDeckId.NEURAL_NETS, Difficulty.ADVANCED, "Why is Xavier/He initialization crucial?", "Keeps activation and gradient variances stable across depth from step 0."),

    // Modern AI & Transformers (8)
    fc("fc89", FlashcardDeckId.MODERN_AI, Difficulty.INTERMEDIATE, "Write the scaled dot-product attention formula.", "softmax(QKᵀ / √dₖ) · V.", "softmax(QKᵀ/√dₖ)V"),
    fc("fc90", FlashcardDeckId.MODERN_AI, Difficulty.INTERMEDIATE, "Why divide QKᵀ by √dₖ before softmax?", "Prevents large dot products from pushing softmax into flat zero-gradient regions."),
    fc("fc91", FlashcardDeckId.MODERN_AI, Difficulty.INTERMEDIATE, "Why do Transformers need positional encoding?", "Self-attention is permutation-invariant — without positions it cannot distinguish word order."),
    fc("fc92", FlashcardDeckId.MODERN_AI, Difficulty.BEGINNER, "What does Temperature T do to softmax sampling?", "T < 1 sharpens toward the top token; T > 1 flattens probabilities for more diversity."),
    fc("fc93", FlashcardDeckId.MODERN_AI, Difficulty.BEGINNER, "What is an embedding?", "Dense learned numeric vector encoding semantic similarity in continuous space."),
    fc("fc94", FlashcardDeckId.MODERN_AI, Difficulty.INTERMEDIATE, "What is causal masking in decoder LLMs?", "Setting future upper-triangular attention logits to −∞ so tokens cannot peek ahead."),
    fc("fc95", FlashcardDeckId.MODERN_AI, Difficulty.INTERMEDIATE, "How does RAG reduce hallucinations?", "Retrieves relevant external passages via vector search and grounds generation on them."),
    fc("fc96", FlashcardDeckId.MODERN_AI, Difficulty.ADVANCED, "Core idea behind LoRA fine-tuning?", "Freeze base weights W and train a tiny low-rank update ΔW = BA where rank r ≪ d."),

    // Common Mistakes (8)
    fc("fc97", FlashcardDeckId.MISTAKES, Difficulty.BEGINNER, "Trap: Using `A * B` for matrix multiplication in NumPy.", "Use `A @ B` or `np.matmul(A, B)`. `*` always multiplies elementwise."),
    fc("fc98", FlashcardDeckId.MISTAKES, Difficulty.BEGINNER, "Trap: Calling `scaler.fit_transform(X)` before train/test split.", "Fit scaler on `X_train` ONLY, then `.transform(X_test)` to avoid data leakage."),
    fc("fc99", FlashcardDeckId.MISTAKES, Difficulty.INTERMEDIATE, "Trap: Calling `np.sum(P, axis=0)` expecting row sums.", "`axis=0` collapses rows (giving column sums). Use `axis=1` for row sums."),
    fc("fc100", FlashcardDeckId.MISTAKES, Difficulty.INTERMEDIATE, "Trap: High training accuracy (99%) means a great model.", "Always check validation/test error — high train accuracy often hides severe overfitting."),
    fc("fc101", FlashcardDeckId.MISTAKES, Difficulty.INTERMEDIATE, "Trap: Interpreting p = 0.03 as '97% chance the hypothesis is true'.", "p-value assumes H₀ is true and measures extremity of observed data, NOT P(H₀ | data)."),
    fc("fc102", FlashcardDeckId.MISTAKES, Difficulty.INTERMEDIATE, "Trap: Taking `np.log(0)` inside cross-entropy loss.", "Always clip probabilities to `[ε, 1−ε]` or use fused log-softmax for numerical stability."),
    fc("fc103", FlashcardDeckId.MISTAKES, Difficulty.BEGINNER, "Trap: Confusing parameter with hyperparameter.", "Parameters (weights w, b) are learned from data; hyperparameters (η, K, λ) are chosen before training."),
    fc("fc104", FlashcardDeckId.MISTAKES, Difficulty.INTERMEDIATE, "Trap: Forgetting that correlation ≠ causation.", "Hidden confounding variables often drive both correlated trends simultaneously.")
)
