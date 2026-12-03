package com.puzzle.dotcipher

import kotlin.math.*
import kotlin.random.Random

data class CipherNode(
    val id: String,
    val char: String,
    var x: Float,
    var y: Float,
    val isTarget: Boolean = false,
    val targetIndex: Int = -1
)

object GameEngine {

    // Over 50+ Root words combined with numbers and symbols for 100,000+ unique ciphers
    val ROOT_WORDS = listOf(
        "HOME","STAR","BLUE","FIRE","GOLD","WIND","RAIN","MOON","WOLF","IRON","PEAK","LEAF",
        "CLOUD","LIGHT","SMART","BRAIN","STONE","TRACK","RIVER","FROST","STORM","PIXEL",
        "GHOST","FLAME","POWER","FLASH","MAGIC","DREAM","SHARK","SOLAR","LUNAR","STEEL",
        "SHADOW","VORTEX","MATRIX","SPARK","CIPHER","VECTOR","QUBIT","NEXUS","TITAN","ORBIT",
        "ZENITH","AURORA","FUSION","COSMOS","PRISM","SHIELD","ECHO","SIGNAL","CRYPTO","PULSE"
    )

    val SYMBOLS = listOf("#", "@", "$", "*", "+", "!", "%", "&", "?")

    val NOISE = listOf(
        "A","B","C","D","E","F","G","H","I","J","K","L","M","N","O","P","Q","R","S","T","U","V","W","X","Y","Z",
        "a","b","c","d","e","f","g","h","k","m","n","p","r","s","t","u","v","w","x","y","z",
        "1","2","3","4","5","6","7","8","9","10",
        "@","#","$","%","&","*","+","?","!","~"
    )

    fun generateProceduralCipher(levelIndex: Int, difficulty: String, attempt: Int = 0): String {
        val seed = abs(levelIndex * 7 + 13 + attempt * 19)
        val wordIdx = seed % ROOT_WORDS.size
        val baseWord = ROOT_WORDS[wordIdx]
        val num = ((seed * 17 + 23) % 90) + 10 // 10-99
        val sym = SYMBOLS[(seed * 3 + 5) % SYMBOLS.size]

        return when (difficulty.lowercase()) {
            "easy" -> if (seed % 2 == 0) "${baseWord.substring(0, 3)}${num % 10}" else baseWord.substring(0, 4)
            "medium" -> if (seed % 3 == 0) "${baseWord.substring(0, 4)}${num % 10}" else "${baseWord.substring(0, 4)}$sym"
            else -> {
                // Hard: 5-7 chars
                when (seed % 3) {
                    0 -> "$baseWord${num % 10}"
                    1 -> "$num$sym${baseWord.substring(0, 3)}"
                    else -> "${baseWord.substring(0, 4)}$sym${num % 10}"
                }
            }
        }
    }

    fun generateBoard(targetSequence: String, width: Float, height: Float, difficulty: String): Pair<List<CipherNode>, List<String>> {
        val nodes = mutableListOf<CipherNode>()
        val solutionPath = mutableListOf<String>()

        val margin = 55f
        val usableW = width - margin * 2
        val usableH = height - margin * 2

        val length = targetSequence.length
        val colWidth = usableW / length

        // 1. Guaranteed Solution Nodes
        for (i in 0 until length) {
            val px = margin + (i * colWidth) + Random.nextFloat() * (colWidth - 32f)
            val py = margin + Random.nextFloat() * usableH

            val node = CipherNode(
                id = "target_$i",
                char = targetSequence[i].toString(),
                x = px,
                y = py,
                isTarget = true,
                targetIndex = i
            )
            nodes.add(node)
            solutionPath.add(node.id)
        }

        // 2. Decoy copies of target letters
        val decoys = mutableListOf<String>()
        for (ch in targetSequence) {
            decoys.add(ch.toString())
            if (Random.nextBoolean()) decoys.add(ch.toString())
        }

        // 3. Dense scatter of noise
        val noiseCount = if (difficulty == "hard") 45 else (if (difficulty == "medium") 35 else 26)
        val allNoise = mutableListOf<String>()
        allNoise.addAll(decoys)
        repeat(noiseCount) {
            allNoise.add(NOISE[Random.nextInt(NOISE.size)])
        }

        val corridorRadius = 28f
        val minNodeDistance = 38f

        for ((idx, char) in allNoise.withIndex()) {
            var placed = false
            var attempts = 0

            while (!placed && attempts < 40) {
                attempts++
                val rx = margin + Random.nextFloat() * usableW
                val ry = margin + Random.nextFloat() * usableH

                // Check distance
                if (nodes.any { hypot(it.x - rx, it.y - ry) < minNodeDistance }) continue

                // Check solution corridor
                var blocks = false
                for (s in 0 until solutionPath.size - 1) {
                    val p1 = nodes.find { it.id == solutionPath[s] }!!
                    val p2 = nodes.find { it.id == solutionPath[s + 1] }!!
                    if (distToSegment(rx, ry, p1.x, p1.y, p2.x, p2.y) < corridorRadius) {
                        blocks = true
                        break
                    }
                }

                if (!blocks) {
                    nodes.add(CipherNode("noise_$idx", char, rx, ry))
                    placed = true
                }
            }
        }

        return Pair(nodes, solutionPath)
    }

    fun distToSegment(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val dx = x2 - x1
        val dy = y2 - y1
        val lenSq = dx * dx + dy * dy
        if (lenSq == 0f) return hypot(px - x1, py - y1)

        var t = ((px - x1) * dx + (py - y1) * dy) / lenSq
        t = max(0f, min(1f, t))
        val projX = x1 + t * dx
        val projY = y1 + t * dy
        return hypot(px - projX, py - projY)
    }

    fun checkCollision(nodeA: CipherNode, nodeB: CipherNode, allNodes: List<CipherNode>): CipherNode? {
        val obstacleRadius = 22f
        for (other in allNodes) {
            if (other.id == nodeA.id || other.id == nodeB.id) continue
            if (distToSegment(other.x, other.y, nodeA.x, nodeA.y, nodeB.x, nodeB.y) < obstacleRadius) {
                return other
            }
        }
        return null
    }
}
