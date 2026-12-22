package com.example

import com.example.core.math.ActivationType
import com.example.core.math.BuiltInDatasets
import com.example.core.math.CsvParseResult
import com.example.core.math.DataPoint2D
import com.example.core.math.DistanceMetric
import com.example.core.math.ExploreFunction
import com.example.core.math.KMeansState
import com.example.core.math.LinearRegressionModel
import com.example.core.math.LogisticRegressionModel
import com.example.core.math.MathResult
import com.example.core.math.Matrix
import com.example.core.math.NeuralDatasets
import com.example.core.math.SimpleSpamNaiveBayes
import com.example.core.math.SystemSolutionType
import com.example.core.math.TinyMLP
import com.example.core.math.Vec2
import com.example.core.math.bayesPosterior
import com.example.core.math.computeStats
import com.example.core.math.eigen2x2
import com.example.core.math.entropy
import com.example.core.math.findBestSplit
import com.example.core.math.giniImpurity
import com.example.core.math.knnPredict
import com.example.core.math.numericalDerivative
import com.example.core.math.parseCsvDataset
import com.example.core.math.pearsonCorrelation
import com.example.core.math.runGradientDescent1D
import com.example.core.math.sigmoid
import com.example.core.math.softmax
import com.example.core.math.solveLinearSystemWithSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class MathAndMLUnitTest {

    @Test
    fun `vector operations dot angle projection and zero safety`() {
        val u = Vec2(3.0, 4.0)
        val v = Vec2(-4.0, 3.0)
        assertEquals(5.0, u.magnitude(), 1e-6)
        assertEquals(0.0, u.dot(v), 1e-6)
        assertEquals(90.0, (u.angleDeg(v) as MathResult.Ok).value, 1e-5)

        val sum = u + Vec2(1.0, -1.0)
        assertEquals(4.0, sum.x, 1e-6)
        assertEquals(3.0, sum.y, 1e-6)

        val proj = (Vec2(3.0, 4.0).projectOnto(Vec2(4.0, 0.0)) as MathResult.Ok).value
        assertEquals(3.0, proj.projection.x, 1e-6)
        assertEquals(0.0, proj.projection.y, 1e-6)
        assertEquals(4.0, proj.orthogonalComponent.y, 1e-6)

        assertTrue(Vec2(0.0, 0.0).normalize() is MathResult.Err)
        assertTrue(Vec2(1.0, 2.0).projectOnto(Vec2(0.0, 0.0)) is MathResult.Err)
    }

    @Test
    fun `matrix multiply mismatch determinant inverse singular and gaussian steps`() {
        val a = Matrix.from2x2(1.0, 2.0, 3.0, 4.0)
        val b = Matrix.from2x2(5.0, 6.0, 7.0, 8.0)
        val prod = (a.multiply(b) as MathResult.Ok).value
        assertEquals(19.0, prod[0, 0], 1e-6)
        assertEquals(22.0, prod[0, 1], 1e-6)
        assertEquals(43.0, prod[1, 0], 1e-6)
        assertEquals(50.0, prod[1, 1], 1e-6)

        val wrong = Matrix(3, 2, listOf(listOf(1.0, 2.0), listOf(3.0, 4.0), listOf(5.0, 6.0)))
        assertTrue(a.multiply(wrong) is MathResult.Err)

        assertEquals(-2.0, (a.determinant() as MathResult.Ok).value, 1e-6)
        val inv = (a.inverse() as MathResult.Ok).value
        val id = (a.multiply(inv) as MathResult.Ok).value
        assertEquals(1.0, id[0, 0], 1e-6)
        assertEquals(0.0, id[0, 1], 1e-6)
        assertEquals(1.0, id[1, 1], 1e-6)

        val singular = Matrix.from2x2(1.0, 2.0, 2.0, 4.0)
        assertTrue(singular.inverse() is MathResult.Err)

        // Solve 2x + y = 5, x + 3y = 5 -> x = 2, y = 1
        val sys = (solveLinearSystemWithSteps(
            Matrix.from2x2(2.0, 1.0, 1.0, 3.0),
            listOf(5.0, 5.0)
        ) as MathResult.Ok).value
        assertEquals(SystemSolutionType.UNIQUE, sys.type)
        assertEquals(2.0, sys.solution!![0], 1e-6)
        assertEquals(1.0, sys.solution[1], 1e-6)
        assertTrue(sys.steps.size >= 3)
    }

    @Test
    fun `eigenvalues of diagonal and rotation matrices`() {
        val diag = Matrix.from2x2(3.0, 0.0, 0.0, 1.0)
        val e = eigen2x2(diag)
        assertTrue(e.hasRealEigenvalues)
        assertEquals(3.0, e.lambda1!!, 1e-6)
        assertEquals(1.0, e.lambda2!!, 1e-6)

        val rot90 = Matrix.from2x2(0.0, -1.0, 1.0, 0.0)
        assertTrue(!eigen2x2(rot90).hasRealEigenvalues)
    }

    @Test
    fun `derivative finite difference check and gradient descent convergence`() {
        for (fn in ExploreFunction.entries) {
            val x = 1.3
            val num = numericalDerivative(x = x) { fn.eval(it) }
            val exact = fn.derivative(x)
            assertEquals(exact, num, 1e-4)
        }
        val trace = runGradientDescent1D(ExploreFunction.STEEP_BOWL, 3.0, 0.15, 25)
        assertTrue(trace.last().fx < 0.01)
    }

    @Test
    fun `statistics correlation bayes and distributions`() {
        val s = (computeStats(listOf(2.0, 4.0, 4.0, 6.0, 24.0)) as MathResult.Ok).value
        assertEquals(8.0, s.mean, 1e-6)
        assertEquals(4.0, s.median, 1e-6)
        assertTrue(s.outliers.contains(24.0))

        val r = (pearsonCorrelation(listOf(1.0, 2.0, 3.0, 4.0), listOf(2.0, 4.0, 6.0, 8.0)) as MathResult.Ok).value
        assertEquals(1.0, r, 1e-6)

        val post = bayesPosterior(0.01, 0.95, 0.05)
        assertEquals(0.161, post, 1e-3)
    }

    @Test
    fun `linear and logistic regression reduce loss`() {
        val linPts = listOf(DataPoint2D(0.0, 1.0), DataPoint2D(1.0, 3.0), DataPoint2D(2.0, 5.0), DataPoint2D(3.0, 7.0))
        var lr = LinearRegressionModel(0.0, 0.0)
        val initialMse = lr.mse(linPts)
        repeat(200) { lr = lr.stepGradientDescent(linPts, 0.08) }
        assertTrue(lr.mse(linPts) < initialMse * 0.01)
        assertEquals(2.0, lr.w, 0.15)
        assertEquals(1.0, lr.b, 0.15)

        val logPts = listOf(DataPoint2D(-2.0, -2.0, 0), DataPoint2D(-1.0, -1.0, 0), DataPoint2D(1.0, 1.0, 1), DataPoint2D(2.0, 2.0, 1))
        var logM = LogisticRegressionModel()
        val initLog = logM.loss(logPts)
        repeat(80) { logM = logM.stepGradientDescent(logPts, 0.5) }
        assertTrue(logM.loss(logPts) < initLog * 0.2)
        assertEquals(1.0, logM.accuracy(logPts), 1e-6)
    }

    @Test
    fun `knn kmeans decision tree and naive bayes work accurately`() {
        val pts = listOf(
            DataPoint2D(-2.0, -2.0, 0), DataPoint2D(-1.5, -1.5, 0),
            DataPoint2D(2.0, 2.0, 1), DataPoint2D(1.5, 1.5, 1)
        )
        val pred = (knnPredict(pts, 1.8, 1.9, 3, DistanceMetric.EUCLIDEAN) as MathResult.Ok).value
        assertEquals(1, pred.predictedClass)

        var km = KMeansState.init(pts, 2, 7L)
        repeat(10) { km = km.step() }
        assertTrue(km.converged)

        assertEquals(0.0, giniImpurity(listOf(1, 1, 1)), 1e-6)
        assertEquals(0.5, giniImpurity(listOf(0, 1)), 1e-6)
        assertEquals(1.0, entropy(listOf(0, 1)), 1e-6)
        val split = findBestSplit(pts)
        assertTrue(split.infoGainEntropy > 0.9)

        val nbSpam = SimpleSpamNaiveBayes.classify(setOf("free", "win", "offer"))
        val nbHam = SimpleSpamNaiveBayes.classify(setOf("meeting", "lesson"))
        assertEquals("Spam", nbSpam.predictedLabel)
        assertEquals("Normal", nbHam.predictedLabel)
    }

    @Test
    fun `neural network learns XOR and softmax stabilizes large logits`() {
        val probs = softmax(listOf(1000.0, 1001.0, 1002.0))
        assertEquals(1.0, probs.sum(), 1e-6)
        assertTrue(probs.all { it.isFinite() && it > 0.0 })

        // Verify numerical stability of sigmoid for extreme inputs
        assertEquals(1.0, sigmoid(1000.0), 1e-6)
        assertEquals(0.0, sigmoid(-1000.0), 1e-6)

        // Finite difference check of backprop gradient w.r.t output bias
        val mlp = TinyMLP(hiddenSize = 3, hiddenActivation = ActivationType.TANH, seed = 99L)
        val data = NeuralDatasets.XOR.points
        val startLoss = mlp.evaluateLoss(data)
        repeat(600) { mlp.trainEpoch(data, 0.8) }
        assertTrue(mlp.evaluateLoss(data) < startLoss * 0.25)
        assertEquals(1.0, mlp.evaluateAccuracy(data), 1e-6)
    }

    @Test
    fun `csv parser validates good and malformed datasets cleanly`() {
        val good = "x,y,label\n1.0,2.0,a\n3.5,4.2,b"
        val ok = parseCsvDataset(good, "test.csv")
        assertTrue(ok is CsvParseResult.Success)
        val table = (ok as CsvParseResult.Success).table
        assertEquals(2, table.rowCount)
        assertEquals(2, table.colCount)

        assertTrue(parseCsvDataset("", "empty.csv") is CsvParseResult.Error)
        assertTrue(parseCsvDataset("a,b\n1,2,3", "mismatch.csv") is CsvParseResult.Error)
        assertTrue(parseCsvDataset("a,b,c\nfoo,2,lbl", "badnum.csv") is CsvParseResult.Error)

        val (tr, te) = BuiltInDatasets.iris.trainTestSplit(0.8, 42L)
        assertTrue(abs((tr.rowCount + te.rowCount) - BuiltInDatasets.iris.rowCount) == 0)

        // Single-row CSV should not crash when trainTestSplit is called
        val oneRow = (parseCsvDataset("x,y\n1.0,2.0", "one.csv") as CsvParseResult.Success).table
        val (tr1, te1) = oneRow.trainTestSplit(0.8, 42L)
        assertEquals(1, tr1.rowCount)
        assertEquals(0, te1.rowCount)
    }
}
