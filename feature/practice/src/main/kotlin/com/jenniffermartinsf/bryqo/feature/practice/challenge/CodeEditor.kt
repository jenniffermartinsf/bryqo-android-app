package com.jenniffermartinsf.bryqo.feature.practice.challenge

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeBackground
import com.jenniffermartinsf.bryqo.core.designsystem.component.BryqoCodeStyle
import com.jenniffermartinsf.bryqo.core.designsystem.component.PSEUDOCODE
import com.jenniffermartinsf.bryqo.core.designsystem.component.highlightCode
import com.jenniffermartinsf.bryqo.core.designsystem.component.isHugeFont
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.feature.practice.R

private val BlockBorder = Color(0xFF3C433C)
private val EmptyGapInk = Color(0xFF241A02)
private val FilledGapBackground = Color(0xFF2C2413)

/** Cada palavra leva o espaço que vem depois dela, para a linha poder quebrar entre uma e outra. */
private val Word = Regex("[^\u00A0]*\u00A0|[^\u00A0]+")

/** O código colorido, palavra por palavra. O espaço que não quebra mantém a largura dele. */
internal fun codeWords(code: String): List<AnnotatedString> {
    val colored = highlightCode(code.replace(' ', '\u00A0'), PSEUDOCODE)
    return Word.findAll(colored.text).map { colored.subSequence(it.range.first, it.range.last + 1) }.toList()
}

/** Uma linha de código que quebra quando não cabe; [gap] desenha cada lacuna. */
@Composable
private fun CodeWords(parts: List<String>, modifier: Modifier = Modifier, gap: @Composable (Int) -> Unit = {}) {
    FlowRow(itemVerticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        parts.forEachIndexed { index, part ->
            if (index > 0) gap(index - 1)
            remember(part) { codeWords(part) }.forEach { word ->
                // Quem ouve a tela recebe a linha inteira, no botão que segura as palavras.
                Text(
                    word,
                    style = BryqoCodeStyle,
                    color = BryqoTheme.colors.textPrimary,
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
        }
    }
}

/** A função sendo montada: o cabeçalho fixo e as linhas encaixadas. Um toque abre os controles da linha. */
@Composable
internal fun CodeEditor(
    workspace: Workspace,
    problemLine: Int?,
    enabled: Boolean,
    onEdit: ((Workspace) -> Workspace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val header = workspace.challenge.function.header
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BryqoCodeBackground)
            .border(1.dp, colors.border, shape)
            .padding(8.dp),
    ) {
        CodeWords(
            listOf(header),
            Modifier.padding(horizontal = 8.dp, vertical = 4.dp).semantics { contentDescription = header },
        )
        if (workspace.lines.isEmpty()) {
            Text(
                stringResource(R.string.feature_practice_editor_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 16.dp),
            )
        }
        workspace.lines.forEachIndexed { index, line ->
            val block = workspace.challenge.block(line.blockId) ?: return@forEachIndexed
            val isSelected = index == workspace.selected
            CodeLine(
                number = index + 1,
                block = block,
                line = line,
                isSelected = isSelected,
                hasProblem = index == problemLine,
                enabled = enabled,
                onSelect = { onEdit { it.select(index) } },
                onChoose = { gap, value -> onEdit { it.choose(index, gap, value) } },
            )
            if (isSelected) LineTools(workspace, enabled, onEdit)
        }
    }
}

@Composable
private fun CodeLine(
    number: Int,
    block: CodeBlock,
    line: PlacedBlock,
    isSelected: Boolean,
    hasProblem: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
    onChoose: (Int, String) -> Unit,
) {
    val colors = BryqoTheme.colors
    val position = stringResource(R.string.feature_practice_line_position, number, line.indent + 1)
    val gapName = stringResource(R.string.feature_practice_gap_name)
    val requester = remember { BringIntoViewRequester() }
    // Com o código longo, a linha do erro pode estar fora da tela.
    LaunchedEffect(hasProblem) { if (hasProblem) requester.bringIntoView() }
    val shape = RoundedCornerShape(10.dp)
    // A letra muito grande precisa mais da largura do que do recuo.
    val indentStep = if (isHugeFont) 8.dp else 20.dp
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = Modifier
            .padding(start = indentStep * (line.indent + 1))
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .clip(shape)
            .background(
                when {
                    hasProblem -> colors.error.copy(alpha = 0.16f)
                    isSelected -> colors.elevatedSurface
                    else -> Color.Transparent
                },
            )
            .border(
                1.dp,
                when {
                    hasProblem -> colors.error
                    isSelected -> colors.primary
                    else -> Color.Transparent
                },
                shape,
            )
            .selectable(selected = isSelected, enabled = enabled, role = Role.Button, onClick = onSelect)
            .semantics {
                contentDescription = block.fill(line.choices.map { it ?: gapName })
                stateDescription = position
            }
            .heightIn(min = BryqoLayout.minTouchTarget)
            .padding(horizontal = 8.dp),
    ) {
        CodeWords(block.parts) { gap ->
            GapMenu(line.choices.getOrNull(gap), block.gaps[gap], enabled) { onChoose(gap, it) }
        }
    }
}

