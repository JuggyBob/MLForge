package com.example.core.math

import kotlin.math.max
import kotlin.random.Random

/**
 * 100% Offline Reinforcement Learning Grid-World + Tabular Q-Learning engine.
 */
enum class GridAction(val dr: Int, val dc: Int, val arrow: String) {
    UP(-1, 0, "↑"),
    RIGHT(0, 1, "→"),
    DOWN(1, 0, "↓"),
    LEFT(0, -1, "←")
}

data class GridWorldEnv(
    val rows: Int = 5,
    val cols: Int = 5,
    val start: Pair<Int, Int> = 4 to 0,
    val goal: Pair<Int, Int> = 0 to 4,
    val obstacles: Set<Pair<Int, Int>> = setOf(1 to 1, 2 to 1, 2 to 3, 3 to 3),
    val traps: Set<Pair<Int, Int>> = setOf(0 to 2, 3 to 2),
    val stepPenalty: Double = -0.1,
    val goalReward: Double = 10.0,
    val trapPenalty: Double = -5.0
) {
    data class StepResult(
        val nextState: Pair<Int, Int>,
        val reward: Double,
        val done: Boolean
    )

    fun step(state: Pair<Int, Int>, action: GridAction): StepResult {
        val nr = (state.first + action.dr).coerceIn(0, rows - 1)
        val nc = (state.second + action.dc).coerceIn(0, cols - 1)
        val next = if ((nr to nc) in obstacles) state else (nr to nc)
        return when {
            next == goal -> StepResult(next, goalReward, true)
            next in traps -> StepResult(next, trapPenalty, true)
            else -> StepResult(next, stepPenalty, false)
        }
    }
}

data class QLearningSnapshot(
    val qTable: Array<Array<DoubleArray>>, // [row][col][actionIdx]
    val visitCounts: Array<IntArray>,
    val episodeRewards: List<Double>,
    val episodesCompleted: Int,
    val finalEpsilon: Double,
    val optimalPathLength: Int?
) {
    fun bestAction(r: Int, c: Int): GridAction {
        val vals = qTable[r][c]
        var bestIdx = 0
        for (i in 1 until vals.size) if (vals[i] > vals[bestIdx]) bestIdx = i
        return GridAction.entries[bestIdx]
    }

    fun maxQ(r: Int, c: Int): Double = qTable[r][c].maxOrNull() ?: 0.0
}

object RLEngine {
    fun createEmptyQTable(env: GridWorldEnv): Array<Array<DoubleArray>> =
        Array(env.rows) { Array(env.cols) { DoubleArray(GridAction.entries.size) } }

    fun trainQLearning(
        env: GridWorldEnv = GridWorldEnv(),
        episodes: Int = 250,
        alpha: Double = 0.25,
        gamma: Double = 0.92,
        initialEpsilon: Double = 0.8,
        epsilonDecay: Double = 0.985,
        maxStepsPerEpisode: Int = 50,
        seed: Int = 7
    ): QLearningSnapshot {
        val rng = Random(seed)
        val q = createEmptyQTable(env)
        val visits = Array(env.rows) { IntArray(env.cols) }
        val rewards = mutableListOf<Double>()
        var eps = initialEpsilon.coerceIn(0.0, 1.0)

        repeat(episodes.coerceAtLeast(1)) {
            var state = env.start
            var totalReward = 0.0
            for (s in 0 until maxStepsPerEpisode) {
                visits[state.first][state.second]++
                val aIdx = if (rng.nextDouble() < eps) {
                    rng.nextInt(GridAction.entries.size)
                } else {
                    val rowQ = q[state.first][state.second]
                    var best = 0
                    for (i in 1 until rowQ.size) if (rowQ[i] > rowQ[best]) best = i
                    best
                }
                val action = GridAction.entries[aIdx]
                val res = env.step(state, action)
                totalReward += res.reward

                val bestNext = if (res.done) 0.0 else q[res.nextState.first][res.nextState.second].maxOrNull() ?: 0.0
                val current = q[state.first][state.second][aIdx]
                q[state.first][state.second][aIdx] = current + alpha * (res.reward + gamma * bestNext - current)

                state = res.nextState
                if (res.done) break
            }
            rewards.add(totalReward)
            eps = max(0.05, eps * epsilonDecay)
        }

        // Measure greedy path length
        var pathLen: Int? = null
        var cur = env.start
        val seen = mutableSetOf<Pair<Int, Int>>()
        for (step in 1..40) {
            if (cur in seen) break
            seen.add(cur)
            val rowQ = q[cur.first][cur.second]
            var best = 0
            for (i in 1 until rowQ.size) if (rowQ[i] > rowQ[best]) best = i
            val nextRes = env.step(cur, GridAction.entries[best])
            cur = nextRes.nextState
            if (cur == env.goal) {
                pathLen = step
                break
            }
            if (nextRes.done) break
        }
        return QLearningSnapshot(q, visits, rewards, episodes, eps, pathLen)
    }
}
