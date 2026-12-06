package de.bildgestalter

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val RussoFamily = FontFamily(Font(R.font.russo_one))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Sprache der App (Systemsprache oder "Sprache pro App" ab Android 13)
        Lang.setup(resources.configuration.locales)
        russoTypeface = try {
            resources.getFont(R.font.russo_one)
        } catch (e: Throwable) {
            null
        }
        setContent { AppTheme { App() } }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val b = Typography()
    val f = RussoFamily
    val typo = Typography(
        displayLarge = b.displayLarge.copy(fontFamily = f),
        displayMedium = b.displayMedium.copy(fontFamily = f),
        displaySmall = b.displaySmall.copy(fontFamily = f),
        headlineLarge = b.headlineLarge.copy(fontFamily = f),
        headlineMedium = b.headlineMedium.copy(fontFamily = f),
        headlineSmall = b.headlineSmall.copy(fontFamily = f),
        titleLarge = b.titleLarge.copy(fontFamily = f),
        titleMedium = b.titleMedium.copy(fontFamily = f),
        titleSmall = b.titleSmall.copy(fontFamily = f),
        bodyLarge = b.bodyLarge.copy(fontFamily = f),
        bodyMedium = b.bodyMedium.copy(fontFamily = f),
        bodySmall = b.bodySmall.copy(fontFamily = f),
        labelLarge = b.labelLarge.copy(fontFamily = f),
        labelMedium = b.labelMedium.copy(fontFamily = f),
        labelSmall = b.labelSmall.copy(fontFamily = f)
    )
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF3AA8C1),
            onSurface = Color.Black,
            onSurfaceVariant = Color.Black,
            onBackground = Color.Black
        ),
        typography = typo
    ) {
        // Anordnung der Oberfläche bleibt in allen Sprachen gleich (links nach rechts)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            ProvideTextStyle(TextStyle(fontFamily = f, color = Color.Black), content)
        }
    }
}

fun newEditor(context: Context, mode: Mode): EditorState {
    val s = EditorState(mode)
    s.quality = loadQuality(context, mode)
    return s
}

@Composable
fun App() {
    val context = LocalContext.current
    var editor by remember { mutableStateOf<EditorState?>(null) }
    var confirmBack by remember { mutableStateOf(false) }

    val current = editor
    val goBack: () -> Unit = {
        val c = editor
        if (c != null) {
            if (c.images.isEmpty() && c.texts.isEmpty()) editor = null else confirmBack = true
        }
    }

    BackHandler(enabled = current != null) { goBack() }

    if (current == null) {
        HomeScreen(
            onFreistil = { editor = newEditor(context, Mode.FREISTIL) },
            onCollage = { editor = newEditor(context, Mode.COLLAGE) },
            onReihe = { editor = newEditor(context, Mode.REIHE) }
        )
    } else {
        EditorScreen(current, goBack)
    }

    if (confirmBack) {
        AlertDialog(
            onDismissRequest = { confirmBack = false },
            title = { Text(tr(S_HOMEQ)) },
            text = { Text(tr(S_LOSE)) },
            confirmButton = {
                TextButton(onClick = { confirmBack = false; editor = null }) { Text(tr(S_YES)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmBack = false }) { Text(tr(S_CANCEL)) }
            }
        )
    }
}

