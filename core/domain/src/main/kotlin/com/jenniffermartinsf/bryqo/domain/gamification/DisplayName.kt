package com.jenniffermartinsf.bryqo.domain.gamification

object DisplayName {
    /** As regras do Firestore recusam nomes maiores, o que travaria o backup inteiro. */
    const val MAX_LENGTH = 40
    const val DEFAULT = "construtor"

    /**
     * Nome aparado e limitado a [MAX_LENGTH] code points, sem cortar um emoji no meio: as regras
     * contam code points, e um emoji pode ter vários.
     */
    fun sanitize(name: String): String {
        val result = StringBuilder()
        var codePoints = 0
        for (cluster in graphemes(name.trim())) {
            val size = cluster.codePointCount(0, cluster.length)
            if (codePoints + size > MAX_LENGTH) break
            result.append(cluster)
            codePoints += size
        }
        return result.toString().ifEmpty { DEFAULT }
    }

    /**
     * Divide o texto em caracteres como a pessoa os vê. O `BreakIterator` do JDK 17 separa
     * sequências com ZWJ (👩‍💻), então a regra fica aqui, igual em qualquer JVM e no Android.
     */
    internal fun graphemes(text: String): List<String> {
        val clusters = mutableListOf<String>()
        val current = StringBuilder()
        var joinNext = false
        var regionalIndicators = 0
        var index = 0
        while (index < text.length) {
            val codePoint = text.codePointAt(index)
            val extendsCluster = current.isNotEmpty() &&
                (joinNext || isExtender(codePoint) || (isRegionalIndicator(codePoint) && regionalIndicators % 2 == 1))
            if (!extendsCluster && current.isNotEmpty()) {
                clusters += current.toString()
                current.clear()
                regionalIndicators = 0
            }
            current.appendCodePoint(codePoint)
            joinNext = codePoint == ZERO_WIDTH_JOINER
            if (isRegionalIndicator(codePoint)) regionalIndicators++
            index += Character.charCount(codePoint)
        }
        if (current.isNotEmpty()) clusters += current.toString()
        return clusters
    }

    private const val ZERO_WIDTH_JOINER = 0x200D

    private fun isRegionalIndicator(codePoint: Int) = codePoint in 0x1F1E6..0x1F1FF

    private fun isExtender(codePoint: Int): Boolean {
        val type = Character.getType(codePoint)
        return codePoint == ZERO_WIDTH_JOINER ||
            codePoint in 0xFE00..0xFE0F ||
            // seletores de variação
            codePoint in 0x1F3FB..0x1F3FF ||
            // tons de pele
            codePoint in 0xE0020..0xE007F ||
            // tags (bandeiras regionais)
            codePoint == 0x20E3 ||
            // keycap
            type == Character.NON_SPACING_MARK.toInt() ||
            type == Character.ENCLOSING_MARK.toInt() ||
            type == Character.COMBINING_SPACING_MARK.toInt()
    }
}
