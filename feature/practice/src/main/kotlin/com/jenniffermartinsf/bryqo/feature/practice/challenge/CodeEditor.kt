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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoLayout
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import com.jenniffermartinsf.bryqo.domain.challenge.CodeBlock
import com.jenniffermartinsf.bryqo.domain.challenge.PlacedBlock
import com.jenniffermartinsf.bryqo.feature.practice.R

private val EditorBackground = Color(0xFF0B0F0C)
private val BlockBackground = Color(0xFF262B27)
private val BlockBorder = Color(0xFF3C433C)
private val IndentStep = 20.dp
internal val CodeStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, lineHeight = 22.sp)

private val Keywords = Regex(
    "\"[^\"]*\"|(?<![\\p{L}_])(função|senão|se|para|cada|em|enquanto|devolva|adicione|e|ou|não)(?![\\p{L}\\d_])",
)

/** As palavras da linguagem em destaque; dentro de aspas nada muda. */
internal fun highlighted(code: String, color: Color): AnnotatedString = buildAnnotatedString {
    append(code)
    Keywords.findAll(code).filter { it.groupValues[1].isNotEmpty() }.forEach {
        addStyle(SpanStyle(color = color), it.range.first, it.range.last + 1)
    }
}

/** A função sendo montada: o cabeçalho fixo e as linhas encaixadas. */
@Composable
internal fun CodeEditor(
    workspace: Workspace,
    problemLine: Int?,
    enabled: Boolean,
    onEdit: ((Workspace) -> Workspace) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(EditorBackground)
            .border(1.dp, colors.border, shape)
            .padding(vertical = 12.dp),
    ) {
        Text(
            highlighted(workspace.challenge.function.header, colors.primary),
            style = CodeStyle,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
        )
        if (workspace.lines.isEmpty()) {
            Text(
                stringResource(R.string.feature_practice_editor_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(start = 14.dp + IndentStep, end = 14.dp, top = 8.dp, bottom = 8.dp),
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
    val requester = remember { BringIntoViewRequester() }
    // Com o código longo, a linha do erro pode estar fora da tela.
    LaunchedEffect(hasProblem) { if (hasProblem) requester.bringIntoView() }
    val background = when {
        hasProblem -> colors.error.copy(alpha = 0.16f)
        isSelected -> colors.selectedSurface
        else -> Color.Transparent
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .bringIntoViewRequester(requester)
            .background(background)
            .selectable(selected = isSelected, enabled = enabled, role = Role.Button, onClick = onSelect)
            .semantics { stateDescription = position }
            .heightIn(min = BryqoLayout.minTouchTarget)
            .padding(horizontal = 14.dp),
    ) {
        Spacer(Modifier.width(IndentStep * (line.indent + 1)))
        FlowRow(itemVerticalAlignment = Alignment.CenterVertically) {
            block.parts.forEachIndexed { index, part ->
                if (index > 0) {
                    val gap = index - 1
                    Gap(line.choices.getOrNull(gap), block.gaps[gap], enabled) { onChoose(gap, it) }
                }
                if (part.isNotEmpty()) {
                    Text(highlighted(part, colors.primary), style = CodeStyle, color = colors.textPrimary)
                }
            }
        }
    }
}

/** Um espaço para completar: um toque abre os valores possíveis. */
@Composable
private fun Gap(value: String?, options: List<String>, enabled: Boolean, onChoose: (String) -> Unit) {
    val colors = BryqoTheme.colors
    var isOpen by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(8.dp)
    val description = if (value == null) {
        stringResource(R.string.feature_practice_gap_empty)
    } else {
        stringResource(R.string.feature_practice_gap_filled, value)
    }
    Box {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .heightIn(min = BryqoLayout.minTouchTarget)
                .clickable(enabled = enabled, role = Role.DropdownList) { isOpen = true }
                .semantics { contentDescription = description },
        ) {
            Text(
                value ?: "   ?   ",
                style = CodeStyle,
                color = if (value == null) colors.sun else colors.textPrimary,
                modifier = Modifier
                    .clip(shape)
                    .background(BlockBackground)
                    .border(1.dp, if (value == null) colors.sun else BlockBorder, shape)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            )
        }
        DropdownMenu(expanded = isOpen, onDismissRequest = { isOpen = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, style = CodeStyle) },
                    onClick = {
                        isOpen = false
                        onChoose(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun LineTools(workspace: Workspace, enabled: Boolean, onEdit: ((Workspace) -> Workspace) -> Unit) {
    val colors = BryqoTheme.colors
    Row(
        horizontalArrangement = Arrangement.SpaceEvenly,
        modifier = Modifier.fillMaxWidth().background(colors.selectedSurface),
    ) {
        Tool(Icons.Rounded.KeyboardArrowUp, R.string.feature_practice_tool_up, enabled && workspace.canMove(-1)) {
            onEdit { it.move(-1) }
        }
        Tool(Icons.Rounded.KeyboardArrowDown, R.string.feature_practice_tool_down, enabled && workspace.canMove(1)) {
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
            tint = if (enabled) tint else tint.copy(alpha = 0.3f),
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Os blocos que ainda não foram usados. */
@Composable
internal fun BlockTray(
    blocks: List<CodeBlock>,
    enabled: Boolean,
    onAdd: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val gapName = stringResource(R.string.feature_practice_gap_name)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        blocks.forEach { block ->
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .heightIn(min = BryqoLayout.minTouchTarget)
                    .clip(shape)
                    .background(BlockBackground)
                    .border(1.dp, BlockBorder, shape)
                    .clickable(
                        enabled = enabled,
                        role = Role.Button,
                        onClickLabel = stringResource(R.string.feature_practice_block_add),
                        onClick = { onAdd(block.id) },
                    )
                    .semantics { contentDescription = block.text.replace(CodeBlock.GAP, gapName) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    highlighted(block.text.replace(CodeBlock.GAP, "[?]"), colors.primary),
                    style = CodeStyle,
                    color = colors.textPrimary,
                )
            }
        }
    }
}
