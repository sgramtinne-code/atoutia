package tech.devoo.atoutia.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.core.view.WindowCompat

/** Fixed club identity shared by the local menu and table. Dialogs retain their system theme. */
internal object AtoutiaClubPalette {
    val background = Color(0xFF071C1A)
    val raised = Color(0xFF102C29)
    val felt = Color(0xFF125B42)
    val glow = Color(0xFF1B6A50)
    val cream = Color(0xFFFFF5E6)
    val muted = Color(0xFFB6C8BA)
    val gold = Color(0xFFE7C16B)
    val red = Color(0xFFFFB9B0)
}

/** Local club surfaces keep the application's typography and system font scale. */
@Composable
internal fun AtoutiaClubTheme(content: @Composable () -> Unit) {
    val colors = darkColorScheme(
        primary = AtoutiaClubPalette.gold, onPrimary = AtoutiaClubPalette.background,
        primaryContainer = AtoutiaClubPalette.raised, onPrimaryContainer = AtoutiaClubPalette.cream,
        secondary = AtoutiaClubPalette.muted, onSecondary = AtoutiaClubPalette.background,
        background = AtoutiaClubPalette.background, onBackground = AtoutiaClubPalette.cream,
        surface = AtoutiaClubPalette.raised, onSurface = AtoutiaClubPalette.cream,
        surfaceVariant = Color(0xFF24443E), onSurfaceVariant = AtoutiaClubPalette.muted,
        outline = Color(0xFF809B90), outlineVariant = Color(0xFF33524B),
        error = AtoutiaClubPalette.red, onError = Color(0xFF4F1118),
        errorContainer = Color(0xFF5D262C), onErrorContainer = Color(0xFFFFDAD6),
    )
    MaterialTheme(colorScheme = colors, typography = MaterialTheme.typography, content = content)
}

/** A code-native mark; its colour and silhouette never depend on an emoji font. */
@Composable
internal fun AtoutiaSpade(modifier: Modifier = Modifier, color: Color = AtoutiaClubPalette.gold) {
    val path = remember {
        Path().apply {
            moveTo(50f, 4f)
            cubicTo(40f, 22f, 6f, 38f, 6f, 61f)
            cubicTo(6f, 82f, 33f, 90f, 45f, 72f)
            cubicTo(45f, 88f, 40f, 98f, 32f, 104f)
            lineTo(68f, 104f)
            cubicTo(60f, 98f, 55f, 88f, 55f, 72f)
            cubicTo(67f, 90f, 94f, 82f, 94f, 61f)
            cubicTo(94f, 38f, 60f, 22f, 50f, 4f)
            close()
        }
    }
    Canvas(modifier.clearAndSetSemantics {}) {
        val factor = minOf(size.width / 100f, size.height / 110f)
        translate((size.width - 100f * factor) / 2, (size.height - 110f * factor) / 2) {
            scale(factor, factor, pivot = Offset.Zero) { drawPath(path, color) }
        }
    }
}

/** Restore the preceding screen's icon policy when leaving a club surface. */
@Composable
internal fun AtoutiaClubSystemBars() {
    val view = LocalView.current
    val window = (view.parent as? DialogWindowProvider)?.window ?: LocalContext.current.clubActivity()?.window
    DisposableEffect(window, view) {
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        if (controller == null) onDispose { }
        else {
            val oldStatus = controller.isAppearanceLightStatusBars
            val oldNavigation = controller.isAppearanceLightNavigationBars
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
            onDispose {
                controller.isAppearanceLightStatusBars = oldStatus
                controller.isAppearanceLightNavigationBars = oldNavigation
            }
        }
    }
}

private tailrec fun Context.clubActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.clubActivity()
    else -> null
}
