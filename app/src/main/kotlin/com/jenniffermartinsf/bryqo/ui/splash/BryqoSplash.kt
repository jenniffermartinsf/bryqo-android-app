package com.jenniffermartinsf.bryqo.ui.splash

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jenniffermartinsf.bryqo.R
import com.jenniffermartinsf.bryqo.core.designsystem.R as DesignR
import com.jenniffermartinsf.bryqo.core.designsystem.theme.BryqoTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

private const val STEPS = 3
private const val STEP_MILLIS = 450L
private const val FINAL_HOLD_MILLIS = 200L
private const val ENTER_MILLIS = 600

/** Cores próprias da splash, tiradas do protótipo. O fundo vem do tema. */
private object SplashColors {
    val Chip = Color(0xFF262B27)
    val ChipBorder = Color(0xFF323833)
    val ChipText = Color(0xFF8FCB9C)
    val Version = Color(0xFF9BA39D)
    val Halo = Color(0xFF29392D)
    val Ring = Color(0xFF618669)
    val RingGap = Color(0xFF313631)
    val Brace = Color(0xFF253328)
    val Title = Color(0xFFE6EAE7)
    val Tagline = Color(0xFFB5BDB7)
    val HillBack = Color(0xFF153722)
    val HillMid = Color(0xFF2E6942)
    val River = Color(0xFF397F7C)
    val Sun = Color(0xFFDEA839)
    val StepDone = Color(0xFF90D6A1)
    val StepActive = Color(0xFFF5B83D)
    val StepIdle = Color(0xFF262B27)
    val Loading = Color(0xFFB9C1BB)
}

private val Mono = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp)

/**
 * Abertura do app: o vale é "construído" em três passos enquanto o progresso local carrega.
 * Só chama [onFinished] depois dos passos e quando [isReady], para nunca piscar a tela errada.
 */
@Composable
internal fun BryqoSplash(
    versionName: String,
    isReady: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var entered by remember { mutableStateOf(false) }
    var completedSteps by remember { mutableIntStateOf(0) }
    val currentIsReady by rememberUpdatedState(isReady)
    val currentOnFinished by rememberUpdatedState(onFinished)

    LaunchedEffect(Unit) {
        entered = true
        repeat(STEPS) {
            delay(STEP_MILLIS)
            // O último passo só fecha quando os dados chegam.
            completedSteps = if (it == STEPS - 1 && !currentIsReady) it else it + 1
        }
        snapshotFlow { currentIsReady }.first { it }
        completedSteps = STEPS
        delay(FINAL_HOLD_MILLIS)
        currentOnFinished()
    }

    BryqoSplashContent(
        versionName = versionName,
        completedSteps = completedSteps,
        entered = entered,
        modifier = modifier,
    )
}

@Composable
internal fun BryqoSplashContent(
    versionName: String,
    completedSteps: Int,
    entered: Boolean,
    modifier: Modifier = Modifier,
) {
    val appear by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(ENTER_MILLIS, easing = FastOutSlowInEasing),
        label = "appear",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BryqoTheme.colors.background)
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SplashTopBar(versionName, Modifier.padding(horizontal = 20.dp, vertical = 16.dp))
        Spacer(Modifier.weight(2.5f))
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                alpha = appear
                val scale = 0.92f + 0.08f * appear
                scaleX = scale
                scaleY = scale
            },
        ) {
            SplashLogo()
            Text(
                text = stringResource(R.string.app_name),
                color = SplashColors.Title,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                modifier = Modifier
                    .padding(top = 14.dp)
                    .semantics { heading() },
            )
            Text(
                text = stringResource(R.string.splash_tagline),
                color = SplashColors.Tagline,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp, start = 24.dp, end = 24.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp),
        ) {
            ValleyHills(
                appear = appear,
                modifier = Modifier.fillMaxSize(),
            )
            SplashProgress(
                completedSteps = completedSteps,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 160.dp),
            )
        }
    }
}

@Composable
private fun SplashTopBar(versionName: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val pill = RoundedCornerShape(percent = 50)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(pill)
                .background(SplashColors.Chip)
                .border(1.dp, SplashColors.ChipBorder, pill)
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .clearAndSetSemantics {},
        ) {
            Box(
                Modifier
                    .size(8.dp)
                    .background(SplashColors.StepActive, CircleShape),
            )
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.splash_command), style = Mono, color = SplashColors.ChipText)
        }
        Text(stringResource(R.string.splash_version, versionName), style = Mono, color = SplashColors.Version)
    }
}