private fun DrawScope.drawHomeBackground() {
    val w = size.width
    val h = size.height

    // Grundverlauf: Orange oben links, Violett nach rechts
    drawRect(
        Brush.linearGradient(
            listOf(Color(0xFFD9800F), Color(0xFF9A4A66), Color(0xFF3E0F8C)),
            start = Offset(0f, 0f),
            end = Offset(w, h * 0.45f)
        )
    )
    // Unterer Bereich: helles Violett
    drawRect(
        Brush.verticalGradient(
            listOf(Color.Transparent, Color(0xFF8052FF), Color(0xFF6A3DD2)),
            startY = h * 0.35f,
            endY = h
        )
    )

    // Großer Kreis oben rechts (Magenta mit orangem Rand)
    val c1 = Offset(w * 1.47f, h * 0.338f)
    val r1 = w * 0.863f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFE0207F), Color(0xFFA010A8), Color(0xFF5A0BB8)),
            center = Offset(c1.x - r1 * 0.6f, c1.y),
            radius = r1 * 1.4f
        ),
        radius = r1,
        center = c1
    )
    drawCircle(
        color = Color(0xFFF08A10),
        radius = r1,
        center = c1,
        style = Stroke(width = w * 0.012f)
    )

    // Großer Kreis unten links (Dunkelblau mit türkisem Rand)
    val c2 = Offset(-w * 0.39f, h * 0.854f)
    val r2 = w * 1.0f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF060040), Color(0xFF0A1A9E), Color(0xFF1E6FE0)),
            center = Offset(c2.x, c2.y + r2 * 0.3f),
            radius = r2 * 1.3f
        ),
        radius = r2,
        center = c2
    )
    drawCircle(
        color = Color(0xFF00E5E5),
        radius = r2,
        center = c2,
        style = Stroke(width = w * 0.014f)
    )
}

@Composable
fun HomeButton(text: String, tint: Color, onClick: () -> Unit) {
    // Lange Wörter werden verkleinert, damit sie auf den Bildschirm passen
    val fs = if (text.length > 9) (56f * 9f / text.length).coerceAtLeast(26f) else 56f
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tint.copy(alpha = 0.6f))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            fontSize = fs.sp,
            color = Color.Black,
            fontFamily = RussoFamily,
            maxLines = 1,
            softWrap = false
        )
    }
}

/** Button "Entwickler unterstützen": gestrichelter oranger Rand, magentafarbene Fläche. */
@Composable
fun SupportButton(modifier: Modifier, onClick: () -> Unit) {
    val text = supportText()
    val label = supportLabel(text)
    Box(
        modifier
            .widthIn(min = 120.dp, max = 210.dp)
            .drawBehind {
                val sw = 3.dp.toPx()
                val inset = sw + 1.dp.toPx()
                drawRect(
                    color = Color(0xFFD41B7C),
                    topLeft = Offset(inset, inset),
                    size = Size(size.width - 2 * inset, size.height - 2 * inset)
                )
                drawRect(
                    color = Color(0xFFF39C12),
                    topLeft = Offset(sw / 2f, sw / 2f),
                    size = Size(size.width - sw, size.height - sw),
                    style = Stroke(
                        width = sw,
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(9.dp.toPx(), 6.dp.toPx())
                        )
                    )
                )
            }
            .clickable(role = Role.Button) { onClick() }
            .semantics { contentDescription = text }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.End,
            modifier = Modifier.clearAndSetSemantics { }
        )
    }
}

@Composable
fun HomeScreen(onFreistil: () -> Unit, onCollage: () -> Unit, onReihe: () -> Unit) {
    val context = LocalContext.current
    Box(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.home_start),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val d = LocalDensity.current
            val wPx = with(d) { maxWidth.toPx() }
            val hPx = with(d) { maxHeight.toPx() }
            // Bild ist 1800x3800 und wird mit Crop mittig gefüllt
            val s = maxOf(wPx / 1800f, hPx / 3800f)
            val ox = (wPx - 1800f * s) / 2f
            val oy = (hPx - 3800f * s) / 2f
            @Composable
            fun Zone(x1: Float, y1: Float, x2: Float, y2: Float, desc: String, onClick: () -> Unit) {
                Box(
                    Modifier
                        .offset { IntOffset((ox + x1 * s).roundToInt(), (oy + y1 * s).roundToInt()) }
                        .size(with(d) { ((x2 - x1) * s).toDp() }, with(d) { ((y2 - y1) * s).toDp() })
                        .clickable(role = Role.Button) { onClick() }
                        .semantics { contentDescription = desc }
                )
            }
            Zone(575f, 866f, 1225f, 1514f, tr(S_FREE), onFreistil)
            Zone(575f, 1575f, 1225f, 2224f, tr(S_COLL), onCollage)
            Zone(575f, 2285f, 1225f, 2933f, tr(S_ROW), onReihe)
            Zone(1146f, 3459f, 1765f, 3675f, supportText()) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(SUPPORT_URL)))
                } catch (e: Exception) {
                    // Kein Browser vorhanden: nichts tun
                }
            }
        }
    }
}
