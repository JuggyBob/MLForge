package com.example.core.math

import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

// =========================================================================
// 1. CNN: 2D Convolution, Pooling, Preset Kernels & Tensor Shape Tracer
// =========================================================================

enum class KernelPreset(val labelEn: String, val labelIt: String, val kernel: List<List<Double>>) {
    EDGE_H(
        "Horizontal Edge", "Bordo Orizzontale",
        listOf(listOf(-1.0, -1.0, -1.0), listOf(0.0, 0.0, 0.0), listOf(1.0, 1.0, 1.0))
    ),
    EDGE_V(
        "Vertical Edge", "Bordo Verticale",
        listOf(listOf(-1.0, 0.0, 1.0), listOf(-1.0, 0.0, 1.0), listOf(-1.0, 0.0, 1.0))
    ),
    LAPLACIAN(
        "Edge Detect", "Rileva Bordi",
        listOf(listOf(0.0, -1.0, 0.0), listOf(-1.0, 4.0, -1.0), listOf(0.0, -1.0, 0.0))
    ),
    BLUR(
        "Box Blur", "Sfocatura",
        listOf(listOf(0.11, 0.11, 0.11), listOf(0.11, 0.11, 0.11), listOf(0.11, 0.11, 0.11))
    ),
    SHARPEN(
        "Sharpen", "Nitidezza",
        listOf(listOf(0.0, -1.0, 0.0), listOf(-1.0, 5.0, -1.0), listOf(0.0, -1.0, 0.0))
    )
}

enum class PoolingMode { MAX, AVG }

data class ConvStepTrace(
    val outRow: Int,
    val outCol: Int,
    val patch: List<List<Double>>,
    val products: List<List<Double>>,
    val sum: Double
)

data class Conv2DResult(
    val featureMap: List<List<Double>>,
    val outH: Int,
    val outW: Int,
    val paddedInput: List<List<Double>>
)

object ModernAIEngine {
    /** 6x6 built-in synthetic digit/shape images (values 0.0..1.0). */
    val sampleImages: Map<String, List<List<Double>>> = mapOf(
        "Cross" to listOf(
            listOf(0.0, 0.0, 1.0, 1.0, 0.0, 0.0),
            listOf(0.0, 0.0, 1.0, 1.0, 0.0, 0.0),
            listOf(1.0, 1.0, 1.0, 1.0, 1.0, 1.0),
            listOf(1.0, 1.0, 1.0, 1.0, 1.0, 1.0),
            listOf(0.0, 0.0, 1.0, 1.0, 0.0, 0.0),
            listOf(0.0, 0.0, 1.0, 1.0, 0.0, 0.0)
        ),
        "Box" to listOf(
            listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
            listOf(0.0, 1.0, 1.0, 1.0, 1.0, 0.0),
            listOf(0.0, 1.0, 0.0, 0.0, 1.0, 0.0),
            listOf(0.0, 1.0, 0.0, 0.0, 1.0, 0.0),
            listOf(0.0, 1.0, 1.0, 1.0, 1.0, 0.0),
            listOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
        ),
        "Diagonal" to listOf(
            listOf(1.0, 0.2, 0.0, 0.0, 0.0, 0.0),
            listOf(0.2, 1.0, 0.2, 0.0, 0.0, 0.0),
            listOf(0.0, 0.2, 1.0, 0.2, 0.0, 0.0),
            listOf(0.0, 0.0, 0.2, 1.0, 0.2, 0.0),
            listOf(0.0, 0.0, 0.0, 0.2, 1.0, 0.2),
            listOf(0.0, 0.0, 0.0, 0.0, 0.2, 1.0)
        )
    )

