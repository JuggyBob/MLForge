package com.example

import com.example.core.math.AdvancedMLEngine
import com.example.core.math.BuiltInDatasets
import com.example.core.math.GridWorldEnv
import com.example.core.math.KernelPreset
import com.example.core.math.MathNode
import com.example.core.math.ModernAIEngine
import com.example.core.math.PoolingMode
import com.example.core.math.RLEngine
import com.example.core.math.RichMathSegment
import com.example.core.math.parseLatex
import com.example.core.math.parseRichMathSegments
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ExpansionUnitTest {

    @Test
    fun latexParserHandlesFractionsRootsMatricesAndAligned() {
        val frac = parseLatex("\\frac{a+b}{c}")
        assertTrue(frac is MathNode.Frac)

        val sqrt = parseLatex("\\sqrt{x^2 + 1}")
        assertTrue(sqrt is MathNode.Sqrt)

        val mat = parseLatex("\\begin{bmatrix} 1 & 2 \\\\ 3 & 4 \\end{bmatrix}")
        assertTrue(mat is MathNode.MatrixNode)
        assertEquals(2, (mat as MathNode.MatrixNode).rows.size)

        val aligned = parseLatex("\\begin{aligned} y &= mx + b \\\\ m &= 2 \\end{aligned}")
        assertTrue(aligned is MathNode.Aligned)
        assertEquals(2, (aligned as MathNode.Aligned).rows.size)

        val segs = parseRichMathSegments("Let \\(x = 2\\) and \\[y = \\frac{x}{2}\\] end.")
        assertTrue(segs.any { it is RichMathSegment.InlineMath })
        assertTrue(segs.any { it is RichMathSegment.DisplayMath })

        // Malformed LaTeX never crashes
        val bad = parseLatex("\\frac{a}{")
        assertNotNull(bad)
        val trailing = parseLatex("x + \\")
        assertNotNull(trailing)
    }

    @Test
    fun cnnConvolutionPoolingAndShapesAreCorrect() {
        val img = ModernAIEngine.sampleImages["Cross"]!!
        val resNoPad = ModernAIEngine.conv2d(img, KernelPreset.EDGE_H.kernel, stride = 1, padding = 0)
        assertEquals(4, resNoPad.outH)
        assertEquals(4, resNoPad.outW)

        val resPad = ModernAIEngine.conv2d(img, KernelPreset.EDGE_H.kernel, stride = 1, padding = 1)
        assertEquals(6, resPad.outH)
        assertEquals(6, resPad.outW)

        val pooledMax = ModernAIEngine.pool2d(resNoPad.featureMap, 2, 2, PoolingMode.MAX)
        assertEquals(2, pooledMax.size)
        assertEquals(2, pooledMax[0].size)

        val shapes = ModernAIEngine.traceCnnArchitecture(32, 32, 3, 8, 3, 1, 0, 2, 16, 10)
        assertEquals(30, shapes[1].h)
        assertEquals(15, shapes[2].h)
        assertTrue(shapes.sumOf { it.params } > 0)
    }

    @Test
    fun tokenizerEmbeddingsAttentionAndDecodingWork() {
        val toks = ModernAIEngine.tokenize("the neural network learns!", subwordMode = true)
        assertEquals("<BOS>", toks.first().text)
        assertEquals("<EOS>", toks.last().text)
        assertTrue(toks.size >= 6)

        val king = ModernAIEngine.bundledEmbeddings.first { it.word == "king" }.vector
        val queen = ModernAIEngine.bundledEmbeddings.first { it.word == "queen" }.vector
        val matrix = ModernAIEngine.bundledEmbeddings.first { it.word == "matrix" }.vector
        assertTrue(ModernAIEngine.cosineSimilarity(king, queen) > ModernAIEngine.cosineSimilarity(king, matrix))

        val probs = ModernAIEngine.softmax(listOf(2.0, 1.0, 0.0))
        assertEquals(1.0, probs.sum(), 1e-6)

        val q = listOf(listOf(1.0, 0.0), listOf(0.0, 1.0))
        val attn = ModernAIEngine.scaledDotProductAttention(q, q, q, causalMask = true)
        assertEquals(0.0, attn.weights[0][1], 1e-6) // causal mask blocks future token
        assertEquals(1.0, attn.weights[0].sum(), 1e-6)

        val distCold = ModernAIEngine.decodeDistribution(listOf("a" to 3.0, "b" to 1.0), 0.2, 2, 1.0)
        val distHot = ModernAIEngine.decodeDistribution(listOf("a" to 3.0, "b" to 1.0), 2.0, 2, 1.0)
        assertTrue(distCold.first().prob > distHot.first().prob)

        val trace = ModernAIEngine.runTinyTransformerForward(listOf("the", "cat", "sat"), causalMask = true)
        assertEquals(3, trace.head1.weights.size)
        assertEquals(1.0, trace.nextTokenProbs.sumOf { it.prob }, 1e-6)
    }

    @Test
    fun pcaJacobiEigenVarianceAndReconstructionMatch() {
        val iris = BuiltInDatasets.iris.rows
        val pca2 = AdvancedMLEngine.computePca(iris, numComponents = 2, standardize = true)
        assertEquals(1.0, pca2.explainedVarianceRatio.sum(), 1e-5)
        assertTrue(pca2.cumulativeVarianceRatio[1] > 0.90)

        val pcaFull = AdvancedMLEngine.computePca(iris, numComponents = 4, standardize = true)
        assertEquals(0.0, pcaFull.reconstructionMse, 1e-5)
    }

    @Test
    fun diagnosticsPreprocessingAndShapleyAreAccurate() {
        val cm = AdvancedMLEngine.confusionMetrics(tp = 0, fp = 0, tn = 95, fn = 5)
        assertEquals(0.95, cm.accuracy, 1e-6)
        assertEquals(0.0, cm.recall, 1e-6)
        assertEquals(0.0, cm.f1, 1e-6)

        val (_, auc) = AdvancedMLEngine.computeRocAndPr(
            listOf(0, 0, 0, 1, 1, 1),
            listOf(0.1, 0.2, 0.3, 0.7, 0.8, 0.9),
            steps = 20
        )
        assertTrue(auc > 0.95)

        val folds = AdvancedMLEngine.kFoldIndices(20, 5)
        assertEquals(5, folds.size)
        assertEquals(4, folds[0].second.size)

        val impMed = AdvancedMLEngine.imputeColumn(listOf(10.0, null, 12.0, 100.0), AdvancedMLEngine.ImputeStrategy.MEDIAN)
        assertEquals(12.0, impMed[1], 1e-6)

        val outliers = AdvancedMLEngine.detectOutliersIqr(listOf(10.0, 11.0, 12.0, 11.5, 10.8, 12.2, 50.0))
        assertTrue(6 in outliers.indices)

        // Exact Shapley efficiency axiom: sum(phi_i) == f(x) - f(baseline)
        val model: (List<Double>) -> Double = { v -> 5.0 + 2.0 * v[0] - 3.0 * v[1] + 0.5 * v[2] }
        val x = listOf(4.0, 2.0, 10.0)
        val base = listOf(1.0, 1.0, 2.0)
        val phi = AdvancedMLEngine.exactShapleyValues(listOf("a", "b", "c"), x, base, model)
        assertTrue(abs(phi.sumOf { it.contribution } - (model(x) - model(base))) < 1e-6)
    }

    @Test
    fun qLearningConvergesToValidGoalPath() {
        val snap = RLEngine.trainQLearning(GridWorldEnv(), episodes = 280, alpha = 0.3, gamma = 0.92, seed = 7)
        assertNotNull(snap.optimalPathLength)
        assertTrue((snap.optimalPathLength ?: 99) <= 10)
    }
}
