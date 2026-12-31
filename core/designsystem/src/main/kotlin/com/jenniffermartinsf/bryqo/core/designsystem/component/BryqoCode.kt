package com.jenniffermartinsf.bryqo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.core.designsystem.R
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme

val BryqoCodeBackground = Color(0xFF0B0F0C)

val BryqoCodeStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, lineHeight = 23.sp)

/**
 * Bloco de código com o nome da linguagem, quando há um. Com [highlightedLine], o código vira um passo a
 * passo: a linha da vez fica acesa e as outras, apagadas.
 */
@Composable
fun BryqoCodeBlock(code: String, language: String?, modifier: Modifier = Modifier, highlightedLine: Int? = null) {
    val colors = BryqoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    val currentLine = stringResource(R.string.core_designsystem_code_current_line)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BryqoCodeBackground, shape)
            .border(1.dp, colors.border, shape)
            .padding(vertical = 12.dp),
    ) {
        if (language != null) {
            Text(
                language,
                style = BryqoCodeStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = colors.textSecondary,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
            )
        }
        Column(Modifier.horizontalScroll(rememberScrollState())) {
            Column(Modifier.width(IntrinsicSize.Max)) {
                code.lines().forEachIndexed { index, line ->
                    val highlighted = index == highlightedLine
                    val text = remember(line, language) { highlightCode(line.ifEmpty { " " }, language) }
                    Text(
                        if (highlightedLine == null) text else AnnotatedString(text.text),
                        style = BryqoCodeStyle,
                        color = if (highlightedLine == null ||
                            highlighted
                        ) {
                            colors.textPrimary
                        } else {
                            colors.textSecondary
                        },
                        softWrap = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (highlighted) colors.river.copy(alpha = 0.22f) else Color.Transparent)
                            .padding(horizontal = 14.dp, vertical = if (highlightedLine == null) 0.dp else 3.dp)
                            .semantics { if (highlighted) stateDescription = currentLine },
                    )
                }
            }
        }
    }
}

/** As cores do código: palavras da linguagem, textos, números e comentários. */
fun highlightCode(code: String, language: String?): AnnotatedString = buildAnnotatedString {
    val keywords = Keywords[language].orEmpty()
    var last = 0
    Token.findAll(code).forEach { match ->
        append(code.substring(last, match.range.first))
        val word = match.value
        val color = when {
            word.startsWith("#") || word.startsWith("//") -> CodeColors.Comment
            word.first() == '"' || word.first() == '\'' -> CodeColors.Text
            word.first().isDigit() -> CodeColors.Number
            word in keywords -> CodeColors.Keyword
            else -> null
        }
        if (color == null) append(word) else withStyle(SpanStyle(color = color)) { append(word) }
        last = match.range.last + 1
    }
    append(code.substring(last))
}

/** Comentário, texto entre aspas, palavra (que pode ter números) ou número, nesta ordem. */
private val Token = Regex("""#.*|//.*|"(?:\\.|[^"\\\n])*"?|'(?:\\.|[^'\\\n])*'?|[\p{L}_][\p{L}\p{N}_]*|\d[\d.]*""")

private object CodeColors {
    val Keyword = Color(0xFFCBA6F7)
    val Text = Color(0xFFA6E3A1)
    val Number = Color(0xFFFAB387)
    val Comment = Color(0xFF8A90A8)
}

/** O nome do pseudocódigo dos desafios, para as cores; na tela ele aparece como "Código". */
const val PSEUDOCODE = "Pseudocódigo"

private val Keywords: Map<String?, Set<String>> = mapOf(
    "Python" to words(
        "def return if else elif for while in not and or True False None import from class print len range " +
            "lambda with as try except pass break continue yield global del raise type",
    ),
    "Swift" to words(
        "func return if else for while let var true false nil class struct enum import print guard in switch " +
            "case default break continue throw throws try catch async await init self super override final",
    ),
    "JavaScript" to words(
        "function return if else for while const let var true false null undefined console class new this " +
            "typeof import export default async await switch case break continue try catch",
    ),
    PSEUDOCODE to words("função se senão para cada em enquanto devolva adicione e ou não verdadeiro falso"),
)

private fun words(text: String): Set<String> = text.split(" ").toSet()