    fun conv2d(
        input: List<List<Double>>,
        kernel: List<List<Double>>,
        stride: Int = 1,
        padding: Int = 0
    ): Conv2DResult {
        val h = input.size
        val w = input.firstOrNull()?.size ?: 0
        val kH = kernel.size
        val kW = kernel.firstOrNull()?.size ?: 0
        val safeStride = stride.coerceAtLeast(1)
        val safePad = padding.coerceAtLeast(0)

        val padH = h + 2 * safePad
        val padW = w + 2 * safePad
        val padded = List(padH) { r ->
            List(padW) { c ->
                val ir = r - safePad
                val ic = c - safePad
                if (ir in 0 until h && ic in 0 until w) input[ir][ic] else 0.0
            }
        }
        val outH = if (padH >= kH) (padH - kH) / safeStride + 1 else 0
        val outW = if (padW >= kW) (padW - kW) / safeStride + 1 else 0
        val map = List(outH) { r ->
            List(outW) { c ->
                var acc = 0.0
                for (kr in 0 until kH) {
                    for (kc in 0 until kW) {
                        acc += padded[r * safeStride + kr][c * safeStride + kc] * kernel[kr][kc]
                    }
                }
                acc
            }
        }
        return Conv2DResult(map, outH, outW, padded)
    }

    fun traceConvCell(
        padded: List<List<Double>>,
        kernel: List<List<Double>>,
        outRow: Int,
        outCol: Int,
        stride: Int
    ): ConvStepTrace {
        val kH = kernel.size
        val kW = kernel.firstOrNull()?.size ?: 0
        val patch = List(kH) { kr ->
            List(kW) { kc -> padded.getOrNull(outRow * stride + kr)?.getOrNull(outCol * stride + kc) ?: 0.0 }
        }
        val products = List(kH) { kr ->
            List(kW) { kc -> patch[kr][kc] * kernel[kr][kc] }
        }
        val sum = products.flatten().sum()
        return ConvStepTrace(outRow, outCol, patch, products, sum)
    }

    fun pool2d(
        input: List<List<Double>>,
        poolSize: Int = 2,
        stride: Int = 2,
        mode: PoolingMode = PoolingMode.MAX
    ): List<List<Double>> {
        val h = input.size
        val w = input.firstOrNull()?.size ?: 0
        val s = stride.coerceAtLeast(1)
        val p = poolSize.coerceAtLeast(1)
        if (h < p || w < p) return emptyList()
        val outH = (h - p) / s + 1
        val outW = (w - p) / s + 1
        return List(outH) { r ->
            List(outW) { c ->
                val vals = mutableListOf<Double>()
                for (dr in 0 until p) for (dc in 0 until p) vals.add(input[r * s + dr][c * s + dc])
                if (mode == PoolingMode.MAX) vals.maxOrNull() ?: 0.0 else vals.average()
            }
        }
    }

    data class CnnLayerShape(val name: String, val h: Int, val w: Int, val c: Int, val params: Int)

    fun traceCnnArchitecture(
        inputH: Int,
        inputW: Int,
        inChannels: Int,
        conv1Filters: Int,
        conv1Kernel: Int,
        conv1Stride: Int,
        conv1Pad: Int,
        poolSize: Int,
        conv2Filters: Int,
        numClasses: Int
    ): List<CnnLayerShape> {
        val c1H = ((inputH + 2 * conv1Pad - conv1Kernel) / conv1Stride.coerceAtLeast(1) + 1).coerceAtLeast(1)
        val c1W = ((inputW + 2 * conv1Pad - conv1Kernel) / conv1Stride.coerceAtLeast(1) + 1).coerceAtLeast(1)
        val c1Params = (conv1Kernel * conv1Kernel * inChannels + 1) * conv1Filters

        val p1H = (c1H / poolSize.coerceAtLeast(1)).coerceAtLeast(1)
        val p1W = (c1W / poolSize.coerceAtLeast(1)).coerceAtLeast(1)

        val c2Kernel = 3
        val c2H = (p1H - c2Kernel + 1 + 2).coerceAtLeast(1) // pad=1
        val c2W = (p1W - c2Kernel + 1 + 2).coerceAtLeast(1)
        val c2Params = (c2Kernel * c2Kernel * conv1Filters + 1) * conv2Filters

        val flat = c2H * c2W * conv2Filters
        val denseParams = (flat + 1) * numClasses
        return listOf(
            CnnLayerShape("Input", inputH, inputW, inChannels, 0),
            CnnLayerShape("Conv1 + ReLU", c1H, c1W, conv1Filters, c1Params),
            CnnLayerShape("Pool (${poolSize}×${poolSize})", p1H, p1W, conv1Filters, 0),
            CnnLayerShape("Conv2 (3×3, pad=1)", c2H, c2W, conv2Filters, c2Params),
            CnnLayerShape("Flatten → Dense", 1, 1, numClasses, denseParams)
        )
    }