/** Uma lacuna para completar: um toque abre os valores possíveis. */
@Composable
private fun GapMenu(value: String?, options: List<String>, enabled: Boolean, onChoose: (String) -> Unit) {
    var isOpen by remember { mutableStateOf(false) }
    val description = if (value == null) {
        stringResource(R.string.feature_practice_gap_empty)
    } else {
        stringResource(R.string.feature_practice_gap_filled, value)
    }
    Box {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .defaultMinSize(BryqoLayout.minTouchTarget, BryqoLayout.minTouchTarget)
                .clickable(enabled = enabled, role = Role.DropdownList) { isOpen = true }
                .semantics { contentDescription = description },
        ) { GapLabel(value) }
        DropdownMenu(
            expanded = isOpen,
            onDismissRequest = { isOpen = false },
            containerColor = BryqoTheme.colors.elevatedSurface,
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = BryqoCodeStyle, color = BryqoTheme.colors.textPrimary) },
                    onClick = {
                        isOpen = false
                        onChoose(option)
                    },
                )
            }
        }
    }
}

/** Âmbar cheio enquanto espera a escolha; depois, a escolha no mesmo âmbar. */
@Composable
private fun GapLabel(value: String?) {
    val sun = BryqoTheme.colors.sun
    Text(
        value ?: "?",
        style = BryqoCodeStyle.copy(fontWeight = FontWeight.Bold),
        color = if (value == null) EmptyGapInk else sun,
        modifier = Modifier
            .background(if (value == null) sun else FilledGapBackground, RoundedCornerShape(7.dp))
            .padding(horizontal = if (value == null) 14.dp else 8.dp, vertical = 2.dp)
            .clearAndSetSemantics {},
    )
}

@Composable
private fun LineTools(workspace: Workspace, enabled: Boolean, onEdit: ((Workspace) -> Workspace) -> Unit) {
    val colors = BryqoTheme.colors
    Row(Modifier.fillMaxWidth()) {
        Tool(Icons.Rounded.ArrowUpward, R.string.feature_practice_tool_up, enabled && workspace.canMove(-1)) {
            onEdit { it.move(-1) }
        }
        Tool(Icons.Rounded.ArrowDownward, R.string.feature_practice_tool_down, enabled && workspace.canMove(1)) {
            onEdit { it.move(1) }
        }
        Tool(
            Icons.AutoMirrored.Rounded.FormatIndentDecrease,
            R.string.feature_practice_tool_outdent,
            enabled && workspace.canIndent(-1),
        ) { onEdit { it.indent(-1) } }
        Tool(
            Icons.AutoMirrored.Rounded.FormatIndentIncrease,
            R.string.feature_practice_tool_indent,
            enabled && workspace.canIndent(1),
        ) { onEdit { it.indent(1) } }
        Spacer(Modifier.weight(1f))
        Tool(Icons.Rounded.DeleteOutline, R.string.feature_practice_tool_remove, enabled, colors.coral) {
            onEdit { it.remove() }
        }
    }
}

@Composable
private fun Tool(
    icon: ImageVector,
    label: Int,
    enabled: Boolean,
    tint: Color = BryqoTheme.colors.textPrimary,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(BryqoLayout.minTouchTarget)) {
        Icon(
            icon,
            contentDescription = stringResource(label),
            tint = if (enabled) tint else BryqoTheme.colors.stone.copy(alpha = 0.5f),
            modifier = Modifier.size(22.dp),
        )
    }
}

/** Os blocos para montar. O que já está no código deixa a vaga vazia, para os outros não mudarem de lugar. */
@Composable
internal fun BlockTray(
    blocks: List<CodeBlock>,
    workspace: Workspace,
    enabled: Boolean,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        blocks.forEach { block -> TrayBlock(block, workspace.isPlaced(block.id), enabled) { onAdd(block.id) } }
    }
}

@Composable
private fun TrayBlock(block: CodeBlock, isPlaced: Boolean, enabled: Boolean, onAdd: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    val gapName = stringResource(R.string.feature_practice_gap_name)
    val look = if (isPlaced) {
        Modifier
            .drawBehind {
                drawRoundRect(
                    BlockBorder,
                    cornerRadius = CornerRadius(12.dp.toPx()),
                    style = Stroke(
                        1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .clearAndSetSemantics {}
    } else {
        Modifier
            .clip(shape)
            .background(BryqoTheme.colors.elevatedSurface)
            .border(1.dp, BlockBorder, shape)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClickLabel = stringResource(R.string.feature_practice_block_add),
                onClick = onAdd,
            )
            .semantics { contentDescription = block.fill(block.gaps.map { gapName }) }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = look
            .heightIn(min = BryqoLayout.minTouchTarget)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .alpha(if (isPlaced) 0f else 1f),
    ) { CodeWords(block.parts) { GapLabel(null) } }
}
