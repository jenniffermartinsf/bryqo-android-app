package com.jenniffermartinsf.bryqo.feature.practice.challenge

import com.jenniffermartinsf.bryqo.domain.challenge.Challenge
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock

/** O código sendo montado, sem Android. Toda ação é um toque: arrastar nunca é necessário. */
data class Workspace(
    val challenge: Challenge,
    val lines: List<PlacedBlock> = emptyList(),
    /** A linha que as ferramentas mudam, e depois da qual entra o próximo bloco. */
    val selected: Int? = null,
) {
    fun isPlaced(blockId: String): Boolean = lines.any { it.blockId == blockId }

    /** Entra depois da linha selecionada, ou no fim, já com o recuo mais provável. */
    fun add(blockId: String): Workspace {
        val block = challenge.block(blockId) ?: return this
        if (isPlaced(blockId)) return this
        val position = selected?.plus(1) ?: lines.size
        val line = PlacedBlock(blockId, indentAt(position, block.text), List(block.gaps.size) { null })
        return copy(
            lines = lines.take(position) + line + lines.drop(position),
            selected = selected?.let { position },
        )
    }

    fun select(line: Int): Workspace = copy(selected = line.takeIf { it != selected && it in lines.indices })

    fun choose(line: Int, gap: Int, value: String): Workspace = edit(line) { placed ->
        placed.copy(choices = placed.choices.mapIndexed { index, old -> if (index == gap) value else old })
    }

    fun canMove(by: Int): Boolean = selected != null && selected + by in lines.indices

    fun move(by: Int): Workspace {
        if (selected == null || !canMove(by)) return this
        val moved = lines.toMutableList().apply { add(selected + by, removeAt(selected)) }
        return copy(lines = moved, selected = selected + by)
    }

    fun canIndent(by: Int): Boolean = selected != null && lines[selected].indent + by in 0..MAX_INDENT

    fun indent(by: Int): Workspace =
        if (selected == null || !canIndent(by)) this else edit(selected) { it.copy(indent = it.indent + by) }

    fun remove(): Workspace =
        if (selected == null) this else copy(lines = lines.filterIndexed { i, _ -> i != selected }, selected = null)

    /** Para sobreviver ao sistema fechar o app: uma linha de texto por bloco. */
    fun encode(): ArrayList<String> = lines.mapTo(ArrayList()) { line ->
        (listOf(line.blockId, line.indent.toString()) + line.choices.map(String?::orEmpty)).joinToString(SEPARATOR)
    }

    private fun edit(line: Int, change: (PlacedBlock) -> PlacedBlock): Workspace =
        copy(lines = lines.mapIndexed { index, placed -> if (index == line) change(placed) else placed })

    private fun indentAt(position: Int, text: String): Int {
        val previous = lines.getOrNull(position - 1) ?: return 0
        val before = challenge.block(previous.blockId)?.text.orEmpty()
        val indent = when {
            before.endsWith(":") -> if (text.startsWith("senão")) previous.indent else previous.indent + 1
            // Depois de um `devolva` nada mais roda naquele nível.
            before.startsWith("devolva") || text.startsWith("senão") -> previous.indent - 1
            else -> previous.indent
        }
        return indent.coerceIn(0, MAX_INDENT)
    }

    companion object {
        const val MAX_INDENT = 4
        private const val SEPARATOR = "\t"

        /** Um rascunho que não combina mais com o desafio é descartado. */
        fun decode(challenge: Challenge, saved: List<String>?): Workspace {
            val lines = saved.orEmpty().map { text ->
                val fields = text.split(SEPARATOR)
                val block = challenge.block(fields[0]) ?: return Workspace(challenge)
                val choices = fields.drop(2)
                if (choices.size != block.gaps.size) return Workspace(challenge)
                PlacedBlock(
                    blockId = block.id,
                    indent = fields.getOrNull(1)?.toIntOrNull() ?: 0,
                    choices = choices.mapIndexed { gap, value -> value.takeIf { it in block.gaps[gap] } },
                )
            }
            return Workspace(challenge, lines)
        }
    }
}