    // =========================================================================
    // 2. Educational Tokenizer Playground (clearly labeled toy vocabulary)
    // =========================================================================

    val specialTokens = listOf("<PAD>" to 0, "<BOS>" to 1, "<EOS>" to 2, "<UNK>" to 3)

    private val vocabList = listOf(
        "<PAD>", "<BOS>", "<EOS>", "<UNK>",
        "the", "cat", "dog", "sat", "on", "mat", "red", "blue", "big", "small",
        "neural", "network", "learns", "from", "data", "model", "token", "attention",
        "weight", "matrix", "vector", "gradient", "loss", "is", "fast", "deep",
        "smart", "ai", "ml", "code", "math", "king", "queen", "man", "woman",
        "ing", "ed", "s", "tion", "un", "re", "pre", ".", ",", "!", "?"
    )

    val tokenToId: Map<String, Int> = vocabList.withIndex().associate { (i, t) -> t to i }

    data class TokenPiece(val text: String, val id: Int, val isSubword: Boolean, val isSpecial: Boolean)

    fun tokenize(text: String, subwordMode: Boolean): List<TokenPiece> {
        val result = mutableListOf(TokenPiece("<BOS>", 1, isSubword = false, isSpecial = true))
        val rawWords = text.trim().lowercase()
            .replace(".", " . ")
            .replace(",", " , ")
            .replace("!", " ! ")
            .replace("?", " ? ")
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }

