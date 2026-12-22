package com.example.core.numpy

import com.example.core.data.Difficulty

private fun bhArr1(vararg xs: Double, dtype: String = "float64") =
    NDArray(xs, intArrayOf(xs.size), dtype)

private fun bhArr2(rows: Int, cols: Int, vararg xs: Double, dtype: String = "float64") =
    NDArray(xs, intArrayOf(rows, cols), dtype)

/**
 * 14 realistic ML/NumPy debugging Bug Hunt exercises covering:
 * - Broadcasting / shape / axis bugs
 * - Data leakage (train/test scaling & target leak)
 * - Numerical stability (log(0), unshifted softmax, zero division)
 * - PCA misuse (uncentered covariance matrix, wrong normalization)
 * - Linear algebra & matrix multiplication order
 * - ML training / MSE loss normalization / probability thresholding
 */
val numPyBugHunts: List<NumPyExercise> = listOf(
    NumPyExercise(
        id = "bh01",
        title = "Fix Silent (N, 1) + (N,) Broadcast Expansion",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.BEGINNER,
        prompt = "Element-wise subtract target vector `y` from predictions `y_hat` (both shape `(4, 1)` or aligned 1D). Currently `(4, 1) - (4,)` silently broadcasts into a 4×4 grid!",
        starterCode = "import numpy as np\n\ny_hat = np.array([[2.0], [4.0], [6.0], [8.0]])\ny = np.array([1.0, 3.0, 5.0, 7.0])\n# BUG: (4, 1) - (4,) expands into a 4x4 matrix instead of 4 residuals!\nerr = y_hat - y\nmse = np.mean(err ** 2)\n",
        solutionCode = "import numpy as np\n\ny_hat = np.array([[2.0], [4.0], [6.0], [8.0]])\ny = np.array([1.0, 3.0, 5.0, 7.0]).reshape(-1, 1)\nerr = y_hat - y\nmse = np.mean(err ** 2)",
        testCases = listOf(
            NumPyTestCase("err is shape (4, 1) or (4,) all 1.0", assertionCode = "assert err.shape == (4, 1) or err.shape == (4,)", targetVar = "mse", expectedScalar = 1.0, atol = 1e-6),
            NumPyTestCase("err values all 1.0", targetVar = "err", expectedArray = bhArr2(4, 1, 1.0, 1.0, 1.0, 1.0))
        ),
        hints = listOf(
            "Check `err.shape`: `(4, 1) - (4,)` aligns `(4,)` as `(1, 4)` and creates `(4, 4)`!",
            "Reshape `y` to `(-1, 1)` (or flatten `y_hat`) so both arrays have shape `(4, 1)`."
        ),
        explanation = "One of the most infamous silent NumPy ML bugs: subtracting a `(N,)` label vector from `(N, 1)` network outputs broadcasts to `(N, N)` and computes pairwise differences instead of sample-wise residuals.",
        numpyFunctions = listOf("reshape", "broadcasting"),
        mathConcept = "Tensor shape alignment in loss computation",
        mlConnection = "Silent `(B, 1) - (B,)` MSE bugs frequently ruin regression training without throwing any error.",
        isBugHunt = true,
        bugSymptom = "mse evaluates to 11.0 instead of 1.0 because err became 4×4.",
        expectedBehavior = "err should have shape (4, 1) with residuals [1, 1, 1, 1] and mse == 1.0."
    ),
    NumPyExercise(
        id = "bh02",
        title = "Fix Column vs Row Softmax Axis Bug",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Compute row-wise probabilities `probs` for a batch of 2 samples × 3 classes (`logits.shape == (2, 3)`). Currently normalization divides by column sums instead of row sums.",
        starterCode = "import numpy as np\n\ndef row_softmax(logits):\n    shifted = logits - np.max(logits, axis=0, keepdims=True)\n    exps = np.exp(shifted)\n    return exps / np.sum(exps, axis=0, keepdims=True)\n\nL = np.array([[1.0, 1.0, 1.0], [0.0, 0.0, 2.0]])\nprobs = row_softmax(L)\n",
        solutionCode = "import numpy as np\n\ndef row_softmax(logits):\n    shifted = logits - np.max(logits, axis=1, keepdims=True)\n    exps = np.exp(shifted)\n    return exps / np.sum(exps, axis=1, keepdims=True)\n\nL = np.array([[1.0, 1.0, 1.0], [0.0, 0.0, 2.0]])\nprobs = row_softmax(L)",
        testCases = listOf(
            NumPyTestCase("each row sums to 1.0", targetVar = "probs", expectedArray = bhArr2(2, 3, 1.0 / 3.0, 1.0 / 3.0, 1.0 / 3.0, 0.10650698, 0.10650698, 0.78698604), atol = 1e-4),
            NumPyTestCase("hidden uniform row test", assertionCode = "r = row_softmax(np.array([[2.0, 2.0], [5.0, 5.0]]))\nassert abs(r[0, 0] - 0.5) < 1e-5 and abs(r[1, 1] - 0.5) < 1e-5")
        ),
        hints = listOf(
            "Batch rows represent independent samples; classes sit along `axis=1`.",
            "Change `axis=0` to `axis=1` in BOTH `np.max` and `np.sum`."
        ),
        explanation = "Along `axis=0`, probabilities sum across different samples rather than across the 3 classes of each sample!",
        numpyFunctions = listOf("np.max", "np.sum", "axis=1", "keepdims=True"),
        mathConcept = "Row-stochastic softmax normalization",
        mlConnection = "Multi-class probability heads in classifiers and attention rows.",
        isBugHunt = true,
        bugSymptom = "Columns sum to 1 instead of rows, giving uniform 1/3 row failure.",
        expectedBehavior = "Each sample row in `probs` sums to 1.0."
    ),
    NumPyExercise(
        id = "bh03",
        title = "Eliminate Train-Test Data Leakage in Scaling",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Fix the standardization pipeline so `X_test_scaled` is standardized using ONLY `X_train`'s mean and standard deviation—never peeking at test statistics!",
        starterCode = "import numpy as np\n\nX_train = np.array([10.0, 20.0, 30.0])\nX_test = np.array([100.0, 120.0])\n# BUG: computes mean & std across concatenated train + test!\nX_all = np.concatenate([X_train, X_test])\nmu = np.mean(X_all)\nsigma = np.std(X_all)\nX_train_scaled = (X_train - mu) / sigma\nX_test_scaled = (X_test - mu) / sigma\n",
        solutionCode = "import numpy as np\n\nX_train = np.array([10.0, 20.0, 30.0])\nX_test = np.array([100.0, 120.0])\nmu = np.mean(X_train)\nsigma = np.std(X_train)\nX_train_scaled = (X_train - mu) / sigma\nX_test_scaled = (X_test - mu) / sigma",
        testCases = listOf(
            NumPyTestCase("X_train_scaled zero-mean unit-std", targetVar = "X_train_scaled", expectedArray = bhArr1(-1.22474487, 0.0, 1.22474487), atol = 1e-4),
            NumPyTestCase("X_test_scaled uses train mu=20, sigma=8.165", targetVar = "X_test_scaled", expectedArray = bhArr1(9.79795897, 12.24744871), atol = 1e-3)
        ),
        hints = listOf(
            "Fit `mu` and `sigma` exclusively on `X_train`.",
            "Remove `X_all` and compute `mu = np.mean(X_train)`, `sigma = np.std(X_train)`."
        ),
        explanation = "Using test mean/variance leaks future distribution information into preprocessing, yielding overly optimistic validation scores that fail in production.",
        numpyFunctions = listOf("np.mean", "np.std"),
        mathConcept = "Out-of-sample statistics",
        mlConnection = "Prevents train/test preprocessing data leakage.",
        isBugHunt = true,
        bugSymptom = "Test distribution shifts train mean from 20 to 56, leaking test range.",
        expectedBehavior = "Both train and test splits are transformed with X_train's statistics (mu=20)."
    ),
    NumPyExercise(
        id = "bh04",
        title = "Fix Log(0) NaN / Inf in Cross-Entropy",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "The binary cross-entropy loss below crashes or yields `inf`/`nan` when predicted probabilities equal `0.0` or `1.0`. Clip predictions safely to `[1e-12, 1.0 - 1e-12]`.",
        starterCode = "import numpy as np\n\ndef bce_loss(y_true, y_pred):\n    # BUG: log(0) when y_pred is 0.0 or 1.0!\n    return -np.mean(y_true * np.log(y_pred) + (1.0 - y_true) * np.log(1.0 - y_pred))\n\ny = np.array([1.0, 0.0, 1.0])\np = np.array([0.9, 0.0, 1.0])\nloss = bce_loss(y, p)\n",
        solutionCode = "import numpy as np\n\ndef bce_loss(y_true, y_pred):\n    p_safe = np.clip(y_pred, 1e-12, 1.0 - 1e-12)\n    return -np.mean(y_true * np.log(p_safe) + (1.0 - y_true) * np.log(1.0 - p_safe))\n\ny = np.array([1.0, 0.0, 1.0])\np = np.array([0.9, 0.0, 1.0])\nloss = bce_loss(y, p)",
        testCases = listOf(
            NumPyTestCase("loss is finite ≈ 0.03512", targetVar = "loss", expectedScalar = 0.03512017, atol = 1e-4),
            NumPyTestCase("confident wrong prediction stays finite", assertionCode = "bad = bce_loss(np.array([1.0]), np.array([0.0]))\nassert bad > 20.0 and bad < 35.0")
        ),
        hints = listOf(
            "Wrap `y_pred` with `np.clip(y_pred, 1e-12, 1.0 - 1e-12)` before taking `np.log`.",
            "Remember `0.0 * log(0.0)` produces `NaN` in IEEE floating-point!"
        ),
        explanation = "In floating-point arithmetic, `0.0 * (-inf) == NaN`! Clipping predicted probabilities away from 0 and 1 keeps cross-entropy well-defined everywhere.",
        numpyFunctions = listOf("np.clip", "np.log"),
        mathConcept = "Numerical stability of logarithms",
        mlConnection = "Prevents `NaN` training collapse in binary/multi-class classifiers.",
        isBugHunt = true,
        bugSymptom = "Unclipped p=0.0 and p=1.0 trigger 0 * -inf = NaN in IEEE floats.",
        expectedBehavior = "Probabilities are clipped so bce_loss returns finite ≈ 0.03512."
    ),
    NumPyExercise(
        id = "bh05",
        title = "Prevent Softmax Exponential Overflow",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Large logits `[1000.0, 1001.0]` overflow `np.exp` to `inf / inf = NaN`. Subtract the max logit before exponentiating!",
        starterCode = "import numpy as np\n\ndef stable_softmax(z):\n    # BUG: overflows when logits are large!\n    e = np.exp(z)\n    return e / np.sum(e)\n\nz = np.array([1000.0, 1001.0, 1000.0])\np = stable_softmax(z)\n",
        solutionCode = "import numpy as np\n\ndef stable_softmax(z):\n    shifted = z - np.max(z)\n    e = np.exp(shifted)\n    return e / np.sum(e)\n\nz = np.array([1000.0, 1001.0, 1000.0])\np = stable_softmax(z)",
        testCases = listOf(
            NumPyTestCase("finite softmax on large logits", targetVar = "p", expectedArray = bhArr1(0.21194156, 0.57611688, 0.21194156), atol = 1e-4),
            NumPyTestCase("still handles small/negative logits", assertionCode = "q = stable_softmax(np.array([-500.0, -500.0]))\nassert abs(q[0] - 0.5) < 1e-5")
        ),
        hints = listOf(
            "Because `exp(z - c) / sum(exp(z - c)) == exp(z) / sum(exp(z))`, subtracting `np.max(z)` changes no mathematical value!",
            "Compute `shifted = z - np.max(z)` first."
        ),
        explanation = "Subtracting `max(z)` shifts the largest exponent to `0` (`exp(0) = 1`), completely eliminating overflow and underflow-to-zero simultaneously.",
        numpyFunctions = listOf("np.max", "np.exp", "np.sum"),
        mathConcept = "Shift-invariance of softmax",
        mlConnection = "Essential in Transformer attention and deep logits layers.",
        isBugHunt = true,
        bugSymptom = "exp(1000) overflows float64 to Infinity, making inf/inf = NaN.",
        expectedBehavior = "Logits shift by max(z) cleanly yielding [0.212, 0.576, 0.212]."
    ),
    NumPyExercise(
        id = "bh06",
        title = "Zero-Variance Division Epsilon Guard",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.BEGINNER,
        prompt = "Column 1 of `X` is constant (`[5, 5, 5]`), so `std == 0` causes division by zero! Protect the denominator using `eps = 1e-8` (or replace zero stds with `1.0`).",
        starterCode = "import numpy as np\n\nX = np.array([[1.0, 5.0], [2.0, 5.0], [3.0, 5.0]])\nmu = np.mean(X, axis=0)\nsigma = np.std(X, axis=0)\n# BUG: divides constant column by 0 -> NaN!\nX_norm = (X - mu) / sigma\n",
        solutionCode = "import numpy as np\n\nX = np.array([[1.0, 5.0], [2.0, 5.0], [3.0, 5.0]])\nmu = np.mean(X, axis=0)\nsigma = np.std(X, axis=0)\nsigma_safe = np.where(sigma == 0.0, 1.0, sigma)\nX_norm = (X - mu) / sigma_safe",
        testCases = listOf(
            NumPyTestCase("constant column becomes 0.0 safely", targetVar = "X_norm", expectedArray = bhArr2(3, 2, -1.22474487, 0.0, 0.0, 0.0, 1.22474487, 0.0), atol = 1e-4)
        ),
        hints = listOf(
            "When `X - mu` is already `0.0` for constant features, dividing by `1.0` keeps `0.0` cleanly without NaNs.",
            "Use `sigma_safe = np.where(sigma == 0.0, 1.0, sigma)` or `sigma + 1e-8`."
        ),
        explanation = "Constant features in tabular datasets or blank pixels in image batches produce zero standard deviation and silently generate NaNs if unguarded.",
        numpyFunctions = listOf("np.where", "np.std", "np.mean"),
        mathConcept = "Safe feature standardization",
        mlConnection = "Used inside StandardScaler and BatchNorm/LayerNorm epsilon denominators.",
        isBugHunt = true,
        bugSymptom = "0.0 / 0.0 in constant column 1 yields NaN across the feature matrix.",
        expectedBehavior = "Column 0 is z-scored and constant column 1 becomes [0, 0, 0] with no NaNs."
    ),
    NumPyExercise(
        id = "bh07",
        title = "Fix Missing Mean-Centering in PCA Covariance",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.ADVANCED,
        prompt = "PCA requires the sample covariance matrix of MEAN-CENTERED data `(X - mean)^T (X - mean) / (N - 1)`. The buggy code passes uncentered `X` directly into `X.T @ X`!",
        starterCode = "import numpy as np\n\nX = np.array([[100.0, 200.0], [102.0, 204.0], [104.0, 208.0]])\n# BUG: computes uncentered second moment instead of covariance around the mean!\ncov = (X.T @ X) / (X.shape[0] - 1)\n",
        solutionCode = "import numpy as np\n\nX = np.array([[100.0, 200.0], [102.0, 204.0], [104.0, 208.0]])\nX_centered = X - np.mean(X, axis=0, keepdims=True)\ncov = (X_centered.T @ X_centered) / (X.shape[0] - 1)",
        testCases = listOf(
            NumPyTestCase("centered covariance [[4, 8], [8, 16]]", targetVar = "cov", expectedArray = bhArr2(2, 2, 4.0, 8.0, 8.0, 16.0), atol = 1e-4)
        ),
        hints = listOf(
            "Subtract column means `np.mean(X, axis=0, keepdims=True)` from `X` BEFORE `X.T @ X`.",
            "Here means are `[102, 204]`, so `X_centered = [[-2,-4],[0,0],[2,4]]`."
        ),
        explanation = "Without centering, PC1 points from the origin toward the dataset mean `(102, 204)` instead of capturing actual variance around the cloud center!",
        numpyFunctions = listOf("np.mean", "@", ".T"),
        mathConcept = "Centered sample covariance matrix",
        mlConnection = "Forgetting to center before SVD/PCA is a classic dimensionality-reduction error.",
        isBugHunt = true,
        bugSymptom = "Uncentered X.T @ X inflates covariance into [~15600, ~31200] dominated by feature offset.",
        expectedBehavior = "Centered covariance matrix equals [[4.0, 8.0], [8.0, 16.0]]."
    ),
    NumPyExercise(
        id = "bh08",
        title = "Fix Target Leakage in Feature Matrix",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.BEGINNER,
        prompt = "Column index 2 of `raw` is actually the target `y` that accidentally got included inside feature matrix `X_feats`! Remove column 2 so `X_feats` only keeps columns 0 and 1.",
        starterCode = "import numpy as np\n\n# Columns: [area_m2, rooms, price_target]\nraw = np.array([[50.0, 2.0, 150.0], [80.0, 3.0, 240.0], [100.0, 4.0, 310.0]])\n# BUG: includes target price column in X_feats!\nX_feats = raw[:, :3]\ny = raw[:, 2]\n",
        solutionCode = "import numpy as np\n\nraw = np.array([[50.0, 2.0, 150.0], [80.0, 3.0, 240.0], [100.0, 4.0, 310.0]])\nX_feats = raw[:, :2]\ny = raw[:, 2]",
        testCases = listOf(
            NumPyTestCase("X_feats has only 2 columns", targetVar = "X_feats", expectedArray = bhArr2(3, 2, 50.0, 2.0, 80.0, 3.0, 100.0, 4.0))
        ),
        hints = listOf(
            "Slice columns `0` and `1` with `raw[:, :2]` instead of `raw[:, :3]`.",
            "Double check `X_feats.shape` should be `(3, 2)`."
        ),
        explanation = "Leaving the target column inside features gives 100% training R² while crashing completely at inference time when the target is unknown.",
        numpyFunctions = listOf("2D slicing"),
        mathConcept = "Feature-target separation",
        mlConnection = "Prevents direct target leakage when slicing tabular datasets.",
        isBugHunt = true,
        bugSymptom = "X_feats contains the price label in column 2.",
        expectedBehavior = "X_feats has shape (3, 2) with only input features."
    ),
    NumPyExercise(
        id = "bh09",
        title = "Fix Linear Layer W @ x Matrix Multiply Order",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Given batch `X` of shape `(2, 3)` (2 samples, 3 features) and layer weights `W` of shape `(3, 4)` (3 inputs -> 4 hidden units) plus bias `b` of shape `(4,)`, fix the forward pass `H`.",
        starterCode = "import numpy as np\n\nX = np.array([[1.0, 2.0, 0.0], [0.0, 1.0, 3.0]])  # (2, 3)\nW = np.array([[1.0, 0.0, 1.0, 0.0], [0.0, 1.0, 0.0, 1.0], [1.0, 1.0, 0.0, 0.0]])  # (3, 4)\nb = np.array([0.5, 0.5, 0.5, 0.5])\n# BUG: wrong matrix multiplication order crashes with dimension mismatch!\nH = W @ X + b\n",
        solutionCode = "import numpy as np\n\nX = np.array([[1.0, 2.0, 0.0], [0.0, 1.0, 3.0]])\nW = np.array([[1.0, 0.0, 1.0, 0.0], [0.0, 1.0, 0.0, 1.0], [1.0, 1.0, 0.0, 0.0]])\nb = np.array([0.5, 0.5, 0.5, 0.5])\nH = X @ W + b",
        testCases = listOf(
            NumPyTestCase("H has shape (2, 4) with right sums", targetVar = "H", expectedArray = bhArr2(2, 4, 1.5, 2.5, 1.5, 2.5, 3.5, 4.5, 0.5, 1.5))
        ),
        hints = listOf(
            "Check inner dimensions: `(2, 3) @ (3, 4) -> (2, 4)` aligns nicely with `b` of shape `(4,)`!",
            "Replace `W @ X` with `X @ W`."
        ),
        explanation = "In batch-first ML (`X` rows = samples), linear forward pass is `X @ W + b`, matching `(B, in) @ (in, out) + (out,)` -> `(B, out)`.",
        numpyFunctions = listOf("@", "broadcasting"),
        mathConcept = "Linear layer batch matmul",
        mlConnection = "Matches PyTorch `nn.Linear` and Dense layer conventions.",
        isBugHunt = true,
        bugSymptom = "`W @ X` tries (3, 4) @ (2, 3) and throws shape mismatch.",
        expectedBehavior = "H evaluates cleanly to shape (2, 4)."
    ),
    NumPyExercise(
        id = "bh10",
        title = "Fix Inverted L2 Normalization Axis",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Normalize each ROW embedding vector in `E` (`shape=(2, 2)`) to unit L2 norm `||v||_2 = 1.0`. Currently `np.sqrt(np.sum(E**2, axis=0))` normalizes across columns instead!",
        starterCode = "import numpy as np\n\nE = np.array([[3.0, 4.0], [5.0, 12.0]])\n# BUG: computes column norms instead of row norms and loses keepdims!\nnorms = np.sqrt(np.sum(E ** 2, axis=0))\nE_unit = E / norms\n",
        solutionCode = "import numpy as np\n\nE = np.array([[3.0, 4.0], [5.0, 12.0]])\nnorms = np.sqrt(np.sum(E ** 2, axis=1, keepdims=True))\nE_unit = E / norms",
        testCases = listOf(
            NumPyTestCase("row norms equal [1.0, 1.0]", targetVar = "E_unit", expectedArray = bhArr2(2, 2, 0.6, 0.8, 5.0 / 13.0, 12.0 / 13.0), atol = 1e-4)
        ),
        hints = listOf(
            "Use `axis=1` to sum squares across each row's features.",
            "Keep `keepdims=True` so `norms` has shape `(2, 1)` rather than `(2,)`!"
        ),
        explanation = "Without `keepdims=True`, dividing `(2, 2)` by `(2,)` broadcasts along the WRONG dimension—scaling columns by row norms!",
        numpyFunctions = listOf("np.sum", "np.sqrt", "keepdims=True"),
        mathConcept = "Unit sphere projection",
        mlConnection = "Pre-step for cosine similarity in retrieval and Transformer embeddings.",
        isBugHunt = true,
        bugSymptom = "Column sums normalize columns instead of each embedding row.",
        expectedBehavior = "Row 0 becomes [0.6, 0.8] and Row 1 becomes [5/13, 12/13]."
    ),
    NumPyExercise(
        id = "bh11",
        title = "Fix Missing 1/N Factor in Gradient Descent Step",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "For MSE `L(w) = mean((y_hat - y)**2)`, the exact derivative w.r.t. `w` is `(2 / N) * sum((w*x - y)*x)`. The buggy update forgets `/ N`, causing overshooting!",
        starterCode = "import numpy as np\n\nx = np.array([1.0, 2.0, 3.0, 4.0])\ny = np.array([2.0, 4.0, 6.0, 8.0])\nw = 0.0\nlr = 0.1\nN = x.shape[0]\nfor _ in range(30):\n    err = w * x - y\n    # BUG: sum without dividing by N makes effective lr 4x too large!\n    grad = 2.0 * np.sum(err * x)\n    w = w - lr * grad\n",
        solutionCode = "import numpy as np\n\nx = np.array([1.0, 2.0, 3.0, 4.0])\ny = np.array([2.0, 4.0, 6.0, 8.0])\nw = 0.0\nlr = 0.1\nN = x.shape[0]\nfor _ in range(30):\n    err = w * x - y\n    grad = (2.0 / N) * np.sum(err * x)\n    w = w - lr * grad",
        testCases = listOf(
            NumPyTestCase("w converges to true slope 2.0", targetVar = "w", expectedScalar = 2.0, atol = 1e-3)
        ),
        hints = listOf(
            "MSE is an AVERAGE over `N` samples, so its gradient must also be divided by `N`.",
            "Replace `2.0 * np.sum(err * x)` with `(2.0 / N) * np.sum(err * x)` (or `2.0 * np.mean(err * x)`)."
        ),
        explanation = "Summing loss instead of averaging scales the gradient with batch size N, making a tuned learning rate suddenly diverge when batch size grows!",
        numpyFunctions = listOf("np.sum", "np.mean"),
        mathConcept = "Batch-size-invariant gradient scaling",
        mlConnection = "Prevents gradient explosion when changing mini-batch size.",
        isBugHunt = true,
        bugSymptom = "Unnormalized gradient explodes w instead of converging to 2.0.",
        expectedBehavior = "Dividing gradient by N lets w converge smoothly to 2.0."
    ),
    NumPyExercise(
        id = "bh12",
        title = "Fix Reversed Threshold Inequality & Boolean Prediction",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.BEGINNER,
        prompt = "Convert predicted probabilities `probs` to binary labels `preds` (`1.0` when `prob >= 0.5`, else `0.0`). The buggy code flipped the `<` sign!",
        starterCode = "import numpy as np\n\nprobs = np.array([0.85, 0.20, 0.50, 0.15])\n# BUG: predicts 1 when prob < 0.5!\npreds = np.where(probs < 0.5, 1.0, 0.0)\n",
        solutionCode = "import numpy as np\n\nprobs = np.array([0.85, 0.20, 0.50, 0.15])\npreds = np.where(probs >= 0.5, 1.0, 0.0)",
        testCases = listOf(
            NumPyTestCase("preds equals [1, 0, 1, 0]", targetVar = "preds", expectedArray = bhArr1(1.0, 0.0, 1.0, 0.0))
        ),
        hints = listOf(
            "Positive class means probability greater than or equal to threshold (`probs >= 0.5`).",
            "Change `probs < 0.5` to `probs >= 0.5`."
        ),
        explanation = "Inverted thresholding produces inverted 0/1 accuracy (< 50% ROC-AUC flip!) — always verify one known positive sample's prediction.",
        numpyFunctions = listOf("np.where"),
        mathConcept = "Decision boundary thresholding",
        mlConnection = "Controls Precision-Recall trade-off in binary classifiers.",
        isBugHunt = true,
        bugSymptom = "High probabilities (0.85) get mapped to 0 and low ones (0.15) to 1.",
        expectedBehavior = "probs >= 0.5 yields [1.0, 0.0, 1.0, 0.0]."
    ),
    NumPyExercise(
        id = "bh13",
        title = "Fix L2 Squared Norm vs Frobenius Norm Bug",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.INTERMEDIATE,
        prompt = "Compute Euclidean distances `dists` from query vector `q` to each row of `pts` (`shape=(3, 2)`). The buggy code forgot `np.sqrt` and summed along `axis=0`!",
        starterCode = "import numpy as np\n\npts = np.array([[3.0, 4.0], [0.0, 5.0], [6.0, 8.0]])\nq = np.array([0.0, 0.0])\n# BUG: sums along axis=0 and omits sqrt!\ndists = np.sum((pts - q) ** 2, axis=0)\n",
        solutionCode = "import numpy as np\n\npts = np.array([[3.0, 4.0], [0.0, 5.0], [6.0, 8.0]])\nq = np.array([0.0, 0.0])\ndists = np.sqrt(np.sum((pts - q) ** 2, axis=1))",
        testCases = listOf(
            NumPyTestCase("dists = [5.0, 5.0, 10.0]", targetVar = "dists", expectedArray = bhArr1(5.0, 5.0, 10.0), atol = 1e-4)
        ),
        hints = listOf(
            "Reduce across coordinates (`axis=1`) to get one distance per point in `pts`.",
            "Take `np.sqrt(...)` of the squared coordinate sums."
        ),
        explanation = "3-4-5 and 6-8-10 triangles immediately sanity-check Euclidean distance in KNN and K-Means.",
        numpyFunctions = listOf("np.sqrt", "np.sum", "axis=1"),
        mathConcept = "Euclidean norm in ℝ²",
        mlConnection = "Core distance calculation inside KNN and K-Means clustering.",
        isBugHunt = true,
        bugSymptom = "Returns 2 column totals instead of 3 point distances.",
        expectedBehavior = "dists has shape (3,) equal to [5.0, 5.0, 10.0]."
    ),
    NumPyExercise(
        id = "bh14",
        title = "Fix Diagonal Regularization Addition Shape Bug",
        category = NumPyCategory.BUG_HUNT,
        difficulty = Difficulty.ADVANCED,
        prompt = "Solve Ridge normal equation `(X.T @ X + lam * I) w = X.T @ y`. Currently adding scalar `lam` directly perturbs EVERY matrix entry instead of only the diagonal!",
        starterCode = "import numpy as np\n\nX = np.array([[1.0, 1.0], [2.0, 2.0], [3.0, 3.0]])  # singular collinear features!\ny = np.array([2.0, 4.0, 6.0])\nlam = 1.0\n# BUG: adding scalar lam to X.T@X keeps the matrix singular!\nA = X.T @ X + lam\nw = np.linalg.solve(A, X.T @ y)\n",
        solutionCode = "import numpy as np\n\nX = np.array([[1.0, 1.0], [2.0, 2.0], [3.0, 3.0]])\ny = np.array([2.0, 4.0, 6.0])\nlam = 1.0\nA = X.T @ X + lam * np.eye(X.shape[1])\nw = np.linalg.solve(A, X.T @ y)",
        testCases = listOf(
            NumPyTestCase("invertible A solves cleanly for w", targetVar = "w", expectedArray = bhArr1(28.0 / 29.0, 28.0 / 29.0), atol = 1e-4)
        ),
        hints = listOf(
            "Adding scalar `lam` broadcasts `(2,2) + scalar`, shifting off-diagonals too (and still leaves collinear rows identical minus offset? Wait: even worse, it breaks Ridge math!).",
            "Multiply `lam` by `np.eye(X.shape[1])` so regularization adds ONLY to the diagonal."
        ),
        explanation = "Broadcasting `+ lam` across the whole Gram matrix `X^T X` actually makes `[[15,15],[15,15]]` singular AND violates L2 regularization `w^T w`, whereas `+ lam * np.eye(d)` adds eigenvalue `+lam` to guarantee positive-definiteness!",
        numpyFunctions = listOf("np.eye", "np.linalg.solve", "@"),
        mathConcept = "Ridge Tikhonov conditioning",
        mlConnection = "Stabilizing ill-conditioned linear systems when features are collinear.",
        isBugHunt = true,
        bugSymptom = "X.T @ X + 1.0 equals [[15,15],[15,15]], which is STILL singular and throws solve error!",
        expectedBehavior = "Adding lam * np.eye(2) makes A strictly positive definite and solves w ≈ [0.9655, 0.9655]."
    )
)