@Composable
private fun SplashLogo() {
    val brace = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 40.sp,
        fontWeight = FontWeight.Light,
        color = SplashColors.Brace,
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("{", style = brace, modifier = Modifier.clearAndSetSemantics {})
        Spacer(Modifier.width(2.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(210.dp)
                .background(SplashColors.Halo, CircleShape),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(188.dp)
                    .background(SplashColors.RingGap, CircleShape)
                    .border(1.5.dp, SplashColors.Ring, CircleShape),
            ) {
                Image(
                    painter = painterResource(DesignR.drawable.bryqo_logo),
                    contentDescription = stringResource(R.string.splash_logo_description),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(176.dp)
                        .clip(CircleShape)
                        // O círculo mostra o centro da arte, como no protótipo.
                        .graphicsLayer {
                            scaleX = 1.2f
                            scaleY = 1.2f
                        },
                )
            }
        }
        Spacer(Modifier.width(2.dp))
        Text("}", style = brace, modifier = Modifier.clearAndSetSemantics {})
    }
}

@Composable
private fun SplashProgress(completedSteps: Int, modifier: Modifier = Modifier) {
    val pulse by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(500), RepeatMode.Reverse),
        label = "pulseAlpha",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.semantics(mergeDescendants = true) {
            progressBarRangeInfo = ProgressBarRangeInfo(completedSteps / STEPS.toFloat(), 0f..1f, STEPS - 1)
        },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(STEPS) { index ->
                val color by animateColorAsState(
                    targetValue = when {
                        index < completedSteps -> SplashColors.StepDone
                        index == completedSteps -> SplashColors.StepActive
                        else -> SplashColors.StepIdle
                    },
                    label = "step$index",
                )
                Box(
                    Modifier
                        .size(width = 56.dp, height = 8.dp)
                        .graphicsLayer { alpha = if (index == completedSteps) pulse else 1f }
                        .background(color, RoundedCornerShape(4.dp)),
                )
            }
        }
        Text(
            text = stringResource(R.string.splash_loading),
            style = Mono.copy(fontSize = 12.sp),
            color = SplashColors.Loading,
            modifier = Modifier.padding(top = 9.dp),
        )
    }
}

/** Colinas, rio e sol do protótipo, desenhados numa grade de 390 × 220 e esticados na largura. */
@Composable
private fun ValleyHills(appear: Float, modifier: Modifier = Modifier) {
    val ground = BryqoTheme.colors.background
    Canvas(modifier.clearAndSetSemantics {}) {
        val sx = size.width / 390f
        val sy = size.height / 220f
        val rise = (1f - appear) * 24f

        drawCircle(
            color = SplashColors.Sun,
            radius = 34f * sy,
            center = Offset(308f * sx, (47f + rise * 1.6f) * sy),
            alpha = appear,
        )
        hill(SplashColors.HillBack, sx, sy, rise) {
            moveTo(0f, 87f)
            cubicTo(40f, 70f, 85f, 57f, 125f, 57f)
            cubicTo(200f, 57f, 265f, 101f, 330f, 101f)
            cubicTo(362f, 101f, 384f, 86f, 390f, 63f)
        }
        hill(SplashColors.HillMid, sx, sy, rise * 0.6f) {
            moveTo(0f, 122f)
            cubicTo(50f, 108f, 95f, 98f, 143f, 98f)
            cubicTo(230f, 98f, 300f, 135f, 352f, 135f)
            cubicTo(370f, 135f, 384f, 132f, 390f, 130f)
        }
        hill(SplashColors.River, sx, sy, rise * 0.3f) {
            moveTo(0f, 165f)
            cubicTo(45f, 156f, 95f, 149f, 140f, 149f)
            cubicTo(220f, 149f, 290f, 168f, 330f, 168f)
            cubicTo(355f, 168f, 375f, 160f, 390f, 150f)
        }
        hill(ground, sx, sy, 0f) {
            moveTo(0f, 172f)
            cubicTo(50f, 169f, 100f, 166f, 150f, 166f)
            cubicTo(230f, 166f, 320f, 173f, 390f, 173f)
        }
    }
}

/** Desenha uma faixa cujo topo é a curva de [outline] (em unidades da grade) e que desce até o fim. */
private fun DrawScope.hill(color: Color, sx: Float, sy: Float, rise: Float, outline: GridPath.() -> Unit) {
    val path = Path()
    GridPath(path, sx, sy, rise).outline()
    path.lineTo(size.width, size.height)
    path.lineTo(0f, size.height)
    path.close()
    drawPath(path, color)
}

private class GridPath(private val path: Path, private val sx: Float, private val sy: Float, private val dy: Float) {
    fun moveTo(x: Float, y: Float) = path.moveTo(x * sx, (y + dy) * sy)

    fun cubicTo(x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float) = path.cubicTo(
        x1 * sx,
        (y1 + dy) * sy,
        x2 * sx,
        (y2 + dy) * sy,
        x3 * sx,
        (y3 + dy) * sy,
    )
}

@Preview(widthDp = 390, heightDp = 884, showBackground = true, backgroundColor = 0xFF101411)
@Composable
private fun BryqoSplashPreview() {
    BryqoTheme {
        BryqoSplashContent(versionName = "1.0", completedSteps = 2, entered = true)
    }
}