        for (word in rawWords) {
            val exact = tokenToId[word]
            if (exact != null) {
                result.add(TokenPiece(word, exact, isSubword = false, isSpecial = false))
            } else if (subwordMode && word.length > 4) {
                // Toy prefix/suffix segmentation to demonstrate subword intuition
                val prefix = listOf("un", "re", "pre").firstOrNull { word.startsWith(it) && word.length > it.length + 2 }
                val suffix = listOf("tion", "ing", "ed", "s").firstOrNull { word.endsWith(it) && word.length > it.length + 2 }
                var rem = word
                if (prefix != null) {
                    result.add(TokenPiece(prefix, tokenToId[prefix] ?: 3, true, false))
                    rem = rem.removePrefix(prefix)
                }
                if (suffix != null) {
                    val stem = rem.removeSuffix(suffix)
                    result.add(TokenPiece(stem, tokenToId[stem] ?: (100 + (stem.hashCode() and 0x7FFF) % 900), true, false))
                    result.add(TokenPiece(suffix, tokenToId[suffix] ?: 3, true, false))
                } else {
                    result.add(TokenPiece(rem, tokenToId[rem] ?: (100 + (rem.hashCode() and 0x7FFF) % 900), true, false))
                }
            } else {
                result.add(TokenPiece(word, 3, isSubword = false, isSpecial = true))
            }
        }
        result.add(TokenPiece("<EOS>", 2, isSubword = false, isSpecial = true))
        return result
    }

    // =========================================================================
    // 3. Semantic Embeddings (educational 4D handcrafted vectors)
    // =========================================================================

    data class WordEmbedding(val word: String, val category: String, val vector: List<Double>)

    // Dimensions conceptually represent: [royalty/abstract, living/organic, tech/math, size/intensity]
    val bundledEmbeddings: List<WordEmbedding> = listOf(
        WordEmbedding("king", "Royalty", listOf(0.95, 0.70, 0.05, 0.85)),
        WordEmbedding("queen", "Royalty", listOf(0.93, 0.72, 0.08, -0.75)),
        WordEmbedding("man", "People", listOf(0.15, 0.75, 0.10, 0.88)),
        WordEmbedding("woman", "People", listOf(0.18, 0.78, 0.12, -0.82)),
        WordEmbedding("cat", "Animals", listOf(0.05, 0.92, -0.05, -0.35)),
        WordEmbedding("dog", "Animals", listOf(0.08, 0.95, -0.02, -0.10)),
        WordEmbedding("wolf", "Animals", listOf(0.10, 0.90, -0.08, 0.45)),
        WordEmbedding("bird", "Animals", listOf(0.02, 0.85, -0.10, -0.60)),
        WordEmbedding("matrix", "Math", listOf(0.20, -0.85, 0.95, 0.20)),
        WordEmbedding("vector", "Math", listOf(0.18, -0.80, 0.92, 0.05)),
        WordEmbedding("tensor", "Math", listOf(0.25, -0.88, 0.98, 0.35)),
        WordEmbedding("gradient", "Math", listOf(0.12, -0.78, 0.89, -0.15)),
        WordEmbedding("neuron", "AI", listOf(0.15, 0.10, 0.94, 0.12)),
        WordEmbedding("attention", "AI", listOf(0.32, 0.05, 0.96, 0.28)),
        WordEmbedding("apple", "Food", listOf(-0.20, 0.45, -0.70, -0.45)),
        WordEmbedding("orange", "Food", listOf(-0.18, 0.48, -0.68, -0.38))
    )

    fun cosineSimilarity(a: List<Double>, b: List<Double>): Double {
        val n = min(a.size, b.size)
        var dot = 0.0; var na = 0.0; var nb = 0.0
        for (i in 0 until n) {
            dot += a[i] * b[i]
            na += a[i] * a[i]
            nb += b[i] * b[i]
        }
        val denom = sqrt(na) * sqrt(nb)
        return if (denom < 1e-12) 0.0 else (dot / denom).coerceIn(-1.0, 1.0)
    }

    fun euclideanDistance(a: List<Double>, b: List<Double>): Double {
        val n = min(a.size, b.size)
        var sum = 0.0
        for (i in 0 until n) {
            val d = a[i] - b[i]
            sum += d * d
        }
        return sqrt(sum)
    }

    fun nearestNeighbors(target: List<Double>, corpus: List<WordEmbedding>, excludeWord: String? = null, k: Int = 5): List<Pair<WordEmbedding, Double>> {
        return corpus
            .filter { it.word != excludeWord }
            .map { it to cosineSimilarity(target, it.vector) }
            .sortedByDescending { it.second }
            .take(k)
    }

    // =========================================================================
    // 4. Transformer Building Blocks: Positional Encoding, Softmax, Attention
    // =========================================================================

    fun softmax(logits: List<Double>): List<Double> {
        if (logits.isEmpty()) return emptyList()
        val m = logits.maxOrNull() ?: 0.0
        val exps = logits.map { exp((it - m).coerceIn(-50.0, 50.0)) }
        val s = exps.sum().coerceAtLeast(1e-12)
        return exps.map { it / s }
    }

    /** Standard sinusoidal positional encoding matrix: [maxPos][dModel]. */
    fun positionalEncoding(maxPos: Int, dModel: Int): List<List<Double>> {
        return List(maxPos) { pos ->
            List(dModel) { i ->
                val divTerm = 10000.0.pow((2 * (i / 2)).toDouble() / dModel.coerceAtLeast(2))
                if (i % 2 == 0) sin(pos / divTerm) else cos(pos / divTerm)
            }
        }
    }

    data class AttentionResult(
        val scores: List<List<Double>>,
        val scaledScores: List<List<Double>>,
        val weights: List<List<Double>>,
        val output: List<List<Double>>
    )

    fun scaledDotProductAttention(
        q: List<List<Double>>,
        k: List<List<Double>>,
        v: List<List<Double>>,
        causalMask: Boolean = false
    ): AttentionResult {
        val seqLen = q.size
        val dk = (q.firstOrNull()?.size ?: 1).toDouble()
        val scale = sqrt(dk.coerceAtLeast(1.0))

        val scores = List(seqLen) { i ->
            List(k.size) { j ->
                var s = 0.0
                for (d in q[i].indices) s += q[i][d] * k[j].getOrElse(d) { 0.0 }
                s
            }
        }
        val scaled = List(seqLen) { i ->
            List(k.size) { j ->
                if (causalMask && j > i) -1e9 else scores[i][j] / scale
            }
        }
        val weights = scaled.map { row -> softmax(row) }
        val dv = v.firstOrNull()?.size ?: 0
        val output = List(seqLen) { i ->
            List(dv) { d ->
                var acc = 0.0
                for (j in v.indices) acc += weights[i][j] * v[j][d]
                acc
            }
        }
        return AttentionResult(scores, scaled, weights, output)
    }

    fun layerNorm(vec: List<Double>, eps: Double = 1e-5): List<Double> {
        if (vec.isEmpty()) return emptyList()
        val mean = vec.average()
        val variance = vec.map { (it - mean) * (it - mean) }.average()
        val std = sqrt(variance + eps)
        return vec.map { (it - mean) / std }
    }

    fun feedForward(x: List<Double>): List<Double> {
        // Tiny deterministic 2-layer FFN with ReLU: d -> 2d -> d
        val hidden = listOf(
            max(0.0, 0.8 * x.getOrElse(0) { 0.0 } - 0.3 * x.getOrElse(1) { 0.0 } + 0.1),
            max(0.0, -0.4 * x.getOrElse(0) { 0.0 } + 0.9 * x.getOrElse(1) { 0.0 } + 0.1),
            max(0.0, 0.5 * x.getOrElse(2) { 0.0 } + 0.6 * x.getOrElse(3) { 0.0 }),
            max(0.0, -0.2 * x.getOrElse(2) { 0.0 } + 0.7 * x.getOrElse(3) { 0.0 })
        )
        return List(x.size) { i ->
            when (i % 4) {
                0 -> 0.5 * hidden[0] - 0.2 * hidden[1]
                1 -> 0.3 * hidden[1] + 0.4 * hidden[2]
                2 -> 0.4 * hidden[2] - 0.3 * hidden[3]
                else -> 0.2 * hidden[0] + 0.5 * hidden[3]
            }
        }
    }

    // =========================================================================
    // 5. Autoregressive Decoding Simulator (Greedy, Temperature, Top-K, Top-P)
    // =========================================================================

    data class TokenProb(val token: String, val logit: Double, val prob: Double, val kept: Boolean)

    val demoNextTokenCandidates: Map<String, List<Pair<String, Double>>> = mapOf(
        "the cat sat on the" to listOf("mat" to 3.4, "chair" to 2.5, "roof" to 1.8, "bed" to 1.4, "floor" to 1.0, "moon" to -0.4),
        "neural networks learn from" to listOf("data" to 3.8, "examples" to 2.7, "mistakes" to 2.0, "patterns" to 1.7, "pixels" to 0.9, "magic" to -1.2),
        "gradient descent minimizes the" to listOf("loss" to 4.1, "error" to 2.9, "cost" to 2.1, "distance" to 0.8, "variance" to 0.4, "slope" to -0.3)
    )

    fun decodeDistribution(
        candidates: List<Pair<String, Double>>,
        temperature: Double,
        topK: Int,
        topP: Double
    ): List<TokenProb> {
        val t = temperature.coerceIn(0.1, 2.5)
        val scaled = candidates.map { it.second / t }
        val baseProbs = softmax(scaled)
        val combined = candidates.indices.map { i ->
            Triple(candidates[i].first, candidates[i].second, baseProbs[i])
        }.sortedByDescending { it.third }

        var cum = 0.0
        val rawKept = combined.mapIndexed { idx, (_, _, p) ->
            val inK = topK <= 0 || idx < topK
            val inP = idx == 0 || cum < topP.coerceIn(0.1, 1.0)
            cum += p
            inK && inP
        }
        val keptSum = combined.filterIndexed { i, _ -> rawKept[i] }.sumOf { it.third }.coerceAtLeast(1e-12)
        return combined.mapIndexed { i, (tok, logit, p) ->
            TokenProb(
                token = tok,
                logit = logit,
                prob = if (rawKept[i]) p / keptSum else 0.0,
                kept = rawKept[i]
            )
        }
    }

    // =========================================================================
    // 6. Tiny Educational Transformer Forward-Pass Trace (Deterministic)
    // =========================================================================

    data class TransformerTrace(
        val tokens: List<String>,
        val embeddings: List<List<Double>>,
        val posEncodings: List<List<Double>>,
        val inputWithPos: List<List<Double>>,
        val head1: AttentionResult,
        val head2: AttentionResult,
        val postAttnResidualNorm: List<List<Double>>,
        val postFfnResidualNorm: List<List<Double>>,
        val nextTokenProbs: List<TokenProb>
    )

    fun runTinyTransformerForward(tokens: List<String>, causalMask: Boolean): TransformerTrace {
        val d = 4
        val clean = tokens.take(5).ifEmpty { listOf("the", "cat", "sat") }
        val emb = clean.map { tok ->
            bundledEmbeddings.firstOrNull { it.word == tok.lowercase() }?.vector
                ?: List(d) { i -> ((tok.hashCode() + i * 31) % 100) / 100.0 }
        }
        val pe = positionalEncoding(clean.size, d)
        val x0 = clean.indices.map { t -> List(d) { i -> emb[t][i] + 0.35 * pe[t][i] } }

        // Head 1 focuses on dimensions 0..1, Head 2 on dimensions 2..3
        val q1 = x0.map { listOf(it[0], it[1]) }
        val k1 = x0.map { listOf(it[0] * 0.9 + 0.1, it[1] * 1.1) }
        val v1 = x0.map { listOf(it[0], it[1]) }
        val h1 = scaledDotProductAttention(q1, k1, v1, causalMask)

        val q2 = x0.map { listOf(it[2], it[3]) }
        val k2 = x0.map { listOf(it[2] * 1.1, it[3] * 0.85 - 0.1) }
        val v2 = x0.map { listOf(it[2], it[3]) }
        val h2 = scaledDotProductAttention(q2, k2, v2, causalMask)

        val concat = clean.indices.map { t -> h1.output[t] + h2.output[t] }
        val postAttn = clean.indices.map { t ->
            layerNorm(List(d) { i -> x0[t][i] + concat[t][i] })
        }
        val postFfn = clean.indices.map { t ->
            val f = feedForward(postAttn[t])
            layerNorm(List(d) { i -> postAttn[t][i] + f[i] })
        }

        val lastVec = postFfn.last()
        val candidatePool = listOf("mat", "data", "loss", "model", "cat", "vector")
        val logits = candidatePool.map { w ->
            val target = bundledEmbeddings.firstOrNull { it.word == w }?.vector ?: listOf(0.1, 0.2, 0.3, 0.4)
            cosineSimilarity(lastVec, target) * 3.2 + if (clean.contains("cat") && w == "mat") 1.1 else 0.0
        }
        val dist = decodeDistribution(candidatePool.zip(logits), temperature = 1.0, topK = 6, topP = 1.0)
        return TransformerTrace(clean, emb, pe, x0, h1, h2, postAttn, postFfn, dist)
    }

    fun entropy(probs: List<Double>): Double =
        -probs.filter { it > 1e-12 }.sumOf { it * ln(it) }
}
