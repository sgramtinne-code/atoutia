package tech.devoo.atoutia.offline

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Presentation only. Entering the menu never creates a runtime or reads a saved match. */
@Composable
internal fun AtoutiaHomeScreen(modifier: Modifier = Modifier, onlineEnabled: Boolean = true, onSelect: (String) -> Unit) {
    if (!onlineEnabled) {
        AtoutiaClubHome(modifier, onSelect)
        return
    }
    val colors = MaterialTheme.colorScheme
    Surface(modifier.fillMaxSize().testTag("game-mode-menu"), color = colors.background) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val compact = maxHeight < 400.dp
            val columns = maxWidth >= 600.dp && LocalDensity.current.fontScale <= 1.5f
            val padding = if (compact) 12.dp else 28.dp
            val contentModifier = Modifier.fillMaxSize()
                .background(Brush.linearGradient(listOf(colors.background, colors.surfaceVariant)))
                .safeDrawingPadding().verticalScroll(rememberScrollState()).padding(padding)
            if (columns) {
                Column(contentModifier, verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(0.36f)) { BrandPanel(compact) }
                        Box(Modifier.weight(0.64f)) { HomePrimaryChoices(compact, onlineEnabled, onSelect) }
                    }
                    HomeUtilityChoices(onSelect)
                }
            } else {
                Column(contentModifier, verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    BrandPanel(compact)
                    HomePrimaryChoices(compact, onlineEnabled, onSelect)
                    HomeUtilityChoices(onSelect)
                }
            }
        }
    }
}

@Composable
private fun BrandPanel(compact: Boolean) {
    val colors = MaterialTheme.colorScheme
    if (LocalDensity.current.fontScale > 1.5f) {
        BrandWordmark(compact)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (compact) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BrandEmblem(32)
            BrandWordmark(true)
        } else {
            BrandEmblem(80)
            BrandWordmark(false)
        }
        Text("La belote,\nà votre rythme.", color = colors.onBackground,
            fontSize = if (compact) 20.sp else 28.sp, lineHeight = if (compact) 26.sp else 34.sp,
            fontWeight = FontWeight.Medium)
        if (!compact) Text("Une table accueillante. Le plaisir de jouer ensemble.", color = colors.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun BrandEmblem(size: Int) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.clearAndSetSemantics {}.size(size.dp)
        .background(colors.primaryContainer, RoundedCornerShape(if (size < 48) 10.dp else 18.dp))
        .border(1.dp, colors.primary, RoundedCornerShape(if (size < 48) 10.dp else 18.dp)), contentAlignment = Alignment.Center) {
        Text("♠\uFE0E", color = colors.onPrimaryContainer, fontSize = if (size < 48) 18.sp else 46.sp)
    }
}

@Composable
private fun BrandWordmark(compact: Boolean) {
    Text("ATOUTIA", color = MaterialTheme.colorScheme.onBackground, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold,
        fontSize = if (compact) 28.sp else 40.sp, lineHeight = if (compact) 34.sp else 46.sp,
        modifier = Modifier.semantics { heading() })
}

@Composable
private fun HomePrimaryChoices(compact: Boolean, onlineEnabled: Boolean, onSelect: (String) -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { onSelect("SOLO") }, modifier = Modifier.fillMaxWidth().heightIn(min = if (compact && onlineEnabled) 64.dp else 96.dp)
            .testTag("home-solo"), shape = RoundedCornerShape(20.dp), contentPadding = PaddingValues(16.dp, 12.dp)) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (onlineEnabled) "Solo hors ligne" else "Jouer en solo", fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                if (!compact) Text("Vos PNJ, votre rythme. Reprenez votre partie.", style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (onlineEnabled) OutlinedButton(onClick = { onSelect("ONLINE") }, modifier = Modifier.fillMaxWidth().heightIn(min = if (compact) 64.dp else 96.dp)
            .testTag("home-online"), shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            contentPadding = PaddingValues(16.dp, 12.dp)) {
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Jouer en ligne", fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.Bold)
                if (!compact) Text("Partagez une table avec vos amis.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun HomeUtilityChoices(onSelect: (String) -> Unit) {
    val utility = listOf("Statistiques solo" to "STATS", "Paramètres" to "SETTINGS", "Tutoriel" to "LEARN")
    if (LocalDensity.current.fontScale > 1.5f) {
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            utility.forEach { (label, mode) -> HomeUtilityChoice(label, mode, onSelect, Modifier.fillMaxWidth().heightIn(min = 64.dp)) }
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            utility.forEach { (label, mode) -> HomeUtilityChoice(label, mode, onSelect, Modifier.weight(1f).heightIn(min = 64.dp)) }
        }
    }
}

@Composable
private fun HomeUtilityChoice(label: String, mode: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(onClick = { onSelect(mode) }, modifier = modifier.testTag("home-$mode"),
        shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(8.dp, 10.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant)) {
        Text(label, textAlign = TextAlign.Center)
    }
}
